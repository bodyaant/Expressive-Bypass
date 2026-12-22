package io.github.bodyaant.expressivebypass.ui.theme

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * Layer 1 standard Android UI haptics following the "Restraint / Less is More" policy:
 * action-oriented system constants that honor the device's Touch Feedback setting.
 */
object HapticFeedbackHelper {

    fun performToggle(checked: Boolean, haptic: HapticFeedback) {
        val type = if (checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
        haptic.performHapticFeedback(type)
    }

    fun performTick(haptic: HapticFeedback) {
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    fun performConfirm(haptic: HapticFeedback) {
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }

    fun performReject(haptic: HapticFeedback) {
        haptic.performHapticFeedback(HapticFeedbackType.Reject)
    }
}
