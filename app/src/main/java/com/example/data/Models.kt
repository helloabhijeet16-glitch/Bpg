package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StockCategory(
    val docId: String,
    val titleHindi: String,
    val titleEnglish: String,
    val defaultUnit: String,
    val defaultQty: Double,
    val defaultRate: Double,
    val sortOrder: Int
) {
    SARSO("sarso", "सरसों", "Sarso Stock", "Kg", 1250.0, 68.0, 0),
    OIL("oil", "तेल", "Oil Stock", "Ltr", 2000.0, 175.0, 1),
    PACKET("packet", "पैकेट", "Packet Stock", "Pcs", 5000.0, 165.0, 2),
    JAR_5L("jar_5l", "5 Ltr जार", "5 Ltr Jar", "Pcs", 500.0, 880.0, 3),
    JAR_5KG("jar_5kg", "5 Kg जार", "5 Kg Jar", "Pcs", 300.0, 920.0, 4),
    PETI("peti", "पेटी", "Peti Stock", "Pcs", 100.0, 1650.0, 5);

    companion object {
        fun fromRaw(raw: String?): StockCategory =
            entries.firstOrNull { it.name == raw } ?: OIL
    }
}

enum class BillStatus {
    PAID,
    PENDING;

    companion object {
        fun fromRaw(raw: String?): BillStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ActivityType {
    BILL_PAID,
    BILL_PENDING,
    STOCK_ADDED,
    PAYMENT_RECEIVED;

    companion object {
        fun fromRaw(raw: String?): ActivityType =
            entries.firstOrNull { it.name == raw } ?: BILL_PAID
    }
}

@Keep
@IgnoreExtraProperties
data class CompanyProfile(
    val userId: String = "",
    val companyName: String = "Shashi Arjun Gold Oil Company",
    val location: String = "Lucknow, Uttar Pradesh",
    val petiSize: Long = 10L,
    val nextBillNumber: Long = 1043L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StockItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = StockCategory.OIL.name,
    val titleHindi: String = "तेल",
    val titleEnglish: String = "Oil Stock",
    val unit: String = "Ltr",
    val quantity: Double = 0.0,
    val ratePerUnit: Double = 0.0,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): StockCategory = StockCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class Bill(
    @DocumentId val id: String = "",
    val userId: String = "",
    val billNumber: Long = 1000L,
    val customerName: String = "",
    val customerPhone: String? = null,
    val itemCategory: String = StockCategory.OIL.name,
    val itemSummary: String = "",
    val quantity: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val status: String = BillStatus.PENDING.name,
    val billDateKey: String = "",
    val timeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): BillStatus = BillStatus.fromRaw(status)
    fun remainingAmount(): Double = (totalAmount - paidAmount).coerceAtLeast(0.0)
}

@Keep
@IgnoreExtraProperties
data class ActivityLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = ActivityType.BILL_PAID.name,
    val title: String = "",
    val timeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun typeEnum(): ActivityType = ActivityType.fromRaw(type)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
