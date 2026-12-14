package com.example.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class UserRole(val wire: String, val label: String) {
    BUYER("buyer", "Pembeli"),
    SELLER("seller", "Penjual"),
    COURIER("courier", "Kurir"),
    EDITOR("editor", "Editor / Manager")
}

enum class AccountStatus(val wire: String) {
    ACTIVE("active"),
    SUSPENDED("suspended")
}

enum class MapProviderChoice(val label: String) {
    APP_MAP("Peta Aplikasi"),
    GOOGLE_MAPS("Google Maps")
}

data class SavedAddress(
    val label: String,
    val address: String,
    val lat: Double,
    val lng: Double
)

data class StoreInfo(
    val name: String,
    val category: String,
    val wa: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val verified18: Boolean = true,
    val qrisImageUri: String = "",
    val qrisMerchantName: String = "",
    val bankName: String = "Bank BRI",
    val bankAccountNumber: String = "",
    val bankAccountHolder: String = ""
)

data class CourierInfo(
    val uniqueCode: String,
    val vehicleType: String, // "Bike" or "Car"
    val plateNumber: String,
    val wa: String
)

data class User(
    val id: String,
    val username: String,
    val password: String,
    val fullName: String,
    val role: UserRole,
    val dob: String,
    val age: Int,
    val avatar: String,
    val googleLinked: String,
    val wa: String = "",
    val status: AccountStatus = AccountStatus.ACTIVE,
    val withdrawnTotal: Long = 0L,
    val savedAddresses: List<SavedAddress> = emptyList(),
    val store: StoreInfo? = null,
    val courierInfo: CourierInfo? = null,
    val warningMessage: String = "",
    val warningCount: Int = 0
)

data class Product(
    val id: String,
    val sellerId: String,
    val storeName: String,
    val name: String,
    val category: String,
    val price: Long,
    val stock: Int,
    val specs: String,
    val desc: String,
    val wa: String,
    val image: String,
    val storeLat: Double,
    val storeLng: Double
)

data class CartItem(
    val productId: String,
    val sellerId: String,
    val storeName: String,
    val storeLat: Double,
    val storeLng: Double,
    val name: String,
    val price: Long,
    val qty: Int
)

data class OrderItem(
    val productId: String,
    val name: String,
    val qty: Int,
    val price: Long
)

data class ChatMessage(
    val sender: String, // "buyer", "seller", "courier", "editor"
    val senderName: String,
    val text: String,
    val time: String
)

data class LiveSupportMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val text: String,
    val time: String
)

data class Order(
    val id: String,
    val buyerId: String,
    val buyerName: String,
    val buyerPhone: String,
    val buyerAddress: String,
    val buyerLat: Double,
    val buyerLng: Double,
    val sellerId: String,
    val storeName: String,
    val storeLat: Double,
    val storeLng: Double,
    val distanceKm: Double,
    val items: List<OrderItem>,
    val courier: String, // "Bike" or "Car"
    val shippingCost: Long,
    val subtotal: Long,
    val total: Long,
    val paymentMethod: String,
    val status: String, // "Menunggu Konfirmasi", "Diproses Penjual", "Dalam Pengiriman", "Selesai"
    val rated: Boolean = false,
    val courierId: String? = null,
    val courierName: String? = null,
    val courierCode: String? = null,
    val courierPlate: String? = null,
    val courierWa: String? = null,
    val createdAt: String,
    val dayLabel: String = "Hari Ini",
    val messages: List<ChatMessage> = emptyList()
)

data class ProductReview(
    val id: String,
    val orderId: String,
    val productId: String,
    val productName: String,
    val sellerId: String,
    val buyerName: String,
    val rating: Int,
    val comment: String,
    val sellerReply: String = "",
    val createdAt: String
)

data class CourierReview(
    val id: String,
    val orderId: String,
    val courierId: String,
    val buyerName: String,
    val rating: Int,
    val comment: String,
    val createdAt: String
)

data class ViolationReport(
    val id: String,
    val reporterName: String,
    val targetType: String,
    val targetId: String,
    val targetName: String,
    val reason: String,
    val details: String,
    val status: String,
    val createdAt: String
)

enum class NotificationCategory(val label: String) {
    PRODUCT("Pembaruan Produk"),
    COURIER("Pembaruan Kurir"),
    SHIPPING("Pesanan Dikirim"),
    DELIVERED("Pesanan Diterima"),
    WARNING("Peringatan Akun")
}

data class EcosystemNotification(
    val id: String,
    val targetUserId: String? = null,
    val targetRole: UserRole? = null,
    val category: NotificationCategory,
    val title: String,
    val message: String,
    val time: String,
    val isRead: Boolean = false
)

data class PaymentMethodInfo(
    val id: String,
    val label: String,
    val type: String, // "qris", "va", "ewallet"
    val account: String
)

