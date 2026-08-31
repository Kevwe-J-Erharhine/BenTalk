package com.example.myapplication.network

import android.util.Log
import okhttp3.*
import okio.ByteString
import java.util.concurrent.TimeUnit

/**
 * A reusable WebSocket manager for the app.
 */
class WebSocketManager(
    private val baseUrl: String = "ws://10.0.2.2:8000/ws" // replace with your server endpoint
) {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .pingInterval(15, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var isConnected = false

    var listener: WebSocketListener? = null

    /**
     * Connect to the WebSocket server
     */
    fun connect() {
        if (isConnected) {
            Log.d("WebSocketManager", "Already connected")
            return
        }

        val request = Request.Builder()
            .url(baseUrl)
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                super.onOpen(ws, response)
                isConnected = true
                Log.d("WebSocketManager", "Connected to WebSocket")
                listener?.onOpen(ws, response)
            }

            override fun onMessage(ws: WebSocket, text: String) {
                super.onMessage(ws, text)
                Log.d("WebSocketManager", "Message received: $text")
                listener?.onMessage(ws, text)
            }

            override fun onMessage(ws: WebSocket, bytes: ByteString) {
                super.onMessage(ws, bytes)
                Log.d("WebSocketManager", "Byte message received: $bytes")
                listener?.onMessage(ws, bytes)
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                super.onClosing(ws, code, reason)
                Log.d("WebSocketManager", "Closing: $code / $reason")
                listener?.onClosing(ws, code, reason)
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                super.onClosed(ws, code, reason)
                isConnected = false
                Log.d("WebSocketManager", "Closed: $code / $reason")
                listener?.onClosed(ws, code, reason)
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                super.onFailure(ws, t, response)
                isConnected = false
                Log.e("WebSocketManager", "Failure: ${t.message}", t)
                listener?.onFailure(ws, t, response)
            }
        })
    }

    /**
     * Disconnect the WebSocket
     */
    fun disconnect(code: Int = 1000, reason: String = "Normal Closure") {
        webSocket?.close(code, reason)
        webSocket = null
        isConnected = false
    }

    /**
     * Send a text message over the WebSocket
     */
    fun sendMessage(message: String) {
        if (isConnected) {
            webSocket?.send(message)
        } else {
            Log.e("WebSocketManager", "Cannot send message, WebSocket not connected")
        }
    }

    /**
     * Send a binary message over the WebSocket
     */
    fun sendMessage(bytes: ByteString) {
        if (isConnected) {
            webSocket?.send(bytes)
        } else {
            Log.e("WebSocketManager", "Cannot send message, WebSocket not connected")
        }
    }
}
