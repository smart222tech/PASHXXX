package com.smart222tech.pasha18tv.providers

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class ProviderManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("pashxxx_providers", Context.MODE_PRIVATE)
    private val manifests = linkedMapOf<String, ProviderManifest>()
    private val health = linkedMapOf<String, ProviderHealth>()

    @Synchronized
    fun registerBuiltIns(items: List<ProviderManifest>) {
        items.forEach { manifests[it.id] = it.copy(enabled = prefs.getBoolean("enabled_${it.id}", it.enabled)) }
    }

    @Synchronized
    fun all(): List<ProviderManifest> = manifests.values.toList()

    @Synchronized
    fun enabled(): List<ProviderManifest> = manifests.values.filter { it.enabled }

    @Synchronized
    fun setEnabled(id: String, enabled: Boolean) {
        val current = manifests[id] ?: return
        val next = current.copy(enabled = enabled)
        manifests[id] = next
        prefs.edit().putBoolean("enabled_$id", enabled).apply()
    }

    @Synchronized
    fun healthSnapshot(): List<ProviderHealth> = health.values.toList()

    @Synchronized
    fun recordHealth(item: ProviderHealth) { health[item.providerId] = item }

    fun importManifest(json: String, expectedSha256: String? = null): ProviderManifest {
        if (!expectedSha256.isNullOrBlank()) {
            val actual = MessageDigest.getInstance("SHA-256").digest(json.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            require(actual.equals(expectedSha256.trim(), ignoreCase = true)) { "Manifest SHA-256 mismatch" }
        }
        val manifest = ProviderManifestParser.parse(json)
        synchronized(this) {
            require(!manifests.containsKey(manifest.id)) { "Provider already exists: ${manifest.id}" }
            manifests[manifest.id] = manifest
            prefs.edit().putBoolean("enabled_${manifest.id}", manifest.enabled).apply()
        }
        return manifest
    }

    fun exportManifest(manifest: ProviderManifest): String = JSONObject().apply {
        put("id", manifest.id); put("name", manifest.name); put("description", manifest.description)
        put("version", manifest.version); put("type", manifest.type.name.lowercase())
        put("url", manifest.baseUrl); put("language", manifest.language)
        put("ageRating", manifest.ageRating); put("enabled", manifest.enabled); put("trusted", manifest.trusted)
    }.toString(2)

    suspend fun checkHealth(manifest: ProviderManifest): ProviderHealth {
        val started = System.currentTimeMillis()
        val result = runCatching {
            withContext(Dispatchers.IO) {
                val connection = (URL(manifest.baseUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000; readTimeout = 5000; requestMethod = "HEAD"
                    instanceFollowRedirects = true
                }
                try {
                    val code = connection.responseCode
                    code in 200..499
                } finally { connection.disconnect() }
            }
        }
        val state = ProviderHealth(
            providerId = manifest.id,
            checkedAtEpochMs = System.currentTimeMillis(),
            available = result.getOrDefault(false),
            latencyMs = System.currentTimeMillis() - started,
            message = result.exceptionOrNull()?.message
        )
        recordHealth(state)
        return state
    }

    companion object {
        fun builtInProviders(): List<ProviderManifest> = listOf(
            ProviderManifest(id = "adultembed.catalog", name = "AdultEmbed", description = "Existing native API catalogue", type = ProviderType.JSON_API, baseUrl = "https://adultembed.com", language = "en", ageRating = "18+", enabled = true, trusted = true),
            ProviderManifest("site.pornhub", "Pornhub", type = ProviderType.WEB_SITE, baseUrl = "https://www.pornhub.com/", enabled = true),
            ProviderManifest("site.xvideos", "XVideos", type = ProviderType.WEB_SITE, baseUrl = "https://www.xvideos.com/", enabled = true),
            ProviderManifest("site.xhamster", "xHamster", type = ProviderType.WEB_SITE, baseUrl = "https://xhamster.com/", enabled = true),
            ProviderManifest("site.xnxx", "XNXX", type = ProviderType.WEB_SITE, baseUrl = "https://www.xnxx.com/", enabled = true),
            ProviderManifest("site.redtube", "RedTube", type = ProviderType.WEB_SITE, baseUrl = "https://www.redtube.com/", enabled = true),
            ProviderManifest("site.youporn", "YouPorn", type = ProviderType.WEB_SITE, baseUrl = "https://www.youporn.com/", enabled = true),
            ProviderManifest("site.tube8", "Tube8", type = ProviderType.WEB_SITE, baseUrl = "https://www.tube8.com/", enabled = true),
            ProviderManifest("site.spankbang", "SpankBang", type = ProviderType.WEB_SITE, baseUrl = "https://spankbang.com/", enabled = true),
            ProviderManifest("site.eporner", "Eporner", type = ProviderType.WEB_SITE, baseUrl = "https://www.eporner.com/", enabled = true),
            ProviderManifest("site.tnaflix", "TnaFlix", type = ProviderType.WEB_SITE, baseUrl = "https://www.tnaflix.com/", enabled = true),
            ProviderManifest("site.porncom", "Porn.com", type = ProviderType.WEB_SITE, baseUrl = "https://www.porn.com/", enabled = true),
            ProviderManifest("site.porntrex", "PornTrex", type = ProviderType.WEB_SITE, baseUrl = "https://www.porntrex.com/", enabled = true),
            ProviderManifest("site.motherless", "Motherless", type = ProviderType.WEB_SITE, baseUrl = "https://motherless.com/", enabled = true),
            ProviderManifest("site.onlyfans", "OnlyFans", type = ProviderType.WEB_SITE, baseUrl = "https://onlyfans.com/", enabled = true),
            ProviderManifest("site.fansly", "Fansly", type = ProviderType.WEB_SITE, baseUrl = "https://fansly.com/", enabled = true),
            ProviderManifest("site.manyvids", "ManyVids", type = ProviderType.WEB_SITE, baseUrl = "https://www.manyvids.com/", enabled = true),
            ProviderManifest("site.chaturbate", "Chaturbate", type = ProviderType.WEB_SITE, baseUrl = "https://chaturbate.com/", enabled = true),
            ProviderManifest("site.stripchat", "Stripchat", type = ProviderType.WEB_SITE, baseUrl = "https://stripchat.com/", enabled = true),
            ProviderManifest("site.livejasmin", "LiveJasmin", type = ProviderType.WEB_SITE, baseUrl = "https://www.livejasmin.com/", enabled = true),
            ProviderManifest("site.bongacams", "BongaCams", type = ProviderType.WEB_SITE, baseUrl = "https://www.bongacams.com/", enabled = true),
            ProviderManifest("site.camsoda", "CamSoda", type = ProviderType.WEB_SITE, baseUrl = "https://www.camsoda.com/", enabled = true)
        )
    }
}
