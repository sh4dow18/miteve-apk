package app.miteve.presentation.feature.player

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Puente activity ↔ player para Picture-in-Picture.
 * La pantalla avisa al entrar/salir y el ViewModel sincroniza isPlaying;
 * MobileActivity lo lee en onUserLeaveHint (solo phone).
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
