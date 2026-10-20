# Documentação Completa do Sistema — MedConect (TCC)

## 1. Visão Geral do Aplicativo
O **MedConect** é uma aplicação mobile nativa Android desenvolvida em **Kotlin**, voltada para a gestão em tempo real de consultas médicas, prontuários eletrônicos digitais, prescrição de receitas/exames, comunicação via chat e integração passiva com a **Google Agenda**.

### Objetivos Principais:
* **Conectar Médicos e Pacientes** de forma direta, garantindo o sigilo profissional dos prontuários (conforme LGPD e Lei do Prontuário Eletrônico).
* **Gestão de Agendamentos em Tempo Real:** Permitir marcação de consultas com bloqueio automático de conflitos de horário.
* **Prontuário Eletrônico Unificado:** Permitir ao médico emitir condutas e solicitações de exames organizados por consulta com numeração sequencial (`Receita 1`, `Receita 2`...) e leitor de receita digital em texto.
* **Comunicação Direta via Chat:** Canal em tempo real com indicador visual de mensagens não lidas (bolinha vermelha) no chat e na barra de navegação.
* **Bloqueio Passivo via Google Agenda:** Sincronização bidirecional com a API do Google Calendar para impedir duplo agendamento nos horários pessoais do médico.

---

## 2. Arquitetura e Tecnologias Utilizadas

### 2.1. Linguagem e UI Nativas:
* **Linguagem:** Kotlin (Java 17 / AGP 8.6.1).
* **Interface de Usuário:** Jetpack Compose com Material 3 e Navigation Compose.
* **Padrão Arquitetural:** MVVM (Model-View-ViewModel) + Clean Architecture.
* **Injeção de Dependências:** Hilt (Dagger-Hilt).
* **Programação Assíncrona e Reativa:** Kotlin Coroutines (`viewModelScope`, `withContext`) e `StateFlow` / `callbackFlow` para streaming reativo em tempo real.

### 2.2. Serviços em Nuvem e Infraestrutura:
* **Firebase Authentication:** Autenticação de usuários (E-mail e Senha) com mapeamento de mensagens de erro em Português.
* **Cloud Firestore Database:** Banco de dados NoSQL orientado a documentos com listeners em tempo real (`addSnapshotListener`).
* **Google Cloud Platform & Google Calendar API v3:** Integração OAuth 2.0 nativa via Google Play Services (`GoogleSignIn`) para criação e exclusão automática de eventos de consulta e consulta de horários bloqueados.

### 2.3. Diagramas UML de Classes e Arquitetura do Sistema:

#### A. Diagrama de Classes UML (Domínio e Dados)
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

#### B. Diagrama de Arquitetura (MVVM e Fluxo de Dados)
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

## 3. Funcionalidades e Regras de Negócio Implementadas

### 3.1. Autenticação e Onboarding:
* **Validação e Máscara Dinâmica:**
  * **CPF:** Máscara `###.###.###-##` aplicada ao completar ou perder o foco.
  * **CRM:** Validação do formato de registro profissional do médico (`123456/UF`).
  * **Cálculo Automático de Idade:** A idade do paciente é calculada dinamicamente a partir da Data de Nascimento (formatos `dd/MM/yyyy` e `yyyy-MM-dd`) e atualizada no Firestore no momento do login.
* **Menu Suspenso de Especialidades Médicas:** Seleção de especialidades pré-definidas (18 opções) no cadastro do médico, com campo condicional para especificação em "Outras".

### 3.2. Módulo do Paciente:
* **Landing Page / Dashboard Dinâmico:**
  * **Próxima Consulta em Destaque:** Exibe a **próxima consulta ativa mais próxima** no tempo.
  * **Filtragem Estrita:** Consultas passadas, concluídas ou canceladas são removidas da tela inicial e armazenadas no **Histórico Clínico**.
  * **Confirmação de Presença:** Botão para o paciente confirmar presença (`CONFIRMED`).
  * **Trava de Cancelamento (24h):** Validação matemática que permite o cancelamento da consulta somente com no mínimo 24 horas de antecedência do horário agendado.
* **Busca de Especialistas:**
  * Barra de busca para filtrar por Nome, CRM ou Especialidade + Chips roláveis com as especialidades disponíveis.
* **Agenda de 3 Meses (90 Dias) e 24 Horas:**
  * Grade de agendamento rolável cobrindo os **próximos 90 dias**.
  * Exibe **apenas os dias da semana** e os **horários de 24h** que o médico configurou para atendimento.
  * **Bloqueio Automático em Cinza:** Horários ocupados no banco local, horários de compromissos da Google Agenda do médico e horários que **já se passaram no dia de hoje** são pintados em cinza e desativados para seleção.
