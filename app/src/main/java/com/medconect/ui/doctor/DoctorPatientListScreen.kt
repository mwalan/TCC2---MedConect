package com.medconect.ui.doctor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.data.model.Patient
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary
import com.medconect.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorPatientListScreen(
    patients: List<Patient> = emptyList(),
    onNavigateBack: () -> Unit = {},
    onSelectPatient: (String) -> Unit = {},
    onNavigateToAgenda: () -> Unit = {},
    onNavigateToChats: () -> Unit = {},
    onNavigateToConfig: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredPatients = patients.filter { patient ->
        patient.name.contains(searchQuery, ignoreCase = true) ||
        patient.cpf.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            Surface(color = Color(0xFF1E293B)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BUSCA DE PACIENTES",
                                color = Color.LightGray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Seu Histórico de Pacientes",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Voltar",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { onNavigateBack() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Pesquisar paciente pelo nome ou CPF...", color = Color.Gray, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
            }
        },
        bottomBar = {
            DoctorBottomNavigation(
                selectedTab = "Pacientes",
                onNavigateToAgenda = onNavigateToAgenda,
                onNavigateToPatients = { },
                onNavigateToChats = onNavigateToChats,
                onNavigateToConfig = onNavigateToConfig
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
        ) {
            if (filteredPatients.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (patients.isEmpty()) 
                            "Você ainda não possui pacientes vinculados.\nPacientes aparecerão aqui assim que realizarem o primeiro agendamento com você." 
                        else 
                            "Nenhum paciente encontrado com o termo digitado.",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPatients) { patient ->
                        PatientCard(patient, onClick = { onSelectPatient(patient.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun PatientCard(patient: Patient, onClick: () -> Unit) {
    val displayAge = if (patient.age > 0) patient.age else DateUtils.calculateAge(patient.birthDate)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(28.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = patient.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                Text(
                    text = "CPF: ${patient.cpf} • $displayAge anos",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
                Text(
                    text = "Altura: ${patient.height}cm  Peso: ${patient.weight}kg",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoctorPatientListPreview() {
    MedConectTheme {
        DoctorPatientListScreen(
            patients = listOf(
                Patient(id = "1", name = "Mariana Costa Oliveira", cpf = "456.789.012-32", age = 30, height = 165, weight = 59.0),
                Patient(id = "2", name = "Carlos Henrique Ferreira", cpf = "123.456.789-09", age = 35, height = 178, weight = 82.0)
            )
        )
    }
}
