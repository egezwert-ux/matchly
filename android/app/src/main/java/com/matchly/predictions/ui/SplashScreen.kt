package com.matchly.predictions.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.matchly.predictions.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MatchlySplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.8f) }
    val alpha = remember { Animatable(0f) }
    
    val neonGreen = Color(0xFF00FF7F)
    val darkBgStart = Color(0xFF0A0A0A)
    val darkBgEnd = Color(0xFF1A1A1A)

    LaunchedEffect(key1 = true) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(1200, easing = FastOutSlowInEasing)
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(1000)
            )
        }
        delay(3500) // Animasyonun görülmesi için biraz süre
        onFinished()
    }

    SplashContent(
        scale = scale.value,
        alpha = alpha.value,
        neonGreen = neonGreen,
        darkBgStart = darkBgStart,
        darkBgEnd = darkBgEnd
    )
}

@Composable
private fun SplashContent(
    scale: Float,
    alpha: Float,
    neonGreen: Color,
    darkBgStart: Color,
    darkBgEnd: Color
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loading_animation))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF070B14), Color(0xFF0E1626))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Arka plan parıltısı
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.08f)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF00FF9F), Color.Transparent),
                        radius = 1200f
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Merkezi Logo
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .scale(scale)
                    .alpha(alpha)
                    .shadow(
                        elevation = 40.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF00FF9F),
                        spotColor = Color(0xFFFFD700)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF131D31), Color(0xFF070B14))
                        )
                    )
                    .border(
                        4.dp,
                        Brush.sweepGradient(
                            listOf(Color(0xFF00FF9F), Color(0xFFFFD700), Color(0xFF3B82F6), Color(0xFF00FF9F))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Matchly Logo",
                    modifier = Modifier.size(110.dp),
                    contentScale = ContentScale.Fit
                )
            }
            
            Spacer(modifier = Modifier.height(30.dp))
            
            Text(
                text = "MATCHLY",
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.alpha(alpha),
                textAlign = TextAlign.Center,
                letterSpacing = 3.sp
            )
            
            Text(
                text = "PREMIUM SPORTS AI",
                color = Color(0xFF00FF9F),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .alpha(alpha),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Lottie Loading
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier
                    .size(100.dp)
                    .alpha(alpha)
            )
        }
        
        Text(
            text = "FOR INFORMATIONAL PURPOSES ONLY • 18+",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .alpha(alpha),
            letterSpacing = 1.5.sp
        )
    }
}
