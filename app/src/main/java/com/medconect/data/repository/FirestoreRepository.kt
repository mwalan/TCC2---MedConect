package com.medconect.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.medconect.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    // --- Doctors ---
    fun getDoctorsFlow(): Flow<List<Doctor>> = callbackFlow {
        val subscription = firestore.collection("doctors")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("FirestoreRepository", "Erro ao carregar médicos", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val doctorsList = snapshot.toObjects(Doctor::class.java)
                    trySend(doctorsList)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun getDoctors(): List<Doctor> {
        return try {
            firestore.collection("doctors")
                .get()
                .await()
                .toObjects(Doctor::class.java)
        } catch (e: Exception) {
            android.util.Log.e("FirestoreRepository", "Erro em getDoctors", e)
            emptyList()
        }
    }

    suspend fun getDoctorById(doctorId: String): Doctor? {
        return try {
            firestore.collection("doctors").document(doctorId).get().await().toObject(Doctor::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // --- Patients ---
    suspend fun getPatientById(patientId: String): Patient? {
        return try {
            firestore.collection("patients").document(patientId).get().await().toObject(Patient::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updatePatientAge(patientId: String, newAge: Int) {
        try {
            firestore.collection("patients").document(patientId).update("age", newAge).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getDoctorPatients(doctorId: String): List<Patient> {
        return try {
            val apptsSnapshot = firestore.collection("appointments")
                .whereEqualTo("doctorId", doctorId)
                .get()
                .await()
            
            val patientIds = apptsSnapshot.toObjects(Appointment::class.java)
                .map { it.patientId }
                .filter { it.isNotBlank() }
                .distinct()
            
            if (patientIds.isEmpty()) return emptyList()
            
            val patientsList = mutableListOf<Patient>()
            for (id in patientIds) {
                val patient = getPatientById(id)
                if (patient != null) {
                    patientsList.add(patient)
                }
            }
            patientsList
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- Appointments ---
    suspend fun bookAppointment(appointment: Appointment): Boolean {
        return try {
            val ref = firestore.collection("appointments").document()
            val newAppt = appointment.copy(id = ref.id)
            ref.set(newAppt).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun getPatientAppointments(patientId: String): Flow<List<Appointment>> = callbackFlow {
        val subscription = firestore.collection("appointments")
            .whereEqualTo("patientId", patientId)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Appointment::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getDoctorAppointments(doctorId: String): Flow<List<Appointment>> = callbackFlow {
        val subscription = firestore.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .orderBy("date", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Appointment::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Boolean {
        return try {
            firestore.collection("appointments").document(appointmentId)
                .update("status", status)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // --- Clinical Records ---
    suspend fun saveClinicalRecord(record: ClinicalRecord): Boolean {
        return try {
            val ref = firestore.collection("clinical_records").document()
            val newRecord = record.copy(id = ref.id)
            ref.set(newRecord).await()
            true
        } catch (e: Exception) {
            android.util.Log.e("FirestoreRepository", "Erro ao salvar prontuário", e)
            false
        }
    }

    fun getPatientHistoryFlow(patientId: String): Flow<List<ClinicalRecord>> = callbackFlow {
        val subscription = firestore.collection("clinical_records")
            .whereEqualTo("patientId", patientId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("FirestoreRepository", "Erro ao carregar prontuário", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(ClinicalRecord::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun getPatientHistory(patientId: String): List<ClinicalRecord> {
        return try {
            firestore.collection("clinical_records")
                .whereEqualTo("patientId", patientId)
                .get()
                .await()
                .toObjects(ClinicalRecord::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- Messages / Chat ---
    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        // No Firestore real, chatId poderia ser algo como "patientId_doctorId"
        val subscription = firestore.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Message::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun sendMessage(chatId: String, message: Message): Boolean {
        return try {
            firestore.collection("chats").document(chatId).collection("messages")
                .add(message)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun markMessagesAsRead(chatId: String, currentUserId: String) {
        try {
            val snapshot = firestore.collection("chats").document(chatId).collection("messages")
                .whereNotEqualTo("senderId", currentUserId)
                .whereEqualTo("read", false)
                .get()
                .await()
            for (doc in snapshot.documents) {
                doc.reference.update("read", true).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateDoctorCalendarStatus(doctorId: String, isConnected: Boolean, email: String?): Boolean {
        return try {
            firestore.collection("doctors").document(doctorId)
                .update(
                    mapOf(
                        "isGoogleCalendarConnected" to isConnected,
                        "googleCalendarEmail" to email
                    )
                )
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateDoctorAvailableHours(doctorId: String, hours: List<String>): Boolean {
        return try {
            firestore.collection("doctors").document(doctorId)
                .update("availableHours", hours)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateDoctorSchedule(doctorId: String, days: List<String>, hours: List<String>): Boolean {
        return try {
            firestore.collection("doctors").document(doctorId)
                .update(
                    mapOf(
                        "availableDays" to days,
                        "availableHours" to hours
                    )
                )
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
