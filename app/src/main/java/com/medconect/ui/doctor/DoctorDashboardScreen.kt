package com.medconect.ui.doctor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.R
import com.medconect.data.model.ALL_24H_SLOTS
import com.medconect.data.model.ALL_WEEK_DAYS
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
    selectedTab: String = stringResource(R.string.tab_schedule),
    onLogout: () -> Unit = {},
    onLinkCalendar: () -> Unit = {},
    onSaveSchedule: (List<String>, List<String>) -> Unit = { _, _ -> },
    onNavigateToAgenda: () -> Unit = {},
    onNavigateToPatients: () -> Unit = {},
    onNavigateToChats: () -> Unit = {},
    onNavigateToConfig: () -> Unit = {},
    onOpenPatientRecord: (String) -> Unit = {},
    onOpenChat: (String) -> Unit = {},
    onConfirmAppointment: (String) -> Unit = {},
    onCompleteAppointment: (String) -> Unit = {},
    onCancelAppointment: (Appointment) -> Unit = {}
) {
    var showScheduleConfig by remember { mutableStateOf(false) }
    val tabConfigApi = stringResource(R.string.tab_config_api)

    Scaffold(
        bottomBar = { 
            DoctorBottomNavigation(
                selectedTab = selectedTab,
                onNavigateToAgenda = { showScheduleConfig = false; onNavigateToAgenda() },
                onNavigateToPatients = { showScheduleConfig = false; onNavigateToPatients() },
                onNavigateToChats = { showScheduleConfig = false; onNavigateToChats() },
                onNavigateToConfig = { showScheduleConfig = true; onNavigateToConfig() }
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
                    onOpenConfig = { showScheduleConfig = !showScheduleConfig },
                    onNavigateToPatients = onNavigateToPatients,
                    onNavigateToChats = onNavigateToChats
                )
            }

            // Painel de Configuração de Grade de Dias e Horários (24h) do Médico
            if (showScheduleConfig || selectedTab == tabConfigApi) {
                item {
                    ScheduleConfigCard(
                        currentDays = if (doctor.availableDays.isNotEmpty()) doctor.availableDays else ALL_WEEK_DAYS,
                        currentHours = if (doctor.availableHours.isNotEmpty()) doctor.availableHours else ALL_24H_SLOTS,
                        onSave = { newDays, newHours ->
                            onSaveSchedule(newDays, newHours)
                            showScheduleConfig = false
                        }
                    )
                }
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
                        text = stringResource(R.string.today_tomorrow_agenda),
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
                            text = stringResource(R.string.appointments_count_format, appointments.size),
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            items(appointments) { appointment ->
                DoctorAppointmentRow(
                    appointment = appointment,
                    onOpenRecord = { onOpenPatientRecord(appointment.patientId) },
                    onOpenChat = { onOpenChat(appointment.patientId) },
                    onConfirm = { onConfirmAppointment(appointment.id) },
                    onComplete = { onCompleteAppointment(appointment.id) },
                    onCancel = { onCancelAppointment(appointment) }
                )
            }
        }
    }
}

@Composable
fun ScheduleConfigCard(
    currentDays: List<String>,
    currentHours: List<String>,
    onSave: (List<String>, List<String>) -> Unit
) {
    val weekDays = ALL_WEEK_DAYS
    val candidateHours = ALL_24H_SLOTS

    var selectedDays by remember { mutableStateOf(currentDays.toSet()) }
    var selectedHours by remember { mutableStateOf(currentHours.toSet()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.week_days_heading),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF1E293B)
            )
            Text(
                text = stringResource(R.string.week_days_subtitle),
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                weekDays.forEach { day ->
                    val isChecked = selectedDays.contains(day)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                selectedDays = if (isChecked) selectedDays - day else selectedDays + day
                            },
                        color = if (isChecked) TealPrimary else Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = day,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChecked) Color.White else Color(0xFF64748B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.hours_24h_heading),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF1E293B)
            )
            Text(
                text = stringResource(R.string.hours_24h_subtitle),
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(candidateHours) { hour ->
                    val isChecked = selectedHours.contains(hour)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                selectedHours = if (isChecked) selectedHours - hour else selectedHours + hour
                            },
                        color = if (isChecked) TealPrimary else Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isChecked) "✓ $hour" else hour,
                            modifier = Modifier.padding(vertical = 6.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChecked) Color.White else Color(0xFF64748B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onSave(selectedDays.toList(), selectedHours.toList().sorted()) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.save_schedule_grid), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DoctorHeader(doctor: Doctor, onLogout: () -> Unit) {
    val statusColor = if (doctor.isGoogleCalendarConnected) Color(0xFF22C55E) else Color.Gray
    val statusText = stringResource(if (doctor.isGoogleCalendarConnected) R.string.calendar_synced else R.string.calendar_not_connected)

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
                Text(text = stringResource(R.string.doctor_header_info, doctor.crm, doctor.mainSpecialty), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(R.string.google_calendar_status, statusText), color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                }
            }
            
            IconButton(onClick = onLogout) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = stringResource(R.string.logout), tint = Color.White)
            }
        }
    }
}

