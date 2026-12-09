package com.app.instantmechanic.video

import android.view.SurfaceView
import kotlinx.coroutines.flow.SharedFlow

/** What [VideoCallViewModel] needs from the video SDK, so it can be tested without Agora. */
interface VideoCallClient {

    val events: SharedFlow<VideoCallEvent>

    /** Safe to call again: does nothing if the SDK is already set up. */
    fun initialize()

    fun setupLocalVideo(surfaceView: SurfaceView)

    fun setupRemoteVideo(surfaceView: SurfaceView, remoteUid: Int)

    fun joinChannel(channelName: String, uid: Int, token: String? = null)

    fun setMicrophoneEnabled(enabled: Boolean)

    fun setCameraEnabled(enabled: Boolean)

    fun switchCamera()

    fun leaveChannel()

    fun release()
}
