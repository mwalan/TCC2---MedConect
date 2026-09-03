package com.medconect.ui.doctor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.medconect.data.model.Patient
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionFormScreen(
    patient: Patient,
    onClose: () -> Unit = {},
    onFinishConsultation: (String, List<String>) -> Unit = { _, _ -> }
) {
    var prescriptionText by remember { mutableStateOf("") }
    var selectedExams by remember { mutableStateOf(setOf<String>()) }
    val scrollState = rememberScrollState()

    val commonExams = listOf(
        "Hemograma Completo",
        "Urina Tipo 1",
        "Creatinina",
        "Glicemia em Jejum",
        "Raio-X de Tórax",
        "Eletrocardiograma"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TELA M5 | ATENDIMENTO ATIVO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                        Text("Prescrever para ${patient.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onFinishConsultation(prescriptionText, selectedExams.toList()) },
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    enabled = prescriptionText.isNotBlank()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Finalizar Atendimento", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
                .verticalScroll(scrollState)
        ) {
            // Mini Header de Dados do Paciente
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    InfoBadge("Idade: ${patient.age} anos")
                    Spacer(modifier = Modifier.width(8.dp))
                    InfoBadge("Altura: ${patient.height} cm")
                    Spacer(modifier = Modifier.width(8.dp))
                    InfoBadge("Peso: ${patient.weight} kg")
                }
            }

            // Editor de Prescrição
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Receita Médica / Condutas Clínicas",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = prescriptionText,
                    onValueChange = { prescriptionText = it },
                    placeholder = { Text("Ex: 1. Paracetamol 500mg - 1 comprimido a cada 6 horas...", fontSize = 14.sp, color = Color.LightGray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Checklist de Exames
                Text(
                    text = "Solicitação de Exames (Checklist)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(12.dp))

                commonExams.forEach { exam ->
                    val isChecked = selectedExams.contains(exam)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = {
                                selectedExams = if (it) selectedExams + exam else selectedExams - exam
                            },
                            colors = CheckboxDefaults.colors(checkedColor = TealPrimary)
                        )
                        Text(text = exam, fontSize = 14.sp, color = Color(0xFF64748B))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                // Opção de Anexo (Placeholder visual conforme requisito)
                OutlinedButton(
                    onClick = { /* TODO: Pick File */ },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TealPrimary)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Anexar Documento ou Imagem (PDF/PNG)")
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InfoBadge(text: String) {
    Surface(
        color = Color(0xFFF1F5F9),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontSize = 10.sp,
            color = Color(0xFF64748B),
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PrescriptionFormPreview() {
    MedConectTheme {
        PrescriptionFormScreen(
            patient = Patient(name = "Mariana Costa Oliveira", age = 30, height = 165, weight = 59.0)
        )
    }
}
