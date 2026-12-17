package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.PaidGreen
import com.example.ui.theme.SubtextOlive

@Composable
fun FactoryMillScreen(
    data: DashboardData,
    isMutating: Boolean,
    onRecordMillBatch: (
        batchNumber: Long,
        sarsoItem: StockItem,
        oilItem: StockItem,
        sarsoUsedKg: Double,
        oilProducedLtr: Double,
        khaliProducedKg: Double,
        notes: String
    ) -> Unit,
    onQuickFillSarsoStock: (sarsoItem: StockItem, addKg: Double) -> Unit,
    onOpenPurchaseSarso: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val sarsoItem = data.stockItems.firstOrNull { it.categoryEnum() == StockCategory.SARSO }
        ?: StockItem(
            id = StockCategory.SARSO.docId,
            category = StockCategory.SARSO.name,
            titleHindi = StockCategory.SARSO.titleHindi,
            titleEnglish = StockCategory.SARSO.titleEnglish,
            unit = StockCategory.SARSO.defaultUnit,
            quantity = StockCategory.SARSO.defaultQty,
            ratePerUnit = StockCategory.SARSO.defaultRate
        )
    val oilItem = data.stockItems.firstOrNull { it.categoryEnum() == StockCategory.OIL }
        ?: StockItem(
            id = StockCategory.OIL.docId,
            category = StockCategory.OIL.name,
            titleHindi = StockCategory.OIL.titleHindi,
            titleEnglish = StockCategory.OIL.titleEnglish,
            unit = StockCategory.OIL.defaultUnit,
            quantity = StockCategory.OIL.defaultQty,
            ratePerUnit = StockCategory.OIL.defaultRate
        )

    var showBatchDialog by remember { mutableStateOf(false) }
    var showFillStockDialog by remember { mutableStateOf(false) }

    var sarsoUsedText by remember { mutableStateOf("100") }
    var oilProducedText by remember { mutableStateOf("35") }
    var khaliProducedText by remember { mutableStateOf("64") }
    var batchNoteText by remember { mutableStateOf("") }
    var addSarsoQtyText by remember { mutableStateOf("500") }

    val totalSarsoCrushed = remember(data.millBatches) {
        data.millBatches.sumOf { it.sarsoUsedKg }
    }
    val totalOilExtracted = remember(data.millBatches) {
        data.millBatches.sumOf { it.oilProducedLtr }
    }
    val totalKhaliProduced = remember(data.millBatches) {
        data.millBatches.sumOf { it.khaliProducedKg }
    }

    MustardOilTexturedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                title = "फैक्ट्री उत्पादन व खली खाता",
                subtitle = "सरसों खपत • पिराई • तेल • खली स्टॉक",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 780.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Process Visual Banner
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamSurface),
                        modifier = Modifier.border(1.dp, GoldBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_oil_process),
                                contentDescription = "Kachi Ghani Mustard Oil Extraction Plant",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(960f / 904f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        sarsoUsedText = "100"
                                        oilProducedText = "35"
                                        khaliProducedText = "64"
                                        batchNoteText = ""
                                        showBatchDialog = true
                                    },
                                    enabled = !isMutating,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("open_mill_batch_dialog_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ForestDark,
                                        contentColor = GoldCrown
                                    )
                                ) {
                                    Icon(Icons.Default.Factory, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("पिराई दर्ज करें", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        addSarsoQtyText = "500"
                                        showFillStockDialog = true
                                    },
                                    enabled = !isMutating,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("factory_fill_stock_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("सरसों स्टॉक भरें", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Live Factory Stock & Cumulative Yield Totals
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamWarm),
                        modifier = Modifier.border(1.2.dp, GoldBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "फैक्ट्री स्टॉक व पिराई सारांश",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreenText
                                )
                                TextButton(onClick = onOpenPurchaseSarso) {
                                    Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("मंडी खरीद", fontSize = 12.sp)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FactoryMetricBox(
                                    title = "उपलब्ध सरसों",
                                    value = "${BanarasRepository.formatQuantity(sarsoItem.quantity)} Kg",
                                    valueColor = DarkGreenText,
                                    modifier = Modifier.weight(1f)
                                )
                                FactoryMetricBox(
                                    title = "उपलब्ध तेल",
                                    value = "${BanarasRepository.formatQuantity(oilItem.quantity)} Ltr",
                                    valueColor = PaidGreen,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(color = GoldBorder.copy(alpha = 0.5f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FactoryMetricBox(
                                    title = "सरसों खपत",
                                    value = "${BanarasRepository.formatQuantity(totalSarsoCrushed)} Kg",
                                    valueColor = CharcoalText,
                                    modifier = Modifier.weight(1f)
                                )
                                FactoryMetricBox(
                                    title = "तेल निकला",
                                    value = "${BanarasRepository.formatQuantity(totalOilExtracted)} Ltr",
                                    valueColor = PaidGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                FactoryMetricBox(
                                    title = "खली निकली",
                                    value = "${BanarasRepository.formatQuantity(totalKhaliProduced)} Kg",
                                    valueColor = DarkGreenText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Batch History Header
                item {
                    Text(
                        text = "पिराई व खली लॉग (${data.millBatches.size} बैच)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                if (data.millBatches.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CreamSurface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OilBarrel,
                                    contentDescription = "No milling batches yet",
                                    tint = PaidGreen,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "अभी कोई पिराई बैच दर्ज नहीं है",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DarkGreenText
                                )
                                Text(
                                    text = "ऊपर 'पिराई दर्ज करें' दबाकर सरसों खपत, तेल और खली का हिसाब सेव करें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SubtextOlive
                                )
                            }
                        }
                    }
                } else {
                    items(data.millBatches, key = { it.id.ifBlank { it.batchNumber.toString() } }) { batch ->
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
                                        text = "बैच #${batch.batchNumber}" + (batch.notes?.let { " • $it" } ?: ""),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGreenText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PaidGreen.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = String.format(java.util.Locale.US, "%.1f%% तेल", batch.oilRecoveryPercent()),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PaidGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${batch.batchDateKey} • ${batch.timeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SubtextOlive
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CreamWarm)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("सरसों खपत", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                                        Text(
                                            text = "${BanarasRepository.formatQuantity(batch.sarsoUsedKg)} Kg",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DangerRed
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("तेल निकला", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                                        Text(
                                            text = "${BanarasRepository.formatQuantity(batch.oilProducedLtr)} Ltr",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = PaidGreen
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("खली निकली", style = MaterialTheme.typography.labelSmall, color = SubtextOlive)
                                        Text(
                                            text = "${BanarasRepository.formatQuantity(batch.khaliProducedKg)} Kg",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkGreenText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBatchDialog) {
        val sarsoUsed = sarsoUsedText.toDoubleOrNull() ?: 0.0
        val oilOut = oilProducedText.toDoubleOrNull() ?: 0.0
        val khaliOut = khaliProducedText.toDoubleOrNull() ?: 0.0
        val validSarso = sarsoUsed > 0.0 && sarsoUsed <= sarsoItem.quantity

        AlertDialog(
            onDismissRequest = { showBatchDialog = false },
            title = { Text("नई पिराई दर्ज करें • बैच #${data.nextBatchNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "उपलब्ध सरसों स्टॉक: ${BanarasRepository.formatQuantity(sarsoItem.quantity)} Kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (sarsoUsed > sarsoItem.quantity) DangerRed else SubtextOlive
                    )
                    OutlinedTextField(
                        value = sarsoUsedText,
                        onValueChange = { input ->
                            sarsoUsedText = input
                            val s = input.toDoubleOrNull()
                            if (s != null && s > 0.0) {
                                oilProducedText = (kotlin.math.round(s * 0.35)).toLong().toString()
                                khaliProducedText = (kotlin.math.round(s * 0.64)).toLong().toString()
                            }
                        },
                        label = { Text("सरसों खपत / पिराया (Kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = oilProducedText,
                        onValueChange = { oilProducedText = it },
                        label = { Text("शुद्ध तेल निकला (Ltr)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = khaliProducedText,
                        onValueChange = { khaliProducedText = it },
                        label = { Text("खली निकली (Kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = batchNoteText,
                        onValueChange = { batchNoteText = it.take(100) },
                        label = { Text("नोट / शिफ्ट (वैकल्पिक)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (validSarso) {
                            onRecordMillBatch(
                                data.nextBatchNumber,
                                sarsoItem,
                                oilItem,
                                sarsoUsed,
                                oilOut.coerceAtLeast(0.0),
                                khaliOut.coerceAtLeast(0.0),
                                batchNoteText.trim()
                            )
                            showBatchDialog = false
                        }
                    },
                    enabled = validSarso && !isMutating,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestDark, contentColor = GoldCrown)
                ) {
                    Text("सेव करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBatchDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    if (showFillStockDialog) {
        val addKg = addSarsoQtyText.toDoubleOrNull() ?: 0.0
        AlertDialog(
            onDismissRequest = { showFillStockDialog = false },
            title = { Text("फैक्ट्री सरसों स्टॉक भरें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("वर्तमान सरसों स्टॉक: ${BanarasRepository.formatQuantity(sarsoItem.quantity)} Kg")
                    OutlinedTextField(
                        value = addSarsoQtyText,
                        onValueChange = { addSarsoQtyText = it },
                        label = { Text("जोड़ने वाली सरसों (Kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (addKg > 0.0) {
                            onQuickFillSarsoStock(sarsoItem, addKg)
                            showFillStockDialog = false
                        }
                    },
                    enabled = addKg > 0.0 && !isMutating,
                    colors = ButtonDefaults.buttonColors(containerColor = PaidGreen, contentColor = Color.White)
                ) {
                    Text("स्टॉक जोड़ें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFillStockDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

@Composable
private fun FactoryMetricBox(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CreamSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorder.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = SubtextOlive
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}
