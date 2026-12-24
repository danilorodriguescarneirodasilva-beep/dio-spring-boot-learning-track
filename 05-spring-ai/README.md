# DIO Spring Boot - Final Project 05: Spring AI (budgeting)

## Introduction

This final module applies Spring AI in a budgeting API while preserving the same layered architecture used across the track.

The goal is to integrate AI capabilities without bypassing domain and use case boundaries.

## Code Context

The project processes voice commands to create and query financial transactions.

Primary flow:

1. Client uploads an audio file.
2. Audio is transcribed into text.
3. The model selects an application tool/use case.
4. The use case persists or queries transaction data.
5. The final response is converted to audio.

## Project Structure

- `src/main/java/dio/budgeting/domain`
  - Domain model and repository contract.
- `src/main/java/dio/budgeting/application`
  - Use cases used by both REST and AI tool calling.
- `src/main/java/dio/budgeting/infrastructure`
  - HTTP adapters, JPA adapters, and integration glue.

## Module-Specific Topics

### Speech-to-text

- Uses `TranscriptionModel` for audio transcription.
- Model settings are configured in `application.properties`.

### Tool calling

- `ChatClient` registers use-case tools.
- `@Tool` methods expose business capabilities to the model.

### Text-to-speech

- `TextToSpeechModel` produces MP3 output from final text.
- AI endpoint returns generated audio.

## Spring AI Documentation

- Spring AI Reference: https://docs.spring.io/spring-ai/reference/index.html
- ChatModel API: https://docs.spring.io/spring-ai/reference/api/chatmodel.html
- ChatClient API: https://docs.spring.io/spring-ai/reference/api/chatclient.html
- Tools API: https://docs.spring.io/spring-ai/reference/api/tools.html
- Audio Transcriptions API: https://docs.spring.io/spring-ai/reference/api/audio/transcriptions.html
- Audio Speech API: https://docs.spring.io/spring-ai/reference/api/audio/speech.html

## Shared Architecture References

Common architecture concepts are documented in the root README:

- [DDD layers](../README.md#ddd-layered-architecture)
- [Class vs record](../README.md#java-class-vs-java-record-in-domain-modeling)
- [Strong typed identifiers](../README.md#strong-typed-identifiers)
- [Repository pattern](../README.md#repository-pattern)
- [Use cases and Clean Architecture](../README.md#use-cases-and-clean-architecture)
- [Docker Compose support](../README.md#docker-compose-support-in-development)

## How to Run

Set your OpenAI API key:

```bash
export OPENAI_API_KEY="your_api_key_here"
```

Run the application and tests:

```bash
./gradlew bootRun
./gradlew test
```

## Notes

- Educational final project focused on AI plus architectural discipline.
- External provider integration tests may require active credentials.

## Minha entrega (Desafio de Projeto)

### O que o projeto faz

Este projeto é uma API de orçamento que entende a intenção de comandos de voz e registra ou consulta movimentações financeiras. Quando o cliente envia um áudio para `POST /transactions/ai`, o fluxo é:

1. `TranscriptionModel` — áudio → texto
2. `ChatClient` + `@Tool` — a IA escolhe o caso de uso
3. `PersistTransactionUseCase` / `TransactionRepository` — salvar ou consultar
4. `TextToSpeechModel` — texto → MP3

### Como executar

Requisitos:
- Java 25
- Docker (o `compose.yml` sobe o MySQL)
- Chave da API da OpenAI

No PowerShell, dentro da pasta `05-spring-ai`:

```powershell
docker compose up -d
$env:OPENAI_API_KEY = "sua_chave_aqui"
.\gradlew.bat bootRun
```

Para rodar os testes: `.\gradlew.bat test`

> **Observação:** o fluxo completo de voz (áudio → texto → IA → áudio) precisa de `OPENAI_API_KEY`. A chave fica só na variável de ambiente e não é commitada. Os testes unitários da melhoria rodam sem chave, sem banco e sem internet.

### Melhoria implementada

Escolhi implementar validações antes de salvar uma transação, em `PersistTransactionUseCase.execute()`. A razão de colocar a regra nesse ponto é que ele é uma porta de entrada única: tanto o `POST /transactions` quanto o `@Tool("persist-transaction")` passam por ali antes do `save`, então a IA não consegue burlar as regras da aplicação. As validações são: descrição não nula e não vazia, e valor (`amount`, em centavos) maior que zero. Quando algo é inválido, lanço `IllegalArgumentException` e o `save` não é chamado. Comprovei isso com 4 testes unitários (valor zero, descrição vazia, descrição nula e caso válido).

### Tecnologias

- Java 25
- Spring Boot 4.0.5
- Spring AI 2.0.0-M4 (`spring-ai-starter-model-openai`: `ChatClient`, Tool Calling, `TranscriptionModel`, `TextToSpeechModel`)
- Spring Web + Spring Data JPA + MySQL
- Gradle (wrapper 9.4.1)
- JUnit 5 + Mockito (testes unitários)

### Como testar

Execute o teste unitário da melhoria (não precisa de chave de API, banco ou internet):

```powershell
.\gradlew.bat test --tests "dio.budgeting.application.PersistTransactionUseCaseTest"
```

Os 4 testes verificam:

- valor igual a zero → lança `IllegalArgumentException` e não salva;
- descrição vazia ou com apenas espaços → lança `IllegalArgumentException` e não salva;
- descrição nula → lança `IllegalArgumentException` e não salva;
- dados válidos → salva a transação normalmente.

> Os testes de integração (`*IT.java`) e o `BudgetingApplicationTests` exigem `OPENAI_API_KEY` e/ou MySQL, por isso não foram executados neste ambiente sem credenciais.

### O que aprendi

- Antes eu tinha dificuldade em separar regra de negócio de tecnologia; agora entendi que o `domain` define os dados e as regras, o `application` executa os casos de uso e a `infrastructure` conecta a aplicação ao mundo externo (HTTP, banco e IA).
- Aprendi que a IA não deve acessar o banco direto nem furar as regras da aplicação — ela só escolhe qual `@Tool` chamar, e quem valida e salva é o `PersistTransactionUseCase`. Isso evita salvar transações inválidas e garante a mesma regra para o REST e para o comando de voz.
- Entendi que um `mock` é um dublê do repositório, e isso me permitiu testar a validação do caso de uso sem precisar de MySQL, chave da OpenAI nem internet.

