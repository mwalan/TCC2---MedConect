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
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale
import java.util.TimeZone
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
            .requestScopes(Scope(CalendarScopes.CALENDAR_EVENTS), Scope(CalendarScopes.CALENDAR))
            .build()
    ).signInIntent

    private fun formatToIsoDate(dateStr: String): String {
        return try {
            if (dateStr.contains("/")) {
                val parts = dateStr.split("/")
                if (parts.size == 3) {
                    "${parts[2]}-${parts[1].padStart(2, '0')}-${parts[0].padStart(2, '0')}"
                } else if (parts.size == 2) {
                    val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                    "$year-${parts[1].padStart(2, '0')}-${parts[0].padStart(2, '0')}"
                } else dateStr
            } else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }

    private fun getLocalTimezoneOffset(): String {
        val sdf = SimpleDateFormat("Z", Locale.getDefault())
        val tz = sdf.format(Date())
        return if (tz.length == 5) "${tz.substring(0, 3)}:${tz.substring(3)}" else "Z"
    }

    suspend fun createCalendarEvent(accountEmail: String, appointment: Appointment): Boolean = withContext(Dispatchers.IO) {
        if (accountEmail.isBlank()) return@withContext false
        try {
            val googleAccount = GoogleSignIn.getLastSignedInAccount(context)
            val credential = GoogleAccountCredential.usingOAuth2(context, scopes)
            if (googleAccount?.account != null) {
                credential.selectedAccount = googleAccount.account
            } else {
                credential.selectedAccountName = accountEmail
            }

            val service = Calendar.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance(), credential)
                .setApplicationName("MedConect")
                .build()

            val isoDate = formatToIsoDate(appointment.date)
            val tzOffset = getLocalTimezoneOffset()
            val startDateTime = com.google.api.client.util.DateTime("${isoDate}T${appointment.time}:00$tzOffset")
            val endDateTime = com.google.api.client.util.DateTime("${isoDate}T${appointment.time}:30$tzOffset")

            val event = Event()
                .setSummary("MedConect: Consulta com ${appointment.patientName}")
                .setDescription("Consulta agendada via aplicativo MedConect.")
                .setStart(EventDateTime().setDateTime(startDateTime))
                .setEnd(EventDateTime().setDateTime(endDateTime))

            service.events().insert("primary", event).execute()
            android.util.Log.i("GoogleCalendarService", "Evento de consulta criado com sucesso na Google Agenda!")
            true
        } catch (e: Exception) {
            android.util.Log.e("GoogleCalendarService", "Erro ao criar evento na Google Agenda: ${e.message}", e)
            false
        }
    }

    suspend fun deleteCalendarEventByAppointment(accountEmail: String, appointment: Appointment): Boolean = withContext(Dispatchers.IO) {
        if (accountEmail.isBlank()) return@withContext false
        try {
            val googleAccount = GoogleSignIn.getLastSignedInAccount(context)
            val credential = GoogleAccountCredential.usingOAuth2(context, scopes)
            if (googleAccount?.account != null) {
                credential.selectedAccount = googleAccount.account
            } else {
                credential.selectedAccountName = accountEmail
            }

            val service = Calendar.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance(), credential)
                .setApplicationName("MedConect")
                .build()

            val isoDate = formatToIsoDate(appointment.date)
            val tzOffset = getLocalTimezoneOffset()
            val timeMin = com.google.api.client.util.DateTime("${isoDate}T00:00:00$tzOffset")
            val timeMax = com.google.api.client.util.DateTime("${isoDate}T23:59:59$tzOffset")

            val events = service.events().list("primary")
                .setTimeMin(timeMin)
                .setTimeMax(timeMax)
                .setSingleEvents(true)
                .execute()

            val items = events.items ?: emptyList()
            var deletedAny = false

            for (event in items) {
                val summary = event.summary ?: ""
                if (summary.contains(appointment.patientName, ignoreCase = true) || summary.contains("MedConect", ignoreCase = true)) {
                    service.events().delete("primary", event.id).execute()
                    android.util.Log.i("GoogleCalendarService", "Evento ${event.id} removido da Google Agenda por cancelamento!")
                    deletedAny = true
                }
            }
            deletedAny
        } catch (e: Exception) {
            android.util.Log.e("GoogleCalendarService", "Erro ao deletar evento da Google Agenda: ${e.message}", e)
            false
        }
    }

    suspend fun getCalendarBlockedTimes(accountEmail: String, dateStr: String): List<String> = withContext(Dispatchers.IO) {
        if (accountEmail.isBlank()) return@withContext emptyList()
        try {
            val googleAccount = GoogleSignIn.getLastSignedInAccount(context)
            val credential = GoogleAccountCredential.usingOAuth2(context, scopes)
            if (googleAccount?.account != null) {
                credential.selectedAccount = googleAccount.account
            } else {
                credential.selectedAccountName = accountEmail
            }

            val service = Calendar.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance(), credential)
                .setApplicationName("MedConect")
                .build()

            val isoDate = formatToIsoDate(dateStr)
            val tzOffset = getLocalTimezoneOffset()
            val timeMin = com.google.api.client.util.DateTime("${isoDate}T00:00:00$tzOffset")
            val timeMax = com.google.api.client.util.DateTime("${isoDate}T23:59:59$tzOffset")

            val events = service.events().list("primary")
                .setTimeMin(timeMin)
                .setTimeMax(timeMax)
                .setSingleEvents(true)
                .setOrderBy("startTime")
                .execute()

            val blockedTimes = mutableListOf<String>()
            val items = events.items ?: emptyList()
            val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())
            sdfTime.timeZone = TimeZone.getDefault() // Fuso horário local exato do dispositivo

            for (event in items) {
                val start = event.start?.dateTime ?: event.start?.date ?: continue
                val dateObj = Date(start.value)
                val timeFormatted = sdfTime.format(dateObj)
                blockedTimes.add(timeFormatted)
            }
            android.util.Log.i("GoogleCalendarService", "Eventos encontrados na Google Agenda para $dateStr: $blockedTimes")
            blockedTimes
        } catch (e: Exception) {
            android.util.Log.e("GoogleCalendarService", "Erro ao ler eventos da Google Agenda: ${e.message}", e)
            emptyList()
        }
    }
}
