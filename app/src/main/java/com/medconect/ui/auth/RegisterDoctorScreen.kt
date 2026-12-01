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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.R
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

    val errFillRequired = stringResource(R.string.error_fill_required_fields)
    val errSpecifySpecialty = stringResource(R.string.error_specify_specialty)
    val errPasswordMinLength = stringResource(R.string.error_password_min_length)
    val errPasswordsDontMatch = stringResource(R.string.error_passwords_dont_match)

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
                    text = stringResource(R.string.professional_registration),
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
                placeholder = { Text(stringResource(R.string.doctor_name_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localError = null },
                    label = { Text(stringResource(R.string.email)) },
                    placeholder = { Text(stringResource(R.string.email_placeholder)) },
                    modifier = Modifier.weight(1.5f),
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = crm,
                    onValueChange = { crm = it; localError = null },
                    label = { Text(stringResource(R.string.crm_label)) },
                    placeholder = { Text(stringResource(R.string.crm_placeholder)) },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                )
            }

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
                    label = { Text(stringResource(R.string.main_specialty)) },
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
                    label = { Text(stringResource(R.string.specify_specialty)) },
                    placeholder = { Text(stringResource(R.string.specialty_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = education,
                onValueChange = { education = it; localError = null },
                label = { Text(stringResource(R.string.academic_education_history)) },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                placeholder = { Text(stringResource(R.string.education_placeholder)) },
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color(0xFFE0F2F1),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.crm_evaluation_disclaimer),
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
                    text = stringResource(R.string.complete_doctor_registration),
                    onClick = {
                        val finalSpecialty = if (selectedSpecialty == "Outras") customSpecialty.trim() else selectedSpecialty
                        when {
                            name.isBlank() || email.isBlank() || crm.isBlank() -> {
                                localError = errFillRequired
                            }
                            selectedSpecialty == "Outras" && customSpecialty.isBlank() -> {
                                localError = errSpecifySpecialty
                            }
                            password.length < 6 -> {
                                localError = errPasswordMinLength
                            }
                            password != confirmPassword -> {
                                localError = errPasswordsDontMatch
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
