package com.medconect.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
                    _authState.value = AuthState.Error("Esta conta pertence a outro tipo de perfil (não é $role).")
                    repository.logout()
                }
            } else {
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Erro de autenticação"
                _authState.value = AuthState.Error(mapFirebaseError(errorMsg))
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
                _authState.value = AuthState.Error(mapFirebaseError(errorMsg))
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
                _authState.value = AuthState.Error(mapFirebaseError(errorMsg))
            }
        }
    }

    private fun mapFirebaseError(message: String): String {
        return when {
            message.contains("PERMISSION_DENIED", ignoreCase = true) || message.contains("permission-denied", ignoreCase = true) -> "Permissão negada no Firestore. Altere as Regras (Rules) no Firebase para 'allow read, write: if true;'."
            message.contains("email address is already in use", ignoreCase = true) -> "Este e-mail já está cadastrado por outra conta."
            message.contains("badly formatted", ignoreCase = true) -> "O formato do e-mail inserido é inválido."
            message.contains("weak password", ignoreCase = true) -> "A senha é muito fraca. Digite pelo menos 6 caracteres."
            message.contains("user not found", ignoreCase = true) -> "Nenhum usuário encontrado com este e-mail."
            message.contains("wrong password", ignoreCase = true) || message.contains("invalid-credential", ignoreCase = true) -> "E-mail ou senha incorretos."
            message.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) || message.contains("disabled", ignoreCase = true) -> "O login por E-mail/Senha precisa ser ativado no Console do Firebase (Authentication > Sign-in method)."
            else -> "Erro no Firebase: $message"
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val role: String, val userId: String) : AuthState()
        data class Error(val message: String) : AuthState()
    }
}
