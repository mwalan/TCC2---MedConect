package com.medconect.ui.patient

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.medconect.data.model.Doctor
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorProfileScreen(
    doctor: Doctor,
    onNavigateBack: () -> Unit = {},
    onConfirmAppointment: (String, String) -> Unit = { _, _ -> }
) {
    var selectedDate by remember { mutableStateOf("14/07") }
    var selectedTime by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil do Médico", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
                .verticalScroll(scrollState)
        ) {
            // Card de Perfil
            DoctorInfoCard(doctor)

            // Seção de Agendamento
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Escolha uma Data para Consulta (7 dias):",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                DateSelector(
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Horários Disponíveis:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                TimeGrid(
                    selectedTime = selectedTime,
                    onTimeSelected = { selectedTime = it }
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { onConfirmAppointment(selectedDate, selectedTime) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    enabled = selectedTime.isNotEmpty()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Agendamento", fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Aviso Google Agenda
                Surface(
                    color = Color(0xFFFFF7ED),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "O chat com o Dr. será habilitado imediatamente no instante em que você efetuar o seu primeiro agendamento.",
                            fontSize = 10.sp,
                            color = Color(0xFF9A3412)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DoctorInfoCard(doctor: Doctor) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = doctor.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(text = doctor.mainSpecialty, color = TealPrimary, fontWeight = FontWeight.Medium)
                    Text(text = "CRM: ${doctor.crm}", fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(text = "Mini-Bio e Formação:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                text = doctor.education.ifEmpty { "Graduado pela Faculdade de Medicina. Residência e especialização na área de atuação." },
                fontSize = 13.sp,
                color = Color.Gray,
                lineHeight = 18.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(text = "Competências Secundárias: Traumatologia, Fisiatria", fontSize = 12.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DateSelector(selectedDate: String, onDateSelected: (String) -> Unit) {
    val dates = listOf("13/07", "14/07", "15/07", "16/07", "17/07", "18/07")
    val days = listOf("SEG", "TER", "QUA", "QUI", "SEX", "SÁB")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        dates.forEachIndexed { index, date ->
            val isSelected = selectedDate == date
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) TealPrimary else Color.White)
                    .border(1.dp, if (isSelected) TealPrimary else Color.LightGray, RoundedCornerShape(12.dp))
                    .clickable { onDateSelected(date) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = days[index], fontSize = 10.sp, color = if (isSelected) Color.White else Color.Gray)
                Text(text = date, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color(0xFF1E293B))
            }
        }
    }
}

@Composable
fun TimeGrid(selectedTime: String, onTimeSelected: (String) -> Unit) {
    val times = listOf("08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "13:00", "13:30", "14:00", "14:30")
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(times) { time ->
            val isSelected = selectedTime == time
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTimeSelected(time) },
                color = if (isSelected) TealPrimary else Color.White,
                border = BorderStroke(1.dp, if (isSelected) TealPrimary else Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = time,
                    modifier = Modifier.padding(vertical = 8.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) Color.White else Color(0xFF1E293B)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoctorProfilePreview() {
    MedConectTheme {
        DoctorProfileScreen(
            doctor = Doctor(
                name = "Dr. Roberto Cardoso",
                mainSpecialty = "Ortopedista de Coluna",
                crm = "456789/SP",
                education = "Graduado pela UNICAMP. Residência em Ortopedia e Traumatologia. Fellowship em Cirurgia Minimamente Invasiva de Coluna nos EUA."
            )
        )
    }
}
