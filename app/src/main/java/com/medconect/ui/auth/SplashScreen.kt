package com.medconect.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.medconect.ui.components.MedConectButton
import com.medconect.ui.theme.MedConectTheme
import com.medconect.ui.theme.TealPrimary

@Composable
fun SplashScreen(
    onSelectPatient: () -> Unit,
    onSelectDoctor: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header com Logo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(TealPrimary),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Person, // TODO: Substituir por logo real
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "MedConect",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Prontuários & Consultas em Tempo Real",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Conteúdo Central
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Seja bem-vindo",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "A ponte segura entre médicos e pacientes. Agende consultas, converse em tempo real e acesse prontuários.",
                fontSize = 14.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Botões de Seleção
        Column(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth()
        ) {
            MedConectButton(
                text = "Sou Paciente",
                onClick = onSelectPatient,
                containerColor = TealPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            MedConectButton(
                text = "Sou Médico",
                onClick = onSelectDoctor,
                containerColor = Color(0xFF1E293B)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    MedConectTheme {
        SplashScreen(onSelectPatient = {}, onSelectDoctor = {})
    }
}
