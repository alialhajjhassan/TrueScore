package org.example.truescore.ui.components

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.example.truescore.R

/**
 * A modal dialog that shows a Material 3 [DatePicker] with confirm and cancel buttons.
 *
 * This composable leverages [DatePickerDialog] to display a date selection UI.
 * It allows the user to pick a date and dismiss the dialog via an OK or Cancel button.
 *
 * @param datePickerState The [DatePickerState] that manages the selected date and picker state.
 *                        Defaults to a remembered state via [rememberDatePickerState].
 * @param onDismiss Callback triggered when the dialog is dismissed, either via confirm or cancel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    datePickerState: DatePickerState = rememberDatePickerState(),
    onDismiss: () -> Unit
) {
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }
            ) {
                Text(text = stringResource(id = R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss ) {
                Text(text = stringResource(id = R.string.cancel))
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

