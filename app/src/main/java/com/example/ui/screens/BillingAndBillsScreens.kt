package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BanarasRepository
import com.example.data.Bill
import com.example.data.BillStatus
import com.example.data.StockCategory
import com.example.data.StockItem
import com.example.ui.DashboardData
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestMid
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.PaidGreen
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SubtextOlive

@Composable
fun SubScreenTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Surface(
        color = ForestDeep,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("subscreen_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Home",
                    tint = GoldCrown
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldCrown.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BillingCounterScreen(
    data: DashboardData,
    preselectedCategory: StockCategory,
    isMutating: Boolean,
    onCreateBill: (
        stockItem: StockItem,
        customerName: String,
        customerPhone: String,
        quantity: Double,
        totalAmount: Double,
        paidAmount: Double,
        isPaid: Boolean
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val items = data.stockItems.ifEmpty {
        StockCategory.entries.map {
            StockItem(
                id = it.docId,
                category = it.name,
                titleHindi = it.titleHindi,
                titleEnglish = it.titleEnglish,
                unit = it.defaultUnit,
                quantity = it.defaultQty,
                ratePerUnit = it.defaultRate,
                sortOrder = it.sortOrder.toLong()
            )
        }
    }

    var selectedCategory by remember { mutableStateOf(preselectedCategory) }
    val selectedItem = items.firstOrNull { it.categoryEnum() == selectedCategory } ?: items.first()

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("1") }
    var customRateText by remember(selectedCategory) {
        mutableStateOf(selectedItem.ratePerUnit.toLong().toString())
    }
    var isPaid by remember { mutableStateOf(true) }
    var partialPaidText by remember { mutableStateOf("0") }
    var formError by remember { mutableStateOf<String?>(null) }

    val qty = quantityText.toDoubleOrNull() ?: 0.0
    val rate = customRateText.toDoubleOrNull() ?: selectedItem.ratePerUnit
    val computedTotal = (qty * rate).coerceAtLeast(0.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestDeep, ForestDark)))
    ) {
        SubScreenTopBar(
            title = "Billing Counter • नया बिल बनाएं",
            subtitle = "Bill #${data.profile.nextBillNumber}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "1. प्रोडक्ट चुनें (Select Product)",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkGreenText
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items.forEach { item ->
                            val cat = item.categoryEnum()
                            val selected = cat == selectedCategory
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(
                                        text = "${item.titleHindi} (${BanarasRepository.formatQuantity(item.quantity)} ${item.unit})",
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAmber,
                                    selectedLabelColor = DarkGreenText
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))

                    Text(
                        text = "2. मात्रा व दर (Quantity & Rate)",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkGreenText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val next = (qty - 1.0).coerceAtLeast(1.0)
                                quantityText = BanarasRepository.formatQuantity(next).replace(",", "")
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CreamWarm)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease Quantity", tint = DarkGreenText)
                        }

                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { quantityText = it },
                            label = { Text("मात्रा (${selectedItem.unit})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                val next = qty + 1.0
                                quantityText = BanarasRepository.formatQuantity(next).replace(",", "")
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CreamWarm)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase Quantity", tint = DarkGreenText)
                        }

                        OutlinedTextField(
                            value = customRateText,
                            onValueChange = { customRateText = it },
                            label = { Text("दर (₹/${selectedItem.unit})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "उपलब्ध स्टॉक: ${BanarasRepository.formatQuantity(selectedItem.quantity)} ${selectedItem.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (qty > selectedItem.quantity) DangerRed else SubtextOlive
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "3. ग्राहक विवरण (Customer Details)",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkGreenText
                    )

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = {
                            customerName = it
                            formError = null
                        },
                        label = { Text("ग्राहक / दुकान का नाम *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bill_customer_name_input")
                    )

                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it.take(15) },
                        label = { Text("मोबाइल नंबर (वैकल्पिक)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "4. भुगतान स्थिति (Payment Status)",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkGreenText
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = isPaid,
                            onClick = { isPaid = true },
                            leadingIcon = {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            label = { Text("Paid (पूरा भुगतान)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PaidGreen,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = !isPaid,
                            onClick = { isPaid = false },
                            leadingIcon = {
                                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            label = { Text("Pending (बाकी)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PendingAmber,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }

                    if (!isPaid) {
                        OutlinedTextField(
                            value = partialPaidText,
                            onValueChange = { partialPaidText = it },
                            label = { Text("जमा राशि (Advance ₹, 0 अगर पूरा बाकी)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Summary & Save Button
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamWarm),
                modifier = Modifier.border(1.5.dp, GoldBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "कुल बिल राशि (Total Amount)",
                            style = MaterialTheme.typography.titleSmall,
                            color = DarkGreenText
                        )
                        Text(
                            text = "₹ ${BanarasRepository.formatQuantity(computedTotal)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreenText
                        )
                    }

                    if (!formError.isNullOrBlank()) {
                        Text(
                            text = formError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
                        )
                    }

                    Button(
                        onClick = {
                            when {
                                customerName.trim().isEmpty() -> {
                                    formError = "कृपया ग्राहक का नाम दर्ज करें"
                                }
                                qty <= 0.0 -> {
                                    formError = "कृपया सही मात्रा दर्ज करें"
                                }
                                computedTotal <= 0.0 -> {
                                    formError = "बिल राशि शून्य से अधिक होनी चाहिए"
                                }
                                else -> {
                                    val paid = if (isPaid) computedTotal else (partialPaidText.toDoubleOrNull() ?: 0.0)
                                    onCreateBill(
                                        selectedItem,
                                        customerName.trim(),
                                        customerPhone.trim(),
                                        qty,
                                        computedTotal,
                                        paid,
                                        isPaid
                                    )
                                }
                            }
                        },
                        enabled = !isMutating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_bill_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestDark,
                            contentColor = GoldCrown
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isMutating) "बिल सेव हो रहा है..." else "बिल सेव करें (Save Bill #${data.profile.nextBillNumber})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PendingBillsScreen(
    data: DashboardData,
    isMutating: Boolean,
    onMarkPaid: (Bill) -> Unit,
    onPartialPay: (Bill, Double) -> Unit,
    onCreateNewBill: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showAllBills by remember { mutableStateOf(false) }
    var partialBillTarget by remember { mutableStateOf<Bill?>(null) }
    var partialAmountText by remember { mutableStateOf("") }

    val displayedBills = if (showAllBills) {
        data.bills
    } else {
        data.bills.filter { it.statusEnum() == BillStatus.PENDING }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestDeep, ForestDark)))
    ) {
        SubScreenTopBar(
            title = "Pending Bills • बाकी भुगतान",
            subtitle = "बाकी राशि: ₹ ${BanarasRepository.formatQuantity(data.todaySales.totalPendingAmount)}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !showAllBills,
                    onClick = { showAllBills = false },
                    label = { Text("केवल बाकी (${data.todaySales.pendingCount})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldAmber,
                        selectedLabelColor = DarkGreenText
                    )
                )
                FilterChip(
                    selected = showAllBills,
                    onClick = { showAllBills = true },
                    label = { Text("सभी बिल (${data.bills.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldAmber,
                        selectedLabelColor = DarkGreenText
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onCreateNewBill,
                    modifier = Modifier.height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCrown, contentColor = DarkGreenText)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("नया बिल", fontWeight = FontWeight.Bold)
                }
            }

            if (displayedBills.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "No pending bills",
                            tint = PaidGreen,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "कोई बाकी भुगतान नहीं है!",
                            style = MaterialTheme.typography.titleMedium,
                            color = DarkGreenText
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayedBills, key = { it.id.ifBlank { it.billNumber.toString() } }) { bill ->
                        val isPending = bill.statusEnum() == BillStatus.PENDING
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamSurface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Bill #${bill.billNumber} • ${bill.customerName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGreenText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isPending) PendingAmber.copy(alpha = 0.16f) else PaidGreen.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = if (isPending) "Pending" else "Paid",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPending) PendingAmber else PaidGreen,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${bill.itemSummary} • ${bill.billDateKey} ${bill.timeLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SubtextOlive
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "कुल: ₹${BanarasRepository.formatQuantity(bill.totalAmount)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CharcoalText
                                    )
                                    Text(
                                        text = if (isPending) "बाकी: ₹${BanarasRepository.formatQuantity(bill.remainingAmount())}" else "जमा: ₹${BanarasRepository.formatQuantity(bill.paidAmount)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPending) DangerRed else PaidGreen
                                    )
                                }

                                if (isPending) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                partialBillTarget = bill
                                                partialAmountText = ""
                                            },
                                            enabled = !isMutating,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text("आंशिक भुगतान", fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = { onMarkPaid(bill) },
                                            enabled = !isMutating,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("mark_paid_button_${bill.billNumber}"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PaidGreen,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Mark Paid", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    partialBillTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { partialBillTarget = null },
            title = { Text("आंशिक भुगतान • Bill #${target.billNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("बाकी राशि: ₹${BanarasRepository.formatQuantity(target.remainingAmount())}")
                    OutlinedTextField(
                        value = partialAmountText,
                        onValueChange = { partialAmountText = it },
                        label = { Text("प्राप्त राशि (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = partialAmountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onPartialPay(target, amt)
                            partialBillTarget = null
                        }
                    }
                ) {
                    Text("जमा करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { partialBillTarget = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}
