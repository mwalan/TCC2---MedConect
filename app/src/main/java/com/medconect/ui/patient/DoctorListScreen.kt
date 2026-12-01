package com.medconect.ui.patient

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.R
import com.medconect.data.model.Doctor
import com.medconect.data.model.SPECIALTIES_LIST
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorListScreen(
    doctors: List<Doctor> = emptyList(),
    onNavigateBack: () -> Unit = {},
    onSelectDoctor: (String) -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToMessages: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    val allSpecialtyText = stringResource(R.string.all)
    var selectedSpecialty by remember { mutableStateOf(allSpecialtyText) }

    val filteredDoctors = doctors.filter { doctor ->
        val matchesQuery = doctor.name.contains(searchQuery, ignoreCase = true) || 
                            doctor.crm.contains(searchQuery, ignoreCase = true) ||
                            doctor.mainSpecialty.contains(searchQuery, ignoreCase = true)
        
        val matchesSpecialty = selectedSpecialty == allSpecialtyText || 
                                doctor.mainSpecialty.equals(selectedSpecialty, ignoreCase = true)
        
        matchesQuery && matchesSpecialty
    }

    Scaffold(
        topBar = {
            Surface(color = TealPrimary) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = Color.White)
                        }
                        Text(
                            text = stringResource(R.string.find_specialists),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(R.string.close),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { onNavigateBack() }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.search_doctor_filter_placeholder), color = Color.Gray, fontSize = 13.sp) },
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
            PatientBottomNavigation(
                selectedTab = stringResource(R.string.tab_specialists),
                onNavigateToHome = onNavigateToHome,
                onNavigateToSearchDoctors = { },
                onNavigateToHistory = onNavigateToHistory,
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
            // Filtros de Especialidade
            SpecialtyFilters(
                selected = selectedSpecialty,
                onSelect = { selectedSpecialty = it }
            )

            // Lista de Médicos do Firebase
            if (filteredDoctors.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (doctors.isEmpty()) stringResource(R.string.no_doctors_registered) else stringResource(R.string.no_doctors_found_filters),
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
                    items(filteredDoctors) { doctor ->
                        DoctorCard(doctor, onClick = { onSelectDoctor(doctor.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun SpecialtyFilters(selected: String, onSelect: (String) -> Unit) {
    val allSpecialtyText = stringResource(R.string.all)
    val specialties = listOf(allSpecialtyText) + SPECIALTIES_LIST.filter { it != "Outras" }
    
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(specialties) { specialty ->
            FilterChip(
                selected = selected == specialty,
                onClick = { onSelect(specialty) },
                label = { Text(specialty, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TealPrimary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun DoctorCard(doctor: Doctor, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(32.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = doctor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                Text(text = doctor.mainSpecialty, fontSize = 13.sp, color = Color(0xFF64748B))
                Text(text = stringResource(R.string.crm_prefix, doctor.crm), fontSize = 12.sp, color = Color(0xFF94A3B8))
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(14.dp))
                    Text(text = doctor.rating.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
                }
            }
            
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF94A3B8))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoctorListPreview() {
    MedConectTheme {
        DoctorListScreen(
            doctors = listOf(
                Doctor(id = "1", name = "Dr. Alan Medina Wehbe", mainSpecialty = "Ortopedista de Pé", crm = "123456/SP", rating = 4.9),
                Doctor(id = "2", name = "Dra. Luiza Souza Silva", mainSpecialty = "Pediatra", crm = "789123/RJ", rating = 4.8)
            )
        )
    }
}
