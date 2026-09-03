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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.data.model.SPECIALTIES_LIST
import com.medconect.ui.components.MedConectButton
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterDoctorScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRegister: (String, String, String, String, String, String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var crm by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isExpanded by remember { mutableStateOf(false) }
    var selectedSpecialty by remember { mutableStateOf(SPECIALTIES_LIST.first()) }
    var customSpecialty by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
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
                    text = "Cadastro Profissional",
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
                placeholder = { Text("Ex: Dr. Alan") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localError = null },
                    label = { Text("E-mail") },
                    placeholder = { Text("nome@medconect.com.br") },
                    modifier = Modifier.weight(1.5f),
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = crm,
                    onValueChange = { crm = it; localError = null },
                    label = { Text("CRM (Números/UF) *") },
                    placeholder = { Text("Ex: 123456/SP") },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                )
            }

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

            // Menu suspenso de Especialidades
            ExposedDropdownMenuBox(
                expanded = isExpanded,
                onExpandedChange = { if (!isLoading) isExpanded = !isExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedSpecialty,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Especialidade Principal *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    enabled = !isLoading
                )

                ExposedDropdownMenu(
                    expanded = isExpanded,
                    onDismissRequest = { isExpanded = false }
                ) {
                    SPECIALTIES_LIST.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                selectedSpecialty = item
                                isExpanded = false
                                localError = null
                            }
                        )
                    }
                }
            }

            // Campo de texto adicional se escolher "Outras"
            if (selectedSpecialty == "Outras") {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = customSpecialty,
                    onValueChange = { customSpecialty = it; localError = null },
                    label = { Text("Especifique a Especialidade *") },
                    placeholder = { Text("Ex: Cirurgia Cardíaca") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = education,
                onValueChange = { education = it; localError = null },
                label = { Text("Histórico de Formação Acadêmica (Opcional)") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                placeholder = { Text("Descreva graduação, pós graduação, mestrado...") },
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color(0xFFE0F2F1),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "O CRM será avaliado matematicamente e em sigilo. O médico poderá conectar a sua conta do Google Agenda no painel de configurações pós-cadastro para ativar o bloqueio passivo de conflitos.",
                    fontSize = 10.sp,
                    color = Color(0xFF00695C),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                MedConectButton(
                    text = "Concluir Registro Médico",
                    onClick = {
                        val finalSpecialty = if (selectedSpecialty == "Outras") customSpecialty.trim() else selectedSpecialty
                        when {
                            name.isBlank() || email.isBlank() || crm.isBlank() -> {
                                localError = "Por favor, preencha todos os campos obrigatórios."
                            }
                            selectedSpecialty == "Outras" && customSpecialty.isBlank() -> {
                                localError = "Por favor, especifique qual é a sua especialidade."
                            }
                            password.length < 6 -> {
                                localError = "A senha deve ter no mínimo 6 caracteres."
                            }
                            password != confirmPassword -> {
                                localError = "As senhas não coincidem."
                            }
                            else -> {
                                localError = null
                                onRegister(name, email, crm, password, finalSpecialty, education)
                            }
                        }
                    },
                    containerColor = Color(0xFF1E293B)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun RegisterDoctorPreview() {
    MedConectTheme {
        RegisterDoctorScreen(
            onRegister = { _, _, _, _, _, _ -> },
            onNavigateBack = {}
        )
    }
}
