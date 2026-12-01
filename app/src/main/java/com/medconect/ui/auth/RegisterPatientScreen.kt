package com.medconect.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.R
import com.medconect.ui.components.MedConectButton
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

fun formatCpfOnComplete(raw: String): String {
    val digits = raw.filter { it.isDigit() }.take(11)
    return if (digits.length == 11) {
        "${digits.substring(0, 3)}.${digits.substring(3, 6)}.${digits.substring(6, 9)}-${digits.substring(9)}"
    } else {
        digits
    }
}

fun formatDateOnComplete(raw: String): String {
    val digits = raw.filter { it.isDigit() }.take(8)
    return if (digits.length == 8) {
        "${digits.substring(0, 2)}/${digits.substring(2, 4)}/${digits.substring(4)}"
    } else {
        digits
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPatientScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRegister: (String, String, String, String, String, Int, Double) -> Unit,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    val errFillNameEmail = stringResource(R.string.error_fill_name_email)
    val errInvalidEmail = stringResource(R.string.error_invalid_email)
    val errPasswordMinLength = stringResource(R.string.error_password_min_length)
    val errPasswordsDontMatch = stringResource(R.string.error_passwords_dont_match)
    val errCpfDigits = stringResource(R.string.error_cpf_11_digits)
    val errDateFormat = stringResource(R.string.error_birth_date_format)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(TealPrimary),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.subtitle_realtime_records),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 10.sp
                )
            }
        }

        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.patient_registration_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.back),
                    color = TealPrimary,
                    modifier = Modifier.clickable { onNavigateBack() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            val displayError = localError ?: errorMessage
            if (displayError != null) {
                Surface(
                    color = Color(0xFFFEE2E2),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Text(
                        text = displayError,
                        color = Color(0xFF991B1B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; localError = null },
                label = { Text(stringResource(R.string.full_name)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; localError = null },
                label = { Text(stringResource(R.string.email)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null },
                    label = { Text(stringResource(R.string.password_min_6)) },
                    modifier = Modifier.weight(1f),
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; localError = null },
                    label = { Text(stringResource(R.string.confirm_password)) },
                    modifier = Modifier.weight(1f),
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !isLoading
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = cpf,
                    onValueChange = { input -> 
                        val digits = input.filter { it.isDigit() }.take(11)
                        cpf = formatCpfOnComplete(digits)
                        localError = null 
                    },
                    label = { Text(stringResource(R.string.cpf)) },
                    placeholder = { Text(stringResource(R.string.cpf_placeholder)) },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            if (!focusState.isFocused && cpf.isNotBlank()) {
                                cpf = formatCpfOnComplete(cpf)
                            }
                        },
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { input -> 
                        val digits = input.filter { it.isDigit() }.take(8)
                        birthDate = formatDateOnComplete(digits)
                        localError = null 
                    },
                    label = { Text(stringResource(R.string.birth_date)) },
                    placeholder = { Text(stringResource(R.string.date_placeholder)) },
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            if (!focusState.isFocused && birthDate.isNotBlank()) {
                                birthDate = formatDateOnComplete(birthDate)
                            }
                        },
                    enabled = !isLoading
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it; localError = null },
                    label = { Text(stringResource(R.string.height_cm)) },
                    placeholder = { Text(stringResource(R.string.height_placeholder)) },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it; localError = null },
                    label = { Text(stringResource(R.string.weight_kg)) },
                    placeholder = { Text(stringResource(R.string.weight_placeholder)) },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                MedConectButton(
                    text = stringResource(R.string.complete_registration),
                    onClick = {
                        val cpfDigits = cpf.filter { it.isDigit() }
                        val dateDigits = birthDate.filter { it.isDigit() }

                        when {
                            name.isBlank() || email.isBlank() -> {
                                localError = errFillNameEmail
                            }
                            !email.contains("@") || !email.contains(".") -> {
                                localError = errInvalidEmail
                            }
                            password.length < 6 -> {
                                localError = errPasswordMinLength
                            }
                            password != confirmPassword -> {
                                localError = errPasswordsDontMatch
                            }
                            cpfDigits.length < 11 -> {
                                localError = errCpfDigits
                            }
                            dateDigits.length < 8 -> {
                                localError = errDateFormat
                            }
                            else -> {
                                localError = null
                                onRegister(
                                    name,
                                    email,
                                    password,
                                    formatCpfOnComplete(cpfDigits),
                                    formatDateOnComplete(dateDigits),
                                    height.toIntOrNull() ?: 0,
                                    weight.toDoubleOrNull() ?: 0.0
                                )
                            }
                        }
                    },
                    containerColor = TealPrimary
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun RegisterPatientPreview() {
    MedConectTheme {
        RegisterPatientScreen(
            onRegister = { _, _, _, _, _, _, _ -> },
            onNavigateBack = {}
        )
    }
}
