package com.fadlurahmanfdev.medx_player.api

interface IMedXNavigator {
    fun hasNextMediaItem(): Boolean
    fun hasPreviousMediaItem(): Boolean
}
