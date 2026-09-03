package com.medconect.ui.patient

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.data.model.ClinicalRecord
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientHistoryScreen(
    records: List<ClinicalRecord> = emptyList(),
    onNavigateBack: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToSearchDoctors: () -> Unit = {},
    onNavigateToMessages: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredRecords = records.filter { record ->
        record.doctorName.contains(searchQuery, ignoreCase = true) ||
        record.doctorSpecialty.contains(searchQuery, ignoreCase = true) ||
        record.date.contains(searchQuery, ignoreCase = true) ||
        record.prescriptionText.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meu Histórico Clínico", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TealPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            PatientBottomNavigation(
                selectedTab = "Histórico",
                onNavigateToHome = onNavigateToHome,
                onNavigateToSearchDoctors = onNavigateToSearchDoctors,
                onNavigateToHistory = { },
                onNavigateToMessages = onNavigateToMessages
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
        ) {
            // Barra de Pesquisa no Histórico
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Pesquisar por médico, data ou especialidade...", fontSize = 13.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            // Lista de Registros
            if (filteredRecords.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (records.isEmpty()) "Você ainda não possui nenhuma receita ou prontuário registrado." else "Nenhum prontuário encontrado com o filtro inserido.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredRecords) { record ->
                        HistoryCard(record)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryCard(record: ClinicalRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = record.date, fontSize = 12.sp, color = Color.Gray)
                    Text(text = record.doctorName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                    Text(text = record.doctorSpecialty, fontSize = 13.sp, color = TealPrimary)
                }
                
                Surface(
                    color = Color(0xFFE0F2F1),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Receita Emitida",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = TealPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
            
            if (record.prescriptionText.isNotBlank()) {
                Text(
                    text = "Prescrição / Condutas:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = record.prescriptionText,
                    fontSize = 13.sp,
                    color = Color(0xFF475569)
                )
            }

            if (record.examsOrdered.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Exames Solicitados:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = record.examsOrdered.joinToString(", "),
                    fontSize = 13.sp,
                    color = Color(0xFF475569)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PatientHistoryPreview() {
    MedConectTheme {
        PatientHistoryScreen(
            records = listOf(
                ClinicalRecord(
                    id = "1",
                    date = "15/06/2026",
                    doctorName = "Dra. Luiza Souza Silva",
                    doctorSpecialty = "Pediatra",
                    prescriptionText = "1. Ibuprofeno 600mg - 1 comprimido a cada 8 horas.",
                    examsOrdered = listOf("Hemograma", "Urina")
                ),
                ClinicalRecord(
                    id = "2",
                    date = "10/05/2026",
                    doctorName = "Dr. Alan Medina Wehbe",
                    doctorSpecialty = "Ortopedista",
                    prescriptionText = "1. Dipirona 500mg - 1 comprimido a cada 6 horas se houver dor.",
                    examsOrdered = listOf("Raio-X")
                )
            )
        )
    }
}
