package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.MapProviderChoice
import com.example.model.NusaMartConstants
import com.example.model.UserRole
import com.example.ui.components.IndonesiaInteractiveMap
import com.example.ui.components.NusaMartAppLogo
import com.example.ui.components.persistPickedImageUri
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber900
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue700
import com.example.ui.theme.Botanical100
import com.example.ui.theme.Botanical200
import com.example.ui.theme.Botanical50
import com.example.ui.theme.Botanical700
import com.example.ui.theme.Forest700
import com.example.ui.theme.Forest800
import com.example.ui.theme.Forest900
import com.example.ui.theme.Forest950
import com.example.ui.theme.Slate500

private enum class AuthTabMode { LOGIN, REGISTER, FORGOT }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthModalDialog(
    initialIsRegister: Boolean,
    initialRole: UserRole,
    failedAttempts: Int,
    hasGeneratedOtp: Boolean,
    prefillRecoveryUsername: String,
    mapProvider: MapProviderChoice = MapProviderChoice.APP_MAP,
    onMapProviderChange: (MapProviderChoice) -> Unit = {},
    onDismiss: () -> Unit,
    onLogin: (username: String, password: String, role: UserRole, plate: String, onRoleAdjust: (UserRole) -> Unit, onRedirectForgot: (String) -> Unit) -> Boolean,
    onGoogleLogin: (UserRole) -> Boolean,
    onRegister: (
        role: UserRole,
        fullName: String,
        username: String,
        dobDay: Int,
        dobMonth: Int,
        dobYear: Int,
        pass1: String,
        pass2: String,
        googleEmail: String,
        avatarUri: String,
        buyerWa: String,
        buyerAddress: String,
        buyerLat: Double,
        buyerLng: Double,
        storeName: String,
        storeCategory: String,
        storeWa: String,
        storeAddress: String,
        storeLat: Double,
        storeLng: Double,
        sellerConsent: Boolean,
        courierVehicle: String,
        courierPlate: String,
        courierWa: String,
        courierConsent: Boolean
    ) -> Boolean,
    onSendOtp: (String) -> Boolean,
    onVerifyOtpReset: (otp: String, newPass: String) -> Boolean
) {
    val context = LocalContext.current
    var mode by remember(initialIsRegister) {
        mutableStateOf(if (initialIsRegister) AuthTabMode.REGISTER else AuthTabMode.LOGIN)
    }
    var loginRole by remember(initialRole) { mutableStateOf(initialRole) }
    var loginUsername by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }
    var loginPlate by remember { mutableStateOf("") }

    // Register States
    var regRole by remember(initialRole) { mutableStateOf(initialRole) }
    var regAvatarUri by remember { mutableStateOf("https://api.dicebear.com/7.x/avataaars/png?seed=NusaGreen") }
    var regFullName by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regDobDay by remember { mutableIntStateOf(14) }
    var regDobMonth by remember { mutableIntStateOf(5) }
    var regDobYear by remember { mutableIntStateOf(1998) }
    var regPass1 by remember { mutableStateOf("") }
    var regPass2 by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }
    var regGoogleEmail by remember { mutableStateOf("") }
    var regGoogleLinkedBadge by remember { mutableStateOf(false) }

    // Buyer Register States
    var regBuyerWa by remember { mutableStateOf("") }
    var regBuyerAddress by remember { mutableStateOf("") }
    var regBuyerLat by remember { mutableStateOf(-6.2088) }
    var regBuyerLng by remember { mutableStateOf(106.8456) }

    // Seller Register States
    var regStoreName by remember { mutableStateOf("") }
    var regStoreCategory by remember { mutableStateOf(NusaMartConstants.STORE_CATEGORIES.first()) }
    var regStoreWa by remember { mutableStateOf("") }
    var regStoreAddress by remember { mutableStateOf("") }
    var regStoreLat by remember { mutableStateOf(-5.1432) }
    var regStoreLng by remember { mutableStateOf(119.4085) }
    var regSellerConsent by remember { mutableStateOf(false) }

    // Courier Register States
    var regCourierVehicle by remember { mutableStateOf("Bike") }
    var regCourierPlate by remember { mutableStateOf("") }
    var regCourierWa by remember { mutableStateOf("") }
    var regCourierConsent by remember { mutableStateOf(false) }

    // Forgot Password States
    var forgotUsername by remember(prefillRecoveryUsername) { mutableStateOf(prefillRecoveryUsername) }
    var forgotOtp by remember { mutableStateOf("") }
    var forgotNewPass by remember { mutableStateOf("") }
    var showForgotPassword by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            regAvatarUri = persistPickedImageUri(context, uri)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            regAvatarUri = persistPickedImageUri(context, uri)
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
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Botanical200),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 680.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header & App Logo & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        NusaMartAppLogo(size = 44.dp, cornerRadius = 13.dp)
                        Column {
                            Text(
                                text = when (mode) {
                                    AuthTabMode.LOGIN -> "Masuk ke NusaMart"
                                    AuthTabMode.REGISTER -> "Daftar Kemitraan"
                                    AuthTabMode.FORGOT -> "Pemulihan Akun OTP"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = Forest950
                            )
                            Text(
                                text = "NusaMart MarketPlace • Ekosistem Hijau",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Botanical700
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup dialog")
                    }
                }

                // Mode Switcher Tabs
                if (mode != AuthTabMode.FORGOT) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Botanical50)
                            .padding(4.dp)
                    ) {
                        val isLogin = mode == AuthTabMode.LOGIN
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isLogin) Color.White else Color.Transparent)
                                .clickable { mode = AuthTabMode.LOGIN }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Masuk Akun",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isLogin) Forest950 else Botanical700
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (!isLogin) Color.White else Color.Transparent)
                                .clickable { mode = AuthTabMode.REGISTER }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Buat Akun Baru",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!isLogin) Forest950 else Botanical700
                            )
                        }
                    }
                }

                when (mode) {
                    AuthTabMode.LOGIN -> {
                        // Role Selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Botanical50)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(UserRole.BUYER, UserRole.SELLER, UserRole.COURIER).forEach { r ->
                                val selected = loginRole == r
                                val roleIcon = when (r) {
                                    UserRole.BUYER -> Icons.Default.ShoppingBasket
                                    UserRole.SELLER -> Icons.Default.ShoppingCart
                                    UserRole.COURIER -> Icons.Default.TwoWheeler
                                    UserRole.EDITOR -> Icons.Default.Shield
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) Forest800 else Color.Transparent)
                                        .clickable { loginRole = r }
                                        .padding(vertical = 9.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = roleIcon,
                                            contentDescription = null,
                                            tint = if (selected) Color.White else Slate500,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = r.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else Slate500,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Quick Demo Credentials Strip for Effortless Exploration
                        var courierDemoMenuExpanded by remember { mutableStateOf(false) }
                        var selectedCourierExampleLabel by remember { mutableStateOf("Kurir (Contoh)") }
                        Surface(
                            color = Botanical50,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Botanical200)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Isi Cepat Akun Demo (Password: 123):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Forest900
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    DemoAccountChip("Budi (Pembeli)") {
                                        loginRole = UserRole.BUYER
                                        loginUsername = "budi_santoso"
                                        loginPassword = "123"
                                        loginPlate = ""
                                    }
                                    DemoAccountChip("Siti (Penjual)") {
                                        loginRole = UserRole.SELLER
                                        loginUsername = "kopi_nusantara"
                                        loginPassword = "123"
                                        loginPlate = ""
                                    }
                                    Box {
                                        Surface(
                                            color = if (loginRole == UserRole.COURIER && selectedCourierExampleLabel != "Kurir (Contoh)") {
                                                Forest800
                                            } else {
                                                Color.White
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, Botanical200),
                                            modifier = Modifier
                                                .clickable { courierDemoMenuExpanded = true }
                                                .testTag("demo_courier_selector")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = selectedCourierExampleLabel,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (loginRole == UserRole.COURIER && selectedCourierExampleLabel != "Kurir (Contoh)") {
                                                        Color.White
                                                    } else {
                                                        Forest800
                                                    }
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Icon(
                                                    imageVector = Icons.Default.ArrowDropDown,
                                                    contentDescription = "Pilih contoh akun kurir",
                                                    tint = if (loginRole == UserRole.COURIER && selectedCourierExampleLabel != "Kurir (Contoh)") {
                                                        Color.White
                                                    } else {
                                                        Forest800
                                                    },
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = courierDemoMenuExpanded,
                                            onDismissRequest = { courierDemoMenuExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text("Rudi Hartono (Kurir Bike)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Text("kurir_rudi • Plat: DD 4521 MK", fontSize = 10.sp, color = Slate500)
                                                    }
                                                },
                                                onClick = {
                                                    loginRole = UserRole.COURIER
                                                    loginUsername = "kurir_rudi"
                                                    loginPassword = "123"
                                                    loginPlate = "DD 4521 MK"
                                                    selectedCourierExampleLabel = "Kurir: Rudi (Bike)"
                                                    courierDemoMenuExpanded = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text("Hendra Wijaya (Kurir Car)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Text("kurir_hendra • Plat: DD 1890 XY", fontSize = 10.sp, color = Slate500)
                                                    }
                                                },
                                                onClick = {
                                                    loginRole = UserRole.COURIER
                                                    loginUsername = "kurir_hendra"
                                                    loginPassword = "123"
                                                    loginPlate = "DD 1890 XY"
                                                    selectedCourierExampleLabel = "Kurir: Hendra (Car)"
                                                    courierDemoMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = loginUsername,
                            onValueChange = { loginUsername = it },
                            label = { Text("Username atau Email Google") },
                            placeholder = { Text("budi_santoso / kopi_nusantara / kurir_rudi") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_username_input")
                        )

                        if (loginRole == UserRole.COURIER) {
                            OutlinedTextField(
                                value = loginPlate,
                                onValueChange = { loginPlate = it.uppercase() },
                                label = { Text("Nomor Plat Kendaraan Kurir *") },
                                placeholder = { Text("Contoh: DD 4521 MK") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Password") },
                            visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showLoginPassword = !showLoginPassword }
                                .testTag("login_show_password_checkbox")
                        ) {
                            Checkbox(
                                checked = showLoginPassword,
                                onCheckedChange = { showLoginPassword = it },
                                colors = CheckboxDefaults.colors(checkedColor = Forest700)
                            )
                            Text(
                                text = "Show password (Tampilkan password)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Forest950
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (failedAttempts > 0) {
                                Text(
                                    text = "Gagal: $failedAttempts/3",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Spacer(Modifier.width(1.dp))
                            }
                            TextButton(onClick = {
                                forgotUsername = loginUsername
                                mode = AuthTabMode.FORGOT
                            }) {
                                Text("Lupa Password?", fontWeight = FontWeight.Bold, color = Forest700)
                            }
                        }

                        Button(
                            onClick = {
                                val ok = onLogin(
                                    loginUsername,
                                    loginPassword,
                                    loginRole,
                                    loginPlate,
                                    { correctedRole -> loginRole = correctedRole },
                                    { targetUser ->
                                        forgotUsername = targetUser
                                        mode = AuthTabMode.FORGOT
                                    }
                                )
                                if (ok) onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("login_submit_button")
                        ) {
                            Text("Masuk Sekarang", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                        }

                        OutlinedButton(
                            onClick = {
                                if (onGoogleLogin(loginRole)) onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Botanical200),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Text("Lanjutkan dengan Akun Google", color = Forest950, fontWeight = FontWeight.Bold)
                        }
                    }

                    AuthTabMode.REGISTER -> {
                        // Role Selector with Category Icons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Botanical50)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                Triple(UserRole.BUYER, "Pembeli", Icons.Default.ShoppingBasket),
                                Triple(UserRole.SELLER, "Penjual (18+)", Icons.Default.ShoppingCart),
                                Triple(UserRole.COURIER, "Kurir", Icons.Default.TwoWheeler)
                            ).forEach { (r, title, roleIcon) ->
                                val selected = regRole == r
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) Forest800 else Color.Transparent)
                                        .clickable { regRole = r }
                                        .padding(vertical = 9.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = roleIcon,
                                            contentDescription = null,
                                            tint = if (selected) Color.White else Slate500,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else Slate500,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Zero-Permission Photo & File Picker Avatar
                        Surface(
                            color = Botanical50,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Botanical200)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncImage(
                                        model = regAvatarUri,
                                        contentDescription = "Foto Profil",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White)
                                            .border(1.dp, Botanical200, RoundedCornerShape(14.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Foto Profil / Logo", style = MaterialTheme.typography.labelLarge, color = Forest950)
                                        Text("Pilih dari Galeri, Dokumen, atau File Manager", style = MaterialTheme.typography.labelSmall, color = Slate500)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Galeri", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            documentPickerLauncher.launch(arrayOf("image/*"))
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Dokumen / File", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = regFullName,
                            onValueChange = { regFullName = it },
                            label = { Text("Nama Lengkap *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = regUsername,
                            onValueChange = { regUsername = it.replace(" ", "") },
                            label = { Text("Username (tanpa spasi) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // DOB Picker Row
                        Text("Tanggal, Bulan & Tahun Lahir *", style = MaterialTheme.typography.labelLarge, color = Forest900)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SimpleDropdownField(
                                label = "Tgl",
                                value = regDobDay.toString(),
                                options = (1..31).map { it.toString() },
                                onSelect = { regDobDay = it.toInt() },
                                modifier = Modifier.weight(0.9f)
                            )
                            val months = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
                            SimpleDropdownField(
                                label = "Bulan",
                                value = months[(regDobMonth - 1).coerceIn(0, 11)],
                                options = months,
                                onSelect = { regDobMonth = months.indexOf(it) + 1 },
                                modifier = Modifier.weight(1f)
                            )
                            SimpleDropdownField(
                                label = "Tahun",
                                value = regDobYear.toString(),
                                options = (2016 downTo 1945).map { it.toString() },
                                onSelect = { regDobYear = it.toInt() },
                                modifier = Modifier.weight(1.1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = regPass1,
                                onValueChange = { regPass1 = it },
                                label = { Text("Password *") },
                                visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_password_input")
                            )
                            OutlinedTextField(
                                value = regPass2,
                                onValueChange = { regPass2 = it },
                                label = { Text("Ulangi (2x) *") },
                                visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("register_confirm_password_input")
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showRegPassword = !showRegPassword }
                                .testTag("register_show_password_checkbox")
                        ) {
                            Checkbox(
                                checked = showRegPassword,
                                onCheckedChange = { showRegPassword = it },
                                colors = CheckboxDefaults.colors(checkedColor = Forest700)
                            )
                            Text(
                                text = "Show password (Tampilkan password)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Forest950
                            )
                        }

                        // Google Account Link Box
                        Surface(
                            color = Blue50,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Blue700.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Tautan Akun Google (OTP)", style = MaterialTheme.typography.labelLarge, color = Blue700)
                                    TextButton(onClick = {
                                        if (regGoogleEmail.isBlank()) {
                                            val slug = regFullName.trim().lowercase().replace("\\s+".toRegex(), ".").ifBlank { "mitra.nusamart" }
                                            regGoogleEmail = "$slug@gmail.com"
                                        }
                                        regGoogleLinkedBadge = true
                                    }) {
                                        Text(if (regGoogleLinkedBadge) "✓ Tertaut Google" else "+ Tautkan Gmail", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedTextField(
                                    value = regGoogleEmail,
                                    onValueChange = { regGoogleEmail = it },
                                    placeholder = { Text("contoh.akun@gmail.com") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // BUYER EXTRA FIELDS (No WA Aktif + All-Indonesia Map Address Picker)
                        if (regRole == UserRole.BUYER) {
                            Surface(
                                color = Botanical50,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Botanical200)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.ShoppingBasket, contentDescription = null, tint = Forest800, modifier = Modifier.size(18.dp))
                                        Text("Data Kontak & Alamat Pembeli (Peta Indonesia)", style = MaterialTheme.typography.labelLarge, color = Forest900)
                                    }
                                    OutlinedTextField(
                                        value = regBuyerWa,
                                        onValueChange = { regBuyerWa = it },
                                        label = { Text("No. WA Aktif Pembeli *") },
                                        placeholder = { Text("0812xxxxxxxx") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    IndonesiaInteractiveMap(
                                        lat = regBuyerLat,
                                        lng = regBuyerLng,
                                        pinLabel = "Alamat Pembeli",
                                        height = 165.dp,
                                        mapProvider = mapProvider,
                                        onMapProviderChange = onMapProviderChange,
                                        onLocationSelected = { lat, lng, resolvedAddr ->
                                            regBuyerLat = lat
                                            regBuyerLng = lng
                                            regBuyerAddress = resolvedAddr
                                        }
                                    )
                                    OutlinedTextField(
                                        value = regBuyerAddress,
                                        onValueChange = { regBuyerAddress = it },
                                        label = { Text("Alamat Lengkap Pembeli (Otomatis dari Peta) *") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        // SELLER EXTRA FIELDS
                        if (regRole == UserRole.SELLER) {
                            Surface(
                                color = Botanical50,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Botanical200)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Forest800, modifier = Modifier.size(18.dp))
                                        Text("Syarat Wajib Penjual (Usia 18+ & Lokasi Toko Indonesia)", style = MaterialTheme.typography.labelLarge, color = Forest900)
                                    }
                                    OutlinedTextField(
                                        value = regStoreName,
                                        onValueChange = { regStoreName = it },
                                        label = { Text("Nama Toko Sendiri *") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    SimpleDropdownField(
                                        label = "Kategori Usaha *",
                                        value = regStoreCategory,
                                        options = NusaMartConstants.STORE_CATEGORIES,
                                        onSelect = { regStoreCategory = it },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regStoreWa,
                                        onValueChange = { regStoreWa = it },
                                        label = { Text("No. WA Aktif Toko *") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    IndonesiaInteractiveMap(
                                        lat = regStoreLat,
                                        lng = regStoreLng,
                                        pinLabel = "Lokasi Toko Penjual",
                                        height = 165.dp,
                                        mapProvider = mapProvider,
                                        onMapProviderChange = onMapProviderChange,
                                        onLocationSelected = { lat, lng, resolvedAddr ->
                                            regStoreLat = lat
                                            regStoreLng = lng
                                            regStoreAddress = resolvedAddr
                                        }
                                    )
                                    OutlinedTextField(
                                        value = regStoreAddress,
                                        onValueChange = { regStoreAddress = it },
                                        label = { Text("Alamat Lengkap Toko (Otomatis dari Peta) *") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Amber100.copy(alpha = 0.7f))
                                            .clickable { regSellerConsent = !regSellerConsent }
                                            .padding(8.dp)
                                    ) {
                                        Checkbox(
                                            checked = regSellerConsent,
                                            onCheckedChange = { regSellerConsent = it },
                                            colors = CheckboxDefaults.colors(checkedColor = Forest700)
                                        )
                                        Text(
                                            text = "Saya berusia 18 tahun ke atas, memiliki usaha sah, dan siap mematuhi aturan NusaMart.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Forest950
                                        )
                                    }
                                }
                            }
                        }

                        // COURIER EXTRA FIELDS
                        if (regRole == UserRole.COURIER) {
                            Surface(
                                color = Botanical50,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Botanical200)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = Forest800, modifier = Modifier.size(18.dp))
                                        Text("Data Armada & Plat Kurir", style = MaterialTheme.typography.labelLarge, color = Forest900)
                                    }
                                    SimpleDropdownField(
                                        label = "Jenis Armada *",
                                        value = regCourierVehicle,
                                        options = listOf("Bike", "Car"),
                                        onSelect = { regCourierVehicle = it },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regCourierPlate,
                                        onValueChange = { regCourierPlate = it.uppercase() },
                                        label = { Text("Nomor Plat Kendaraan *") },
                                        placeholder = { Text("DD 1234 AB") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regCourierWa,
                                        onValueChange = { regCourierWa = it },
                                        label = { Text("No. HP / WhatsApp Aktif *") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Amber100.copy(alpha = 0.7f))
                                            .clickable { regCourierConsent = !regCourierConsent }
                                            .padding(8.dp)
                                    ) {
                                        Checkbox(
                                            checked = regCourierConsent,
                                            onCheckedChange = { regCourierConsent = it },
                                            colors = CheckboxDefaults.colors(checkedColor = Forest700)
                                        )
                                        Text(
                                            text = "Saya memiliki SIM aktif dan data Nomor Plat Kendaraan adalah valid.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Forest950
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val ok = onRegister(
                                    regRole,
                                    regFullName,
                                    regUsername,
                                    regDobDay,
                                    regDobMonth,
                                    regDobYear,
                                    regPass1,
                                    regPass2,
                                    regGoogleEmail,
                                    regAvatarUri,
                                    regBuyerWa,
                                    regBuyerAddress,
                                    regBuyerLat,
                                    regBuyerLng,
                                    regStoreName,
                                    regStoreCategory,
                                    regStoreWa,
                                    regStoreAddress,
                                    regStoreLat,
                                    regStoreLng,
                                    regSellerConsent,
                                    regCourierVehicle,
                                    regCourierPlate,
                                    regCourierWa,
                                    regCourierConsent
                                )
                                if (ok) onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("register_submit_button")
                        ) {
                            Text("Selesaikan Pendaftaran", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }

                    AuthTabMode.FORGOT -> {
                        Surface(
                            color = Amber100,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Amber400)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Pemulihan Akun Otomatis via Google", style = MaterialTheme.typography.labelLarge, color = Amber900)
                                Text(
                                    "Masukkan username/email Anda untuk menerima kode OTP 6-digit ke notifikasi Google tertaut.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Amber900
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = forgotUsername,
                                onValueChange = { forgotUsername = it },
                                label = { Text("Username atau Gmail") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onSendOtp(forgotUsername) },
                                colors = ButtonDefaults.buttonColors(containerColor = Forest800),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Kirim OTP", fontSize = 12.sp)
                            }
                        }

                        if (hasGeneratedOtp) {
                            OutlinedTextField(
                                value = forgotOtp,
                                onValueChange = { if (it.length <= 6) forgotOtp = it },
                                label = { Text("6-Digit Kode OTP") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = forgotNewPass,
                                onValueChange = { forgotNewPass = it },
                                label = { Text("Password Baru") },
                                visualTransformation = if (showForgotPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showForgotPassword = !showForgotPassword }
                            ) {
                                Checkbox(
                                    checked = showForgotPassword,
                                    onCheckedChange = { showForgotPassword = it },
                                    colors = CheckboxDefaults.colors(checkedColor = Forest700)
                                )
                                Text(
                                    text = "Show password (Tampilkan password)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Forest950
                                )
                            }
                            Button(
                                onClick = {
                                    if (onVerifyOtpReset(forgotOtp, forgotNewPass)) {
                                        mode = AuthTabMode.LOGIN
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Forest700),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Verifikasi & Simpan Password")
                            }
                        }

                        TextButton(onClick = { mode = AuthTabMode.LOGIN }, modifier = Modifier.fillMaxWidth()) {
                            Text("← Kembali ke Halaman Masuk")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoAccountChip(label: String, onClick: () -> Unit) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Botanical200),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Forest800,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun SimpleDropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun EditorLoginDialog(
    onDismiss: () -> Unit,
    onSubmit: (email: String, password: String) -> Boolean
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showEditorPassword by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Botanical200),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NusaMartAppLogo(size = 48.dp, cornerRadius = 14.dp)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Forest950),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Amber400, modifier = Modifier.size(26.dp))
                    }
                }
                Text("Otorisasi Editor / Manager Pusat", style = MaterialTheme.typography.titleMedium, color = Forest950, textAlign = TextAlign.Center)
                Text(
                    "Masukkan Akun Google resmi dan Password pengelola sistem",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Google Editor") },
                    placeholder = { Text("muhammadzidan1113@gmail.com") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_email_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password Editor / Manager") },
                    visualTransformation = if (showEditorPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_password_input")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showEditorPassword = !showEditorPassword }
                        .testTag("editor_show_password_checkbox")
                ) {
                    Checkbox(
                        checked = showEditorPassword,
                        onCheckedChange = { showEditorPassword = it },
                        colors = CheckboxDefaults.colors(checkedColor = Forest700)
                    )
                    Text(
                        text = "Show password (Tampilkan password)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Forest950
                    )
                }

                Button(
                    onClick = {
                        if (onSubmit(email, password)) onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest950, contentColor = Amber400),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("editor_submit_button")
                ) {
                    Text("Verifikasi & Masuk Ruang Kendali", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
