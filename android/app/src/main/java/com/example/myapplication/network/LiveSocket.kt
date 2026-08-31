package com.example.myapplication.network
import okhttp3.*
import okio.ByteString

class LiveSocketClient {
    private val client = OkHttpClient()
    private lateinit var webSocket: WebSocket
    fun connect(){
        val request = Request.Builder().url("ws://10.0.2.2:8000/ws").build()
        webSocket = client.newWebSocket(request, object: WebSocketListener(){
            override fun onOpen(webSocket: WebSocket, response: Response){
                println("Connected websocket!")
            }
            override fun onMessage(webSocket: WebSocket, text: String){
                println("has connected to websocket")
            }
            override fun onFailure(webSocket:WebSocket, t: Throwable, response: Response?){
                println("Error: ${t.message}")
            }
        })
    }
    fun disconnet(){
        if(:: webSocket.isInitialized) {webSocket.close(1000, "user closed connection")
    }}
    private fun handleIncomingMessage(message: String){
            println("💬 Message: $message")}
    }