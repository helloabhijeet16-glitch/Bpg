package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLog
import com.example.data.BanarasRepository
import com.example.data.Bill
import com.example.data.BillStatus
import com.example.data.CompanyProfile
import com.example.data.MillBatch
import com.example.data.Purchase
import com.example.data.StockCategory
import com.example.data.StockItem
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppDestination {
    data object Home : AppDestination
    data object Reports : AppDestination
    data object Accounts : AppDestination
    data object Settings : AppDestination
    data class BillingCounter(
        val preselectedCategory: StockCategory = StockCategory.OIL,
        val initialIsPurchase: Boolean = false
    ) : AppDestination
    data object PendingBills : AppDestination
    data class StockDetail(val selectedCategory: StockCategory? = null) : AppDestination
    data object FactoryMill : AppDestination
    data object AllActivity : AppDestination
}

data class TodaySalesSummary(
    val totalBills: Int = 0,
    val totalSalesAmount: Double = 0.0,
    val totalPaidAmount: Double = 0.0,
    val pendingCount: Int = 0,
    val totalPendingAmount: Double = 0.0,
    val todayPurchaseAmount: Double = 0.0,
    val todayPurchaseCount: Int = 0
)

data class DashboardData(
    val profile: CompanyProfile = CompanyProfile(),
    val stockItems: List<StockItem> = emptyList(),
    val bills: List<Bill> = emptyList(),
    val purchases: List<Purchase> = emptyList(),
    val millBatches: List<MillBatch> = emptyList(),
    val activities: List<ActivityLog> = emptyList(),
    val todaySales: TodaySalesSummary = TodaySalesSummary()
) {
    val nextPurchaseNumber: Long
        get() = (purchases.maxOfOrNull { it.purchaseNumber } ?: 2000L) + 1L

    val nextBatchNumber: Long
        get() = (millBatches.maxOfOrNull { it.batchNumber } ?: 0L) + 1L
}

