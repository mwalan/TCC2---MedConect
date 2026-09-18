package com.medconect.ui.patient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medconect.data.model.Appointment
import com.medconect.data.model.ClinicalRecord
import com.medconect.data.model.Doctor
import com.medconect.data.model.Patient
import com.medconect.data.repository.FirestoreRepository
import com.medconect.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PatientViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {

    private val _patient = MutableStateFlow<Patient?>(null)
    val patient: StateFlow<Patient?> = _patient

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments

    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors

    private val _history = MutableStateFlow<List<ClinicalRecord>>(emptyList())
    val history: StateFlow<List<ClinicalRecord>> = _history

    fun loadPatientData(patientId: String) {
        viewModelScope.launch {
            val fetchedPatient = repository.getPatientById(patientId)
            if (fetchedPatient != null) {
                val calculatedAge = DateUtils.calculateAge(fetchedPatient.birthDate)
                val finalPatient = if (calculatedAge > 0 && calculatedAge != fetchedPatient.age) {
                    repository.updatePatientAge(patientId, calculatedAge)
                    fetchedPatient.copy(age = calculatedAge)
                } else {
                    fetchedPatient
                }
                _patient.value = finalPatient
            }
            
            repository.getPatientAppointments(patientId).collect {
                _appointments.value = it
            }
        }
    }

    fun loadDoctors() {
        viewModelScope.launch {
            repository.getDoctorsFlow().collect { list ->
                _doctors.value = list
            }
        }
    }

    fun loadHistory(patientId: String) {
        viewModelScope.launch {
            repository.getPatientHistoryFlow(patientId).collect { list ->
                _history.value = list
            }
        }
    }

    fun saveClinicalRecord(record: ClinicalRecord) {
        viewModelScope.launch {
            repository.saveClinicalRecord(record)
        }
    }

    suspend fun getDoctorById(doctorId: String): Doctor? {
        return repository.getDoctorById(doctorId)
    }

    suspend fun getPatientById(patientId: String): Patient? {
        return repository.getPatientById(patientId)
    }

    fun getDoctorAppointments(doctorId: String): Flow<List<Appointment>> {
        return repository.getDoctorAppointments(doctorId)
    }

    fun bookAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.bookAppointment(appointment)
        }
    }

    fun updateAppointmentStatus(appointmentId: String, status: com.medconect.data.model.AppointmentStatus) {
        viewModelScope.launch {
            repository.updateAppointmentStatus(appointmentId, status)
        }
    }
}
