# BandBridge

BandBridge is an Android companion app for Xiaomi Mi Band devices, with focus on Mi Band 10 and Mi Band 11.

## Current status

### Stage 1 — Foundation (implemented)

- Android project scaffolded with Kotlin + Jetpack Compose.
- Material 3 theme with dynamic color, dark/light/system modes.
- MVVM + repository structure with `StateFlow`-driven app state.
- Main navigation and screens:
  - Home
  - Devices
  - Device Information
  - Settings
- Settings controls for theme, auto reconnect preference, and debug logging toggle.

### Stage 2 — BLE (implemented)

- Android Bluetooth permission manifest support for:
  - Android 12+ (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`)
  - Android 11 and below (`BLUETOOTH`, `BLUETOOTH_ADMIN`, `ACCESS_FINE_LOCATION`)
- Runtime permission handling in Compose via Activity Result API (`RequestMultiplePermissions`).
- Real BLE scan via `BluetoothLeScanner`.
- Real-time discovered device updates using `StateFlow`.
- Device name, MAC address, RSSI display in Devices screen.
- Mi Band model hinting from broadcast device name (best effort heuristic for Mi Band 10/11 labels).
- Real GATT connection/disconnection via `connectGatt`.
- GATT connection state and timeout handling.
- Cleanup of scanning/GATT resources on disconnect and ViewModel disposal.

### Not implemented yet

- Device firmware/hardware/battery characteristic reads (Stage 3).
- Mi Band authentication flow (Stage 4).
- Notifications, watchface management, sync features, and reconnection strategy tuning (Stage 5).

## Build

1. Install Android Studio (or Android SDK + Gradle).
2. Set up Android SDK for API 35.
3. Build debug APK:
   - Windows: `gradlew.bat :app:assembleDebug`
   - Linux/macOS: `./gradlew :app:assembleDebug`

## Architecture notes

- `AppViewModel` exposes a single `AppUiState` stream for UI screens.
- `BleBandRepository` bridges UI-domain state and `AndroidBleClient`.
- BLE code is isolated in `bluetooth/`, separate from Compose UI.
