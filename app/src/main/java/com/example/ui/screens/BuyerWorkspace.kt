package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AccountStatus
import com.example.model.MapProviderChoice
import com.example.model.NusaMartConstants
import com.example.model.Order
import com.example.model.Product
import com.example.model.UserRole
import com.example.model.calculateDistanceKm
import com.example.model.computeShippingFee
import com.example.model.formatRupiah
import com.example.ui.components.ChatCoordinationBox
import com.example.ui.components.EcoStoreBackdropContainer
import com.example.ui.components.GlobalReportDialog
import com.example.ui.components.IndonesiaInteractiveMap
import com.example.ui.components.LiveRouteTrackingMap
import com.example.ui.components.LiveSupportChatDialog
import com.example.ui.components.NusaBottomNavItem
import com.example.ui.components.NusaMartBottomNavigationDotBar
import com.example.ui.components.NusaMartPullToRefreshBox
import com.example.ui.components.NusaMartWorkspaceDrawerScaffold
import com.example.ui.components.NusaMartWorkspaceTopBar
import com.example.ui.components.QrisVectorGraphic
import com.example.ui.components.ReportViolationDialog
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.AquaGreen
import com.example.ui.theme.AquaGreenBorder
import com.example.ui.theme.AquaGreenDeep
import com.example.ui.theme.AquaGreenSoft
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical50
import com.example.ui.theme.Botanical700
import com.example.ui.theme.Cream100
import com.example.ui.theme.Cream200
import com.example.ui.theme.EmeraldAccent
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

private enum class BuyerTab { CATALOG, CART, TRACKING, HISTORY }

