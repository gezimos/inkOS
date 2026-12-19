package com.github.gezimos.inkos.helper.widget

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.view.KeyEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@SuppressLint("StaticFieldLeak")
class AudioWidgetHelper private constructor(private val context: Context) {

    data class MediaState(
        val packageName: String,
        val controller: MediaController,
        val metadata: MediaMetadata?,
        val playbackState: PlaybackState?,
        val isPlaying: Boolean
    ) {
        val title: String? get() = metadata?.description?.title?.toString()
        val artist: String? get() = metadata?.description?.subtitle?.toString()
    }

    private val _mediaState = MutableStateFlow<MediaState?>(null)

    data class MediaPlayerInfo(
        val packageName: String,
        val isPlaying: Boolean,
        val title: String?,
        val artist: String?,
        val controller: MediaController?,
        val albumArt: android.graphics.Bitmap? = null
    )

    val mediaPlayerState: StateFlow<MediaPlayerInfo?> = MutableStateFlow<MediaPlayerInfo?>(null)
    private val _mediaPlayerState get() = mediaPlayerState as MutableStateFlow<MediaPlayerInfo?>

    private var mediaSessionManager: MediaSessionManager? = null
    private var activeSessionsListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
    private var currentController: MediaController? = null
    private var currentCallback: MediaController.Callback? = null
    private var userDismissed = false
    private var dismissedPackageName: String? = null
    private val playedPackages = mutableSetOf<String>()

