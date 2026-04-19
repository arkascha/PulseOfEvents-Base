package org.rustygnome.pulse.base.core.network

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import okhttp3.OkHttpClient
import okhttp3.Request
import org.rustygnome.pulse.base.core.model.PulseAssetIndexEntry
import org.rustygnome.pulse.base.core.model.RemotePulseAsset
import java.io.IOException

class GitHubPulseClient(
    private val owner: String,
    private val repository: String,
    private val userAgent: String = "PulseBase",
    private val httpClient: OkHttpClient = OkHttpClient()
) {
    private val objectMapper = jacksonObjectMapper()

    fun fetchAvailablePulses(versionName: String): List<RemotePulseAsset> {
        val byTag = requestJson("https://api.github.com/repos/$owner/$repository/releases/tags/version-$versionName")
            ?: requestJson("https://api.github.com/repos/$owner/$repository/releases?per_page=10")
                ?.firstMatchingRelease(versionName)
            ?: return emptyList()

        return releaseToAssets(byTag)
    }

    fun download(downloadUrl: String): ByteArray {
        val request = Request.Builder().url(downloadUrl).header("User-Agent", userAgent).build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Unexpected response ${response.code} for $downloadUrl")
            }
            return response.body?.bytes() ?: ByteArray(0)
        }
    }

    private fun requestJson(url: String): JsonNode? {
        val request = Request.Builder().url(url).header("User-Agent", userAgent).build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                return null
            }
            val body = response.body?.string() ?: return null
            return objectMapper.readTree(body)
        }
    }

    private fun releaseToAssets(release: JsonNode): List<RemotePulseAsset> {
        val assets = release.path("assets")
        val pulseAssets = mutableMapOf<String, String>()
        var indexUrl: String? = null

        assets.forEach { asset ->
            val name = asset.path("name").asText()
            when {
                name == "pulses_index.json" -> indexUrl = asset.path("browser_download_url").asText()
                name.endsWith(".pulse") -> pulseAssets[name] = asset.path("browser_download_url").asText()
            }
        }

        val index = indexUrl?.let(::requestIndex).orEmpty()
        val releaseName = release.path("name").asText(release.path("tag_name").asText("unknown"))

        return index.mapNotNull { entry ->
            pulseAssets[entry.filename]?.let { url ->
                RemotePulseAsset(
                    name = entry.name,
                    description = entry.description,
                    releaseName = releaseName,
                    downloadUrl = url
                )
            }
        }
    }

    private fun requestIndex(url: String): List<PulseAssetIndexEntry> {
        val request = Request.Builder().url(url).header("User-Agent", userAgent).build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                return emptyList()
            }
            val body = response.body?.string() ?: return emptyList()
            return objectMapper.readerForListOf(PulseAssetIndexEntry::class.java).readValue(body)
        }
    }

    private fun JsonNode.firstMatchingRelease(versionName: String): JsonNode? =
        firstOrNull { release ->
            val tag = release.path("tag_name").asText()
            tag == versionName || tag == "v$versionName" || tag.contains(versionName)
        }
}
