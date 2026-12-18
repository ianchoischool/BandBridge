package com.ianchoi.bandbridge.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.domain.model.ConnectedDevice
import com.ianchoi.bandbridge.domain.model.DiscoveredDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

class AndroidBleClient(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val bluetoothManager: BluetoothManager? = appContext.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val scanMutex = Mutex()
    private val connectionMutex = Mutex()
    private val discoveredMap = ConcurrentHashMap<String, DiscoveredDevice>()

    private var currentGatt: BluetoothGatt? = null
    private var connectionTimeoutJob: Job? = null

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<DiscoveredDevice>> = _discoveredDevices.asStateFlow()

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _connectedDevice = MutableStateFlow<ConnectedDevice?>(null)
    val connectedDevice: StateFlow<ConnectedDevice?> = _connectedDevice.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            upsertScanResult(result)
        }

        override fun onBatchScanResults(results: MutableList<ScanResult>) {
            results.forEach(::upsertScanResult)
        }

        override fun onScanFailed(errorCode: Int) {
            _isScanning.value = false
            _errorMessage.value = "BLE scan failed with code: $errorCode"
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            scope.launch {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    _connectionStatus.value = ConnectionStatus.DISCONNECTED
                    _connectedDevice.value = null
                    _errorMessage.value = "GATT connection failed (status: $status)"
                    closeCurrentGatt()
                    return@launch
                }

                when (newState) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        connectionTimeoutJob?.cancel()
                        try {
                            gatt.discoverServices()
                        } catch (securityException: SecurityException) {
                            _errorMessage.value = "Missing Bluetooth permission for service discovery."
                            _connectionStatus.value = ConnectionStatus.DISCONNECTED
                            closeCurrentGatt()
                        }
                    }

                    BluetoothProfile.STATE_DISCONNECTED -> {
                        connectionTimeoutJob?.cancel()
                        _connectionStatus.value = ConnectionStatus.DISCONNECTED
                        _connectedDevice.value = null
                        closeCurrentGatt()
                    }
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            scope.launch {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    _connectionStatus.value = ConnectionStatus.CONNECTED
                    val name = runCatching { gatt.device.name }.getOrNull()
                        ?: gatt.device.address
                    _connectedDevice.value = ConnectedDevice(
                        name = name,
                        macAddress = gatt.device.address,
                        model = ModelIdentifier.identify(name),
                        batteryLevelPercent = null,
                    )
                } else {
                    _connectionStatus.value = ConnectionStatus.DISCONNECTED
                    _connectedDevice.value = null
                    _errorMessage.value = "Service discovery failed (status: $status)"
                    closeCurrentGatt()
                }
            }
        }
    }

    suspend fun startScan() {
        scanMutex.withLock {
            if (_isScanning.value) return
            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
                _errorMessage.value = "Bluetooth is unavailable or turned off."
                return
            }
            val scanner = bluetoothAdapter.bluetoothLeScanner
            if (scanner == null) {
                _errorMessage.value = "BLE scanner is unavailable on this device."
                return
            }

            try {
                discoveredMap.clear()
                _discoveredDevices.value = emptyList()
                _errorMessage.value = null
                val settings = ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .build()
                scanner.startScan(null, settings, scanCallback)
                _isScanning.value = true
            } catch (securityException: SecurityException) {
                _errorMessage.value = "Missing Bluetooth scan permission."
            } catch (t: Throwable) {
                _errorMessage.value = "Unable to start BLE scan: ${t.message ?: "unknown error"}"
            }
        }
    }

    suspend fun stopScan() {
        scanMutex.withLock {
            if (!_isScanning.value) return
            try {
                bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
            } catch (securityException: SecurityException) {
                _errorMessage.value = "Missing Bluetooth scan permission."
            } finally {
                _isScanning.value = false
            }
        }
    }

    suspend fun connect(device: DiscoveredDevice, timeoutMs: Long = 15_000L) {
        connectionMutex.withLock {
            if (_connectionStatus.value == ConnectionStatus.CONNECTING) return
            _errorMessage.value = null
            _connectionStatus.value = ConnectionStatus.CONNECTING
            stopScan()
            closeCurrentGatt()

            val adapter = bluetoothAdapter
            if (adapter == null || !adapter.isEnabled) {
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
                _errorMessage.value = "Bluetooth is unavailable or turned off."
                return
            }

            val remoteDevice = runCatching { adapter.getRemoteDevice(device.macAddress) }.getOrNull()
            if (remoteDevice == null) {
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
                _errorMessage.value = "Unable to resolve remote device address."
                return
            }

            connectionTimeoutJob?.cancel()
            connectionTimeoutJob = scope.launch {
                delay(timeoutMs)
                if (_connectionStatus.value == ConnectionStatus.CONNECTING) {
                    _errorMessage.value = "Connection timed out."
                    _connectionStatus.value = ConnectionStatus.DISCONNECTED
                    _connectedDevice.value = null
                    closeCurrentGatt()
                }
            }

            val gatt = connectGatt(remoteDevice)
            if (gatt == null) {
                connectionTimeoutJob?.cancel()
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
                _errorMessage.value = "Unable to open GATT connection."
                return
            }
            currentGatt = gatt
        }
    }

    suspend fun disconnect() {
        connectionMutex.withLock {
            connectionTimeoutJob?.cancel()
            connectionTimeoutJob = null
            try {
                currentGatt?.disconnect()
            } catch (securityException: SecurityException) {
                _errorMessage.value = "Missing Bluetooth connect permission."
            } finally {
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
                _connectedDevice.value = null
                closeCurrentGatt()
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun close() {
        scope.launch {
            stopScan()
            disconnect()
        }
    }

    @SuppressLint("MissingPermission")
    private fun connectGatt(device: BluetoothDevice): BluetoothGatt? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(appContext, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(appContext, false, gattCallback)
            }
        } catch (_: SecurityException) {
            null
        }
    }

    private fun closeCurrentGatt() {
        runCatching {
            currentGatt?.close()
            currentGatt = null
        }
    }

    private fun upsertScanResult(result: ScanResult) {
        val macAddress = result.device.address ?: return
        val name = runCatching { result.device.name }.getOrNull()
            ?: result.scanRecord?.deviceName
        val modeledName = ModelIdentifier.identify(name)
        val updated = DiscoveredDevice(
            name = name,
            macAddress = macAddress,
            rssi = result.rssi,
            modelHint = modeledName,
        )
        discoveredMap[macAddress] = updated
        _discoveredDevices.value = discoveredMap.values.sortedByDescending { it.rssi }
    }
}

