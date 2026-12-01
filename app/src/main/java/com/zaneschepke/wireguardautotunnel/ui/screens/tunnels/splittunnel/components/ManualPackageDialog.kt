package com.zaneschepke.wireguardautotunnel.ui.screens.tunnels.splittunnel.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.zaneschepke.wireguardautotunnel.R

@Composable
internal fun ManualPackageDialog(
    initialValue: String,
    selectedPackages: Set<String>,
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var input by rememberSaveable { mutableStateOf(initialValue) }
    val validation =
        validateManualPackageName(input, LocalContext.current.packageName, selectedPackages)
    val error =
        when (validation) {
            ManualPackageValidation.INVALID -> R.string.split_package_invalid
            ManualPackageValidation.SELF -> R.string.split_package_self
            ManualPackageValidation.ALREADY_SELECTED -> R.string.split_package_duplicate
            ManualPackageValidation.EMPTY,
            ManualPackageValidation.VALID -> null
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.split_add_package)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.split_manual_package_notice))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.split_package_name)) },
                    placeholder = { Text("com.example.app") },
                    singleLine = true,
                    isError = error != null,
                    supportingText =
                        if (error != null) {
                            { Text(stringResource(error)) }
                        } else null,
                    keyboardOptions =
                        KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrectEnabled = false,
                        ),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = validation == ManualPackageValidation.VALID,
                onClick = { onAdd(input.trim()) },
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}
