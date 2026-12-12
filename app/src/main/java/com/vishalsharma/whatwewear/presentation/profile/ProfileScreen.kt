package com.vishalsharma.whatwewear.presentation.profile

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.vishalsharma.whatwewear.R
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.presentation.components.textfields.PasswordTextField
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.ui.theme.AppText
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val deleteState by viewModel.deleteState.collectAsStateWithLifecycle()

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }

    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }

    // Google users confirm with Google. The code is the same as on the login screen.
    val activity = context as Activity
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(activity) }
    val googleRequest = remember {
        GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(
                    context.getString(R.string.default_web_client_id)
                ).build()
            )
            .build()
    }

    fun confirmWithGoogle() {
        scope.launch {
            try {
                val result = credentialManager.getCredential(context = activity, request = googleRequest)
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val google = GoogleIdTokenCredential.createFrom(credential.data)
                    viewModel.deleteWithGoogle(google.idToken)
                }
            } catch (e: GetCredentialCancellationException) {
                // The user closed the Google sheet. Nothing was deleted.
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Google sign-in didn't work. Please try again.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    LaunchedEffect(deleteState.done) {
        if (deleteState.done) {
            showDeleteDialog = false
            onLoggedOut()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Profile",
            style = AppText.Display,
            color = AppColors.Ink,
            modifier = Modifier.semantics { heading() }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(AppColors.Surface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.name.firstOrNull()?.uppercase() ?: "U",
                    style = AppText.Headline,
                    color = AppColors.Ink
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = viewModel.name, style = AppText.Headline, color = AppColors.Ink)
                if (viewModel.email.isNotBlank()) {
                    Text(text = viewModel.email, style = AppText.BodyLarge, color = AppColors.Muted)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        HorizontalDivider(color = AppColors.Divider)
        Spacer(modifier = Modifier.height(24.dp))

        FlatButton(
            text = "Log out",
            outlined = true,
            onClick = { showLogoutDialog = true }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button) {
                    password = ""
                    viewModel.clearDeleteError()
                    showDeleteDialog = true
                }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Delete account", style = AppText.Button, color = AppColors.Danger)
        }

        Spacer(modifier = Modifier.weight(1f))

        if (version.isNotBlank()) {
            Text(
                text = "WHATWEWEAR  ·  VERSION $version",
                style = AppText.Label.copy(fontFamily = AppFonts.Mono, letterSpacing = 1.sp),
                color = AppColors.Muted,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp)
            )
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = AppColors.Background,
            title = { Text("Log out?", style = AppText.Headline, color = AppColors.Ink) },
            text = {
                Text(
                    "You can log back in anytime. Your wardrobe stays saved.",
                    style = AppText.Body, color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.signOut()
                    onLoggedOut()
                }) { Text("Log out", style = AppText.Button, color = AppColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", style = AppText.Button, color = AppColors.Ink)
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!deleteState.isWorking) showDeleteDialog = false },
            containerColor = AppColors.Background,
            title = { Text("Delete your account?", style = AppText.Headline, color = AppColors.Ink) },
            text = {
                Column {
                    Text(
                        "This permanently deletes your wardrobe, your wear history and your login. " +
                                "It can't be undone.",
                        style = AppText.Body, color = AppColors.Muted
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (viewModel.usesPassword) {
                        Text(
                            text = "Enter your password to confirm.",
                            style = AppText.Body,
                            color = AppColors.Muted
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PasswordTextField(
                            value = password,
                            onValueChange = { password = it }
                        )
                    } else {
                        Text(
                            text = "Confirm with Google to continue.",
                            style = AppText.Body,
                            color = AppColors.Muted
                        )
                    }

                    deleteState.error?.let {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = it, style = AppText.Body, color = AppColors.Danger)
                    }

                    if (deleteState.isWorking) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = AppColors.Ink
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Deleting your account…", style = AppText.Body, color = AppColors.Ink)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !deleteState.isWorking &&
                            (!viewModel.usesPassword || password.isNotBlank()),
                    onClick = {
                        if (viewModel.usesPassword) viewModel.deleteWithPassword(password)
                        else confirmWithGoogle()
                    }
                ) {
                    Text(
                        text = if (viewModel.usesPassword) "Delete account" else "Confirm with Google",
                        style = AppText.Button,
                        color = AppColors.Danger
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !deleteState.isWorking,
                    onClick = { showDeleteDialog = false }
                ) { Text("Cancel", style = AppText.Button, color = AppColors.Ink) }
            }
        )
    }
}