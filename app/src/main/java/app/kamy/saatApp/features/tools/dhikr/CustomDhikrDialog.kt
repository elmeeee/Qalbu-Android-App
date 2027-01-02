package app.kamy.saatApp.features.tools.dhikr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.R
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.tasbih.CustomDhikr
import app.kamy.saatApp.domain.tasbih.TasbihCustomRules

@Composable
fun AddCustomTargetDialog(
    onAdd: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val targetErrorText = stringResource(R.string.tasbih_custom_target_error)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tasbih_custom_target_title), fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }.take(4)
                        error = null
                    },
                    label = { Text(stringResource(R.string.tasbih_custom_target_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = error != null,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = TasbihCustomRules.parseAndValidateTarget(input)
                if (parsed == null) {
                    error = targetErrorText
                } else {
                    onAdd(parsed)
                    onDismiss()
                }
            }) {
                Text(stringResource(R.string.save), color = SaatColors.DeepEmerald, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun CustomDhikrEditorDialog(
    existing: CustomDhikr? = null,
    onSave: (CustomDhikr) -> Unit,
    onDelete: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var latin by remember(existing) { mutableStateOf(existing?.latin.orEmpty()) }
    var arabic by remember(existing) { mutableStateOf(existing?.arabic.orEmpty()) }
    var meaning by remember(existing) { mutableStateOf(existing?.meaning.orEmpty()) }
    var targetText by remember(existing) { mutableStateOf((existing?.target ?: 33).toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    val latinErrorText = stringResource(R.string.tasbih_custom_latin_error)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (existing == null) R.string.tasbih_add_custom_btn else R.string.tasbih_edit_custom_title
                ),
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latin,
                    onValueChange = {
                        latin = it
                        error = null
                    },
                    label = { Text(stringResource(R.string.tasbih_custom_latin_label)) },
                    placeholder = { Text(stringResource(R.string.tasbih_custom_latin_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text(stringResource(R.string.tasbih_custom_arabic_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text(stringResource(R.string.tasbih_custom_meaning_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text(stringResource(R.string.tasbih_custom_target_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsedTarget = TasbihCustomRules.parseAndValidateTarget(targetText) ?: 33
                val validated = TasbihCustomRules.validateCustomDhikr(
                    latin = latin,
                    arabic = arabic,
                    meaning = meaning,
                    target = parsedTarget,
                    existingId = existing?.id
                )
                if (validated == null) {
                    error = latinErrorText
                } else {
                    onSave(validated)
                    onDismiss()
                }
            }) {
                Text(stringResource(R.string.save), color = SaatColors.DeepEmerald, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            if (existing != null && onDelete != null) {
                TextButton(onClick = {
                    onDelete(existing.id)
                    onDismiss()
                }) {
                    Text(stringResource(R.string.tasbih_delete), color = MaterialTheme.colorScheme.error)
                }
            }
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
