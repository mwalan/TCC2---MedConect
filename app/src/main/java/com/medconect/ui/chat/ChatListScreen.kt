package com.medconect.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medconect.R
import com.medconect.data.model.ChatConnection
import com.medconect.ui.doctor.DoctorBottomNavigation
import com.medconect.ui.patient.PatientBottomNavigation
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    role: String = "Paciente", // "Paciente" ou "Médico"
    chats: List<ChatConnection> = emptyList(),
    onNavigateBack: () -> Unit = {},
    onSelectChat: (String) -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToSearchDoctors: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToAgenda: () -> Unit = {},
    onNavigateToPatients: () -> Unit = {}
) {
    val hasUnreadOverall = chats.any { 
        if (role == "Paciente") it.unreadCountPatient > 0 || it.hasUnread 
        else it.unreadCountDoctor > 0 || it.hasUnread 
    }

    val topBarTitle = stringResource(if (role == "Paciente") R.string.active_conversations else R.string.received_messages)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(topBarTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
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
            if (role == "Paciente") {
                PatientBottomNavigation(
                    selectedTab = stringResource(R.string.tab_messages),
                    hasUnreadMessages = hasUnreadOverall,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToSearchDoctors = onNavigateToSearchDoctors,
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToMessages = { }
                )
            } else {
                DoctorBottomNavigation(
                    selectedTab = stringResource(R.string.tab_chats),
                    hasUnreadMessages = hasUnreadOverall,
                    onNavigateToAgenda = onNavigateToAgenda,
                    onNavigateToPatients = onNavigateToPatients,
                    onNavigateToChats = { }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
        ) {
            items(chats) { chat ->
                ChatListItem(chat, role, onClick = { onSelectChat(if (role == "Paciente") chat.doctorId else chat.patientId) })
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F5F9))
            }
        }
    }
}

@Composable
fun ChatListItem(chat: ChatConnection, role: String, onClick: () -> Unit) {
    val unreadCount = if (role == "Paciente") chat.unreadCountPatient else chat.unreadCountDoctor
    val isUnread = unreadCount > 0 || chat.hasUnread

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar com Bolinha Vermelha se houver mensagem não lida
        Box {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = TealPrimary)
            }

            if (isUnread) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                        .align(Alignment.TopEnd)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (role == "Paciente") chat.doctorName else chat.patientName,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = chat.lastMessageTime,
                    fontSize = 11.sp,
                    color = if (isUnread) Color(0xFFEF4444) else Color.Gray,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = chat.lastMessageText,
                    fontSize = 13.sp,
                    color = if (isUnread) Color(0xFF1E293B) else Color.Gray,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                if (isUnread) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                    )
                }
            }
            
            if (role == "Médico") {
                Text(
                    text = stringResource(R.string.active_patient_label),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatListPreview() {
    MedConectTheme {
        ChatListScreen(
            chats = listOf(
                ChatConnection(
                    doctorName = "Dr. Alan Medina Wehbe",
                    lastMessageText = "Olá Carlos! Sim, por favor, se você puder...",
                    lastMessageTime = "11:02",
                    unreadCountPatient = 1,
                    hasUnread = true
                ),
                ChatConnection(
                    doctorName = "Dra. Luiza Souza Silva",
                    lastMessageText = "Nenhuma mensagem enviada ainda.",
                    lastMessageTime = "Ontem",
                    unreadCountPatient = 0
                )
            )
        )
    }
}
