package com.matchly.predictions.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.matchly.predictions.R

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    var currentPage by remember { mutableStateOf(0) }
    
    val pages = listOf(
        OnboardingPageData(
            title = "Unlock Predictions with Credits",
            description = "Use your credits to unlock high-confidence AI predictions for match results, over/under, and correct scores.",
            lottieRes = R.raw.onboarding_analysis,
            mainColor = Color(0xFF4DA3FF)
        ),
        OnboardingPageData(
            title = "Earn Credits by Guessing",
            description = "Think you know the outcome? Predict results in our Guess Game to earn free credits and build your streak!",
            lottieRes = R.raw.onboarding_ads,
            mainColor = Color(0xFF00E676)
        ),
        OnboardingPageData(
            title = "Build Your Winning Slip",
            description = "Combine your favorite picks into a single slip, multiply your odds, and track your ROI like a pro.",
            lottieRes = R.raw.onboarding_vip,
            mainColor = Color(0xFFFFC107)
        )
    )

    val page = pages[currentPage]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF070B14), Color(0xFF0E1626))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00FF9F).copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(page.lottieRes))
                LottieAnimation(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier.size(220.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(36.dp))
            
            Text(
                text = page.title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )
            
            Spacer(modifier = Modifier.height(14.dp))
            
            Text(
                text = page.description,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
                lineHeight = 22.sp
            )
            
            Spacer(modifier = Modifier.height(36.dp))
            
            // Pagination Dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (index == currentPage) 28.dp else 10.dp)
                            .clip(CircleShape)
                            .background(if (index == currentPage) Color(0xFF00FF9F) else Color.White.copy(alpha = 0.15f))
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(44.dp))
            
            Button(
                onClick = {
                    if (currentPage < pages.size - 1) {
                        currentPage++
                    } else {
                        onComplete()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00FF9F),
                    contentColor = Color.Black
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = if (currentPage < pages.size - 1) "DEVAM ET" else "BAŞLA",
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

data class OnboardingPageData(
    val title: String,
    val description: String,
    val lottieRes: Int,
    val mainColor: Color
)
