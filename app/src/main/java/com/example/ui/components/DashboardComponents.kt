package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActivityLog
import com.example.data.ActivityType
import com.example.data.BanarasRepository
import com.example.data.CompanyProfile
import com.example.data.StockCategory
import com.example.data.StockItem
import com.example.ui.AppDestination
import com.example.ui.TodaySalesSummary
import com.example.ui.theme.BillingCardBottom
import com.example.ui.theme.BillingCardTop
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartGold
import com.example.ui.theme.ChartGreen
import com.example.ui.theme.ChartOrange
import com.example.ui.theme.ChartRed
import com.example.ui.theme.ChartViolet
import com.example.ui.theme.CreamHeader
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.ForestBright
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestMid
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.JarCardBottom
import com.example.ui.theme.JarCardTop
import com.example.ui.theme.MintCream
import com.example.ui.theme.OilCardBottom
import com.example.ui.theme.OilCardTop
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PacketCardBottom
import com.example.ui.theme.PacketCardTop
import com.example.ui.theme.PaidGreen
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingCardBottom
import com.example.ui.theme.PendingCardTop
import com.example.ui.theme.SarsoCardBottom
import com.example.ui.theme.SarsoCardTop
import com.example.ui.theme.SubtextOlive

@Composable
fun HeroBannerSection(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1376f / 768f)
            .background(ForestDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner),
            contentDescription = "Banaras Pure Gold Mustard Oil Company Hero Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ForestDark.copy(alpha = 0.85f))
                    )
                )
        )
    }
}