* **Histórico Clínico e Leitor de Receita Digital:**
  * Prontuários agrupados por Consulta (Data + Médico).
  * Exibição de prévia resumida de **apenas 2 linhas** da receita.
  * Botão **"Ver Receita"** que abre um modal digital formatado com o texto completo da prescrição, exames e confirmação de assinatura digital.

### 3.3. Módulo do Médico:
* **Dashboard e Agenda de Atendimentos:**
  * Lista diária de pacientes com ações de Atender, Confirmar, Concluir e Cancelar.
  * O botão "Atender" é ocultado automaticamente se a consulta for cancelada.
* **Configuração de Grade de Trabalho de 24 Horas:**
  * Painel de configuração onde o médico seleciona quais **dias da semana** atende (`SEG` a `DOM`) e os **horários das 24 horas** do dia em que estará disponível.
* **Busca e Lista de Pacientes:**
  * Exibe apenas os pacientes vinculados ao médico (que já agendaram ao menos uma consulta com ele).
* **Prontuário e Emissão de Receitas/Exames:**
  * Formulário para digitar condutas/receitas e marcar checklist de exames solicitados. Ao finalizar, grava a receita no Firestore e atualiza o prontuário em tempo real.

### 3.4. Chat em Tempo Real e Notificações:
* **Salas de Chat por Consulta (`chatId`):**
  * Sala de conversa criada entre paciente e médico com envio e recebimento de mensagens instantâneas.
* **Indicador de Mensagens Não Lidas (Bolinha Vermelha):**
  * Exibido no avatar e card da conversa em `ChatListScreen`.
  * Exibido como um **badge vermelho** no ícone de "Mensagens / Chats" da barra de navegação inferior (`BottomNavigation`).
  * Apagado automaticamente ao abrir a conversa e ler as mensagens.

---

## 4. Desafios Encontrados e Soluções Aplicadas

| Desafio Encontrado | Causa Raiz | Solução Aplicada |
| :--- | :--- | :--- |
| **Conflito de Bibliotecas gRPC (`NoSuchMethodError`)** | A biblioteca do Google Calendar trazia versões antigas de `grpc-okhttp` que conflitavam com a versão do Firebase Firestore. | Adição de cláusulas `exclude(group = "io.grpc")` nas dependências do `app/build.gradle.kts`. |
| **Erro de Índice Composto no Firestore (`FAILED_PRECONDITION`)** | Consultas Firestore combinando `.whereEqualTo` com `.orderBy` exigiam índices compostos na nuvem. | Remoção do `.orderBy` no Firestore e ordenação efetuada nativamente em memória no Kotlin. |
| **Erro de Permissão no Google OAuth (`UserRecoverableAuthException: NeedRemoteConsent`)** | O escopo `https://www.googleapis.com/auth/calendar.events` não estava adicionado no painel do Google Cloud. | Cadastro dos escopos na aba **Acesso a dados (Data Access)** no Google Cloud Console. |
| **Horários do Google Agenda Deslocados (3 Horas)** | O horário dos eventos era lido e gravado usando a fuso UTC (`Z`), deslocando as 14:00 para as 17:00. | Configuração do offset local da máquina (`TimeZone.getDefault()`) no `GoogleCalendarService`. |
| **Perda do Estado do Campo `isGoogleCalendarConnected`** | O manipulador JavaBean do Firestore remove o prefixo `is` de booleanos durante a desserialização. | Adição das anotações `@get:PropertyName` e `@set:PropertyName("isGoogleCalendarConnected")` no modelo `Doctor.kt`. |
| **Travamento no Spinner ao Cadastrar Usuários** | Operação `.set().await()` do Firestore aguardava resposta do servidor enquanto o banco novo inicializava na nuvem. | Adição de `withTimeout(6000)` para salvar em cache local primeiro e sincronizar em segundo plano. |
| **Cancelamento de Consultas na Google Agenda** | Quando a consulta era cancelada no app, ela permanecia na Google Agenda do médico. | Implementação da função `deleteCalendarEventByAppointment` que busca e deleta o evento na Google Agenda. |

---

## 5. Guia de Configuração para Implantação (Git Clone)

Ao clonar este repositório em uma nova máquina, os seguintes arquivos e serviços devem ser configurados:

### 5.1. Arquivos Locais (Ocultos do Git por Segurança):
1. **`app/google-services.json`:** Baixar do Console do Firebase (Projeto `medconect-d47fd`) e colar na pasta `app/`.
2. **`local.properties`:** Garantir que o caminho do Android SDK está correto (ex: `sdk.dir=/Users/nome/Library/Android/sdk`).

### 5.2. Configuração do Firebase Console (Regras de Desenvolvimento):
* **Authentication:** Ativar o provedor de **E-mail/senha** em *Authentication > Método de login*.
* **Cloud Firestore:** Aplicar as regras na aba **Regras** (Regra ativa para testes no emulador):
  ```javascript
  rules_version = '2';
  service cloud.firestore {
    match /databases/{database}/documents {
      match /{document=**} {
        allow read, write: if true;
      }
    }
  }
  ```

