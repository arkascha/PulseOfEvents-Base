package org.rustygnome.pulse.base.core.network

import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.IOException

class GitHubPulseClientTest {
    @Test
    fun `loads release index and pulse assets`() {
        MockWebServer().use { server ->
            val indexUrl = server.url("/index.json")
            val pulseUrl = server.url("/market.pulse")

            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """
                    {
                      "name": "Version 1.0",
                      "tag_name": "version-1.0",
                      "assets": [
                        {"name":"pulses_index.json","browser_download_url":"$indexUrl"},
                        {"name":"market.pulse","browser_download_url":"$pulseUrl"}
                      ]
                    }
                    """.trimIndent()
                )
            )
            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """
                    [
                      {"filename":"market.pulse","name":"Market","description":"Live trades"}
                    ]
                    """.trimIndent()
                )
            )

            val client = GitHubPulseClient(
                owner = "owner",
                repository = "repo",
                httpClient = rewriteApiRequests(server)
            )

            val pulses = client.fetchAvailablePulses("1.0")

            assertEquals(1, pulses.size)
            assertEquals("Market", pulses.single().name)
            assertEquals(pulseUrl.toString(), pulses.single().downloadUrl)
        }
    }

    private fun rewriteApiRequests(server: MockWebServer): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                val rewritten = request.newBuilder()
                    .url(server.url(request.url.encodedPath + request.url.encodedQuery.orEmpty().let { if (it.isBlank()) "" else "?$it" }))
                    .build()
                chain.proceed(rewritten)
            }
            .build()
}
