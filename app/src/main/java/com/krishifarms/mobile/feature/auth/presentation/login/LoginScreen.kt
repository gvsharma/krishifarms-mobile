package com.krishifarms.mobile.feature.auth.presentation.login

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.ui.components.KfCard
import com.krishifarms.mobile.feature.auth.presentation.AuthViewModel
import com.krishifarms.mobile.feature.auth.presentation.LoginUiState

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val loginUiState by viewModel.loginUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val activity = LocalContext.current as ComponentActivity

    LaunchedEffect(loginUiState) {
        val form = loginUiState as? LoginUiState.Form ?: return@LaunchedEffect
        form.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (val state = loginUiState) {
            is LoginUiState.Form -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(innerPadding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LoginHeader()
                    Spacer(modifier = Modifier.height(32.dp))

                    KfCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Text(
                                text = when (state.step) {
                                    LoginStep.MOBILE -> stringResource(R.string.login_title)
                                    LoginStep.OTP -> stringResource(R.string.otp_title)
                                },
                                style = MaterialTheme.typography.titleLarge,
                            )

                            if (state.step == LoginStep.OTP) {
                                Text(
                                    text = stringResource(R.string.otp_subtitle, state.mobile),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            val textFieldColors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                            )

                            when (state.step) {
                                LoginStep.MOBILE -> {
                                    OutlinedTextField(
                                        value = state.mobile,
                                        onValueChange = viewModel::onMobileChanged,
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text(stringResource(R.string.mobile_number_label)) },
                                        placeholder = { Text(stringResource(R.string.mobile_number_hint)) },
                                        supportingText = state.mobileError?.let { error ->
                                            { Text(stringResource(error.messageRes)) }
                                        },
                                        isError = state.mobileError != null,
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        colors = textFieldColors,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Phone,
                                            imeAction = ImeAction.Done,
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                focusManager.clearFocus()
                                                if (!state.isSubmitting) viewModel.sendOtp(activity)
                                            },
                                        ),
                                    )

                                    RememberMeRow(
                                        checked = state.rememberLogin,
                                        onCheckedChange = viewModel::onRememberLoginChanged,
                                    )

                                    Button(
                                        onClick = { viewModel.sendOtp(activity) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        enabled = !state.isSubmitting,
                                        shape = MaterialTheme.shapes.medium,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                    ) {
                                        SubmitLabel(
                                            isSubmitting = state.isSubmitting,
                                            label = stringResource(R.string.send_otp_button),
                                        )
                                    }
                                }

                                LoginStep.OTP -> {
                                    OutlinedTextField(
                                        value = state.otp,
                                        onValueChange = viewModel::onOtpChanged,
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text(stringResource(R.string.otp_label)) },
                                        placeholder = { Text(stringResource(R.string.otp_hint)) },
                                        supportingText = state.otpError?.let { error ->
                                            { Text(stringResource(error.messageRes)) }
                                        },
                                        isError = state.otpError != null,
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        colors = textFieldColors,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            imeAction = ImeAction.Done,
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                focusManager.clearFocus()
                                                if (!state.isSubmitting) viewModel.verifyOtpAndLogin()
                                            },
                                        ),
                                    )

                                    Button(
                                        onClick = viewModel::verifyOtpAndLogin,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        enabled = !state.isSubmitting,
                                        shape = MaterialTheme.shapes.medium,
                                    ) {
                                        SubmitLabel(
                                            isSubmitting = state.isSubmitting,
                                            label = stringResource(R.string.verify_otp_button),
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = viewModel::backToMobileStep,
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !state.isSubmitting,
                                    ) {
                                        Text(stringResource(R.string.change_mobile_button))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LoginUiState.Success -> Unit
        }
    }
}

@Composable
private fun LoginHeader() {
    Box(
        modifier = Modifier
            .size(72.dp)
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.large,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Agriculture,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.login_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun SubmitLabel(isSubmitting: Boolean, label: String) {
    if (isSubmitting) {
        CircularProgressIndicator(
            modifier = Modifier.height(24.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    } else {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun RememberMeRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(
            text = stringResource(R.string.remember_login),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}
