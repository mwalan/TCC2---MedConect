package com.medconect.ui

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.medconect.data.model.*
import com.medconect.ui.auth.*
import com.medconect.ui.chat.ChatListScreen
import com.medconect.ui.chat.ChatRoomScreen
import com.medconect.ui.chat.ChatViewModel
import com.medconect.ui.doctor.*
import com.medconect.ui.patient.*

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object LoginPatient : Screen("login_patient")
    object LoginDoctor : Screen("login_doctor")
    object RegisterPatient : Screen("register_patient")
    object RegisterDoctor : Screen("register_doctor")
    object PatientDashboard : Screen("patient_dashboard/{userId}") {
        fun createRoute(userId: String) = "patient_dashboard/$userId"
    }
    object DoctorDashboard : Screen("doctor_dashboard/{userId}") {
        fun createRoute(userId: String) = "doctor_dashboard/$userId"
    }
    object DoctorList : Screen("doctor_list/{userId}") {
        fun createRoute(userId: String) = "doctor_list/$userId"
    }
    object PatientHistory : Screen("patient_history/{userId}") {
        fun createRoute(userId: String) = "patient_history/$userId"
    }
    object DoctorProfile : Screen("doctor_profile/{doctorId}") {
        fun createRoute(doctorId: String) = "doctor_profile/$doctorId"
    }
    object PatientRecord : Screen("patient_record/{patientId}") {
        fun createRoute(patientId: String) = "patient_record/$patientId"
    }
    object PrescriptionForm : Screen("prescription_form/{patientId}") {
        fun createRoute(patientId: String) = "prescription_form/$patientId"
    }
    object ChatList : Screen("chat_list/{role}/{userId}") {
        fun createRoute(role: String, userId: String) = "chat_list/$role/$userId"
    }
    object ChatRoom : Screen("chat_room/{role}/{otherId}") {
        fun createRoute(role: String, otherId: String) = "chat_room/$role/$otherId"
    }
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSelectPatient = { navController.navigate(Screen.LoginPatient.route) },
                onSelectDoctor = { navController.navigate(Screen.LoginDoctor.route) }
            )
        }
        
        // Auth
        composable(Screen.LoginPatient.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            val state by authViewModel.authState.collectAsState()
            LaunchedEffect(state) {
                if (state is AuthViewModel.AuthState.Success) {
                    val userId = (state as AuthViewModel.AuthState.Success).userId
                    navController.navigate(Screen.PatientDashboard.createRoute(userId)) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    authViewModel.resetState()
                }
            }
            LoginScreen(
                role = "Paciente",
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = (state as? AuthViewModel.AuthState.Error)?.message,
                onLogin = { email, password -> authViewModel.login(email, password, "Paciente") },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(Screen.RegisterPatient.route) }
            )
        }

        composable(Screen.LoginDoctor.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            val state by authViewModel.authState.collectAsState()
            LaunchedEffect(state) {
                if (state is AuthViewModel.AuthState.Success) {
                    val userId = (state as AuthViewModel.AuthState.Success).userId
                    navController.navigate(Screen.DoctorDashboard.createRoute(userId)) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    authViewModel.resetState()
                }
            }
            LoginScreen(
                role = "Médico",
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = (state as? AuthViewModel.AuthState.Error)?.message,
                onLogin = { email, password -> authViewModel.login(email, password, "Médico") },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(Screen.RegisterDoctor.route) }
            )
        }

        composable(Screen.RegisterPatient.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            val state by authViewModel.authState.collectAsState()
            LaunchedEffect(state) {
                if (state is AuthViewModel.AuthState.Success) {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            }
            RegisterPatientScreen(
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = (state as? AuthViewModel.AuthState.Error)?.message,
                onRegister = { name, email, pass, cpf, birth, h, w -> 
                    val calculatedAge = com.medconect.utils.DateUtils.calculateAge(birth)
                    val patient = Patient(name = name, email = email, cpf = cpf, birthDate = birth, age = calculatedAge, height = h, weight = w)
                    authViewModel.registerPatient(patient, pass)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.RegisterDoctor.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            val state by authViewModel.authState.collectAsState()
            LaunchedEffect(state) {
                if (state is AuthViewModel.AuthState.Success) {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            }
            RegisterDoctorScreen(
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = (state as? AuthViewModel.AuthState.Error)?.message,
                onRegister = { name, email, crm, pass, spec, edu -> 
                    val doctor = Doctor(name = name, email = email, crm = crm, mainSpecialty = spec, education = edu)
                    authViewModel.registerDoctor(doctor, pass)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Patient Main Tabs (Bottom Bar Visible)
        composable(Screen.PatientDashboard.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val viewModel: PatientViewModel = hiltViewModel()
            LaunchedEffect(userId) { viewModel.loadPatientData(userId) }
            val patient by viewModel.patient.collectAsState()
            val appts by viewModel.appointments.collectAsState()
            
            val displayPatient = patient ?: Patient(id = userId, name = "Paciente MedConect", cpf = "000.000.000-00", age = 30)

            PatientDashboardScreen(
                patient = displayPatient,
                appointments = appts,
                selectedTab = "Início",
                onNavigateToSearchDoctors = { navController.navigate(Screen.DoctorList.createRoute(userId)) },
                onNavigateToHistory = { navController.navigate(Screen.PatientHistory.createRoute(userId)) },
                onNavigateToMessages = { navController.navigate(Screen.ChatList.createRoute("Paciente", userId)) },
                onLogout = { navController.navigate(Screen.Splash.route) { popUpTo(0) { inclusive = true } } }
            )
        }

        composable(Screen.DoctorList.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val viewModel: PatientViewModel = hiltViewModel()
            LaunchedEffect(Unit) { viewModel.loadDoctors() }
            val doctors by viewModel.doctors.collectAsState()

            DoctorListScreen(
                doctors = doctors,
                onNavigateBack = { navController.popBackStack() },
                onSelectDoctor = { doctorId -> navController.navigate(Screen.DoctorProfile.createRoute(doctorId)) },
                onNavigateToHome = { navController.navigate(Screen.PatientDashboard.createRoute(userId)) },
                onNavigateToHistory = { navController.navigate(Screen.PatientHistory.createRoute(userId)) },
                onNavigateToMessages = { navController.navigate(Screen.ChatList.createRoute("Paciente", userId)) }
            )
        }

        composable(Screen.PatientHistory.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val viewModel: PatientViewModel = hiltViewModel()
            LaunchedEffect(userId) { viewModel.loadHistory(userId) }
            val history by viewModel.history.collectAsState()
            PatientHistoryScreen(
                records = history,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(Screen.PatientDashboard.createRoute(userId)) },
                onNavigateToSearchDoctors = { navController.navigate(Screen.DoctorList.createRoute(userId)) },
                onNavigateToMessages = { navController.navigate(Screen.ChatList.createRoute("Paciente", userId)) }
            )
        }

        // Doctor Main Tabs (Bottom Bar Visible)
        composable(Screen.DoctorDashboard.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val viewModel: DoctorViewModel = hiltViewModel()
            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
                    viewModel.updateCalendarLink(userId, true, account?.email)
                } catch (e: Exception) { e.printStackTrace() }
            }
            LaunchedEffect(userId) { viewModel.loadDoctorData(userId) }
            val doctor by viewModel.doctor.collectAsState()
            val appts by viewModel.appointments.collectAsState()
            
            val displayDoctor = doctor ?: Doctor(id = userId, name = "Dr. MedConect", crm = "000000/UF", mainSpecialty = "Clínico Geral")

            DoctorDashboardScreen(
                doctor = displayDoctor,
                appointments = appts,
                selectedTab = "Agenda",
                onLogout = { navController.navigate(Screen.Splash.route) { popUpTo(0) { inclusive = true } } },
                onLinkCalendar = { launcher.launch(viewModel.getCalendarSignInIntent()) },
                onNavigateToAgenda = { },
                onNavigateToPatients = { navController.navigate(Screen.PatientRecord.createRoute("pat-1")) },
                onNavigateToChats = { navController.navigate(Screen.ChatList.createRoute("Médico", userId)) },
                onNavigateToConfig = { launcher.launch(viewModel.getCalendarSignInIntent()) },
                onOpenPatientRecord = { id -> navController.navigate(Screen.PatientRecord.createRoute(id)) }
            )
        }

        composable(Screen.ChatList.route) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Paciente"
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            ChatListScreen(
                role = role,
                chats = emptyList(),
                onNavigateBack = { navController.popBackStack() },
                onSelectChat = { id -> navController.navigate(Screen.ChatRoom.createRoute(role, id)) },
                onNavigateToHome = { if (role == "Paciente") navController.navigate(Screen.PatientDashboard.createRoute(userId)) },
                onNavigateToSearchDoctors = { if (role == "Paciente") navController.navigate(Screen.DoctorList.createRoute(userId)) },
                onNavigateToHistory = { if (role == "Paciente") navController.navigate(Screen.PatientHistory.createRoute(userId)) },
                onNavigateToAgenda = { if (role == "Médico") navController.navigate(Screen.DoctorDashboard.createRoute(userId)) },
                onNavigateToPatients = { if (role == "Médico") navController.navigate(Screen.PatientRecord.createRoute("pat-1")) }
            )
        }

        // Subpages (Bottom Bar Hidden)
        composable(Screen.DoctorProfile.route) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
            DoctorProfileScreen(
                doctor = Doctor(id = doctorId, name = "Dr. Roberto Cardoso", mainSpecialty = "Ortopedista", crm = "456789/SP"),
                onNavigateBack = { navController.popBackStack() },
                onConfirmAppointment = { _, _ -> navController.popBackStack() }
            )
        }

        composable(Screen.PatientRecord.route) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
            DoctorPatientRecordScreen(
                patient = Patient(id = patientId, name = "Mariana Costa", age = 30, height = 165, weight = 59.0, cpf = "456.789.012-32"),
                onClose = { navController.popBackStack() },
                onNewPrescription = { navController.navigate(Screen.PrescriptionForm.createRoute(patientId)) },
                onOpenChat = { navController.navigate(Screen.ChatRoom.createRoute("Médico", patientId)) }
            )
        }

        composable(Screen.PrescriptionForm.route) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
            PrescriptionFormScreen(
                patient = Patient(id = patientId, name = "Mariana Costa", age = 30, height = 165, weight = 59.0, cpf = "456.789.012-32"),
                onClose = { navController.popBackStack() },
                onFinishConsultation = { _, _ -> navController.popBackStack() }
            )
        }

        composable(Screen.ChatRoom.route) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Paciente"
            val otherId = backStackEntry.arguments?.getString("otherId") ?: ""
            val viewModel: ChatViewModel = hiltViewModel()
            val messages by viewModel.messages.collectAsState()
            ChatRoomScreen(
                role = role,
                otherPartyName = if (role == "Paciente") "Dr. Alan Medina" else "Paciente",
                messages = messages,
                onNavigateBack = { navController.popBackStack() },
                onSendMessage = { text -> viewModel.sendMessage("chat_id", text, "sender", role, "recipient") },
                onViewRecord = { if (role == "Médico") navController.navigate(Screen.PatientRecord.createRoute(otherId)) }
            )
        }
    }
}
