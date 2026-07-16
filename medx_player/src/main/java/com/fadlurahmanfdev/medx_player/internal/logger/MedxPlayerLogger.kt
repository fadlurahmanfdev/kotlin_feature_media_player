package com.fadlurahmanfdev.medx_player.internal.logger

import android.util.Log

object MedxPlayerLogger {
    fun debug(tag: String, message: String) {
        Log.d("MedxPlayer-$tag", message)
    }

    fun info(tag: String, message: String) {
        Log.i("MedxPlayer-$tag", message)
    }

    fun error(tag: String, message: String) {
        Log.e("MedxPlayer-$tag", message)
    }
}