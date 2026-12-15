package com.example.cloud

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

@Composable
internal fun CloudDialog(onClose: () -> Unit) {
    val context = LocalContext.current
    val cloud = remember(context) { NotesBackup(context.applicationContext) }
    val auth = cloud.auth
    val scope = rememberCoroutineScope()
    var account by remember { mutableStateOf(auth?.currentUser?.email) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("") }
    fun run(fallback: String, block: suspend () -> String) {
        if (busy) return
        busy = true
        scope.launch {
            try { message = withTimeout(45_000) { block() } }
            catch (_: kotlinx.coroutines.TimeoutCancellationException) { message = "This took too long. Check your connection and try again." }
            catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { message = e.message ?: fallback }
            catch (_: Exception) { message = fallback }
            finally { account = auth?.currentUser?.email; busy = false }
        }
    }
    val title = when (action) {
        "backup" -> "Replace the cloud backup?"
        "delete" -> "Delete the cloud backup?"
        else -> "Cloud backup"
    }
    AlertDialog(
        onDismissRequest = { if (!busy) onClose() }, title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                if (action.isNotEmpty()) {
                    Text(if (action == "backup") "Upload this device’s notes to Firebase. This replaces the previous backup for this account." else "Remove the saved copy from Firebase. Notes on this device will stay.")
                } else if (auth == null) {
                    Text("Cloud backup hasn’t been configured in this build. Notes still work offline.")
                } else if (account == null) {
                    Text("Notes stay on this device unless you choose Back up. Use the same account on another phone to restore.")
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, enabled = !busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, enabled = !busy, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(enabled = !busy && email.isNotBlank() && password.isNotEmpty(), onClick = {
                            run("Sign-in failed. Check your details and try again.") {
                                auth.signInWithEmailAndPassword(email.trim(), password).await(); password = ""; "Signed in."
                            }
                        }) { Text("Sign in") }
                        TextButton(enabled = !busy && email.isNotBlank() && password.length >= 6, onClick = {
                            run("Couldn’t create the account. Check the email and password, or try signing in.") {
                                val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
                                password = ""
                                user?.sendEmailVerification()?.await()
                                "Check your inbox to verify the account before backing up."
                            }
                        }) { Text("Create account") }
                    }
                    TextButton(enabled = !busy && email.isNotBlank(), onClick = {
                        run("Couldn’t request a reset. Check the email and try again.") {
                            auth.sendPasswordResetEmail(email.trim()).await(); "If an account exists, check your inbox for a reset email."
                        }
                    }) { Text("Reset password") }
                } else {
                    Text(account.orEmpty(), style = MaterialTheme.typography.titleSmall)
                    Text("This is a manual backup, not live sync. Restore adds missing notes and never overwrites local edits.")
                    if (auth.currentUser?.isEmailVerified == false) {
                        TextButton(enabled = !busy, onClick = {
                            run("Couldn’t send verification right now.") { auth.currentUser?.sendEmailVerification()?.await(); "Verification email requested." }
                        }) { Text("Resend verification email") }
                    }
                    TextButton(enabled = !busy, onClick = { action = "backup" }) { Text("Back up this device") }
                    TextButton(enabled = !busy, onClick = {
                        run("Couldn’t restore. No local notes were replaced.") {
                            val count = cloud.restore()
                            if (count == 0) "No new notes to restore." else "Restored $count notes."
                        }
                    }) { Text("Restore notes") }
                    TextButton(enabled = !busy, onClick = { action = "delete" }) { Text("Delete cloud copy") }
                    TextButton(enabled = !busy, onClick = { auth.signOut(); account = null; message = ""; password = "" }) { Text("Sign out") }
                }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (message.isNotBlank() && action.isEmpty()) Text(message, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            if (action.isEmpty()) TextButton(enabled = !busy, onClick = onClose) { Text("Done") }
            else TextButton(onClick = {
                val upload = action == "backup"
                action = ""
                run("Cloud backup couldn’t complete. Check your connection and try again.") {
                    if (upload) { val count = cloud.upload(); "Backed up $count notes." }
                    else { cloud.delete(); "Cloud copy deleted." }
                }
            }) { Text(if (action == "backup") "Back up" else "Delete cloud copy") }
        },
        dismissButton = if (action.isNotEmpty()) ({ TextButton(onClick = { action = "" }) { Text("Cancel") } }) else null
    )
}
