package com.fadlurahmanfdev.medx_player.domain.contract

interface IMedXNavigator {
    fun hasNextMediaItem(): Boolean
    fun hasPreviousMediaItem(): Boolean
}
