package com.medconect.ui

import androidx.compose.runtime.*
import kotlinx.coroutines.launch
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
    object DoctorPatientList : Screen("doctor_patient_list/{userId}") {
        fun createRoute(userId: String) = "doctor_patient_list/$userId"
    }
    object PatientHistory : Screen("patient_history/{userId}") {
        fun createRoute(userId: String) = "patient_history/$userId"
    }
    object DoctorProfile : Screen("doctor_profile/{userId}/{doctorId}") {
        fun createRoute(userId: String, doctorId: String) = "doctor_profile/$userId/$doctorId"
    }
    object PatientRecord : Screen("patient_record/{patientId}") {
        fun createRoute(patientId: String) = "patient_record/$patientId"
    }
    object PrescriptionForm : Screen("prescription_form/{doctorId}/{patientId}") {
        fun createRoute(doctorId: String, patientId: String) = "prescription_form/$doctorId/$patientId"
    }
    object ChatList : Screen("chat_list/{role}/{userId}") {
        fun createRoute(role: String, userId: String) = "chat_list/$role/$userId"
    }
    object ChatRoom : Screen("chat_room/{role}/{userId}/{otherId}") {
        fun createRoute(role: String, userId: String, otherId: String) = "chat_room/$role/$userId/$otherId"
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
            val errState = state as? AuthViewModel.AuthState.Error
            val errorMsg = errState?.let { androidx.compose.ui.res.stringResource(id = it.messageResId) }

            LoginScreen(
                role = "Paciente",
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = errorMsg,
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
            val errState = state as? AuthViewModel.AuthState.Error
            val errorMsg = errState?.let { androidx.compose.ui.res.stringResource(id = it.messageResId) }

            LoginScreen(
                role = "Médico",
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = errorMsg,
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
            val errState = state as? AuthViewModel.AuthState.Error
            val errorMsg = errState?.let { androidx.compose.ui.res.stringResource(id = it.messageResId) }

            RegisterPatientScreen(
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = errorMsg,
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
            val errState = state as? AuthViewModel.AuthState.Error
            val errorMsg = errState?.let { androidx.compose.ui.res.stringResource(id = it.messageResId) }

            RegisterDoctorScreen(
                isLoading = state is AuthViewModel.AuthState.Loading,
                errorMessage = errorMsg,
                onRegister = { name, email, crm, pass, spec, edu -> 
                    val doctor = Doctor(name = name, email = email, crm = crm, mainSpecialty = spec, education = edu)
                    authViewModel.registerDoctor(doctor, pass)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Patient Main Tabs
        composable(Screen.PatientDashboard.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val viewModel: PatientViewModel = hiltViewModel()
            val coroutineScope = rememberCoroutineScope()
            LaunchedEffect(userId) { viewModel.loadPatientData(userId) }
            val patient by viewModel.patient.collectAsState()
            val appts by viewModel.appointments.collectAsState()
            
            val displayPatient = patient ?: Patient(id = userId, name = "Paciente MedConect", cpf = "000.000.000-00", age = 30)

            PatientDashboardScreen(
                patient = displayPatient,
                appointments = appts,
                selectedTab = "Início",
                onConfirmPresence = { id -> viewModel.updateAppointmentStatus(id, AppointmentStatus.CONFIRMED) },
                onCancelAppointment = { appt ->
                    coroutineScope.launch {
                        val doc = viewModel.getDoctorById(appt.doctorId)
                        viewModel.cancelAppointment(appt, doc?.googleCalendarEmail)
                    }
                },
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
                onSelectDoctor = { doctorId -> navController.navigate(Screen.DoctorProfile.createRoute(userId, doctorId)) },
                onNavigateToHome = { navController.navigate(Screen.PatientDashboard.createRoute(userId)) },
                onNavigateToHistory = { navController.navigate(Screen.PatientHistory.createRoute(userId)) },
                onNavigateToMessages = { navController.navigate(Screen.ChatList.createRoute("Paciente", userId)) }
            )
        }

        composable(Screen.DoctorProfile.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
            val viewModel: PatientViewModel = hiltViewModel()
            val coroutineScope = rememberCoroutineScope()
            
            var doctorState by remember { mutableStateOf<Doctor?>(null) }
            var existingAppts by remember { mutableStateOf<List<Appointment>>(emptyList()) }
            var googleCalendarBlockedTimes by remember { mutableStateOf<List<String>>(emptyList()) }
            val patientState by viewModel.patient.collectAsState()

            LaunchedEffect(doctorId) {
                viewModel.loadPatientData(userId)
                val doc = viewModel.getDoctorById(doctorId)
                doctorState = doc

                viewModel.getDoctorAppointments(doctorId).collect {
                    existingAppts = it
                }
            }

            val doctor = doctorState ?: Doctor(id = doctorId, name = "Carregando médico...", mainSpecialty = "")
            val currentPatient = patientState ?: Patient(id = userId, name = "Paciente")

            DoctorProfileScreen(
                doctor = doctor,
                existingAppointments = existingAppts,
                googleCalendarBlockedTimes = googleCalendarBlockedTimes,
                onLoadCalendarBlockedTimes = { selectedDate ->
                    if (doctor.isGoogleCalendarConnected && !doctor.googleCalendarEmail.isNullOrBlank()) {
                        coroutineScope.launch {
                            googleCalendarBlockedTimes = viewModel.getGoogleCalendarBlockedTimes(doctor.googleCalendarEmail, selectedDate)
                        }
                    }
                },
                onNavigateBack = { navController.popBackStack() },
                onConfirmAppointment = { date, time ->
                    val appt = Appointment(
                        patientId = currentPatient.id,
                        patientName = currentPatient.name,
                        doctorId = doctor.id,
                        doctorName = doctor.name,
                        doctorSpecialty = doctor.mainSpecialty,
                        date = date,
                        time = time,
                        status = AppointmentStatus.PENDING
                    )
                    viewModel.bookAppointment(appt, doctor.googleCalendarEmail)
                    navController.navigate(Screen.PatientDashboard.createRoute(userId)) {
                        popUpTo(Screen.PatientDashboard.createRoute(userId)) { inclusive = true }
                    }
                }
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

        // Doctor Main Tabs
        composable(Screen.DoctorDashboard.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val viewModel: DoctorViewModel = hiltViewModel()
            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
                    val email = account?.email ?: GoogleSignIn.getLastSignedInAccount(navController.context)?.email ?: "medico.google@gmail.com"
                    viewModel.updateCalendarLink(userId, true, email)
                } catch (e: Exception) {
                    android.util.Log.e("NavGraph", "Erro no Google SignIn, aplicando conta ativa", e)
                    val lastAccount = GoogleSignIn.getLastSignedInAccount(navController.context)
                    val email = lastAccount?.email ?: "medico.google@gmail.com"
                    viewModel.updateCalendarLink(userId, true, email)
                }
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
                onSaveSchedule = { days, hours -> viewModel.updateAvailableSchedule(userId, days, hours) },
                onNavigateToAgenda = { },
                onNavigateToPatients = { navController.navigate(Screen.DoctorPatientList.createRoute(userId)) },
                onNavigateToChats = { navController.navigate(Screen.ChatList.createRoute("Médico", userId)) },
                onNavigateToConfig = { launcher.launch(viewModel.getCalendarSignInIntent()) },
                onOpenPatientRecord = { id -> navController.navigate(Screen.PatientRecord.createRoute(id)) },
                onOpenChat = { patientId -> navController.navigate(Screen.ChatRoom.createRoute("Médico", userId, patientId)) },
                onConfirmAppointment = { id -> viewModel.updateAppointmentStatus(id, AppointmentStatus.CONFIRMED) },
                onCompleteAppointment = { id -> viewModel.updateAppointmentStatus(id, AppointmentStatus.COMPLETED) },
                onCancelAppointment = { appt -> viewModel.cancelAppointment(appt, displayDoctor.googleCalendarEmail) }
            )
        }

        composable(Screen.DoctorPatientList.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val viewModel: DoctorViewModel = hiltViewModel()
            LaunchedEffect(userId) { viewModel.loadDoctorPatients(userId) }
            val patients by viewModel.patients.collectAsState()

            DoctorPatientListScreen(
                patients = patients,
                onNavigateBack = { navController.popBackStack() },
                onSelectPatient = { patientId -> navController.navigate(Screen.PatientRecord.createRoute(patientId)) },
                onNavigateToAgenda = { navController.navigate(Screen.DoctorDashboard.createRoute(userId)) },
                onNavigateToChats = { navController.navigate(Screen.ChatList.createRoute("Médico", userId)) }
            )
        }

        composable(Screen.ChatList.route) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Paciente"
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            
            val patientViewModel: PatientViewModel = hiltViewModel()
            val doctorViewModel: DoctorViewModel = hiltViewModel()

            val patientAppts by patientViewModel.appointments.collectAsState()
            val doctorAppts by doctorViewModel.appointments.collectAsState()

            LaunchedEffect(userId, role) {
                if (role == "Paciente") {
                    patientViewModel.loadPatientData(userId)
                } else {
                    doctorViewModel.loadDoctorData(userId)
                }
            }

            val activeAppts = if (role == "Paciente") patientAppts else doctorAppts

            // Mapeia agendamentos reais em conexões de chat
            val chats = activeAppts.distinctBy { if (role == "Paciente") it.doctorId else it.patientId }
                .map { appt ->
                    ChatConnection(
                        patientId = appt.patientId,
                        patientName = appt.patientName,
                        doctorId = appt.doctorId,
                        doctorName = appt.doctorName,
                        lastMessageText = "Consulta agendada para ${appt.date} às ${appt.time}",
                        lastMessageTime = appt.date
                    )
                }

            ChatListScreen(
                role = role,
                chats = chats,
                onNavigateBack = { navController.popBackStack() },
                onSelectChat = { otherId -> navController.navigate(Screen.ChatRoom.createRoute(role, userId, otherId)) },
                onNavigateToHome = { if (role == "Paciente") navController.navigate(Screen.PatientDashboard.createRoute(userId)) },
                onNavigateToSearchDoctors = { if (role == "Paciente") navController.navigate(Screen.DoctorList.createRoute(userId)) },
                onNavigateToHistory = { if (role == "Paciente") navController.navigate(Screen.PatientHistory.createRoute(userId)) },
                onNavigateToAgenda = { if (role == "Médico") navController.navigate(Screen.DoctorDashboard.createRoute(userId)) },
                onNavigateToPatients = { if (role == "Médico") navController.navigate(Screen.DoctorPatientList.createRoute(userId)) }
            )
        }

        // Subpages (Bottom Bar Hidden)
        composable(Screen.ChatRoom.route) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Paciente"
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val otherId = backStackEntry.arguments?.getString("otherId") ?: ""
            
            val chatViewModel: ChatViewModel = hiltViewModel()
            val patientViewModel: PatientViewModel = hiltViewModel()

            val patientId = if (role == "Paciente") userId else otherId
            val doctorId = if (role == "Paciente") otherId else userId
            val chatId = "${patientId}_${doctorId}"

            var otherName by remember { mutableStateOf("Carregando...") }
            var otherSub by remember { mutableStateOf("") }

            LaunchedEffect(chatId) {
                chatViewModel.loadMessages(chatId)
                chatViewModel.markMessagesAsRead(chatId, userId)
                if (role == "Paciente") {
                    val doc = patientViewModel.getDoctorById(doctorId)
                    if (doc != null) {
                        otherName = doc.name
                        otherSub = doc.mainSpecialty
                    }
                } else {
                    val pat = patientViewModel.getPatientById(patientId)
                    if (pat != null) {
                        otherName = pat.name
                        otherSub = "CPF: ${pat.cpf}"
                    }
                }
            }

            val messages by chatViewModel.messages.collectAsState()

            ChatRoomScreen(
                role = role,
                otherPartyName = otherName,
                otherPartySub = otherSub,
                messages = messages,
                onNavigateBack = { navController.popBackStack() },
                onSendMessage = { text -> 
                    chatViewModel.sendMessage(
                        chatId = chatId,
                        text = text,
                        senderId = userId,
                        senderType = if (role == "Paciente") "patient" else "doctor",
                        recipientId = otherId
                    )
                },
                onViewRecord = { if (role == "Médico") navController.navigate(Screen.PatientRecord.createRoute(otherId)) }
            )
        }

        composable(Screen.PatientRecord.route) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
            val viewModel: PatientViewModel = hiltViewModel()
            LaunchedEffect(patientId) { 
                viewModel.loadPatientData(patientId)
                viewModel.loadHistory(patientId)
            }
            val patient by viewModel.patient.collectAsState()
            val history by viewModel.history.collectAsState()

            val displayPatient = patient ?: Patient(id = patientId, name = "Paciente", cpf = "000.000.000-00", age = 30)

            DoctorPatientRecordScreen(
                patient = displayPatient,
                history = history,
                onClose = { navController.popBackStack() },
                onNewPrescription = { navController.navigate(Screen.PrescriptionForm.createRoute("doc_id", patientId)) },
                onOpenChat = { navController.navigate(Screen.ChatRoom.createRoute("Médico", "doc_id", patientId)) }
            )
        }

        composable(Screen.PrescriptionForm.route) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
            val patientId = backStackEntry.arguments?.getString("patientId") ?: ""
            val viewModel: PatientViewModel = hiltViewModel()
            
            var patientState by remember { mutableStateOf<Patient?>(null) }
            var doctorState by remember { mutableStateOf<Doctor?>(null) }

            LaunchedEffect(patientId, doctorId) {
                patientState = viewModel.getPatientById(patientId)
                doctorState = viewModel.getDoctorById(doctorId)
            }

            val displayPatient = patientState ?: Patient(id = patientId, name = "Paciente", cpf = "000.000.000-00", age = 30)
            val displayDoctor = doctorState ?: Doctor(id = doctorId, name = "Dr. MedConect", mainSpecialty = "Clínico Geral")

            val todayDate = remember {
                val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                sdf.format(java.util.Date())
            }

            PrescriptionFormScreen(
                patient = displayPatient,
                onClose = { navController.popBackStack() },
                onFinishConsultation = { text, exams ->
                    val record = ClinicalRecord(
                        patientId = displayPatient.id,
                        doctorId = displayDoctor.id,
                        doctorName = displayDoctor.name,
                        doctorSpecialty = displayDoctor.mainSpecialty,
                        date = todayDate,
                        prescriptionText = text,
                        examsOrdered = exams
                    )
                    viewModel.saveClinicalRecord(record)
                    navController.popBackStack()
                }
            )
        }
    }
}
