package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.BanarasRepository
import com.example.data.StockCategory
import com.example.ui.AppDestination
import com.example.ui.DashboardData
import com.example.ui.components.ActionGridSection
import com.example.ui.components.CompanyInfoStrip
import com.example.ui.components.HeroBannerSection
import com.example.ui.components.SalesAndActivitySection
import com.example.ui.components.StockSummarySection
import com.example.ui.theme.ForestBright
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestMid

@Composable
fun HomeDashboardScreen(
    data: DashboardData,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayDisplay = BanarasRepository.currentDisplayDate()
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ForestDeep, ForestMid, ForestDark, ForestDeep)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ForestBright.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.45f),
                        radius = size.width * 0.65f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ForestBright.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.width * 0.55f
                    )
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HeroBannerSection()

            CompanyInfoStrip(
                profile = data.profile,
                todayDate = todayDisplay,
                onEditCompany = { onNavigate(AppDestination.Settings) }
            )

            ActionGridSection(
                pendingCount = data.todaySales.pendingCount,
                onBillingClick = { onNavigate(AppDestination.BillingCounter(StockCategory.OIL)) },
                onPendingBillsClick = { onNavigate(AppDestination.PendingBills) },
                onSarsoStockClick = { onNavigate(AppDestination.StockDetail(StockCategory.SARSO)) },
                onOilStockClick = { onNavigate(AppDestination.StockDetail(StockCategory.OIL)) },
                onPacketStockClick = { onNavigate(AppDestination.StockDetail(StockCategory.PACKET)) },
                onJarPetiStockClick = { onNavigate(AppDestination.StockDetail(StockCategory.JAR_5L)) }
            )

            StockSummarySection(
                stockItems = data.stockItems,
                petiSize = data.profile.petiSize,
                onViewDetails = { onNavigate(AppDestination.StockDetail(null)) },
                onSelectStockCategory = { cat -> onNavigate(AppDestination.StockDetail(cat)) }
            )

            SalesAndActivitySection(
                todaySales = data.todaySales,
                activities = data.activities,
                onReportsClick = { onNavigate(AppDestination.Reports) },
                onViewAllActivities = { onNavigate(AppDestination.AllActivity) }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
