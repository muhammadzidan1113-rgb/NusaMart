package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val payloadJson: String
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sellerId: String,
    val payloadJson: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val createdOrderIndex: Long,
    val payloadJson: String
)

@Entity(tableName = "product_reviews")
data class ProductReviewEntity(
    @PrimaryKey val id: String,
    val createdIndex: Long,
    val payloadJson: String
)

@Entity(tableName = "courier_reviews")
data class CourierReviewEntity(
    @PrimaryKey val id: String,
    val createdIndex: Long,
    val payloadJson: String
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val createdIndex: Long,
    val payloadJson: String
)

@Entity(tableName = "support_chats")
data class SupportChatEntity(
    @PrimaryKey val id: String,
    val createdIndex: Long,
    val payloadJson: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val createdIndex: Long,
    val payloadJson: String
)

@Entity(tableName = "session_state")
data class SessionEntity(
    @PrimaryKey val key: String = "active_user",
    val userId: String?,
    val editorJson: String? = null,
    val isDarkTheme: Boolean = false
)

@Dao
interface NusaMartDao {
    @Query("SELECT * FROM users")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsers(users: List<UserEntity>)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)

    @Query("SELECT * FROM products ORDER BY rowid DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: String)

    @Query("DELETE FROM products WHERE sellerId = :sellerId")
    suspend fun deleteProductsBySellerId(sellerId: String)

    @Query("SELECT * FROM orders ORDER BY createdOrderIndex DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrders(orders: List<OrderEntity>)

    @Query("SELECT * FROM product_reviews ORDER BY createdIndex DESC")
    fun observeProductReviews(): Flow<List<ProductReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProductReview(review: ProductReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProductReviews(reviews: List<ProductReviewEntity>)

    @Query("SELECT * FROM courier_reviews ORDER BY createdIndex DESC")
    fun observeCourierReviews(): Flow<List<CourierReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourierReview(review: CourierReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourierReviews(reviews: List<CourierReviewEntity>)

    @Query("SELECT * FROM reports ORDER BY createdIndex DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReport(report: ReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReports(reports: List<ReportEntity>)

    @Query("SELECT * FROM support_chats ORDER BY createdIndex ASC")
    fun observeSupportChats(): Flow<List<SupportChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportChat(chat: SupportChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportChats(chats: List<SupportChatEntity>)

    @Query("SELECT * FROM notifications ORDER BY createdIndex DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotifications(notifications: List<NotificationEntity>)

    @Query("SELECT * FROM session_state WHERE `key` = 'active_user' LIMIT 1")
    fun observeSession(): Flow<SessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: SessionEntity)
}
