package com.fnmusic.tv.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.tv.material3.Button as TvMaterialButton
import androidx.tv.material3.ButtonBorder
import androidx.tv.material3.ButtonColors
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ButtonScale
import androidx.tv.material3.ButtonShape

@Composable
internal fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    scale: ButtonScale = ButtonDefaults.scale(),
    shape: ButtonShape = ButtonDefaults.shape(),
    colors: ButtonColors = ButtonDefaults.colors(),
    border: ButtonBorder = ButtonDefaults.border(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val latestOnClick = rememberUpdatedState(onClick)
    val latestEnabled = rememberUpdatedState(enabled)
    TvMaterialButton(
        onClick = onClick,
        modifier = modifier.touchCompatibleClick(enabledState = latestEnabled, onClickState = latestOnClick),
        enabled = enabled,
        scale = scale,
        shape = shape,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        content = content,
    )
}

private fun Modifier.touchCompatibleClick(
    enabledState: State<Boolean>,
    onClickState: State<() -> Unit>,
): Modifier = pointerInput(enabledState, onClickState) {
    awaitEachGesture {
        val down = awaitFirstDown(
            requireUnconsumed = false,
            pass = PointerEventPass.Initial,
        )
        if (!enabledState.value || down.isConsumed) return@awaitEachGesture
        val pointerId = down.id
        val downPosition = down.position
        var moved = false

        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == pointerId } ?: break
            if ((change.position - downPosition).getDistance() > viewConfiguration.touchSlop) {
                moved = true
            }
            if (!change.pressed && change.previousPressed) {
                val withinBounds = change.position.x in 0f..size.width.toFloat() &&
                    change.position.y in 0f..size.height.toFloat()
                if (enabledState.value && !moved && withinBounds) {
                    change.consume()
                    onClickState.value()
                }
                break
            }
            if (!change.pressed) break
        }
    }
}
