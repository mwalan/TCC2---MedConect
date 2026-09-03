package com.medconect.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.medconect.data.model.Doctor
import com.medconect.data.model.Patient
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    fun getCurrentUserId(): String? = auth.currentUser?.uid

    suspend fun getPatient(uid: String): Patient? {
        return try {
            firestore.collection("patients").document(uid).get().await().toObject(Patient::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getDoctor(uid: String): Doctor? {
        return try {
            firestore.collection("doctors").document(uid).get().await().toObject(Doctor::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun logout() {
        auth.signOut()
    }

    suspend fun registerPatient(patient: Patient, password: String): Result<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(patient.email, password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("Não foi possível obter o ID do usuário gerado."))
            val finalPatient = patient.copy(id = uid)
            
            // Salva os dados no Firestore com limite de tempo de 5s para evitar travamento
            try {
                kotlinx.coroutines.withTimeout(5000) {
                    firestore.collection("patients").document(uid).set(finalPatient).await()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerDoctor(doctor: Doctor, password: String): Result<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(doctor.email, password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("Não foi possível obter o ID do usuário gerado."))
            val finalDoctor = doctor.copy(id = uid)
            
            try {
                kotlinx.coroutines.withTimeout(5000) {
                    firestore.collection("doctors").document(uid).set(finalDoctor).await()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid
            if (uid != null) {
                Result.success(uid)
            } else {
                Result.failure(Exception("Usuário não encontrado."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