data class HeroSlide(
    val imageUrl: String,
    val badge: String,
    val caption: String
)

data class RatingStats(
    val averageText: String,
    val count: Int
)

data class IndonesiaRegionPin(
    val city: String,
    val province: String,
    val addressSample: String,
    val lat: Double,
    val lng: Double
)

object NusaMartConstants {
    const val EDITOR_EMAIL = "muhammadzidan1113@gmail.com"
    const val EDITOR_PASSWORD = "Muhzidan21210270"
    const val EDITOR_NAME = "Muhammad Zidan (Editor & Manager Pusat)"
    const val ECO_FEE_FLAT = 2000L
    const val SHARED_APP_URL = "https://ais-pre-yhkxd56akvncm2w6pnz2ls-881150516589.asia-east1.run.app"
    const val IOS_AUTO_DOWNLOAD_URL = "$SHARED_APP_URL/?platform=ios&download=auto"

    val CATEGORIES = listOf(
        "Semua Kategori",
        "Makanan & Minuman",
        "Hasil Bumi & Pasar Segar",
        "Elektronik & Gadget",
        "Fashion & Pakaian",
        "Kesehatan & Kecantikan",
        "Rumah Tangga & Perabot",
        "Produk Ramah Lingkungan"
    )

    val STORE_CATEGORIES = CATEGORIES.drop(1)

    val BANK_OPTIONS = listOf(
        "Bank BRI",
        "Bank Mandiri",
        "Bank BNI",
        "Bank BCA",
        "SeaBank",
        "Bank BTN",
        "Bank BSI",
        "Bank CIMB Niaga"
    )

    val PAYMENT_METHODS = listOf(
        PaymentMethodInfo("QRIS", "QRIS Instan", "qris", "NMID: ID1020268899001 • NusaMart Official"),
        PaymentMethodInfo("BRI", "Bank BRI", "va", "88019 0812 8899 001 (BRIVA NusaMart)"),
        PaymentMethodInfo("MANDIRI", "Mandiri", "va", "89508 0812 8899 002 (Mandiri VA)"),
        PaymentMethodInfo("BNI", "Bank BNI", "va", "82410 0812 8899 003 (BNI Virtual Account)"),
        PaymentMethodInfo("BCA", "Bank BCA", "va", "39010 0812 8899 004 (BCA Virtual Account)"),
        PaymentMethodInfo("GOPAY", "GoPay", "ewallet", "0812-8899-0055 (NusaMart Digital)"),
        PaymentMethodInfo("OVO", "OVO", "ewallet", "0812-8899-0066 (NusaMart Digital)"),
        PaymentMethodInfo("SEABANK", "SeaBank", "va", "9018 8899 0077 (SeaBank Instan)"),
        PaymentMethodInfo("BTN", "Bank BTN", "va", "92001 0812 8899 008 (BTN Virtual Account)")
    )

    val HERO_SLIDES = listOf(
        HeroSlide(
            "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=1400&q=85",
            "Pasar Bersih & Hasil Bumi Segar",
            "Belanja Sayur, Buah & Pangan Segar Langsung dari Pedagang Pasar Higienis"
        ),
        HeroSlide(
            "https://images.unsplash.com/photo-1555529669-e69e7aa0ba9a?auto=format&fit=crop&w=1400&q=85",
            "Toko Modern & Ritel di Mall",
            "Katalog Produk Lengkap dari Toko Terverifikasi dengan Spesifikasi Jelas"
        ),
        HeroSlide(
            "https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&w=1400&q=85",
            "Kemudahan Pembeli Cerdas",
            "Pilih Alamat Pengantaran Sendiri, Bayar QRIS/8 Bank & Pantau Live di Peta"
        ),
        HeroSlide(
            "https://images.unsplash.com/photo-1617347454431-f49d7ff5c3b1?auto=format&fit=crop&w=1400&q=85",
            "Kurir Bike & Car Handal",
            "Pengantaran Cepat Terhubung Rute Google Maps dengan Kode Identitas Kurir"
        ),
        HeroSlide(
            "https://images.unsplash.com/photo-1585320806297-9794b3e4eeae?auto=format&fit=crop&w=1400&q=85",
            "Jual Beli Ramah Lingkungan",
            "Kurangi Emisi Perjalanan Jauh dengan Belanja Lokal untuk Menyelamatkan Bumi"
        )
    )

