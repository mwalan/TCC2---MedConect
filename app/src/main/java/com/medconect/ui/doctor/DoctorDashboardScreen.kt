package com.medconect.ui.doctor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.data.model.Appointment
import com.medconect.data.model.AppointmentStatus
import com.medconect.data.model.Doctor
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDashboardScreen(
    doctor: Doctor,
    appointments: List<Appointment> = emptyList(),
    selectedTab: String = "Agenda",
    onLogout: () -> Unit = {},
    onLinkCalendar: () -> Unit = {},
    onNavigateToAgenda: () -> Unit = {},
    onNavigateToPatients: () -> Unit = {},
    onNavigateToChats: () -> Unit = {},
    onNavigateToConfig: () -> Unit = {},
    onOpenPatientRecord: (String) -> Unit = {}
) {
    Scaffold(
        bottomBar = { 
            DoctorBottomNavigation(
                selectedTab = selectedTab,
                onNavigateToAgenda = onNavigateToAgenda,
                onNavigateToPatients = onNavigateToPatients,
                onNavigateToChats = onNavigateToChats,
                onNavigateToConfig = onNavigateToConfig
            ) 
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1E293B))
                .padding(padding)
        ) {
            // Header: Perfil do Médico Dinâmico
            item {
                DoctorHeader(doctor, onLogout)
            }

            // Atalhos de Filtro
            item {
                DoctorQuickFilters(
                    isCalendarConnected = doctor.isGoogleCalendarConnected,
                    onLinkCalendar = onLinkCalendar,
                    onNavigateToPatients = onNavigateToPatients,
                    onNavigateToChats = onNavigateToChats
                )
            }
            
            // Card de Status do Google Calendar (Se não estiver conectado)
            if (!doctor.isGoogleCalendarConnected) {
                item {
                    LinkCalendarCard(onLinkCalendar)
                }
            }

            // Lista de Atendimentos Dinâmica
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AGENDA DE HOJE & AMANHÃ",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = TealPrimary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${appointments.size} agendados",
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            items(appointments) { appointment ->
                DoctorAppointmentRow(appointment, onOpenRecord = { onOpenPatientRecord(appointment.patientId) })
            }
        }
    }
}

@Composable
fun DoctorHeader(doctor: Doctor, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = doctor.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "CRM: ${doctor.crm} • ${doctor.mainSpecialty}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusColor = if (doctor.isGoogleCalendarConnected) Color(0xFF22C55E) else Color.Gray
                    val statusText = if (doctor.isGoogleCalendarConnected) "Sincronizada" else "Não conectada"
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Google Agenda: $statusText", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                }
            }
            
            IconButton(onClick = onLogout) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sair", tint = Color.White)
            }
        }
    }
}

@Composable
fun DoctorQuickFilters(
    isCalendarConnected: Boolean,
    onLinkCalendar: () -> Unit,
    onNavigateToPatients: () -> Unit = {},
    onNavigateToChats: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        DoctorFilterItem("Hoje", Icons.Default.DateRange, isSelected = true)
        DoctorFilterItem("Pacientes", Icons.Default.Person, onClick = onNavigateToPatients)
        DoctorFilterItem("Chats", Icons.Default.Email, onClick = onNavigateToChats)
        DoctorFilterItem(
            label = "Agenda API",
            icon = if (isCalendarConnected) Icons.Default.CheckCircle else Icons.Default.Settings,
            onClick = onLinkCalendar
        )
    }
}

@Composable
fun LinkCalendarCard(onLink: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onLink() },
        colors = CardDefaults.cardColors(containerColor = TealPrimary.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, TealPrimary)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = "Linkar Google Agenda", color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = "Sincronize seus horários pessoais para evitar conflitos.", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun DoctorFilterItem(label: String, icon: ImageVector, isSelected: Boolean = false, onClick: () -> Unit = {}) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = if (isSelected) Color(0xFF1E293B) else Color.White)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = Color.White, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun DoctorAppointmentRow(appointment: Appointment, onOpenRecord: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "${appointment.date} às ${appointment.time}", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Text(text = appointment.patientName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                    
                    val statusText = when(appointment.status) {
                        AppointmentStatus.PENDING -> "Consulta Pendente de Confirmação"
                        AppointmentStatus.CONFIRMED -> "Paciente aguardando"
                        AppointmentStatus.COMPLETED -> "Consulta finalizada"
                        AppointmentStatus.CANCELLED -> "Consulta cancelada"
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when(appointment.status) {
                                        AppointmentStatus.CONFIRMED -> Color(0xFFFACC15)
                                        AppointmentStatus.COMPLETED -> Color(0xFF22C55E)
                                        else -> Color(0xFF94A3B8)
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = statusText, fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                }
                
                Button(
                    onClick = onOpenRecord,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Iniciar Atend.", fontSize = 11.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Abrir Chat", color = Color(0xFF6366F1), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { })
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Confirmar", color = Color(0xFF6366F1), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { })
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Cancelar", color = Color(0xFFEF4444), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { })
            }
        }
    }
}

@Composable
fun DoctorBottomNavigation(
    selectedTab: String = "Agenda",
    onNavigateToAgenda: () -> Unit = {},
    onNavigateToPatients: () -> Unit = {},
    onNavigateToChats: () -> Unit = {},
    onNavigateToConfig: () -> Unit = {}
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == "Agenda",
            onClick = onNavigateToAgenda,
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
            label = { Text("Agenda") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF6366F1), selectedTextColor = Color(0xFF6366F1))
        )
        NavigationBarItem(
            selected = selectedTab == "Pacientes",
            onClick = onNavigateToPatients,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Pacientes") }
        )
        NavigationBarItem(
            selected = selectedTab == "Chats",
            onClick = onNavigateToChats,
            icon = { Icon(Icons.Default.Email, contentDescription = null) },
            label = { Text("Chats") }
        )
        NavigationBarItem(
            selected = selectedTab == "Config. API",
            onClick = onNavigateToConfig,
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Config. API") }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DoctorDashboardPreview() {
    MedConectTheme {
        val mockDoctor = Doctor(
            name = "Dr. Roberto Cardoso",
            crm = "456789/SP",
            mainSpecialty = "Ortopedista de Coluna",
            isGoogleCalendarConnected = true
        )
        val mockAppointments = listOf(
            Appointment(patientName = "Mariana Costa", date = "25/06", time = "11:00", status = AppointmentStatus.PENDING),
            Appointment(patientName = "Carlos Henrique", date = "21/06", time = "14:00", status = AppointmentStatus.CONFIRMED)
        )
        DoctorDashboardScreen(doctor = mockDoctor, appointments = mockAppointments)
    }
}
