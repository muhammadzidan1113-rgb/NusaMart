package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.model.AccountStatus
import com.example.model.NusaMartConstants
import com.example.model.User
import com.example.model.UserRole
import com.example.model.formatRupiah
import com.example.ui.components.ChatCoordinationBox
import com.example.ui.components.EcoStoreBackdropContainer
import com.example.ui.components.GlobalReportDialog
import com.example.ui.components.LiveSupportChatDialog
import com.example.ui.components.NusaBottomNavItem
import com.example.ui.components.NusaMartBottomNavigationDotBar
import com.example.ui.components.NusaMartPullToRefreshBox
import com.example.ui.components.NusaMartWorkspaceDrawerScaffold
import com.example.ui.components.NusaMartWorkspaceTopBar
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.AquaGreen
import com.example.ui.theme.AquaGreenBorder
import com.example.ui.theme.AquaGreenDeep
import com.example.ui.theme.AquaGreenSoft
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical700
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Forest600
import com.example.ui.theme.Forest700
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

private enum class EditorTab(val label: String) {
    TRANSACTIONS("Transaksi"),
    MENUS("Semua Menu"),
    USERS("Akun"),
    REVIEWS("Rating & Ulasan"),
    LIVE_CHAT("Live Chat"),
    REPORTS("Laporan")
}

