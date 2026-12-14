package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.NusaMartConstants
import com.example.model.UserRole
import com.example.ui.components.AppDownloadShareDialog
import com.example.ui.components.NusaMartAppLogo
import com.example.ui.components.openExternalUrl
import com.example.web.NusaMartLocalWebServer
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber900
import com.example.ui.theme.AquaGreen
import com.example.ui.theme.AquaGreenBorder
import com.example.ui.theme.AquaGreenBright
import com.example.ui.theme.AquaGreenDeep
import com.example.ui.theme.AquaGreenSoft
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical50
import com.example.ui.theme.Cream50
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Forest600
import com.example.ui.theme.Forest700
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.Slate500
import com.example.ui.theme.nusaBorderColor
import com.example.ui.theme.nusaCardAltColor
import com.example.ui.theme.nusaCardColor
import com.example.ui.theme.nusaMutedColor
import com.example.ui.theme.nusaTitleColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
    onOpenAuth: (isRegister: Boolean, role: UserRole) -> Unit,
    onOpenEditorLogin: () -> Unit
) {
    val context = LocalContext.current
    val slides = NusaMartConstants.HERO_SLIDES
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    var showAppShareDialog by remember { mutableStateOf(false) }

    val isDark = LocalIsDarkTheme.current
    val pageBg = if (isDark) Forest950 else Cream50

    LaunchedEffect(pagerState.currentPage) {
        delay(4200L)
        val next = (pagerState.currentPage + 1) % slides.size
        pagerState.animateScrollToPage(next)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .verticalScroll(rememberScrollState())
    ) {
        // HERO SECTION WITH FOREST & AQUA GREEN BACKDROP
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Forest950)
        ) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1511497584788-876760111969?auto=format&fit=crop&w=1600&q=85",
                contentDescription = "Latar Hutan Tropis NusaMart",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Forest950.copy(alpha = 0.88f),
                                AquaGreenDeep.copy(alpha = 0.45f),
                                pageBg
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Top Brand Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        NusaMartAppLogo(size = 44.dp, cornerRadius = 14.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "NusaMart MarketPlace",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Perdagangan Hijau • Selamatkan Bumi",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AquaGreenBright
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = AquaGreenDeep.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AquaGreen),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showAppShareDialog = true }
                                .testTag("landing_download_apk_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Akses Browser, APK & iOS",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Web • APK",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            color = AquaGreen,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenAuth(false, UserRole.BUYER) }
                                .testTag("landing_login_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    tint = Forest950,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Masuk",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Forest950
                                )
                            }
                        }
                    }
                }

                // Eco-Commerce Narrative
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = Forest950.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = "Belanja Lokal, Hijaukan Bumi",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = "NusaMart : Aplikasi Marketplace Jual Beli Cerdas",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )

                    Text(
                        text = "Setiap transaksi jarak dekat dari pasar bersih & toko terpercaya mengurangi jejak karbon pengiriman. Terhubung Google Maps, kurir Bike/Car, serta QRIS & 8 Bank Nasional.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EcoHeroPill("Pasar & Mall Higienis")
                        EcoHeroPill("Kurir Bike/Car Rute Terdekat")
                        EcoHeroPill("Kurangi Emisi Karbon")
                    }

                    Surface(
                        color = Forest900.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showAppShareDialog = true }
                            .testTag("hero_share_apk_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Akses di Browser, Android APK & iOS",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Buka langsung di browser semua perangkat, kirim .html / .APK, & iOS",
                                            fontSize = 10.sp,
                                            color = EmeraldAccent
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Buka menu browser, unduh & kirim APK",
                                    tint = Color.White
                                )
                            }
                            Surface(
                                color = AquaGreen,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { NusaMartLocalWebServer.openInBrowser(context) }
                                    .testTag("landing_open_browser_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, tint = Forest950, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Buka Aplikasi di Browser Sekarang ↗",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Forest950
                                    )
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { openExternalUrl(context, NusaMartConstants.IOS_AUTO_DOWNLOAD_URL) }
                                    .testTag("landing_ios_auto_download_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Pengguna iOS: Masuk Website & Unduh Otomatis ↗",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // AUTO-SLIDING HD PHOTO CAROUSEL
                Surface(
                    color = Forest950.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    shadowElevation = 8.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .height(225.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val slide = slides[page]
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = slide.imageUrl,
                                    contentDescription = slide.badge,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Forest950.copy(alpha = 0.9f))
                                            )
                                        )
                                )
                                Surface(
                                    color = Forest950.copy(alpha = 0.78f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = slide.badge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmeraldAccent
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = slide.caption,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // Carousel Arrows
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val prev = (pagerState.currentPage - 1 + slides.size) % slides.size
                                    pagerState.animateScrollToPage(prev)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 6.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Forest950.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Slide Sebelumnya", tint = Color.White)
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val next = (pagerState.currentPage + 1) % slides.size
                                    pagerState.animateScrollToPage(next)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 6.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Forest950.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Slide Berikutnya", tint = Color.White)
                        }

                        // Carousel Dots (Animated Aqua Green)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Forest950.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            repeat(slides.size) { index ->
                                val active = index == pagerState.currentPage
                                val dotW by animateDpAsState(if (active) 18.dp else 6.dp, label = "heroDot")
                                val dotC by animateColorAsState(if (active) AquaGreen else Color.White.copy(alpha = 0.45f), label = "heroDotColor")
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(dotW)
                                        .clip(CircleShape)
                                        .background(dotC)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3 PILIHAN KEMITRAAN UTAMA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Pilih Peran Kemitraan Anda",
                style = MaterialTheme.typography.headlineMedium,
                color = nusaTitleColor()
            )
            Text(
                text = "Ruang kerja terisolasi khusus demi keamanan transaksi, ulasan jujur & transparansi keuangan",
                style = MaterialTheme.typography.bodySmall,
                color = nusaMutedColor()
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 720.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RolePartnershipCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.ShoppingBasket,
                            badgeText = "Akun Pembeli",
                            badgeBg = Botanical50,
                            badgeFg = Forest700,
                            title = "Bermitra sebagai Pembeli",
                            desc = "Belanja produk pasar bersih & mall, pilih titik alamat sendiri, bayar QRIS/8 Bank, dan beri rating.",
                            bullets = listOf("Ongkir Otomatis Sesuai Jarak (km)", "Struk Digital & Rating 1–5 Bintang"),
                            loginLabel = "Masuk Pembeli",
                            registerLabel = "Daftar Pembeli",
                            role = UserRole.BUYER,
                            onOpenAuth = onOpenAuth
                        )
                        RolePartnershipCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.ShoppingCart,
                            badgeText = "Wajib Usia 18+",
                            badgeBg = Amber100,
                            badgeFg = Amber900,
                            title = "Bermitra sebagai Penjual",
                            desc = "Buka toko sendiri, tetapkan titik lokasi di peta, kelola katalog, dan pantau Laporan Keuangan.",
                            bullets = listOf("Pinpoint Lokasi Toko di Peta", "Laporan Keuangan, Grafik & Ekspor CSV"),
                            loginLabel = "Masuk Penjual",
                            registerLabel = "Buka Toko Baru",
                            role = UserRole.SELLER,
                            onOpenAuth = onOpenAuth
                        )
                        RolePartnershipCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.TwoWheeler,
                            badgeText = "Bike & Car",
                            badgeBg = Botanical100,
                            badgeFg = Forest800,
                            title = "Bermitra sebagai Kurir",
                            desc = "Terima order dengan Kode Unik Kurir & Plat Kendaraan, pantau rute penjual-pembeli & ongkir.",
                            bullets = listOf("Kode Unik Kurir + Rute Google Maps", "Riwayat Trip, Rating & Ongkir"),
                            loginLabel = "Masuk Kurir",
                            registerLabel = "Daftar Kurir",
                            role = UserRole.COURIER,
                            onOpenAuth = onOpenAuth
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        RolePartnershipCard(
                            icon = Icons.Default.ShoppingBasket,
                            badgeText = "Akun Pembeli",
                            badgeBg = Botanical50,
                            badgeFg = Forest700,
                            title = "Bermitra sebagai Pembeli",
                            desc = "Belanja produk pasar bersih & mall, pilih titik alamat pengantaran sendiri, bayar QRIS/8 Bank, dan beri rating.",
                            bullets = listOf("Ongkir Otomatis Sesuai Jarak (km)", "Riwayat Struk Digital & Rating 1–5 Bintang"),
                            loginLabel = "Masuk Pembeli",
                            registerLabel = "Daftar Pembeli",
                            role = UserRole.BUYER,
                            onOpenAuth = onOpenAuth
                        )
                        RolePartnershipCard(
                            icon = Icons.Default.ShoppingCart,
                            badgeText = "Wajib Usia 18+",
                            badgeBg = Amber100,
                            badgeFg = Amber900,
                            title = "Bermitra sebagai Penjual",
                            desc = "Buka toko sendiri, tetapkan titik lokasi toko di peta, kelola katalog, balas ulasan, dan pantau Laporan Keuangan.",
                            bullets = listOf("Pinpoint Lokasi Toko Sendiri di Peta", "Laporan Keuangan, Grafik & Ekspor CSV"),
                            loginLabel = "Masuk Penjual",
                            registerLabel = "Buka Toko Baru",
                            role = UserRole.SELLER,
                            onOpenAuth = onOpenAuth
                        )
                        RolePartnershipCard(
                            icon = Icons.Default.TwoWheeler,
                            badgeText = "Bike & Car",
                            badgeBg = Botanical100,
                            badgeFg = Forest800,
                            title = "Bermitra sebagai Kurir",
                            desc = "Terima order dengan Kode Unik Kurir & Plat Kendaraan, lihat rute penjual-pembeli, dan pantau ongkir berbasis jarak.",
                            bullets = listOf("Kode Unik Kurir + Rute Google Maps", "Riwayat Trip, Rating & Pendapatan Ongkir"),
                            loginLabel = "Masuk Kurir",
                            registerLabel = "Daftar Kurir",
                            role = UserRole.COURIER,
                            onOpenAuth = onOpenAuth
                        )
                    }
                }
            }
        }

        // FOOTER WITH DISCRETE EDITOR ICON AT THE BOTTOM
        Surface(
            color = nusaCardAltColor(),
            border = BorderStroke(1.dp, nusaBorderColor()),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "© 2026 NusaMart MarketPlace Indonesia • Bersama Wujudkan Jual Beli Bersih & Menyelamatkan Bumi",
                    style = MaterialTheme.typography.bodySmall,
                    color = nusaMutedColor(),
                    textAlign = TextAlign.Center
                )
                IconButton(
                    onClick = onOpenEditorLogin,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .testTag("editor_login_icon_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(AquaGreenSoft.copy(alpha = 0.7f))
                            .border(1.dp, AquaGreenDeep.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Akses Khusus Editor",
                            tint = Forest950,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAppShareDialog) {
        AppDownloadShareDialog(onDismiss = { showAppShareDialog = false })
    }
}

@Composable
private fun EcoHeroPill(label: String) {
    Surface(
        color = AquaGreenDeep.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AquaGreen.copy(alpha = 0.6f))
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun RolePartnershipCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    title: String,
    desc: String,
    bullets: List<String>,
    loginLabel: String,
    registerLabel: String,
    role: UserRole,
    onOpenAuth: (isRegister: Boolean, role: UserRole) -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = nusaCardColor(),
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, AquaGreenBorder.copy(alpha = 0.6f))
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
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AquaGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = AquaGreenDeep, modifier = Modifier.size(26.dp))
                }
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(text = title, style = MaterialTheme.typography.titleLarge, color = nusaTitleColor())
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = nusaMutedColor())

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                bullets.forEach { line ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AquaGreenDeep,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(text = line, style = MaterialTheme.typography.labelMedium, color = nusaTitleColor())
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onOpenAuth(false, role) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AquaGreen),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AquaGreenSoft,
                        contentColor = Forest950
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("login_${role.wire}_button")
                ) {
                    Text(loginLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = { onOpenAuth(true, role) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AquaGreenDeep),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("register_${role.wire}_button")
                ) {
                    Text(registerLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
