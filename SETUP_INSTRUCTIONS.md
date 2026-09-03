# Instruções de Configuração e Execução — MedConect

Este documento orienta sobre quais arquivos de configuração privados precisam ser adicionados manualmente ao clonar este repositório em uma nova máquina.

---

## 1. Arquivos de Configuração Necessários (Ocultos no Git)

Como os arquivos de credenciais foram adicionados ao `.gitignore` por razões de segurança, siga os passos abaixo após realizar o `git clone`:

### 1.1. Arquivo do Firebase (`app/google-services.json`)
1. Acesse o [Console do Firebase](https://console.firebase.google.com/).
2. Entre no projeto **medconect-d47fd** (ou no seu projeto correspondente).
3. Vá em **Configurações do Projeto** (ícone de engrenagem no topo) > **Geral**.
4. Procure pelo app Android com o pacote `com.medconect`.
5. Faça o download do arquivo **`google-services.json`**.
6. Cole o arquivo baixado na pasta **`app/`** do projeto (caminho: `MedConect/app/google-services.json`).

### 1.2. Arquivo Local do SDK (`local.properties`)
O Android Studio geralmente cria este arquivo automaticamente ao abrir o projeto. Caso contrário, crie um arquivo chamado `local.properties` na **raiz do projeto** com o caminho para o seu Android SDK:

```properties
sdk.dir=/SeuCaminhoDeUsuario/Library/Android/sdk
```

---

## 2. Configurações Exigidas nos Serviços de Nuvem

### 2.1. Firebase Console
Para que o login e cadastro de usuários funcionem sem erros na nova máquina:
* **Authentication:** Vá em *Authentication* > *Sign-in method* e certifique-se de que o provedor **E-mail/senha** está **Ativado (Enabled)**.
* **Firestore Database:** Certifique-se de que o banco *Firestore* foi criado e está em Modo de Teste ou com regras de leitura/escrita ativas.

### 2.2. Google Cloud Console (Google Calendar API)
Para permitir a vinculação da agenda pessoal do médico:
1. Vá no [Google Cloud Console](https://console.cloud.google.com/).
2. Ative a **Google Calendar API**.
3. Crie credenciais de **ID do cliente OAuth 2.0** para Android e adicione a chave **SHA-1** da nova máquina/ambiente.

---

## 3. Passo a Passo para Executar o Projeto

1. Abra o **Android Studio**.
2. Clique em **Open** e selecione a pasta do projeto clonado.
3. Cole o arquivo `google-services.json` dentro da pasta `app/`.
4. Aguarde o **Gradle Sync** terminar (se solicitado, clique em *Sync Project with Gradle Files*).
5. Abra ou crie um emulador no **Device Manager** (recomendado: Pixel 8 com API 34 ou 35).
6. No menu superior, garanta que está selecionado o módulo **`MedConect.app.main`** e o seu emulador local.
7. Clique no botão de **Play (Triângulo Verde)** ou pressione `Control + R` (Mac).

---
*Documento gerado automaticamente para auxílio de implantação do projeto MedConect.*
