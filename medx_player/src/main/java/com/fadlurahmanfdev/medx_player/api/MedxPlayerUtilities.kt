package com.fadlurahmanfdev.medx_player.api

import java.util.concurrent.TimeUnit

/**
 * Helper utilities for formatting playback time for UI labels.
 */
class MedxPlayerUtilities {
    companion object {
        /**
         * Formats a duration/position into a human-readable clock string.
         *
         * @param millis time in milliseconds.
         * Possible values: `>= 0` (negative values are not expected).
         * @return `"MM:SS"` when under one hour, or `"HH:MM:SS"` when one hour or more
         * (each component zero-padded to 2 digits).
         */
        fun formatToReadableTime(millis: Long): String {
            val seconds = (millis / 1000).toInt()
            val rawSeconds = seconds % 60
            var formattedSeconds = rawSeconds.toString()
            if (rawSeconds < 10) {
                formattedSeconds = "0$rawSeconds"
            }
            val rawMinutes = (seconds / 60)
            var formattedMinutes = rawMinutes.toString()
            if (rawMinutes < 10) {
                formattedMinutes = "0$rawMinutes"
            }

            val rawHours = (seconds / 3600)
            var formattedHours = rawHours.toString()
            if (rawHours < 10) {
                formattedHours = "0$rawHours"
            }

            return if (rawHours > 0) {
                "$formattedHours:$formattedMinutes:$formattedSeconds"
            } else {
                "$formattedMinutes:$formattedSeconds"
            }

        }

        /**
         * Formats a duration/position into a zero-padded clock string using [TimeUnit].
         *
         * Preferred helper for seek-bar / duration TextViews in the sample app.
         *
         * @param durationMs time in milliseconds.
         * Possible values: `>= 0`.
         * @return `"MM:SS"` when under one hour, or `"HH:MM:SS"` when one hour or more.
         */
        fun formatDuration(durationMs: Long): String {
            val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
            val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60

            return if (hours > 0)
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            else
                String.format("%02d:%02d", minutes, seconds)
        }
    }
}
