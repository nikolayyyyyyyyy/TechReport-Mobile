package com.example.techreport_mobile.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.techreport_mobile.R
import com.example.techreport_mobile.ui.common.asString
import com.example.techreport_mobile.data.model.AppError

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.events.collect {
            event -> when(event){
                LoginEvent.Success -> onLoginSuccess()
            }
        }
    }

    LoginContent(
        uiState = uiState,
        onEmployeeNumberChange = viewModel::onEmployeeNumberChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onLoginClick = viewModel::onLoginClick,
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEmployeeNumberChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLoginClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .safeDrawingPadding()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(
            10.dp,
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
            textAlign = TextAlign.Center,
            modifier = Modifier.background(
                color =  Color.Blue,
                shape = RoundedCornerShape(10.dp)
            ).padding(15.dp),
            color = Color.White
        )

        OutlinedTextField(
            value = uiState.employeeNumber,
            onValueChange = {onEmployeeNumberChange(it)},
            label = {Text(stringResource(R.string.employee_number))},
            enabled = !uiState.isLoading,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            isError = uiState.employeeNumberError != null,
            supportingText = uiState.employeeNumberError?.let { error ->
                { Text(error) }
            }
        )

        OutlinedTextField(
            value = uiState.password,
            onValueChange = {onPasswordChange(it)},
            label = {Text(stringResource(R.string.password))},
            enabled = !uiState.isLoading,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = onTogglePasswordVisibility) {
                    Text(if(uiState.isPasswordVisible) stringResource(R.string.hide) else stringResource(R.string.show))
                }
            },
            isError = uiState.passwordError != null,
            supportingText = uiState.passwordError?.let { error ->
                { Text(error) }
            }
        )

        if(uiState.error != null){
            Text(
                text = uiState.error.asString(),
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            onClick = {onLoginClick()},
            enabled = uiState.canSubmit,
            modifier = Modifier.width(250.dp)
                .padding(15.dp)
        ) {
            if(!uiState.isLoading){
                Text(
                    text =  stringResource(R.string.login),
                    fontSize = 20.sp
                )
            } else {
                CircularProgressIndicator(Modifier.size(20.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentValidationPreview() {
    LoginContent(
        uiState = LoginUiState(
            employeeNumber = "123",
            password = "abc",
            employeeNumberError = "Номерът трябва да е 10 символа.",
            passwordError = "Паролата трябва да е поне 8 символа."
        ),
        onEmployeeNumberChange = {},
        onPasswordChange = {},
        onTogglePasswordVisibility = {},
        onLoginClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginContentEmptyPreview() {
    LoginContent(
        uiState = LoginUiState(),
        onEmployeeNumberChange = {},
        onPasswordChange = {},
        onTogglePasswordVisibility = {},
        onLoginClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginContentLoadingPreview() {
    LoginContent(
        uiState = LoginUiState(employeeNumber = "EMP-123456", password = "password", isLoading = true),
        onEmployeeNumberChange = {},
        onPasswordChange = {},
        onTogglePasswordVisibility = {},
        onLoginClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginContentErrorPreview() {
    LoginContent(
        uiState = LoginUiState(
            employeeNumber = "EMP-123456",
            password = "wrongpass",
            error = AppError.Server("Invalid credentials.")
        ),
        onEmployeeNumberChange = {},
        onPasswordChange = {},
        onTogglePasswordVisibility = {},
        onLoginClick = {}
    )
}
