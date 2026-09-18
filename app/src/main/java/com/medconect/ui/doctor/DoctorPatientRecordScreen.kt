package com.medconect.ui.doctor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.data.model.ClinicalRecord
import com.medconect.data.model.Patient
import com.medconect.ui.components.PrescriptionDetailDialog
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorPatientRecordScreen(
    patient: Patient,
    history: List<ClinicalRecord> = emptyList(),
    onClose: () -> Unit = {},
    onNewPrescription: () -> Unit = {},
    onOpenChat: () -> Unit = {}
) {
    var selectedRecordForDialog by remember { mutableStateOf<ClinicalRecord?>(null) }

    // Agrupa por consulta (Data da consulta)
    val groupedConsultations = remember(history) {
        history.groupBy { it.date }
    }

    if (selectedRecordForDialog != null) {
        PrescriptionDetailDialog(
            record = selectedRecordForDialog!!,
            onDismiss = { selectedRecordForDialog = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("PRONTUÁRIO (VISÃO MÉDICA)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                        Text(patient.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Fechar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E293B))
            )
        },
        floatingActionButton = {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNewPrescription,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nova Receita")
                }
                
                Button(
                    onClick = onOpenChat,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Email, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Abrir Chat")
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
        ) {
            // Card de Dados do Paciente
            item {
                PatientMiniDataCard(patient)
            }

            // Histórico de Condutas
            item {
                Text(
                    text = "HISTÓRICO DE CONDUTAS E RECEITAS EMITIDAS",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            }

            if (history.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Você ainda não registrou nenhuma conduta para este paciente. Use 'Nova Receita' para iniciar.",
                            color = Color.LightGray,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                groupedConsultations.forEach { (date, recordsInDate) ->
                    item {
                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "CONSULTA — $date",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${recordsInDate.size} ${if (recordsInDate.size > 1) "receitas" else "receita"}",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    itemsIndexed(recordsInDate) { index, record ->
                        DoctorRecordCardItem(
                            recipeIndex = index + 1,
                            record = record,
                            onViewDetail = { selectedRecordForDialog = record }
                        )
                    }
                }
            }
            
            // Rodapé com aviso LGPD
            item {
                Surface(
                    color = Color(0xFFFEF9C3),
                    modifier = Modifier.padding(16.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF854D0E), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Restrição de Visão Clínica: Os prontuários gerados por outros médicos para este paciente estão ocultados para conformidade com a Lei de Prontuários Eletrônicos (Sigilo Profissional).",
                            fontSize = 10.sp,
                            color = Color(0xFF854D0E)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(80.dp)) // Espaço para os FABs
            }
        }
    }
}

@Composable
fun PatientMiniDataCard(patient: Patient) {
    val displayAge = if (patient.age > 0) patient.age else com.medconect.utils.DateUtils.calculateAge(patient.birthDate)

    Card(
        modifier = Modifier.padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Idade: $displayAge anos", fontSize = 12.sp, color = Color.Gray)
                Text(text = "Altura: ${patient.height} cm", fontSize = 12.sp, color = Color.Gray)
            }
            Column {
                Text(text = "CPF: ${patient.cpf}", fontSize = 12.sp, color = Color.Gray)
                Text(text = "Peso: ${patient.weight} kg", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun DoctorRecordCardItem(
    recipeIndex: Int,
    record: ClinicalRecord,
    onViewDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onViewDetail() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFFEEF2FF),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Receita $recipeIndex",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6366F1)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onViewDetail,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Ver Receita $recipeIndex",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F5F9))

            Text(
                text = "PRÉVIA DA RECEITA:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = record.prescriptionText,
                fontSize = 13.sp,
                color = Color(0xFF1E293B),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            if (record.examsOrdered.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Exames Solicitados: ${record.examsOrdered.joinToString(", ")}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealPrimary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoctorPatientRecordPreview() {
    MedConectTheme {
        DoctorPatientRecordScreen(
            patient = Patient(name = "Mariana Costa Oliveira", age = 30, height = 165, weight = 59.0, cpf = "456.789.012-32"),
            history = listOf(
                ClinicalRecord(
                    date = "18/06/2026",
                    doctorName = "Dr. Roberto Cardoso",
                    prescriptionText = "1. Ibuprofeno 600mg - 1 comprimido a cada 8 horas...\n2. Compressas de gelo no local...",
                    examsOrdered = listOf("Raio-X", "Ressonância")
                )
            )
        )
    }
}
