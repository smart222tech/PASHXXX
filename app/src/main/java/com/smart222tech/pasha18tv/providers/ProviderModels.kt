package com.smart222tech.pasha18tv.providers

enum class ProviderType { JSON_API, WEB_SITE, PLAYLIST, DEEPLINKS, EVENTS, UNRESOLVED }

data class ProviderManifest(
    val id: String,
    val name: String,
    val description: String = "",
    val version: String = "1.0.0",
    val type: ProviderType = ProviderType.WEB_SITE,
    val baseUrl: String,
    val language: String = "en",
    val ageRating: String = "18+",
    val enabled: Boolean = false,
    val trusted: Boolean = false
)

data class ProviderHealth(
    val providerId: String,
    val checkedAtEpochMs: Long,
    val available: Boolean,
    val latencyMs: Long? = null,
    val message: String? = null
)

data class ProviderSearchResult(
    val id: String,
    val title: String,
    val providerId: String,
    val providerName: String,
    val url: String,
    val description: String = "",
    val ageRating: String = "18+"
)
