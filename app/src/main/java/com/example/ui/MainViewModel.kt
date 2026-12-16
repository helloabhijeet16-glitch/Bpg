package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLog
import com.example.data.BanarasRepository
import com.example.data.Bill
import com.example.data.BillStatus
import com.example.data.CompanyProfile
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
    data class BillingCounter(val preselectedCategory: StockCategory = StockCategory.OIL) : AppDestination
    data object PendingBills : AppDestination
    data class StockDetail(val selectedCategory: StockCategory? = null) : AppDestination
    data object AllActivity : AppDestination
}

data class TodaySalesSummary(
    val totalBills: Int = 0,
    val totalSalesAmount: Double = 0.0,
    val totalPaidAmount: Double = 0.0,
    val pendingCount: Int = 0,
    val totalPendingAmount: Double = 0.0
)

data class DashboardData(
    val profile: CompanyProfile = CompanyProfile(),
    val stockItems: List<StockItem> = emptyList(),
    val bills: List<Bill> = emptyList(),
    val activities: List<ActivityLog> = emptyList(),
    val todaySales: TodaySalesSummary = TodaySalesSummary()
)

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
        combine(
            repository.observeCompanyProfile(currentUserId),
            repository.observeStockItems(currentUserId),
            repository.observeBills(currentUserId),
            repository.observeActivities(currentUserId)
        ) { profile, stockItems, bills, activities ->
            val todayKey = BanarasRepository.currentDateKey()
            val todayBills = bills.filter { it.billDateKey == todayKey }
            val activeBills = todayBills.ifEmpty { bills }
            val pendingBills = bills.filter { it.statusEnum() == BillStatus.PENDING }

            val summary = TodaySalesSummary(
                totalBills = activeBills.size,
                totalSalesAmount = activeBills.sumOf { it.totalAmount },
                totalPaidAmount = activeBills.sumOf { it.paidAmount },
                pendingCount = pendingBills.size,
                totalPendingAmount = pendingBills.sumOf { it.remainingAmount() }
            )

            UiState.Success(
                DashboardData(
                    profile = profile ?: CompanyProfile(userId = currentUserId),
                    stockItems = stockItems,
                    bills = bills,
                    activities = activities,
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
                isPaid = isPaid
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

    fun addPartialPayment(bill: Bill, amount: Double) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.addPartialPayment(currentUserId, bill, amount)
            _isMutating.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("₹${amount.toLong()} भुगतान दर्ज किया गया")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "भुगतान दर्ज करने में त्रुटि")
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

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