@Composable
fun BuyerWorkspace(
    state: NusaMartUiState,
    viewModel: NusaMartViewModel
) {
    val user = state.currentUser ?: return
    var activeTab by remember { mutableStateOf(BuyerTab.CATALOG) }
    var detailProduct by remember { mutableStateOf<Product?>(null) }
    var receiptOrder by remember { mutableStateOf<Order?>(null) }
    var ratingOrder by remember { mutableStateOf<Order?>(null) }
    var showLiveChat by remember { mutableStateOf(false) }
    var showGlobalReport by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var selectedTrackingOrderId by remember { mutableStateOf<String?>(null) }

    val myOrders = remember(state.orders, user.id) {
        state.orders.filter { it.buyerId == user.id }
    }
    val activeOrdersCount = remember(myOrders) { myOrders.count { it.status != "Selesai" } }
    val cartCount = remember(state.cart) { state.cart.sumOf { it.qty } }

    NusaMartWorkspaceDrawerScaffold(state = state, viewModel = viewModel) { openDrawer, unreadNotifs, openNotifications ->
        EcoStoreBackdropContainer {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    NusaMartWorkspaceTopBar(
                        user = user,
                        subtitle = "Katalog Hijau, Struk & Ulasan",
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
                            NusaBottomNavItem(BuyerTab.CATALOG.name, "Katalog", Icons.Default.Store),
                            NusaBottomNavItem(BuyerTab.CART.name, "Keranjang", Icons.Default.ShoppingCart, badgeCount = cartCount),
                            NusaBottomNavItem(BuyerTab.TRACKING.name, "Lacak", Icons.Default.Navigation, badgeCount = activeOrdersCount, badgeColor = Amber400),
                            NusaBottomNavItem(BuyerTab.HISTORY.name, "Riwayat", Icons.Default.ReceiptLong)
                        ),
                        selectedId = activeTab.name,
                        onSelect = { id -> activeTab = BuyerTab.valueOf(id) }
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
                        label = "buyerTabAnimation",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            BuyerTab.CATALOG -> BuyerCatalogTab(
                                state = state,
                                viewModel = viewModel,
                                onOpenDetail = { detailProduct = it },
                                onOpenReport = { prod -> reportTarget = Triple("product", prod.id, prod.name) }
                            )
                            BuyerTab.CART -> BuyerCartCheckoutTab(
                                state = state,
                                viewModel = viewModel,
                                onOrderCreated = { created ->
                                    selectedTrackingOrderId = created.id
                                    activeTab = BuyerTab.TRACKING
                                },
                                onBrowseCatalog = { activeTab = BuyerTab.CATALOG }
                            )
                            BuyerTab.TRACKING -> BuyerLiveTrackingTab(
                                myOrders = myOrders,
                                selectedOrderId = selectedTrackingOrderId,
                                mapProvider = state.preferredMapProvider,
                                onMapProviderChange = { viewModel.setPreferredMapProvider(it) },
                                onSelectOrder = { selectedTrackingOrderId = it },
                                onConfirmDelivered = { ord -> viewModel.updateOrderStatus(ord.id, "Selesai") },
                                onOpenRating = { ratingOrder = it },
                                onSendChat = { orderId, text -> viewModel.sendChatMessage(orderId, text, "buyer") }
                            )
                            BuyerTab.HISTORY -> BuyerHistoryTab(
                                myOrders = myOrders,
                                onOpenReceipt = { receiptOrder = it },
                                onReorder = { order ->
                                    if (viewModel.reorderFromHistory(order)) {
                                        activeTab = BuyerTab.CART
                                    }
                                },
                                onOpenTracking = { order ->
                                    selectedTrackingOrderId = order.id
                                    activeTab = BuyerTab.TRACKING
                                },
                                onOpenRating = { ratingOrder = it }
                            )
                        }
                    }
                }
            }
        }
    }

    detailProduct?.let { prod ->
        ProductDetailDialog(
            product = prod,
            ratingStats = viewModel.getProductRatingStats(prod.id),
            reviews = state.productReviews.filter { it.productId == prod.id },
            onDismiss = { detailProduct = null },
            onAddToCart = { viewModel.addToCart(prod) }
        )
    }

    receiptOrder?.let { ord ->
        DigitalReceiptDialog(
            order = ord,
            onDismiss = { receiptOrder = null }
        )
    }

    ratingOrder?.let { ord ->
        RatingReviewDialog(
            order = ord,
            onDismiss = { ratingOrder = null },
            onSubmit = { pScore, pComment, cScore, cComment ->
                viewModel.submitOrderReview(ord, pScore, pComment, cScore, cComment)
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

    reportTarget?.let { (type, id, name) ->
        ReportViolationDialog(
            targetName = name,
            onDismiss = { reportTarget = null },
            onSubmit = { reason, details ->
                viewModel.submitViolationReport(type, id, name, reason, details)
                reportTarget = null
            }
        )
    }
}

@Composable
private fun BuyerCatalogTab(
    state: NusaMartUiState,
    viewModel: NusaMartViewModel,
    onOpenDetail: (Product) -> Unit,
    onOpenReport: (Product) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua Kategori") }

    val filteredProducts = remember(state.products, state.users, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        state.products.filter { prod ->
            val seller = state.users.find { it.id == prod.sellerId }
            val activeSeller = seller == null || seller.status == AccountStatus.ACTIVE
            val matchCat = selectedCategory == "Semua Kategori" || prod.category == selectedCategory
            val matchQuery = q.isEmpty() ||
                prod.name.lowercase().contains(q) ||
                prod.storeName.lowercase().contains(q) ||
                prod.specs.lowercase().contains(q)
            activeSeller && matchCat && matchQuery
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 172.dp),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Hero Banner & Search
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Forest900,
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=1200&q=80",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                        alpha = 0.28f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Brush.horizontalGradient(listOf(Forest950.copy(0.85f), Forest800.copy(0.65f))))
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = "Dukung Pedagang Lokal • Kurangi Emisi Karbon",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Belanja Segar & Berkualitas dari Toko Terdekat",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari produk, makanan, atau toko...", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Forest800) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = EmeraldAccent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("catalog_search_input")
                        )
                    }
                }
            }
        }

        // Category Filter Pills
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activeSellerCount = state.users.count { it.role == UserRole.SELLER && it.status == AccountStatus.ACTIVE }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("KATEGORI LENGKAP", style = MaterialTheme.typography.labelMedium, color = nusaTitleColor())
                        Text(
                            text = "Terhubung $activeSellerCount Toko Aktif • Produk penjual langsung tampil",
                            fontSize = 10.sp,
                            color = AquaGreenDeep
                        )
                    }
                    Text("${filteredProducts.size} produk", style = MaterialTheme.typography.labelSmall, color = AquaGreenDeep)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NusaMartConstants.CATEGORIES) { cat ->
                        val active = cat == selectedCategory
                        val chipBg by animateColorAsState(
                            targetValue = if (active) AquaGreenDeep else nusaCardColor(),
                            animationSpec = tween(180),
                            label = "buyerCatBg"
                        )
                        Surface(
                            color = chipBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (active) AquaGreen else nusaBorderColor()),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else nusaTitleColor(),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Botanical200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tidak ada produk yang cocok dengan pencarian Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            }
        } else {
            items(filteredProducts, key = { it.id }) { prod ->
                val rating = viewModel.getProductRatingStats(prod.id)
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Botanical100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .background(Botanical100)
                                .clickable { onOpenDetail(prod) }
                        ) {
                            AsyncImage(
                                model = prod.image,
                                contentDescription = prod.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = prod.category.split(" ").first(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Forest900,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                if (!prod.id.startsWith("p-10")) {
                                    Surface(
                                        color = Amber400,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "BARU",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Forest950,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onOpenReport(prod) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.9f))
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = "Laporkan produk", tint = Slate500, modifier = Modifier.size(14.dp))
                            }
                            Surface(
                                color = Forest950.copy(alpha = 0.84f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "★ ${rating.averageText} (${rating.count})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Amber400,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = prod.storeName,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Botanical700,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("Stok: ${prod.stock}", fontSize = 10.sp, color = Slate500)
                            }
                            Text(
                                text = prod.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Forest950,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenDetail(prod) }
                            )
                            Text(
                                text = prod.specs,
                                fontSize = 11.sp,
                                color = Slate500,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            HorizontalDivider(color = Botanical100)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatRupiah(prod.price),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Forest900
                                )
                                Text(
                                    text = "WA",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Forest700,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Botanical50)
                                        .clickable { openExternalUrl(context, "https://wa.me/${prod.wa}") }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { onOpenDetail(prod) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    border = BorderStroke(1.dp, Botanical200),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Text("Detail", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest950)
                                }
                                Button(
                                    onClick = { viewModel.addToCart(prod) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .testTag("add_to_cart_${prod.id}")
                                ) {
                                    Text("+ Keranjang", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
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
private fun BuyerCartCheckoutTab(
    state: NusaMartUiState,
    viewModel: NusaMartViewModel,
    onOrderCreated: (Order) -> Unit,
    onBrowseCatalog: () -> Unit
) {
    val user = state.currentUser ?: return
    if (state.cart.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Botanical300Color(), modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(12.dp))
            Text("Keranjang Belanja Kosong", style = MaterialTheme.typography.titleLarge, color = Forest950)
            Text("Tambahkan produk ramah lingkungan dari katalog terlebih dahulu.", style = MaterialTheme.typography.bodySmall, color = Slate500)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onBrowseCatalog,
                colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Jelajah Katalog", fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val defaultAddr = user.savedAddresses.firstOrNull()
    var buyerName by remember(user.id) { mutableStateOf(user.fullName) }
    var buyerPhone by remember(user.id) { mutableStateOf(user.wa.ifBlank { "081299887766" }) }
    var buyerAddress by remember(user.id) { mutableStateOf(defaultAddr?.address ?: "") }
    var pinLat by remember(user.id) { mutableStateOf(defaultAddr?.lat ?: -5.1515) }
    var pinLng by remember(user.id) { mutableStateOf(defaultAddr?.lng ?: 119.4368) }
    var courierType by remember { mutableStateOf("Bike") }
    var selectedPaymentId by remember { mutableStateOf("QRIS") }

    val firstItem = state.cart.first()
    val sellerStore = remember(state.users, firstItem.sellerId) {
        state.users.find { it.id == firstItem.sellerId }?.store
    }
    val distanceKm = calculateDistanceKm(firstItem.storeLat, firstItem.storeLng, pinLat, pinLng)
    val bikeFee = computeShippingFee(distanceKm, "Bike")
    val carFee = computeShippingFee(distanceKm, "Car")
    val shippingFee = if (courierType == "Car") carFee else bikeFee
    val subtotal = state.cart.sumOf { it.price * it.qty }
    val grandTotal = subtotal + shippingFee + NusaMartConstants.ECO_FEE_FLAT
    val selectedPayment = NusaMartConstants.PAYMENT_METHODS.first { it.id == selectedPaymentId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Checkout & Konfirmasi Pengantaran", style = MaterialTheme.typography.headlineSmall, color = Forest950)

        // Cart Items
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Item Belanja (${firstItem.storeName})", style = MaterialTheme.typography.labelLarge, color = Forest900)
                state.cart.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Botanical50)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.labelLarge, color = Forest950, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatRupiah(item.price), style = MaterialTheme.typography.bodySmall, color = Botanical700)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.changeCartQty(item.productId, -1) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Kurangi", tint = Forest900, modifier = Modifier.size(16.dp))
                            }
                            Text("${item.qty}", style = MaterialTheme.typography.labelLarge, color = Forest950)
                            IconButton(onClick = { viewModel.changeCartQty(item.productId, 1) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah", tint = Forest900, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // 1. Saved Addresses & Map Picker
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1. ALAMAT & TITIK PETA", style = MaterialTheme.typography.labelLarge, color = Forest900)
                    TextButton(onClick = { viewModel.saveAddressPreset(buyerAddress, pinLat, pinLng) }) {
                        Text("+ Simpan Alamat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest700)
                    }
                }

                if (user.savedAddresses.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        user.savedAddresses.forEach { addr ->
                            Surface(
                                color = Botanical50,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Botanical200),
                                modifier = Modifier.clickable {
                                    buyerAddress = addr.address
                                    pinLat = addr.lat
                                    pinLng = addr.lng
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Forest700, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(addr.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest900)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = buyerName,
                    onValueChange = { buyerName = it },
                    label = { Text("Nama Penerima *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = buyerPhone,
                    onValueChange = { buyerPhone = it },
                    label = { Text("No. HP / WA Aktif *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = buyerAddress,
                    onValueChange = { buyerAddress = it },
                    label = { Text("Alamat Lengkap Pengantaran *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                IndonesiaInteractiveMap(
                    lat = pinLat,
                    lng = pinLng,
                    pinLabel = "Lokasi Pengantaran",
                    height = 175.dp,
                    mapProvider = state.preferredMapProvider,
                    onMapProviderChange = { viewModel.setPreferredMapProvider(it) },
                    onLocationSelected = { lat, lng, resolvedAddr ->
                        pinLat = lat
                        pinLng = lng
                        buyerAddress = resolvedAddr
                    }
                )

                Surface(color = Botanical50, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Estimasi Jarak Pengiriman: $distanceKm km",
                        style = MaterialTheme.typography.labelLarge,
                        color = Forest700,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // 2. Courier Armada Selection
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("2. ARMADA KURIR (TARIF JARAK)", style = MaterialTheme.typography.labelLarge, color = Forest900)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CourierChoiceCard(
                        title = "Kurir Bike",
                        subtitle = "Rp 3.000/km • Cepat",
                        priceText = formatRupiah(bikeFee),
                        selected = courierType == "Bike",
                        onClick = { courierType = "Bike" },
                        modifier = Modifier.weight(1f)
                    )
                    CourierChoiceCard(
                        title = "Kurir Car",
                        subtitle = "Rp 6.500/km • Luas",
                        priceText = formatRupiah(carFee),
                        selected = courierType == "Car",
                        onClick = { courierType = "Car" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Payment Method & Grand Total
        Surface(
            color = Cream100,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Cream200)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("3. PEMBAYARAN (QRIS & 8 BANK)", style = MaterialTheme.typography.labelLarge, color = Forest900)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NusaMartConstants.PAYMENT_METHODS) { pm ->
                        val active = pm.id == selectedPaymentId
                        Surface(
                            color = if (active) Forest800 else Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (active) Forest800 else Botanical200),
                            modifier = Modifier.clickable { selectedPaymentId = pm.id }
                        ) {
                            Text(
                                text = pm.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) Color.White else Forest950,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Botanical200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedPayment.type == "qris") {
                            val storeQrisUri = sellerStore?.qrisImageUri.orEmpty()
                            val storeQrisLabel = sellerStore?.qrisMerchantName?.ifBlank { null }
                                ?: selectedPayment.account
                            Text("SCAN QRIS TOKO (${firstItem.storeName.uppercase()})", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Forest800)
                            if (storeQrisUri.isNotBlank()) {
                                AsyncImage(
                                    model = storeQrisUri,
                                    contentDescription = "QRIS Toko ${firstItem.storeName}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(132.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, Botanical200, RoundedCornerShape(12.dp))
                                )
                            } else {
                                QrisVectorGraphic()
                            }
                            Surface(
                                color = Botanical50,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Botanical200)
                            ) {
                                Text(
                                    text = storeQrisLabel,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Forest950,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        } else {
                            Text("TRANSFER ${selectedPayment.label.uppercase()}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Forest800)
                            Surface(
                                color = Botanical50,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Botanical200)
                            ) {
                                Text(
                                    text = selectedPayment.account,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Forest950,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                        if (sellerStore != null && sellerStore.bankAccountNumber.isNotBlank()) {
                            Surface(
                                color = Cream100,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Cream200),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Rekening Resmi Toko Penjual:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Forest800)
                                    Text(
                                        text = "${sellerStore.bankName} • ${sellerStore.bankAccountNumber}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Forest950
                                    )
                                    if (sellerStore.bankAccountHolder.isNotBlank()) {
                                        Text("a.n. ${sellerStore.bankAccountHolder}", fontSize = 10.sp, color = Slate500)
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Cream200)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal Produk", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Text(formatRupiah(subtotal), style = MaterialTheme.typography.labelLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Ongkir Kurir $courierType ($distanceKm km)", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Text(formatRupiah(shippingFee), style = MaterialTheme.typography.labelLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Biaya Ekosistem Hijau", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Text(formatRupiah(NusaMartConstants.ECO_FEE_FLAT), style = MaterialTheme.typography.labelLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Pembayaran", style = MaterialTheme.typography.titleMedium, color = Forest950)
                    Text(formatRupiah(grandTotal), style = MaterialTheme.typography.titleLarge, color = Forest800)
                }

                Button(
                    onClick = {
                        val order = viewModel.submitCheckout(
                            buyerName = buyerName,
                            buyerPhone = buyerPhone,
                            buyerAddress = buyerAddress,
                            buyerLat = pinLat,
                            buyerLng = pinLng,
                            courierVehicle = courierType,
                            paymentMethodLabel = selectedPayment.label
                        )
                        if (order != null) onOrderCreated(order)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("checkout_submit_button")
                ) {
                    Text("Bayar & Kirim Pesanan", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun CourierChoiceCard(
    title: String,
    subtitle: String,
    priceText: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) Botanical50 else Color.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, if (selected) Forest700 else Botanical200),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = Forest950)
            Text(priceText, style = MaterialTheme.typography.titleMedium, color = Forest700)
            Text(subtitle, fontSize = 10.sp, color = Slate500)
        }
    }
}

@Composable
private fun BuyerLiveTrackingTab(
    myOrders: List<Order>,
    selectedOrderId: String?,
    mapProvider: MapProviderChoice,
    onMapProviderChange: (MapProviderChoice) -> Unit,
    onSelectOrder: (String) -> Unit,
    onConfirmDelivered: (Order) -> Unit,
    onOpenRating: (Order) -> Unit,
    onSendChat: (orderId: String, text: String) -> Unit
) {
    if (myOrders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Belum ada pesanan untuk dilacak.", style = MaterialTheme.typography.bodyMedium, color = nusaMutedColor())
        }
        return
    }

    val activeOrder = myOrders.find { it.id == selectedOrderId } ?: myOrders.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pantauan Pesanan Live & Chat 3-Arah", style = MaterialTheme.typography.headlineSmall, color = nusaTitleColor())

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(myOrders, key = { it.id }) { ord ->
                val selected = ord.id == activeOrder.id
                val bg by animateColorAsState(if (selected) AquaGreenDeep else nusaCardColor(), tween(180), label = "trackOrdBg")
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) AquaGreen else nusaBorderColor()),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectOrder(ord.id) }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(ord.id, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else nusaTitleColor())
                        Text(ord.status, fontSize = 10.sp, color = if (selected) AquaGreenSoft else AquaGreenDeep)
                    }
                }
            }
        }

        Surface(
            color = nusaCardColor(),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, AquaGreenBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kurir ${activeOrder.courier} • ${activeOrder.status}",
                            style = MaterialTheme.typography.titleMedium,
                            color = nusaTitleColor()
                        )
                        if (!activeOrder.courierName.isNullOrBlank()) {
                            Text(
                                text = "${activeOrder.courierName} • ${activeOrder.courierCode} (${activeOrder.courierPlate})",
                                style = MaterialTheme.typography.labelMedium,
                                color = AquaGreenDeep
                            )
                        }
                    }
                    if (activeOrder.status == "Selesai" && !activeOrder.rated) {
                        Button(
                            onClick = { onOpenRating(activeOrder) },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber400, contentColor = Forest950),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("★ Beri Rating", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                if (activeOrder.status == "Dalam Pengiriman") {
                    Button(
                        onClick = { onConfirmDelivered(activeOrder) },
                        colors = ButtonDefaults.buttonColors(containerColor = AquaGreenDeep),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Konfirmasi Pesanan Sudah Diterima", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                LiveRouteTrackingMap(
                    storeName = activeOrder.storeName,
                    storeLat = activeOrder.storeLat,
                    storeLng = activeOrder.storeLng,
                    buyerAddress = activeOrder.buyerAddress,
                    buyerLat = activeOrder.buyerLat,
                    buyerLng = activeOrder.buyerLng,
                    orderStatus = activeOrder.status,
                    distanceKm = activeOrder.distanceKm,
                    courierLabel = activeOrder.courierName ?: "Menunggu Kurir",
                    mapProvider = mapProvider,
                    onMapProviderChange = onMapProviderChange
                )
            }
        }

        ChatCoordinationBox(
            title = "Chat Terhubung: Pembeli ↔ Penjual ↔ Kurir",
            messages = activeOrder.messages,
            mySenderRole = "buyer",
            placeholder = "Kirim pesan ke penjual atau kurir...",
            onSend = { text -> onSendChat(activeOrder.id, text) }
        )
    }
}

@Composable
private fun BuyerHistoryTab(
    myOrders: List<Order>,
    onOpenReceipt: (Order) -> Unit,
    onReorder: (Order) -> Unit,
    onOpenTracking: (Order) -> Unit,
    onOpenRating: (Order) -> Unit
) {
    var filter by remember { mutableStateOf("ALL") }
    val filtered = remember(myOrders, filter) {
        when (filter) {
            "ACTIVE" -> myOrders.filter { it.status != "Selesai" }
            "DONE" -> myOrders.filter { it.status == "Selesai" }
            else -> myOrders
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = nusaCardColor(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, nusaBorderColor())
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Riwayat Transaksi & Struk Digital", style = MaterialTheme.typography.titleLarge, color = nusaTitleColor())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "Semua", "ACTIVE" to "Berlangsung", "DONE" to "Selesai").forEach { (key, label) ->
                            val active = filter == key
                            val bg by animateColorAsState(if (active) AquaGreenDeep else nusaCardAltColor(), tween(180), label = "histFilterBg")
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) AquaGreen else nusaBorderColor()),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { filter = key }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else nusaTitleColor(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(color = nusaCardColor(), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Belum ada riwayat transaksi pada filter ini.", style = MaterialTheme.typography.bodySmall, color = nusaMutedColor(), modifier = Modifier.padding(24.dp))
                }
            }
        } else {
            items(filtered, key = { it.id }) { o ->
                val isDone = o.status == "Selesai"
                Surface(
                    color = nusaCardColor(),
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, nusaBorderColor())
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = Botanical100, shape = RoundedCornerShape(8.dp)) {
                                    Text(o.id, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest950, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                                Text(o.createdAt, fontSize = 11.sp, color = Slate500)
                            }
                            Surface(
                                color = if (isDone) Botanical100 else Amber100,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = o.status,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDone) Forest900 else Amber900,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(o.storeName, style = MaterialTheme.typography.titleMedium, color = Forest950)
                        Text(o.items.joinToString(" • ") { "${it.qty}x ${it.name}" }, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Kurir ${o.courier} (${o.distanceKm} km) • ${o.paymentMethod}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Botanical700
                            )
                            Text(formatRupiah(o.total), style = MaterialTheme.typography.titleMedium, color = Forest900)
                        }

                        HorizontalDivider(color = Botanical100)

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenReceipt(o) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Botanical200)
                            ) {
                                Text("Lihat Struk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest900)
                            }
                            OutlinedButton(
                                onClick = { onReorder(o) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Botanical200)
                            ) {
                                Text("Beli Lagi", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest800)
                            }
                            if (!isDone) {
                                Button(
                                    onClick = { onOpenTracking(o) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Forest800)
                                ) {
                                    Text("Lacak & Chat", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (!o.rated) {
                                Button(
                                    onClick = { onOpenRating(o) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Amber400, contentColor = Forest950)
                                ) {
                                    Text("★ Beri Rating & Ulasan", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            } else {
                                Surface(color = Botanical50, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Botanical200)) {
                                    Text("✓ Sudah Diulas", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest800, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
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
private fun Botanical300Color() = Color(0xFF95CFA9)
