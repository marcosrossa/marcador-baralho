# Regras do Projeto — Marcador de Baralho

## Fluxo com GitHub (Commit & Push)
- Após realizar alterações relevantes ou novas funcionalidades neste projeto, **sempre informe o usuário ao final e pergunte se ele deseja fazer `commit` e `push`** para o repositório remoto (`origin/main` em `https://github.com/marcosrossa/marcador-baralho.git`).
- Nunca execute `git push` automaticamente sem a confirmação do usuário.

## Ambiente de Build Android (Windows)
- Antes de rodar comandos Gradle, configure:
  - `JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` (OpenJDK 25.0.2)
  - `ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"`
- Para testar e compilar o APK instalável: `.\gradlew.bat testDebugUnitTest assembleDebug --offline --no-daemon`.
- O APK gerado fica em `app\build\outputs\apk\debug\app-debug.apk`.