    val INDONESIA_REGIONS = listOf(
        IndonesiaRegionPin("Banda Aceh", "Aceh", "Jl. T. Nyak Arief No. 12, Banda Aceh, Aceh", 5.5483, 95.3238),
        IndonesiaRegionPin("Medan", "Sumatera Utara", "Jl. Gatot Subroto No. 45, Medan, Sumatera Utara", 3.5952, 98.6722),
        IndonesiaRegionPin("Padang", "Sumatera Barat", "Jl. Sudirman No. 28, Padang, Sumatera Barat", -0.9471, 100.4172),
        IndonesiaRegionPin("Palembang", "Sumatera Selatan", "Jl. Jend. Sudirman Km 4, Palembang, Sumatera Selatan", -2.9761, 104.7754),
        IndonesiaRegionPin("Jakarta", "DKI Jakarta", "Jl. M.H. Thamrin No. 10, Jakarta Pusat, DKI Jakarta", -6.2088, 106.8456),
        IndonesiaRegionPin("Bandung", "Jawa Barat", "Jl. Asia Afrika No. 65, Bandung, Jawa Barat", -6.9175, 107.6191),
        IndonesiaRegionPin("Semarang", "Jawa Tengah", "Jl. Pemuda No. 118, Semarang, Jawa Tengah", -6.9667, 110.4167),
        IndonesiaRegionPin("Yogyakarta", "DI Yogyakarta", "Jl. Malioboro No. 52, Yogyakarta, DIY", -7.7956, 110.3695),
        IndonesiaRegionPin("Surabaya", "Jawa Timur", "Jl. Tunjungan No. 33, Surabaya, Jawa Timur", -7.2575, 112.7521),
        IndonesiaRegionPin("Denpasar", "Bali", "Jl. Teuku Umar No. 70, Denpasar, Bali", -8.6705, 115.2126),
        IndonesiaRegionPin("Pontianak", "Kalimantan Barat", "Jl. Ahmad Yani No. 19, Pontianak, Kalimantan Barat", -0.0263, 109.3425),
        IndonesiaRegionPin("Banjarmasin", "Kalimantan Selatan", "Jl. Lambung Mangkurat No. 14, Banjarmasin, Kalsel", -3.3186, 114.5944),
        IndonesiaRegionPin("Balikpapan", "Kalimantan Timur", "Jl. Jend. Sudirman No. 88, Balikpapan, Kaltim", -1.2379, 116.8529),
        IndonesiaRegionPin("Makassar", "Sulawesi Selatan", "Jl. Somba Opu No. 88, Losari, Makassar, Sulsel", -5.1432, 119.4085),
        IndonesiaRegionPin("Manado", "Sulawesi Utara", "Jl. Sam Ratulangi No. 41, Manado, Sulawesi Utara", 1.4748, 124.8421),
        IndonesiaRegionPin("Ambon", "Maluku", "Jl. Pattimura No. 22, Ambon, Maluku", -3.6954, 128.1814),
        IndonesiaRegionPin("Jayapura", "Papua", "Jl. Raya Abepura No. 15, Jayapura, Papua", -2.5916, 140.6690)
    )

    val AREA_PRESETS = listOf(
        SavedAddress("Pusat Pasar & Kuliner Losari", "Jl. Somba Opu No. 88, Losari, Makassar", -5.1432, 119.4085),
        SavedAddress("Kawasan Mall Panakkukang", "Jl. Pengayoman No. 21, Panakkukang, Makassar", -5.1565, 119.4412),
        SavedAddress("Jakarta Pusat (Thamrin)", "Jl. M.H. Thamrin No. 10, Jakarta Pusat", -6.2088, 106.8456),
        SavedAddress("Surabaya (Tunjungan)", "Jl. Tunjungan No. 33, Surabaya", -7.2575, 112.7521)
    )
}

fun resolveNearestIndonesianAddress(lat: Double, lng: Double): String {
    val nearest = NusaMartConstants.INDONESIA_REGIONS.minByOrNull { region ->
        calculateDistanceKm(lat, lng, region.lat, region.lng)
    } ?: return "Koordinat ($lat, $lng), Indonesia"
    val dist = calculateDistanceKm(lat, lng, nearest.lat, nearest.lng)
    return if (dist <= 35.0) {
        "${nearest.addressSample} (${String.format(java.util.Locale.US, "%.4f", lat)}, ${String.format(java.util.Locale.US, "%.4f", lng)})"
    } else {
        "Area sekitar ${nearest.city}, ${nearest.province} (${String.format(java.util.Locale.US, "%.4f", lat)}, ${String.format(java.util.Locale.US, "%.4f", lng)})"
    }
}

fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    val rawKm = earthRadiusKm * c * 1.25
    val rounded = (rawKm * 10.0).roundToInt() / 10.0
    return max(1.0, rounded)
}

fun computeShippingFee(distanceKm: Double, vehicleType: String): Long {
    return if (vehicleType == "Car") {
        val raw = ((distanceKm * 6500.0) / 1000.0).roundToInt() * 1000L
        max(15000L, raw)
    } else {
        val raw = ((distanceKm * 3000.0) / 1000.0).roundToInt() * 1000L
        max(8000L, raw)
    }
}

fun formatRupiah(amount: Long): String {
    val formatted = java.text.NumberFormat.getInstance(java.util.Locale("id", "ID")).format(amount)
    return "Rp $formatted"
}
