package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.formatRupiah
import com.example.ui.components.ChatCoordinationBox
import com.example.ui.components.EcoStoreBackdropContainer
import com.example.ui.components.GlobalReportDialog
import com.example.ui.components.LiveRouteTrackingMap
import com.example.ui.components.LiveSupportChatDialog
import com.example.ui.components.NusaBottomNavItem
import com.example.ui.components.NusaMartBottomNavigationDotBar
import com.example.ui.components.NusaMartPullToRefreshBox
import com.example.ui.components.NusaMartWorkspaceDrawerScaffold
import com.example.ui.components.NusaMartWorkspaceTopBar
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
import com.example.ui.theme.Cream100
import com.example.ui.theme.Cream200
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Forest500
import com.example.ui.theme.Forest600
import com.example.ui.theme.Forest700
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.Slate500
import com.example.ui.theme.nusaBorderColor
import com.example.ui.theme.nusaCardColor
import com.example.ui.theme.nusaMutedColor
import com.example.ui.theme.nusaTitleColor
import com.example.viewmodel.NusaMartUiState
import com.example.viewmodel.NusaMartViewModel

private enum class CourierTab { ACTIVE, HISTORY }

@Composable
fun CourierWorkspace(
    state: NusaMartUiState,
    viewModel: NusaMartViewModel
) {
    val user = state.currentUser ?: return
    val info = user.courierInfo ?: return
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var activeTab by remember { mutableStateOf(CourierTab.ACTIVE) }
    var showLiveChat by remember { mutableStateOf(false) }
    var showGlobalReport by remember { mutableStateOf(false) }

    val matchingOrders = remember(state.orders, info.vehicleType) {
        state.orders.filter { it.courier == info.vehicleType }
    }
    val availableCount = matchingOrders.count { it.status == "Menunggu Konfirmasi" || it.status == "Diproses Penjual" }
    val activeCount = matchingOrders.count { it.status == "Dalam Pengiriman" && it.courierId == user.id }
    val doneOrders = matchingOrders.filter { it.status == "Selesai" && it.courierId == user.id }
    val earnings = doneOrders.sumOf { it.shippingCost }
    val courierRating = viewModel.getCourierRatingStats(user.id)

    NusaMartWorkspaceDrawerScaffold(state = state, viewModel = viewModel) { openDrawer, unreadNotifs, openNotifications ->
        EcoStoreBackdropContainer {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    NusaMartWorkspaceTopBar(
                        user = user,
                        subtitle = "Pengantaran Rute & Ongkir",
                        onLogout = { viewModel.logout() },
                        onOpenDrawer = openDrawer,
                        unreadNotificationsCount = unreadNotifs,
                        onOpenNotifications = openNotifications,
                        onOpenLiveChat = { showLiveChat = true },
                        onOpenReport = { showGlobalReport = true }
                    )
                },
                bottomBar = {
                    NusaMartBottomNavigationDotBar(
                        items = listOf(
                            NusaBottomNavItem(CourierTab.ACTIVE.name, "Tugas Aktif", Icons.Default.TwoWheeler, badgeCount = availableCount + activeCount),
                            NusaBottomNavItem(CourierTab.HISTORY.name, "Riwayat & Rating", Icons.Default.History)
                        ),
                        selectedId = activeTab.name,
                        onSelect = { id -> activeTab = CourierTab.valueOf(id) }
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
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = spring(0.8f, 450f)))
                                .togetherWith(fadeOut(tween(150)))
                        },
                        label = "courierTabAnim",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        LazyColumn(
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Digital Courier ID Card
                            item {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = Forest950,
                                    shadowElevation = 6.dp
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Brush.horizontalGradient(listOf(Forest950, Forest900, AquaGreenDeep)))
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            AsyncImage(
                                                model = user.avatar,
                                                contentDescription = user.fullName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color.White)
                                                    .border(2.dp, AquaGreen, RoundedCornerShape(14.dp))
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(user.fullName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Surface(color = AquaGreen.copy(alpha = 0.25f), shape = RoundedCornerShape(99.dp)) {
                                                        Text(
                                                            text = if (info.vehicleType == "Bike") "Armada Bike" else "Armada Car",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = AquaGreen,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Surface(color = Amber400, shape = RoundedCornerShape(99.dp)) {
                                                        Text(
                                                            text = "★ ${courierRating.averageText} (${courierRating.count})",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Forest950,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text("@${user.username} • WA: +${info.wa}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                            }
                                        }

                                        Surface(
                                            color = Color.White.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, AquaGreen.copy(alpha = 0.5f))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("KODE UNIK KURIR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AquaGreen)
                                                    Text(info.uniqueCode, fontFamily = FontFamily.Monospace, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Amber400)
                                                    Text("PLAT: ${info.plateNumber}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }
                                                IconButton(
                                                    onClick = {
                                                        clipboard.setText(AnnotatedString(info.uniqueCode))
                                                        viewModel.showToast("Kode Unik Tersalin", info.uniqueCode)
                                                    },
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(AquaGreenDeep)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin Kode Unik", tint = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Stats Row
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    CourierStatBox("Tersedia", "$availableCount", Amber900, Modifier.weight(1f))
                                    CourierStatBox("Diantar", "$activeCount", AquaGreenDeep, Modifier.weight(1f))
                                    CourierStatBox("Selesai", "${doneOrders.size}", nusaTitleColor(), Modifier.weight(1f))
                                    CourierStatBox("Ongkir", formatRupiah(earnings), AquaGreenDeep, Modifier.weight(1.4f))
                                }
                            }

                            if (tab == CourierTab.ACTIVE) {
                val activeList = matchingOrders.filter { it.status != "Selesai" }
                if (activeList.isEmpty()) {
                    item {
                        Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Belum ada tugas pengantaran aktif untuk armada ${info.vehicleType}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                } else {
                    items(activeList, key = { it.id }) { o ->
                        val sellerUser = state.users.find { it.id == o.sellerId }
                        val sellerAddr = sellerUser?.store?.address ?: "Lokasi Toko Penjual"
                        val sellerWa = sellerUser?.store?.wa ?: ""
                        val buyerWa = if (o.buyerPhone.startsWith("0")) "62" + o.buyerPhone.drop(1) else o.buyerPhone
                        val gmapsRoute = "https://www.google.com/maps/dir/?api=1&origin=${o.storeLat},${o.storeLng}&destination=${o.buyerLat},${o.buyerLng}"
                        val isAssignedToMe = o.courierId == user.id
                        val isUnassigned = o.courierId == null

                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(22.dp),
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, Botanical200)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = Forest950, shape = RoundedCornerShape(8.dp)) {
                                            Text(o.id, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                        Surface(color = Botanical100, shape = RoundedCornerShape(8.dp)) {
                                            Text("${o.distanceKm} km • ${formatRupiah(o.shippingCost)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest800, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                    }
                                    Surface(color = Amber100, shape = RoundedCornerShape(99.dp)) {
                                        Text(o.status, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Amber900, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }

                                Surface(color = Botanical50, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Botanical200), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("1. JEMPUT DI PENJUAL", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Forest800)
                                        Text(o.storeName, style = MaterialTheme.typography.labelLarge, color = Forest950)
                                        Text(sellerAddr, fontSize = 11.sp, color = Slate500)
                                        if (sellerWa.isNotBlank()) {
                                            Text("WA Penjual ↗", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest700, modifier = Modifier.clickable { openExternalUrl(context, "https://wa.me/$sellerWa") })
                                        }
                                    }
                                }

                                Surface(color = Cream100, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Cream200), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("2. ANTAR KE PEMBELI", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Amber900)
                                        Text(o.buyerName, style = MaterialTheme.typography.labelLarge, color = Forest950)
                                        Text(o.buyerAddress, fontSize = 11.sp, color = Slate500)
                                        Text("WA Pembeli (${o.buyerPhone}) ↗", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest700, modifier = Modifier.clickable { openExternalUrl(context, "https://wa.me/$buyerWa") })
                                    }
                                }

                                LiveRouteTrackingMap(
                                    storeName = o.storeName,
                                    storeLat = o.storeLat,
                                    storeLng = o.storeLng,
                                    buyerAddress = o.buyerAddress,
                                    buyerLat = o.buyerLat,
                                    buyerLng = o.buyerLng,
                                    orderStatus = o.status,
                                    distanceKm = o.distanceKm,
                                    courierLabel = info.uniqueCode,
                                    height = 155.dp,
                                    mapProvider = state.preferredMapProvider,
                                    onMapProviderChange = { viewModel.setPreferredMapProvider(it) }
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Paket: ${o.items.joinToString(", ") { "${it.qty}x ${it.name}" }}",
                                        fontSize = 11.sp,
                                        color = Slate500,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { openExternalUrl(context, gmapsRoute) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Blue700),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Rute", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(3.dp))
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                                    }
                                }

                                if ((o.status == "Menunggu Konfirmasi" || o.status == "Diproses Penjual") && (isUnassigned || isAssignedToMe)) {
                                    Button(
                                        onClick = { viewModel.courierAcceptAndPickup(o.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Ambil Order & Jemput (${info.uniqueCode})", fontWeight = FontWeight.Bold)
                                    }
                                } else if (o.status == "Dalam Pengiriman" && isAssignedToMe) {
                                    Button(
                                        onClick = { viewModel.courierCompleteDelivery(o.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Forest600),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Konfirmasi Pesanan Tiba & Selesai", fontWeight = FontWeight.Bold)
                                    }
                                }

                                ChatCoordinationBox(
                                    title = "Chat Koordinasi 3-Arah",
                                    messages = o.messages,
                                    mySenderRole = "courier",
                                    placeholder = "Kabari penjual/pembeli...",
                                    onSend = { text -> viewModel.sendChatMessage(o.id, text, "courier") }
                                )
                            }
                        }
                    }
                }
            } else {
                if (doneOrders.isEmpty()) {
                    item {
                        Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Belum ada riwayat pengantaran selesai.", style = MaterialTheme.typography.bodySmall, color = Slate500, modifier = Modifier.padding(24.dp))
                        }
                    }
                } else {
                    items(doneOrders, key = { it.id }) { o ->
                        val cRev = state.courierReviews.find { it.orderId == o.id && it.courierId == user.id }
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Botanical200)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${o.id} • ${o.createdAt}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Slate500)
                                    Text("${o.storeName} → ${o.buyerName}", style = MaterialTheme.typography.labelLarge, color = Forest950)
                                    Text("Jarak: ${o.distanceKm} km • ${o.buyerAddress}", fontSize = 11.sp, color = Slate500)
                                    if (cRev != null) {
                                        Surface(color = Amber100, shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                                            Text("★ ${cRev.rating}/5: \"${cRev.comment}\"", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Amber900, modifier = Modifier.padding(8.dp))
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Ongkir", fontSize = 10.sp, color = Forest700)
                                    Text(formatRupiah(o.shippingCost), style = MaterialTheme.typography.titleMedium, color = Forest800)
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
        }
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
}

@Composable
private fun CourierStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = nusaCardColor(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, nusaBorderColor())
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = nusaMutedColor())
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = color, maxLines = 1)
        }
    }
}