@Composable
fun CompanyInfoStrip(
    profile: CompanyProfile,
    todayDate: String,
    onEditCompany: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, GoldBorder.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
            .clickable(onClick = onEditCompany)
            .testTag("company_info_strip"),
        color = CreamHeader
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_store_icon),
                contentDescription = "Banaras Pure Gold Brand Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, GoldBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1.25f)) {
                Text(
                    text = profile.companyName,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.Bold,
                    color = DarkGreenText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = profile.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = SubtextOlive,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .width(1.dp)
                    .height(30.dp)
                    .background(GoldBorder.copy(alpha = 0.6f))
            )

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Today Date",
                    tint = DarkGreenText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Column {
                    Text(
                        text = "आज की तारीख",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = SubtextOlive,
                        maxLines = 1
                    )
                    Text(
                        text = todayDate,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = OnlineGreen,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "Online Sync Active",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Online",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private data class ActionCardSpec(
    val title: String,
    val subtitleHindi: String,
    @DrawableRes val imageRes: Int,
    @DrawableRes val secondaryImageRes: Int? = null,
    val topColor: Color,
    val bottomColor: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun ActionGridSection(
    pendingCount: Int,
    onBillingClick: () -> Unit,
    onPendingBillsClick: () -> Unit,
    onSarsoStockClick: () -> Unit,
    onOilStockClick: () -> Unit,
    onPacketStockClick: () -> Unit,
    onJarPetiStockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cards = listOf(
        ActionCardSpec(
            title = "Billing Counter",
            subtitleHindi = "खरीद व बिक्री बिल",
            imageRes = R.drawable.img_card_billing,
            topColor = BillingCardTop,
            bottomColor = BillingCardBottom,
            testTag = "card_billing_counter",
            onClick = onBillingClick
        ),
        ActionCardSpec(
            title = "Pending Bills",
            subtitleHindi = if (pendingCount > 0) "बाकी भुगतान ($pendingCount)" else "बाकी भुगतान",
            imageRes = R.drawable.img_card_pending,
            topColor = PendingCardTop,
            bottomColor = PendingCardBottom,
            testTag = "card_pending_bills",
            onClick = onPendingBillsClick
        ),
        ActionCardSpec(
            title = "Sarso Stock",
            subtitleHindi = "सरसों का स्टॉक",
            imageRes = R.drawable.img_real_sarso,
            topColor = SarsoCardTop,
            bottomColor = SarsoCardBottom,
            testTag = "card_sarso_stock",
            onClick = onSarsoStockClick
        ),
        ActionCardSpec(
            title = "Oil Stock",
            subtitleHindi = "तेल का स्टॉक",
            imageRes = R.drawable.img_real_oil,
            topColor = OilCardTop,
            bottomColor = OilCardBottom,
            testTag = "card_oil_stock",
            onClick = onOilStockClick
        ),
        ActionCardSpec(
            title = "Packet Stock",
            subtitleHindi = "पैकेट का स्टॉक",
            imageRes = R.drawable.img_real_packet,
            topColor = PacketCardTop,
            bottomColor = PacketCardBottom,
            testTag = "card_packet_stock",
            onClick = onPacketStockClick
        ),
        ActionCardSpec(
            title = "Jar & Peti Stock",
            subtitleHindi = "जार और पेटी",
            imageRes = R.drawable.img_real_jar,
            secondaryImageRes = R.drawable.img_real_peti,
            topColor = JarCardTop,
            bottomColor = JarCardBottom,
            testTag = "card_jar_peti_stock",
            onClick = onJarPetiStockClick
        )
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        val columns = if (maxWidth >= 500.dp) 3 else 2
        val rows = cards.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowCards.forEach { spec ->
                        DashboardActionCard(
                            spec = spec,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowCards.size < columns) {
                        repeat(columns - rowCards.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardActionCard(
    spec: ActionCardSpec,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(92.dp)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(spec.topColor, spec.bottomColor)
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .clickable(onClick = spec.onClick)
            .testTag(spec.testTag)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (spec.secondaryImageRes != null) {
                Box(
                    modifier = Modifier
                        .size(width = 66.dp, height = 68.dp)
                ) {
                    Image(
                        painter = painterResource(id = spec.secondaryImageRes),
                        contentDescription = "Peti Cardboard Box",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 38.dp, height = 38.dp)
                            .align(Alignment.BottomEnd)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Image(
                        painter = painterResource(id = spec.imageRes),
                        contentDescription = spec.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(width = 44.dp, height = 52.dp)
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CreamSurface.copy(alpha = 0.85f))
                    )
                }
            } else {
                Image(
                    painter = painterResource(id = spec.imageRes),
                    contentDescription = spec.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = 62.dp, height = 70.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CreamSurface.copy(alpha = 0.72f))
                        .padding(2.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CharcoalText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = spec.subtitleHindi,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = CharcoalText.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(ForestDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open ${spec.title}",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StockSummarySection(
    stockItems: List<StockItem>,
    petiSize: Long,
    onViewDetails: () -> Unit,
    onSelectStockCategory: (StockCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemByCategory = stockItems.associateBy { it.categoryEnum() }
    val orderedCategories = StockCategory.entries

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .shadow(4.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = ForestDark.copy(alpha = 0.94f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ForestMid, ForestDark)
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = GoldCrown,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Stock Summary",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(ForestDeep)
                        .border(1.dp, GoldBorder.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .clickable(onClick = onViewDetails)
                        .testTag("stock_view_details_button")
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "View Details",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "View Stock Details",
                            tint = GoldCrown,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Inner cream grid
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, bottom = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MintCream)
                    .padding(6.dp)
            ) {
                val cols = if (maxWidth >= 520.dp) 6 else 3
                val rows = orderedCategories.chunked(cols)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowCats.forEach { cat ->
                                val item = itemByCategory[cat]
                                val qty = item?.quantity ?: cat.defaultQty
                                val unit = item?.unit ?: cat.defaultUnit
                                StockSummaryTile(
                                    category = cat,
                                    quantity = qty,
                                    unit = unit,
                                    petiSize = petiSize,
                                    onClick = { onSelectStockCategory(cat) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowCats.size < cols) {
                                repeat(cols - rowCats.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockSummaryTile(
    category: StockCategory,
    quantity: Double,
    unit: String,
    petiSize: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imgRes = when (category) {
        StockCategory.SARSO -> R.drawable.img_real_sarso
        StockCategory.OIL -> R.drawable.img_real_oil
        StockCategory.PACKET -> R.drawable.img_real_packet
        StockCategory.HALF_LTR -> R.drawable.img_real_packet
        StockCategory.JAR_5L -> R.drawable.img_real_jar
        StockCategory.JAR_5KG -> R.drawable.img_real_jar
        StockCategory.PETI -> R.drawable.img_real_peti
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("stock_tile_${category.docId}"),
        shape = RoundedCornerShape(10.dp),
        color = CreamSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorder.copy(alpha = 0.45f)),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = imgRes),
                contentDescription = category.titleEnglish,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(width = 50.dp, height = 44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CreamWarm.copy(alpha = 0.5f))
                    .padding(2.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = category.titleHindi,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                fontWeight = FontWeight.SemiBold,
                color = CharcoalText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${BanarasRepository.formatQuantity(quantity)} $unit",
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (category == StockCategory.PETI) {
                Text(
                    text = "(= $petiSize Pcs/Peti)",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = SubtextOlive,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SalesAndActivitySection(
    todaySales: TodaySalesSummary,
    activities: List<ActivityLog>,
    onReportsClick: () -> Unit,
    onViewAllActivities: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        if (maxWidth >= 540.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TodaySalesReportCard(
                    todaySales = todaySales,
                    onClick = onReportsClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                RecentActivityCard(
                    activities = activities,
                    onViewAll = onViewAllActivities,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TodaySalesReportCard(
                    todaySales = todaySales,
                    onClick = onReportsClick,
                    modifier = Modifier.fillMaxWidth()
                )
                RecentActivityCard(
                    activities = activities,
                    onViewAll = onViewAllActivities,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TodaySalesReportCard(
    todaySales: TodaySalesSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("today_sales_card"),
        shape = RoundedCornerShape(14.dp),
        color = CreamSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(ForestMid, ForestDark)))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = GoldCrown,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "आज की खरीद व बिक्री रिपोर्ट",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.25f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SalesRowItem("कुल बिल", "${todaySales.totalBills}")
                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.35f))
                    SalesRowItem("कुल बिक्री", "₹ ${BanarasRepository.formatQuantity(todaySales.totalSalesAmount)}")
                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.35f))
                    SalesRowItem("कुल खरीद", "₹ ${BanarasRepository.formatQuantity(todaySales.todayPurchaseAmount)}")
                    HorizontalDivider(color = GoldBorder.copy(alpha = 0.35f))
                    SalesRowItem("कुल भुगतान", "₹ ${BanarasRepository.formatQuantity(todaySales.totalPaidAmount)}")
                }

                Spacer(modifier = Modifier.width(10.dp))

                RisingSalesBarChart(
                    modifier = Modifier
                        .weight(0.9f)
                        .height(82.dp)
                )
            }
        }
    }
}

@Composable
private fun SalesRowItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            fontWeight = FontWeight.SemiBold,
            color = CharcoalText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            fontWeight = FontWeight.Bold,
            color = DarkGreenText
        )
    }
}

@Composable
fun RisingSalesBarChart(modifier: Modifier = Modifier) {
    val barColors = listOf(
        ChartViolet,
        ChartRed,
        ChartOrange,
        ChartGold,
        ChartGreen,
        ChartBlue
    )
    val fractions = listOf(0.24f, 0.36f, 0.48f, 0.60f, 0.76f, 0.92f)

    Canvas(modifier = modifier) {
        val barCount = barColors.size
        val spacing = size.width * 0.045f
        val barWidth = (size.width - spacing * (barCount + 1)) / barCount
        val bottomY = size.height * 0.94f
        val maxBarHeight = size.height * 0.72f

        for (i in 0 until barCount) {
            val h = maxBarHeight * fractions[i]
            val x = spacing + i * (barWidth + spacing)
            val y = bottomY - h
            drawRoundRect(
                color = barColors[i],
                topLeft = Offset(x, y),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }

        // Red upward growth curve + arrowhead matching design
        val start = Offset(size.width * 0.08f, size.height * 0.62f)
        val control = Offset(size.width * 0.50f, size.height * 0.42f)
        val end = Offset(size.width * 0.88f, size.height * 0.10f)

        val arrowPath = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }
        drawPath(
            path = arrowPath,
            color = Color(0xFFD92B2B),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        val headPath = Path().apply {
            moveTo(end.x + 2.dp.toPx(), end.y - 2.dp.toPx())
            lineTo(end.x - 11.dp.toPx(), end.y - 1.dp.toPx())
            lineTo(end.x - 4.dp.toPx(), end.y + 9.dp.toPx())
            close()
        }
        drawPath(path = headPath, color = Color(0xFFD92B2B))
    }
}

@Composable
private fun RecentActivityCard(
    activities: List<ActivityLog>,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .testTag("recent_activity_card"),
        shape = RoundedCornerShape(14.dp),
        color = CreamSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(ForestMid, ForestDark)))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Recent Activity",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(ForestDeep)
                        .border(1.dp, GoldBorder.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .clickable(onClick = onViewAll)
                        .testTag("activity_view_all_button")
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "View All Activities",
                            tint = GoldCrown,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val topActivities = activities.take(3)
                if (topActivities.isEmpty()) {
                    Text(
                        text = "अभी कोई गतिविधि नहीं है",
                        style = MaterialTheme.typography.bodySmall,
                        color = SubtextOlive
                    )
                } else {
                    topActivities.forEachIndexed { index, item ->
                        ActivityRow(item = item)
                        if (index < topActivities.lastIndex) {
                            HorizontalDivider(color = GoldBorder.copy(alpha = 0.25f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityRow(item: ActivityLog) {
    val isPending = item.typeEnum() == ActivityType.BILL_PENDING
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isPending) Icons.Default.Schedule else Icons.Default.CheckCircle,
            contentDescription = item.type,
            tint = if (isPending) PendingAmber else PaidGreen,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            fontWeight = FontWeight.Medium,
            color = CharcoalText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = item.timeLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = SubtextOlive
        )
    }
}

@Composable
fun KachiGhaniProcessCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("kachi_ghani_process_card"),
        shape = RoundedCornerShape(14.dp),
        color = CreamSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(ForestMid, ForestDark)))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_brand_logo),
                        contentDescription = "Banaras Pure Gold Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "फैक्ट्री उत्पादन • सरसों खपत व खली",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ForestDeep)
                        .border(1.dp, GoldBorder.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "फोल्डर खोलें",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldCrown,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Factory Production & Khali Folder",
                        tint = GoldCrown,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Image(
                painter = painterResource(id = R.drawable.img_oil_process),
                contentDescription = "Banaras Pure Gold Mustard Oil Extraction & Double Filtration Process",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(960f / 904f)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
    }
}

private data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val dest: AppDestination?,
    val testTag: String
)

@Composable
fun BanarasBottomNavBar(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem("Home", Icons.Default.Home, AppDestination.Home, "nav_home"),
        BottomNavItem("Reports", Icons.Default.BarChart, AppDestination.Reports, "nav_reports"),
        BottomNavItem("Accounts", Icons.Default.AccountBalanceWallet, AppDestination.Accounts, "nav_accounts"),
        BottomNavItem("Settings", Icons.Default.Settings, AppDestination.Settings, "nav_settings"),
        BottomNavItem("Logout", Icons.AutoMirrored.Filled.Logout, null, "nav_logout")
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ForestDeep,
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = GoldBorder.copy(alpha = 0.35f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = when {
                        item.dest == null -> false
                        item.dest is AppDestination.Home && currentDestination is AppDestination.Home -> true
                        item.dest is AppDestination.Reports && currentDestination is AppDestination.Reports -> true
                        item.dest is AppDestination.Accounts && currentDestination is AppDestination.Accounts -> true
                        item.dest is AppDestination.Settings && currentDestination is AppDestination.Settings -> true
                        else -> false
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                if (item.dest != null) onNavigate(item.dest)
                                else onLogoutClick()
                            }
                            .testTag(item.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (isSelected) GoldCrown else Color.White.copy(alpha = 0.86f),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GoldCrown else Color.White.copy(alpha = 0.86f),
                                maxLines = 1
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(GoldCrown)
                                )
                            }
                        }
                    }

                    if (index < items.lastIndex) {
                        VerticalDivider(
                            modifier = Modifier.height(26.dp),
                            thickness = 1.dp,
                            color = GoldBorder.copy(alpha = 0.25f)
                        )
                    }
                }
            }
        }
    }
}
