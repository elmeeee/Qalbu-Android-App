package app.kamy.saatApp.features.tools.support

import android.content.Context
import android.util.AtomicFile
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// This file is excluded from Android Auto Backup and from account synchronization.
private class WorshipChoiceStore(context: Context) {
    private val file = File(context.noBackupFilesDir, "worship-choice")
    private val atomic = AtomicFile(file)

    fun read(): Boolean = if (!file.exists()) false else
        atomic.openRead().bufferedReader().use {
            check(it.readText() == "1")
            true
        }

    fun save(enabled: Boolean) {
        if (!enabled) {
            atomic.delete()
            check(!file.exists())
            return
        }
        val stream = atomic.startWrite()
        try {
            stream.write("1".toByteArray(Charsets.UTF_8))
            atomic.finishWrite(stream)
        } catch (error: Exception) {
            atomic.failWrite(stream)
            throw error
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorshipSupportScreen(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember(context) { WorshipChoiceStore(context) }
    val scope = rememberCoroutineScope()
    var choice by remember { mutableStateOf<Boolean?>(null) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableStateOf(0) }

    LaunchedEffect(store, loadAttempt) {
        busy = true
        val result = withContext(Dispatchers.IO) { runCatching { store.read() } }
        choice = result.getOrNull()
        failed = result.isFailure
        busy = false
    }

    fun save(value: Boolean) {
        if (busy) return
        busy = true
        scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { store.save(value) } }
            if (result.isSuccess) choice = value
            failed = result.isFailure
            busy = false
        }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.worship_support_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        )
    }) { inset ->
        Column(
            Modifier.fillMaxSize().padding(inset).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.worship_support_desc), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.worship_support_privacy), style = MaterialTheme.typography.bodyMedium)
            if (choice != null) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.worship_support_toggle), Modifier.weight(1f))
                    Switch(checked = choice == true, enabled = !busy, onCheckedChange = {
                        if (it) save(true) else confirmDelete = true
                    })
                }
                Text(stringResource(R.string.worship_support_options), style = MaterialTheme.typography.bodyMedium)
                if (choice == true) {
                    TextButton(onClick = { confirmDelete = true }, enabled = !busy) {
                        Text(stringResource(R.string.worship_support_clear))
                    }
                }
            }
            if (failed) {
                Text(stringResource(R.string.worship_support_error), color = MaterialTheme.colorScheme.error)
                if (choice == null) Button(onClick = { loadAttempt++ }) { Text(stringResource(R.string.retry)) }
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.worship_support_clear)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; save(false) }) {
                    Text(stringResource(R.string.worship_support_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
