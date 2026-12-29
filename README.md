# Forex Lab 2 — Android

Aplicação Android nativa construída com Kotlin e Jetpack Compose.

## Estado atual
- Base Android nativa.
- Dashboard inicial em modo de demonstração.
- Navegação inicial.
- Workflow GitHub Actions para compilar APK e executar testes.

**Importante:** os valores apresentados são dados demonstrativos. Ainda não existem cotações reais, execução de operações, backtesting ou análise por IA.

## Compilação local
Requisitos: JDK 17, Android SDK (API 35), Gradle 8.9.

```bash
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

## GitHub Actions
Enviar o conteúdo deste projeto para a branch `main`. O workflow `.github/workflows/android.yml` compila e publica o APK como artefacto em cada push/execução manual.

## Identificadores
- Application ID: `com.forexlab.app`
- Versão inicial: `0.1.0`
- Min SDK: 23
- Target SDK: 35
