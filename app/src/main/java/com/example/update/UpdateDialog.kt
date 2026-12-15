package com.example.update

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@Composable
internal fun UpdateDialog(automatic: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var available by remember { mutableStateOf<ReleaseUpdate.Release?>(null) }
    var message by remember { mutableStateOf("Checking GitHub for a newer release…") }
    var busy by remember { mutableStateOf(true) }
    val transfer = remember { MutableStateFlow<Float?>(null) }
    val progress by transfer.collectAsState()
    LaunchedEffect(Unit) {
        try {
            val result = ReleaseUpdate.check()
            available = result.release
            message = if (result.release == null) result.message else "Android will ask you to confirm installation."
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { message = "Couldn’t check for updates. Check your connection and try again." }
        finally { busy = false }
        if (automatic && available == null) onClose()
    }
    if (automatic && available == null) return
    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        title = { Text(if (available == null) "App updates" else "Update available") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Installed: ${BuildConfig.VERSION_NAME}")
                val release = available
                if (release != null) {
                    Text(release.tag, style = MaterialTheme.typography.titleMedium)
                    if (release.description.isNotBlank()) Text(release.description)
                    Text(message, style = MaterialTheme.typography.bodySmall)
                } else Text(message)
                val p = progress
                if (p != null && busy) LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth())
                else if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            val release = available
            if (release == null) TextButton(enabled = !busy, onClick = onClose) { Text("Done") }
            else TextButton(enabled = !busy, onClick = {
                busy = true
                scope.launch {
                    try {
                        if (!ReleaseUpdate.permitInstall(context)) {
                            message = "Allow installs from Notes in Android settings, then return and tap Download & install again."
                        } else {
                            message = "Downloading and verifying the APK…"
                            transfer.value = 0f
                            val file = ReleaseUpdate.download(context, release) { transfer.value = it }
                            ReleaseUpdate.install(context, file)
                            onClose()
                        }
                    } catch (e: CancellationException) { throw e }
                    catch (e: IllegalStateException) { message = e.message ?: "Couldn’t install this update." }
                    catch (_: Exception) { message = "Couldn’t download or open the installer. Try again." }
                    finally { busy = false; transfer.value = null }
                }
            }) { Text("Download & install") }
        },
        dismissButton = { if (available != null) TextButton(enabled = !busy, onClick = onClose) { Text("Later") } }
    )
}
