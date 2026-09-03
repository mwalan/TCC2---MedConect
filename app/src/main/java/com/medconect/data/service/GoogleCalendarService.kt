package com.medconect.data.service

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.CalendarScopes
import com.google.api.services.calendar.model.Event
import com.google.api.services.calendar.model.EventDateTime
import com.medconect.data.model.Appointment
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleCalendarService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scopes = Collections.singletonList(CalendarScopes.CALENDAR_EVENTS)

    fun getSignInIntent() = GoogleSignIn.getClient(
        context,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(CalendarScopes.CALENDAR_EVENTS))
            .build()
    ).signInIntent

    suspend fun createCalendarEvent(accountEmail: String, appointment: Appointment) = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAccountCredential.usingOAuth2(context, scopes)
            credential.selectedAccountName = accountEmail

            val service = Calendar.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance(), credential)
                .setApplicationName("MedConect")
                .build()

            val event = Event()
                .setSummary("MedConect: Consulta com ${appointment.patientName}")
                .setDescription("Agendamento realizado via aplicativo MedConect.")

            // Formato simplificado para o exemplo (precisaria tratar timezone real)
            val startDateTime = com.google.api.client.util.DateTime("${appointment.date}T${appointment.time}:00Z")
            val endDateTime = com.google.api.client.util.DateTime("${appointment.date}T${appointment.time}:30Z") // 30 min de duração

            event.start = EventDateTime().setDateTime(startDateTime)
            event.end = EventDateTime().setDateTime(endDateTime)

            service.events().insert("primary", event).execute()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
