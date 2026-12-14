package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.Order
import com.example.model.User
import com.example.model.UserRole
import com.example.model.formatRupiah
import com.example.ui.screens.DigitalReceiptDialog
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.AquaGreen
import com.example.ui.theme.AquaGreenBorder
import com.example.ui.theme.AquaGreenDeep
import com.example.ui.theme.AquaGreenSoft
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.nusaBorderColor
import com.example.ui.theme.nusaCardAltColor
import com.example.ui.theme.nusaCardColor
import com.example.ui.theme.nusaMutedColor
import com.example.ui.theme.nusaTitleColor
import com.example.viewmodel.NusaMartUiState
import com.example.viewmodel.NusaMartViewModel
import com.example.web.NusaMartLocalWebServer
import kotlinx.coroutines.launch

enum class AccountSection(val label: String) {
    NAME("Nama Akun/Toko"),
    PASSWORD("Ubah Password"),
    ADDRESS("Alamat"),
    ORDERS("Riwayat Pesanan"),
    DELETE("Hapus Akun")
}

@Composable
fun NusaMartWorkspaceDrawerScaffold(
    state: NusaMartUiState,
    viewModel: NusaMartViewModel,
    content: @Composable (
        onOpenDrawer: () -> Unit,
        unreadNotificationsCount: Int,
        onOpenNotifications: () -> Unit
    ) -> Unit
) {
    val user = state.currentUser ?: return
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val isDark = state.isDarkTheme

    var accountDialogSection by remember { mutableStateOf<AccountSection?>(null) }
    var showReceiptsDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showBrowserShareDialog by remember { mutableStateOf(false) }
    var selectedReceiptOrder by remember { mutableStateOf<Order?>(null) }

    val visibleNotifications = remember(state.notifications, user.id, user.role) {
        viewModel.getVisibleNotificationsFor(user, state.notifications)
    }
    val unreadCount = remember(visibleNotifications) {
        visibleNotifications.count { !it.isRead }
    }
    val myOrders = remember(state.orders, user.id, user.role) {
        when (user.role) {
            UserRole.BUYER -> state.orders.filter { it.buyerId == user.id }
            UserRole.SELLER -> state.orders.filter { it.sellerId == user.id }
            UserRole.COURIER -> state.orders.filter { it.courierId == user.id }
            UserRole.EDITOR -> state.orders
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = nusaCardColor(),
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                ) {
                    // Drawer Profile Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Forest950, Forest900, AquaGreenDeep)
                                )
                            )
                            .statusBarsPadding()
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AsyncImage(
                                    model = user.avatar,
                                    contentDescription = user.fullName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                        .border(2.dp, AquaGreen, RoundedCornerShape(14.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user.store?.name ?: user.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "@${user.username} • ${user.role.label}",
                                        fontSize = 11.sp,
                                        color = AquaGreenSoft,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    DrawerSectionTitle("AKUN SAYA")
                    DrawerMenuItem(
                        icon = Icons.Default.Badge,
                        label = "Ubah Nama Akun / Toko",
                        testTag = "drawer_edit_name",
                        onClick = {
                            scope.launch { drawerState.close() }
                            accountDialogSection = AccountSection.NAME
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Default.Lock,
                        label = "Ubah Password",
                        testTag = "drawer_edit_password",
                        onClick = {
                            scope.launch { drawerState.close() }
                            accountDialogSection = AccountSection.PASSWORD
                        }
                    )
                    if (user.role != UserRole.EDITOR) {
                        DrawerMenuItem(
                            icon = Icons.Default.LocationOn,
                            label = "Alamat",
                            testTag = "drawer_addresses",
                            onClick = {
                                scope.launch { drawerState.close() }
                                accountDialogSection = AccountSection.ADDRESS
                            }
                        )
                    }
                    DrawerMenuItem(
                        icon = Icons.Default.History,
                        label = "Riwayat Pesanan (${myOrders.size})",
                        testTag = "drawer_order_history",
                        onClick = {
                            scope.launch { drawerState.close() }
                            accountDialogSection = AccountSection.ORDERS
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Default.DeleteForever,
                        label = "Hapus Akun",
                        tint = Rose600,
                        testTag = "drawer_delete_account",
                        onClick = {
                            scope.launch { drawerState.close() }
                            accountDialogSection = AccountSection.DELETE
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = nusaBorderColor())

                    DrawerSectionTitle("TRANSAKSI & NOTIFIKASI")
                    DrawerMenuItem(
                        icon = Icons.Default.ReceiptLong,
                        label = "Riwayat Transaksi / Struk",
                        testTag = "drawer_receipts",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showReceiptsDialog = true
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Default.Notifications,
                        label = if (unreadCount > 0) "Notifikasi ($unreadCount Baru)" else "Pusat Notifikasi",
                        testTag = "drawer_notifications",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showNotificationsDialog = true
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = nusaBorderColor())

                    DrawerSectionTitle("AKSES BROWSER & PERANGKAT")
                    DrawerMenuItem(
                        icon = Icons.Default.OpenInBrowser,
                        label = "Buka Aplikasi di Browser",
                        testTag = "drawer_open_browser",
                        onClick = {
                            scope.launch { drawerState.close() }
                            NusaMartLocalWebServer.openInBrowser(context)
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Default.Language,
                        label = "Bagikan Link Browser / Web / APK",
                        testTag = "drawer_share_browser_web",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showBrowserShareDialog = true
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = nusaBorderColor())

                    DrawerSectionTitle("SETTINGAN")
                    Surface(
                        color = nusaCardAltColor(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AquaGreenBorder.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.toggleDarkTheme(!isDark) }
                            .testTag("drawer_theme_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = "Mode Tema",
                                    tint = if (isDark) AquaGreen else AquaGreenDeep
                                )
                                Column {
                                    Text(
                                        text = if (isDark) "Mode Gelap Aktif" else "Mode Terang Aktif",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = nusaTitleColor()
                                    )
                                    Text(
                                        text = "Ketuk untuk ubah tema Gelap / Terang",
                                        fontSize = 10.sp,
                                        color = nusaMutedColor()
                                    )
                                }
                            }
                            Switch(
                                checked = isDark,
                                onCheckedChange = { viewModel.toggleDarkTheme(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Forest950,
                                    checkedTrackColor = AquaGreen,
                                    uncheckedThumbColor = AquaGreenDeep,
                                    uncheckedTrackColor = AquaGreenSoft
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    DrawerMenuItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        label = "Keluar dari Akun",
                        tint = Rose600,
                        testTag = "drawer_logout",
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.logout()
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    ) {
        content(
            { scope.launch { drawerState.open() } },
            unreadCount,
            { showNotificationsDialog = true }
        )
    }

    accountDialogSection?.let { section ->
        AccountManagementDialog(
            user = user,
            myOrders = myOrders,
            state = state,
            initialSection = section,
            viewModel = viewModel,
            onOpenReceipt = { ord -> selectedReceiptOrder = ord },
            onDismiss = { accountDialogSection = null }
        )
    }

    if (showReceiptsDialog) {
        TransactionReceiptsDialog(
            orders = myOrders,
            onSelectReceipt = { ord -> selectedReceiptOrder = ord },
            onDismiss = { showReceiptsDialog = false }
        )
    }

    if (showNotificationsDialog) {
        NotificationsCenterDialog(
            notifications = visibleNotifications,
            isEditor = user.role == UserRole.EDITOR,
            onMarkAllRead = { viewModel.markMyNotificationsRead() },
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (showBrowserShareDialog) {
        AppDownloadShareDialog(onDismiss = { showBrowserShareDialog = false })
    }

    selectedReceiptOrder?.let { ord ->
        DigitalReceiptDialog(
            order = ord,
            onDismiss = { selectedReceiptOrder = null }
        )
    }
}

@Composable
private fun DrawerSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        color = if (LocalIsDarkTheme.current) AquaGreen else AquaGreenDeep,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    testTag: String,
    onClick: () -> Unit
) {
    val defaultTint = if (LocalIsDarkTheme.current) AquaGreen else AquaGreenDeep
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tint ?: nusaTitleColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint ?: defaultTint
            )
        },
        selected = false,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = Color.Transparent
        ),
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .testTag(testTag)
    )
}

@Composable
fun AccountManagementDialog(
    user: User,
    myOrders: List<Order>,
    state: NusaMartUiState,
    initialSection: AccountSection,
    viewModel: NusaMartViewModel,
    onOpenReceipt: (Order) -> Unit,
    onDismiss: () -> Unit
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    var fullNameDraft by remember(user.id, user.fullName) { mutableStateOf(user.fullName) }
    var storeNameDraft by remember(user.id, user.store?.name) { mutableStateOf(user.store?.name ?: "") }
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var deletePass by remember { mutableStateOf("") }

    val initialAddr = user.store?.address ?: user.savedAddresses.firstOrNull()?.address ?: ""
    val initialLat = user.store?.lat ?: user.savedAddresses.firstOrNull()?.lat ?: -6.2088
    val initialLng = user.store?.lng ?: user.savedAddresses.firstOrNull()?.lng ?: 106.8456
    var addrDraft by remember(user.id, initialAddr) { mutableStateOf(initialAddr) }
    var latDraft by remember(user.id, initialLat) { mutableStateOf(initialLat) }
    var lngDraft by remember(user.id, initialLng) { mutableStateOf(initialLng) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(26.dp),
            color = nusaCardColor(),
            border = BorderStroke(1.dp, AquaGreenBorder),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .heightIn(max = 650.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AquaGreenSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = AquaGreenDeep)
                        }
                        Column {
                            Text("Pengaturan Akun", style = MaterialTheme.typography.titleMedium, color = nusaTitleColor())
                            Text("@${user.username} • ${user.role.label}", fontSize = 11.sp, color = nusaMutedColor())
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = nusaTitleColor())
                    }
                }

                // Animated Aqua Green section tabs
                val availableSections = remember(user.role) {
                    if (user.role == UserRole.EDITOR) {
                        AccountSection.entries.filter { it != AccountSection.ADDRESS }
                    } else {
                        AccountSection.entries
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableSections.forEach { sec ->
                        val active = sec == activeSection
                        val bg by animateColorAsState(
                            targetValue = when {
                                active && sec == AccountSection.DELETE -> Rose600
                                active -> AquaGreenDeep
                                else -> nusaCardAltColor()
                            },
                            animationSpec = tween(200),
                            label = "secTabBg"
                        )
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) Color.Transparent else nusaBorderColor()),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeSection = sec }
                        ) {
                            Text(
                                text = sec.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else if (sec == AccountSection.DELETE) Rose600 else nusaTitleColor(),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = activeSection,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    label = "accountSectionContent"
                ) { sec ->
                    when (sec) {
                        AccountSection.NAME -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = fullNameDraft,
                                    onValueChange = { fullNameDraft = it },
                                    label = { Text("Nama Lengkap Akun") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (user.role == UserRole.SELLER) {
                                    OutlinedTextField(
                                        value = storeNameDraft,
                                        onValueChange = { storeNameDraft = it },
                                        label = { Text("Nama Toko") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Button(
                                    onClick = { viewModel.updateMyAccountNames(fullNameDraft, storeNameDraft) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AquaGreenDeep),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Simpan Perubahan Nama", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        AccountSection.PASSWORD -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = oldPass,
                                    onValueChange = { oldPass = it },
                                    label = { Text("Password Lama") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newPass,
                                    onValueChange = { newPass = it },
                                    label = { Text("Password Baru (min. 4 karakter)") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = confirmPass,
                                    onValueChange = { confirmPass = it },
                                    label = { Text("Konfirmasi Password Baru") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (viewModel.updateMyPassword(oldPass, newPass, confirmPass)) {
                                            oldPass = ""
                                            newPass = ""
                                            confirmPass = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AquaGreenDeep),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Perbarui Password", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        AccountSection.ADDRESS -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (user.role == UserRole.BUYER && user.savedAddresses.isNotEmpty()) {
                                    Text("Daftar Alamat Tersimpan:", style = MaterialTheme.typography.labelLarge, color = nusaTitleColor())
                                    user.savedAddresses.forEachIndexed { idx, sa ->
                                        Surface(
                                            color = nusaCardAltColor(),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, nusaBorderColor()),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(sa.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AquaGreenDeep)
                                                    Text(sa.address, fontSize = 11.sp, color = nusaTitleColor())
                                                }
                                                IconButton(onClick = { viewModel.deleteBuyerAddressAt(idx) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Hapus Alamat", tint = Rose600)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (user.role == UserRole.BUYER || user.role == UserRole.SELLER) {
                                    Text(
                                        text = if (user.role == UserRole.SELLER) "Perbarui Alamat & Titik Peta Toko" else "Tambah Alamat Baru di Peta",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = nusaTitleColor()
                                    )
                                    IndonesiaInteractiveMap(
                                        lat = latDraft,
                                        lng = lngDraft,
                                        pinLabel = if (user.role == UserRole.SELLER) "Lokasi Toko" else "Alamat Baru",
                                        height = 175.dp,
                                        mapProvider = state.preferredMapProvider,
                                        onMapProviderChange = { viewModel.setPreferredMapProvider(it) },
                                        onLocationSelected = { la, ln, resolved ->
                                            latDraft = la
                                            lngDraft = ln
                                            addrDraft = resolved
                                        }
                                    )
                                    OutlinedTextField(
                                        value = addrDraft,
                                        onValueChange = { addrDraft = it },
                                        label = { Text("Alamat Lengkap") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            if (user.role == UserRole.SELLER) {
                                                viewModel.saveSellerStoreLocation(addrDraft, latDraft, lngDraft)
                                            } else {
                                                viewModel.saveAddressPreset(addrDraft, latDraft, lngDraft)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AquaGreenDeep),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            if (user.role == UserRole.SELLER) "Simpan Lokasi Toko" else "+ Simpan ke Daftar Alamat",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Surface(color = nusaCardAltColor(), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Akun ${user.role.label} tidak menggunakan alamat pengiriman tetap.",
                                            fontSize = 12.sp,
                                            color = nusaMutedColor(),
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        AccountSection.ORDERS -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (myOrders.isEmpty()) {
                                    Surface(color = nusaCardAltColor(), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text("Belum ada riwayat pesanan untuk akun ini.", fontSize = 12.sp, color = nusaMutedColor(), modifier = Modifier.padding(16.dp))
                                    }
                                } else {
                                    myOrders.forEach { ord ->
                                        Surface(
                                            color = nusaCardAltColor(),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, nusaBorderColor()),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text("${ord.id} • ${ord.createdAt}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = nusaMutedColor())
                                                    Text("${ord.storeName} → ${ord.buyerName}", style = MaterialTheme.typography.labelLarge, color = nusaTitleColor())
                                                    Text("${ord.status} • ${formatRupiah(ord.total)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AquaGreenDeep)
                                                }
                                                OutlinedButton(
                                                    onClick = { onOpenReceipt(ord) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, AquaGreen)
                                                ) {
                                                    Text("Struk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AquaGreenDeep)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AccountSection.DELETE -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    color = Rose50,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Rose100),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = Rose600)
                                        Text(
                                            text = "Penghapusan akun bersifat permanen. Semua data profil${if (user.role == UserRole.SELLER) " & produk toko Anda" else ""} akan dihapus dari sistem.",
                                            fontSize = 11.sp,
                                            color = Rose600
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = deletePass,
                                    onValueChange = { deletePass = it },
                                    label = { Text("Masukkan Password untuk Konfirmasi") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (viewModel.deleteMyOwnAccount(deletePass)) {
                                            onDismiss()
                                        }
                                    },
                                    enabled = user.role != UserRole.EDITOR && deletePass.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Hapus Akun Saya Permanen", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionReceiptsDialog(
    orders: List<Order>,
    onSelectReceipt: (Order) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(26.dp),
            color = nusaCardColor(),
            border = BorderStroke(1.dp, AquaGreenBorder),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .heightIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AquaGreenSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = AquaGreenDeep)
                        }
                        Column {
                            Text("Riwayat Transaksi & Struk", style = MaterialTheme.typography.titleMedium, color = nusaTitleColor())
                            Text("${orders.size} Transaksi tercatat • Ketuk untuk buka struk digital", fontSize = 11.sp, color = nusaMutedColor())
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = nusaTitleColor())
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (orders.isEmpty()) {
                        item {
                            Surface(color = nusaCardAltColor(), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Text("Belum ada transaksi untuk akun ini.", fontSize = 12.sp, color = nusaMutedColor(), modifier = Modifier.padding(18.dp))
                            }
                        }
                    } else {
                        items(orders, key = { it.id }) { ord ->
                            Surface(
                                color = nusaCardAltColor(),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, nusaBorderColor()),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectReceipt(ord) }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${ord.id} • ${ord.createdAt}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = nusaTitleColor())
                                        Surface(color = AquaGreenSoft, shape = RoundedCornerShape(99.dp)) {
                                            Text(ord.status, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Forest950, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text("${ord.storeName} → ${ord.buyerName}", style = MaterialTheme.typography.labelLarge, color = nusaTitleColor())
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${ord.paymentMethod} • ${ord.items.sumOf { it.qty }} item", fontSize = 11.sp, color = nusaMutedColor())
                                        Text(formatRupiah(ord.total), style = MaterialTheme.typography.labelLarge, color = AquaGreenDeep)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
