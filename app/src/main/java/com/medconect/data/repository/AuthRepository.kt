package com.medconect.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.medconect.data.model.Doctor
import com.medconect.data.model.Patient
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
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

    suspend fun checkCpfExists(cpf: String): Boolean {
        return try {
            val snapshot = firestore.collection("patients")
                .whereEqualTo("cpf", cpf)
                .get()
                .await()
            !snapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    suspend fun registerPatient(patient: Patient, password: String): Result<Unit> {
        return try {
            val cpfExists = checkCpfExists(patient.cpf)
            if (cpfExists) {
                return Result.failure(Exception("Este CPF já está cadastrado no sistema."))
            }

            val result = auth.createUserWithEmailAndPassword(patient.email, password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("Não foi possível obter o ID do usuário gerado."))
            val finalPatient = patient.copy(id = uid)
            
            // Salva no Firestore com limite de 6s para a confirmação do servidor.
            // Mesmo se o servidor demorar, o Firestore salva em cache local e sincroniza no segundo plano!
            try {
                withTimeout(6000) {
                    firestore.collection("patients").document(uid).set(finalPatient).await()
                }
            } catch (e: Exception) {
                android.util.Log.w("AuthRepository", "Aguardando confirmação do Firestore em segundo plano...", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Erro no cadastro de paciente", e)
            Result.failure(e)
        }
    }

    suspend fun registerDoctor(doctor: Doctor, password: String): Result<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(doctor.email, password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("Não foi possível obter o ID do usuário gerado."))
            val finalDoctor = doctor.copy(id = uid)
            
            // Salva no Firestore com limite de 6s para a confirmação do servidor.
            try {
                withTimeout(6000) {
                    firestore.collection("doctors").document(uid).set(finalDoctor).await()
                }
            } catch (e: Exception) {
                android.util.Log.w("AuthRepository", "Aguardando confirmação do Firestore em segundo plano...", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Erro no cadastro de médico", e)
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
