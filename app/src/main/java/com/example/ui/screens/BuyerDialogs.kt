package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.NusaMartConstants
import com.example.model.Order
import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.RatingStats
import com.example.model.formatRupiah
import com.example.ui.components.InteractiveStarRatingRow
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical50
import com.example.ui.theme.Cream100
import com.example.ui.theme.Cream200
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Forest700
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.Slate500

@Composable
fun ProductDetailDialog(
    product: Product,
    ratingStats: RatingStats,
    reviews: List<ProductReview>,
    onDismiss: () -> Unit,
    onAddToCart: () -> Unit
) {
    val context = LocalContext.current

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
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 650.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(Botanical100)
                ) {
                    AsyncImage(
                        model = product.image,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Forest900,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.92f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup detail", tint = Forest950)
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(product.name, style = MaterialTheme.typography.titleLarge, color = Forest950)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatRupiah(product.price),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Forest700
                        )
                        Surface(color = Amber100, shape = RoundedCornerShape(99.dp)) {
                            Text(
                                text = "★ ${ratingStats.averageText} (${ratingStats.count} Ulasan)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Amber900,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Surface(
                        color = Cream100,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Cream200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("DOKUMENTASI SPESIFIKASI", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Forest800)
                            Text(product.specs, style = MaterialTheme.typography.labelLarge, color = Forest950)
                            Text(product.desc, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                    }

                    Text(
                        text = "Ulasan Pembeli Terverifikasi (${reviews.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = Forest900
                    )

                    if (reviews.isEmpty()) {
                        Surface(
                            color = Botanical50,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada ulasan tertulis. Jadilah pembeli pertama yang memberi rating!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            reviews.forEach { rev ->
                                Surface(
                                    color = Botanical50,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Botanical200),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(rev.buyerName, style = MaterialTheme.typography.labelLarge, color = Forest950)
                                            Text("★".repeat(rev.rating) + "☆".repeat(5 - rev.rating), color = Amber400, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = Forest950)
                                        if (rev.sellerReply.isNotBlank()) {
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, Botanical100),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Balasan Toko: ${rev.sellerReply}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Forest800,
                                                    modifier = Modifier.padding(8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, "https://wa.me/${product.wa}") },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Botanical200)
                        ) {
                            Text("Chat WA", color = Forest800, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                onAddToCart()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Masukkan Keranjang", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DigitalReceiptDialog(
    order: Order,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val receiptText = buildString {
        appendLine("STRUK TRANSAKSI DIGITAL - NUSAMART")
        appendLine("ID: ${order.id} (${order.createdAt})")
        appendLine("Toko: ${order.storeName}")
        appendLine("Penerima: ${order.buyerName} (${order.buyerPhone})")
        appendLine("Alamat: ${order.buyerAddress}")
        appendLine("Kurir: ${order.courier} (${order.distanceKm} km)")
        appendLine("--------------------------------")
        order.items.forEach { appendLine("${it.qty}x ${it.name} = ${formatRupiah(it.price * it.qty)}") }
        appendLine("--------------------------------")
        appendLine("Subtotal: ${formatRupiah(order.subtotal)}")
        appendLine("Ongkir: ${formatRupiah(order.shippingCost)}")
        appendLine("Biaya Ekosistem Hijau: ${formatRupiah(NusaMartConstants.ECO_FEE_FLAT)}")
        appendLine("TOTAL LUNAS (${order.paymentMethod}): ${formatRupiah(order.total)}")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Forest900)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("NusaMart MarketPlace", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldAccent)
                    Text("STRUK TRANSAKSI DIGITAL", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("${order.id} • ${order.createdAt}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = Botanical50,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Botanical200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Toko: ${order.storeName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("Penerima: ${order.buyerName} (${order.buyerPhone})", style = MaterialTheme.typography.bodySmall)
                            Text("Alamat: ${order.buyerAddress}", style = MaterialTheme.typography.bodySmall)
                            Text("Kurir: ${order.courier} (${order.distanceKm} km) ${order.courierCode ?: ""}", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    HorizontalDivider(color = Botanical200)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        order.items.forEach { item ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${item.qty}x ${item.name}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(formatRupiah(item.price * item.qty), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    HorizontalDivider(color = Botanical200)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ReceiptRow("Subtotal Produk", formatRupiah(order.subtotal))
                        ReceiptRow("Ongkos Kirim (${order.distanceKm} km)", formatRupiah(order.shippingCost))
                        ReceiptRow("Biaya Ekosistem Hijau", formatRupiah(NusaMartConstants.ECO_FEE_FLAT))
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("TOTAL (${order.paymentMethod})", style = MaterialTheme.typography.labelLarge, color = Forest950)
                            Text(formatRupiah(order.total), style = MaterialTheme.typography.titleMedium, color = Forest800)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, receiptText)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Struk NusaMart"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.width(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bagikan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Tutup", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Slate500)
        Text(value, style = MaterialTheme.typography.bodySmall, color = Forest950)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RatingReviewDialog(
    order: Order,
    onDismiss: () -> Unit,
    onSubmit: (productScore: Int, productComment: String, courierScore: Int, courierComment: String) -> Unit
) {
    var prodScore by remember { mutableIntStateOf(5) }
    var prodComment by remember { mutableStateOf("") }
    var courierScore by remember { mutableIntStateOf(5) }
    var courierComment by remember { mutableStateOf("") }

    val quickTags = listOf(
        "Produk segar & sesuai deskripsi!",
        "Penjual sangat ramah & responsif.",
        "Kemasan rapi & ramah lingkungan"
    )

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
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 620.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Surface(color = Botanical100, shape = RoundedCornerShape(99.dp)) {
                            Text(
                                "Ulasan Terverifikasi",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Forest700,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Beri Rating & Ulasan", style = MaterialTheme.typography.titleLarge, color = Forest950)
                        Text("${order.id} • ${order.storeName}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                // 1. Product / Store Rating
                Surface(
                    color = Botanical50,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Botanical200)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("1. Rating Kualitas Produk & Toko", style = MaterialTheme.typography.labelLarge, color = Forest950)
                        InteractiveStarRatingRow(rating = prodScore, onRatingChanged = { prodScore = it })

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            quickTags.forEach { tag ->
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Botanical200),
                                    modifier = Modifier.clickable {
                                        prodComment = if (prodComment.isBlank()) tag else "$prodComment $tag"
                                    }
                                ) {
                                    Text(
                                        text = "+ $tag",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Forest900,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = prodComment,
                            onValueChange = { prodComment = it },
                            placeholder = { Text("Ceritakan pengalaman Anda tentang kualitas produk ini...", fontSize = 12.sp) },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 2. Courier Rating (if assigned)
                if (!order.courierId.isNullOrBlank()) {
                    Surface(
                        color = Cream100,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Cream200)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "2. Rating Pelayanan Kurir (${order.courierName ?: ""} • ${order.courierCode ?: ""})",
                                style = MaterialTheme.typography.labelLarge,
                                color = Forest950
                            )
                            InteractiveStarRatingRow(rating = courierScore, onRatingChanged = { courierScore = it })
                            OutlinedTextField(
                                value = courierComment,
                                onValueChange = { courierComment = it },
                                placeholder = { Text("Contoh: Kurir cepat, sopan, paket tiba aman...", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (prodComment.isNotBlank()) {
                            onSubmit(prodScore, prodComment, courierScore, courierComment)
                            onDismiss()
                        }
                    },
                    enabled = prodComment.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kirim Rating & Ulasan Sekarang", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
