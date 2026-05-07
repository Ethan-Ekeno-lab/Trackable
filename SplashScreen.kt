package com.example.trackable.ui.screens.loadingscreens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.trackable.R
import com.example.trackable.navigation.ROUT_LOGIN
import com.example.trackable.navigation.ROUT_SPLASH
import com.example.trackable.navigation.ROUT_USER_HOME
import com.example.trackable.navigation.ROUT_DRIVER_HOME
import com.example.trackable.ui.theme.TrackableTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {

    var startAnimation by remember { mutableStateOf(value = false) }

    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.7f,
        animationSpec = tween(durationMillis = 800),
        label = "scaleAnim",
    )

    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "alphaAnim",
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(1800)

        navController.navigate(ROUT_LOGIN) {
            popUpTo(ROUT_SPLASH) { inclusive = true }
        }
    }

    SplashScreenContent(scale = scale, alpha = alpha)
}

@Composable
fun SplashScreenContent(scale: Float, alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4169E1), // Royal Blue
                        Color(0xFF2B4FC1),
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Image(
                painter = painterResource(R.drawable.ic_enterprise_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(140.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Trackable",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer {
                    this.alpha = alpha
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Enterprise Mobility",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 14.sp,
                modifier = Modifier.graphicsLayer {
                    this.alpha = alpha
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    TrackableTheme {
        SplashScreenContent(scale = 1f, alpha = 1f)
    }
}
