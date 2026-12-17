package com.example.livingdatagarden.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.example.livingdatagarden.R
import com.example.livingdatagarden.model.FlowerStage
import com.example.livingdatagarden.model.GardenUiState
import kotlin.math.abs


// REACTIVE GARDEN

@Composable
fun ReactiveGarden(state: GardenUiState, modifier: Modifier = Modifier) {
    Box(modifier) {
        // Grass
        Flower(
            stage = state.airStage,
            bloom = R.drawable.green_bloom,
            stressed = R.drawable.yellow_stressed,
            wilted = R.drawable.brown_wilted,
            modifier = Modifier.matchParentSize(),
            sway = false
        )
        // Pink flower: air
        Flower(
            stage = state.airStage,
            bloom = R.drawable.air_bloom,
            stressed = R.drawable.air_stressed,
            wilted = R.drawable.air_wilted,
            modifier = Modifier.matchParentSize(),
            swayMillis = 2600, pivotX = 0.47f, pivotY = 0.60f
        )
        // Blue flower: water
        Flower(
            stage = state.waterStage,
            bloom = R.drawable.water_bloom,
            stressed = R.drawable.water_stressed,
            wilted = R.drawable.water_wilted,
            modifier = Modifier.matchParentSize(),
            swayMillis = 3000, pivotX = 0.78f, pivotY = 0.68f
        )
        // White flower: energy
        Flower(
            stage = state.energyStage,
            bloom = R.drawable.energy_bloom,
            stressed = R.drawable.energy_stressed,
            wilted = R.drawable.energy_wilted,
            modifier = Modifier.matchParentSize(),
            swayMillis = 3400, pivotX = 0.27f, pivotY = 0.62f
        )
    }
}


//  flower with three stages

/**
 * The three images are stacked and driven by one "health" value
 * (1 = bloom, 0.5 = stressed, 0 = wilted), so the flower always passes through
 * the middle stage: wilted -> stressed -> bloom (and back), with soft fades.
 *
 * Sway: it rotates around (pivotX, pivotY), the base of the stem as a fraction
 * of the image (0 to 1). A wilted flower moves less and droops a little.
 * With sway = false it stays still.
 */
@Composable
fun Flower(
    stage: FlowerStage?,
    @DrawableRes bloom: Int,
    @DrawableRes stressed: Int,
    @DrawableRes wilted: Int,
    modifier: Modifier = Modifier,
    swayMillis: Int = 2600,
    pivotX: Float = 0.5f,
    pivotY: Float = 1f,
    sway: Boolean = true
) {
    // While there is no data yet (null), show the bloom to avoid a flash of wilted
    val target = when (stage) {
        FlowerStage.BLOOM, null -> 1f
        FlowerStage.STRESSED -> 0.5f
        FlowerStage.WILTED -> 0f
    }
    val health by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 1800),
        label = "flowerHealth"
    )

    val swayTransition = rememberInfiniteTransition(label = "sway")
    val angle by swayTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = swayMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "swayAngle"
    )

    // Each drawing is only visible near its own stage
    val wiltedAlpha = (1f - health * 2f).coerceIn(0f, 1f)                 // 1 at health 0, gone by 0.5
    val stressedAlpha = (1f - abs(health - 0.5f) * 2f).coerceIn(0f, 1f)   // peaks at 0.5
    val bloomAlpha = ((health - 0.5f) * 2f).coerceIn(0f, 1f)              // 1 at health 1

    Box(
        modifier = modifier.graphicsLayer {
            transformOrigin = TransformOrigin(pivotX, pivotY)
            rotationZ = if (sway) angle * (1f + 2f * health) else 0f   // 1 to 3 degrees
            scaleY = if (sway) 0.92f + 0.08f * health else 1f          // droops when wilted
        }
    ) {
        Image(
            painter = painterResource(wilted),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(wiltedAlpha)
        )
        Image(
            painter = painterResource(stressed),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(stressedAlpha)
        )
        Image(
            painter = painterResource(bloom),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(bloomAlpha)
        )
    }
}