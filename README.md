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

### 5.2. Configuração do Firebase Console:
* **Authentication:** Ativar o provedor de **E-mail/senha** em *Authentication > Método de login*.
* **Cloud Firestore:** Criar o banco de dados e aplicar as regras de teste na aba **Regras**:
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
*Documentação oficial do sistema MedConect criada para apresentação de TCC e referência de desenvolvimento.*
