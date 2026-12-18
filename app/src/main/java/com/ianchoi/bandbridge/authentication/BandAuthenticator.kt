package com.ianchoi.bandbridge.authentication

import com.ianchoi.bandbridge.domain.result.OperationResult

interface BandAuthenticator {
    suspend fun authenticate(): OperationResult<Unit>
}

