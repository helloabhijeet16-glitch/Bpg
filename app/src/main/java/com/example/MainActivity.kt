package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.BanarasRepository
import com.example.data.UiState
import com.example.ui.AppDestination
import com.example.ui.DashboardData
import com.example.ui.MainViewModel
import com.example.ui.components.BanarasBottomNavBar
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.AllActivityScreen
import com.example.ui.screens.BillingCounterScreen
import com.example.ui.screens.FactoryMillScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PendingBillsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StockManagementScreen
import com.example.ui.theme.BanarasPureGoldTheme
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldCrown
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            BanarasPureGoldTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            BanarasAuthenticatedShell(
                currentUserId = user.uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun BanarasAuthenticatedShell(
    currentUserId: String,
    userEmail: String?
) {
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(BanarasRepository(db), currentUserId)
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = ForestDeep,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            BanarasBottomNavBar(
                currentDestination = destination,
                onNavigate = { viewModel.navigateTo(it) },
                onLogoutClick = { showLogoutDialog = true }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(ForestDeep, ForestDark))),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = GoldCrown)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Banaras Pure Gold लोड हो रहा है...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(ForestDeep, ForestDark)))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            Button(
                                onClick = { viewModel.retrySync() },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAmber)
                            ) {
                                Text("पुनः प्रयास करें", color = ForestDeep)
                            }
                        }
                    }
                }

                is UiState.Success<DashboardData> -> {
                    val data = state.data
                    when (val dest = destination) {
                        is AppDestination.Home -> {
                            HomeDashboardScreen(
                                data = data,
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                        }

                        is AppDestination.BillingCounter -> {
                            BillingCounterScreen(
                                data = data,
                                preselectedCategory = dest.preselectedCategory,
                                initialIsPurchase = dest.initialIsPurchase,
                                isMutating = isMutating,
                                onCreateBill = { item, name, phone, qty, total, paid, isPaid, summary ->
                                    viewModel.createBill(
                                        profile = data.profile,
                                        stockItem = item,
                                        customerName = name,
                                        customerPhone = phone,
                                        quantity = qty,
                                        totalAmount = total,
                                        paidAmount = paid,
                                        isPaid = isPaid,
                                        itemSummaryOverride = summary,
                                        onSuccess = { viewModel.navigateBackToHome() }
                                    )
                                },
                                onCreatePurchase = { item, supplier, phone, qty, rate, total, paid, isPaid, summary ->
                                    viewModel.createPurchase(
                                        purchaseNumber = data.nextPurchaseNumber,
                                        stockItem = item,
                                        supplierName = supplier,
                                        supplierPhone = phone,
                                        quantity = qty,
                                        ratePerUnit = rate,
                                        totalAmount = total,
                                        paidAmount = paid,
                                        isPaid = isPaid,
                                        itemSummaryOverride = summary,
                                        onSuccess = { viewModel.navigateBackToHome() }
                                    )
                                },
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }

                        is AppDestination.PendingBills -> {
                            PendingBillsScreen(
                                data = data,
                                isMutating = isMutating,
                                onMarkPaid = { viewModel.markBillPaid(it) },
                                onPartialPay = { bill, amt, mode ->
                                    viewModel.addPartialPayment(bill, amt, mode)
                                },
                                onCreateNewBill = { viewModel.navigateTo(AppDestination.BillingCounter()) },
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }

                        is AppDestination.StockDetail -> {
                            StockManagementScreen(
                                data = data,
                                initialCategory = dest.selectedCategory,
                                isMutating = isMutating,
                                onAdjustStock = { item, delta, newRate ->
                                    viewModel.adjustStock(item, delta, newRate)
                                },
                                onPackPeti = { packetItem, petiItem, petiCount, petiSize ->
                                    viewModel.packPetiFromPackets(packetItem, petiItem, petiCount, petiSize)
                                },
                                onOpenPurchaseEntry = { category ->
                                    viewModel.navigateTo(
                                        AppDestination.BillingCounter(
                                            preselectedCategory = category,
                                            initialIsPurchase = true
                                        )
                                    )
                                },
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }

                        is AppDestination.Reports -> {
                            ReportsScreen(
                                data = data,
                                isMutating = isMutating,
                                onMarkPurchasePaid = { viewModel.markPurchasePaid(it) },
                                onOpenPurchaseEntry = {
                                    viewModel.navigateTo(
                                        AppDestination.BillingCounter(
                                            preselectedCategory = com.example.data.StockCategory.SARSO,
                                            initialIsPurchase = true
                                        )
                                    )
                                },
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }

                        is AppDestination.Accounts -> {
                            AccountsScreen(
                                data = data,
                                userEmail = userEmail,
                                onOpenPendingBills = { viewModel.navigateTo(AppDestination.PendingBills) },
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }

                        is AppDestination.Settings -> {
                            SettingsScreen(
                                data = data,
                                userEmail = userEmail,
                                isMutating = isMutating,
                                onSaveSettings = { name, loc, peti ->
                                    viewModel.updateCompanySettings(name, loc, peti)
                                },
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }

                        is AppDestination.FactoryMill -> {
                            FactoryMillScreen(
                                data = data,
                                isMutating = isMutating,
                                onRecordMillBatch = { batchNum, sarsoItem, oilItem, sarsoUsed, oilOut, khaliOut, notes ->
                                    viewModel.recordMillBatch(
                                        batchNumber = batchNum,
                                        sarsoItem = sarsoItem,
                                        oilItem = oilItem,
                                        sarsoUsedKg = sarsoUsed,
                                        oilProducedLtr = oilOut,
                                        khaliProducedKg = khaliOut,
                                        notes = notes
                                    )
                                },
                                onQuickFillSarsoStock = { sarsoItem, addKg ->
                                    viewModel.adjustStock(sarsoItem, addKg, null)
                                },
                                onOpenPurchaseSarso = {
                                    viewModel.navigateTo(
                                        AppDestination.BillingCounter(
                                            preselectedCategory = com.example.data.StockCategory.SARSO,
                                            initialIsPurchase = true
                                        )
                                    )
                                },
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }

                        is AppDestination.AllActivity -> {
                            AllActivityScreen(
                                data = data,
                                onBack = { viewModel.navigateBackToHome() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("क्या आप अपने Google खाते से लॉगआउट करना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        signOutUser(credentialManager, scope)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestDark, contentColor = GoldCrown)
                ) {
                    Text("लॉगआउट करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}