    companion object {
        @Volatile
        private var INSTANCE: AudioWidgetHelper? = null

        fun getInstance(context: Context): AudioWidgetHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AudioWidgetHelper(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun sendMediaKey(controller: MediaController, keyCode: Int) {
            val sent = try {
                controller.dispatchMediaButtonEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode)) &&
                        controller.dispatchMediaButtonEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            } catch (_: Exception) {
                false
            }
            if (sent) return
            val transportControls = controller.transportControls
            when (keyCode) {
                KeyEvent.KEYCODE_MEDIA_PAUSE -> transportControls.pause()
                KeyEvent.KEYCODE_MEDIA_PLAY -> transportControls.play()
                KeyEvent.KEYCODE_MEDIA_NEXT -> transportControls.skipToNext()
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> transportControls.skipToPrevious()
                KeyEvent.KEYCODE_MEDIA_STOP -> transportControls.stop()
            }
        }
    }
    fun initialize(componentName: ComponentName) {
        cleanup()
        mediaSessionManager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        setupActiveSessionsListener(componentName)
    }
    fun cleanup() {
        activeSessionsListener?.let { listener ->
            mediaSessionManager?.removeOnActiveSessionsChangedListener(listener)
        }
        activeSessionsListener = null
        unregisterCurrentCallback()
        mediaSessionManager = null
    }

    private fun setupActiveSessionsListener(componentName: ComponentName) {
        val manager = mediaSessionManager ?: return

        val listener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            handleActiveSessionsChanged(controllers)
        }

        activeSessionsListener = listener

        try {
            manager.addOnActiveSessionsChangedListener(listener, componentName)
            // Check initial sessions
            val controllers = manager.getActiveSessions(componentName)
            handleActiveSessionsChanged(controllers)
        } catch (e: Exception) {
            android.util.Log.e("AudioWidgetHelper", "Failed to set up sessions listener", e)
        }
    }

    private fun handleActiveSessionsChanged(controllers: List<MediaController>?) {
        val activeController = controllers?.firstOrNull { controller ->
            val state = controller.playbackState?.state
            state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_PAUSED
        }

        if (activeController != null) {
            val dismissedPkg = dismissedPackageName ?: currentController?.packageName
            if (userDismissed &&
                activeController.packageName == dismissedPkg &&
                activeController.playbackState?.state != PlaybackState.STATE_PLAYING) {
                return
            }

            if (activeController.playbackState?.state == PlaybackState.STATE_PLAYING) {
                userDismissed = false
                dismissedPackageName = null
            }
            
            registerControllerCallback(activeController)
            updateState(activeController)
        } else {
            // No active sessions - clear state
            unregisterCurrentCallback()
            clearState()
        }
    }

    private fun registerControllerCallback(controller: MediaController) {
        // Only re-register if it's a different controller
        if (currentController?.sessionToken == controller.sessionToken) {
            return
        }

        unregisterCurrentCallback()

        val callback = object : MediaController.Callback() {
            override fun onMetadataChanged(metadata: MediaMetadata?) {
                updateState(controller)
            }

            override fun onPlaybackStateChanged(state: PlaybackState?) {
                if (state?.state == PlaybackState.STATE_STOPPED) {
                    clearState()
                } else {
                    updateState(controller)
                }
            }

            override fun onSessionDestroyed() {
                clearState()
            }
        }

        try {
            controller.registerCallback(callback)
            currentController = controller
            currentCallback = callback
        } catch (e: Exception) {
            android.util.Log.e("AudioWidgetHelper", "Failed to register callback", e)
        }
    }

    private fun unregisterCurrentCallback() {
        currentCallback?.let { callback ->
            try {
                currentController?.unregisterCallback(callback)
            } catch (_: Exception) {}
        }
        currentCallback = null
        currentController = null
    }

    private fun updateState(controller: MediaController) {
        if (userDismissed && controller.playbackState?.state != PlaybackState.STATE_PLAYING) {
            return
        }
        if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
            playedPackages += controller.packageName
        } else if (controller.packageName !in playedPackages) {
            clearState()
            return
        }

        val metadata = controller.metadata
        val playbackState = controller.playbackState
        val isPlaying = playbackState?.state == PlaybackState.STATE_PLAYING
        val stableController = currentController?.takeIf { it.sessionToken == controller.sessionToken } ?: controller

        val state = MediaState(
            packageName = controller.packageName,
            controller = stableController,
            metadata = metadata,
            playbackState = playbackState,
            isPlaying = isPlaying
        )
        _mediaState.value = state

        _mediaPlayerState.value = MediaPlayerInfo(
            packageName = controller.packageName,
            isPlaying = isPlaying,
            title = state.title,
            artist = state.artist,
            controller = stableController,
            albumArt = stableArt(metadata)
        )
    }

    private fun stableArt(metadata: MediaMetadata?): android.graphics.Bitmap? {
        val art = try {
            metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        } catch (_: Exception) { null }
        val previous = _mediaPlayerState.value?.albumArt
        if (art == null || previous == null || art === previous) return art
        val same = try {
            !previous.isRecycled && previous.width == art.width && previous.height == art.height && previous.sameAs(art)
        } catch (_: Exception) { false }
        return if (same) previous else art
    }

    private fun clearState() {
        _mediaState.value = null
        _mediaPlayerState.value = null
    }

    // ========== Public Control Methods ==========

    fun playPauseMedia(): Boolean {
        val controller = _mediaState.value?.controller ?: return resumeLastPlayer()
        return try {
            val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
            if (isPlaying) {
                sendMediaKey(controller, KeyEvent.KEYCODE_MEDIA_PAUSE)
            } else {
                sendMediaKey(controller, KeyEvent.KEYCODE_MEDIA_PLAY)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun skipToNext(): Boolean {
        val controller = _mediaState.value?.controller ?: return false
        return try {
            sendMediaKey(controller, KeyEvent.KEYCODE_MEDIA_NEXT)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun skipToPrevious(): Boolean {
        val controller = _mediaState.value?.controller ?: return false
        return try {
            sendMediaKey(controller, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stopMedia(): Boolean {
        val controller = _mediaState.value?.controller ?: return false
        return try {
            unregisterCurrentCallback()
            sendMediaKey(controller, KeyEvent.KEYCODE_MEDIA_STOP)
            dismissMediaPlayer()
            true
        } catch (_: Exception) {
            dismissMediaPlayer()
            false
        }
    }

    private fun resumeLastPlayer(): Boolean = try {
        val audioManager = context.getSystemService(android.media.AudioManager::class.java)
        if (audioManager == null) {
            false
        } else {
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY))
            audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY))
            true
        }
    } catch (_: Exception) {
        false
    }

    private fun openDefaultMusicApp(): Boolean = try {
        context.startActivity(
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    } catch (_: Exception) {
        false
    }

    fun openMediaApp(): Boolean {
        val packageName = _mediaState.value?.packageName ?: return openDefaultMusicApp()
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            intent?.let {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(it)
                return true
            }
        } catch (e: Exception) {
            android.util.Log.w("AudioWidgetHelper", "Launch intent failed, will try sessionActivity if available", e)
        }

        val controller = _mediaState.value?.controller
        val pending = controller?.sessionActivity
        if (pending != null) {
            try {
                pending.send()
                return true
            } catch (e: Exception) {
                android.util.Log.w("AudioWidgetHelper", "sessionActivity.send() failed as fallback", e)
            }
        }

        return false
    }

    fun dismissMediaPlayer() {
        userDismissed = true
        dismissedPackageName = currentController?.packageName ?: _mediaState.value?.packageName
        clearState()
    }

    fun resetDismissalState() {
        val manager = mediaSessionManager ?: return
        val componentName = ComponentName(context, com.github.gezimos.inkos.services.NotificationService::class.java)
        try {
            val controllers = manager.getActiveSessions(componentName)
            handleActiveSessionsChanged(controllers)
        } catch (_: Exception) {}
    }

    // Legacy compatibility methods
    fun getCurrentMediaPlayer(): MediaPlayerInfo? = _mediaPlayerState.value
    
    @Suppress("unused")
    fun clearMediaPlayer() {
        clearState()
    }

    @Suppress("unused")
    fun forceRefreshState() {
        val manager = mediaSessionManager ?: return
        val componentName = ComponentName(context, com.github.gezimos.inkos.services.NotificationService::class.java)
        try {
            val controllers = manager.getActiveSessions(componentName)
            handleActiveSessionsChanged(controllers)
        } catch (_: Exception) {}
    }

    @Deprecated("No longer needed - MediaSessionManager handles this automatically")
    @Suppress("UNUSED_PARAMETER", "unused")
    fun updateMediaPlayer(
        packageName: String,
        token: android.media.session.MediaSession.Token?,
        isPlaying: Boolean,
        title: String?,
        artist: String?
    ) {
    }

    interface MediaActionCallback {
        fun onMediaActionPerformed(packageName: String)
    }

    @Deprecated("No longer needed - callbacks are handled internally")
    @Suppress("UNUSED_PARAMETER", "unused")
    fun setMediaActionCallback(callback: MediaActionCallback?) {
        // No-op - kept for compatibility
    }
}
