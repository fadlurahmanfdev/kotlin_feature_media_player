package com.fadlurahmanfdev.medx_player.internal.player

import android.os.Handler
import android.os.Looper

internal class MedXPositionUpdateDispatcher(
    private val intervalMs: Long,
    looper: Looper = Looper.getMainLooper(),
    private val onTick: () -> Unit,
) {
    private val handler = Handler(looper)
    private val positionRunnable = object : Runnable {
        override fun run() {
            onTick()
            handler.postDelayed(this, intervalMs)
        }
    }

    fun start() {
        stop()
        handler.postDelayed(positionRunnable, intervalMs)
    }

    fun stop() {
        handler.removeCallbacks(positionRunnable)
    }
}
