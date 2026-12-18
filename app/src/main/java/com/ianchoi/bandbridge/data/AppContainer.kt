package com.ianchoi.bandbridge.data

import android.content.Context

object AppContainer {
    lateinit var bandRepository: BandRepository
        private set

    private var initialized: Boolean = false

    fun initialize(context: Context) {
        if (initialized) return
        bandRepository = BleBandRepository(context = context.applicationContext)
        initialized = true
    }
}

