package com.java.kalkulatorkeuangan.ui.components

import android.app.Activity
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import com.java.kalkulatorkeuangan.R
import kotlinx.coroutines.delay

/**
 * Directional horizontal slide + fade when switching between bottom navigation tabs.
 */
@Suppress("DEPRECATION")
fun Activity.navigateToBottomTab(
    currentTab: ArtosTab,
    targetTab: ArtosTab,
    destination: Class<*>
) {
    if (currentTab == targetTab) return
    val movingRight = targetTab.ordinal > currentTab.ordinal
    startActivity(Intent(this, destination))
    finish()
    if (movingRight) {
        overridePendingTransition(R.anim.anim_tab_in_right, R.anim.anim_tab_out_left)
    } else {
        overridePendingTransition(R.anim.anim_tab_in_left, R.anim.anim_tab_out_right)
    }
}

/**
 * Smooth push transition when opening a detail/secondary screen (Settings, Wallets, Goals, Recurring, Edit).
 */
@Suppress("DEPRECATION")
fun Activity.openDetailScreen(intent: Intent) {
    startActivity(intent)
    overridePendingTransition(R.anim.anim_push_enter, R.anim.anim_push_exit)
}

/**
 * Smooth pop transition when returning from a detail/secondary screen.
 */
@Suppress("DEPRECATION")
fun Activity.finishDetailScreen() {
    finish()
    overridePendingTransition(R.anim.anim_pop_enter, R.anim.anim_pop_exit)
}

/**
 * Smooth bottom-up modal transition when tapping the '+' FAB to add a transaction.
 */
@Suppress("DEPRECATION")
fun Activity.openModalScreen(intent: Intent) {
    startActivity(intent)
    overridePendingTransition(R.anim.anim_modal_enter, R.anim.anim_stay)
}

/**
 * Smooth slide-down dismissal when closing the '+' modal screen.
 */
@Suppress("DEPRECATION")
fun Activity.finishModalScreen() {
    finish()
    overridePendingTransition(R.anim.anim_stay, R.anim.anim_modal_exit)
}

/**
 * Ensures system back button / swipe-back gesture also plays our custom exit animation.
 */
fun ComponentActivity.installBackAnimation(isModal: Boolean = false) {
    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (isModal) {
                finishModalScreen()
            } else {
                finishDetailScreen()
            }
        }
    })
}

/**
 * Tactile spring press bounce modifier for interactive cards, buttons, chips, and tabs.
 */
fun Modifier.artosScaleClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "artosPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Staggered GPU-accelerated fade + upward glide entrance wrapper (zero layout shift).
 */
@Composable
fun ArtosEntrance(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) {
            delay(delayMillis.toLong())
        }
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "artosEntrance"
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 26f
        }
    ) {
        content()
    }
}
