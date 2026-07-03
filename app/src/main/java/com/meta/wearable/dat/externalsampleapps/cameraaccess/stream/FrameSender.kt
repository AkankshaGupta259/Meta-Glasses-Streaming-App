package com.meta.wearable.dat.externalsampleapps.cameraaccess.stream

import android.graphics.Bitmap
import android.util.Log
import okhttp3.*
import okio.ByteString
import java.io.ByteArrayOutputStream
import org.json.JSONObject
import com.meta.wearable.dat.externalsampleapps.cameraaccess.tts.TTSManager

object FrameSender {

    private const val TAG = "FrameSender"

    private var initialized = false
    private var socket: WebSocket? = null


    private var connected = false


    private var frameCounter = 0

    fun connect(serverIp: String, port: Int = 8765) {
        val client = OkHttpClient()

        val request = Request.Builder()
            .url("ws://$serverIp:$port")
            .build()

        if (initialized) return
        initialized = true

        socket = client.newWebSocket(request, object : WebSocketListener() {

            override fun onOpen(webSocket: WebSocket, response: Response) {
                connected = true
                Log.d(TAG, "Connected to backend")
            }

            override fun onMessage(
                webSocket: WebSocket,
                text: String
            ) {
                try {
                    val json = JSONObject(text)

                    val type = json.getString("type")

                    if (type == "tts") {
                        val word = json.getString("text")
                        val confidence = json.getDouble("confidence")

                        Log.d(TAG, "Received prediction: $word ($confidence)")

                        TTSManager.speak(word)
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "Failed to parse backend message", e)
                }
            }

            override fun onFailure(
                webSocket: WebSocket,
                t: Throwable,
                response: Response?
            ) {
                connected = false
                Log.e(TAG, "WebSocket failure", t)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                connected = false
                Log.d(TAG, "WebSocket closed")
            }
        })
    }

    fun send(bitmap: Bitmap) {
        if (!connected) return

        //frameCounter++

        // send every 3rd frame (24fps -> ~8fps)
        //if (frameCounter % 3 != 0) return

        val resized = Bitmap.createScaledBitmap(bitmap, 640, 360, true)

        val stream = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 70, stream)

        val bytes = stream.toByteArray()

        socket?.send(ByteString.of(*bytes))
    }
}