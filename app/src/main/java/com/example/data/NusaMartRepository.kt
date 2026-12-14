package com.example.data

import com.example.model.AccountStatus
import com.example.model.ChatMessage
import com.example.model.CourierInfo
import com.example.model.CourierReview
import com.example.model.EcosystemNotification
import com.example.model.LiveSupportMessage
import com.example.model.NotificationCategory
import com.example.model.Order
import com.example.model.OrderItem
import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.SavedAddress
import com.example.model.StoreInfo
import com.example.model.User
import com.example.model.UserRole
import com.example.model.ViolationReport
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class NusaMartRepository(private val dao: NusaMartDao) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val userAdapter = moshi.adapter(User::class.java)
    private val productAdapter = moshi.adapter(Product::class.java)
    private val orderAdapter = moshi.adapter(Order::class.java)
    private val prodReviewAdapter = moshi.adapter(ProductReview::class.java)
    private val courierReviewAdapter = moshi.adapter(CourierReview::class.java)
    private val reportAdapter = moshi.adapter(ViolationReport::class.java)
    private val supportChatAdapter = moshi.adapter(LiveSupportMessage::class.java)
    private val notificationAdapter = moshi.adapter(EcosystemNotification::class.java)

    val usersFlow: Flow<List<User>> = dao.observeUsers().map { list ->
        list.mapNotNull { userAdapter.fromJson(it.payloadJson) }
    }

    val productsFlow: Flow<List<Product>> = dao.observeProducts().map { list ->
        list.mapNotNull { productAdapter.fromJson(it.payloadJson) }
    }

    val ordersFlow: Flow<List<Order>> = dao.observeOrders().map { list ->
        list.mapNotNull { orderAdapter.fromJson(it.payloadJson) }
    }

    val productReviewsFlow: Flow<List<ProductReview>> = dao.observeProductReviews().map { list ->
        list.mapNotNull { prodReviewAdapter.fromJson(it.payloadJson) }
    }

    val courierReviewsFlow: Flow<List<CourierReview>> = dao.observeCourierReviews().map { list ->
        list.mapNotNull { courierReviewAdapter.fromJson(it.payloadJson) }
    }

    val reportsFlow: Flow<List<ViolationReport>> = dao.observeReports().map { list ->
        list.mapNotNull { reportAdapter.fromJson(it.payloadJson) }
    }

    val supportChatsFlow: Flow<List<LiveSupportMessage>> = dao.observeSupportChats().map { list ->
        list.mapNotNull { supportChatAdapter.fromJson(it.payloadJson) }
    }

    val notificationsFlow: Flow<List<EcosystemNotification>> = dao.observeNotifications().map { list ->
        list.mapNotNull { notificationAdapter.fromJson(it.payloadJson) }
    }

    val sessionUserFlow: Flow<User?> = dao.observeSession().map { session ->
        if (session == null) null
        else if (!session.editorJson.isNullOrBlank()) userAdapter.fromJson(session.editorJson)
        else null
    }

    val sessionUserIdFlow: Flow<String?> = dao.observeSession().map { it?.userId }

    val isDarkThemeFlow: Flow<Boolean> = dao.observeSession().map { it?.isDarkTheme ?: false }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getUserCount() > 0) return@withContext

        val seedUsers = listOf(
            User(
                id = "u-buyer-1",
                username = "budi_santoso",
                password = "123",
                fullName = "Budi Santoso",
                role = UserRole.BUYER,
                dob = "14-05-1996",
                age = 30,
                avatar = "https://api.dicebear.com/7.x/avataaars/png?seed=Budi",
                googleLinked = "budi.santoso@gmail.com",
                wa = "6281299887766",
                status = AccountStatus.ACTIVE,
                savedAddresses = listOf(
                    SavedAddress("Rumah Pettarani", "Jl. Andi Pangeran Pettarani No. 45, Makassar", -5.1515, 119.4368),
                    SavedAddress("Kantor Sudirman", "Jl. Jenderal Sudirman No. 18, Makassar", -5.1411, 119.4152)
                )
            ),
            User(
                id = "u-seller-1",
                username = "kopi_nusantara",
                password = "123",
                fullName = "Siti Rahmawati",
                role = UserRole.SELLER,
                dob = "22-08-1992",
                age = 34,
                avatar = "https://api.dicebear.com/7.x/avataaars/png?seed=Siti",
                googleLinked = "kedai.nusantara@gmail.com",
                wa = "6281244556677",
                status = AccountStatus.ACTIVE,
                withdrawnTotal = 0L,
                store = StoreInfo(
                    name = "Kedai Kopi & Pasar Segar Nusantara",
                    category = "Makanan & Minuman",
                    wa = "6281244556677",
                    address = "Jl. Somba Opu No. 88, Losari, Makassar",
                    lat = -5.1432,
                    lng = 119.4085,
                    verified18 = true,
                    qrisMerchantName = "NMID: ID1020261122334 • Kedai Kopi Nusantara",
                    bankName = "Bank BRI",
                    bankAccountNumber = "0050-01-098765-53-1",
                    bankAccountHolder = "Siti Rahmawati"
                )
            ),
            User(
                id = "u-seller-2",
                username = "tekno_makassar",
                password = "123",
                fullName = "Andi Pratama",
                role = UserRole.SELLER,
                dob = "10-11-1990",
                age = 36,
                avatar = "https://api.dicebear.com/7.x/avataaars/png?seed=Andi",
                googleLinked = "andi.tekno@gmail.com",
                wa = "6281355002211",
                status = AccountStatus.ACTIVE,
                withdrawnTotal = 0L,
                store = StoreInfo(
                    name = "Nusantara Mall Gadget & Eco-Living",
                    category = "Elektronik & Gadget",
                    wa = "6281355002211",
                    address = "Jl. Pengayoman No. 21, Panakkukang, Makassar",
                    lat = -5.1565,
                    lng = 119.4412,
                    verified18 = true,
                    qrisMerchantName = "NMID: ID1020265566778 • Nusantara Mall Eco",
                    bankName = "Bank BCA",
                    bankAccountNumber = "7310-4455-88",
                    bankAccountHolder = "Andi Pratama"
                )
            ),
            User(
                id = "u-courier-1",
                username = "kurir_rudi",
                password = "123",
                fullName = "Rudi Hartono",
                role = UserRole.COURIER,
                dob = "05-03-1997",
                age = 29,
                avatar = "https://api.dicebear.com/7.x/avataaars/png?seed=RudiKurir",
                googleLinked = "rudi.kurir@gmail.com",
                wa = "6285299887766",
                status = AccountStatus.ACTIVE,
                courierInfo = CourierInfo(
                    uniqueCode = "KUR-NUSA-4521",
                    vehicleType = "Bike",
                    plateNumber = "DD 4521 MK",
                    wa = "6285299887766"
                )
            ),
            User(
                id = "u-courier-2",
                username = "kurir_hendra",
                password = "123",
                fullName = "Hendra Wijaya",
                role = UserRole.COURIER,
                dob = "19-09-1994",
                age = 32,
                avatar = "https://api.dicebear.com/7.x/avataaars/png?seed=HendraCar",
                googleLinked = "hendra.car@gmail.com",
                wa = "6281144556677",
                status = AccountStatus.ACTIVE,
                courierInfo = CourierInfo(
                    uniqueCode = "KUR-NUSA-1890",
                    vehicleType = "Car",
                    plateNumber = "DD 1890 XY",
                    wa = "6281144556677"
                )
            )
        )

        val seedProducts = listOf(
            Product(
                id = "p-101",
                sellerId = "u-seller-1",
                storeName = "Kedai Kopi & Pasar Segar Nusantara",
                name = "Paket Nasi Liwet Ayam Bakar Bambu & Sambal Terasi",
                category = "Makanan & Minuman",
                price = 38000L,
                stock = 30,
                specs = "Porsi Lengkap 500gr • Ayam Kampung Bakar • Kemasan Eco-Kraft Bebas Plastik",
                desc = "Nasi liwet gurih dimasak dengan santan murni dan rempah pilihan, disajikan hangat bersama ayam bakar bumbu madu.",
                wa = "6281244556677",
                image = "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?auto=format&fit=crop&w=800&q=80",
                storeLat = -5.1432,
                storeLng = 119.4085
            ),
            Product(
                id = "p-102",
                sellerId = "u-seller-1",
                storeName = "Kedai Kopi & Pasar Segar Nusantara",
                name = "Es Kopi Susu Gula Aren Toraja (Botol Kaca 1 Liter)",
                category = "Makanan & Minuman",
                price = 75000L,
                stock = 18,
                specs = "100% Arabika Toraja • Gula Aren Organik • Botol Kaca Reusable",
                desc = "Racikan espresso Arabika Toraja dengan gula aren murni dan susu segar dalam botol kaca ramah lingkungan.",
                wa = "6281244556677",
                image = "https://images.unsplash.com/photo-1559525839-b184a4d698c7?auto=format&fit=crop&w=800&q=80",
                storeLat = -5.1432,
                storeLng = 119.4085
            ),
            Product(
                id = "p-107",
                sellerId = "u-seller-1",
                storeName = "Kedai Kopi & Pasar Segar Nusantara",
                name = "Keranjang Sayur & Buah Organik Petani Lokal (3 Kg)",
                category = "Hasil Bumi & Pasar Segar",
                price = 65000L,
                stock = 25,
                specs = "Panen Pagi Hari • Bebas Pestisida • Bayam, Wortel, Tomat, Jeruk & Pisang Raja",
                desc = "Paket sayuran dan buah segar langsung dari petani mitra, dibungkus keranjang anyaman bambu.",
                wa = "6281244556677",
                image = "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=800&q=80",
                storeLat = -5.1432,
                storeLng = 119.4085
            ),
            Product(
                id = "p-103",
                sellerId = "u-seller-2",
                storeName = "Nusantara Mall Gadget & Eco-Living",
                name = "TWS ANC Pro Wireless Earbuds Hi-Res Audio",
                category = "Elektronik & Gadget",
                price = 349000L,
                stock = 12,
                specs = "Bluetooth 5.3 • Active Noise Cancellation -38dB • Baterai 32 Jam • Garansi Resmi 1 Tahun",
                desc = "Earbuds nirkabel dengan peredam bising aktif, bass jernih, dan mikrofon ENC 4-titik.",
                wa = "6281355002211",
                image = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80",
                storeLat = -5.1565,
                storeLng = 119.4412
            ),
            Product(
                id = "p-104",
                sellerId = "u-seller-2",
                storeName = "Nusantara Mall Gadget & Eco-Living",
                name = "Kemeja Linen Katun Organik Pria Lengan Pendek",
                category = "Fashion & Pakaian",
                price = 165000L,
                stock = 22,
                specs = "100% Organic Cotton Linen • Pewarna Alami Tumbuhan • Ukuran M, L, XL",
                desc = "Kemeja kasual berbahan serat katun linen alami yang sejuk menyerap keringat.",
                wa = "6281355002211",
                image = "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80",
                storeLat = -5.1565,
                storeLng = 119.4412
            ),
            Product(
                id = "p-108",
                sellerId = "u-seller-2",
                storeName = "Nusantara Mall Gadget & Eco-Living",
                name = "Tumbler Bambu & Stainless Thermal 500ml Zero-Waste",
                category = "Produk Ramah Lingkungan",
                price = 115000L,
                stock = 35,
                specs = "Stainless Steel 304 + Lapisan Bambu Alami • Tahan Panas/Dingin 12 Jam • Bebas BPA",
                desc = "Gantikan botol plastik sekali pakai dengan tumbler bambu estetik yang menjaga suhu minuman seharian.",
                wa = "6281355002211",
                image = "https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=800&q=80",
                storeLat = -5.1565,
                storeLng = 119.4412
            )
        )

        val seedOrders = listOf(
            Order(
                id = "ORD-2026-875",
                buyerId = "u-buyer-1",
                buyerName = "Budi Santoso",
                buyerPhone = "081299887766",
                buyerAddress = "Jl. Andi Pangeran Pettarani No. 45, Makassar",
                buyerLat = -5.1515,
                buyerLng = 119.4368,
                sellerId = "u-seller-1",
                storeName = "Kedai Kopi & Pasar Segar Nusantara",
                storeLat = -5.1432,
                storeLng = 119.4085,
                distanceKm = 3.3,
                items = listOf(
                    OrderItem("p-101", "Paket Nasi Liwet Ayam Bakar Bambu", 2, 38000L),
                    OrderItem("p-107", "Keranjang Sayur & Buah Organik (3 Kg)", 1, 65000L)
                ),
                courier = "Bike",
                shippingCost = 10000L,
                subtotal = 141000L,
                total = 153000L,
                paymentMethod = "QRIS Instan",
                status = "Selesai",
                rated = true,
                courierId = "u-courier-1",
                courierName = "Rudi Hartono",
                courierCode = "KUR-NUSA-4521",
                courierPlate = "DD 4521 MK",
                courierWa = "6285299887766",
                createdAt = "12 Des 2026, 10:15",
                dayLabel = "Sab",
                messages = listOf(
                    ChatMessage("buyer", "Budi Santoso", "Terima kasih banyak kak, paket ayam bakar dan sayurnya masih segar sekali!", "10:48"),
                    ChatMessage("seller", "Kedai Kopi Nusantara", "Terima kasih kembali Kak Budi telah mendukung produk lokal ramah lingkungan", "10:50")
                )
            ),
            Order(
                id = "ORD-2026-881",
                buyerId = "u-buyer-1",
                buyerName = "Budi Santoso",
                buyerPhone = "081299887766",
                buyerAddress = "Jl. Jenderal Sudirman No. 18, Makassar",
                buyerLat = -5.1411,
                buyerLng = 119.4152,
                sellerId = "u-seller-1",
                storeName = "Kedai Kopi & Pasar Segar Nusantara",
                storeLat = -5.1432,
                storeLng = 119.4085,
                distanceKm = 1.4,
                items = listOf(
                    OrderItem("p-102", "Es Kopi Susu Gula Aren Toraja (1L)", 2, 75000L)
                ),
                courier = "Bike",
                shippingCost = 8000L,
                subtotal = 150000L,
                total = 160000L,
                paymentMethod = "Bank BCA",
                status = "Dalam Pengiriman",
                rated = false,
                courierId = "u-courier-1",
                courierName = "Rudi Hartono",
                courierCode = "KUR-NUSA-4521",
                courierPlate = "DD 4521 MK",
                courierWa = "6285299887766",
                createdAt = "Hari ini, 13:20",
                dayLabel = "Hari Ini",
                messages = listOf(
                    ChatMessage("buyer", "Budi Santoso", "Halo kak, pesanan kopi botol kacanya ditunggu di lobi kantor ya.", "13:21"),
                    ChatMessage("courier", "Kurir Rudi (KUR-NUSA-4521)", "Siap Kak Budi, saya sudah di jalan menuju Sudirman (1.4 km).", "13:27")
                )
            )
        )

        val seedProductReviews = listOf(
            ProductReview(
                id = "REV-101",
                orderId = "ORD-2026-875",
                productId = "p-101",
                productName = "Paket Nasi Liwet Ayam Bakar Bambu & Sambal Terasi",
                sellerId = "u-seller-1",
                buyerName = "Budi Santoso",
                rating = 5,
                comment = "Ayam bakarnya empuk, nasi liwet wangi, dan kemasannya pakai box kertas ramah lingkungan tanpa plastik!",
                sellerReply = "Terima kasih atas ulasan bintang 5-nya Kak Budi! Ditunggu pesanan berikutnya.",
                createdAt = "12 Des 2026"
            ),
            ProductReview(
                id = "REV-102",
                orderId = "ORD-2026-875",
                productId = "p-107",
                productName = "Keranjang Sayur & Buah Organik Petani Lokal (3 Kg)",
                sellerId = "u-seller-1",
                buyerName = "Budi Santoso",
                rating = 5,
                comment = "Sayur dan buahnya benar-benar segar seperti baru dipetik pagi hari.",
                sellerReply = "",
                createdAt = "12 Des 2026"
            )
        )

        val seedCourierReviews = listOf(
            CourierReview(
                id = "CREV-101",
                orderId = "ORD-2026-875",
                courierId = "u-courier-1",
                buyerName = "Budi Santoso",
                rating = 5,
                comment = "Kurir Rudi sangat sopan, tepat waktu, dan menjaga paket makanan tetap rapi.",
                createdAt = "12 Des 2026"
            )
        )

        val seedReports = listOf(
            ViolationReport(
                id = "REP-01",
                reporterName = "Budi Santoso (Pembeli)",
                targetType = "product",
                targetId = "p-103",
                targetName = "TWS ANC Pro Wireless Earbuds",
                reason = "Konfirmasi Kelengkapan Kartu Garansi Resmi",
                details = "Mohon Manager memastikan penjual menyertakan kartu garansi resmi sebelum pengiriman luar kota.",
                status = "Menunggu Tindakan",
                createdAt = "10 menit lalu"
            )
        )

        val seedSupportChats = listOf(
            LiveSupportMessage(
                id = "SUP-1",
                senderId = "u-buyer-1",
                senderName = "Budi Santoso",
                senderRole = "Pembeli",
                text = "Halo admin NusaMart, apakah pengiriman lintas kota menggunakan peta Indonesia sudah mendukung GPS?",
                time = "13:10"
            ),
            LiveSupportMessage(
                id = "SUP-2",
                senderId = "u-editor-master",
                senderName = "Muhammad Zidan (Editor/Manager)",
                senderRole = "Editor / Manager",
                text = "Halo Kak Budi, sudah aktif! Semua akun bisa memilih Peta Aplikasi Seluruh Indonesia dengan GPS akurat maupun Google Maps.",
                time = "13:12"
            )
        )

        val seedNotifications = listOf(
            EcosystemNotification(
                id = "NOTIF-101",
                targetUserId = null,
                targetRole = null,
                category = NotificationCategory.PRODUCT,
                title = "Pembaruan Katalog Produk Segar",
                message = "6 produk lokal ramah lingkungan siap dipesan dari toko terverifikasi.",
                time = "10:15",
                isRead = false
            ),
            EcosystemNotification(
                id = "NOTIF-102",
                targetUserId = "u-buyer-1",
                targetRole = null,
                category = NotificationCategory.COURIER,
                title = "Kurir Rudi Menjemput Pesanan ORD-2026-881",
                message = "Kurir Bike Rudi Hartono (KUR-NUSA-4521 • DD 4521 MK) sedang mengantar pesanan Anda.",
                time = "13:27",
                isRead = false
            ),
            EcosystemNotification(
                id = "NOTIF-103",
                targetUserId = "u-buyer-1",
                targetRole = null,
                category = NotificationCategory.DELIVERED,
                title = "Pesanan ORD-2026-875 Diterima",
                message = "Pesanan Paket Nasi Liwet & Keranjang Sayur Organik telah selesai diterima.",
                time = "12 Des",
                isRead = true
            )
        )

        dao.upsertUsers(seedUsers.map { UserEntity(it.id, it.username, userAdapter.toJson(it)) })
        dao.upsertProducts(seedProducts.map { ProductEntity(it.id, it.sellerId, productAdapter.toJson(it)) })
        dao.upsertOrders(seedOrders.mapIndexed { idx, o -> OrderEntity(o.id, (idx + 1).toLong(), orderAdapter.toJson(o)) })
        dao.upsertProductReviews(seedProductReviews.mapIndexed { idx, r -> ProductReviewEntity(r.id, (idx + 1).toLong(), prodReviewAdapter.toJson(r)) })
        dao.upsertCourierReviews(seedCourierReviews.mapIndexed { idx, r -> CourierReviewEntity(r.id, (idx + 1).toLong(), courierReviewAdapter.toJson(r)) })
        dao.upsertReports(seedReports.mapIndexed { idx, r -> ReportEntity(r.id, (idx + 1).toLong(), reportAdapter.toJson(r)) })
        dao.upsertSupportChats(seedSupportChats.mapIndexed { idx, s -> SupportChatEntity(s.id, (idx + 1).toLong(), supportChatAdapter.toJson(s)) })
        dao.upsertNotifications(seedNotifications.mapIndexed { idx, n -> NotificationEntity(n.id, (idx + 1).toLong(), notificationAdapter.toJson(n)) })
    }

    suspend fun saveUser(user: User) = withContext(Dispatchers.IO) {
        dao.upsertUser(UserEntity(user.id, user.username, userAdapter.toJson(user)))
    }

    suspend fun deleteUserAndProducts(userId: String) = withContext(Dispatchers.IO) {
        dao.deleteProductsBySellerId(userId)
        dao.deleteUserById(userId)
    }

    suspend fun saveProduct(product: Product) = withContext(Dispatchers.IO) {
        dao.upsertProduct(ProductEntity(product.id, product.sellerId, productAdapter.toJson(product)))
    }

    suspend fun saveProducts(products: List<Product>) = withContext(Dispatchers.IO) {
        dao.upsertProducts(products.map { ProductEntity(it.id, it.sellerId, productAdapter.toJson(it)) })
    }

    suspend fun deleteProduct(productId: String) = withContext(Dispatchers.IO) {
        dao.deleteProductById(productId)
    }

    suspend fun saveOrder(order: Order) = withContext(Dispatchers.IO) {
        dao.upsertOrder(OrderEntity(order.id, System.currentTimeMillis(), orderAdapter.toJson(order)))
    }

    suspend fun saveProductReview(review: ProductReview) = withContext(Dispatchers.IO) {
        dao.upsertProductReview(ProductReviewEntity(review.id, System.currentTimeMillis(), prodReviewAdapter.toJson(review)))
    }

    suspend fun saveCourierReview(review: CourierReview) = withContext(Dispatchers.IO) {
        dao.upsertCourierReview(CourierReviewEntity(review.id, System.currentTimeMillis(), courierReviewAdapter.toJson(review)))
    }

    suspend fun saveReport(report: ViolationReport) = withContext(Dispatchers.IO) {
        dao.upsertReport(ReportEntity(report.id, System.currentTimeMillis(), reportAdapter.toJson(report)))
    }

    suspend fun saveSupportChat(message: LiveSupportMessage) = withContext(Dispatchers.IO) {
        dao.upsertSupportChat(SupportChatEntity(message.id, System.currentTimeMillis(), supportChatAdapter.toJson(message)))
    }

    suspend fun saveNotification(notification: EcosystemNotification) = withContext(Dispatchers.IO) {
        dao.upsertNotification(NotificationEntity(notification.id, System.currentTimeMillis(), notificationAdapter.toJson(notification)))
    }

    suspend fun saveNotifications(items: List<EcosystemNotification>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.upsertNotifications(items.mapIndexed { idx, item ->
            NotificationEntity(item.id, now + idx, notificationAdapter.toJson(item))
        })
    }

    suspend fun saveSession(user: User?, isDarkTheme: Boolean = false) = withContext(Dispatchers.IO) {
        if (user == null) {
            dao.saveSession(SessionEntity(userId = null, editorJson = null, isDarkTheme = isDarkTheme))
        } else if (user.role == UserRole.EDITOR) {
            dao.saveSession(SessionEntity(userId = user.id, editorJson = userAdapter.toJson(user), isDarkTheme = isDarkTheme))
        } else {
            dao.saveSession(SessionEntity(userId = user.id, editorJson = null, isDarkTheme = isDarkTheme))
        }
    }

    suspend fun saveThemePreference(currentUser: User?, isDarkTheme: Boolean) = withContext(Dispatchers.IO) {
        saveSession(currentUser, isDarkTheme)
    }
}
