package com.medconect.ui.patient

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.R
import com.medconect.data.model.Appointment
import com.medconect.data.model.AppointmentStatus
import com.medconect.data.model.DEFAULT_AVAILABLE_HOURS
import com.medconect.data.model.Doctor
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun getNext90Days(): List<Pair<String, String>> {
    val result = mutableListOf<Pair<String, String>>()
    val calendar = Calendar.getInstance()
    val dayNames = arrayOf("DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SÁB")
    val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
    
    for (i in 0 until 90) { // 90 dias (3 meses de agenda)
        val dayName = dayNames[calendar.get(Calendar.DAY_OF_WEEK) - 1]
        val dateStr = sdf.format(calendar.time)
        result.add(Pair(dayName, dateStr))
        calendar.add(Calendar.DAY_OF_MONTH, 1)
    }
    return result
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorProfileScreen(
    doctor: Doctor,
    existingAppointments: List<Appointment> = emptyList(),
    googleCalendarBlockedTimes: List<String> = emptyList(),
    onLoadCalendarBlockedTimes: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onConfirmAppointment: (String, String) -> Unit = { _, _ -> }
) {
    val all90Days = remember { getNext90Days() }
    val availableDaysSet = remember(doctor.availableDays) {
        if (doctor.availableDays.isNotEmpty()) doctor.availableDays.toSet() else com.medconect.data.model.ALL_WEEK_DAYS.toSet()
    }

    // Filtra para exibir apenas os dias da semana em que o médico atende
    val daysList = remember(all90Days, availableDaysSet) {
        val filtered = all90Days.filter { (dayName, _) -> availableDaysSet.contains(dayName) }
        if (filtered.isNotEmpty()) filtered else all90Days
    }

    var selectedDate by remember { mutableStateOf(daysList.firstOrNull()?.second ?: "15/10") }
    var selectedTime by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    val todayDateStr = remember {
        val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
        sdf.format(Date())
    }

    val isTodaySelected = selectedDate == todayDateStr

    val pastTimesToday = remember(isTodaySelected) {
        if (!isTodaySelected) emptyList()
        else {
            val nowCal = Calendar.getInstance()
            val currentHour = nowCal.get(Calendar.HOUR_OF_DAY)
            val currentMin = nowCal.get(Calendar.MINUTE)

            listOf("08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
                   "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00", "17:30", "18:00")
                .filter { slot ->
                    val timeParts = slot.split(":")
                    val slotHour = timeParts[0].toInt()
                    val slotMin = timeParts[1].toInt()
                    (slotHour < currentHour) || (slotHour == currentHour && slotMin <= currentMin)
                }
        }
    }

    LaunchedEffect(selectedDate, doctor.googleCalendarEmail) {
        onLoadCalendarBlockedTimes(selectedDate)
    }

    // Horários já reservados na data selecionada (Agendamentos + Google Agenda + Horários já passados hoje)
    val bookedTimes = remember(existingAppointments, googleCalendarBlockedTimes, pastTimesToday, selectedDate) {
        val apptTimes = existingAppointments
            .filter { it.date == selectedDate && it.status != AppointmentStatus.CANCELLED }
            .map { it.time }
        (apptTimes + googleCalendarBlockedTimes + pastTimesToday).distinct()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.doctor_profile_title), fontSize = 18.sp, fontWeight = FontWeight.Bold) },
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
                    text = stringResource(R.string.choose_appointment_date),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                DateSelector(
                    daysList = daysList,
                    selectedDate = selectedDate,
                    onDateSelected = { 
                        selectedDate = it
                        selectedTime = "" // Reseta o horário selecionado ao mudar de data
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.available_times_for_date, selectedDate),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                TimeGrid(
                    availableHours = if (doctor.availableHours.isNotEmpty()) doctor.availableHours else DEFAULT_AVAILABLE_HOURS,
                    selectedTime = selectedTime,
                    bookedTimes = bookedTimes,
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
                    Text(stringResource(R.string.confirm_appointment), fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Aviso
                Surface(
                    color = Color(0xFFFFF7ED),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.chat_enabled_disclaimer),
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
    val defaultEducationBio = stringResource(R.string.default_education_bio)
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
                    Text(text = stringResource(R.string.crm_prefix, doctor.crm), fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(text = stringResource(R.string.mini_bio_education), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                text = doctor.education.ifEmpty { defaultEducationBio },
                fontSize = 13.sp,
                color = Color.Gray,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun DateSelector(
    daysList: List<Pair<String, String>>,
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(daysList) { (dayName, dateStr) ->
            val isSelected = selectedDate == dateStr
            Column(
                modifier = Modifier
                    .width(62.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) TealPrimary else Color.White)
                    .border(1.dp, if (isSelected) TealPrimary else Color.LightGray, RoundedCornerShape(12.dp))
                    .clickable { onDateSelected(dateStr) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = dayName, fontSize = 10.sp, color = if (isSelected) Color.White else Color.Gray)
                Text(text = dateStr, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color(0xFF1E293B))
            }
        }
    }
}

@Composable
fun TimeGrid(
    availableHours: List<String>,
    selectedTime: String,
    bookedTimes: List<String>,
    onTimeSelected: (String) -> Unit
) {
    val timesToDisplay = if (availableHours.isNotEmpty()) availableHours else DEFAULT_AVAILABLE_HOURS

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.heightIn(max = 240.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(timesToDisplay) { time ->
            val isBooked = bookedTimes.contains(time)
            val isSelected = selectedTime == time
            
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !isBooked) { onTimeSelected(time) },
                color = when {
                    isBooked -> Color(0xFFE2E8F0)
                    isSelected -> TealPrimary
                    else -> Color.White
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        isBooked -> Color(0xFFCBD5E1)
                        isSelected -> TealPrimary
                        else -> Color(0xFFE2E8F0)
                    }
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = time,
                    modifier = Modifier.padding(vertical = 8.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = when {
                        isBooked -> Color(0xFF94A3B8)
                        isSelected -> Color.White
                        else -> Color(0xFF1E293B)
                    }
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
                education = "Graduado pela UNICAMP."
            )
        )
    }
}
