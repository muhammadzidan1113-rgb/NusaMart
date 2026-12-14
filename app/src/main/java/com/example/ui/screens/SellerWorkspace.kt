package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.MapProviderChoice
import com.example.model.NusaMartConstants
import com.example.model.StoreInfo
import com.example.model.formatRupiah
import com.example.ui.components.ChatCoordinationBox
import com.example.ui.components.EcoStoreBackdropContainer
import com.example.ui.components.GlobalReportDialog
import com.example.ui.components.IndonesiaInteractiveMap
import com.example.ui.components.LiveSupportChatDialog
import com.example.ui.components.NusaBottomNavItem
import com.example.ui.components.NusaMartBottomNavigationDotBar
import com.example.ui.components.NusaMartPullToRefreshBox
import com.example.ui.components.NusaMartWorkspaceDrawerScaffold
import com.example.ui.components.NusaMartWorkspaceTopBar
import com.example.ui.components.ReportViolationDialog
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.AquaGreen
import com.example.ui.theme.AquaGreenDeep
import com.example.ui.theme.Blue700
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical50
import com.example.ui.theme.Botanical700
import com.example.ui.theme.Cream100
import com.example.ui.theme.Cream200
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Forest500
import com.example.ui.theme.Forest600
import com.example.ui.theme.Forest700
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate500
import com.example.ui.theme.nusaBorderColor
import com.example.ui.theme.nusaCardAltColor
import com.example.ui.theme.nusaCardColor
import com.example.ui.theme.nusaMutedColor
import com.example.ui.theme.nusaTitleColor
import com.example.viewmodel.NusaMartUiState
import com.example.viewmodel.NusaMartViewModel
import kotlin.math.roundToLong

private enum class SellerTab { ORDERS, FINANCE, PRODUCTS, REVIEWS, LOCATION }

