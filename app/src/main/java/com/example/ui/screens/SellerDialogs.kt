package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.NusaMartConstants
import com.example.model.StoreInfo
import com.example.model.formatRupiah
import com.example.ui.components.persistPickedImageUri
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical50
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.Slate500

@Composable
fun AddProductDialog(
    defaultWa: String,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        category: String,
        price: Long,
        stock: Int,
        specs: String,
        desc: String,
        wa: String,
        imageUri: String
    ) -> Boolean
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(NusaMartConstants.STORE_CATEGORIES.first()) }
    var priceText by remember { mutableStateOf("") }
    var stockText by remember { mutableStateOf("25") }
    var specs by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var wa by remember { mutableStateOf(defaultWa) }
    var imageUri by remember { mutableStateOf("") }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUri = persistPickedImageUri(context, uri)
        }
    }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            imageUri = persistPickedImageUri(context, uri)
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
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 650.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Tambah Produk / Menu", style = MaterialTheme.typography.titleLarge, color = Forest950)
                        Text("Lengkapi spesifikasi, foto galeri/file & kontak WA", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk / Menu *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SimpleDropdownField(
                    label = "Kategori Lengkap *",
                    value = category,
                    options = NusaMartConstants.STORE_CATEGORIES,
                    onSelect = { category = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Harga (Rp) *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stok *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = specs,
                    onValueChange = { specs = it },
                    label = { Text("Spesifikasi / Komposisi *") },
                    placeholder = { Text("Berat 450gr • Organik • Kemasan Ramah Lingkungan") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Deskripsi Detail *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wa,
                    onValueChange = { wa = it },
                    label = { Text("No. WA Aktif *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Photo Picker from Galeri, Dokumen & File Manager
                Surface(
                    color = Botanical50,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Botanical200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (imageUri.isNotBlank()) {
                                AsyncImage(
                                    model = imageUri,
                                    contentDescription = "Preview Foto Produk",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(1.dp, Botanical200, RoundedCornerShape(12.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Botanical100),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = Forest800)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Tambahkan Foto Produk", style = MaterialTheme.typography.labelLarge, color = Forest950)
                                Text(
                                    text = if (imageUri.isBlank()) "Pilih dari Galeri, Dokumen, atau File Manager" else "Foto siap diunggah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Galeri", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    documentLauncher.launch(arrayOf("image/*"))
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Dokumen / File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val p = priceText.toLongOrNull() ?: 0L
                        val s = stockText.toIntOrNull() ?: 0
                        if (onSubmit(name, category, p, s, specs, desc, wa, imageUri)) {
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Publikasikan Produk Sekarang", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StorePaymentConfigDialog(
    store: StoreInfo,
    onDismiss: () -> Unit,
    onSave: (
        qrisImageUri: String,
        qrisMerchantName: String,
        bankName: String,
        bankAccountNumber: String,
        bankAccountHolder: String
    ) -> Unit
) {
    val context = LocalContext.current
    var qrisImageUri by remember(store.qrisImageUri) { mutableStateOf(store.qrisImageUri) }
    var qrisMerchantName by remember(store.qrisMerchantName) {
        mutableStateOf(store.qrisMerchantName.ifBlank { "QRIS ${store.name}" })
    }
    var selectedBank by remember(store.bankName) {
        mutableStateOf(store.bankName.ifBlank { NusaMartConstants.BANK_OPTIONS.first() })
    }
    var bankAccountNumber by remember(store.bankAccountNumber) { mutableStateOf(store.bankAccountNumber) }
    var bankAccountHolder by remember(store.bankAccountHolder) { mutableStateOf(store.bankAccountHolder) }

    val qrisGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) qrisImageUri = persistPickedImageUri(context, uri)
    }

    val qrisDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            qrisImageUri = persistPickedImageUri(context, uri)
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
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pembayaran Toko (QRIS & Bank)", style = MaterialTheme.typography.titleMedium, color = Forest950)
                        Text("Masukkan gambar QRIS toko & No. Rekening Bank sendiri", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                // Store QRIS Upload
                Surface(
                    color = Botanical50,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Botanical200)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (qrisImageUri.isNotBlank()) {
                                AsyncImage(
                                    model = qrisImageUri,
                                    contentDescription = "QRIS Toko",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(1.dp, Botanical200, RoundedCornerShape(12.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Botanical100),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = Forest800, modifier = Modifier.size(34.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("QRIS Pembayaran Toko Sendiri", style = MaterialTheme.typography.labelLarge, color = Forest950)
                                Text(
                                    text = if (qrisImageUri.isBlank()) "Unggah gambar QRIS dari Galeri atau File Manager" else "Gambar QRIS Toko tersimpan",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    qrisGalleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Galeri QRIS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { qrisDocLauncher.launch(arrayOf("image/*")) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("File / Dokumen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedTextField(
                            value = qrisMerchantName,
                            onValueChange = { qrisMerchantName = it },
                            label = { Text("Nama Merchant / NMID QRIS Toko") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Store Bank Account
                Text("Rekening Bank Penerima Pembayaran", style = MaterialTheme.typography.labelLarge, color = Forest900)
                SimpleDropdownField(
                    label = "Pilih Bank *",
                    value = selectedBank,
                    options = NusaMartConstants.BANK_OPTIONS,
                    onSelect = { selectedBank = it },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankAccountNumber,
                    onValueChange = { bankAccountNumber = it },
                    label = { Text("Nomor Rekening Bank (No. Rek) *") },
                    placeholder = { Text("Contoh: 0050-01-098765-53-1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankAccountHolder,
                    onValueChange = { bankAccountHolder = it },
                    label = { Text("Nama Pemilik Rekening *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onSave(
                            qrisImageUri,
                            qrisMerchantName,
                            selectedBank,
                            bankAccountNumber,
                            bankAccountHolder
                        )
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Pengaturan Pembayaran Toko", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WithdrawBalanceDialog(
    availableBalance: Long,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, bank: String, accountNumber: String) -> Boolean
) {
    val banks = NusaMartConstants.BANK_OPTIONS + listOf("GoPay", "OVO")
    var selectedBank by remember { mutableStateOf(banks.first()) }
    var accountNumber by remember { mutableStateOf("") }
    var amountText by remember(availableBalance) { mutableStateOf(if (availableBalance > 0) availableBalance.toString() else "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Botanical200)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tarik Saldo Pendapatan", style = MaterialTheme.typography.titleMedium, color = Forest950)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                Surface(
                    color = Botanical50,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Botanical200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Saldo Bersih Tersedia", style = MaterialTheme.typography.labelMedium, color = Forest800)
                        Text(formatRupiah(availableBalance), style = MaterialTheme.typography.headlineSmall, color = Forest950)
                    }
                }

                SimpleDropdownField(
                    label = "Bank / E-Wallet Tujuan",
                    value = selectedBank,
                    options = banks,
                    onSelect = { selectedBank = it },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it },
                    label = { Text("Nomor Rekening / Akun Tujuan *") },
                    placeholder = { Text("Contoh: 0050-01-098765-53-1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Nominal Penarikan (Rp) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (onConfirm(amt, selectedBank, accountNumber)) {
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Konfirmasi Pencairan Dana", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
