package com.example.ozareventscanner.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ozareventscanner.ui.components.ZendovBrandMark
import com.example.ozareventscanner.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pantalla de inicio — Zendov Scanner.
 * Entrada editorial minimalista sobre superficie clara, alineada con toda la app.
 */
@Composable
fun PantallaSplash(onSplashFinalizado: () -> Unit) {
    val alphaMarca = remember { Animatable(0f) }
    val escalaMarca = remember { Animatable(0.94f) }
    val progresoLinea = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            alphaMarca.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            escalaMarca.animateTo(1f, animationSpec = tween(460, easing = FastOutSlowInEasing))
        }
        progresoLinea.animateTo(1f, animationSpec = tween(950, easing = FastOutSlowInEasing))
        delay(120)
        onSplashFinalizado()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(escalaMarca.value)
                .alpha(alphaMarca.value)
        ) {
            ZendovBrandMark(size = 56.dp)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "zendov",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = ColorForeground,
                textAlign = TextAlign.Center,
                letterSpacing = (-0.05).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "SCANNER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GreenDark2,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.2.sp
            )
        }

        // Indicador minimalista de carga al pie
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp)
                .width(120.dp)
                .height(2.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(GrayLight2)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progresoLinea.value)
                    .background(GreenDark2)
            )
        }
    }
}
