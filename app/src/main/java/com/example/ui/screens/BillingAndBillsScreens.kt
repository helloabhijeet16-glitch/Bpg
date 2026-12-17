package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BanarasRepository
import com.example.data.Bill
import com.example.data.BillStatus
import com.example.data.StockCategory
import com.example.data.StockItem
import com.example.ui.DashboardData
import com.example.ui.components.MustardOilTexturedBackground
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

private enum class CounterPaymentMode {
    PAID,
    PARTIAL,
    PENDING
}

private enum class CounterProductSlot(
    val titleHindi: String,
    val badgeText: String,
    val imageRes: Int
) {
    POUCH_1L("पाउच (1L)", "1 Ltr", R.drawable.img_real_packet),
    HALF_LTR("आधा लीटर", "500 ml", R.drawable.img_real_packet),
    JAR("जार (Jar)", "5L / 5Kg", R.drawable.img_real_jar),
    PETI("पेटी (Peti)", "Carton", R.drawable.img_real_peti),
    LOOSE_LTR("खुलता (लीटर)", "ग्राहक डब्बा Ltr", R.drawable.img_real_oil),
    LOOSE_GRAM("खुलता (ग्राम)", "ग्राहक डब्बा Gm", R.drawable.img_real_oil),
    SARSO("सरसों बीज", "Raw Kg", R.drawable.img_real_sarso)
}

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
    initialIsPurchase: Boolean,
    isMutating: Boolean,
    onCreateBill: (
        stockItem: StockItem,
        customerName: String,
        customerPhone: String,
        quantity: Double,
        totalAmount: Double,
        paidAmount: Double,
        isPaid: Boolean,
        itemSummaryOverride: String
    ) -> Unit,
    onCreatePurchase: (
        stockItem: StockItem,
        supplierName: String,
        supplierPhone: String,
        quantity: Double,
        ratePerUnit: Double,
        totalAmount: Double,
        paidAmount: Double,
        isPaid: Boolean,
        itemSummaryOverride: String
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

    var isPurchaseMode by remember(initialIsPurchase) { mutableStateOf(initialIsPurchase) }
    var selectedSlot by remember(preselectedCategory) {
        mutableStateOf(
            when (preselectedCategory) {
                StockCategory.PACKET -> CounterProductSlot.POUCH_1L
                StockCategory.HALF_LTR -> CounterProductSlot.HALF_LTR
                StockCategory.JAR_5L, StockCategory.JAR_5KG -> CounterProductSlot.JAR
                StockCategory.PETI -> CounterProductSlot.PETI
                StockCategory.SARSO -> CounterProductSlot.SARSO
                StockCategory.OIL -> CounterProductSlot.LOOSE_LTR
            }
        )
    }
    var use5KgJar by remember(preselectedCategory) { mutableStateOf(preselectedCategory == StockCategory.JAR_5KG) }

    val mappedCategory = when (selectedSlot) {
        CounterProductSlot.POUCH_1L -> StockCategory.PACKET
        CounterProductSlot.HALF_LTR -> StockCategory.HALF_LTR
        CounterProductSlot.JAR -> if (use5KgJar) StockCategory.JAR_5KG else StockCategory.JAR_5L
        CounterProductSlot.PETI -> StockCategory.PETI
        CounterProductSlot.LOOSE_LTR, CounterProductSlot.LOOSE_GRAM -> StockCategory.OIL
        CounterProductSlot.SARSO -> StockCategory.SARSO
    }
    val selectedItem = items.firstOrNull { it.categoryEnum() == mappedCategory } ?: items.first()

    var partyName by remember { mutableStateOf("") }
    var partyPhone by remember { mutableStateOf("") }
    var quantityText by remember(selectedSlot) {
        mutableStateOf(
            when (selectedSlot) {
                CounterProductSlot.LOOSE_GRAM -> "500"
                CounterProductSlot.SARSO -> "50"
                else -> "1"
            }
        )
    }
    var customRateText by remember(mappedCategory, selectedSlot, isPurchaseMode) {
        val baseRate = when (selectedSlot) {
            // 1 Kg oil = 1/0.91 Ltr (~192/Kg when 1L = 175)
            CounterProductSlot.LOOSE_GRAM -> kotlin.math.round(selectedItem.ratePerUnit / 0.91)
            else -> selectedItem.ratePerUnit
        }
        val finalDefaultRate = if (isPurchaseMode) {
            kotlin.math.round(baseRate * 0.88).toLong().coerceAtLeast(1L)
        } else {
            kotlin.math.round(baseRate).toLong().coerceAtLeast(1L)
        }
        mutableStateOf(finalDefaultRate.toString())
    }
    var paymentMode by remember { mutableStateOf(CounterPaymentMode.PAID) }
    var partialPaidText by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val rawQty = quantityText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val rate = customRateText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: selectedItem.ratePerUnit
    val stockQuantityDelta = when (selectedSlot) {
        // 1 Ltr mustard oil ~ 910 grams; store Ltr equivalent in tank inventory
        CounterProductSlot.LOOSE_GRAM -> rawQty / 910.0
        else -> rawQty
    }
    val computedTotal = when (selectedSlot) {
        CounterProductSlot.LOOSE_GRAM -> kotlin.math.round((rawQty / 1000.0) * rate * 100.0) / 100.0
        else -> kotlin.math.round(rawQty * rate * 100.0) / 100.0
    }.coerceAtLeast(0.0)

    val unitDisplayLabel = when (selectedSlot) {
        CounterProductSlot.LOOSE_GRAM -> "ग्राम"
        CounterProductSlot.LOOSE_LTR -> "लीटर"
        CounterProductSlot.SARSO -> "Kg"
        else -> "पीस"
    }
    val rateLabel = when (selectedSlot) {
        CounterProductSlot.LOOSE_GRAM -> "दर (₹ / 1 Kg)"
        CounterProductSlot.LOOSE_LTR -> "दर (₹ / 1 Ltr)"
        else -> "दर (₹ / ${selectedItem.unit})"
    }
    val builtItemSummary = when (selectedSlot) {
        CounterProductSlot.POUCH_1L -> "${BanarasRepository.formatQuantity(rawQty)} × 1L पाउच"
        CounterProductSlot.HALF_LTR -> "${BanarasRepository.formatQuantity(rawQty)} × आधा लीटर (500ml)"
        CounterProductSlot.JAR -> "${BanarasRepository.formatQuantity(rawQty)} × ${if (use5KgJar) "5 Kg जार" else "5 Ltr जार"}"
        CounterProductSlot.PETI -> "${BanarasRepository.formatQuantity(rawQty)} पेटी (${(rawQty * data.profile.petiSize).toLong()} Pcs)"
        CounterProductSlot.LOOSE_LTR -> "${BanarasRepository.formatQuantity(rawQty)} Ltr खुलता तेल (डब्बा)"
        CounterProductSlot.LOOSE_GRAM -> "${BanarasRepository.formatQuantity(rawQty)} ग्राम खुलता तेल (डब्बा)"
        CounterProductSlot.SARSO -> "${BanarasRepository.formatQuantity(rawQty)} Kg सरसों"
    }

    val advancePaid = when (paymentMode) {
        CounterPaymentMode.PAID -> computedTotal
        CounterPaymentMode.PARTIAL -> (partialPaidText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, computedTotal)
        CounterPaymentMode.PENDING -> 0.0
    }
    val dueAmount = (computedTotal - advancePaid).coerceAtLeast(0.0)

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = if (isPurchaseMode) "खरीद काउंटर • Purchase Entry" else "Billing Counter • बिक्री बिल",
                subtitle = if (isPurchaseMode) "Purchase #${data.nextPurchaseNumber}" else "Bill #${data.profile.nextBillNumber}",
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
            // Sale vs Purchase Mode Toggle
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CreamWarm)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isPurchaseMode,
                        onClick = { isPurchaseMode = false },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = { Text("बिक्री (Sale Bill)", fontWeight = FontWeight.Bold) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_sale_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestDark,
                            selectedLabelColor = GoldCrown,
                            selectedLeadingIconColor = GoldCrown
                        )
                    )
                    FilterChip(
                        selected = isPurchaseMode,
                        onClick = { isPurchaseMode = true },
                        leadingIcon = {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = { Text("खरीद (Purchase)", fontWeight = FontWeight.Bold) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_purchase_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAmber,
                            selectedLabelColor = DarkGreenText,
                            selectedLeadingIconColor = DarkGreenText
                        )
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
                        text = "1. प्रोडक्ट चुनें (6 अलग-अलग विकल्प)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText
                    )

                    val primarySlots = listOf(
                        CounterProductSlot.POUCH_1L,
                        CounterProductSlot.HALF_LTR,
                        CounterProductSlot.JAR,
                        CounterProductSlot.PETI,
                        CounterProductSlot.LOOSE_LTR,
                        CounterProductSlot.LOOSE_GRAM
                    )
                    primarySlots.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { slot ->
                                val isSelected = selectedSlot == slot
                                val slotCat = when (slot) {
                                    CounterProductSlot.POUCH_1L -> StockCategory.PACKET
                                    CounterProductSlot.HALF_LTR -> StockCategory.HALF_LTR
                                    CounterProductSlot.JAR -> if (use5KgJar) StockCategory.JAR_5KG else StockCategory.JAR_5L
                                    CounterProductSlot.PETI -> StockCategory.PETI
                                    CounterProductSlot.LOOSE_LTR, CounterProductSlot.LOOSE_GRAM -> StockCategory.OIL
                                    CounterProductSlot.SARSO -> StockCategory.SARSO
                                }
                                val slotStock = items.firstOrNull { it.categoryEnum() == slotCat }
                                Surface(
                                    onClick = {
                                        selectedSlot = slot
                                        formError = null
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) GoldAmber.copy(alpha = 0.28f) else CreamWarm,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) ForestDark else GoldBorder.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("slot_card_${slot.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = slot.imageRes),
                                            contentDescription = slot.titleHindi,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CreamSurface)
                                                .padding(2.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = slot.titleHindi,
                                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                                fontWeight = FontWeight.Bold,
                                                color = DarkGreenText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = slot.badgeText,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = CharcoalText,
                                                maxLines = 1
                                            )
                                            if (slotStock != null) {
                                                Text(
                                                    text = "${BanarasRepository.formatQuantity(slotStock.quantity)} ${slotStock.unit}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = SubtextOlive,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 7th utility option: Sarso raw seed (handy for Mandi Purchases)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val sarsoItem = items.firstOrNull { it.categoryEnum() == StockCategory.SARSO }
                        FilterChip(
                            selected = selectedSlot == CounterProductSlot.SARSO,
                            onClick = {
                                selectedSlot = CounterProductSlot.SARSO
                                formError = null
                            },
                            label = {
                                Text(
                                    text = "सरसों बीज (Kg) • स्टॉक: ${BanarasRepository.formatQuantity(sarsoItem?.quantity ?: 0.0)} Kg",
                                    fontWeight = if (selectedSlot == CounterProductSlot.SARSO) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestDark,
                                selectedLabelColor = GoldCrown
                            )
                        )
                    }

                    if (selectedSlot == CounterProductSlot.JAR) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !use5KgJar,
                                onClick = { use5KgJar = false },
                                label = { Text("5 Ltr जार", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAmber,
                                    selectedLabelColor = DarkGreenText
                                )
                            )
                            FilterChip(
                                selected = use5KgJar,
                                onClick = { use5KgJar = true },
                                label = { Text("5 Kg जार", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAmber,
                                    selectedLabelColor = DarkGreenText
                                )
                            )
                        }
                    }

                    if (selectedSlot == CounterProductSlot.LOOSE_LTR || selectedSlot == CounterProductSlot.LOOSE_GRAM) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAmber.copy(alpha = 0.22f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "खुद का डब्बा • खुलता तेल भरें",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreenText
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = selectedSlot == CounterProductSlot.LOOSE_LTR,
                                        onClick = { selectedSlot = CounterProductSlot.LOOSE_LTR },
                                        label = { Text("लीटर के हिसाब से (Ltr)", fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ForestDark,
                                            selectedLabelColor = GoldCrown
                                        )
                                    )
                                    FilterChip(
                                        selected = selectedSlot == CounterProductSlot.LOOSE_GRAM,
                                        onClick = { selectedSlot = CounterProductSlot.LOOSE_GRAM },
                                        label = { Text("ग्राम के हिसाब से (Gram)", fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ForestDark,
                                            selectedLabelColor = GoldCrown
                                        )
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))

                    Text(
                        text = "2. मात्रा चुनें (मात्रा से दाम तुरंत बदलेगा)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText
                    )

                    // Preset quick quantity chips so tapping updates quantity + price immediately
                    val quickPresets: List<Pair<String, String>> = when (selectedSlot) {
                        CounterProductSlot.LOOSE_GRAM -> listOf(
                            "100g" to "100",
                            "200g" to "200",
                            "250g" to "250",
                            "500g" to "500",
                            "750g" to "750",
                            "1Kg" to "1000",
                            "2Kg" to "2000"
                        )
                        CounterProductSlot.LOOSE_LTR -> listOf(
                            "0.5 Ltr" to "0.5",
                            "1 Ltr" to "1",
                            "2 Ltr" to "2",
                            "5 Ltr" to "5",
                            "10 Ltr" to "10",
                            "15 Ltr" to "15"
                        )
                        CounterProductSlot.SARSO -> listOf(
                            "10 Kg" to "10",
                            "25 Kg" to "25",
                            "50 Kg" to "50",
                            "100 Kg" to "100",
                            "500 Kg" to "500"
                        )
                        else -> listOf(
                            "1" to "1",
                            "2" to "2",
                            "5" to "5",
                            "10" to "10",
                            "20" to "20",
                            "50" to "50"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickPresets.forEach { (chipLabel, chipVal) ->
                            val active = (rawQty == (chipVal.toDoubleOrNull() ?: -1.0))
                            FilterChip(
                                selected = active,
                                onClick = { quantityText = chipVal },
                                label = { Text(chipLabel, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestDark,
                                    selectedLabelColor = GoldCrown
                                )
                            )
                        }
                    }

                    val stepDelta = when (selectedSlot) {
                        CounterProductSlot.LOOSE_GRAM -> 50.0
                        CounterProductSlot.LOOSE_LTR -> 0.5
                        CounterProductSlot.SARSO -> 5.0
                        else -> 1.0
                    }
                    val minQty = when (selectedSlot) {
                        CounterProductSlot.LOOSE_GRAM -> 50.0
                        CounterProductSlot.LOOSE_LTR -> 0.5
                        else -> 1.0
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val next = (rawQty - stepDelta).coerceAtLeast(minQty)
                                quantityText = BanarasRepository.formatQuantity(next).replace(",", "")
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CreamWarm)
                                .testTag("qty_decrease_button")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease Quantity", tint = DarkGreenText)
                        }

                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { quantityText = it },
                            label = { Text("मात्रा ($unitDisplayLabel)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quantity_input")
                        )

                        IconButton(
                            onClick = {
                                val next = rawQty + stepDelta
                                quantityText = BanarasRepository.formatQuantity(next).replace(",", "")
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CreamWarm)
                                .testTag("qty_increase_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase Quantity", tint = DarkGreenText)
                        }

                        OutlinedTextField(
                            value = customRateText,
                            onValueChange = { customRateText = it },
                            label = { Text(rateLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Live auto-updated price highlight banner right beneath stepper
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ForestDark,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = builtItemSummary,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldCrown
                                )
                                Text(
                                    text = if (selectedSlot == CounterProductSlot.LOOSE_GRAM) {
                                        "टैंक स्टॉक: ${String.format(java.util.Locale.US, "%.2f", stockQuantityDelta)} Ltr"
                                    } else {
                                        "उपलब्ध स्टॉक: ${BanarasRepository.formatQuantity(selectedItem.quantity)} ${selectedItem.unit}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "लाइव दाम",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                                Text(
                                    text = "₹ ${BanarasRepository.formatQuantity(computedTotal)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldCrown
                                )
                            }
                        }
                    }

                    if (!isPurchaseMode && stockQuantityDelta > selectedItem.quantity) {
                        Text(
                            text = "चेतावनी: उपलब्ध स्टॉक (${BanarasRepository.formatQuantity(selectedItem.quantity)} ${selectedItem.unit}) से अधिक मात्रा दर्ज की गई है",
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isPurchaseMode) "3. व्यापारी / किसान विवरण (Supplier)" else "3. ग्राहक / दुकानदार विवरण (Customer)",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkGreenText
                    )

                    OutlinedTextField(
                        value = partyName,
                        onValueChange = {
                            partyName = it
                            formError = null
                        },
                        label = {
                            Text(if (isPurchaseMode) "व्यापारी / मंडी का नाम *" else "ग्राहक / दुकान का नाम *")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bill_customer_name_input")
                    )

                    OutlinedTextField(
                        value = partyPhone,
                        onValueChange = { partyPhone = it.take(15) },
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = paymentMode == CounterPaymentMode.PAID,
                            onClick = { paymentMode = CounterPaymentMode.PAID },
                            leadingIcon = {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("पूरा जमा (Paid)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PaidGreen,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = paymentMode == CounterPaymentMode.PARTIAL,
                            onClick = { paymentMode = CounterPaymentMode.PARTIAL },
                            leadingIcon = {
                                Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("थोड़ा जमा (Partial)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAmber,
                                selectedLabelColor = DarkGreenText,
                                selectedLeadingIconColor = DarkGreenText
                            )
                        )
                        FilterChip(
                            selected = paymentMode == CounterPaymentMode.PENDING,
                            onClick = { paymentMode = CounterPaymentMode.PENDING },
                            leadingIcon = {
                                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("पूरा बाकी (Pending)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PendingAmber,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }

                    if (paymentMode == CounterPaymentMode.PARTIAL) {
                        OutlinedTextField(
                            value = partialPaidText,
                            onValueChange = { partialPaidText = it },
                            label = { Text("अभी दिया गया पैसा (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "बाकी बचेगा: ₹ ${BanarasRepository.formatQuantity(dueAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DangerRed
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
                            text = if (isPurchaseMode) "कुल खरीद राशि" else "कुल बिल राशि",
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

                    if (paymentMode != CounterPaymentMode.PAID) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "जमा: ₹${BanarasRepository.formatQuantity(advancePaid)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PaidGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "बाकी: ₹${BanarasRepository.formatQuantity(dueAmount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DangerRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
                                partyName.trim().isEmpty() -> {
                                    formError = if (isPurchaseMode) "कृपया व्यापारी का नाम दर्ज करें" else "कृपया ग्राहक का नाम दर्ज करें"
                                }
                                rawQty <= 0.0 || stockQuantityDelta <= 0.0 -> {
                                    formError = "कृपया सही मात्रा दर्ज करें"
                                }
                                computedTotal <= 0.0 -> {
                                    formError = "राशि शून्य से अधिक होनी चाहिए"
                                }
                                else -> {
                                    val isFullyPaid = paymentMode == CounterPaymentMode.PAID || advancePaid >= computedTotal
                                    if (isPurchaseMode) {
                                        onCreatePurchase(
                                            selectedItem,
                                            partyName.trim(),
                                            partyPhone.trim(),
                                            stockQuantityDelta,
                                            rate,
                                            computedTotal,
                                            advancePaid,
                                            isFullyPaid,
                                            builtItemSummary
                                        )
                                    } else {
                                        onCreateBill(
                                            selectedItem,
                                            partyName.trim(),
                                            partyPhone.trim(),
                                            stockQuantityDelta,
                                            computedTotal,
                                            advancePaid,
                                            isFullyPaid,
                                            builtItemSummary
                                        )
                                    }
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
                        Icon(
                            imageVector = if (isPurchaseMode) Icons.Default.ShoppingBag else Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isMutating -> "सेव हो रहा है..."
                                isPurchaseMode -> "खरीद सेव करें (Purchase #${data.nextPurchaseNumber})"
                                else -> "बिल सेव करें (Bill #${data.profile.nextBillNumber})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
    onPartialPay: (Bill, Double, String) -> Unit,
    onCreateNewBill: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showAllBills by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var partialBillTarget by remember { mutableStateOf<Bill?>(null) }
    var partialAmountText by remember { mutableStateOf("") }
    var selectedPayMode by remember { mutableStateOf("Cash") }

    val baseList = if (showAllBills) {
        data.bills
    } else {
        data.bills.filter { it.statusEnum() == BillStatus.PENDING }
    }
    val displayedBills = remember(baseList, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) baseList
        else baseList.filter {
            it.customerName.contains(q, ignoreCase = true) ||
                it.billNumber.toString().contains(q) ||
                it.itemSummary.contains(q, ignoreCase = true)
        }
    }

    val pendingTotalBilled = remember(data.bills) {
        data.bills.filter { it.statusEnum() == BillStatus.PENDING }.sumOf { it.totalAmount }
    }
    val pendingTotalPaidSoFar = remember(data.bills) {
        data.bills.filter { it.statusEnum() == BillStatus.PENDING }.sumOf { it.paidAmount }
    }

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = "Pending Bills • बाकी भुगतान",
                subtitle = "कुल बाकी: ₹ ${BanarasRepository.formatQuantity(data.todaySales.totalPendingAmount)}",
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
            // Pending summary banner
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CreamWarm),
                modifier = Modifier.border(1.dp, GoldBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("उधारी बिल", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                        Text(
                            text = "₹${BanarasRepository.formatQuantity(pendingTotalBilled)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )
                    }
                    Column {
                        Text("मिला पैसा", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                        Text(
                            text = "₹${BanarasRepository.formatQuantity(pendingTotalPaidSoFar)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PaidGreen
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("कुल बाकी", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                        Text(
                            text = "₹${BanarasRepository.formatQuantity(data.todaySales.totalPendingAmount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DangerRed
                        )
                    }
                }
            }

            // Search bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CreamSurface
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("दुकानदार का नाम या बिल नंबर खोजें...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search bills") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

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
                            text = if (searchQuery.isNotBlank()) "कोई मिलता हुआ बिल नहीं मिला" else "कोई बाकी भुगतान नहीं है!",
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
                        val progress = if (bill.totalAmount > 0.0) {
                            (bill.paidAmount / bill.totalAmount).toFloat().coerceIn(0f, 1f)
                        } else 0f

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
                                            text = if (isPending) "बाकी (Pending)" else "पूरा (Paid)",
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

                                // 3-column breakdown: Total / Paid / Remaining
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CreamWarm)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("कुल बिल", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                                        Text(
                                            text = "₹${BanarasRepository.formatQuantity(bill.totalAmount)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CharcoalText
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("दिया गया", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                                        Text(
                                            text = "₹${BanarasRepository.formatQuantity(bill.paidAmount)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = PaidGreen
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("बाकी", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                                        Text(
                                            text = "₹${BanarasRepository.formatQuantity(bill.remainingAmount())}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPending) DangerRed else PaidGreen
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = PaidGreen,
                                    trackColor = GoldBorder.copy(alpha = 0.25f)
                                )

                                if (isPending) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                partialBillTarget = bill
                                                partialAmountText = ""
                                                selectedPayMode = "Cash"
                                            },
                                            enabled = !isMutating,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("partial_pay_button_${bill.billNumber}")
                                        ) {
                                            Text("पैसे जमा करें", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                                            Text("पूरा जमा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
    }

    partialBillTarget?.let { target ->
        val remaining = target.remainingAmount()
        val typedAmount = partialAmountText.toDoubleOrNull() ?: 0.0
        val validAmount = typedAmount.coerceIn(0.0, remaining)
        val newRemaining = (remaining - validAmount).coerceAtLeast(0.0)
        val quickAmounts = listOf(200.0, 500.0, 1000.0)
        val halfRemaining = kotlin.math.round(remaining / 2.0).coerceAtLeast(1.0)

        AlertDialog(
            onDismissRequest = { partialBillTarget = null },
            title = {
                Text("पैसे जमा करें • Bill #${target.billNumber}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = target.customerName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText
                    )
                    Text(
                        text = "कुल: ₹${BanarasRepository.formatQuantity(target.totalAmount)} • जमा: ₹${BanarasRepository.formatQuantity(target.paidAmount)} • बाकी: ₹${BanarasRepository.formatQuantity(remaining)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalText
                    )

                    // Quick amount presets
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickAmounts.filter { it <= remaining }.forEach { preset ->
                            FilterChip(
                                selected = typedAmount == preset,
                                onClick = { partialAmountText = preset.toLong().toString() },
                                label = { Text("+₹${preset.toLong()}") }
                            )
                        }
                        if (remaining > 10.0) {
                            FilterChip(
                                selected = typedAmount == halfRemaining,
                                onClick = { partialAmountText = halfRemaining.toLong().toString() },
                                label = { Text("50% (₹${halfRemaining.toLong()})") }
                            )
                        }
                        FilterChip(
                            selected = typedAmount == remaining,
                            onClick = { partialAmountText = remaining.toLong().toString() },
                            label = { Text("पूरा ₹${remaining.toLong()}") }
                        )
                    }

                    OutlinedTextField(
                        value = partialAmountText,
                        onValueChange = { partialAmountText = it },
                        label = { Text("दुकानदार ने दिया (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Payment Mode
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Cash", "UPI", "Bank").forEach { mode ->
                            FilterChip(
                                selected = selectedPayMode == mode,
                                onClick = { selectedPayMode = mode },
                                label = { Text(mode) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAmber,
                                    selectedLabelColor = DarkGreenText
                                )
                            )
                        }
                    }

                    if (validAmount > 0.0) {
                        Text(
                            text = if (newRemaining <= 0.01) {
                                "नया बाकी: ₹0 (बिल पूरा चुकता हो जाएगा)"
                            } else {
                                "नया बाकी बचेगा: ₹${BanarasRepository.formatQuantity(newRemaining)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (newRemaining <= 0.01) PaidGreen else DangerRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (validAmount > 0.0) {
                            onPartialPay(target, validAmount, selectedPayMode)
                            partialBillTarget = null
                        }
                    },
                    enabled = validAmount > 0.0 && !isMutating,
                    colors = ButtonDefaults.buttonColors(containerColor = PaidGreen, contentColor = Color.White)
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
