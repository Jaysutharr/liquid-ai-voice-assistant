# Liquid AI

An Android voice assistant built with Kotlin and Jetpack Compose. Ask by voice or text and get answers powered by Groq.

## Features
- Voice and text chat
- Spoken replies, with adjustable speed and pitch
- English, Hindi and Gujarati support
- Searchable voice list
- Chat history with search, rename and delete

## Requirements
- Android 7.0 or later
- A Groq API key from https://console.groq.com
- Internet connection
- A speech recognition and text-to-speech service on the phone
- Hindi or Gujarati voice data, if you use those languages

## Install
1. Open the **Actions** tab of this repository.
2. Open the latest successful **Build APK** run.
3. Download **liquid-ai-apk** under Artifacts and unzip it.
4. Install the APK on your phone.

Each build is signed with a new temporary key, so uninstall the previous test build first. This erases its chat history and settings.

## Setup
1. Open the app and go to **Settings**.
2. Paste your key into **Groq API Key**.
3. Pick a voice with **Change Voice**.

## Build locally
Open the project in Android Studio, let Gradle sync, and run the `app` module. If signing fails, create `debug.keystore` in the project root:

```bash
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -validity 10000 -dname "CN=Android Debug"
```

## Privacy
Questions and recent chat messages are sent to Groq. Your phone's speech services may process audio online. The API key and chat history are stored on the device, and may be included in Android backups.

Never commit API keys or keystores.
