package com.example.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

object NusaMartLocalWebServer {
    private const val TAG = "NusaMartWebServer"
    private const val DEFAULT_PORT = 8765

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var serverSocket: ServerSocket? = null

    @Volatile
    var boundPort: Int = DEFAULT_PORT
        private set

    @Volatile
    private var appContext: Context? = null

    @Volatile
    var liveCatalogJsonProvider: () -> String = { """{"products":[],"ordersCount":0,"usersCount":0}""" }

    fun ensureStarted(context: Context): Int {
        appContext = context.applicationContext
        val existing = serverSocket
        if (existing != null && !existing.isClosed) {
            return boundPort
        }
        synchronized(this) {
            val current = serverSocket
            if (current != null && !current.isClosed) return boundPort

            val socket = runCatching { ServerSocket(DEFAULT_PORT) }
                .getOrElse { ServerSocket(0) }
            serverSocket = socket
            boundPort = socket.localPort

            scope.launch {
                while (!socket.isClosed) {
                    try {
                        val client = socket.accept()
                        launch { handleClient(client) }
                    } catch (e: Exception) {
                        if (!socket.isClosed) {
                            Log.w(TAG, "Accept error: ${e.message}")
                        }
                    }
                }
            }
            return boundPort
        }
    }

    fun getLocalBrowserUrl(context: Context): String {
        val port = ensureStarted(context)
        return "http://127.0.0.1:$port/"
    }

    fun getLanBrowserUrl(context: Context): String? {
        val port = ensureStarted(context)
        val ip = findLocalIpv4Address() ?: return null
        return "http://$ip:$port/"
    }

    fun openInBrowser(context: Context) {
        val url = getLocalBrowserUrl(context)
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Log.e(TAG, "Unable to launch browser for $url", it)
        }
    }

    suspend fun prepareShareableWebHtmlFile(context: Context): File? = withContext(Dispatchers.IO) {
        runCatching {
            val shareDir = File(context.cacheDir, "web_share").apply { mkdirs() }
            val dest = File(shareDir, "NusaMart-MarketPlace-Browser.html")
            context.assets.open("nusamart_web.html").use { input ->
                dest.outputStream().use { out -> input.copyTo(out) }
            }
            dest
        }.getOrNull()
    }

    suspend fun shareWebHtmlFile(context: Context): Boolean {
        val htmlFile = prepareShareableWebHtmlFile(context) ?: return false
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                htmlFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/html"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "NusaMart MarketPlace — Versi Browser (HTML)")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Buka file NusaMart-MarketPlace-Browser.html ini langsung di Chrome, Safari, atau browser HP/Laptop Anda!"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Kirim Aplikasi Browser NusaMart (.html)"))
            true
        }.getOrDefault(false)
    }

    private fun handleClient(client: Socket) {
        client.use { socket ->
            socket.soTimeout = 5000
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val requestLine = reader.readLine() ?: return
            val parts = requestLine.split(" ")
            val rawPath = parts.getOrNull(1)?.substringBefore("?") ?: "/"
            val ctx = appContext ?: return

            when (rawPath) {
                "/", "/index.html" -> {
                    val bytes = ctx.assets.open("nusamart_web.html").use { it.readBytes() }
                    writeHttpResponse(socket, "200 OK", "text/html; charset=utf-8", bytes)
                }
                "/bg.jpg" -> {
                    val bytes = ctx.resources.openRawResource(R.drawable.img_market_scenery_bg_1797247574141).use {
                        it.readBytes()
                    }
                    writeHttpResponse(socket, "200 OK", "image/jpeg", bytes)
                }
                "/api/catalog" -> {
                    val json = liveCatalogJsonProvider().toByteArray(Charsets.UTF_8)
                    writeHttpResponse(socket, "200 OK", "application/json; charset=utf-8", json)
                }
                else -> {
                    val notFound = "<h1>404 - Halaman Tidak Ditemukan</h1>".toByteArray(Charsets.UTF_8)
                    writeHttpResponse(socket, "404 Not Found", "text/html; charset=utf-8", notFound)
                }
            }
        }
    }

    private fun writeHttpResponse(
        socket: Socket,
        status: String,
        contentType: String,
        body: ByteArray
    ) {
        val out = socket.getOutputStream()
        val headers = buildString {
            append("HTTP/1.1 $status\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${body.size}\r\n")
            append("Access-Control-Allow-Origin: *\r\n")
            append("Cache-Control: no-cache\r\n")
            append("Connection: close\r\n\r\n")
        }.toByteArray(Charsets.US_ASCII)
        out.write(headers)
        out.write(body)
        out.flush()
    }

    private fun findLocalIpv4Address(): String? {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                val addrs = intf.inetAddresses
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        val host = addr.hostAddress
                        if (!host.isNullOrBlank() && !host.startsWith("127.")) {
                            return host
                        }
                    }
                }
            }
            null
        }.getOrNull()
    }
}
