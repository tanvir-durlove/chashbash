package com.tanvir.chashbash.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Motion tokens from design-implementation-checklist-p0-v1.0.md:
 * standard transition 350ms FastOutSlowIn, micro 200ms, hero/screen
 * change 450ms soft spring-like. Reduced motion: static or plain fade.
 */
object ChashbashMotion {
    const val StandardMillis = 350
    const val MicroMillis = 200
    const val HeroMillis = 450

    val Easing = FastOutSlowInEasing

    fun <T> standard(): FiniteAnimationSpec<T> = tween(StandardMillis, easing = Easing)

    fun <T> micro(): FiniteAnimationSpec<T> = tween(MicroMillis, easing = Easing)

    fun <T> hero(): FiniteAnimationSpec<T> = tween(HeroMillis, easing = Easing)

    /** Soft, slightly under-damped spring for hero/screen changes. */
    fun <T> heroSpring(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessLow,
    )
}

/**
 * True when the user has turned animations off system-wide
 * (animator duration scale 0). Callers must then render the final,
 * static state instead of animating.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}
