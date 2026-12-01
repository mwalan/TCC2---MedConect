package com.medconect.ui.patient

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
import com.medconect.data.model.Appointment
import com.medconect.data.model.AppointmentStatus
import com.medconect.data.model.Patient
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary
import com.medconect.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDashboardScreen(
    patient: Patient,
    appointments: List<Appointment> = emptyList(),
    selectedTab: String = stringResource(R.string.tab_home),
    onSearch: (String) -> Unit = {},
    onConfirmPresence: (String) -> Unit = {},
    onCancelAppointment: (Appointment) -> Unit = {},
    onNavigateToSearchDoctors: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToMessages: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var cancellationError by remember { mutableStateOf<String?>(null) }

    val cancelBlockedPrefix = stringResource(R.string.cancellation_blocked_message, "", "")

    // Filtra APENAS consultas futuras e ativas
    val upcomingActiveAppointments = remember(appointments) {
        appointments.filter { appt ->
            (appt.status == AppointmentStatus.PENDING || appt.status == AppointmentStatus.CONFIRMED) &&
            !DateUtils.isPastAppointment(appt.date, appt.time)
        }.sortedWith { appt1, appt2 ->
            val cal1 = DateUtils.parseAppointmentCalendar(appt1.date, appt1.time)
            val cal2 = DateUtils.parseAppointmentCalendar(appt2.date, appt2.time)
            val time1 = cal1?.timeInMillis ?: Long.MAX_VALUE
            val time2 = cal2?.timeInMillis ?: Long.MAX_VALUE
            time1.compareTo(time2)
        }
    }

    Scaffold(
        bottomBar = { 
            PatientBottomNavigation(
                selectedTab = selectedTab,
                onNavigateToHome = { },
                onNavigateToSearchDoctors = onNavigateToSearchDoctors,
                onNavigateToHistory = onNavigateToHistory,
                onNavigateToMessages = onNavigateToMessages
            ) 
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
        ) {
            // Header: Perfil do Paciente Dinâmico
            item {
                PatientHeader(patient, onLogout)
            }

            // Alerta de Erro de Cancelamento (ex: < 24h)
            if (cancellationError != null) {
                item {
                    Surface(
                        color = Color(0xFFFEE2E2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFF991B1B), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = cancellationError!!,
                                color = Color(0xFF991B1B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { cancellationError = null }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close), tint = Color(0xFF991B1B), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Barra de Busca
            item {
                SearchBar(onSearch)
            }

            // Ações Rápidas
            item {
                QuickActions(
                    onNavigateToSearchDoctors,
                    onNavigateToHistory,
                    onNavigateToMessages
                )
            }

            // Próxima Consulta em Destaque
            val nextAppointment = upcomingActiveAppointments.firstOrNull()

            if (nextAppointment != null) {
                item {
                    SectionHeader(stringResource(R.string.next_appointment_featured), Icons.Default.DateRange)
                    NextAppointmentCard(
                        appointment = nextAppointment,
                        onOpenChat = onNavigateToMessages,
                        onConfirmPresence = { onConfirmPresence(nextAppointment.id) },
                        onCancel = { appt ->
                            if (DateUtils.isAtLeast24HoursAhead(appt.date, appt.time)) {
                                cancellationError = null
                                onCancelAppointment(appt)
                            } else {
                                cancellationError = "Cancelamento bloqueado: só é permitido cancelar com no mínimo 24 horas de antecedência do horário agendado (${appt.date} às ${appt.time})."
                            }
                        }
                    )
                }
            }

            // Lista de Consultas Futuras
            item {
                SectionHeader(stringResource(R.string.upcoming_appointments_scheduled), Icons.AutoMirrored.Filled.List)
            }

            if (upcomingActiveAppointments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_upcoming_appointments),
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(upcomingActiveAppointments) { appointment ->
                    AppointmentRow(
                        appointment = appointment,
                        onConfirmPresence = { onConfirmPresence(appointment.id) },
                        onCancel = { appt ->
                            if (DateUtils.isAtLeast24HoursAhead(appt.date, appt.time)) {
                                cancellationError = null
                                onCancelAppointment(appt)
                            } else {
                                cancellationError = "Cancelamento bloqueado: só é permitido cancelar com no mínimo 24 horas de antecedência do horário agendado (${appt.date} às ${appt.time})."
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PatientHeader(patient: Patient, onLogout: () -> Unit) {
    val displayAge = if (patient.age > 0) patient.age else DateUtils.calculateAge(patient.birthDate)

    Surface(
        color = TealPrimary,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = patient.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = stringResource(R.string.patient_profile_subtitle, patient.cpf, displayAge), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                Text(text = stringResource(R.string.patient_profile_metrics, patient.height, patient.weight), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            
            IconButton(onClick = onLogout) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = stringResource(R.string.logout), tint = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(onSearch: (String) -> Unit) {
    OutlinedTextField(
        value = "",
        onValueChange = onSearch,
        placeholder = { Text(stringResource(R.string.search_doctors_placeholder), fontSize = 14.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
        trailingIcon = { Icon(Icons.Default.Menu, contentDescription = null, tint = TealPrimary) },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            unfocusedBorderColor = Color.Transparent
        )
    )
}

@Composable
fun QuickActions(
    onSearchDoctors: () -> Unit,
    onHistory: () -> Unit,
    onMessages: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ActionItem(stringResource(R.string.search_doctors), Icons.Default.Search, onSearchDoctors)
        ActionItem(stringResource(R.string.my_history), Icons.Default.Refresh, onHistory)
        ActionItem(stringResource(R.string.tab_messages), Icons.Default.Email, onMessages)
    }
}

@Composable
fun ActionItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFE0F2F1)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = TealPrimary)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = TealPrimary, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            modifier = Modifier.weight(1f)
        )
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF64748B))
    }
}

@Composable
fun NextAppointmentCard(
    appointment: Appointment,
    onOpenChat: () -> Unit = {},
    onConfirmPresence: () -> Unit = {},
    onCancel: (Appointment) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F766E))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.padding(8.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = appointment.doctorName, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(text = appointment.doctorSpecialty, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text(text = appointment.time, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = appointment.date, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Status da Presença
            if (appointment.status == AppointmentStatus.CONFIRMED) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.presence_confirmed_patient),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            
            Row(modifier = Modifier.fillMaxWidth()) {
                if (appointment.status == AppointmentStatus.PENDING) {
                    Button(
                        onClick = onConfirmPresence,
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = stringResource(R.string.confirm_presence), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Button(
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = stringResource(R.string.chat), color = Color.White, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onCancel(appointment) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = stringResource(R.string.cancel), color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AppointmentRow(
    appointment: Appointment,
    onConfirmPresence: () -> Unit = {},
    onCancel: (Appointment) -> Unit = {}
) {
    val isPast = DateUtils.isPastAppointment(appointment.date, appointment.time)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = appointment.doctorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = appointment.doctorSpecialty, fontSize = 12.sp, color = Color.Gray)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Default.DateRange, contentDescription = null, size = 12.dp, tint = TealPrimary)
                        Text(text = appointment.date, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(Icons.Default.LocationOn, contentDescription = null, size = 12.dp, tint = TealPrimary)
                        Text(text = appointment.time, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp))
                    }
                }
                
                val statusText = when {
                    appointment.status == AppointmentStatus.CANCELLED -> stringResource(R.string.status_cancelled)
                    appointment.status == AppointmentStatus.COMPLETED -> stringResource(R.string.status_completed)
                    appointment.status == AppointmentStatus.CONFIRMED -> stringResource(R.string.status_presence_confirmed)
                    isPast -> stringResource(R.string.status_past)
                    else -> stringResource(R.string.status_pending)
                }

                Surface(
                    color = when {
                        appointment.status == AppointmentStatus.COMPLETED -> Color(0xFFDCFCE7)
                        appointment.status == AppointmentStatus.CONFIRMED -> Color(0xFFE0F2F1)
                        appointment.status == AppointmentStatus.PENDING && !isPast -> Color(0xFFFEF9C3)
                        else -> Color(0xFFFEE2E2)
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = when {
                            appointment.status == AppointmentStatus.COMPLETED -> Color(0xFF166534)
                            appointment.status == AppointmentStatus.CONFIRMED -> TealPrimary
                            appointment.status == AppointmentStatus.PENDING && !isPast -> Color(0xFF854D0E)
                            else -> Color(0xFF991B1B)
                        },
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Ações na lista se a consulta for pendente/ativa
            if ((appointment.status == AppointmentStatus.PENDING || appointment.status == AppointmentStatus.CONFIRMED) && !isPast) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (appointment.status == AppointmentStatus.PENDING) {
                        Text(
                            text = stringResource(R.string.confirm_presence),
                            color = TealPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clickable { onConfirmPresence() }
                        )
                    }
                    Text(
                        text = stringResource(R.string.cancel),
                        color = Color(0xFFEF4444),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onCancel(appointment) }
                    )
                }
            }
        }
    }
}

@Composable
fun PatientBottomNavigation(
    selectedTab: String = stringResource(R.string.tab_home),
    hasUnreadMessages: Boolean = false,
    onNavigateToHome: () -> Unit = {},
    onNavigateToSearchDoctors: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToMessages: () -> Unit = {}
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == stringResource(R.string.tab_home),
            onClick = onNavigateToHome,
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_home)) },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = TealPrimary, selectedTextColor = TealPrimary)
        )
        NavigationBarItem(
            selected = selectedTab == stringResource(R.string.tab_specialists),
            onClick = onNavigateToSearchDoctors,
            icon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_specialists)) }
        )
        NavigationBarItem(
            selected = selectedTab == stringResource(R.string.tab_history),
            onClick = onNavigateToHistory,
            icon = { Icon(Icons.Default.Refresh, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_history)) }
        )
        NavigationBarItem(
            selected = selectedTab == stringResource(R.string.tab_messages),
            onClick = onNavigateToMessages,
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
            label = { Text(stringResource(R.string.tab_messages)) }
        )
    }
}

// Helpers for Icons
@Composable
private fun Icon(imageVector: ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: Color) {
    androidx.compose.material3.Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        tint = tint
    )
}

@Preview(showBackground = true)
@Composable
fun PatientDashboardPreview() {
    MedConectTheme {
        val mockPatient = Patient(
            name = "Carlos Henrique Ferreira",
            cpf = "123.456.789-09",
            age = 35,
            height = 178,
            weight = 82.0
        )
        val mockAppointments = listOf(
            Appointment(doctorName = "Dr. Alan Medina", doctorSpecialty = "Ortopedista", date = "21/06/2026", time = "14:00", status = AppointmentStatus.PENDING),
            Appointment(doctorName = "Dra. Luiza Silva", doctorSpecialty = "Pediatra", date = "15/06/2026", time = "09:30", status = AppointmentStatus.COMPLETED)
        )
        PatientDashboardScreen(patient = mockPatient, appointments = mockAppointments)
    }
}
