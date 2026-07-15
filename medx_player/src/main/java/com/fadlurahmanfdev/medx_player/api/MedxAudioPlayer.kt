package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import com.fadlurahmanfdev.medx_player.internal.player.MedxPlayerEngine

class MedxAudioPlayer(
    override val context: Context,
) : MedxPlayerEngine<IMedxPlayerListener>(context) {}