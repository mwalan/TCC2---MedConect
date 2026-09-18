package com.medconect.ui.doctor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medconect.data.model.Appointment
import com.medconect.data.model.ClinicalRecord
import com.medconect.data.model.Doctor
import com.medconect.data.model.Patient
import com.medconect.data.repository.FirestoreRepository
import com.medconect.data.service.GoogleCalendarService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DoctorViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    private val googleCalendarService: GoogleCalendarService
) : ViewModel() {

    private val _doctor = MutableStateFlow<Doctor?>(null)
    val doctor: StateFlow<Doctor?> = _doctor

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments

    private val _patients = MutableStateFlow<List<Patient>>(emptyList())
    val patients: StateFlow<List<Patient>> = _patients

    fun getCalendarSignInIntent() = googleCalendarService.getSignInIntent()

    fun loadDoctorData(doctorId: String) {
        viewModelScope.launch {
            _doctor.value = repository.getDoctorById(doctorId)
            
            repository.getDoctorAppointments(doctorId).collect {
                _appointments.value = it
            }
        }
        loadDoctorPatients(doctorId)
    }

    fun loadDoctorPatients(doctorId: String) {
        viewModelScope.launch {
            _patients.value = repository.getDoctorPatients(doctorId)
        }
    }

    fun updateCalendarLink(doctorId: String, isConnected: Boolean, email: String?) {
        viewModelScope.launch {
            val success = repository.updateDoctorCalendarStatus(doctorId, isConnected, email)
            if (success) {
                _doctor.value = _doctor.value?.copy(
                    isGoogleCalendarConnected = isConnected,
                    googleCalendarEmail = email
                )
            }
        }
    }

    fun updateAvailableHours(doctorId: String, hours: List<String>) {
        viewModelScope.launch {
            val success = repository.updateDoctorAvailableHours(doctorId, hours)
            if (success) {
                _doctor.value = _doctor.value?.copy(availableHours = hours)
            }
        }
    }

    fun saveRecord(record: ClinicalRecord) {
        viewModelScope.launch {
            repository.saveClinicalRecord(record)
        }
    }

    fun updateAppointmentStatus(appointmentId: String, status: com.medconect.data.model.AppointmentStatus) {
        viewModelScope.launch {
            repository.updateAppointmentStatus(appointmentId, status)
        }
    }
}
