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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                    text = "MedConect",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Prontuários & Consultas em Tempo Real",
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
                    text = "Cadastro Coletivo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Voltar",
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
                label = { Text("Nome Completo") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; localError = null },
                label = { Text("E-mail") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null },
                    label = { Text("Senha (mín. 6 caract.)") },
                    modifier = Modifier.weight(1f),
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; localError = null },
                    label = { Text("Confirmar Senha") },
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
                    label = { Text("CPF") },
                    placeholder = { Text("000.000.000-00") },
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
                    label = { Text("Data de Nascimento") },
                    placeholder = { Text("dd/mm/aaaa") },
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
                    label = { Text("Altura (cm)") },
                    placeholder = { Text("Ex: 175") },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it; localError = null },
                    label = { Text("Peso (kg)") },
                    placeholder = { Text("Ex: 78.5") },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                MedConectButton(
                    text = "Concluir Cadastro",
                    onClick = {
                        val cpfDigits = cpf.filter { it.isDigit() }
                        val dateDigits = birthDate.filter { it.isDigit() }

                        when {
                            name.isBlank() || email.isBlank() -> {
                                localError = "Por favor, preencha o Nome e o E-mail."
                            }
                            !email.contains("@") || !email.contains(".") -> {
                                localError = "O e-mail digitado é inválido."
                            }
                            password.length < 6 -> {
                                localError = "A senha deve conter no mínimo 6 caracteres."
                            }
                            password != confirmPassword -> {
                                localError = "A senha e a confirmação de senha não coincidem."
                            }
                            cpfDigits.length < 11 -> {
                                localError = "O CPF deve conter exatamente 11 dígitos numéricos."
                            }
                            dateDigits.length < 8 -> {
                                localError = "A data de nascimento deve estar no formato dd/mm/aaaa."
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
