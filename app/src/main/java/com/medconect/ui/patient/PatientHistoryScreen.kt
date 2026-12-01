package com.medconect.ui.patient

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.R
import com.medconect.data.model.ClinicalRecord
import com.medconect.ui.components.PrescriptionDetailDialog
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
    var selectedRecordForDialog by remember { mutableStateOf<ClinicalRecord?>(null) }

    val filteredRecords = records.filter { record ->
        record.doctorName.contains(searchQuery, ignoreCase = true) ||
        record.doctorSpecialty.contains(searchQuery, ignoreCase = true) ||
        record.date.contains(searchQuery, ignoreCase = true) ||
        record.prescriptionText.contains(searchQuery, ignoreCase = true)
    }

    // Agrupa por Consulta (Médico + Data)
    val groupedConsultations = remember(filteredRecords) {
        filteredRecords.groupBy { "${it.doctorName} • ${it.date}" }
    }

    // Modal para visualizar receita completa em texto
    if (selectedRecordForDialog != null) {
        PrescriptionDetailDialog(
            record = selectedRecordForDialog!!,
            onDismiss = { selectedRecordForDialog = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.my_clinical_history), fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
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
                selectedTab = stringResource(R.string.tab_history),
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
                placeholder = { Text(stringResource(R.string.search_history_placeholder), fontSize = 13.sp) },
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

            // Lista Agrupada por Consulta
            if (filteredRecords.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (records.isEmpty()) stringResource(R.string.no_records_registered) else stringResource(R.string.no_records_found_filter),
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
                    groupedConsultations.forEach { (_, recordsInGroup) ->
                        val firstRecord = recordsInGroup.first()
                        item {
                            ConsultationCardHeader(
                                doctorName = firstRecord.doctorName,
                                doctorSpecialty = firstRecord.doctorSpecialty,
                                date = firstRecord.date,
                                count = recordsInGroup.size
                            )
                        }

                        itemsIndexed(recordsInGroup) { index, record ->
                            PrescriptionCardItem(
                                recipeIndex = index + 1,
                                record = record,
                                onViewDetail = { selectedRecordForDialog = record }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConsultationCardHeader(
    doctorName: String,
    doctorSpecialty: String,
    date: String,
    count: Int
) {
    val recipeUnit = stringResource(if (count > 1) R.string.recipe_plural else R.string.recipe_singular)
    Surface(
        color = TealPrimary,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.consultation_on_date, date), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = "$doctorName ($doctorSpecialty)", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "$count $recipeUnit",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun PrescriptionCardItem(
    recipeIndex: Int,
    record: ClinicalRecord,
    onViewDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetail() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFFE0F2F1),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.recipe_label, recipeIndex),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onViewDetail,
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(text = stringResource(R.string.view_recipe_label, recipeIndex), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (record.prescriptionText.isNotBlank()) {
                Text(
                    text = stringResource(R.string.preview_label),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.prescriptionText,
                    fontSize = 13.sp,
                    color = Color(0xFF334155),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }

            if (record.examsOrdered.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.exams_ordered_format, record.examsOrdered.joinToString(", ")),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TealPrimary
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
                    prescriptionText = "1. Ibuprofeno 600mg - 1 comprimido a cada 8 horas se houver febre.\n2. Inalação com soro fisiológico de 12 em 12 horas.",
                    examsOrdered = listOf("Hemograma", "Urina")
                )
            )
        )
    }
}