@Composable
fun EditorWorkspace(
    state: NusaMartUiState,
    viewModel: NusaMartViewModel
) {
    val user = state.currentUser ?: return
    if (user.googleLinked != NusaMartConstants.EDITOR_EMAIL) return

    var activeTab by remember { mutableStateOf(EditorTab.TRANSACTIONS) }
    var showLiveChatDialog by remember { mutableStateOf(false) }
    var showGlobalReport by remember { mutableStateOf(false) }
    var supportReplyDraft by remember { mutableStateOf("") }
    var warningTargetUser by remember { mutableStateOf<User?>(null) }
    var deleteTargetUser by remember { mutableStateOf<User?>(null) }

    val pendingReports = remember(state.reports) {
        state.reports.count { it.status == "Menunggu Tindakan" }
    }
    val totalReviews = state.productReviews.size + state.courierReviews.size

    val cardBg = nusaCardColor()
    val cardAltBg = nusaCardAltColor()
    val borderCol = nusaBorderColor()
    val titleCol = nusaTitleColor()
    val mutedCol = nusaMutedColor()
    val isDark = LocalIsDarkTheme.current

    NusaMartWorkspaceDrawerScaffold(state = state, viewModel = viewModel) { openDrawer, unreadNotifs, openNotifications ->
        EcoStoreBackdropContainer {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    NusaMartWorkspaceTopBar(
                        user = user,
                        subtitle = "Pengawasan Penuh Ekosistem",
                        onLogout = { viewModel.logout() },
                        onOpenDrawer = openDrawer,
                        unreadNotificationsCount = unreadNotifs,
                        onOpenNotifications = openNotifications,
                        onOpenLiveChat = { showLiveChatDialog = true },
                        onOpenReport = { showGlobalReport = true }
                    )
                },
                bottomBar = {
                    NusaMartBottomNavigationDotBar(
                        items = listOf(
                            NusaBottomNavItem(EditorTab.TRANSACTIONS.name, "Transaksi", Icons.Default.ReceiptLong),
                            NusaBottomNavItem(EditorTab.MENUS.name, "Menu", Icons.Default.Inventory2),
                            NusaBottomNavItem(EditorTab.USERS.name, "Akun", Icons.Default.Group, badgeCount = state.users.size),
                            NusaBottomNavItem(EditorTab.REVIEWS.name, "Ulasan", Icons.Default.Star),
                            NusaBottomNavItem(
                                EditorTab.REPORTS.name,
                                "Laporan",
                                Icons.Default.ReportProblem,
                                badgeCount = pendingReports,
                                badgeColor = Rose600
                            )
                        ),
                        selectedId = activeTab.name,
                        onSelect = { id -> activeTab = EditorTab.valueOf(id) }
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
                        label = "editorTabAnimation",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        LazyColumn(
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = Forest950,
                                    border = BorderStroke(1.5.dp, AquaGreen.copy(alpha = 0.6f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Shield,
                                                contentDescription = null,
                                                tint = AquaGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                "Ruang Kendali Eksklusif Editor & Manager Pusat",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AquaGreen
                                            )
                                        }
                                        Text(
                                            "Pengawasan Seluruh Ekosistem NusaMart",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                        Text(
                                            "Login terverifikasi: ${NusaMartConstants.EDITOR_EMAIL}",
                                            fontSize = 11.sp,
                                            color = EmeraldAccent
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            EditorStatPill("Transaksi", "${state.orders.size}", AquaGreen, Modifier.weight(1f)) {
                                                activeTab = EditorTab.TRANSACTIONS
                                            }
                                            EditorStatPill("Semua Menu", "${state.products.size}", Color.White, Modifier.weight(1f)) {
                                                activeTab = EditorTab.MENUS
                                            }
                                            EditorStatPill("Akun", "${state.users.size}", Amber400, Modifier.weight(1f)) {
                                                activeTab = EditorTab.USERS
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            EditorStatPill("Ulasan", "$totalReviews", Amber400, Modifier.weight(1f)) {
                                                activeTab = EditorTab.REVIEWS
                                            }
                                            EditorStatPill("Live Chat", "${state.supportChats.size}", AquaGreen, Modifier.weight(1f)) {
                                                activeTab = EditorTab.LIVE_CHAT
                                            }
                                            EditorStatPill("Laporan", "$pendingReports", Rose100, Modifier.weight(1f)) {
                                                activeTab = EditorTab.REPORTS
                                            }
                                        }
                                    }
                                }
                            }

                            // 6-Tab Monitoring Switcher Strip with Aqua Green animated selection
                            item {
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    EditorTab.entries.forEach { entry ->
                                        val selected = tab == entry
                                        val countSuffix = when (entry) {
                                            EditorTab.TRANSACTIONS -> " (${state.orders.size})"
                                            EditorTab.MENUS -> " (${state.products.size})"
                                            EditorTab.USERS -> " (${state.users.size})"
                                            EditorTab.REVIEWS -> " ($totalReviews)"
                                            EditorTab.LIVE_CHAT -> " (${state.supportChats.size})"
                                            EditorTab.REPORTS -> " ($pendingReports)"
                                        }
                                        val chipBg by animateColorAsState(
                                            targetValue = if (selected) AquaGreenDeep else cardBg,
                                            animationSpec = tween(220),
                                            label = "editorChipBg_${entry.name}"
                                        )
                                        val chipBorder by animateColorAsState(
                                            targetValue = if (selected) AquaGreen else borderCol,
                                            animationSpec = tween(220),
                                            label = "editorChipBorder_${entry.name}"
                                        )
                                        val chipText by animateColorAsState(
                                            targetValue = if (selected) Color.White else titleCol,
                                            animationSpec = tween(220),
                                            label = "editorChipText_${entry.name}"
                                        )
                                        val chipScale by animateFloatAsState(
                                            targetValue = if (selected) 1.03f else 1f,
                                            animationSpec = spring(0.7f, 450f),
                                            label = "editorChipScale_${entry.name}"
                                        )

                                        Surface(
                                            color = chipBg,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.2.dp, chipBorder),
                                            modifier = Modifier
                                                .scale(chipScale)
                                                .heightIn(min = 44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { activeTab = entry }
                                                .testTag("editor_tab_${entry.name.lowercase()}")
                                        ) {
                                            BoxLikeTextRow(
                                                text = "${entry.label}$countSuffix",
                                                textColor = chipText
                                            )
                                        }
                                    }
                                }
                            }

                            when (tab) {
                                EditorTab.TRANSACTIONS -> {
                                    if (state.orders.isEmpty()) {
                                        item {
                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(1.dp, borderCol),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    "Belum ada transaksi di ekosistem.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = mutedCol,
                                                    modifier = Modifier.padding(20.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        items(state.orders, key = { it.id }) { o ->
                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(1.dp, borderCol)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            "${o.id} • ${o.createdAt}",
                                                            fontFamily = FontFamily.Monospace,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = titleCol
                                                        )
                                                        Surface(
                                                            color = if (isDark) AquaGreenDeep.copy(alpha = 0.35f) else AquaGreenSoft,
                                                            shape = RoundedCornerShape(99.dp),
                                                            border = BorderStroke(1.dp, AquaGreenBorder)
                                                        ) {
                                                            Text(
                                                                o.status,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = if (isDark) AquaGreen else AquaGreenDeep,
                                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        "${o.storeName} → ${o.buyerName} (${o.buyerPhone})",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = titleCol
                                                    )
                                                    Text(
                                                        "Item: ${o.items.joinToString(", ") { "${it.qty}x ${it.name}" }}",
                                                        fontSize = 11.sp,
                                                        color = mutedCol
                                                    )
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = "Kurir ${o.courier} (${o.courierCode ?: "Menunggu"}) • ${o.distanceKm} km",
                                                            fontSize = 11.sp,
                                                            color = if (isDark) AquaGreen else Botanical700
                                                        )
                                                        Text(
                                                            "${o.paymentMethod} • ${formatRupiah(o.total)}",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = if (isDark) AquaGreen else AquaGreenDeep
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                EditorTab.MENUS -> {
                                    if (state.products.isEmpty()) {
                                        item {
                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(1.dp, borderCol),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    "Belum ada menu/produk yang diupload penjual.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = mutedCol,
                                                    modifier = Modifier.padding(20.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        items(state.products, key = { it.id }) { prod ->
                                            val rating = viewModel.getProductRatingStats(prod.id)
                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(1.dp, borderCol)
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
                                                            .size(72.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(Botanical100)
                                                    )
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Text(
                                                            prod.storeName,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isDark) AquaGreen else AquaGreenDeep,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            prod.name,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = titleCol,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            "${prod.category} • ★ ${rating.averageText} (${rating.count})",
                                                            fontSize = 10.sp,
                                                            color = if (isDark) Amber400 else Amber900
                                                        )
                                                        Text(
                                                            "${formatRupiah(prod.price)} • Stok: ${prod.stock}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = titleCol
                                                        )
                                                    }
                                                    IconButton(onClick = { viewModel.deleteProduct(prod.id) }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Hapus menu", tint = Rose600)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                EditorTab.USERS -> {
                                    if (state.users.isEmpty()) {
                                        item {
                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(1.dp, borderCol),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    "Belum ada akun pengguna terdaftar.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = mutedCol,
                                                    modifier = Modifier.padding(20.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        items(state.users, key = { it.id }) { u ->
                                            val sub = u.store?.let { "${it.name} (${it.address})" }
                                                ?: u.courierInfo?.let { "${it.uniqueCode} • ${it.plateNumber} • ${it.vehicleType}" }
                                                ?: "@${u.username} • WA: ${u.wa.ifBlank { "-" }}"
                                            val isActive = u.status == AccountStatus.ACTIVE
                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (u.warningCount > 0) Amber400 else borderCol
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        AsyncImage(
                                                            model = u.avatar,
                                                            contentDescription = u.fullName,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size(46.dp)
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .background(Botanical100)
                                                        )
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Text(
                                                                    "${u.fullName} (${u.role.label})",
                                                                    style = MaterialTheme.typography.labelLarge,
                                                                    color = titleCol,
                                                                    modifier = Modifier.weight(1f, fill = false)
                                                                )
                                                                Surface(
                                                                    color = if (isActive) AquaGreenSoft else Rose50,
                                                                    shape = RoundedCornerShape(99.dp)
                                                                ) {
                                                                    Text(
                                                                        if (isActive) "Aktif" else "Ditutup",
                                                                        fontSize = 9.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (isActive) AquaGreenDeep else Rose600,
                                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                                    )
                                                                }
                                                            }
                                                            Text(
                                                                sub,
                                                                fontSize = 11.sp,
                                                                color = mutedCol,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                "Gmail: ${u.googleLinked.ifBlank { "-" }}",
                                                                fontSize = 10.sp,
                                                                color = if (isDark) AquaGreen else Botanical700
                                                            )
                                                        }
                                                    }

                                                    if (u.warningCount > 0) {
                                                        Surface(
                                                            color = Amber100,
                                                            shape = RoundedCornerShape(10.dp),
                                                            border = BorderStroke(1.dp, Amber400),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Icon(
                                                                    Icons.Default.Warning,
                                                                    contentDescription = "Peringatan",
                                                                    tint = Amber900,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                                Text(
                                                                    "Peringatan (${u.warningCount}x): ${u.warningMessage.ifBlank { "Peringatan resmi Editor Pusat" }}",
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = Amber900
                                                                )
                                                            }
                                                        }
                                                    }

                                                    if (u.role != UserRole.EDITOR) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            OutlinedButton(
                                                                onClick = { warningTargetUser = u },
                                                                colors = ButtonDefaults.outlinedButtonColors(
                                                                    containerColor = Amber100,
                                                                    contentColor = Amber900
                                                                ),
                                                                border = BorderStroke(1.dp, Amber400),
                                                                shape = RoundedCornerShape(10.dp),
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("warn_user_button_${u.id}")
                                                            ) {
                                                                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp))
                                                                Spacer(Modifier.width(4.dp))
                                                                Text("Peringatkan", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                            }

                                                            if (isActive) {
                                                                OutlinedButton(
                                                                    onClick = { viewModel.toggleUserSuspension(u.id, AccountStatus.SUSPENDED) },
                                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                                        containerColor = Rose50,
                                                                        contentColor = Rose600
                                                                    ),
                                                                    border = BorderStroke(1.dp, Rose100),
                                                                    shape = RoundedCornerShape(10.dp),
                                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .heightIn(min = 48.dp)
                                                                        .testTag("suspend_user_button_${u.id}")
                                                                ) {
                                                                    Text("Tutup Akun", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                                }
                                                            } else {
                                                                Button(
                                                                    onClick = { viewModel.toggleUserSuspension(u.id, AccountStatus.ACTIVE) },
                                                                    colors = ButtonDefaults.buttonColors(containerColor = AquaGreenDeep),
                                                                    shape = RoundedCornerShape(10.dp),
                                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .heightIn(min = 48.dp)
                                                                        .testTag("activate_user_button_${u.id}")
                                                                ) {
                                                                    Text("Aktifkan", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                                }
                                                            }

                                                            OutlinedButton(
                                                                onClick = { deleteTargetUser = u },
                                                                colors = ButtonDefaults.outlinedButtonColors(
                                                                    containerColor = Color.Transparent,
                                                                    contentColor = Rose600
                                                                ),
                                                                border = BorderStroke(1.dp, Rose600),
                                                                shape = RoundedCornerShape(10.dp),
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("delete_user_button_${u.id}")
                                                            ) {
                                                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(14.dp))
                                                                Spacer(Modifier.width(4.dp))
                                                                Text("Hapus", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                EditorTab.REVIEWS -> {
                                    item {
                                        Text(
                                            "Ulasan Produk & Toko (${state.productReviews.size})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = titleCol
                                        )
                                    }
                                    items(state.productReviews, key = { it.id }) { rev ->
                                        Surface(
                                            color = cardBg,
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(1.dp, borderCol)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            "${rev.buyerName} → ${rev.productName}",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = titleCol
                                                        )
                                                        Text(
                                                            "Order: ${rev.orderId} • ${rev.createdAt}",
                                                            fontSize = 10.sp,
                                                            color = mutedCol
                                                        )
                                                    }
                                                    Text(
                                                        "★".repeat(rev.rating) + "☆".repeat(5 - rev.rating),
                                                        color = Amber400,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Surface(
                                                    color = cardAltBg,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        "\"${rev.comment}\"",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = titleCol,
                                                        modifier = Modifier.padding(10.dp)
                                                    )
                                                }
                                                if (rev.sellerReply.isNotBlank()) {
                                                    Surface(
                                                        color = if (isDark) AquaGreenDeep.copy(alpha = 0.25f) else AquaGreenSoft,
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(1.dp, AquaGreenBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            "Balasan Penjual: ${rev.sellerReply}",
                                                            fontSize = 11.sp,
                                                            color = if (isDark) AquaGreen else Forest900,
                                                            modifier = Modifier.padding(8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        Text(
                                            "Rating & Ulasan Kurir (${state.courierReviews.size})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = titleCol
                                        )
                                    }
                                    items(state.courierReviews, key = { it.id }) { cRev ->
                                        val courierUser = state.users.find { it.id == cRev.courierId }
                                        Surface(
                                            color = cardBg,
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(1.dp, borderCol)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            "${cRev.buyerName} → Kurir ${courierUser?.fullName ?: cRev.courierId}",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = titleCol
                                                        )
                                                        Text(
                                                            "Order: ${cRev.orderId} • ${cRev.createdAt}",
                                                            fontSize = 10.sp,
                                                            color = mutedCol
                                                        )
                                                    }
                                                    Text(
                                                        "★".repeat(cRev.rating) + "☆".repeat(5 - cRev.rating),
                                                        color = Amber400,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Surface(
                                                    color = Amber100,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        "\"${cRev.comment}\"",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Amber900,
                                                        modifier = Modifier.padding(10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                EditorTab.LIVE_CHAT -> {
                                    item {
                                        Surface(
                                            color = cardBg,
                                            shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.dp, borderCol)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(
                                                    "Live Chat Pembeli & Mitra → Pusat",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = titleCol
                                                )
                                                Text(
                                                    "Pantau dan balas pesan live chat langsung dari pembeli, penjual, dan kurir.",
                                                    fontSize = 11.sp,
                                                    color = mutedCol
                                                )

                                                state.supportChats.forEach { msg ->
                                                    val isEditor = msg.senderId == user.id
                                                    Surface(
                                                        color = if (isEditor) AquaGreenDeep else cardAltBg,
                                                        shape = RoundedCornerShape(12.dp),
                                                        border = BorderStroke(1.dp, if (isEditor) AquaGreen else borderCol),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(10.dp),
                                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                                        ) {
                                                            Text(
                                                                text = "${msg.senderName} (${msg.senderRole}) • ${msg.time}",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isEditor) AquaGreenSoft else if (isDark) AquaGreen else Forest700
                                                            )
                                                            Text(
                                                                text = msg.text,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = if (isEditor) Color.White else titleCol
                                                            )
                                                        }
                                                    }
                                                }

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    OutlinedTextField(
                                                        value = supportReplyDraft,
                                                        onValueChange = { supportReplyDraft = it },
                                                        placeholder = { Text("Balas live chat sebagai Editor Pusat...", fontSize = 12.sp) },
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            if (supportReplyDraft.isNotBlank()) {
                                                                viewModel.sendLiveSupportMessage(supportReplyDraft)
                                                                supportReplyDraft = ""
                                                            }
                                                        },
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(AquaGreenDeep)
                                                    ) {
                                                        Icon(
                                                            Icons.AutoMirrored.Filled.Send,
                                                            contentDescription = "Kirim Balasan",
                                                            tint = Color.White
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        Text(
                                            "Pantauan Chat Pesanan Pembeli (${state.orders.size})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = titleCol
                                        )
                                    }

                                    items(state.orders, key = { "chat-${it.id}" }) { ord ->
                                        Surface(
                                            color = cardBg,
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(1.dp, borderCol)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    "${ord.id} • ${ord.buyerName} ↔ ${ord.storeName}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = titleCol
                                                )
                                                ChatCoordinationBox(
                                                    title = "Ruang Chat Order (${ord.status})",
                                                    messages = ord.messages,
                                                    mySenderRole = "editor",
                                                    placeholder = "Intervensi / balas sebagai Editor...",
                                                    onSend = { text -> viewModel.sendChatMessage(ord.id, text, "editor") }
                                                )
                                            }
                                        }
                                    }
                                }

                                EditorTab.REPORTS -> {
                                    if (state.reports.isEmpty()) {
                                        item {
                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(18.dp),
                                                border = BorderStroke(1.dp, borderCol),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    "Belum ada laporan pelanggaran.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = mutedCol,
                                                    modifier = Modifier.padding(20.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        items(state.reports, key = { it.id }) { rep ->
                                            var targetUserId = rep.targetId
                                            if (rep.targetType == "product") {
                                                val prod = state.products.find { it.id == rep.targetId }
                                                if (prod != null) targetUserId = prod.sellerId
                                            }
                                            val targetUser = state.users.find { it.id == targetUserId }
                                            val isSuspended = targetUser?.status == AccountStatus.SUSPENDED

                                            Surface(
                                                color = cardBg,
                                                shape = RoundedCornerShape(20.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (rep.status == "Menunggu Tindakan") Rose600 else borderCol
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            rep.reason,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = Rose600,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Surface(color = Rose100, shape = RoundedCornerShape(99.dp)) {
                                                            Text(
                                                                rep.status,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Rose600,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        "${rep.targetName} • oleh ${rep.reporterName}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = titleCol
                                                    )
                                                    Surface(
                                                        color = cardAltBg,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            rep.details,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = titleCol,
                                                            modifier = Modifier.padding(10.dp)
                                                        )
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        if (targetUser != null && !isSuspended) {
                                                            Button(
                                                                onClick = { viewModel.adminTerminateAccount(targetUser.id, rep.id) },
                                                                colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                                                                shape = RoundedCornerShape(10.dp),
                                                                modifier = Modifier.heightIn(min = 48.dp)
                                                            ) {
                                                                Text("Tutup Akun Pelanggar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                        if (rep.status == "Menunggu Tindakan") {
                                                            OutlinedButton(
                                                                onClick = { viewModel.resolveReportOnly(rep.id) },
                                                                shape = RoundedCornerShape(10.dp),
                                                                modifier = Modifier.heightIn(min = 48.dp)
                                                            ) {
                                                                Text("Tandai Selesai", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
            }
        }
    }

    warningTargetUser?.let { target ->
        EditorWarningInputDialog(
            targetUser = target,
            onDismiss = { warningTargetUser = null },
            onConfirm = { message ->
                viewModel.warnUserAccount(target.id, message)
                warningTargetUser = null
            }
        )
    }

    deleteTargetUser?.let { target ->
        EditorDeleteUserConfirmDialog(
            targetUser = target,
            onDismiss = { deleteTargetUser = null },
            onConfirm = {
                viewModel.deleteUserAccount(target.id)
                deleteTargetUser = null
            }
        )
    }

    if (showLiveChatDialog) {
        LiveSupportChatDialog(
            currentUser = user,
            messages = state.supportChats,
            onDismiss = { showLiveChatDialog = false },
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
private fun BoxLikeTextRow(text: String, textColor: Color) {
    Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun EditorWarningInputDialog(
    targetUser: User,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    val cardBg = nusaCardColor()
    val titleCol = nusaTitleColor()
    val mutedCol = nusaMutedColor()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = cardBg,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, Amber400),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Amber400)
                        Text("Kirim Peringatan Akun", style = MaterialTheme.typography.titleMedium, color = titleCol)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = mutedCol)
                    }
                }
                Text(
                    "Target: ${targetUser.fullName} (${targetUser.role.label})",
                    style = MaterialTheme.typography.labelLarge,
                    color = AquaGreenDeep
                )
                Text(
                    "Catatan peringatan ini hanya tampil dan dikelola di panel serta Pusat Notifikasi Editor/Manager.",
                    fontSize = 11.sp,
                    color = mutedCol
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Alasan / isi peringatan") },
                    placeholder = { Text("Contoh: Pastikan deskripsi & foto produk sesuai...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warning_reason_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                    Button(
                        onClick = { onConfirm(message) },
                        colors = ButtonDefaults.buttonColors(containerColor = Amber900),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("confirm_send_warning_button")
                    ) {
                        Text("Kirim Peringatan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorDeleteUserConfirmDialog(
    targetUser: User,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val cardBg = nusaCardColor()
    val titleCol = nusaTitleColor()
    val mutedCol = nusaMutedColor()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = cardBg,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, Rose600),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Rose600)
                    Text("Hapus Akun Permanen", style = MaterialTheme.typography.titleMedium, color = Rose600)
                }
                Text(
                    "Anda yakin ingin menghapus akun \"${targetUser.fullName}\" (${targetUser.role.label})? " +
                        "Akun dan produk milik akun tersebut akan dihapus secara permanen dari ekosistem.",
                    style = MaterialTheme.typography.bodySmall,
                    color = titleCol
                )
                Text(
                    "Tindakan ini tidak dapat dibatalkan.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = mutedCol
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("confirm_delete_user_button")
                    ) {
                        Text("Hapus Permanen", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorStatPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AquaGreen.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, color = AquaGreen, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor)
        }
    }
}
