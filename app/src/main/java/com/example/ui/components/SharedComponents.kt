package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ChatMessage
import com.example.model.LiveSupportMessage
import com.example.model.NusaMartConstants
import com.example.model.User
import com.example.model.UserRole
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.AquaGreen
import com.example.ui.theme.AquaGreenBorder
import com.example.ui.theme.AquaGreenDeep
import com.example.ui.theme.AquaGreenSoft
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue700
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical50
import com.example.ui.theme.Botanical700
import com.example.ui.theme.Cream50
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Forest700
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate500
import com.example.ui.theme.nusaBorderColor
import com.example.ui.theme.nusaCardAltColor
import com.example.ui.theme.nusaCardColor
import com.example.ui.theme.nusaMutedColor
import com.example.ui.theme.nusaTitleColor
import com.example.viewmodel.AppToast
import com.example.viewmodel.ToastType
import com.example.web.NusaMartLocalWebServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }
}

fun persistPickedImageUri(context: Context, uri: Uri): String {
    runCatching {
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val copiedUri = runCatching {
        val mediaDir = File(context.filesDir, "nusamart_media").apply { mkdirs() }
        val destFile = File(mediaDir, "media_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output -> input.copyTo(output) }
        }
        if (destFile.exists() && destFile.length() > 0L) Uri.fromFile(destFile).toString() else null
    }.getOrNull()
    return copiedUri ?: uri.toString()
}

suspend fun prepareShareableApkFile(context: Context): File? = withContext(Dispatchers.IO) {
    runCatching {
        val sourceApk = File(context.applicationInfo.sourceDir)
        if (!sourceApk.exists()) return@runCatching null
        val shareDir = File(context.cacheDir, "apk_share").apply { mkdirs() }
        val destApk = File(shareDir, "NusaMart-MarketPlace-v1.0.apk")
        sourceApk.copyTo(destApk, overwrite = true)
        destApk
    }.getOrNull()
}

suspend fun shareApkToOtherDevice(context: Context): Boolean {
    val apkFile = prepareShareableApkFile(context) ?: return false
    return runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "NusaMart MarketPlace APK")
            putExtra(
                Intent.EXTRA_TEXT,
                "Install aplikasi NusaMart MarketPlace (Android APK) atau akses langsung di iOS via ${NusaMartConstants.IOS_AUTO_DOWNLOAD_URL}"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Kirim File APK NusaMart ke Perangkat Lain"))
        true
    }.getOrDefault(false)
}

