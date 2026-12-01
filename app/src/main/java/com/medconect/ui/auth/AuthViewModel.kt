package com.medconect.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medconect.R
import com.medconect.data.model.Doctor
import com.medconect.data.model.Patient
import com.medconect.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, password: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.login(email, password)
            if (result.isSuccess) {
                val uid = result.getOrNull()!!
                val userExists = if (role == "Paciente") {
                    repository.getPatient(uid) != null
                } else {
                    repository.getDoctor(uid) != null
                }

                if (userExists) {
                    _authState.value = AuthState.Success(role, uid)
                } else {
                    _authState.value = AuthState.Error(R.string.error_wrong_role_account)
                    repository.logout()
                }
            } else {
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Erro de autenticação"
                _authState.value = AuthState.Error(mapFirebaseErrorToResId(errorMsg))
            }
        }
    }

    fun registerPatient(patient: Patient, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.registerPatient(patient, password)
            if (result.isSuccess) {
                _authState.value = AuthState.Success("Paciente", repository.getCurrentUserId() ?: "")
            } else {
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar"
                _authState.value = AuthState.Error(mapFirebaseErrorToResId(errorMsg))
            }
        }
    }

    fun registerDoctor(doctor: Doctor, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.registerDoctor(doctor, password)
            if (result.isSuccess) {
                _authState.value = AuthState.Success("Médico", repository.getCurrentUserId() ?: "")
            } else {
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Erro ao cadastrar"
                _authState.value = AuthState.Error(mapFirebaseErrorToResId(errorMsg))
            }
        }
    }

    private fun mapFirebaseErrorToResId(message: String): Int {
        return when {
            message.contains("CPF já está cadastrado", ignoreCase = true) -> R.string.error_cpf_already_registered
            message.contains("PERMISSION_DENIED", ignoreCase = true) || message.contains("permission-denied", ignoreCase = true) -> R.string.error_firestore_permission
            message.contains("email address is already in use", ignoreCase = true) || message.contains("email-already-in-use", ignoreCase = true) -> R.string.error_email_in_use
            message.contains("badly formatted", ignoreCase = true) || message.contains("invalid-email", ignoreCase = true) -> R.string.error_invalid_email_format
            message.contains("weak password", ignoreCase = true) || message.contains("weak-password", ignoreCase = true) -> R.string.error_weak_password
            message.contains("user not found", ignoreCase = true) || message.contains("user-not-found", ignoreCase = true) -> R.string.error_user_not_found
            message.contains("wrong password", ignoreCase = true) || message.contains("invalid-credential", ignoreCase = true) || message.contains("invalid-password", ignoreCase = true) -> R.string.error_wrong_credentials
            message.contains("network", ignoreCase = true) || message.contains("network-request-failed", ignoreCase = true) -> R.string.error_network_failure
            message.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) || message.contains("disabled", ignoreCase = true) -> R.string.error_auth_disabled
            else -> R.string.error_generic
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val role: String, val userId: String) : AuthState()
        data class Error(val messageResId: Int) : AuthState()
    }
}
