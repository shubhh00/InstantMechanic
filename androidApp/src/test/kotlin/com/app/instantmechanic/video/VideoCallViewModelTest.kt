package com.app.instantmechanic.video

import android.view.SurfaceView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class VideoCallViewModelTest {

    private val client = FakeVideoCallClient()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun tryAgainSetsUpTheSdkAgainAfterItFailed() {
        client.initializeFailures = 1
        val viewModel = VideoCallViewModel(client)
        assertEquals(VideoCallPhase.ERROR, viewModel.uiState.value.phase)

        viewModel.startCall()

        assertEquals(2, client.initializeCalls)
        assertEquals(1, client.joinCalls)
        assertEquals(VideoCallPhase.JOINING, viewModel.uiState.value.phase)
    }

    @Test
    fun anSdkErrorLeavesTheChannelSoTryAgainCanJoin() {
        val viewModel = VideoCallViewModel(client)
        viewModel.startCall()
        client.events.tryEmit(VideoCallEvent.Error(code = 109))

        assertEquals(VideoCallPhase.ERROR, viewModel.uiState.value.phase)
        assertEquals(1, client.leaveCalls)
        assertEquals(false, client.inChannel)

        viewModel.startCall()

        assertEquals(2, client.joinCalls)
        assertEquals(VideoCallPhase.JOINING, viewModel.uiState.value.phase)
    }

    @Test
    fun aFailedJoinLeavesTheChannel() {
        val viewModel = VideoCallViewModel(client)
        client.joinFailures = 1

        viewModel.startCall()

        assertEquals(VideoCallPhase.ERROR, viewModel.uiState.value.phase)
        assertEquals("join failed", viewModel.uiState.value.errorMessage)
        assertEquals(1, client.leaveCalls)
    }
}

private class FakeVideoCallClient : VideoCallClient {

    override val events = MutableSharedFlow<VideoCallEvent>(extraBufferCapacity = 10)

    var initializeFailures = 0
    var joinFailures = 0
    var initializeCalls = 0
    var joinCalls = 0
    var leaveCalls = 0
    var inChannel = false

    override fun initialize() {
        initializeCalls++
        if (initializeFailures > 0) {
            initializeFailures--
            error("AGORA_APP_ID is missing")
        }
    }

    override fun joinChannel(channelName: String, uid: Int, token: String?) {
        joinCalls++
        if (joinFailures > 0) {
            joinFailures--
            error("join failed")
        }
        check(!inChannel) { "already in the channel" }
        inChannel = true
    }

    override fun leaveChannel() {
        leaveCalls++
        inChannel = false
    }

    override fun setupLocalVideo(surfaceView: SurfaceView) = Unit
    override fun setupRemoteVideo(surfaceView: SurfaceView, remoteUid: Int) = Unit
    override fun setMicrophoneEnabled(enabled: Boolean) = Unit
    override fun setCameraEnabled(enabled: Boolean) = Unit
    override fun switchCamera() = Unit
    override fun release() = Unit
}
