package io.github.bodyaant.expressivebypass.ui.designsystem

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.ui.theme.ExpressiveBypassTheme

/** Native M3 TimePickerDialog with the app's OK/Cancel buttons; onConfirm decides whether to dismiss. */
@Composable
fun AppTimePickerDialog(
    title: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    TimePickerDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(title) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text(stringResource(R.string.action_cancel)) }
        },
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun AppTimePickerDialogPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        val state = rememberTimePickerState(initialHour = 22, initialMinute = 0, is24Hour = true)
        AppTimePickerDialog(
            title = "Start time",
            onConfirm = {},
            onDismissRequest = {},
        ) {
            TimePicker(state = state)
        }
    }
}
