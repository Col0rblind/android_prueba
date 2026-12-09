package com.example.prueba.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Contenedor reutilizable con animación de entrada suave compatible con Compose Preview.
 */
@Composable
fun EntranceSection(
    isPreview: Boolean,
    delayMillis: Int,
    fromTop: Boolean,
    content: @Composable () -> Unit
) {
    if (isPreview) {
        content()
    } else {
        val enterState = remember {
            MutableTransitionState(false).apply { targetState = true }
        }
        AnimatedVisibility(
            visibleState = enterState,
            enter = fadeIn(tween(450, delayMillis = delayMillis)) + slideInVertically(
                animationSpec = tween(450, delayMillis = delayMillis, easing = FastOutSlowInEasing),
                initialOffsetY = { if (fromTop) -it / 4 else it / 5 }
            )
        ) {
            content()
        }
    }
}
