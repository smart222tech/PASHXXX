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
            ProviderManifest("site.camsoda", "CamSoda", type = ProviderType.WEB_SITE, baseUrl = "https://www.camsoda.com/", enabled = true),
            ProviderManifest("site.pornav", "PornAv", type = ProviderType.WEB_SITE, baseUrl = "https://pornav.net/", enabled = true),
            ProviderManifest("site.gofucker", "GoFucker", type = ProviderType.WEB_SITE, baseUrl = "https://gofucker.com/", enabled = true),
            ProviderManifest("site.videohd", "VideoHD", type = ProviderType.WEB_SITE, baseUrl = "https://videohd.net/", enabled = true),
            ProviderManifest("site.tuberbit", "TuberBit", type = ProviderType.WEB_SITE, baseUrl = "https://tuberbit.com/", enabled = true),
            ProviderManifest("site.sexeitube", "Sexei.TUBE", type = ProviderType.WEB_SITE, baseUrl = "https://sexei.tube/", enabled = true),
            ProviderManifest("site.puss8", "Puss8", type = ProviderType.WEB_SITE, baseUrl = "https://puss8.com/", enabled = true),
            ProviderManifest("site.befuck", "BeFuck", type = ProviderType.WEB_SITE, baseUrl = "https://befuck.net/", enabled = true),
            ProviderManifest("site.yousexme", "YouSexMe", type = ProviderType.WEB_SITE, baseUrl = "https://yousex.me/", enabled = true),
            ProviderManifest("site.sexyfuck", "SexyFuck", type = ProviderType.WEB_SITE, baseUrl = "https://sexyfuck.net/", enabled = true),
            ProviderManifest("site.yvideos", "YouVideos", type = ProviderType.WEB_SITE, baseUrl = "https://youvideos.net/", enabled = true),
            ProviderManifest("site.fuck55", "Fuck55", type = ProviderType.WEB_SITE, baseUrl = "https://fuck55.net/", enabled = true),
            ProviderManifest("site.wiz69", "Wiz69", type = ProviderType.WEB_SITE, baseUrl = "https://wiz69.com/", enabled = true),
            ProviderManifest("site.fuckass", "FuckAss", type = ProviderType.WEB_SITE, baseUrl = "https://fuckass.net/", enabled = true),
            ProviderManifest("site.pornday", "PornDay", type = ProviderType.WEB_SITE, baseUrl = "https://pornday.net/", enabled = true),
            ProviderManifest("site.sexutv", "SexUTV", type = ProviderType.WEB_SITE, baseUrl = "https://sexu.tv/", enabled = true),
            ProviderManifest("site.babe8", "Babe8", type = ProviderType.WEB_SITE, baseUrl = "https://babe8.net/", enabled = true),
            ProviderManifest("site.tubebz", "TubeBZ", type = ProviderType.WEB_SITE, baseUrl = "https://tube.bz/", enabled = true),
            ProviderManifest("site.vid123", "Vid123", type = ProviderType.WEB_SITE, baseUrl = "https://vid123.net/", enabled = true),
            ProviderManifest("site.bootyblush", "Bootyblush", type = ProviderType.WEB_SITE, baseUrl = "https://bootyblush.com/", enabled = true),
            ProviderManifest("site.amateurporn", "AmateurPorn.co", type = ProviderType.WEB_SITE, baseUrl = "https://amateurporn.co/", enabled = true),
            ProviderManifest("site.homefuck", "HomeFuck.org", type = ProviderType.WEB_SITE, baseUrl = "https://homefuck.org/", enabled = true),
            ProviderManifest("site.bumskino", "Bumskino.cc", type = ProviderType.WEB_SITE, baseUrl = "https://bumskino.cc/", enabled = true),
            ProviderManifest("site.porno24", "Porno24.to", type = ProviderType.WEB_SITE, baseUrl = "https://porno24.to/", enabled = true),
            ProviderManifest("site.nastynuggets", "NastyNuggets.to", type = ProviderType.WEB_SITE, baseUrl = "https://nastynuggets.to/", enabled = true),
            ProviderManifest("site.pornogusto", "PornoGusto.com", type = ProviderType.WEB_SITE, baseUrl = "https://pornogusto.com/", enabled = true),
            ProviderManifest("site.pornogott", "PornoGott.com", type = ProviderType.WEB_SITE, baseUrl = "https://pornogott.com/", enabled = true),
            ProviderManifest("site.xguru", "xguru.cc", type = ProviderType.WEB_SITE, baseUrl = "https://xguru.cc/", enabled = true),
            ProviderManifest("site.pornhd", "PornHD", type = ProviderType.WEB_SITE, baseUrl = "https://pornhd.com/", enabled = true),
            ProviderManifest("site.youjizz", "YouJizz", type = ProviderType.WEB_SITE, baseUrl = "https://youjizz.com/", enabled = true),
            ProviderManifest("site.perfectgirls", "PerfectGirls", type = ProviderType.WEB_SITE, baseUrl = "https://perfectgirls.net/", enabled = true),
            ProviderManifest("site.cliphunter", "ClipHunter", type = ProviderType.WEB_SITE, baseUrl = "https://cliphunter.com/", enabled = true),
            ProviderManifest("site.keezmovies", "KeezMovies", type = ProviderType.WEB_SITE, baseUrl = "https://keezmovies.com/", enabled = true),
            ProviderManifest("site.pornone", "PornOne", type = ProviderType.WEB_SITE, baseUrl = "https://pornone.com/", enabled = true),
            ProviderManifest("site.viptube", "VipTube", type = ProviderType.WEB_SITE, baseUrl = "https://viptube.com/", enabled = true),
            ProviderManifest("site.amateurarchiver", "AmateurArchiver", type = ProviderType.WEB_SITE, baseUrl = "https://amateurarchiver.com/", enabled = true),
            ProviderManifest("site.xtapes", "Xtapes.to", type = ProviderType.WEB_SITE, baseUrl = "https://xtapes.to/", enabled = true),
            ProviderManifest("site.mydirtyhobby", "MyDirtyHobby", type = ProviderType.WEB_SITE, baseUrl = "https://mydirtyhobby.com/", enabled = true),
            ProviderManifest("site.watchporn", "WatchPorn", type = ProviderType.WEB_SITE, baseUrl = "https://watchporn.to/", enabled = true),
            ProviderManifest("site.mdh", "MDH.to", type = ProviderType.WEB_SITE, baseUrl = "https://mdh.to/", enabled = true),
            ProviderManifest("site.gofuckernet", "GoFucker (.net)", type = ProviderType.WEB_SITE, baseUrl = "https://gofucker.net/", enabled = true),
            ProviderManifest("site.befuckme", "BeFuck (.me)", type = ProviderType.WEB_SITE, baseUrl = "https://befuck.me/", enabled = true),
            ProviderManifest("site.watchporncom", "WatchPorn (.com)", type = ProviderType.WEB_SITE, baseUrl = "https://watchporn.com/", enabled = true),
            ProviderManifest("pending.5moviesporn", "5MoviesPorn", description = "Нужен подтверждённый URL", type = ProviderType.UNRESOLVED, baseUrl = "", enabled = false),
            ProviderManifest("pending.hornyporn", "HornyPorn", description = "Нужен подтверждённый URL", type = ProviderType.UNRESOLVED, baseUrl = "", enabled = false),
            ProviderManifest("pending.homemadeporno", "HomeMadePorno", description = "Нужен подтверждённый URL", type = ProviderType.UNRESOLVED, baseUrl = "", enabled = false),
            ProviderManifest("pending.homepornmovies", "HomePornMovies", description = "Нужен подтверждённый URL", type = ProviderType.UNRESOLVED, baseUrl = "", enabled = false),
            ProviderManifest("pending.homepornotube", "HomePornoTube", description = "Нужен подтверждённый URL", type = ProviderType.UNRESOLVED, baseUrl = "", enabled = false),
            ProviderManifest("pending.pornkinox", "PornKinoX", description = "Нужен подтверждённый URL", type = ProviderType.UNRESOLVED, baseUrl = "", enabled = false),
            ProviderManifest("pending.watchmdh", "WatchMDH", description = "Нужен подтверждённый URL", type = ProviderType.UNRESOLVED, baseUrl = "", enabled = false)
        )
    }
}
