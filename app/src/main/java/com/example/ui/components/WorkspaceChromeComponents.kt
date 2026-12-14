package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.EcosystemNotification
import com.example.model.NotificationCategory
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.AquaGreen
import com.example.ui.theme.AquaGreenBorder
import com.example.ui.theme.AquaGreenDeep
import com.example.ui.theme.AquaGreenSoft
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue700
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.Forest800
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

data class NusaBottomNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
    val badgeColor: Color = AquaGreen
)

@Composable
fun NusaMartBottomNavigationDotBar(
    items: List<NusaBottomNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val surfaceBg = nusaCardColor().copy(alpha = 0.98f)
    val borderCol = nusaBorderColor()
    val inactiveCol = nusaMutedColor()
    val activeIconCol = if (isDark) AquaGreen else AquaGreenDeep
    val activePillCol = if (isDark) DarkSurfaceVariant else AquaGreenSoft

    Surface(
        color = surfaceBg,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, borderCol),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = item.id == selectedId
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 0.96f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
                    label = "navScale"
                )
                val dotWidth by animateDpAsState(
                    targetValue = if (selected) 20.dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                    label = "navDotWidth"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) activeIconCol else inactiveCol,
                    animationSpec = tween(220),
                    label = "navTint"
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) activePillCol else Color.Transparent,
                    animationSpec = tween(220),
                    label = "navPill"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(item.id) }
                        .padding(vertical = 4.dp)
                        .testTag("bottom_nav_${item.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .scale(scale)
                            .clip(RoundedCornerShape(12.dp))
                            .background(pillBg)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BadgedBox(
                            badge = {
                                if (item.badgeCount > 0) {
                                    Badge(
                                        containerColor = item.badgeColor,
                                        contentColor = Forest950
                                    ) {
                                        Text(
                                            text = if (item.badgeCount > 9) "9+" else "${item.badgeCount}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (selected) activeIconCol else inactiveCol,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(if (selected) AquaGreen else Color.Transparent)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NusaMartPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    lastSyncLabel: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val pullState = rememberPullToRefreshState()
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val readyToRelease = pullState.distanceFraction >= 1f
    var hapticTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(readyToRelease, isRefreshing) {
        if (readyToRelease && !isRefreshing && !hapticTriggered) {
            hapticTriggered = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else if (pullState.distanceFraction < 0.3f && !isRefreshing) {
            hapticTriggered = false
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullState,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = isRefreshing,
                containerColor = if (isDark) DarkSurfaceVariant else AquaGreenSoft,
                color = if (isDark) AquaGreen else AquaGreenDeep,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        },
        modifier = modifier.fillMaxSize()
    ) {
        content()

        AnimatedVisibility(
            visible = isRefreshing || pullState.distanceFraction > 0.08f,
            enter = fadeIn(tween(150)) + expandVertically(),
            exit = fadeOut(tween(200)) + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp, start = 18.dp, end = 18.dp)
        ) {
            val cueBg by animateColorAsState(
                targetValue = when {
                    isRefreshing -> Forest800
                    readyToRelease -> AquaGreenDeep
                    else -> nusaCardColor()
                },
                animationSpec = tween(180),
                label = "cueBg"
            )
            val cueFg by animateColorAsState(
                targetValue = if (isRefreshing || readyToRelease) Color.White else nusaTitleColor(),
                animationSpec = tween(180),
                label = "cueFg"
            )

            Surface(
                color = cueBg,
                shape = RoundedCornerShape(99.dp),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, AquaGreen)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            isRefreshing -> CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = AquaGreen,
                                strokeWidth = 2.dp
                            )
                            readyToRelease -> Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = AquaGreenDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = when {
                                isRefreshing -> "Menyinkronkan produk, kurir & transaksi terbaru..."
                                readyToRelease -> "Lepaskan untuk memperbarui (Release Cue) ↑"
                                else -> "Tarik ke bawah untuk sinkronisasi • $lastSyncLabel"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = cueFg
                        )
                    }
                    if (!isRefreshing) {
                        LinearProgressIndicator(
                            progress = { pullState.distanceFraction.coerceIn(0f, 1f) },
                            color = if (readyToRelease) Color.White else AquaGreen,
                            trackColor = AquaGreenSoft.copy(alpha = 0.35f),
                            modifier = Modifier
                                .width(150.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorWarningBanner(
    warningMessage: String,
    warningCount: Int,
    modifier: Modifier = Modifier
) {
    if (warningMessage.isBlank()) return
    Surface(
        color = Amber100,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Amber900.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("editor_warning_banner")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Amber900, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Peringatan Resmi Editor / Manager ($warningCount×)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Amber900
                )
                Text(
                    text = warningMessage,
                    fontSize = 12.sp,
                    color = Forest950
                )
            }
        }
    }
}

@Composable
fun NotificationsCenterDialog(
    notifications: List<EcosystemNotification>,
    isEditor: Boolean = false,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var selectedFilter by remember { mutableStateOf<NotificationCategory?>(null) }
    val filtered = remember(notifications, selectedFilter) {
        if (selectedFilter == null) notifications else notifications.filter { it.category == selectedFilter }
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
            color = nusaCardColor(),
            border = BorderStroke(1.dp, AquaGreenBorder),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .heightIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AquaGreenSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = AquaGreenDeep)
                        }
                        Column {
                            Text("Pusat Notifikasi Real-Time", style = MaterialTheme.typography.titleMedium, color = nusaTitleColor())
                            Text("${notifications.count { !it.isRead }} belum dibaca • Produk, Kurir & Pengiriman", fontSize = 11.sp, color = nusaMutedColor())
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup Notifikasi", tint = nusaTitleColor())
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val filterOptions: List<Pair<NotificationCategory?, String>> = buildList {
                        add(null to "Semua (${notifications.size})")
                        add(NotificationCategory.PRODUCT to "Produk")
                        add(NotificationCategory.COURIER to "Kurir")
                        add(NotificationCategory.SHIPPING to "Dikirim")
                        add(NotificationCategory.DELIVERED to "Diterima")
                        if (isEditor) {
                            add(NotificationCategory.WARNING to "Peringatan")
                        }
                    }
                    filterOptions.forEach { (cat, label) ->
                        val active = selectedFilter == cat
                        val pillBg by animateColorAsState(
                            targetValue = if (active) AquaGreenDeep else nusaCardAltColor(),
                            animationSpec = tween(180),
                            label = "notifChipBg"
                        )
                        Surface(
                            color = pillBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) AquaGreen else nusaBorderColor()),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedFilter = cat }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else nusaTitleColor(),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (notifications.any { !it.isRead }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, tint = AquaGreenDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tandai Semua Dibaca", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) AquaGreen else AquaGreenDeep)
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Surface(color = nusaCardAltColor(), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Belum ada pembaruan pada kategori ini.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = nusaMutedColor(),
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { notif ->
                            val (catIcon, catBg, catFg) = when (notif.category) {
                                NotificationCategory.PRODUCT -> Triple(Icons.Default.Inventory2, AquaGreenSoft, AquaGreenDeep)
                                NotificationCategory.COURIER -> Triple(Icons.Default.TwoWheeler, Blue50, Blue700)
                                NotificationCategory.SHIPPING -> Triple(Icons.Default.LocalShipping, Amber100, Amber900)
                                NotificationCategory.DELIVERED -> Triple(Icons.Default.CheckCircle, AquaGreenSoft, Forest800)
                                NotificationCategory.WARNING -> Triple(Icons.Default.Warning, Rose50, Rose600)
                            }
                            Surface(
                                color = if (!notif.isRead) {
                                    if (isDark) DarkSurfaceVariant else AquaGreenSoft.copy(alpha = 0.45f)
                                } else nusaCardAltColor(),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (!notif.isRead) AquaGreen else nusaBorderColor()
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(catBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(catIcon, contentDescription = null, tint = catFg, modifier = Modifier.size(18.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = notif.category.label,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isDark) AquaGreen else catFg
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Text(notif.time, fontSize = 10.sp, color = nusaMutedColor())
                                                if (!notif.isRead) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(AquaGreen)
                                                    )
                                                }
                                            }
                                        }
                                        Text(notif.title, style = MaterialTheme.typography.labelLarge, color = nusaTitleColor())
                                        Text(notif.message, style = MaterialTheme.typography.bodySmall, color = nusaMutedColor())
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