@Composable
fun SellerWorkspace(
    state: NusaMartUiState,
    viewModel: NusaMartViewModel
) {
    val user = state.currentUser ?: return
    val store = user.store ?: return
    var activeTab by remember { mutableStateOf(SellerTab.ORDERS) }
    var showAddProduct by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showPaymentConfigDialog by remember { mutableStateOf(false) }
    var showLiveChat by remember { mutableStateOf(false) }
    var showGlobalReport by remember { mutableStateOf(false) }
    var reportBuyerTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val sellerRating = viewModel.getSellerRatingStats(user.id)

    val pendingOrdersCount = remember(state.orders, user.id) {
        state.orders.count { it.sellerId == user.id && it.status != "Selesai" }
    }

    NusaMartWorkspaceDrawerScaffold(state = state, viewModel = viewModel) { openDrawer, unreadNotifs, openNotifications ->
        EcoStoreBackdropContainer {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    NusaMartWorkspaceTopBar(
                        user = user,
                        subtitle = "Manajemen Toko, Ulasan & Keuangan",
                        onLogout = { viewModel.logout() },
                        onOpenDrawer = openDrawer,
                        unreadNotificationsCount = unreadNotifs,
                        onOpenNotifications = openNotifications,
                        onOpenLiveChat = { showLiveChat = true },
                        onOpenReport = { showGlobalReport = true }
                    )
                },
                floatingActionButton = {
                    if (activeTab == SellerTab.PRODUCTS || activeTab == SellerTab.ORDERS) {
                        FloatingActionButton(
                            onClick = { showAddProduct = true },
                            containerColor = AquaGreen,
                            contentColor = Forest950
                        ) {
                            Icon(Icons.Default.AddCircle, contentDescription = "Tambah Produk")
                        }
                    }
                },
                bottomBar = {
                    NusaMartBottomNavigationDotBar(
                        items = listOf(
                            NusaBottomNavItem(SellerTab.ORDERS.name, "Pesanan", Icons.Default.Receipt, badgeCount = pendingOrdersCount, badgeColor = Amber400),
                            NusaBottomNavItem(SellerTab.FINANCE.name, "Keuangan", Icons.Default.BarChart),
                            NusaBottomNavItem(SellerTab.PRODUCTS.name, "Katalog", Icons.Default.Inventory2),
                            NusaBottomNavItem(SellerTab.REVIEWS.name, "Ulasan", Icons.Default.Star),
                            NusaBottomNavItem(SellerTab.LOCATION.name, "Lokasi", Icons.Default.LocationOn)
                        ),
                        selectedId = activeTab.name,
                        onSelect = { id -> activeTab = SellerTab.valueOf(id) }
                    )
                }
            ) { innerPadding ->
                NusaMartPullToRefreshBox(
                    isRefreshing = state.isRefreshingSync,
                    onRefresh = { viewModel.triggerReleaseCueRefresh() },
                    lastSyncLabel = state.lastSyncLabel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Store Summary Header
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = Forest900,
                            shadowElevation = 4.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(Forest950, Forest800, AquaGreenDeep)))
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    AsyncImage(
                                        model = user.avatar,
                                        contentDescription = store.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White)
                                            .border(2.dp, AquaGreen, RoundedCornerShape(14.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(store.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(color = AquaGreen.copy(alpha = 0.25f), shape = RoundedCornerShape(99.dp)) {
                                                Text("✓ 18+", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AquaGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                            Surface(color = Amber400, shape = RoundedCornerShape(99.dp)) {
                                                Text("★ ${sellerRating.averageText} (${sellerRating.count})", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Forest950, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }
                                        Text("${store.category} • ${store.address}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = spring(0.8f, 450f)))
                                    .togetherWith(fadeOut(tween(150)))
                            },
                            label = "sellerTabAnim",
                            modifier = Modifier.weight(1f)
                        ) { tab ->
                            when (tab) {
                                SellerTab.ORDERS -> SellerOrdersTab(
                                    state = state,
                                    sellerId = user.id,
                                    onUpdateStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
                                    onSendChat = { id, text -> viewModel.sendChatMessage(id, text, "seller") },
                                    onReportBuyer = { id, name -> reportBuyerTarget = id to name }
                                )
                                SellerTab.FINANCE -> SellerFinanceTab(
                                    state = state,
                                    store = store,
                                    sellerId = user.id,
                                    withdrawnTotal = user.withdrawnTotal,
                                    viewModel = viewModel,
                                    onOpenWithdraw = { showWithdrawDialog = true },
                                    onOpenPaymentConfig = { showPaymentConfigDialog = true }
                                )
                                SellerTab.PRODUCTS -> SellerProductsTab(
                                    state = state,
                                    sellerId = user.id,
                                    viewModel = viewModel,
                                    onOpenAdd = { showAddProduct = true }
                                )
                                SellerTab.REVIEWS -> SellerReviewsTab(
                                    state = state,
                                    sellerId = user.id,
                                    onReply = { revId, txt -> viewModel.replyToReview(revId, txt) }
                                )
                                SellerTab.LOCATION -> SellerLocationTab(
                                    address = store.address,
                                    lat = store.lat,
                                    lng = store.lng,
                                    mapProvider = state.preferredMapProvider,
                                    onMapProviderChange = { viewModel.setPreferredMapProvider(it) },
                                    onSave = { addr, la, ln -> viewModel.saveSellerStoreLocation(addr, la, ln) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddProduct) {
        AddProductDialog(
            defaultWa = store.wa,
            onDismiss = { showAddProduct = false },
            onSubmit = { name, cat, price, stock, specs, desc, wa, img ->
                viewModel.addProduct(name, cat, price, stock, specs, desc, wa, img)
            }
        )
    }

    if (showWithdrawDialog) {
        val available = viewModel.getSellerAvailableBalance(user.id, user.withdrawnTotal)
        WithdrawBalanceDialog(
            availableBalance = available,
            onDismiss = { showWithdrawDialog = false },
            onConfirm = { amt, bank, acc -> viewModel.withdrawSellerBalance(amt, bank, acc) }
        )
    }

    if (showPaymentConfigDialog) {
        StorePaymentConfigDialog(
            store = store,
            onDismiss = { showPaymentConfigDialog = false },
            onSave = { qrisUri, merchantName, bankName, bankNo, bankHolder ->
                viewModel.saveSellerPaymentConfig(qrisUri, merchantName, bankName, bankNo, bankHolder)
            }
        )
    }

    if (showLiveChat) {
        LiveSupportChatDialog(
            currentUser = user,
            messages = state.supportChats,
            onDismiss = { showLiveChat = false },
            onSend = { text -> viewModel.sendLiveSupportMessage(text) }
        )
    }

    if (showGlobalReport) {
        GlobalReportDialog(
            users = state.users,
            currentUserId = user.id,
            onDismiss = { showGlobalReport = false },
            onSubmit = { tType, tId, tName, reason, details ->
                viewModel.submitViolationReport(tType, tId, tName, reason, details)
                showGlobalReport = false
            }
        )
    }

    reportBuyerTarget?.let { (bId, bName) ->
        ReportViolationDialog(
            targetName = bName,
            onDismiss = { reportBuyerTarget = null },
            onSubmit = { reason, details ->
                viewModel.submitViolationReport("buyer", bId, bName, reason, details)
                reportBuyerTarget = null
            }
        )
    }
}

@Composable
private fun SellerOrdersTab(
    state: NusaMartUiState,
    sellerId: String,
    onUpdateStatus: (orderId: String, status: String) -> Unit,
    onSendChat: (orderId: String, text: String) -> Unit,
    onReportBuyer: (buyerId: String, buyerName: String) -> Unit
) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("ALL") }
    var query by remember { mutableStateOf("") }

    val filteredOrders = remember(state.orders, sellerId, filter, query) {
        val q = query.trim().lowercase()
        state.orders.filter { it.sellerId == sellerId }.filter { o ->
            val matchFilter = when (filter) {
                "PENDING" -> o.status == "Menunggu Konfirmasi" || o.status == "Diproses Penjual"
                "SHIPPING" -> o.status == "Dalam Pengiriman"
                "DONE" -> o.status == "Selesai"
                else -> true
            }
            val matchQ = q.isEmpty() || o.id.lowercase().contains(q) || o.buyerName.lowercase().contains(q)
            matchFilter && matchQ
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = nusaCardColor(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, nusaBorderColor())
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ALL" to "Semua", "PENDING" to "Perlu Konfirmasi", "SHIPPING" to "Dikirim", "DONE" to "Selesai").forEach { (k, lbl) ->
                            val active = filter == k
                            val chipBg by animateColorAsState(if (active) AquaGreenDeep else nusaCardAltColor(), tween(180), label = "sellerOrderChip")
                            Surface(
                                color = chipBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) AquaGreen else nusaBorderColor()),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { filter = k }
                            ) {
                                Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else nusaTitleColor(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari ID order atau nama pembeli...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Tidak ada transaksi sesuai filter ini.", style = MaterialTheme.typography.bodySmall, color = Slate500, modifier = Modifier.padding(24.dp))
                }
            }
        } else {
            items(filteredOrders, key = { it.id }) { o ->
                val buyerWa = if (o.buyerPhone.startsWith("0")) "62" + o.buyerPhone.drop(1) else o.buyerPhone
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, Botanical200)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Botanical100, shape = RoundedCornerShape(8.dp)) {
                                    Text(o.id, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest950, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                                Text(o.createdAt, fontSize = 10.sp, color = Slate500)
                            }
                            Surface(color = Amber100, shape = RoundedCornerShape(99.dp)) {
                                Text(o.status, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Amber900, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                            }
                        }

                        Surface(
                            color = Botanical50,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Botanical200),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Pembeli: ${o.buyerName} (${o.buyerPhone})", style = MaterialTheme.typography.labelLarge, color = Forest950)
                                Text("Alamat (${o.distanceKm} km): ${o.buyerAddress}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "Chat WA ↗",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Forest700,
                                        modifier = Modifier.clickable { openExternalUrl(context, "https://wa.me/$buyerWa") }
                                    )
                                    Text(
                                        text = "Pin Google Maps ↗",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Blue700,
                                        modifier = Modifier.clickable { openExternalUrl(context, "https://www.google.com/maps?q=${o.buyerLat},${o.buyerLng}") }
                                    )
                                    Text(
                                        text = "Laporkan",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Rose600,
                                        modifier = Modifier.clickable { onReportBuyer(o.buyerId, o.buyerName) }
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            o.items.forEach { item ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${item.qty}x ${item.name}", style = MaterialTheme.typography.bodySmall)
                                    Text(formatRupiah(item.price * item.qty), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            HorizontalDivider(color = Botanical100)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Omzet Produk (${o.paymentMethod})", style = MaterialTheme.typography.labelLarge)
                                Text(formatRupiah(o.subtotal), style = MaterialTheme.typography.titleMedium, color = Forest800)
                            }
                            if (!o.courierName.isNullOrBlank()) {
                                Surface(color = Botanical100, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Kurir: ${o.courierName} (${o.courierCode} • ${o.courierPlate})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Forest900,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            when (o.status) {
                                "Menunggu Konfirmasi" -> Button(
                                    onClick = { onUpdateStatus(o.id, "Diproses Penjual") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Konfirmasi Pesanan", fontSize = 12.sp) }
                                "Diproses Penjual" -> Button(
                                    onClick = { onUpdateStatus(o.id, "Dalam Pengiriman") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Amber900),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Serahkan ke Kurir", fontSize = 12.sp) }
                                "Dalam Pengiriman" -> Button(
                                    onClick = { onUpdateStatus(o.id, "Selesai") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Forest600),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Selesaikan Pesanan", fontSize = 12.sp) }
                            }
                        }

                        ChatCoordinationBox(
                            title = "Chat Toko ↔ Pembeli & Kurir",
                            messages = o.messages,
                            mySenderRole = "seller",
                            placeholder = "Balas chat...",
                            onSend = { text -> onSendChat(o.id, text) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerFinanceTab(
    state: NusaMartUiState,
    store: StoreInfo,
    sellerId: String,
    withdrawnTotal: Long,
    viewModel: NusaMartViewModel,
    onOpenWithdraw: () -> Unit,
    onOpenPaymentConfig: () -> Unit
) {
    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf("ALL") }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val csv = viewModel.buildSellerCsvContent(sellerId)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray())
                }
                viewModel.showToast("Laporan CSV Disimpan", "File laporan keuangan berhasil diekspor.")
            }
        }
    }

    val allSellerOrders = remember(state.orders, sellerId) { state.orders.filter { it.sellerId == sellerId } }
    val filteredOrders = remember(allSellerOrders, statusFilter) {
        when (statusFilter) {
            "DONE" -> allSellerOrders.filter { it.status == "Selesai" }
            "PENDING" -> allSellerOrders.filter { it.status != "Selesai" }
            else -> allSellerOrders
        }
    }

    val grossTotal = filteredOrders.sumOf { it.subtotal }
    val ecoFeeTotal = (grossTotal * 0.02).roundToLong()
    val netTotal = grossTotal - ecoFeeTotal
    val shippingTotal = filteredOrders.sumOf { it.shippingCost }
    val avgOrder = if (filteredOrders.isNotEmpty()) grossTotal / filteredOrders.size else 0L
    val availableBalance = viewModel.getSellerAvailableBalance(sellerId, withdrawnTotal)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Store QRIS & Bank Setup Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = Forest800)
                        Column {
                            Text("QRIS Toko & Rekening Bank", style = MaterialTheme.typography.titleMedium, color = Forest950)
                            Text("Pembeli membayar langsung ke QRIS / Rekening toko Anda", fontSize = 11.sp, color = Slate500)
                        }
                    }
                }
                Surface(
                    color = Botanical50,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Botanical200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (store.qrisImageUri.isNotBlank()) {
                            AsyncImage(
                                model = store.qrisImageUri,
                                contentDescription = "QRIS Toko",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "QRIS: ${store.qrisMerchantName.ifBlank { "Belum diatur" }}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Forest950
                            )
                            Text(
                                text = if (store.bankAccountNumber.isNotBlank()) {
                                    "${store.bankName}: ${store.bankAccountNumber} (${store.bankAccountHolder})"
                                } else {
                                    "${store.bankName}: No. Rek belum diisi"
                                },
                                fontSize = 11.sp,
                                color = Forest800
                            )
                        }
                    }
                }
                Button(
                    onClick = onOpenPaymentConfig,
                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Atur QRIS Toko & No. Rekening Bank", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Controls & Export
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Laporan Keuangan & Pembukuan Toko", style = MaterialTheme.typography.titleMedium, color = Forest950)
                Text("Rekap omzet produk, potongan eco-fee 2%, ongkir kurir, dan pencairan dana.", style = MaterialTheme.typography.bodySmall, color = Slate500)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "Semua", "DONE" to "Selesai (Cair)", "PENDING" to "Tertahan").forEach { (k, lbl) ->
                        val active = statusFilter == k
                        Surface(
                            color = if (active) Forest800 else Botanical50,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable { statusFilter = k }
                        ) {
                            Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Forest900, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { csvLauncher.launch("Laporan_Keuangan_NusaMart.csv") },
                        colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ekspor CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onOpenWithdraw,
                        colors = ButtonDefaults.buttonColors(containerColor = Amber400, contentColor = Forest950),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tarik Saldo", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // KPI Grid
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FinanceKpiCard("Omzet Produk", formatRupiah(grossTotal), "Sebelum eco-fee", Forest700, Modifier.weight(1f))
            FinanceKpiCard("Pendapatan Bersih", formatRupiah(netTotal), "Setelah eco-fee 2%", Forest500, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FinanceKpiCard("Saldo Siap Tarik", formatRupiah(availableBalance), "Ditarik: ${formatRupiah(withdrawnTotal)}", Forest800, Modifier.weight(1f))
            FinanceKpiCard("Ongkir ke Kurir", formatRupiah(shippingTotal), "Rata-rata: ${formatRupiah(avgOrder)}", Amber400, Modifier.weight(1f))
        }

        // 7-Day Bar Chart
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Grafik Tren Omzet & Bersih", style = MaterialTheme.typography.titleMedium, color = Forest950)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("■ Omzet", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Forest700)
                        Text("■ Bersih", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Forest500)
                    }
                }

                val days = listOf("Sel", "Rab", "Kam", "Jum", "Sab", "Min", "Hari Ini")
                val dayTotals = days.map { day ->
                    val gross = filteredOrders.filter { it.dayLabel == day }.sumOf { it.subtotal }
                    Triple(day, gross, (gross * 0.98).roundToLong())
                }
                val maxGross = (dayTotals.maxOfOrNull { it.second } ?: 100000L).coerceAtLeast(100000L)

                Surface(
                    color = Botanical50,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Botanical100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val groupWidth = size.width / dayTotals.size
                            val barWidth = (groupWidth * 0.28f).coerceAtMost(24.dp.toPx())
                            dayTotals.forEachIndexed { idx, (_, g, n) ->
                                val cx = groupWidth * idx + groupWidth / 2f
                                val gH = ((g.toFloat() / maxGross.toFloat()) * size.height).coerceAtLeast(6.dp.toPx())
                                val nH = ((n.toFloat() / maxGross.toFloat()) * size.height).coerceAtLeast(5.dp.toPx())

                                drawRoundRect(
                                    color = Forest700,
                                    topLeft = Offset(cx - barWidth - 2.dp.toPx(), size.height - gH),
                                    size = Size(barWidth, gH),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                                drawRoundRect(
                                    color = Forest500,
                                    topLeft = Offset(cx + 2.dp.toPx(), size.height - nH),
                                    size = Size(barWidth, nH),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            dayTotals.forEach { (day, g, _) ->
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(day, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate500)
                                    Text(if (g > 0) "${g / 1000}k" else "0", fontSize = 9.sp, color = Forest900)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Payment Breakdown
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Rincian Metode Pembayaran", style = MaterialTheme.typography.titleMedium, color = Forest950)
                val grouped = filteredOrders.groupBy { it.paymentMethod }.mapValues { (_, list) -> list.sumOf { it.subtotal } }
                if (grouped.isEmpty()) {
                    Text("Belum ada data pembayaran.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                } else {
                    grouped.forEach { (method, amt) ->
                        val ratio = if (grossTotal > 0) amt.toFloat() / grossTotal.toFloat() else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(method, style = MaterialTheme.typography.labelLarge, color = Forest950)
                                Text("${formatRupiah(amt)} (${(ratio * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = Forest700)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = Forest700,
                                trackColor = Botanical100,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp))
                            )
                        }
                    }
                }
            }
        }

        // Cashbook Ledger
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Buku Kas & Mutasi Transaksi", style = MaterialTheme.typography.titleMedium, color = Forest950)
                if (filteredOrders.isEmpty()) {
                    Text("Belum ada mutasi transaksi.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                } else {
                    filteredOrders.forEach { o ->
                        val fee = (o.subtotal * 0.02).roundToLong()
                        val net = o.subtotal - fee
                        val settled = o.status == "Selesai"
                        Surface(
                            color = Botanical50,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Botanical100),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${o.id} • ${o.buyerName}", style = MaterialTheme.typography.labelLarge, color = Forest950)
                                    Text("${o.createdAt} • ${o.paymentMethod}", fontSize = 10.sp, color = Slate500)
                                    Text("Omzet ${formatRupiah(o.subtotal)} (-2% ${formatRupiah(fee)})", fontSize = 10.sp, color = Slate500)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatRupiah(net), style = MaterialTheme.typography.labelLarge, color = Forest700)
                                    Surface(color = if (settled) Botanical100 else Amber100, shape = RoundedCornerShape(99.dp)) {
                                        Text(
                                            text = if (settled) "Dana Cair" else "Tertahan",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (settled) Forest900 else Amber900,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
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

@Composable
private fun FinanceKpiCard(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Botanical200)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(accent)
            )
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate500)
            Text(value, style = MaterialTheme.typography.titleMedium, color = Forest950)
            Text(sub, fontSize = 10.sp, color = Slate500, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SellerProductsTab(
    state: NusaMartUiState,
    sellerId: String,
    viewModel: NusaMartViewModel,
    onOpenAdd: () -> Unit
) {
    val myProducts = remember(state.products, sellerId) { state.products.filter { it.sellerId == sellerId } }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(
                onClick = onOpenAdd,
                colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tambah Produk / Menu Baru", fontWeight = FontWeight.Bold)
            }
        }

        items(myProducts, key = { it.id }) { prod ->
            val rating = viewModel.getProductRatingStats(prod.id)
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Botanical200)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = prod.image,
                        contentDescription = prod.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Botanical100)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(prod.category, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Forest700)
                            Text("★ ${rating.averageText} (${rating.count})", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Amber900)
                        }
                        Text(prod.name, style = MaterialTheme.typography.labelLarge, color = Forest950, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${formatRupiah(prod.price)} • Stok: ${prod.stock}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Forest800)
                    }
                    IconButton(onClick = { viewModel.deleteProduct(prod.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus produk", tint = Rose600)
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerReviewsTab(
    state: NusaMartUiState,
    sellerId: String,
    onReply: (reviewId: String, reply: String) -> Unit
) {
    val myReviews = remember(state.productReviews, sellerId) { state.productReviews.filter { it.sellerId == sellerId } }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (myReviews.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Belum ada ulasan dari pembeli untuk toko Anda.", style = MaterialTheme.typography.bodySmall, color = Slate500, modifier = Modifier.padding(24.dp))
                }
            }
        } else {
            items(myReviews, key = { it.id }) { rev ->
                var replyDraft by remember(rev.id) { mutableStateOf("") }
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Botanical200)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rev.buyerName, style = MaterialTheme.typography.labelLarge, color = Forest950)
                                Text("${rev.createdAt} • ${rev.productName}", fontSize = 10.sp, color = Slate500)
                            }
                            Text("★".repeat(rev.rating) + "☆".repeat(5 - rev.rating), color = Amber400, fontWeight = FontWeight.Bold)
                        }
                        Surface(color = Botanical50, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("\"${rev.comment}\"", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                        if (rev.sellerReply.isNotBlank()) {
                            Surface(color = Cream100, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Cream200), modifier = Modifier.fillMaxWidth()) {
                                Text("Balasan Anda: ${rev.sellerReply}", style = MaterialTheme.typography.bodySmall, color = Forest900, modifier = Modifier.padding(10.dp))
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = replyDraft,
                                    onValueChange = { replyDraft = it },
                                    placeholder = { Text("Tulis balasan ramah...", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onReply(rev.id, replyDraft) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Balas", fontSize = 12.sp)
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
private fun SellerLocationTab(
    address: String,
    lat: Double,
    lng: Double,
    mapProvider: MapProviderChoice,
    onMapProviderChange: (MapProviderChoice) -> Unit,
    onSave: (address: String, lat: Double, lng: Double) -> Unit
) {
    var editAddr by remember(address) { mutableStateOf(address) }
    var editLat by remember(lat) { mutableStateOf(lat) }
    var editLng by remember(lng) { mutableStateOf(lng) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Titik Lokasi Toko di Peta Indonesia", style = MaterialTheme.typography.titleMedium, color = Forest950)
                Text("Pilih langsung lokasi toko di peta seluruh Indonesia atau gunakan GPS perangkat Anda.", style = MaterialTheme.typography.bodySmall, color = Slate500)

                IndonesiaInteractiveMap(
                    lat = editLat,
                    lng = editLng,
                    pinLabel = "Lokasi Toko",
                    height = 200.dp,
                    mapProvider = mapProvider,
                    onMapProviderChange = onMapProviderChange,
                    onLocationSelected = { newLat, newLng, resolvedAddr ->
                        editLat = newLat
                        editLng = newLng
                        editAddr = resolvedAddr
                    }
                )

                OutlinedTextField(
                    value = editAddr,
                    onValueChange = { editAddr = it },
                    label = { Text("Alamat Lengkap Toko *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onSave(editAddr, editLat, editLng) },
                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Titik Lokasi Toko", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