@Composable
fun DoctorQuickFilters(
    isCalendarConnected: Boolean,
    onLinkCalendar: () -> Unit,
    onOpenConfig: () -> Unit = {},
    onNavigateToPatients: () -> Unit = {},
    onNavigateToChats: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        DoctorFilterItem(stringResource(R.string.filter_today), Icons.Default.DateRange, isSelected = true)
        DoctorFilterItem(stringResource(R.string.tab_patients), Icons.Default.Person, onClick = onNavigateToPatients)
        DoctorFilterItem(stringResource(R.string.tab_chats), Icons.Default.Email, onClick = onNavigateToChats)
        DoctorFilterItem(
            label = stringResource(R.string.schedule_grid),
            icon = Icons.Default.Settings,
            onClick = onOpenConfig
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
                Text(text = stringResource(R.string.link_google_calendar), color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = stringResource(R.string.link_calendar_subtitle), color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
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
fun DoctorAppointmentRow(
    appointment: Appointment,
    onOpenRecord: () -> Unit = {},
    onOpenChat: () -> Unit = {},
    onConfirm: () -> Unit = {},
    onComplete: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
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
                        AppointmentStatus.PENDING -> stringResource(R.string.status_appointment_pending)
                        AppointmentStatus.CONFIRMED -> stringResource(R.string.status_presence_confirmed)
                        AppointmentStatus.COMPLETED -> stringResource(R.string.status_appointment_completed)
                        AppointmentStatus.CANCELLED -> stringResource(R.string.status_appointment_cancelled)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when(appointment.status) {
                                        AppointmentStatus.CONFIRMED -> Color(0xFF22C55E)
                                        AppointmentStatus.COMPLETED -> TealPrimary
                                        AppointmentStatus.PENDING -> Color(0xFFFACC15)
                                        else -> Color(0xFFEF4444)
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = statusText, fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                }
                
                if (appointment.status != AppointmentStatus.CANCELLED) {
                    Button(
                        onClick = onOpenRecord,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.attend), fontSize = 11.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.open_chat),
                    color = Color(0xFF6366F1),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onOpenChat() }
                )
                
                if (appointment.status == AppointmentStatus.PENDING) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.confirm),
                        color = Color(0xFF22C55E),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onConfirm() }
                    )
                }

                if (appointment.status != AppointmentStatus.COMPLETED && appointment.status != AppointmentStatus.CANCELLED) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.complete),
                        color = TealPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onComplete() }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.cancel),
                        color = Color(0xFFEF4444),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onCancel() }
                    )
                }
            }
        }
    }
}

@Composable
fun DoctorBottomNavigation(
    selectedTab: String = stringResource(R.string.tab_schedule),
    hasUnreadMessages: Boolean = false,
    onNavigateToAgenda: () -> Unit = {},
    onNavigateToPatients: () -> Unit = {},
    onNavigateToChats: () -> Unit = {},
    onNavigateToConfig: () -> Unit = {}
) {
    val tabAgenda = stringResource(R.string.tab_schedule)
    val tabPatients = stringResource(R.string.tab_patients)
    val tabChats = stringResource(R.string.tab_chats)
    val tabConfigApi = stringResource(R.string.tab_config_api)

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == tabAgenda,
            onClick = onNavigateToAgenda,
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
            label = { Text(tabAgenda) },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF6366F1), selectedTextColor = Color(0xFF6366F1))
        )
        NavigationBarItem(
            selected = selectedTab == tabPatients,
            onClick = onNavigateToPatients,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text(tabPatients) }
        )
        NavigationBarItem(
            selected = selectedTab == tabChats,
            onClick = onNavigateToChats,
            icon = {
                BadgedBox(
                    badge = {
                        if (hasUnreadMessages) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                            )
                        }
                    }
                ) {
                    Icon(Icons.Default.Email, contentDescription = null)
                }
            },
            label = { Text(tabChats) }
        )
        NavigationBarItem(
            selected = selectedTab == tabConfigApi,
            onClick = onNavigateToConfig,
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text(tabConfigApi) }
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
