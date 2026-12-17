package com.tanvir.chashbash.feature.auth

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.AuthRepository
import com.tanvir.chashbash.data.LocalDataStore
import com.tanvir.chashbash.domain.auth.AccountDeletionOutcome
import com.tanvir.chashbash.data.SignInResult
import com.tanvir.chashbash.domain.auth.AuthState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Google / Facebook login. Optional: the whole app works signed-out. */
@Composable
fun LoginScreen(
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val repository = remember { AuthRepository(context) }
    var state by remember { mutableStateOf(repository.currentState()) }
    var working by remember { mutableStateOf(false) }
    var messageRes by remember { mutableStateOf<Int?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var messageIsError by remember { mutableStateOf(true) }
    // Backup parsed and validated, waiting for overwrite confirmation.
    var pendingImport by remember { mutableStateOf<Map<String, Map<String, Any>>?>(null) }
    val scope = rememberCoroutineScope()

    fun showMessage(res: Int, isError: Boolean = true) {
        messageRes = res
        messageIsError = isError
    }

    // Import (T-13a): pick the backup file, validate it fully, and only
    // then ask before overwriting. A wrong file changes nothing.
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        working = true
        messageRes = null
        scope.launch {
            val parsed = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.use { it.readText() }
                        ?: throw IllegalArgumentException("Unreadable file")
                    // Backups are small; refuse anything implausibly large.
                    require(text.length <= MAX_IMPORT_CHARS) { "Backup too large" }
                    LocalDataStore.decodeImport(text)
                }
            }
            working = false
            parsed.onSuccess { pendingImport = it }
                .onFailure { showMessage(R.string.import_data_invalid) }
        }
    }

    DisposableEffect(repository) {
        val listener = repository.addStateListener { state = it }
        onDispose { repository.removeStateListener(listener) }
    }

    fun handle(result: SignInResult) {
        working = false
        messageIsError = true
        messageRes = when (result) {
            SignInResult.Success -> null
            SignInResult.Cancelled -> R.string.auth_cancelled
            SignInResult.SetupPending -> R.string.auth_setup_pending
            is SignInResult.Failed -> R.string.auth_failed
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        TextButton(onClick = onBack) {
            Text(text = stringResource(R.string.auth_back))
        }
        Image(
            painter = painterResource(R.drawable.illustration_onboarding_dawn_field),
            contentDescription = stringResource(R.string.illustration_desc),
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        )
        Text(
            text = stringResource(R.string.auth_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = stringResource(R.string.auth_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 12.dp),
        )

        when (val current = state) {
            is AuthState.SignedIn -> {
                Text(
                    text = stringResource(R.string.auth_signed_in_as, current.user.label),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 32.dp),
                )
                OutlinedButton(
                    onClick = { repository.signOut() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                ) {
                    Text(text = stringResource(R.string.auth_sign_out))
                }
            }
            AuthState.SignedOut -> {
                Button(
                    onClick = {
                        if (activity == null) {
                            showMessage(R.string.auth_failed)
                        } else {
                            working = true
                            messageRes = null
                            scope.launch { handle(repository.signInWithGoogle(activity)) }
                        }
                    },
                    enabled = !working,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                ) {
                    Text(text = stringResource(R.string.auth_google))
                }
                OutlinedButton(
                    onClick = {
                        if (activity == null) {
                            showMessage(R.string.auth_failed)
                        } else {
                            working = true
                            messageRes = null
                            scope.launch { handle(repository.signInWithFacebook(activity)) }
                        }
                    },
                    enabled = !working,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                ) {
                    Text(text = stringResource(R.string.auth_facebook))
                }
            }
        }

        // Login is never a gate: a clear way out, right under the
        // primary login actions.
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(52.dp),
        ) {
            Text(text = stringResource(R.string.login_later))
        }

        // Secondary data actions live below a divider so they never
        // clutter the primary login.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Text(
            text = stringResource(R.string.login_more),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp),
        )

        val exportSubject = stringResource(R.string.export_data_subject)
        TextButton(
            onClick = {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, exportSubject)
                    putExtra(Intent.EXTRA_TEXT, LocalDataStore.exportJson(context))
                }
                try {
                    context.startActivity(Intent.createChooser(sendIntent, exportSubject))
                } catch (e: ActivityNotFoundException) {
                    showMessage(R.string.export_data_failed)
                }
            },
            modifier = Modifier.padding(top = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.export_data_button),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        TextButton(
            onClick = { importLauncher.launch(arrayOf("*/*")) },
            enabled = !working,
        ) {
            Text(
                text = stringResource(R.string.import_data_button),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        TextButton(onClick = { confirmDelete = true }) {
            Text(
                text = stringResource(
                    if (state is AuthState.SignedIn) {
                        R.string.delete_account_button
                    } else {
                        R.string.delete_local_button
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (working) {
            Text(
                text = stringResource(R.string.auth_working),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
        messageRes?.let { res ->
            Text(
                text = stringResource(res),
                style = MaterialTheme.typography.bodyMedium,
                color = if (messageIsError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }

    pendingImport?.let { sections ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text(stringResource(R.string.import_data_confirm_title)) },
            text = { Text(stringResource(R.string.import_data_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingImport = null
                        val restored = LocalDataStore.applyImport(context, sections)
                        if (restored) {
                            state = repository.currentState()
                            showMessage(R.string.import_data_done, isError = false)
                        } else {
                            showMessage(R.string.import_data_failed)
                        }
                    },
                ) {
                    Text(stringResource(R.string.import_data_confirm_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) {
                    Text(stringResource(R.string.import_data_confirm_no))
                }
            },
        )
    }

    if (confirmDelete) {
        val signedIn = state is AuthState.SignedIn
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = {
                Text(
                    stringResource(
                        if (signedIn) {
                            R.string.delete_account_confirm_body
                        } else {
                            R.string.delete_local_confirm_body
                        },
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        working = true
                        messageRes = null
                        scope.launch {
                            val outcome = repository.deleteAccount()
                            working = false
                            messageIsError = outcome != AccountDeletionOutcome.DELETED &&
                                outcome != AccountDeletionOutcome.NO_ACCOUNT
                            messageRes = when (outcome) {
                                AccountDeletionOutcome.DELETED -> {
                                    LocalDataStore.deleteAllUserData(context)
                                    state = repository.currentState()
                                    R.string.delete_done
                                }
                                AccountDeletionOutcome.NO_ACCOUNT -> {
                                    LocalDataStore.deleteAllUserData(context)
                                    R.string.delete_local_done
                                }
                                AccountDeletionOutcome.NEEDS_RECENT_LOGIN ->
                                    R.string.delete_needs_recent_login
                                AccountDeletionOutcome.FAILED ->
                                    R.string.delete_failed
                            }
                        }
                    },
                ) {
                    Text(
                        text = stringResource(R.string.delete_confirm_yes),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.delete_confirm_no))
                }
            },
        )
    }
}

/** Upper bound for an import file; real backups are a few KB. */
private const val MAX_IMPORT_CHARS = 5_000_000
