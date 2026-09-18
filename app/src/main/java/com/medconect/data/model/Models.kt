package com.medconect.data.model

import java.util.Date

val DEFAULT_AVAILABLE_HOURS = listOf(
    "08:00", "08:30", "09:00", "09:30",
    "10:00", "10:30", "11:00", "11:30",
    "13:00", "13:30", "14:00", "14:30",
    "15:00", "15:30", "16:00", "16:30"
)

data class Doctor(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val crm: String = "", // Formato: "123456/SP"
    val mainSpecialty: String = "",
    val secondarySpecialties: List<String> = emptyList(),
    val education: String = "",
    val photoUrl: String = "",
    val isGoogleCalendarConnected: Boolean = false,
    val googleCalendarEmail: String? = null,
    val availableHours: List<String> = DEFAULT_AVAILABLE_HOURS,
    val rating: Double = 5.0
)

data class Patient(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val cpf: String = "", // "999.999.999-99"
    val birthDate: String = "", // YYYY-MM-DD
    val age: Int = 0,
    val height: Int = 0, // cm
    val weight: Double = 0.0, // kg
    val photoUrl: String = ""
)

enum class AppointmentStatus {
    PENDING, CONFIRMED, COMPLETED, CANCELLED
}

data class Appointment(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialty: String = "",
    val date: String = "", // YYYY-MM-DD
    val time: String = "", // HH:mm
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    val googleCalendarSynced: Boolean = false,
    val cancelledBy: String? = null, // "doctor" or "patient"
    val cancellationReason: String? = null
)

data class ClinicalRecord(
    val id: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialty: String = "",
    val date: String = "",
    val prescriptionText: String = "",
    val examsOrdered: List<String> = emptyList(),
    val examsResults: Map<String, ExamResult>? = null
)

data class ExamResult(
    val resultText: String = "",
    val fileUrl: String? = null,
    val date: String = ""
)

data class Message(
    val id: String = "",
    val senderId: String = "",
    val recipientId: String = "",
    val senderType: String = "", // "patient" or "doctor"
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val read: Boolean = false
)

data class ChatConnection(
    val patientId: String = "",
    val patientName: String = "",
    val patientPhoto: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorPhoto: String = "",
    val lastMessageText: String = "",
    val lastMessageTime: String = "",
    val hasUnread: Boolean = false,
    val unreadCountPatient: Int = 0,
    val unreadCountDoctor: Int = 0
)

data class GoogleCalendarBlocker(
    val id: String = "",
    val doctorId: String = "",
    val date: String = "", // YYYY-MM-DD
    val time: String = "", // HH:mm
    val summary: String = "" // e.g. "Congresso Médico"
)