suspend fun shareIosWebClipProfile(context: Context): Boolean {
    val profileFile = withContext(Dispatchers.IO) {
        runCatching {
            val iosDir = File(context.cacheDir, "ios_share").apply { mkdirs() }
            val dest = File(iosDir, "NusaMart-MarketPlace-iOS.mobileconfig")
            val plist = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
                <plist version="1.0">
                <dict>
                    <key>PayloadContent</key>
                    <array>
                        <dict>
                            <key>FullScreen</key>
                            <true/>
                            <key>IsRemovable</key>
                            <true/>
                            <key>Label</key>
                            <string>NusaMart</string>
                            <key>PayloadDescription</key>
                            <string>Pasang aplikasi NusaMart MarketPlace di iPhone dan iPad</string>
                            <key>PayloadDisplayName</key>
                            <string>NusaMart MarketPlace iOS</string>
                            <key>PayloadIdentifier</key>
                            <string>com.aistudio.nusamart.webclip</string>
                            <key>PayloadType</key>
                            <string>com.apple.webClip.managed</string>
                            <key>PayloadUUID</key>
                            <string>9B2F4A1E-7C3D-4F11-9D2B-8E7A6B5C4D3E</string>
                            <key>PayloadVersion</key>
                            <integer>1</integer>
                            <key>Precomposed</key>
                            <true/>
                            <key>URL</key>
                            <string>${NusaMartConstants.SHARED_APP_URL}</string>
                        </dict>
                    </array>
                    <key>PayloadDisplayName</key>
                    <string>NusaMart MarketPlace (iOS App)</string>
                    <key>PayloadIdentifier</key>
                    <string>com.aistudio.nusamart.profile</string>
                    <key>PayloadRemovalDisallowed</key>
                    <false/>
                    <key>PayloadType</key>
                    <string>Configuration</string>
                    <key>PayloadUUID</key>
                    <string>4A1E9B2F-3D7C-4F11-8E7A-9D2B6B5C4D3F</string>
                    <key>PayloadVersion</key>
                    <integer>1</integer>
                </dict>
                </plist>
            """.trimIndent()
            dest.writeText(plist)
            dest
        }.getOrNull()
    } ?: return false

    return runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", profileFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/x-apple-aspen-config"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Installer NusaMart iOS (.mobileconfig)")
            putExtra(Intent.EXTRA_TEXT, "Buka langsung di iPhone/iPad atau kunjungi ${NusaMartConstants.IOS_AUTO_DOWNLOAD_URL} untuk otomatis mengunduh NusaMart iOS.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Kirim Installer iOS NusaMart"))
        true
    }.getOrDefault(false)
}

@Composable
fun NusaMartAppLogo(
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Logo Aplikasi NusaMart",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AppDownloadShareDialog(
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var isPreparingApk by remember { mutableStateOf(false) }
    var isPreparingWeb by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val localBrowserUrl = remember { NusaMartLocalWebServer.getLocalBrowserUrl(context) }
    val lanBrowserUrl = remember { NusaMartLocalWebServer.getLanBrowserUrl(context) }
    val activeShareBrowserUrl = lanBrowserUrl ?: NusaMartConstants.SHARED_APP_URL

    val saveApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { destUri ->
        if (destUri != null) {
            scope.launch {
                isPreparingApk = true
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val src = File(context.applicationInfo.sourceDir)
                        context.contentResolver.openOutputStream(destUri)?.use { out ->
                            src.inputStream().use { input -> input.copyTo(out) }
                        }
                        true
                    }.getOrDefault(false)
                }
                isPreparingApk = false
                val msg = if (ok) {
                    "File NusaMart-MarketPlace-v1.0.apk berhasil disimpan ke penyimpanan perangkat."
                } else {
                    "Gagal menyimpan file APK."
                }
                statusMessage = msg
                onFeedback(msg)
            }
        }
    }

    val saveWebHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { destUri ->
        if (destUri != null) {
            scope.launch {
                isPreparingWeb = true
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.assets.open("nusamart_web.html").use { input ->
                            context.contentResolver.openOutputStream(destUri)?.use { out ->
                                input.copyTo(out)
                            }
                        }
                        true
                    }.getOrDefault(false)
                }
                isPreparingWeb = false
                val msg = if (ok) {
                    "File Web NusaMart-MarketPlace-Browser.html berhasil disimpan! Dapat dibuka langsung di browser HP/Laptop mana saja."
                } else {
                    "Gagal menyimpan file Web (.html)."
                }
                statusMessage = msg
                onFeedback(msg)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Botanical200),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 660.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        NusaMartAppLogo(size = 44.dp)
                        Column {
                            Text("Akses Browser, APK & iOS", style = MaterialTheme.typography.titleMedium, color = Forest950)
                            Text("Web Browser • Android (.APK) • iOS • Semua Perangkat", fontSize = 11.sp, color = Botanical700)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                if (statusMessage != null) {
                    Surface(
                        color = Botanical100,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Forest700.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusMessage.orEmpty(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Forest950,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Web Browser Access (Local, LAN Wi-Fi, Standalone HTML, Cloud URL)
                Surface(
                    color = AquaGreenSoft.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, AquaGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = AquaGreenDeep)
                            Text("Versi Web Browser (HP, PC, Laptop, iOS)", style = MaterialTheme.typography.labelLarge, color = Forest950)
                        }
                        Text(
                            text = "Buka NusaMart langsung di Chrome, Safari, Edge, atau browser apa pun. Perangkat lain di Wi-Fi yang sama atau via file .html juga dapat langsung mengakses aplikasi.",
                            fontSize = 11.sp,
                            color = Forest950
                        )
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AquaGreenBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lanBrowserUrl != null) "Link Wi-Fi / LAN Semua Perangkat:" else "Link Browser Lokal Perangkat Ini:",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AquaGreenDeep
                                    )
                                    Text(
                                        text = lanBrowserUrl ?: localBrowserUrl,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = Forest950,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(activeShareBrowserUrl))
                                        val msg = "Link browser $activeShareBrowserUrl disalin."
                                        statusMessage = msg
                                        onFeedback(msg)
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin Link Browser", tint = AquaGreenDeep, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Button(
                            onClick = {
                                NusaMartLocalWebServer.openInBrowser(context)
                                val msg = "Membuka NusaMart di Browser ($localBrowserUrl)..."
                                statusMessage = msg
                                onFeedback(msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AquaGreenDeep),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_in_browser_button")
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Buka NusaMart di Browser Sekarang", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isPreparingWeb = true
                                        val ok = NusaMartLocalWebServer.shareWebHtmlFile(context)
                                        isPreparingWeb = false
                                        val msg = if (ok) {
                                            "File Web NusaMart-MarketPlace-Browser.html siap dikirim ke semua perangkat."
                                        } else {
                                            "Gagal menyiapkan file Web (.html)."
                                        }
                                        statusMessage = msg
                                        onFeedback(msg)
                                    }
                                },
                                enabled = !isPreparingWeb,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AquaGreenDeep),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("share_web_html_button")
                            ) {
                                if (isPreparingWeb) {
                                    CircularProgressIndicator(modifier = Modifier.size(15.dp), color = AquaGreenDeep, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = AquaGreenDeep, modifier = Modifier.size(15.dp))
                                }
                                Spacer(Modifier.width(4.dp))
                                Text("Kirim Web (.html)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AquaGreenDeep)
                            }
                            OutlinedButton(
                                onClick = { saveWebHtmlLauncher.launch("NusaMart-MarketPlace-Browser.html") },
                                enabled = !isPreparingWeb,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AquaGreenDeep),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_web_html_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = AquaGreenDeep, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Simpan Web (.html)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AquaGreenDeep)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val shareLink = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Akses Aplikasi NusaMart MarketPlace via Browser dari perangkat mana saja:\n" +
                                            (if (lanBrowserUrl != null) "• Link Wi-Fi/Jaringan Lokal: $lanBrowserUrl\n" else "") +
                                            "• Link Web Online: ${NusaMartConstants.SHARED_APP_URL}"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareLink, "Bagikan Link Browser NusaMart"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Forest700),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("share_browser_link_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Forest800, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bagikan Link Akses Browser (Wi-Fi / Online)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest800)
                        }
                    }
                }

                // Android APK Direct Share & Export
                Surface(
                    color = Botanical50,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Botanical200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Android, contentDescription = null, tint = Forest800)
                            Text("Android • Kirim File .APK ke Perangkat Lain", style = MaterialTheme.typography.labelLarge, color = Forest950)
                        }
                        Text(
                            text = "Kirim langsung installer NusaMart-MarketPlace-v1.0.apk lewat WhatsApp, Bluetooth, Quick Share, Telegram, atau simpan ke File Manager.",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        isPreparingApk = true
                                        val ok = shareApkToOtherDevice(context)
                                        isPreparingApk = false
                                        val msg = if (ok) {
                                            "File NusaMart-MarketPlace-v1.0.apk siap dikirim ke perangkat lain."
                                        } else {
                                            "Tidak dapat menyiapkan file APK untuk dikirim."
                                        }
                                        statusMessage = msg
                                        onFeedback(msg)
                                    }
                                },
                                enabled = !isPreparingApk,
                                colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("share_apk_button")
                            ) {
                                if (isPreparingApk) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(5.dp))
                                Text("Kirim APK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { saveApkLauncher.launch("NusaMart-MarketPlace-v1.0.apk") },
                                enabled = !isPreparingApk,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Forest700),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_apk_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = Forest800, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Simpan APK", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Forest800)
                            }
                        }
                    }
                }

                // iOS & Cross-Device Direct Website Auto-Download
                Surface(
                    color = Blue50,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Blue700.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = Blue700)
                            Text("iOS (iPhone/iPad) • Download Otomatis via Website", style = MaterialTheme.typography.labelLarge, color = Blue700)
                        }
                        Text(
                            text = "Pengguna iOS langsung masuk ke website resmi NusaMart untuk unduh otomatis & pemasangan aplikasi ke layar utama iPhone/iPad tanpa langkah rumit.",
                            fontSize = 11.sp,
                            color = Forest950
                        )
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Botanical200),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = NusaMartConstants.IOS_AUTO_DOWNLOAD_URL,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = Forest950,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(NusaMartConstants.IOS_AUTO_DOWNLOAD_URL))
                                        val msg = "Tautan unduh otomatis iOS disalin."
                                        statusMessage = msg
                                        onFeedback(msg)
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin Tautan iOS", tint = Blue700, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Button(
                            onClick = {
                                openExternalUrl(context, NusaMartConstants.IOS_AUTO_DOWNLOAD_URL)
                                val msg = "Membuka website resmi NusaMart untuk download otomatis iOS..."
                                statusMessage = msg
                                onFeedback(msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Blue700),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_ios_link_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Download iOS Otomatis (Buka Website)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val ok = shareIosWebClipProfile(context)
                                        val msg = if (ok) {
                                            "Installer iOS (.mobileconfig) siap dibuka/dikirim ke iPhone/iPad."
                                        } else {
                                            "Gagal membuat profil installer iOS."
                                        }
                                        statusMessage = msg
                                        onFeedback(msg)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Blue700),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("share_ios_profile_button")
                            ) {
                                Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = Blue700, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Installer iOS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Blue700)
                            }
                            OutlinedButton(
                                onClick = {
                                    val sendLink = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Download langsung NusaMart MarketPlace di iOS & semua perangkat:\n${NusaMartConstants.IOS_AUTO_DOWNLOAD_URL}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(sendLink, "Kirim Link Download iOS"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Blue700),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("share_ios_link_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Blue700, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Kirim Link iOS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Blue700)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EcoStoreBackdropContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) Forest950 else Botanical100)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_market_scenery_bg_1797247574141),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (isDark) 0.24f else 0.34f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Forest950.copy(alpha = 0.86f),
                                DarkSurface.copy(alpha = 0.78f),
                                DarkSurfaceVariant.copy(alpha = 0.76f),
                                Forest950.copy(alpha = 0.88f)
                            )
                        } else {
                            listOf(
                                AquaGreen.copy(alpha = 0.14f),
                                Botanical100.copy(alpha = 0.68f),
                                Cream50.copy(alpha = 0.72f),
                                AquaGreenSoft.copy(alpha = 0.56f)
                            )
                        }
                    )
                )
        )
        content()
    }
}

@Composable
fun NusaMartToastOverlay(
    toast: AppToast?,
    onDismiss: () -> Unit
) {
    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(if (toast.type == ToastType.GOOGLE_OTP) 12000L else 4000L)
            onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = toast != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            if (toast != null) {
                val bgColor = when (toast.type) {
                    ToastType.INFO -> Forest950
                    ToastType.WARNING -> Amber900
                    ToastType.ERROR -> Rose600
                    ToastType.GOOGLE_OTP -> Color.White
                }
                val titleColor = when (toast.type) {
                    ToastType.GOOGLE_OTP -> Blue700
                    else -> AquaGreen
                }
                val bodyColor = if (toast.type == ToastType.GOOGLE_OTP) Forest950 else Color.White
                val borderStroke = if (toast.type == ToastType.GOOGLE_OTP) {
                    BorderStroke(2.dp, Blue700)
                } else {
                    BorderStroke(1.dp, AquaGreenBorder.copy(alpha = 0.45f))
                }

                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 10.dp,
                    border = borderStroke,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = toast.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = titleColor
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = toast.message,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = if (toast.type == ToastType.GOOGLE_OTP) FontFamily.Monospace else null,
                                fontWeight = if (toast.type == ToastType.GOOGLE_OTP) FontWeight.Bold else FontWeight.Normal,
                                color = bodyColor
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup notifikasi",
                                tint = bodyColor.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NusaMartWorkspaceTopBar(
    user: User,
    subtitle: String,
    onLogout: () -> Unit,
    onOpenDrawer: (() -> Unit)? = null,
    unreadNotificationsCount: Int = 0,
    onOpenNotifications: (() -> Unit)? = null,
    onOpenLiveChat: (() -> Unit)? = null,
    onOpenReport: (() -> Unit)? = null,
    extraActions: @Composable () -> Unit = {}
) {
    var showShareApkDialog by remember { mutableStateOf(false) }
    val isDark = LocalIsDarkTheme.current
    val surfaceBg = nusaCardColor().copy(alpha = 0.96f)
    val subRowBg = nusaCardAltColor().copy(alpha = 0.90f)
    val borderCol = nusaBorderColor()
    val titleCol = nusaTitleColor()
    val accentTint = if (isDark) AquaGreen else AquaGreenDeep

    val roleIcon = when (user.role) {
        UserRole.BUYER -> Icons.Default.ShoppingBasket
        UserRole.SELLER -> Icons.Default.ShoppingCart
        UserRole.COURIER -> Icons.Default.TwoWheeler
        UserRole.EDITOR -> Icons.Default.Shield
    }

    Surface(
        color = surfaceBg,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onOpenDrawer != null) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Buka Menu Samping",
                                tint = accentTint
                            )
                        }
                    } else {
                        Spacer(Modifier.width(6.dp))
                    }
                    NusaMartAppLogo(size = 38.dp, cornerRadius = 11.dp)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "NusaMart",
                                style = MaterialTheme.typography.titleMedium,
                                color = titleCol,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = if (user.role == UserRole.EDITOR) Amber400 else AquaGreenSoft,
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(1.dp, if (user.role == UserRole.EDITOR) Amber400 else AquaGreenBorder)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Icon(roleIcon, contentDescription = null, tint = Forest950, modifier = Modifier.size(11.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = when (user.role) {
                                            UserRole.COURIER -> "Kurir • ${user.courierInfo?.uniqueCode ?: ""}"
                                            else -> user.role.label
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Forest950,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    extraActions()
                    if (onOpenNotifications != null) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(containerColor = AquaGreen, contentColor = Forest950) {
                                            Text(
                                                text = if (unreadNotificationsCount > 9) "9+" else "$unreadNotificationsCount",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Pusat Notifikasi",
                                    tint = accentTint
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { showShareApkDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("topbar_share_apk_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Buka di Browser / Kirim APK & iOS",
                            tint = accentTint
                        )
                    }
                    AsyncImage(
                        model = user.avatar,
                        contentDescription = "Avatar ${user.fullName}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AquaGreenSoft)
                            .border(1.5.dp, AquaGreen, RoundedCornerShape(10.dp))
                    )
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Keluar Akun",
                            tint = Rose600
                        )
                    }
                }
            }

            if (onOpenLiveChat != null || onOpenReport != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(subRowBg)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onOpenLiveChat != null) {
                        Surface(
                            color = AquaGreenDeep,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AquaGreen),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenLiveChat)
                                .testTag("global_live_chat_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Live Chat Pusat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                            }
                        }
                    }
                    if (onOpenReport != null) {
                        Surface(
                            color = if (isDark) Color(0xFF3E101E) else Rose50,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Rose600.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenReport)
                                .testTag("global_report_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = null, tint = if (isDark) Rose100 else Rose600, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Laporkan", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) Rose100 else Rose600, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showShareApkDialog) {
        AppDownloadShareDialog(onDismiss = { showShareApkDialog = false })
    }
}

@Composable
fun InteractiveStarRatingRow(
    rating: Int,
    onRatingChanged: ((Int) -> Unit)? = null,
    starSizeDp: Int = 28
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        (1..5).forEach { star ->
            val filled = star <= rating
            val icon = if (filled) Icons.Default.Star else Icons.Outlined.StarOutline
            val tint = if (filled) Amber400 else Slate500.copy(alpha = 0.45f)
            if (onRatingChanged != null) {
                IconButton(
                    onClick = { onRatingChanged(star) },
                    modifier = Modifier.size((starSizeDp + 12).dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "$star Bintang",
                        tint = tint,
                        modifier = Modifier.size(starSizeDp.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(starSizeDp.dp)
                )
            }
        }
        if (onRatingChanged != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$rating / 5 Bintang",
                style = MaterialTheme.typography.labelLarge,
                color = Forest900
            )
        }
    }
}

@Composable
fun QrisVectorGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(92.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.06f)
        drawRoundRect(Forest950, Offset(w * 0.06f, h * 0.06f), Size(w * 0.28f, h * 0.28f), CornerRadius(6f, 6f), style = stroke)
        drawRect(Forest950, Offset(w * 0.14f, h * 0.14f), Size(w * 0.12f, h * 0.12f))
        drawRoundRect(Forest950, Offset(w * 0.66f, h * 0.06f), Size(w * 0.28f, h * 0.28f), CornerRadius(6f, 6f), style = stroke)
        drawRect(Forest950, Offset(w * 0.74f, h * 0.14f), Size(w * 0.12f, h * 0.12f))
        drawRoundRect(Forest950, Offset(w * 0.06f, h * 0.66f), Size(w * 0.28f, h * 0.28f), CornerRadius(6f, 6f), style = stroke)
        drawRect(Forest950, Offset(w * 0.14f, h * 0.74f), Size(w * 0.12f, h * 0.12f))
        drawRect(Forest950, Offset(w * 0.42f, h * 0.14f), Size(w * 0.14f, h * 0.14f))
        drawRect(Forest950, Offset(w * 0.40f, h * 0.42f), Size(w * 0.22f, h * 0.16f))
        drawRect(Forest950, Offset(w * 0.68f, h * 0.44f), Size(w * 0.20f, h * 0.10f))
        drawRect(Forest950, Offset(w * 0.45f, h * 0.68f), Size(w * 0.12f, h * 0.22f))
        drawRect(Forest700, Offset(w * 0.66f, h * 0.66f), Size(w * 0.24f, h * 0.24f))
    }
}

@Composable
fun ChatCoordinationBox(
    title: String,
    messages: List<ChatMessage>,
    mySenderRole: String,
    placeholder: String,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Botanical200, RoundedCornerShape(16.dp))
            .background(Cream50)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Forest900)
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp, max = 160.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.sender == mySenderRole
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = "${msg.senderName} • ${msg.time}",
                        fontSize = 10.sp,
                        color = Slate500
                    )
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        color = if (isMe) Forest800 else Color.White,
                        shape = RoundedCornerShape(
                            topStart = 14.dp,
                            topEnd = 14.dp,
                            bottomStart = if (isMe) 14.dp else 4.dp,
                            bottomEnd = if (isMe) 4.dp else 14.dp
                        ),
                        border = if (isMe) null else BorderStroke(1.dp, Botanical200)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isMe) Color.White else Forest950,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, Botanical100)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(placeholder, fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSend(draft)
                        draft = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Forest800)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Kirim pesan",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun LiveSupportChatDialog(
    currentUser: User,
    messages: List<LiveSupportMessage>,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Botanical200),
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Forest900)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Live Chat NusaMart ↔ Editor Pusat", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Terhubung langsung untuk bantuan & keluhan (${currentUser.role.label})", fontSize = 11.sp, color = EmeraldAccent)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup Live Chat", tint = Color.White)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 340.dp)
                        .background(Cream50)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Text(
                                text = "Belum ada percakapan. Kirim pesan untuk terhubung ke Editor / Manager Pusat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        items(messages, key = { it.id }) { msg ->
                            val isMe = msg.senderId == currentUser.id
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                            ) {
                                Text(
                                    text = "${msg.senderName} (${msg.senderRole}) • ${msg.time}",
                                    fontSize = 10.sp,
                                    color = Slate500
                                )
                                Spacer(Modifier.height(2.dp))
                                Surface(
                                    color = if (isMe) Forest800 else Color.White,
                                    shape = RoundedCornerShape(14.dp),
                                    border = if (isMe) null else BorderStroke(1.dp, Botanical200)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isMe) Color.White else Forest950,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .border(1.dp, Botanical100)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Tulis pesan live chat...", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSend(draft)
                                draft = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Forest800)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim Live Chat", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportViolationDialog(
    targetName: String,
    onDismiss: () -> Unit,
    onSubmit: (reason: String, details: String) -> Unit
) {
    val reasons = listOf(
        "Indikasi Penipuan Transaksi",
        "Produk Tidak Sesuai Spesifikasi / Palsu",
        "Nomor WA / Alamat Fiktif",
        "Pengantaran Bermasalah / Pelanggaran Etika"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Rose100)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Rose100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Rose600)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Laporkan Pelanggaran", style = MaterialTheme.typography.titleMedium, color = Rose600)
                        Text("Diteruskan ke Editor / Manager Pusat", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    }
                }

                Surface(color = Botanical50, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Objek: $targetName",
                        style = MaterialTheme.typography.labelLarge,
                        color = Forest950,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    reasons.forEach { reason ->
                        val active = reason == selectedReason
                        Surface(
                            color = if (active) Rose100 else Botanical50,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) Rose600 else Botanical200),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReason = reason }
                        ) {
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) Rose600 else Forest950,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Kronologi Pelanggaran") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Batal")
                    }
                    Button(
                        onClick = {
                            if (details.isNotBlank()) onSubmit(selectedReason, details)
                        },
                        enabled = details.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Kirim Laporan")
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalReportDialog(
    users: List<User>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onSubmit: (targetType: String, targetId: String, targetName: String, reason: String, details: String) -> Unit
) {
    val candidates = remember(users, currentUserId) {
        users.filter { it.id != currentUserId }
    }
    var selectedTarget by remember(candidates) { mutableStateOf(candidates.firstOrNull()) }
    var customTargetName by remember { mutableStateOf("") }
    val reasons = listOf(
        "Indikasi Penipuan Transaksi",
        "Produk / Toko Bermasalah",
        "Kurir / Pengantaran Bermasalah",
        "Kendala Pembayaran / Aplikasi"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Rose100)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Rose100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = null, tint = Rose600)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Laporkan ke Editor Pusat", style = MaterialTheme.typography.titleMedium, color = Rose600)
                        Text("Pilih pihak terkait atau tulis kendala", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    }
                }

                if (candidates.isNotEmpty()) {
                    Text("Pilih Akun / Toko Terkait:", style = MaterialTheme.typography.labelMedium, color = Forest950)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        candidates.forEach { u ->
                            val active = selectedTarget?.id == u.id && customTargetName.isBlank()
                            Surface(
                                color = if (active) Rose600 else Botanical50,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) Rose600 else Botanical200),
                                modifier = Modifier.clickable {
                                    selectedTarget = u
                                    customTargetName = ""
                                }
                            ) {
                                Text(
                                    text = "${u.store?.name ?: u.fullName} (${u.role.label})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else Forest950,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = customTargetName,
                    onValueChange = { customTargetName = it },
                    label = { Text("Atau Tulis Nama / Objek Laporan (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    reasons.forEach { reason ->
                        val active = reason == selectedReason
                        Surface(
                            color = if (active) Rose100 else Botanical50,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) Rose600 else Botanical200),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReason = reason }
                        ) {
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) Rose600 else Forest950,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Detail / Kronologi Laporan *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Batal")
                    }
                    Button(
                        onClick = {
                            if (details.isNotBlank()) {
                                val tType = if (customTargetName.isNotBlank()) "general" else (selectedTarget?.role?.wire ?: "general")
                                val tId = if (customTargetName.isNotBlank()) "general" else (selectedTarget?.id ?: "general")
                                val tName = customTargetName.trim().ifBlank {
                                    selectedTarget?.let { it.store?.name ?: it.fullName } ?: "Laporan Umum"
                                }
                                onSubmit(tType, tId, tName, selectedReason, details)
                            }
                        },
                        enabled = details.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Kirim Laporan")
                    }
                }
            }
        }
    }
}
