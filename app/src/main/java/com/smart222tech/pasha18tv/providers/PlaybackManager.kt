package com.smart222tech.pasha18tv.providers

import android.net.Uri

enum class PlaybackKind { EMBED_PAGE, DIRECT_MEDIA, EXTERNAL_WEB }

data class PlaybackRequest(
    val providerId: String,
    val uri: Uri,
    val kind: PlaybackKind,
    val mimeType: String? = null
)

object PlaybackManager {
    fun validate(request: PlaybackRequest): PlaybackRequest {
        val scheme = request.uri.scheme?.lowercase()
        require(scheme == "https" || scheme == "http") { "Only HTTP(S) playback URLs are supported" }
        require(!request.uri.host.isNullOrBlank()) { "Playback URL has no host" }
        return request
    }
}
