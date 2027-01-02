package com.matchly.predictions.ui

import android.app.Activity
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.billingclient.api.BillingClient
import com.matchly.predictions.viewmodel.MatchViewModel
import com.matchly.predictions.data.model.SportType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VipScreen(
    onPurchaseSuccess: (SportType) -> Unit,
    onBack: () -> Unit,
    viewModel: MatchViewModel,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Football, 1: Basketball, 2: Credits
    val context = LocalContext.current
    val activity = context as? Activity
    val productDetails by viewModel.billingManager.productDetailsList.collectAsState()

    val currentThemeColor = when (selectedTab) {
        0 -> Color(0xFF00E676) // Football Green
        1 -> Color(0xFFFFA000) // Basketball Orange
        else -> Color(0xFF3B82F6) // Credits Blue
    }

    fun getPrice(productId: String): String {
        val details = productDetails.find { it.productId == productId }
        return details?.let {
            if (it.productType == BillingClient.ProductType.SUBS) {
                it.subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
            } else {
                it.oneTimePurchaseOfferDetails?.formattedPrice
            }
        } ?: when(productId) {
            "matchly_weekly_vip", "matchlyweeklybasket" -> "$2.99 / wk"
            "matchly_monthly_vip", "matchlymonthlybasket" -> "$7.99 / mo"
            "matchlyearly", "matchlyyearlybasket" -> "$39.99 / yr"
            "creditsmallpackage" -> "$1.99 (200 Cr)"
            "creditpack500" -> "$3.99 (500 Cr)"
            "credit1000" -> "$6.99 (1000 Cr)"
            else -> "$4.99"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(stringResource(com.matchly.predictions.R.string.nav_access).uppercase(), fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text(
                            when(selectedTab) {
                                0 -> "FOOTBALL VIP PASS"
                                1 -> "BASKETBALL VIP PASS"
                                else -> "CREDIT STORE"
                            },
                            color = currentThemeColor, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 10.sp, 
                            letterSpacing = 1.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B1220))
            )
        },
        containerColor = Color(0xFF0B1220)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Sport-specific warning banner
            AnimatedVisibility(
                visible = selectedTab < 2,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    color = currentThemeColor.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = currentThemeColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Note: This VIP plan is exclusive to ${if(selectedTab == 0) "Football" else "Basketball"} tips only.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Premium Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(4.dp)
            ) {
                AccessTabItem("FOOTBALL", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                AccessTabItem("BASKETBALL", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                AccessTabItem("CREDITS", selectedTab == 2, Modifier.weight(1f)) { selectedTab = 2 }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item { PremiumHeaderCard("Football Premium", "Unlock daily AI-powered football tips", currentThemeColor) }
                        item {
                            PricingCard(
                            title = "WEEKLY PASS",
                            subTitle = "7 Days Full Access",
                            price = getPrice("matchly_weekly_vip"),
                            id = "matchly_weekly_vip",
                            color = currentThemeColor,
                        ) { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "matchly_weekly_vip") } }
                        }
                        item {
                            PricingCard(
                                title = "MONTHLY PRO",
                                subTitle = "30 Days Best Analysis",
                                price = getPrice("matchly_monthly_vip"),
                                id = "matchly_monthly_vip",
                                isBestValue = true,
                                color = currentThemeColor,
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "matchly_monthly_vip") } }
                            )
                        }
                        item {
                            PricingCard(
                                title = "YEARLY LEGEND",
                                subTitle = "365 Days VIP Access",
                                price = getPrice("matchlyearly"),
                                id = "matchlyearly",
                                color = Color(0xFFFFD700),
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "matchlyearly") } }
                            )
                        }
                    }
                    1 -> {
                        item { PremiumHeaderCard("Basketball Premium", "NBA & EuroLeague Expert Picks", currentThemeColor) }
                        item {
                            PricingCard(
                                title = "WEEKLY HOOPS",
                                subTitle = "7 Days NBA Access",
                                price = getPrice("matchlyweeklybasket"),
                                id = "matchlyweeklybasket",
                                color = currentThemeColor,
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "matchlyweeklybasket") } }
                            )
                        }
                        item {
                            PricingCard(
                                title = "MONTHLY MVP",
                                subTitle = "Full Monthly Basketball VIP",
                                price = getPrice("matchlymonthlybasket"),
                                id = "matchlymonthlybasket",
                                isBestValue = true,
                                color = currentThemeColor,
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "matchlymonthlybasket") } }
                            )
                        }
                        item {
                            PricingCard(
                                title = "YEARLY ALL-STAR",
                                subTitle = "Unlimited Basketball Tips",
                                price = getPrice("matchlyyearlybasket"),
                                id = "matchlyyearlybasket",
                                color = Color(0xFFFFD700),
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "matchlyyearlybasket") } }
                            )
                        }
                    }
                    2 -> {
                        item { PremiumHeaderCard("Credit Store", "Unlock individual predictions instantly", currentThemeColor) }
                        item {
                            PricingCard(
                                title = "STARTER PACK",
                                subTitle = "200 Prediction Credits",
                                price = getPrice("creditsmallpackage"),
                                id = "creditsmallpackage",
                                color = currentThemeColor,
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "creditsmallpackage") } }
                            )
                        }
                        item {
                            PricingCard(
                                title = "PRO BUNDLE",
                                subTitle = "500 Prediction Credits",
                                price = getPrice("creditpack500"),
                                id = "creditpack500",
                                isBestValue = true,
                                color = Color(0xFF00E676),
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "creditpack500") } }
                            )
                        }
                        item {
                            PricingCard(
                                title = "WHALE PACKAGE",
                                subTitle = "1000 Prediction Credits",
                                price = getPrice("credit1000"),
                                id = "credit1000",
                                color = Color(0xFFFFD700),
                                onSelect = { activity?.let { viewModel.billingManager.launchPurchaseFlow(it, "credit1000") } }
                            )
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "All purchases are secured by Google Play. Credits can be used for any sport. VIP status is specific to the selected sport tab.",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AccessTabItem(title: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = if (isSelected) Color.White.copy(alpha = 0.1f) else Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                title,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun PremiumHeaderCard(title: String, desc: String, color: Color) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp)
        Text(desc, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun BenefitItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(Icons.Default.Check, null, tint = Color(0xFF00E676), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
    }
}

@Composable
fun PricingCard(
    title: String,
    subTitle: String = "",
    price: String,
    id: String,
    isBestValue: Boolean = false,
    color: Color,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onSelect() },
        color = Color.Transparent,
        shape = RoundedCornerShape(28.dp),
        border = if (isBestValue) androidx.compose.foundation.BorderStroke(2.dp, color) else null
    ) {
        Box(modifier = Modifier.background(Brush.verticalGradient(listOf(Color(0xFF1A2232), Color(0xFF0B1220))))) {
            if (isBestValue) {
                Surface(
                    color = color,
                    shape = RoundedCornerShape(bottomStart = 12.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        stringResource(com.matchly.predictions.R.string.best_value).uppercase(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
            
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(title.uppercase(), color = color, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.sp)
                        if (subTitle.isNotEmpty()) {
                            Text(subTitle, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(price, color = Color.White, fontWeight = FontWeight.Black, fontSize = 32.sp)
                    Text(id, color = Color.White.copy(alpha = 0.15f), fontSize = 9.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onSelect,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = color),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(com.matchly.predictions.R.string.join_now).uppercase(), color = Color.Black, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
            }
        }
    }
}