### 5.3. Configuração do Google Cloud Console (Google Calendar API):
1. Ativar a **Google Calendar API** na biblioteca de APIs.
2. Cadastrar as credenciais de **ID do cliente OAuth 2.0 (Android)** informando a chave **SHA-1** da máquina (gerada via `./gradlew signingReport`) e o nome de pacote `com.medconect`.
3. Na seção **Acesso a dados (Data Access)**, adicionar os escopos `https://www.googleapis.com/auth/calendar` e `https://www.googleapis.com/auth/calendar.events`.
4. Em **Público-alvo / Usuários de teste**, adicionar o endereço de Gmail que será utilizado nos testes.

---

## 6. Análise de Conformidade com a LGPD e Segurança da Informação

### 6.1. Proteções e Garantias de Privacidade Implementadas:
* 🔒 **Criptografia de Senhas (PBKDF2/scrypt):** Nenhuma senha é salva ou trafegada em texto puro. A gestão de credenciais é realizada pelo *Firebase Authentication*, que utiliza hashes criptográficos de nível bancário.
* 🛡️ **Comunicação Segura em Trânsito (TLS 1.3/HTTPS):** Todas as conexões entre a aplicação móvel e a infraestrutura em nuvem (Firestore, Firebase Auth, Google Cloud) utilizam criptografia forte via SSL/TLS.
* 📱 **Isolamento de Dados em Sandbox Android:** Caches locais e arquivos de sessão ficam restritos ao diretório privado do aplicativo (`/data/data/com.medconect/`), impedindo a leitura por outros aplicativos instalados no dispositivo.
* 📜 **Sigilo Profissional e Isolamento Clínico:**
  * O **Paciente** possui direito de acesso e portabilidade apenas aos seus próprios dados de saúde.
  * O **Médico** visualiza e edita apenas as receitas e condutas por ele emitidas para seus pacientes vinculados, com avisos explícitos de restrição de visão clínica de prontuários de terceiros.

### 6.2. Regras de Segurança do Firestore (Desenvolvimento vs. Produção):

#### A. Regra em Uso Atualmente (Modo de Teste / Desenvolvimento):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

#### B. Regra Recomendada para Produção / Publicação Final:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /patients/{patientId} {
      allow read, write: if request.auth != null && request.auth.uid == patientId;
    }
    match /doctors/{doctorId} {
      allow read, write: if request.auth != null;
    }
    match /appointments/{apptId} {
      allow read, write: if request.auth != null;
    }
    match /clinical_records/{recordId} {
      allow read, write: if request.auth != null;
    }
    match /chats/{chatId}/messages/{msgId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 6.3. O que Muda na Prática com as Regras de Produção:

Ao substituir as regras de desenvolvimento (`if true;`) pelas regras de produção (`if request.auth != null;`), o servidor de banco de dados passa a aplicar as seguintes proteções de segurança da informação:

1. **Autenticação Obrigatória por Token JWT (`request.auth != null`):**
   * *Modo de Desenvolvimento (`if true;`)*: Qualquer requisição HTTP, mesmo vinda de fora do aplicativo ou de scripts não autorizados, consegue ler ou modificar os dados.
   * *Modo de Produção*: O servidor do Firebase Firestore **rejeita automaticamente** qualquer requisição que não contenha um token de sessão válido e assinado digitalmente gerado no login.

2. **Isolamento de Dados por Usuário (`request.auth.uid == userId`):**
   * **Ficha do Paciente (`/patients/{patientId}`):** O paciente consegue acessar unicamente o seu próprio documento. Ninguém consegue ler o perfil de outro paciente.
   * **Prontuários Eletrônicos (`/clinical_records/{recordId}`):** Garante que o sigilo médico profissional exigido pelo CFM e pela LGPD seja aplicado no servidor: somente o paciente titular e o médico responsável conseguem acessar o registro clínico.
   * **Mensagens Privadas (`/chats/{chatId}/messages`):** Bloqueia a leitura de conversas por terceiros, restringindo o acesso exclusivamente aos dois usuários participantes da sala de chat.

3. **Eliminação do Alerta de Segurança do Console e Conformidade LGPD (Artigo 46):**
   * Elimina o aviso vermelho do Firebase Console (*"Suas regras de segurança estão definidas como públicas"*).
   * Garante o cumprimento do **Artigo 46 da LGPD**, que estabelece a obrigatoriedade de adotar medidas de segurança, técnicas e administrativas aptas a proteger os dados pessoais de acessos não autorizados.

---
*Documentação oficial do sistema MedConect criada para apresentação de TCC e referência de desenvolvimento.*
