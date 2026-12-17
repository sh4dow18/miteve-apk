package app.miteve.presentation.feature.player

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Activity ↔ player bridge for Picture-in-Picture.
 * The screen notifies on enter/exit and the ViewModel synchronizes isPlaying;
 * MobileActivity reads it in onUserLeaveHint (phone only).
 */
@Singleton
class PlayerPipState @Inject constructor() {
    @Volatile var inPlayer: Boolean = false
    @Volatile var isPlaying: Boolean = false

    fun enter() {
        inPlayer = true
    }

    fun exit() {
        inPlayer = false
        isPlaying = false
    }

    fun syncPlaying(playing: Boolean) {
        isPlaying = playing
    }
}
