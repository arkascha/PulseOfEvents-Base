package org.rustygnome.pulse.base.core.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class WebSocketPulseEventSource(
    private val client: OkHttpClient = OkHttpClient()
) {
    fun connect(
        url: String,
        payload: String? = null,
        listener: Listener
    ): Session {
        val request = Request.Builder().url(url).build()
        val socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (!payload.isNullOrBlank()) {
                    webSocket.send(payload)
                }
                listener.onOpen()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                listener.onMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                listener.onClosed(code, reason)
                webSocket.close(code, reason)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                listener.onFailure(t)
            }
        })

        return Session { socket.close(1000, "client-close") }
    }

    fun interface Session {
        fun close()
    }

    interface Listener {
        fun onOpen() = Unit
        fun onMessage(message: String)
        fun onClosed(code: Int, reason: String) = Unit
        fun onFailure(error: Throwable)
    }
}
