package com.example.websocketandroid

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket

class MainActivity : AppCompatActivity() {

    private lateinit var websocketListener: WebsocketListener
    private lateinit var viewModel: MainViewModel
    private lateinit var okHttpClient: OkHttpClient
    private var webSocket: WebSocket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnConnect = findViewById<Button>(R.id.btnConnect)
        val btnDisconnect = findViewById<Button>(R.id.btnDisconnect)
        val btnSend = findViewById<Button>(R.id.btnSend)
        val edtMessage = findViewById<EditText>(R.id.edtMessage)
        val tvMessage = findViewById<TextView>(R.id.tvMessage)


        okHttpClient = OkHttpClient()

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        websocketListener = WebsocketListener(viewModel)

        viewModel.socketStatus.observe(this) { connected ->
            tvMessage.text = if (connected) "Connected" else "Disconnected"
        }

        var textLog = ""

        viewModel.message.observe(this) {
            textLog += "${if (it.first) "You:" else "Other:"} ${it.second}\n"
            tvMessage.text = textLog
        }

        btnConnect.setOnClickListener {
            webSocket = okHttpClient.newWebSocket(createRequest(), websocketListener)
        }

        btnDisconnect.setOnClickListener {
            webSocket?.close(1000, "Manually closed")
        }

        btnSend.setOnClickListener {
            val msg = edtMessage.text.toString()

            if (msg.isNotEmpty()) {
                webSocket?.send(msg)
                viewModel.setMessage(Pair(true, msg))
                edtMessage.text.clear()
            } else {
                Toast.makeText(this, "Enter a message", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun createRequest(): Request {
        val webSocketUrl =
            "wss://s15478.nyc1.piesocket.com/v3/1?api_key=sdJevqBAihSkXCNfBetc9sOGd7GweH8E3ACrBWfe&notify_self=1"

        return Request.Builder().url(webSocketUrl).build()
    }
}
