package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BanarasRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeCompanyProfile(userId: String): Flow<CompanyProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        CompanyProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeStockItems(userId: String): Flow<List<StockItem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/stock_items"
        emitAll(
            db.collection("users").document(userId).collection("stock_items")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StockItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeBills(userId: String): Flow<List<Bill>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/bills"
        emitAll(
            db.collection("users").document(userId).collection("bills")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Bill::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.billNumber }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeActivities(userId: String): Flow<List<ActivityLog>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/activities"
        emitAll(
            db.collection("users").document(userId).collection("activities")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ActivityLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    suspend fun ensureInitialBusinessData(userId: String): Result<Unit> {
        val userDocPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val userRef = db.collection("users").document(uid)
            val existingUser = userRef.get().await()
            if (existingUser.exists()) {
                return Result.success(Unit)
            }

            val todayKey = currentDateKey()
            val batch = db.batch()

            batch.set(
                userRef,
                mapOf(
                    "userId" to uid,
                    "companyName" to "Shashi Arjun Gold Oil Company",
                    "location" to "Lucknow, Uttar Pradesh",
                    "petiSize" to 10,
                    "nextBillNumber" to 1043,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            StockCategory.entries.forEach { cat ->
                val stockRef = userRef.collection("stock_items").document(cat.docId)
                batch.set(
                    stockRef,
                    mapOf(
                        "userId" to uid,
                        "category" to cat.name,
                        "titleHindi" to cat.titleHindi,
                        "titleEnglish" to cat.titleEnglish,
                        "unit" to cat.defaultUnit,
                        "quantity" to cat.defaultQty,
                        "ratePerUnit" to cat.defaultRate,
                        "sortOrder" to cat.sortOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val bill1042Ref = userRef.collection("bills").document("bill_1042")
            batch.set(
                bill1042Ref,
                mapOf(
                    "userId" to uid,
                    "billNumber" to 1042,
                    "customerName" to "Shri Ganesh Kirana Store",
                    "customerPhone" to "9839011223",
                    "itemCategory" to StockCategory.OIL.name,
                    "itemSummary" to "5 Ltr तेल",
                    "quantity" to 5.0,
                    "totalAmount" to 850.0,
                    "paidAmount" to 850.0,
                    "status" to BillStatus.PAID.name,
                    "billDateKey" to todayKey,
                    "timeLabel" to "10:15 AM",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val bill1041Ref = userRef.collection("bills").document("bill_1041")
            batch.set(
                bill1041Ref,
                mapOf(
                    "userId" to uid,
                    "billNumber" to 1041,
                    "customerName" to "Ramesh Traders",
                    "customerPhone" to "9415099887",
                    "itemCategory" to StockCategory.JAR_5L.name,
                    "itemSummary" to "1 × 5 Ltr जार + तेल",
                    "quantity" to 1.0,
                    "totalAmount" to 1200.0,
                    "paidAmount" to 0.0,
                    "status" to BillStatus.PENDING.name,
                    "billDateKey" to todayKey,
                    "timeLabel" to "09:50 AM",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val initialActivities = listOf(
                Triple("act_1", ActivityType.BILL_PAID.name, "Bill #1042 - ₹850 (Paid)" to "10:15 AM"),
                Triple("act_2", ActivityType.BILL_PENDING.name, "Bill #1041 - ₹1,200 (Pending)" to "09:50 AM"),
                Triple("act_3", ActivityType.STOCK_ADDED.name, "Stock Added: 50 Kg Sarso" to "09:30 AM")
            )
            initialActivities.forEach { (docId, type, titleAndTime) ->
                val actRef = userRef.collection("activities").document(docId)
                batch.set(
                    actRef,
                    mapOf(
                        "userId" to uid,
                        "type" to type,
                        "title" to titleAndTime.first,
                        "timeLabel" to titleAndTime.second,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocPath)
            Result.failure(e)
        }
    }

    suspend fun createBill(
        userId: String,
        profile: CompanyProfile,
        stockItem: StockItem,
        customerName: String,
        customerPhone: String,
        quantity: Double,
        totalAmount: Double,
        paidAmount: Double,
        isPaid: Boolean
    ): Result<Unit> {
        val billPath = "users/$userId/bills"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val cleanName = customerName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Customer name is required" }
            require(quantity > 0.0 && quantity <= 1_000_000.0) { "Invalid quantity" }
            require(totalAmount >= 0.0 && totalAmount <= 100_000_000.0) { "Invalid total amount" }
            val actualPaid = if (isPaid) totalAmount else paidAmount.coerceIn(0.0, totalAmount)
            val status = if (isPaid || actualPaid >= totalAmount) BillStatus.PAID else BillStatus.PENDING

            val billNumber = profile.nextBillNumber.coerceAtLeast(1000L)
            val billDocId = "bill_${billNumber}_${System.currentTimeMillis()}"
            val timeLabel = currentTimeLabel()
            val todayKey = currentDateKey()
            val formattedQty = formatQuantity(quantity)
            val itemSummary = "$formattedQty ${stockItem.unit} ${stockItem.titleHindi}"

            val userRef = db.collection("users").document(uid)
            val billRef = userRef.collection("bills").document(billDocId)
            val stockRef = userRef.collection("stock_items").document(stockItem.id.ifBlank { stockItem.categoryEnum().docId })
            val actRef = userRef.collection("activities").document("act_${System.currentTimeMillis()}")

            val newStockQty = (stockItem.quantity - quantity).coerceAtLeast(0.0)

            val billPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "billNumber" to billNumber,
                "customerName" to cleanName,
                "customerPhone" to customerPhone.trim().take(20).takeIf { it.isNotEmpty() },
                "itemCategory" to stockItem.category,
                "itemSummary" to itemSummary.take(200),
                "quantity" to quantity,
                "totalAmount" to totalAmount,
                "paidAmount" to actualPaid,
                "status" to status.name,
                "billDateKey" to todayKey,
                "timeLabel" to timeLabel,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val activityType = if (status == BillStatus.PAID) ActivityType.BILL_PAID else ActivityType.BILL_PENDING
            val statusText = if (status == BillStatus.PAID) "Paid" else "Pending"
            val actTitle = "Bill #$billNumber - ₹${totalAmount.toLong()} ($statusText)".take(140)

            val batch = db.batch()
            batch.set(billRef, billPayload)
            batch.update(
                stockRef,
                mapOf(
                    "quantity" to newStockQty,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "nextBillNumber" to (billNumber + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                actRef,
                mapOf(
                    "userId" to uid,
                    "type" to activityType.name,
                    "title" to actTitle,
                    "timeLabel" to timeLabel,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, billPath)
            Result.failure(e)
        }
    }

    suspend fun markBillPaid(userId: String, bill: Bill): Result<Unit> {
        val docPath = "users/$userId/bills/${bill.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(bill.id.isNotBlank()) { "Bill ID must not be blank" }
            require(bill.statusEnum() == BillStatus.PENDING) { "Bill is already paid" }

            val userRef = db.collection("users").document(uid)
            val billRef = userRef.collection("bills").document(bill.id)
            val actRef = userRef.collection("activities").document("act_pay_${System.currentTimeMillis()}")
            val timeLabel = currentTimeLabel()

            val batch = db.batch()
            batch.update(
                billRef,
                mapOf(
                    "status" to BillStatus.PAID.name,
                    "paidAmount" to bill.totalAmount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                actRef,
                mapOf(
                    "userId" to uid,
                    "type" to ActivityType.PAYMENT_RECEIVED.name,
                    "title" to "Paid: Bill #${bill.billNumber} - ₹${bill.totalAmount.toLong()} (${bill.customerName})".take(140),
                    "timeLabel" to timeLabel,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addPartialPayment(userId: String, bill: Bill, additionalAmount: Double): Result<Unit> {
        val docPath = "users/$userId/bills/${bill.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(bill.id.isNotBlank()) { "Bill ID must not be blank" }
            require(bill.statusEnum() == BillStatus.PENDING) { "Bill is already paid" }
            require(additionalAmount > 0.0) { "Payment amount must be positive" }

            val newPaid = (bill.paidAmount + additionalAmount).coerceAtMost(bill.totalAmount)
            val isFullyPaid = newPaid >= bill.totalAmount
            val timeLabel = currentTimeLabel()

            val userRef = db.collection("users").document(uid)
            val billRef = userRef.collection("bills").document(bill.id)
            val actRef = userRef.collection("activities").document("act_part_${System.currentTimeMillis()}")

            val updateMap = if (isFullyPaid) {
                mapOf(
                    "status" to BillStatus.PAID.name,
                    "paidAmount" to bill.totalAmount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "paidAmount" to newPaid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }

            val batch = db.batch()
            batch.update(billRef, updateMap)
            batch.set(
                actRef,
                mapOf(
                    "userId" to uid,
                    "type" to ActivityType.PAYMENT_RECEIVED.name,
                    "title" to "Payment ₹${additionalAmount.toLong()} for Bill #${bill.billNumber}".take(140),
                    "timeLabel" to timeLabel,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adjustStock(
        userId: String,
        item: StockItem,
        delta: Double,
        newRate: Double? = null
    ): Result<Unit> {
        val docId = item.id.ifBlank { item.categoryEnum().docId }
        val docPath = "users/$userId/stock_items/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val updatedQty = (item.quantity + delta).coerceIn(0.0, 10_000_000.0)
            val updatedRate = (newRate ?: item.ratePerUnit).coerceIn(0.0, 1_000_000.0)
            val timeLabel = currentTimeLabel()

            val userRef = db.collection("users").document(uid)
            val stockRef = userRef.collection("stock_items").document(docId)
            val actRef = userRef.collection("activities").document("act_stk_${System.currentTimeMillis()}")

            val actionLabel = if (delta >= 0) "Stock Added" else "Stock Deducted"
            val absDelta = formatQuantity(kotlin.math.abs(delta))
            val actTitle = if (delta != 0.0) {
                "$actionLabel: $absDelta ${item.unit} ${item.titleEnglish.removeSuffix(" Stock")}".take(140)
            } else {
                "Rate Updated: ${item.titleHindi} ₹${updatedRate.toLong()}/${item.unit}".take(140)
            }

            val batch = db.batch()
            batch.update(
                stockRef,
                mapOf(
                    "quantity" to updatedQty,
                    "ratePerUnit" to updatedRate,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                actRef,
                mapOf(
                    "userId" to uid,
                    "type" to ActivityType.STOCK_ADDED.name,
                    "title" to actTitle,
                    "timeLabel" to timeLabel,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCompanySettings(
        userId: String,
        companyName: String,
        location: String,
        petiSize: Long
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val cleanName = companyName.trim().take(80)
            val cleanLocation = location.trim().take(100)
            require(cleanName.isNotEmpty()) { "Company name cannot be empty" }
            require(cleanLocation.isNotEmpty()) { "Location cannot be empty" }
            val cleanPeti = petiSize.coerceIn(1L, 100L)

            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "companyName" to cleanName,
                        "location" to cleanLocation,
                        "petiSize" to cleanPeti,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        fun currentDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun currentDisplayDate(): String =
            SimpleDateFormat("dd MMM yyyy (EEE)", Locale.ENGLISH).format(Date())

        fun currentTimeLabel(): String =
            SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())

        fun formatQuantity(qty: Double): String {
            return if (qty % 1.0 == 0.0) {
                String.format(Locale.US, "%,d", qty.toLong())
            } else {
                String.format(Locale.US, "%,.1f", qty)
            }
        }
    }
}
