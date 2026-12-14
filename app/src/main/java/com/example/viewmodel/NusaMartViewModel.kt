package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.NusaMartRepository
import com.example.model.AccountStatus
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.CourierInfo
import com.example.model.CourierReview
import com.example.model.EcosystemNotification
import com.example.model.LiveSupportMessage
import com.example.model.MapProviderChoice
import com.example.model.NotificationCategory
import com.example.model.NusaMartConstants
import com.example.model.Order
import com.example.model.OrderItem
import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.RatingStats
import com.example.model.SavedAddress
import com.example.model.StoreInfo
import com.example.model.User
import com.example.model.UserRole
import com.example.model.ViolationReport
import com.example.model.calculateDistanceKm
import com.example.model.computeShippingFee
import com.example.model.formatRupiah
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong
import kotlin.random.Random

enum class ToastType { INFO, WARNING, ERROR, GOOGLE_OTP }

data class AppToast(
    val id: Long,
    val title: String,
    val message: String,
    val type: ToastType
)

data class NusaMartUiState(
    val isLoaded: Boolean = false,
    val currentUser: User? = null,
    val users: List<User> = emptyList(),
    val products: List<Product> = emptyList(),
    val orders: List<Order> = emptyList(),
    val productReviews: List<ProductReview> = emptyList(),
    val courierReviews: List<CourierReview> = emptyList(),
    val reports: List<ViolationReport> = emptyList(),
    val supportChats: List<LiveSupportMessage> = emptyList(),
    val notifications: List<EcosystemNotification> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val activeToast: AppToast? = null,
    val failedLoginAttempts: Int = 0,
    val generatedOtp: String? = null,
    val recoveryTargetUsername: String = "",
    val preferredMapProvider: MapProviderChoice = MapProviderChoice.APP_MAP,
    val isDarkTheme: Boolean = false,
    val isRefreshingSync: Boolean = false,
    val lastSyncLabel: String = "Tersinkron real-time"
)

private data class TransientState(
    val isLoaded: Boolean = false,
    val cart: List<CartItem> = emptyList(),
    val activeToast: AppToast? = null,
    val failedLoginAttempts: Int = 0,
    val generatedOtp: String? = null,
    val recoveryTargetUsername: String = "",
    val preferredMapProvider: MapProviderChoice = MapProviderChoice.APP_MAP,
    val isRefreshingSync: Boolean = false,
    val lastSyncLabel: String = "Tersinkron real-time"
)

private data class CoreLists(
    val users: List<User>,
    val products: List<Product>,
    val orders: List<Order>,
    val productReviews: List<ProductReview>,
    val courierReviews: List<CourierReview>,
    val reports: List<ViolationReport>,
    val supportChats: List<LiveSupportMessage>,
    val notifications: List<EcosystemNotification>
)

class NusaMartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NusaMartRepository by lazy {
        val db = AppDatabase.getInstance(application)
        NusaMartRepository(db.nusaMartDao())
    }

    private val transientState = MutableStateFlow(TransientState())

    private val coreListsFlow = combine(
        repository.usersFlow,
        repository.productsFlow,
        repository.ordersFlow,
        repository.productReviewsFlow,
        repository.courierReviewsFlow,
        repository.reportsFlow,
        repository.supportChatsFlow,
        repository.notificationsFlow
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        CoreLists(
            users = arr[0] as List<User>,
            products = arr[1] as List<Product>,
            orders = arr[2] as List<Order>,
            productReviews = arr[3] as List<ProductReview>,
            courierReviews = arr[4] as List<CourierReview>,
            reports = arr[5] as List<ViolationReport>,
            supportChats = arr[6] as List<LiveSupportMessage>,
            notifications = arr[7] as List<EcosystemNotification>
        )
    }

    private val sessionTupleFlow = combine(
        repository.sessionUserIdFlow,
        repository.sessionUserFlow,
        repository.isDarkThemeFlow
    ) { uid, editorUser, isDark -> Triple(uid, editorUser, isDark) }

    val uiState: StateFlow<NusaMartUiState> = combine(
        coreListsFlow,
        sessionTupleFlow,
        transientState
    ) { core, sessionTuple, transient ->
        val (sessionUserId, sessionEditor, isDarkTheme) = sessionTuple
        val resolvedUser = when {
            sessionEditor != null && sessionEditor.role == UserRole.EDITOR -> sessionEditor
            sessionUserId != null -> core.users.find { it.id == sessionUserId && it.status == AccountStatus.ACTIVE }
            else -> null
        }

        NusaMartUiState(
            isLoaded = transient.isLoaded,
            currentUser = resolvedUser,
            users = core.users,
            products = core.products,
            orders = core.orders,
            productReviews = core.productReviews,
            courierReviews = core.courierReviews,
            reports = core.reports,
            supportChats = core.supportChats,
            notifications = core.notifications,
            cart = transient.cart,
            activeToast = transient.activeToast,
            failedLoginAttempts = transient.failedLoginAttempts,
            generatedOtp = transient.generatedOtp,
            recoveryTargetUsername = transient.recoveryTargetUsername,
            preferredMapProvider = transient.preferredMapProvider,
            isDarkTheme = isDarkTheme,
            isRefreshingSync = transient.isRefreshingSync,
            lastSyncLabel = transient.lastSyncLabel
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = NusaMartUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            transientState.value = transientState.value.copy(isLoaded = true)
        }
    }

    fun showToast(title: String, message: String, type: ToastType = ToastType.INFO) {
        transientState.value = transientState.value.copy(
            activeToast = AppToast(System.currentTimeMillis(), title, message, type)
        )
    }

    fun dismissToast() {
        transientState.value = transientState.value.copy(activeToast = null)
    }

    fun setPreferredMapProvider(choice: MapProviderChoice) {
        transientState.value = transientState.value.copy(preferredMapProvider = choice)
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveThemePreference(uiState.value.currentUser, enabled)
        }
        showToast(
            if (enabled) "Mode Gelap Aktif" else "Mode Terang Aktif",
            "Tampilan tema NusaMart telah diperbarui."
        )
    }

    fun triggerReleaseCueRefresh() {
        if (transientState.value.isRefreshingSync) return
        viewModelScope.launch {
            transientState.value = transientState.value.copy(isRefreshingSync = true)
            delay(550L)
            val stamp = SimpleDateFormat("HH:mm:ss", Locale("id", "ID")).format(Date())
            transientState.value = transientState.value.copy(
                isRefreshingSync = false,
                lastSyncLabel = "Diperbarui $stamp"
            )
            showToast(
                "Sinkronisasi Terbaru ($stamp)",
                "${uiState.value.products.size} produk & ${uiState.value.orders.size} transaksi tersinkron."
            )
        }
    }

    fun getVisibleNotificationsFor(user: User, all: List<EcosystemNotification>): List<EcosystemNotification> {
        if (user.role == UserRole.EDITOR) return all
        return all.filter { n ->
            if (n.category == NotificationCategory.WARNING) return@filter false
            val matchUser = n.targetUserId == user.id
            val matchRole = n.targetRole == user.role
            val isBroadcast = n.targetUserId == null && n.targetRole == null
            matchUser || matchRole || isBroadcast
        }
    }

    fun markMyNotificationsRead() {
        val user = uiState.value.currentUser ?: return
        val unread = getVisibleNotificationsFor(user, uiState.value.notifications).filter { !it.isRead }
        if (unread.isEmpty()) return
        viewModelScope.launch {
            repository.saveNotifications(unread.map { it.copy(isRead = true) })
        }
    }

    private fun currentClock(): String = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date())

    private fun pushNotification(
        targetUserId: String? = null,
        targetRole: UserRole? = null,
        category: NotificationCategory,
        title: String,
        message: String
    ) {
        val notif = EcosystemNotification(
            id = "NOTIF-${System.currentTimeMillis()}-${Random.nextInt(10, 99)}",
            targetUserId = targetUserId,
            targetRole = targetRole,
            category = category,
            title = title,
            message = message,
            time = currentClock(),
            isRead = false
        )
        viewModelScope.launch { repository.saveNotification(notif) }
    }

    // ==================== RATING HELPERS ====================
    fun getProductRatingStats(productId: String): RatingStats {
        val list = uiState.value.productReviews.filter { it.productId == productId }
        if (list.isEmpty()) return RatingStats("5.0", 0)
        val avg = list.sumOf { it.rating }.toDouble() / list.size
        return RatingStats(String.format(Locale.US, "%.1f", avg), list.size)
    }

    fun getSellerRatingStats(sellerId: String): RatingStats {
        val list = uiState.value.productReviews.filter { it.sellerId == sellerId }
        if (list.isEmpty()) return RatingStats("5.0", 0)
        val avg = list.sumOf { it.rating }.toDouble() / list.size
        return RatingStats(String.format(Locale.US, "%.1f", avg), list.size)
    }

    fun getCourierRatingStats(courierId: String): RatingStats {
        val list = uiState.value.courierReviews.filter { it.courierId == courierId }
        if (list.isEmpty()) return RatingStats("5.0", 0)
        val avg = list.sumOf { it.rating }.toDouble() / list.size
        return RatingStats(String.format(Locale.US, "%.1f", avg), list.size)
    }

    // ==================== AUTHENTICATION ====================
    fun login(
        usernameInput: String,
        passwordInput: String,
        targetRole: UserRole,
        plateInput: String,
        onRoleAdjusted: (UserRole) -> Unit,
        onTooManyFailures: (String) -> Unit
    ): Boolean {
        val cleanUser = usernameInput.trim().lowercase()
        if (cleanUser == NusaMartConstants.EDITOR_EMAIL.lowercase()) {
            showToast("Gunakan Ikon Editor", "Masuk melalui ikon kecil di paling bawah halaman depan.", ToastType.WARNING)
            return false
        }

        val user = uiState.value.users.find {
            it.username.equals(cleanUser, ignoreCase = true) ||
                it.googleLinked.equals(cleanUser, ignoreCase = true)
        }
        if (user == null) {
            showToast("Akun Tidak Ditemukan", "Periksa kembali username atau email Anda.", ToastType.ERROR)
            return false
        }
        if (user.status == AccountStatus.SUSPENDED) {
            showToast("Akun Dibekukan", "Akun ini telah ditutup oleh Editor/Manager Pusat.", ToastType.ERROR)
            return false
        }
        if (user.role != targetRole) {
            onRoleAdjusted(user.role)
            showToast("Peran Disesuaikan", "Peran disesuaikan ke ${user.role.label}. Tekan Masuk kembali.", ToastType.WARNING)
            return false
        }
        if (targetRole == UserRole.COURIER) {
            val savedPlate = (user.courierInfo?.plateNumber ?: "").uppercase().replace("\\s+".toRegex(), "")
            val enteredPlate = plateInput.trim().uppercase().replace("\\s+".toRegex(), "")
            if (enteredPlate.isEmpty() || savedPlate != enteredPlate) {
                showToast("Nomor Plat Salah", "Masukkan Nomor Plat Kendaraan yang terdaftar.", ToastType.ERROR)
                return false
            }
        }
        if (user.password != passwordInput) {
            val nextAttempts = transientState.value.failedLoginAttempts + 1
            if (nextAttempts >= 3) {
                transientState.value = transientState.value.copy(failedLoginAttempts = 0)
                sendRecoveryOtp(user.username)
                onTooManyFailures(user.username)
            } else {
                transientState.value = transientState.value.copy(failedLoginAttempts = nextAttempts)
                showToast("Password Salah", "Percobaan $nextAttempts/3. Periksa kembali password Anda.", ToastType.ERROR)
            }
            return false
        }

        transientState.value = transientState.value.copy(failedLoginAttempts = 0, cart = emptyList())
        viewModelScope.launch { repository.saveSession(user, uiState.value.isDarkTheme) }
        showToast("Selamat Datang!", "Berhasil masuk sebagai ${user.fullName}")
        return true
    }

    fun loginWithGoogle(targetRole: UserRole): Boolean {
        val candidate = uiState.value.users.find { it.role == targetRole && it.status == AccountStatus.ACTIVE }
        if (candidate == null) {
            showToast("Belum Ada Akun Google", "Silakan daftar akun baru untuk peran ini terlebih dahulu.", ToastType.WARNING)
            return false
        }
        transientState.value = transientState.value.copy(cart = emptyList())
        viewModelScope.launch { repository.saveSession(candidate, uiState.value.isDarkTheme) }
        showToast("Login Google Berhasil", "Terhubung via ${candidate.googleLinked}")
        return true
    }

    fun loginEditor(email: String, password: String): Boolean {
        if (email.trim().equals(NusaMartConstants.EDITOR_EMAIL, ignoreCase = true) &&
            password == NusaMartConstants.EDITOR_PASSWORD
        ) {
            val editorUser = User(
                id = "u-editor-master",
                username = "muhammadzidan1113",
                password = "",
                fullName = NusaMartConstants.EDITOR_NAME,
                role = UserRole.EDITOR,
                dob = "01-01-1995",
                age = 31,
                avatar = "https://api.dicebear.com/7.x/shapes/png?seed=NusaEditorShield",
                googleLinked = NusaMartConstants.EDITOR_EMAIL,
                status = AccountStatus.ACTIVE
            )
            viewModelScope.launch { repository.saveSession(editorUser, uiState.value.isDarkTheme) }
            showToast("Otorisasi Editor Berhasil", "Selamat datang, Muhammad Zidan.")
            return true
        }
        showToast("Akses Ditolak", "Email Google atau Password Editor tidak valid!", ToastType.ERROR)
        return false
    }

    fun registerUser(
        role: UserRole,
        fullName: String,
        usernameInput: String,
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
    ): Boolean {
        val username = usernameInput.trim().lowercase().replace(" ", "")
        if (fullName.isBlank() || username.isBlank()) {
            showToast("Data Belum Lengkap", "Nama lengkap dan username wajib diisi.", ToastType.WARNING)
            return false
        }
        if (pass1 != pass2) {
            showToast("Password Tidak Cocok", "Ketik ulang password yang sama.", ToastType.ERROR)
            return false
        }
        if (pass1.length < 4) {
            showToast("Password Terlalu Pendek", "Password minimal 4 karakter.", ToastType.ERROR)
            return false
        }
        if (uiState.value.users.any { it.username.equals(username, ignoreCase = true) }) {
            showToast("Username Sudah Terpakai", "Pilih username lain yang unik.", ToastType.ERROR)
            return false
        }

        val age = 2026 - dobYear
        var resolvedWa = ""

        if (role == UserRole.BUYER) {
            if (buyerWa.isBlank() || buyerAddress.isBlank()) {
                showToast("Data Pembeli Belum Lengkap", "No. WA Aktif dan titik alamat di peta wajib diisi.", ToastType.WARNING)
                return false
            }
            resolvedWa = normalizeWa(buyerWa)
        }

        var storeObj: StoreInfo? = null
        if (role == UserRole.SELLER) {
            if (age < 18) {
                showToast("Syarat Usia 18+", "Penjual wajib berusia minimal 18 tahun.", ToastType.ERROR)
                return false
            }
            if (!sellerConsent || storeName.isBlank() || storeWa.isBlank() || storeAddress.isBlank()) {
                showToast("Data Toko Belum Lengkap", "Lengkapi nama toko, WA, alamat pada peta, dan centang persetujuan 18+.", ToastType.WARNING)
                return false
            }
            resolvedWa = normalizeWa(storeWa)
            storeObj = StoreInfo(
                name = storeName.trim(),
                category = storeCategory,
                wa = resolvedWa,
                address = storeAddress.trim(),
                lat = storeLat,
                lng = storeLng,
                verified18 = true,
                qrisMerchantName = "QRIS ${storeName.trim()}",
                bankName = "Bank BRI",
                bankAccountHolder = fullName.trim()
            )
        }

        var courierObj: CourierInfo? = null
        if (role == UserRole.COURIER) {
            if (courierPlate.isBlank() || courierWa.isBlank() || !courierConsent) {
                showToast("Data Kurir Belum Lengkap", "Isi Nomor Plat Kendaraan, WA aktif & centang pernyataan.", ToastType.WARNING)
                return false
            }
            resolvedWa = normalizeWa(courierWa)
            val code = "KUR-NUSA-${Random.nextInt(1000, 9999)}"
            courierObj = CourierInfo(
                uniqueCode = code,
                vehicleType = courierVehicle,
                plateNumber = courierPlate.trim().uppercase(),
                wa = resolvedWa
            )
        }

        val newUser = User(
            id = "u-${System.currentTimeMillis()}",
            username = username,
            password = pass1,
            fullName = fullName.trim(),
            role = role,
            dob = "$dobDay-$dobMonth-$dobYear",
            age = age,
            avatar = avatarUri.ifBlank { "https://api.dicebear.com/7.x/avataaars/png?seed=$username" },
            googleLinked = googleEmail.trim().ifBlank { "$username@gmail.com" },
            wa = resolvedWa,
            status = AccountStatus.ACTIVE,
            withdrawnTotal = 0L,
            savedAddresses = if (role == UserRole.BUYER) {
                listOf(SavedAddress("Alamat Utama", buyerAddress.trim(), buyerLat, buyerLng))
            } else emptyList(),
            store = storeObj,
            courierInfo = courierObj
        )

        viewModelScope.launch {
            repository.saveUser(newUser)
            repository.saveSession(newUser, uiState.value.isDarkTheme)
        }
        val msg = if (courierObj != null) "Kode Unik Kurir Anda: ${courierObj.uniqueCode}" else "Selamat datang, ${newUser.fullName}!"
        showToast("Pendaftaran Berhasil!", msg)
        return true
    }

    fun sendRecoveryOtp(usernameOrEmail: String): Boolean {
        val clean = usernameOrEmail.trim().lowercase()
        val user = uiState.value.users.find {
            it.username.equals(clean, ignoreCase = true) ||
                it.googleLinked.equals(clean, ignoreCase = true)
        }
        if (user == null) {
            showToast("Akun Tidak Ditemukan", "Masukkan username atau Gmail terdaftar.", ToastType.ERROR)
            return false
        }
        val otp = Random.nextInt(100000, 999999).toString()
        transientState.value = transientState.value.copy(
            generatedOtp = otp,
            recoveryTargetUsername = user.username
        )
        showToast("Notifikasi Google (${user.googleLinked})", "Kode OTP Reset Password: $otp", ToastType.GOOGLE_OTP)
        return true
    }

    fun verifyOtpAndResetPassword(otpInput: String, newPassword: String): Boolean {
        val expected = transientState.value.generatedOtp
        if (expected.isNullOrBlank() || otpInput.trim() != expected) {
            showToast("Kode OTP Salah", "Periksa 6-digit kode pada notifikasi Google.", ToastType.ERROR)
            return false
        }
        if (newPassword.length < 4) {
            showToast("Password Terlalu Pendek", "Password baru minimal 4 karakter.", ToastType.ERROR)
            return false
        }
        val target = uiState.value.users.find { it.username == transientState.value.recoveryTargetUsername }
        if (target != null) {
            viewModelScope.launch {
                repository.saveUser(target.copy(password = newPassword))
            }
            transientState.value = transientState.value.copy(generatedOtp = null, recoveryTargetUsername = "")
            showToast("Password Diperbarui", "Silakan masuk dengan password baru Anda.")
            return true
        }
        return false
    }

    fun logout() {
        transientState.value = transientState.value.copy(cart = emptyList())
        viewModelScope.launch { repository.saveSession(null, uiState.value.isDarkTheme) }
        showToast("Keluar Berhasil", "Kembali ke beranda NusaMart MarketPlace.")
    }

    // ==================== ACCOUNT DRAWER SETTINGS ====================
    fun updateMyAccountNames(newFullName: String, newStoreName: String): Boolean {
        val user = uiState.value.currentUser ?: return false
        if (user.role == UserRole.EDITOR) {
            showToast("Akun Master", "Nama akun Editor Pusat dikunci demi keamanan.", ToastType.WARNING)
            return false
        }
        val cleanName = newFullName.trim()
        if (cleanName.isBlank()) {
            showToast("Nama Kosong", "Nama akun wajib diisi.", ToastType.WARNING)
            return false
        }
        val cleanStore = newStoreName.trim()
        if (user.role == UserRole.SELLER && cleanStore.isBlank()) {
            showToast("Nama Toko Kosong", "Nama toko tidak boleh kosong.", ToastType.WARNING)
            return false
        }
        val updatedUser = user.copy(
            fullName = cleanName,
            store = user.store?.copy(name = cleanStore)
        )
        val updatedProducts = if (user.role == UserRole.SELLER) {
            uiState.value.products.filter { it.sellerId == user.id }.map { it.copy(storeName = cleanStore) }
        } else emptyList()

        viewModelScope.launch {
            repository.saveUser(updatedUser)
            if (updatedProducts.isNotEmpty()) repository.saveProducts(updatedProducts)
        }
        showToast("Profil Diperbarui", "Nama akun${if (user.role == UserRole.SELLER) " & toko" else ""} berhasil disimpan.")
        return true
    }

    fun updateMyPassword(oldPass: String, newPass: String, confirmPass: String): Boolean {
        val user = uiState.value.currentUser ?: return false
        if (user.role == UserRole.EDITOR) {
            showToast("Akun Master", "Password Editor Pusat tidak dapat diubah dari menu ini.", ToastType.WARNING)
            return false
        }
        if (user.password != oldPass) {
            showToast("Password Lama Salah", "Masukkan password lama Anda dengan benar.", ToastType.ERROR)
            return false
        }
        if (newPass.length < 4) {
            showToast("Password Terlalu Pendek", "Password baru minimal 4 karakter.", ToastType.WARNING)
            return false
        }
        if (newPass != confirmPass) {
            showToast("Konfirmasi Tidak Cocok", "Pastikan ulangi password baru sama.", ToastType.ERROR)
            return false
        }
        viewModelScope.launch { repository.saveUser(user.copy(password = newPass)) }
        showToast("Password Diubah", "Password akun Anda berhasil diperbarui.")
        return true
    }

    fun deleteMyOwnAccount(confirmPassword: String): Boolean {
        val user = uiState.value.currentUser ?: return false
        if (user.role == UserRole.EDITOR) {
            showToast("Tidak Diizinkan", "Akun Editor Pusat tidak bisa dihapus.", ToastType.ERROR)
            return false
        }
        if (user.password != confirmPassword) {
            showToast("Password Salah", "Masukkan password Anda untuk konfirmasi hapus akun.", ToastType.ERROR)
            return false
        }
        transientState.value = transientState.value.copy(cart = emptyList())
        viewModelScope.launch {
            repository.deleteUserAndProducts(user.id)
            repository.saveSession(null, uiState.value.isDarkTheme)
        }
        showToast("Akun Dihapus", "Akun ${user.fullName} telah dihapus permanen.")
        return true
    }

    fun deleteBuyerAddressAt(index: Int) {
        val user = uiState.value.currentUser ?: return
        if (index !in user.savedAddresses.indices) return
        val nextList = user.savedAddresses.toMutableList().apply { removeAt(index) }
        viewModelScope.launch { repository.saveUser(user.copy(savedAddresses = nextList)) }
        showToast("Alamat Dihapus", "Alamat berhasil dihapus dari daftar Anda.")
    }

    // ==================== BUYER ACTIONS ====================
    fun addToCart(product: Product) {
        val currentCart = transientState.value.cart.toMutableList()
        if (currentCart.isNotEmpty() && currentCart.first().sellerId != product.sellerId) {
            currentCart.clear()
            showToast("Keranjang Disesuaikan", "Keranjang diperbarui untuk toko ${product.storeName}.")
        }
        val existingIdx = currentCart.indexOfFirst { it.productId == product.id }
        if (existingIdx >= 0) {
            val old = currentCart[existingIdx]
            currentCart[existingIdx] = old.copy(qty = old.qty + 1)
        } else {
            currentCart.add(
                CartItem(
                    productId = product.id,
                    sellerId = product.sellerId,
                    storeName = product.storeName,
                    storeLat = product.storeLat,
                    storeLng = product.storeLng,
                    name = product.name,
                    price = product.price,
                    qty = 1
                )
            )
        }
        transientState.value = transientState.value.copy(cart = currentCart)
        if (existingIdx >= 0 || currentCart.size == 1) {
            showToast("Masuk Keranjang", "${product.name} ditambahkan.")
        }
    }

    fun changeCartQty(productId: String, delta: Int) {
        val updated = transientState.value.cart.mapNotNull { item ->
            if (item.productId == productId) {
                val nextQty = item.qty + delta
                if (nextQty <= 0) null else item.copy(qty = nextQty)
            } else item
        }
        transientState.value = transientState.value.copy(cart = updated)
    }

    fun saveAddressPreset(addressText: String, lat: Double, lng: Double) {
        val user = uiState.value.currentUser ?: return
        if (addressText.isBlank()) return
        val nextList = user.savedAddresses + SavedAddress(
            label = "Alamat #${user.savedAddresses.size + 1}",
            address = addressText.trim(),
            lat = lat,
            lng = lng
        )
        viewModelScope.launch { repository.saveUser(user.copy(savedAddresses = nextList)) }
        showToast("Alamat Tersimpan", "Alamat ditambahkan ke daftar pilihan cepat Anda.")
    }

    fun submitCheckout(
        buyerName: String,
        buyerPhone: String,
        buyerAddress: String,
        buyerLat: Double,
        buyerLng: Double,
        courierVehicle: String,
        paymentMethodLabel: String
    ): Order? {
        val currentCart = transientState.value.cart
        if (currentCart.isEmpty()) return null
        if (buyerName.isBlank() || buyerPhone.isBlank() || buyerAddress.isBlank()) {
            showToast("Data Pengantaran Kurang", "Lengkapi nama penerima, no WA, dan alamat.", ToastType.WARNING)
            return null
        }

        val firstItem = currentCart.first()
        val distKm = calculateDistanceKm(firstItem.storeLat, firstItem.storeLng, buyerLat, buyerLng)
        val shippingCost = computeShippingFee(distKm, courierVehicle)
        val subtotal = currentCart.sumOf { it.price * it.qty }
        val grandTotal = subtotal + shippingCost + NusaMartConstants.ECO_FEE_FLAT
        val buyerId = uiState.value.currentUser?.id ?: "u-buyer-1"
        val nowTime = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date())

        val newOrder = Order(
            id = "ORD-2026-${Random.nextInt(100, 999)}",
            buyerId = buyerId,
            buyerName = buyerName.trim(),
            buyerPhone = buyerPhone.trim(),
            buyerAddress = buyerAddress.trim(),
            buyerLat = buyerLat,
            buyerLng = buyerLng,
            sellerId = firstItem.sellerId,
            storeName = firstItem.storeName,
            storeLat = firstItem.storeLat,
            storeLng = firstItem.storeLng,
            distanceKm = distKm,
            items = currentCart.map { OrderItem(it.productId, it.name, it.qty, it.price) },
            courier = courierVehicle,
            shippingCost = shippingCost,
            subtotal = subtotal,
            total = grandTotal,
            paymentMethod = paymentMethodLabel,
            status = "Menunggu Konfirmasi",
            rated = false,
            createdAt = "Hari ini, $nowTime",
            dayLabel = "Hari Ini",
            messages = listOf(
                ChatMessage(
                    sender = "buyer",
                    senderName = buyerName.trim(),
                    text = "Pesanan baru ($distKm km) dibayar via $paymentMethodLabel. Alamat: ${buyerAddress.trim()}",
                    time = "Baru saja"
                )
            )
        )

        transientState.value = transientState.value.copy(cart = emptyList())
        viewModelScope.launch { repository.saveOrder(newOrder) }
        pushNotification(
            targetRole = UserRole.COURIER,
            category = NotificationCategory.COURIER,
            title = "Order Baru Tersedia (${newOrder.id})",
            message = "Jemput dari ${firstItem.storeName} ke ${buyerAddress.trim()} (${distKm} km • Kurir $courierVehicle)."
        )
        pushNotification(
            targetUserId = firstItem.sellerId,
            category = NotificationCategory.COURIER,
            title = "Pesanan Masuk (${newOrder.id})",
            message = "${buyerName.trim()} memesan ${currentCart.sumOf { it.qty }} item via $paymentMethodLabel."
        )
        showToast("Pesanan Berhasil!", "Order ${newOrder.id} terkirim ke penjual & kurir $courierVehicle.")
        return newOrder
    }

    fun reorderFromHistory(order: Order): Boolean {
        val productsMap = uiState.value.products.associateBy { it.id }
        val newCart = order.items.mapNotNull { item ->
            productsMap[item.productId]?.let { prod ->
                CartItem(
                    productId = prod.id,
                    sellerId = prod.sellerId,
                    storeName = prod.storeName,
                    storeLat = prod.storeLat,
                    storeLng = prod.storeLng,
                    name = prod.name,
                    price = prod.price,
                    qty = item.qty
                )
            }
        }
        if (newCart.isEmpty()) {
            showToast("Produk Tidak Tersedia", "Produk pada pesanan ini sudah tidak ada di katalog.", ToastType.WARNING)
            return false
        }
        transientState.value = transientState.value.copy(cart = newCart)
        showToast("Keranjang Terisi", "${newCart.size} item dimasukkan kembali ke keranjang.")
        return true
    }

    fun submitOrderReview(
        order: Order,
        productScore: Int,
        productComment: String,
        courierScore: Int,
        courierComment: String
    ) {
        val buyerName = uiState.value.currentUser?.fullName ?: order.buyerName
        viewModelScope.launch {
            order.items.forEachIndexed { idx, item ->
                repository.saveProductReview(
                    ProductReview(
                        id = "REV-${System.currentTimeMillis()}-$idx",
                        orderId = order.id,
                        productId = item.productId,
                        productName = item.name,
                        sellerId = order.sellerId,
                        buyerName = buyerName,
                        rating = productScore,
                        comment = productComment.trim(),
                        sellerReply = "",
                        createdAt = "Baru saja"
                    )
                )
            }
            if (!order.courierId.isNullOrBlank()) {
                repository.saveCourierReview(
                    CourierReview(
                        id = "CREV-${System.currentTimeMillis()}",
                        orderId = order.id,
                        courierId = order.courierId,
                        buyerName = buyerName,
                        rating = courierScore,
                        comment = courierComment.trim().ifBlank { "Pengantaran cepat & aman." },
                        createdAt = "Baru saja"
                    )
                )
            }
            repository.saveOrder(order.copy(rated = true))
        }
        showToast("Ulasan Terkirim!", "Terima kasih telah memberikan $productScore bintang untuk ${order.storeName}.")
    }

    fun sendChatMessage(orderId: String, text: String, senderRole: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val order = uiState.value.orders.find { it.id == orderId } ?: return
        val user = uiState.value.currentUser
        val senderDisplay = when (senderRole) {
            "buyer" -> user?.fullName ?: order.buyerName
            "courier" -> "Kurir ${user?.fullName ?: ""} (${user?.courierInfo?.uniqueCode ?: ""})"
            "editor" -> "Editor / Manager Pusat"
            else -> order.storeName
        }
        val updated = order.copy(
            messages = order.messages + ChatMessage(senderRole, senderDisplay, trimmed, "Baru saja")
        )
        viewModelScope.launch { repository.saveOrder(updated) }
    }

    fun sendLiveSupportMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val user = uiState.value.currentUser ?: return
        val nowTime = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date())
        val msg = LiveSupportMessage(
            id = "SUP-${System.currentTimeMillis()}",
            senderId = user.id,
            senderName = user.fullName,
            senderRole = user.role.label,
            text = trimmed,
            time = nowTime
        )
        viewModelScope.launch { repository.saveSupportChat(msg) }
    }

    // ==================== SELLER ACTIONS ====================
    fun updateOrderStatus(orderId: String, newStatus: String) {
        val order = uiState.value.orders.find { it.id == orderId } ?: return
        val updated = order.copy(
            status = newStatus,
            messages = order.messages + ChatMessage(
                sender = "seller",
                senderName = order.storeName,
                text = "[Status] Pesanan diperbarui: $newStatus.",
                time = "Baru saja"
            )
        )
        viewModelScope.launch { repository.saveOrder(updated) }
        when (newStatus) {
            "Dalam Pengiriman" -> {
                pushNotification(
                    targetUserId = order.buyerId,
                    category = NotificationCategory.SHIPPING,
                    title = "Pesanan Dikirim (${order.id})",
                    message = "Pesanan Anda dari ${order.storeName} sudah diserahkan ke kurir dan sedang dikirim."
                )
            }
            "Selesai" -> {
                pushNotification(
                    targetUserId = order.buyerId,
                    category = NotificationCategory.DELIVERED,
                    title = "Pesanan Diterima (${order.id})",
                    message = "Pesanan dari ${order.storeName} telah selesai dan diterima."
                )
                pushNotification(
                    targetUserId = order.sellerId,
                    category = NotificationCategory.DELIVERED,
                    title = "Pesanan ${order.id} Selesai",
                    message = "Pesanan telah diterima oleh ${order.buyerName}."
                )
            }
        }
        showToast("Status Diperbarui", "Order ${order.id}: $newStatus")
    }

    fun addProduct(
        name: String,
        category: String,
        price: Long,
        stock: Int,
        specs: String,
        desc: String,
        wa: String,
        imageUri: String
    ): Boolean {
        val seller = uiState.value.currentUser ?: return false
        val store = seller.store ?: return false
        if (name.isBlank() || price <= 0 || stock <= 0) {
            showToast("Input Produk Tidak Valid", "Pastikan nama, harga, dan stok terisi benar.", ToastType.WARNING)
            return false
        }
        val cleanImg = imageUri.trim().ifBlank {
            "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=800&q=80"
        }
        val cleanSpecs = specs.trim().ifBlank { "Produk Segar & Berkualitas • ${store.name}" }
        val cleanDesc = desc.trim().ifBlank { "Produk resmi dari toko ${store.name}, langsung siap dipesan oleh pembeli." }
        val newProduct = Product(
            id = "p-${System.currentTimeMillis()}",
            sellerId = seller.id,
            storeName = store.name,
            name = name.trim(),
            category = category,
            price = price,
            stock = stock,
            specs = cleanSpecs,
            desc = cleanDesc,
            wa = normalizeWa(wa.ifBlank { store.wa }),
            image = cleanImg,
            storeLat = store.lat,
            storeLng = store.lng
        )
        viewModelScope.launch { repository.saveProduct(newProduct) }
        pushNotification(
            targetUserId = null,
            targetRole = null,
            category = NotificationCategory.PRODUCT,
            title = "Produk Terbaru: ${name.trim()}",
            message = "${store.name} menambahkan produk baru (${formatRupiah(price)}) yang langsung tersedia di katalog."
        )
        showToast("Produk Diterbitkan & Terhubung!", "${name.trim()} langsung tampil di semua akun Pembeli.")
        return true
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch { repository.deleteProduct(productId) }
        showToast("Produk Dihapus", "Item dihapus dari katalog.")
    }

    fun replyToReview(reviewId: String, replyText: String) {
        val trimmed = replyText.trim()
        if (trimmed.isEmpty()) return
        val rev = uiState.value.productReviews.find { it.id == reviewId } ?: return
        viewModelScope.launch { repository.saveProductReview(rev.copy(sellerReply = trimmed)) }
        showToast("Balasan Terkirim", "Balasan Anda kini terlihat pada halaman detail produk.")
    }

    fun saveSellerStoreLocation(address: String, lat: Double, lng: Double) {
        val user = uiState.value.currentUser ?: return
        val store = user.store ?: return
        if (address.isBlank()) {
            showToast("Alamat Kosong", "Masukkan alamat lengkap toko.", ToastType.ERROR)
            return
        }
        val updatedUser = user.copy(store = store.copy(address = address.trim(), lat = lat, lng = lng))
        val updatedProducts = uiState.value.products
            .filter { it.sellerId == user.id }
            .map { it.copy(storeLat = lat, storeLng = lng) }

        viewModelScope.launch {
            repository.saveUser(updatedUser)
            if (updatedProducts.isNotEmpty()) repository.saveProducts(updatedProducts)
        }
        showToast("Lokasi Toko Disimpan!", "Alamat dan koordinat toko berhasil diperbarui.")
    }

    fun saveSellerPaymentConfig(
        qrisImageUri: String,
        qrisMerchantName: String,
        bankName: String,
        bankAccountNumber: String,
        bankAccountHolder: String
    ) {
        val user = uiState.value.currentUser ?: return
        val store = user.store ?: return
        val updatedUser = user.copy(
            store = store.copy(
                qrisImageUri = qrisImageUri.trim(),
                qrisMerchantName = qrisMerchantName.trim(),
                bankName = bankName,
                bankAccountNumber = bankAccountNumber.trim(),
                bankAccountHolder = bankAccountHolder.trim()
            )
        )
        viewModelScope.launch { repository.saveUser(updatedUser) }
        showToast("Pembayaran Toko Tersimpan", "QRIS toko & Rekening $bankName siap digunakan pembeli saat checkout.")
    }

    fun withdrawSellerBalance(amount: Long, bank: String, accountNumber: String): Boolean {
        val user = uiState.value.currentUser ?: return false
        val available = getSellerAvailableBalance(user.id, user.withdrawnTotal)
        if (amount <= 0L || amount > available || accountNumber.isBlank()) {
            showToast("Penarikan Ditolak", "Nominal melebihi saldo siap tarik atau rekening kosong.", ToastType.ERROR)
            return false
        }
        val updated = user.copy(withdrawnTotal = user.withdrawnTotal + amount)
        viewModelScope.launch { repository.saveUser(updated) }
        showToast("Penarikan Dana Diproses!", "${formatRupiah(amount)} ditransfer ke $bank ($accountNumber).")
        return true
    }

    fun getSellerAvailableBalance(sellerId: String, withdrawnTotal: Long): Long {
        val settledGross = uiState.value.orders
            .filter { it.sellerId == sellerId && it.status == "Selesai" }
            .sumOf { it.subtotal }
        val settledNet = settledGross - (settledGross * 0.02).roundToLong()
        return (settledNet - withdrawnTotal).coerceAtLeast(0L)
    }

    fun buildSellerCsvContent(sellerId: String): String {
        val header = "ID Transaksi,Waktu,Pembeli,Metode Pembayaran,Status,Omzet Produk (Rp),Potongan Eco-Fee 2% (Rp),Pendapatan Bersih (Rp)"
        val rows = uiState.value.orders
            .filter { it.sellerId == sellerId }
            .map { o ->
                val fee = (o.subtotal * 0.02).roundToLong()
                val net = o.subtotal - fee
                listOf(o.id, o.createdAt, o.buyerName, o.paymentMethod, o.status, o.subtotal, fee, net)
                    .joinToString(",") { "\"${it.toString().replace("\"", "\"\"")}\"" }
            }
        return (listOf(header) + rows).joinToString("\n")
    }

    // ==================== COURIER ACTIONS ====================
    fun courierAcceptAndPickup(orderId: String) {
        val courier = uiState.value.currentUser ?: return
        val info = courier.courierInfo ?: return
        val order = uiState.value.orders.find { it.id == orderId } ?: return

        val updated = order.copy(
            status = "Dalam Pengiriman",
            courierId = courier.id,
            courierName = courier.fullName,
            courierCode = info.uniqueCode,
            courierPlate = info.plateNumber,
            courierWa = info.wa,
            messages = order.messages + ChatMessage(
                sender = "courier",
                senderName = "Kurir ${courier.fullName} (${info.uniqueCode})",
                text = "[Info Kurir] Pesanan dijemput oleh ${courier.fullName} (${info.uniqueCode} • ${info.plateNumber}).",
                time = "Baru saja"
            )
        )
        viewModelScope.launch { repository.saveOrder(updated) }
        pushNotification(
            targetUserId = order.buyerId,
            category = NotificationCategory.SHIPPING,
            title = "Kurir & Pesanan Dikirim (${order.id})",
            message = "Kurir ${courier.fullName} (${info.uniqueCode} • ${info.plateNumber}) menjemput dan mengirim pesanan Anda."
        )
        pushNotification(
            targetUserId = order.sellerId,
            category = NotificationCategory.COURIER,
            title = "Kurir Menjemput ${order.id}",
            message = "Kurir ${courier.fullName} (${info.uniqueCode}) sedang mengantar paket ke ${order.buyerName}."
        )
        showToast("Pengantaran Dimulai!", "Kode Anda (${info.uniqueCode}) aktif di rute pembeli.")
    }

    fun courierCompleteDelivery(orderId: String) {
        val courier = uiState.value.currentUser ?: return
        val info = courier.courierInfo ?: return
        val order = uiState.value.orders.find { it.id == orderId } ?: return

        val updated = order.copy(
            status = "Selesai",
            messages = order.messages + ChatMessage(
                sender = "courier",
                senderName = "Kurir ${courier.fullName} (${info.uniqueCode})",
                text = "[Selesai] Paket diterima dengan baik oleh ${order.buyerName}.",
                time = "Baru saja"
            )
        )
        viewModelScope.launch { repository.saveOrder(updated) }
        pushNotification(
            targetUserId = order.buyerId,
            category = NotificationCategory.DELIVERED,
            title = "Pesanan Diterima (${order.id})",
            message = "Paket Anda telah diterima oleh ${order.buyerName}. Terima kasih menggunakan kurir ${courier.fullName}."
        )
        pushNotification(
            targetUserId = order.sellerId,
            category = NotificationCategory.DELIVERED,
            title = "Pesanan ${order.id} Sudah Diterima",
            message = "Kurir ${courier.fullName} (${info.uniqueCode}) menyelesaikan pengantaran ke ${order.buyerName}."
        )
        showToast("Pengantaran Selesai!", "Ongkir ${formatRupiah(order.shippingCost)} masuk ke pendapatan.")
    }

    // ==================== REPORTS & EDITOR/MANAGER ACTIONS ====================
    fun submitViolationReport(
        targetType: String,
        targetId: String,
        targetName: String,
        reason: String,
        details: String
    ) {
        val reporter = uiState.value.currentUser
        val reporterLabel = if (reporter != null) "${reporter.fullName} (${reporter.role.label})" else "Pengguna"
        val report = ViolationReport(
            id = "REP-${Random.nextInt(10, 99)}",
            reporterName = reporterLabel,
            targetType = targetType,
            targetId = targetId,
            targetName = targetName,
            reason = reason,
            details = details.trim(),
            status = "Menunggu Tindakan",
            createdAt = "Baru saja"
        )
        viewModelScope.launch { repository.saveReport(report) }
        showToast("Laporan Terkirim", "Laporan diteruskan ke Editor/Manager Pusat.")
    }

    fun adminTerminateAccount(userId: String, reportId: String) {
        toggleUserSuspension(userId, AccountStatus.SUSPENDED)
        val rep = uiState.value.reports.find { it.id == reportId } ?: return
        viewModelScope.launch { repository.saveReport(rep.copy(status = "Akun Ditutup Manager")) }
    }

    fun resolveReportOnly(reportId: String) {
        val rep = uiState.value.reports.find { it.id == reportId } ?: return
        viewModelScope.launch { repository.saveReport(rep.copy(status = "Selesai Ditinjau")) }
    }

    fun toggleUserSuspension(userId: String, newStatus: AccountStatus) {
        val user = uiState.value.users.find { it.id == userId } ?: return
        viewModelScope.launch { repository.saveUser(user.copy(status = newStatus)) }
        showToast(
            "Status Akun Diperbarui",
            "${user.fullName}: ${if (newStatus == AccountStatus.SUSPENDED) "DIBEKUKAN" else "AKTIF"}",
            if (newStatus == AccountStatus.SUSPENDED) ToastType.ERROR else ToastType.INFO
        )
    }

    fun warnUserAccount(userId: String, warningText: String) {
        val trimmed = warningText.trim()
        if (trimmed.isBlank()) {
            showToast("Pesan Peringatan Kosong", "Tuliskan alasan peringatan untuk akun tersebut.", ToastType.WARNING)
            return
        }
        val target = uiState.value.users.find { it.id == userId } ?: return
        val nextCount = target.warningCount + 1
        viewModelScope.launch {
            repository.saveUser(target.copy(warningMessage = trimmed, warningCount = nextCount))
        }
        pushNotification(
            targetUserId = target.id,
            category = NotificationCategory.WARNING,
            title = "Peringatan Resmi Editor/Manager (#$nextCount)",
            message = trimmed
        )
        showToast("Peringatan Terkirim", "Peringatan resmi dikirim ke akun ${target.fullName}.", ToastType.WARNING)
    }

    fun deleteUserAccount(userId: String) {
        val target = uiState.value.users.find { it.id == userId } ?: return
        viewModelScope.launch {
            repository.deleteUserAndProducts(userId)
            if (uiState.value.currentUser?.id == userId) {
                repository.saveSession(null, uiState.value.isDarkTheme)
            }
        }
        showToast("Akun Dihapus Permanen", "Akun ${target.fullName} (@${target.username}) telah dihapus oleh Editor/Manager.", ToastType.ERROR)
    }

    private fun normalizeWa(input: String): String {
        val digits = input.filter { it.isDigit() }
        return if (digits.startsWith("0")) "62" + digits.drop(1) else digits
    }
}
