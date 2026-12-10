package com.smart222tech.pasha18tv.providers

import org.json.JSONObject

object ProviderManifestParser {
    fun parse(jsonText: String): ProviderManifest {
        val json = JSONObject(jsonText)
        val type = runCatching {
            ProviderType.valueOf(json.optString("type", "WEB_SITE").uppercase())
        }.getOrDefault(ProviderType.WEB_SITE)
        val id = json.getString("id").trim()
        val name = json.getString("name").trim()
        val url = json.getString("url").trim()
        require(id.isNotBlank()) { "Provider id is empty" }
        require(name.isNotBlank()) { "Provider name is empty" }
        require(url.startsWith("https://", ignoreCase = true)) { "Provider URL must use HTTPS" }
        return ProviderManifest(
            id = id,
            name = name,
            description = json.optString("description"),
            version = json.optString("version", "1.0.0"),
            type = type,
            baseUrl = url,
            language = json.optString("language", "en"),
            ageRating = json.optString("ageRating", "18+"),
            enabled = json.optBoolean("enabled", false),
            trusted = json.optBoolean("trusted", false)
        )
    }
}
