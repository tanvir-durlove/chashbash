package com.tanvir.chashbash.feature.auth

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tanvir.chashbash.R
import com.tanvir.chashbash.data.AuthRepository
import com.tanvir.chashbash.data.LocalDataStore
import com.tanvir.chashbash.data.SignInResult
import com.tanvir.chashbash.domain.auth.AccountDeletionOutcome
import com.tanvir.chashbash.domain.auth.AuthState
import kotlinx.coroutines.launch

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
    val scope = rememberCoroutineScope()

    DisposableEffect(repository) {
        val listener = repository.addStateListener { state = it }
        onDispose { repository.removeStateListener(listener) }
    }

    fun handle(result: SignInResult) {
        working = false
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
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        TextButton(onClick = onBack) {
            Text(text = stringResource(R.string.auth_back))
        }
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
                OutlinedButton(
                    onClick = {
                        val json = LocalDataStore.exportJson(context)
                        val subject = context.getString(R.string.export_data_subject)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_SUBJECT, subject)
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        context.startActivity(Intent.createChooser(intent, null))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                ) {
                    Text(text = stringResource(R.string.export_data_button))
                }
                TextButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.delete_account_button),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            AuthState.SignedOut -> {
                Button(
                    onClick = {
                        if (activity == null) {
                            messageRes = R.string.auth_failed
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
                            messageRes = R.string.auth_failed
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
                OutlinedButton(
                    onClick = {
                        val json = LocalDataStore.exportJson(context)
                        val subject = context.getString(R.string.export_data_subject)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_SUBJECT, subject)
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        context.startActivity(Intent.createChooser(intent, null))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                ) {
                    Text(text = stringResource(R.string.export_data_button))
                }
                TextButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.delete_local_button),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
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
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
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