class MainViewModel(
    private val repository: BanarasRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _destination = MutableStateFlow<AppDestination>(AppDestination.Home)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _retryTrigger = MutableStateFlow(0)

    init {
        ensureSeedData()
    }

    private fun ensureSeedData() {
        viewModelScope.launch {
            repository.ensureInitialBusinessData(currentUserId)
                .onFailure { error ->
                    Log.w(TAG, "Initial business data check failed", error)
                }
        }
    }

    fun retrySync() {
        ensureSeedData()
        _retryTrigger.value += 1
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<UiState<DashboardData>> = _retryTrigger.flatMapLatest {
        val coreFlow = combine(
            repository.observeCompanyProfile(currentUserId),
            repository.observeStockItems(currentUserId),
            repository.observeBills(currentUserId),
            repository.observePurchases(currentUserId),
            repository.observeActivities(currentUserId)
        ) { profile, stockItems, bills, purchases, activities ->
            CoreDashboardFlows(profile, stockItems, bills, purchases, activities)
        }

        combine(coreFlow, repository.observeMillBatches(currentUserId)) { core, millBatches ->
            val todayKey = BanarasRepository.currentDateKey()
            val todayBills = core.bills.filter { it.billDateKey == todayKey }
            val activeBills = todayBills.ifEmpty { core.bills }
            val pendingBills = core.bills.filter { it.statusEnum() == BillStatus.PENDING }

            val todayPurchases = core.purchases.filter { it.purchaseDateKey == todayKey }
            val activePurchases = todayPurchases.ifEmpty { core.purchases }

            val summary = TodaySalesSummary(
                totalBills = activeBills.size,
                totalSalesAmount = activeBills.sumOf { it.totalAmount },
                totalPaidAmount = activeBills.sumOf { it.paidAmount },
                pendingCount = pendingBills.size,
                totalPendingAmount = pendingBills.sumOf { it.remainingAmount() },
                todayPurchaseAmount = activePurchases.sumOf { it.totalAmount },
                todayPurchaseCount = activePurchases.size
            )

            UiState.Success(
                DashboardData(
                    profile = core.profile ?: CompanyProfile(userId = currentUserId),
                    stockItems = core.stockItems,
                    bills = core.bills,
                    purchases = core.purchases,
                    millBatches = millBatches,
                    activities = core.activities,
                    todaySales = summary
                )
            ) as UiState<DashboardData>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing dashboard state", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync business data"))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    fun navigateTo(dest: AppDestination) {
        _destination.value = dest
    }

    fun navigateBackToHome() {
        _destination.value = AppDestination.Home
    }

    fun createBill(
        profile: CompanyProfile,
        stockItem: StockItem,
        customerName: String,
        customerPhone: String,
        quantity: Double,
        totalAmount: Double,
        paidAmount: Double,
        isPaid: Boolean,
        itemSummaryOverride: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.createBill(
                userId = currentUserId,
                profile = profile,
                stockItem = stockItem,
                customerName = customerName,
                customerPhone = customerPhone,
                quantity = quantity,
                totalAmount = totalAmount,
                paidAmount = paidAmount,
                isPaid = isPaid,
                itemSummaryOverride = itemSummaryOverride
            )
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("बिल #${profile.nextBillNumber} सफलतापूर्वक बन गया!")
                onSuccess()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "बिल बनाने में त्रुटि")
            }
        }
    }

    fun markBillPaid(bill: Bill) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.markBillPaid(currentUserId, bill)
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("Bill #${bill.billNumber} Paid के रूप में अपडेट हुआ")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "भुगतान अपडेट विफल")
            }
        }
    }

    fun addPartialPayment(bill: Bill, amount: Double, paymentMode: String = "Cash") {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.addPartialPayment(currentUserId, bill, amount, paymentMode)
            _isMutating.value = false
            result.onSuccess {
                val newRemaining = (bill.remainingAmount() - amount).coerceAtLeast(0.0)
                val msg = if (newRemaining <= 0.01) {
                    "Bill #${bill.billNumber} पूरा जमा हो गया!"
                } else {
                    "₹${amount.toLong()} ($paymentMode) जमा • बाकी ₹${BanarasRepository.formatQuantity(newRemaining)}"
                }
                _snackbarEvents.tryEmit(msg)
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "भुगतान दर्ज करने में त्रुटि")
            }
        }
    }

    fun createPurchase(
        purchaseNumber: Long,
        stockItem: StockItem,
        supplierName: String,
        supplierPhone: String,
        quantity: Double,
        ratePerUnit: Double,
        totalAmount: Double,
        paidAmount: Double,
        isPaid: Boolean,
        itemSummaryOverride: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.createPurchase(
                userId = currentUserId,
                purchaseNumber = purchaseNumber,
                stockItem = stockItem,
                supplierName = supplierName,
                supplierPhone = supplierPhone,
                quantity = quantity,
                ratePerUnit = ratePerUnit,
                totalAmount = totalAmount,
                paidAmount = paidAmount,
                isPaid = isPaid,
                itemSummaryOverride = itemSummaryOverride
            )
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("खरीद #$purchaseNumber दर्ज और स्टॉक में जोड़ी गई!")
                onSuccess()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "खरीद दर्ज करने में त्रुटि")
            }
        }
    }

    fun markPurchasePaid(purchase: Purchase) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.markPurchasePaid(currentUserId, purchase)
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("खरीद #${purchase.purchaseNumber} का भुगतान पूरा हुआ")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "खरीद भुगतान अपडेट विफल")
            }
        }
    }

    fun packPetiFromPackets(
        packetItem: StockItem,
        petiItem: StockItem,
        petiCount: Long,
        petiSize: Long
    ) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.packPetiFromPackets(
                userId = currentUserId,
                packetItem = packetItem,
                petiItem = petiItem,
                petiCount = petiCount,
                petiSize = petiSize
            )
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("$petiCount पेटी पैक हो गई (${petiCount * petiSize} पैकेट)")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "पैकिंग अपडेट विफल")
            }
        }
    }

    fun adjustStock(item: StockItem, delta: Double, newRate: Double? = null) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.adjustStock(currentUserId, item, delta, newRate)
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("${item.titleHindi} स्टॉक अपडेट किया गया")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "स्टॉक अपडेट विफल")
            }
        }
    }

    fun recordMillBatch(
        batchNumber: Long,
        sarsoItem: StockItem,
        oilItem: StockItem,
        sarsoUsedKg: Double,
        oilProducedLtr: Double,
        khaliProducedKg: Double,
        notes: String
    ) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.recordMillBatch(
                userId = currentUserId,
                batchNumber = batchNumber,
                sarsoItem = sarsoItem,
                oilItem = oilItem,
                sarsoUsedKg = sarsoUsedKg,
                oilProducedLtr = oilProducedLtr,
                khaliProducedKg = khaliProducedKg,
                notes = notes
            )
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit(
                    "पिराई #$batchNumber सेव: ${BanarasRepository.formatQuantity(oilProducedLtr)} Ltr तेल व ${BanarasRepository.formatQuantity(khaliProducedKg)} Kg खली"
                )
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "पिराई दर्ज करने में त्रुटि")
            }
        }
    }

    fun updateCompanySettings(companyName: String, location: String, petiSize: Long) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.updateCompanySettings(currentUserId, companyName, location, petiSize)
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("कंपनी सेटिंग्स सेव हो गईं")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "सेटिंग्स सेव विफल")
            }
        }
    }

    private data class CoreDashboardFlows(
        val profile: CompanyProfile?,
        val stockItems: List<StockItem>,
        val bills: List<Bill>,
        val purchases: List<Purchase>,
        val activities: List<ActivityLog>
    )

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
