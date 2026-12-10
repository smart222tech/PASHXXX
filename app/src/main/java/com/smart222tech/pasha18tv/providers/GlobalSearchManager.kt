package com.smart222tech.pasha18tv.providers

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import java.net.URLEncoder

class GlobalSearchManager(private val providerManager: ProviderManager) {
    suspend fun search(query: String, timeoutMs: Long = 8000): List<ProviderSearchResult> {
        val clean = query.trim()
        if (clean.isBlank()) return emptyList()
        val activeSites = providerManager.enabled().filter { it.type == ProviderType.WEB_SITE }
        return coroutineScope {
            activeSites.map { provider ->
                async(Dispatchers.IO) {
                    withTimeoutOrNull(timeoutMs) {
                        val host = java.net.URI(provider.baseUrl).host ?: return@withTimeoutOrNull null
                        val q = URLEncoder.encode("site:$host $clean", "UTF-8")
                        ProviderSearchResult(
                            id = "${provider.id}:${clean.lowercase()}",
                            title = "Искать «$clean» на ${provider.name}",
                            providerId = provider.id,
                            providerName = provider.name,
                            url = "https://duckduckgo.com/?q=$q",
                            description = "Поиск ограничен доменом ${host}",
                            ageRating = provider.ageRating
                        )
                    }
                }
            }.awaitAll().filterNotNull().distinctBy { it.providerId }
        }
    }
}
