# Diagrama UML de Classe e Arquitetura do Sistema — MedConect

Este documento apresenta o **Diagrama de Classes UML** e a **Arquitetura de Componentes** do aplicativo **MedConect**, modelados no padrão de Clean Architecture, MVVM e Jetpack Compose.

---

## 1. Diagrama de Classes UML (Camada de Domínio e Dados)

```mermaid
classDiagram
    direction TB

    class Doctor {
        +String id
        +String name
        +String email
        +String crm
        +String mainSpecialty
        +List~String~ secondarySpecialties
        +String education
        +String photoUrl
        +Boolean isGoogleCalendarConnected
        +String googleCalendarEmail
        +List~String~ availableDays
        +List~String~ availableHours
        +Double rating
    }

    class Patient {
        +String id
        +String name
        +String email
        +String cpf
        +String birthDate
        +Int age
        +Int height
        +Double weight
        +String photoUrl
    }

    class AppointmentStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        COMPLETED
        CANCELLED
    }

    class Appointment {
        +String id
        +String patientId
        +String patientName
        +String doctorId
        +String doctorName
        +String doctorSpecialty
        +String date
        +String time
        +AppointmentStatus status
        +Boolean googleCalendarSynced
        +String cancelledBy
        +String cancellationReason
    }

    class ClinicalRecord {
        +String id
        +String patientId
        +String doctorId
        +String doctorName
        +String doctorSpecialty
        +String date
        +String prescriptionText
        +List~String~ examsOrdered
    }

    class Message {
        +String id
        +String senderId
        +String recipientId
        +String senderType
        +String text
        +Long timestamp
        +Boolean read
    }

    class ChatConnection {
        +String patientId
        +String patientName
        +String doctorId
        +String doctorName
        +String lastMessageText
        +String lastMessageTime
        +Boolean hasUnread
    }

    Appointment "1" --> "1" AppointmentStatus
    Patient "1" -- "0..*" Appointment : realiza
    Doctor "1" -- "0..*" Appointment : atende
    Patient "1" -- "0..*" ClinicalRecord : possui
    Doctor "1" -- "0..*" ClinicalRecord : emite
    Patient "1" -- "0..*" Message : troca
    Doctor "1" -- "0..*" Message : troca
```

---

## 2. Diagrama de Arquitetura (MVVM e Fluxo de Dados)

```mermaid
graph TD
    subgraph UI_Layer [Camada de Apresentação - Jetpack Compose]
        NavGraph[NavGraph Navigation Controller]
        PatientDash[PatientDashboardScreen]
        DoctorDash[DoctorDashboardScreen]
        DoctorProfile[DoctorProfileScreen]
        PrescriptionForm[PrescriptionFormScreen]
        ChatRoom[ChatRoomScreen]
    end

    subgraph ViewModel_Layer [Camada ViewModel - StateFlow]
        AuthVM[AuthViewModel]
        PatientVM[PatientViewModel]
        DoctorVM[DoctorViewModel]
        ChatVM[ChatViewModel]
    end

    subgraph Repository_Layer [Camada de Repositórios & Serviços]
        AuthRepo[AuthRepository]
        FirestoreRepo[FirestoreRepository]
        CalendarService[GoogleCalendarService]
    end

    subgraph Cloud_Layer [Serviços em Nuvem - Firebase & Google Cloud]
        FirebaseAuth[(Firebase Authentication)]
        CloudFirestore[(Cloud Firestore Database)]
        GoogleCalendarAPI[(Google Calendar API v3)]
    end

    NavGraph --> PatientDash
    NavGraph --> DoctorDash
    NavGraph --> DoctorProfile
    NavGraph --> PrescriptionForm
    NavGraph --> ChatRoom

    PatientDash --> PatientVM
    DoctorDash --> DoctorVM
    DoctorProfile --> PatientVM
    PrescriptionForm --> PatientVM
    ChatRoom --> ChatVM

    AuthVM --> AuthRepo
    PatientVM --> FirestoreRepo
    PatientVM --> CalendarService
    DoctorVM --> FirestoreRepo
    DoctorVM --> CalendarService
    ChatVM --> FirestoreRepo

    AuthRepo --> FirebaseAuth
    AuthRepo --> CloudFirestore
    FirestoreRepo --> CloudFirestore
    CalendarService --> GoogleCalendarAPI
```

---

## 3. Relação de Métodos Principais das Classes do Repositório

### 3.1. `FirestoreRepository`
* **`getDoctorsFlow(): Flow<List<Doctor>>`**: Streaming reativo dos médicos cadastrados na nuvem.
* **`getPatientAppointments(patientId): Flow<List<Appointment>>`**: Streaming das consultas do paciente.
* **`getDoctorAppointments(doctorId): Flow<List<Appointment>>`**: Streaming da agenda do médico.
* **`bookAppointment(appointment): Boolean`**: Gravação do novo agendamento.
* **`updateAppointmentStatus(id, status): Boolean`**: Atualização do estado da consulta (`CONFIRMED`, `COMPLETED`, `CANCELLED`).
* **`saveClinicalRecord(record): Boolean`**: Gravação da receita/exames emitidos no prontuário.
* **`getPatientHistoryFlow(patientId): Flow<List<ClinicalRecord>>`**: Streaming dos prontuários do paciente.
* **`sendMessage(chatId, message)` & `markMessagesAsRead(chatId, userId)`**: Gestão do chat em tempo real e bolinha vermelha.
* **`updateDoctorSchedule(doctorId, days, hours)`**: Gravação da grade de atendimento de 24h e dias da semana.

### 3.2. `GoogleCalendarService`
* **`getSignInIntent(): Intent`**: Gera a Intent de autenticação OAuth 2.0 nativa.
* **`createCalendarEvent(accountEmail, appointment): Boolean`**: Insere a consulta agendada na Google Agenda do médico.
* **`deleteCalendarEventByAppointment(accountEmail, appointment): Boolean`**: Remove a consulta cancelada da Google Agenda do médico.
* **`getCalendarBlockedTimes(accountEmail, dateStr): List<String>`**: Consulta compromissos pessoais e bloqueia horários em cinza na grade.

---
*Diagrama UML oficial gerado para o TCC do sistema MedConect.*
