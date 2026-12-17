package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BanarasRepository
import com.example.data.BillStatus
import com.example.data.Purchase
import com.example.data.StockCategory
import com.example.data.StockItem
import com.example.ui.DashboardData
import com.example.ui.components.ActivityRow
import com.example.ui.components.MustardOilTexturedBackground
import com.example.ui.components.RisingSalesBarChart
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.PaidGreen
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.ScreenBgOrange
import com.example.ui.theme.ScreenBgSoftRed
import com.example.ui.theme.ScreenBgYellow
import com.example.ui.theme.SubtextOlive

@Composable
fun StockManagementScreen(
    data: DashboardData,
    initialCategory: StockCategory?,
    isMutating: Boolean,
    onAdjustStock: (StockItem, Double, Double?) -> Unit,
    onPackPeti: (packetItem: StockItem, petiItem: StockItem, petiCount: Long, petiSize: Long) -> Unit,
    onOpenPurchaseEntry: (StockCategory) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedFilter by remember(initialCategory) { mutableStateOf(initialCategory) }
    var editingItem by remember { mutableStateOf<StockItem?>(null) }
    var adjustModeIsAdd by remember { mutableStateOf(true) }
    var adjustQtyText by remember { mutableStateOf("") }
    var editRateText by remember { mutableStateOf("") }
    var showPackPetiDialog by remember { mutableStateOf(false) }
    var packPetiCountText by remember { mutableStateOf("1") }

    val items = data.stockItems
    val packetItem = items.firstOrNull { it.categoryEnum() == StockCategory.PACKET }
    val petiItem = items.firstOrNull { it.categoryEnum() == StockCategory.PETI }
    val filteredItems = if (selectedFilter == null) {
        items
    } else {
        items.filter { it.categoryEnum() == selectedFilter }
    }

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = selectedFilter?.let { "${it.titleEnglish} • ${it.titleHindi}" } ?: "Stock Summary • कुल स्टॉक",
                subtitle = "लाइव इन्वेंटरी, पैकिंग व खरीद प्रबंधन",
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
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("सभी (All)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldAmber,
                        selectedLabelColor = DarkGreenText
                    )
                )
                StockCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedFilter == cat,
                        onClick = { selectedFilter = cat },
                        label = { Text(cat.titleHindi) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAmber,
                            selectedLabelColor = DarkGreenText
                        )
                    )
                }
            }

            // Quick action row for Purchase Entry & Pack Peti
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onOpenPurchaseEntry(selectedFilter ?: StockCategory.SARSO) },
                    enabled = !isMutating,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("stock_open_purchase_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCrown, contentColor = DarkGreenText)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("खरीद दर्ज करें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                if (packetItem != null && petiItem != null) {
                    Button(
                        onClick = {
                            packPetiCountText = "1"
                            showPackPetiDialog = true
                        },
                        enabled = !isMutating,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pack_peti_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CreamWarm, contentColor = DarkGreenText)
                    ) {
                        Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("पैकेट से पेटी बनाएं", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredItems, key = { it.id.ifBlank { it.category } }) { item ->
                    val cat = item.categoryEnum()
                    val imgRes = when (cat) {
                        StockCategory.SARSO -> R.drawable.img_real_sarso
                        StockCategory.OIL -> R.drawable.img_real_oil
                        StockCategory.PACKET -> R.drawable.img_real_packet
                        StockCategory.HALF_LTR -> R.drawable.img_real_packet
                        StockCategory.JAR_5L -> R.drawable.img_real_jar
                        StockCategory.JAR_5KG -> R.drawable.img_real_jar
                        StockCategory.PETI -> R.drawable.img_real_peti
                    }
                    val totalValue = item.quantity * item.ratePerUnit

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = imgRes),
                                    contentDescription = item.titleEnglish,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(width = 64.dp, height = 64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CreamWarm)
                                        .padding(2.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.titleEnglish} (${item.titleHindi})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGreenText
                                    )
                                    Text(
                                        text = "दर: ₹${BanarasRepository.formatQuantity(item.ratePerUnit)} / ${item.unit} • मूल्य: ₹${BanarasRepository.formatQuantity(totalValue)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SubtextOlive
                                    )
                                    if (cat == StockCategory.PETI) {
                                        Text(
                                            text = "1 पेटी = ${data.profile.petiSize} पैकेट",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DarkGreenText
                                        )
                                    }
                                }
                                Text(
                                    text = "${BanarasRepository.formatQuantity(item.quantity)} ${item.unit}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreenText
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        editingItem = item
                                        adjustModeIsAdd = true
                                        adjustQtyText = ""
                                        editRateText = item.ratePerUnit.toLong().toString()
                                    },
                                    enabled = !isMutating,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_stock_${cat.docId}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PaidGreen,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("स्टॉक जोड़ें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        editingItem = item
                                        adjustModeIsAdd = false
                                        adjustQtyText = ""
                                        editRateText = item.ratePerUnit.toLong().toString()
                                    },
                                    enabled = !isMutating,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("घटाएं / दर", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }

    editingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = {
                Text(
                    text = if (adjustModeIsAdd) "स्टॉक जोड़ें • ${item.titleHindi}" else "स्टॉक घटाएं / दर बदलें • ${item.titleHindi}"
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("वर्तमान स्टॉक: ${BanarasRepository.formatQuantity(item.quantity)} ${item.unit}")
                    OutlinedTextField(
                        value = adjustQtyText,
                        onValueChange = { adjustQtyText = it },
                        label = {
                            Text(if (adjustModeIsAdd) "जोड़ने की मात्रा (${item.unit})" else "घटाने की मात्रा (${item.unit}, खाली छोड़ें यदि केवल दर बदलनी है)")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editRateText,
                        onValueChange = { editRateText = it },
                        label = { Text("प्रति ${item.unit} दर (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qtyInput = adjustQtyText.toDoubleOrNull() ?: 0.0
                        val delta = if (adjustModeIsAdd) qtyInput else -qtyInput
                        val newRate = editRateText.toDoubleOrNull()
                        if (delta != 0.0 || (newRate != null && newRate != item.ratePerUnit)) {
                            onAdjustStock(item, delta, newRate)
                        }
                        editingItem = null
                    }
                ) {
                    Text("अपडेट करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    if (showPackPetiDialog && packetItem != null && petiItem != null) {
        val petiCount = packPetiCountText.toLongOrNull() ?: 0L
        val neededPackets = petiCount * data.profile.petiSize
        val hasEnoughPackets = petiCount > 0L && packetItem.quantity >= neededPackets.toDouble()

        AlertDialog(
            onDismissRequest = { showPackPetiDialog = false },
            title = { Text("पैकेट से पेटी बनाएं") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("उपलब्ध पैकेट: ${BanarasRepository.formatQuantity(packetItem.quantity)} Pcs")
                    Text("1 पेटी = ${data.profile.petiSize} पैकेट")
                    OutlinedTextField(
                        value = packPetiCountText,
                        onValueChange = { packPetiCountText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("कितनी पेटी बनानी है?") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    if (petiCount > 0L) {
                        Text(
                            text = if (hasEnoughPackets) {
                                "खर्च होंगे: $neededPackets पैकेट • बनेंगी: $petiCount पेटी"
                            } else {
                                "पर्याप्त पैकेट नहीं हैं (चाहिए: $neededPackets)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasEnoughPackets) PaidGreen else DangerRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (hasEnoughPackets) {
                            onPackPeti(packetItem, petiItem, petiCount, data.profile.petiSize)
                            showPackPetiDialog = false
                        }
                    },
                    enabled = hasEnoughPackets && !isMutating
                ) {
                    Text("पेटी पैक करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPackPetiDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

@Composable
fun ReportsScreen(
    data: DashboardData,
    isMutating: Boolean,
    onMarkPurchasePaid: (Purchase) -> Unit,
    onOpenPurchaseEntry: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val totalRevenue = data.bills.sumOf { it.totalAmount }
    val totalCollected = data.bills.sumOf { it.paidAmount }
    val totalPending = data.bills.sumOf { it.remainingAmount() }

    val totalPurchaseValue = data.purchases.sumOf { it.totalAmount }
    val totalPurchasePaid = data.purchases.sumOf { it.paidAmount }
    val totalPurchaseDue = data.purchases.sumOf { it.remainingAmount() }

    val totalInventoryValue = data.stockItems.sumOf { it.quantity * it.ratePerUnit }

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = "Sales & Purchase Reports • रिपोर्ट",
                subtitle = data.profile.companyName,
                onBack = onBack
            )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("खरीद व बिक्री रिपोर्ट (Sales & Purchases)", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                    RisingSalesBarChart(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )
                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))
                    ReportStatRow("आज के बिक्री बिल", "${data.todaySales.totalBills}")
                    ReportStatRow("कुल बिक्री (Sales)", "₹ ${BanarasRepository.formatQuantity(totalRevenue)}")
                    ReportStatRow("कुल प्राप्त भुगतान", "₹ ${BanarasRepository.formatQuantity(totalCollected)}", PaidGreen)
                    ReportStatRow("कुल बिक्री बकाया", "₹ ${BanarasRepository.formatQuantity(totalPending)}", PendingAmber)
                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))
                    ReportStatRow("कुल खरीद (Purchases)", "₹ ${BanarasRepository.formatQuantity(totalPurchaseValue)}")
                    ReportStatRow("खरीद भुगतान जमा", "₹ ${BanarasRepository.formatQuantity(totalPurchasePaid)}", PaidGreen)
                    ReportStatRow("खरीद बाकी देनदारी", "₹ ${BanarasRepository.formatQuantity(totalPurchaseDue)}", DangerRed)
                }
            }

            // Recent Purchases list + quick entry button
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("खरीद खाता (Purchase Ledger)", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                        Button(
                            onClick = onOpenPurchaseEntry,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestDark, contentColor = GoldCrown)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("नई खरीद", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (data.purchases.isEmpty()) {
                        Text(
                            text = "अभी कोई खरीद दर्ज नहीं है। ऊपर 'नई खरीद' दबाकर सरसों, तेल या पैकेट खरीद जोड़ें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = SubtextOlive
                        )
                    } else {
                        data.purchases.take(15).forEachIndexed { idx, purchase ->
                            val isPending = purchase.statusEnum() == BillStatus.PENDING
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${purchase.purchaseNumber} • ${purchase.supplierName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DarkGreenText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "₹${BanarasRepository.formatQuantity(purchase.totalAmount)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CharcoalText
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${purchase.itemSummary} • ${purchase.purchaseDateKey}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SubtextOlive
                                    )
                                    if (isPending) {
                                        Text(
                                            text = "बाकी: ₹${BanarasRepository.formatQuantity(purchase.remainingAmount())}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DangerRed
                                        )
                                    } else {
                                        Text(
                                            text = "Paid",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = PaidGreen
                                        )
                                    }
                                }
                                if (isPending) {
                                    Button(
                                        onClick = { onMarkPurchasePaid(purchase) },
                                        enabled = !isMutating,
                                        modifier = Modifier.height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PaidGreen, contentColor = Color.White)
                                    ) {
                                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("खरीद भुगतान पूरा करें", fontSize = 12.sp)
                                    }
                                }
                                if (idx < data.purchases.take(15).lastIndex) {
                                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.35f))
                                }
                            }
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamWarm)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("स्टॉक मूल्यांकन (Inventory Valuation)", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
                    Text(
                        text = "₹ ${BanarasRepository.formatQuantity(totalInventoryValue)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText
                    )
                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))
                    data.stockItems.forEach { item ->
                        ReportStatRow(
                            label = "${item.titleHindi} (${BanarasRepository.formatQuantity(item.quantity)} ${item.unit})",
                            value = "₹ ${BanarasRepository.formatQuantity(item.quantity * item.ratePerUnit)}"
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "कच्ची घानी उत्पादन व फ़िल्ट्रेशन प्रक्रिया",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkGreenText
                    )
                    Image(
                        painter = painterResource(id = R.drawable.img_oil_process),
                        contentDescription = "Banaras Pure Gold Triple Expelling and Double Filtration Process",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(960f / 904f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun ReportStatRow(label: String, value: String, valueColor: Color = DarkGreenText) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CharcoalText)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun AccountsScreen(
    data: DashboardData,
    userEmail: String?,
    onOpenPendingBills: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val customerSummaries = remember(data.bills) {
        data.bills.groupBy { it.customerName.ifBlank { "Walk-in Customer" } }
            .map { (customer, customerBills) ->
                Triple(
                    customer,
                    customerBills.sumOf { it.totalAmount },
                    customerBills.sumOf { it.remainingAmount() }
                )
            }
            .sortedByDescending { it.third }
    }

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = "Accounts & Khata • खाता बही",
                subtitle = userEmail ?: data.profile.companyName,
                onBack = onBack
            )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamWarm)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Account Owner",
                            tint = DarkGreenText,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(data.profile.companyName, style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
                            Text(userEmail ?: "Google Cloud Synced", style = MaterialTheme.typography.bodySmall, color = SubtextOlive)
                        }
                        Button(
                            onClick = onOpenPendingBills,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestDark, contentColor = GoldCrown)
                        ) {
                            Text("बकाया देखें")
                        }
                    }
                }
            }

            items(customerSummaries, key = { it.first }) { (customer, totalBilled, pendingDue) ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(customer, style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
                            Text(
                                text = "कुल बिल: ₹${BanarasRepository.formatQuantity(totalBilled)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SubtextOlive
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (pendingDue > 0) DangerRed.copy(alpha = 0.14f) else PaidGreen.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (pendingDue > 0) "बाकी ₹${BanarasRepository.formatQuantity(pendingDue)}" else "Clear",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (pendingDue > 0) DangerRed else PaidGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun SettingsScreen(
    data: DashboardData,
    userEmail: String?,
    isMutating: Boolean,
    onSaveSettings: (String, String, Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var companyName by remember(data.profile.companyName) { mutableStateOf(data.profile.companyName) }
    var location by remember(data.profile.location) { mutableStateOf(data.profile.location) }
    var petiSizeText by remember(data.profile.petiSize) { mutableStateOf(data.profile.petiSize.toString()) }

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = "Settings • सेटिंग्स",
                subtitle = "कंपनी व पैकेजिंग सेटिंग्स",
                onBack = onBack
            )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("कंपनी विवरण (Company Info)", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it.take(80) },
                        label = { Text("कंपनी / फर्म का नाम") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it.take(100) },
                        label = { Text("शहर व राज्य") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = petiSizeText,
                        onValueChange = { petiSizeText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("1 पेटी में पैकेट संख्या (Pcs/Peti)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val peti = (petiSizeText.toLongOrNull() ?: 10L).coerceIn(1L, 100L)
                            if (companyName.isNotBlank() && location.isNotBlank()) {
                                onSaveSettings(companyName.trim(), location.trim(), peti)
                            }
                        },
                        enabled = !isMutating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_settings_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestDark, contentColor = GoldCrown)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("सेटिंग्स सेव करें", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamWarm)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cloud Sync Account", style = MaterialTheme.typography.titleSmall, color = DarkGreenText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = userEmail ?: "Google Account Connected",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalText
                    )
                }
            }
        }
        }
    }
}

@Composable
fun AllActivityScreen(
    data: DashboardData,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = "Recent Activity • सभी गतिविधियां",
                subtitle = "${data.activities.size} प्रविष्टियां",
                onBack = onBack
            )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(data.activities, key = { it.id.ifBlank { "${it.title}_${it.timeLabel}" } }) { act ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface)
                ) {
                    Box(modifier = Modifier.padding(12.dp)) {
                        ActivityRow(item = act)
                    }
                }
            }
        }
        }
    }
}
