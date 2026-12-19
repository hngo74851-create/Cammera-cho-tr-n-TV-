package com.example.tvcamera

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.ui.PlayerView

@OptIn(UnstableApi::class)
class PlayerManager(private val context: Context) {

    fun createPlayer(url: String, playerView: PlayerView): ExoPlayer {
        val player = ExoPlayer.Builder(context).build()
        val mediaSource = RtspMediaSource.Factory()
            .setForceUseRtpTcp(true) // Force TCP for stability
            .createMediaSource(MediaItem.fromUri(url))

        player.setMediaSource(mediaSource)
        playerView.player = player
        player.prepare()
        player.playWhenReady = true
        return player
    }
}
