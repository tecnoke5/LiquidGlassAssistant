# Liquid Glass Assistant (Android)

iOS-style Liquid Glass Dynamic Notch Assistant powered by Jetpack Compose, AGSL GPU Shaders (60 FPS on mid-range Android), Hardware Background Blur, and Gemini API.

## How to Build the `.apk` (Without Android Studio)
1. Create a new repository on [GitHub](https://github.com).
2. Extract this `.zip` and upload all files/folders (make sure `.github/workflows/build-apk.yml` is included).
3. Go to the **Actions** tab in your GitHub repository.
4. Wait ~3–4 minutes for **Build Android APK** to finish.
5. Open the completed workflow run and download **LiquidGlassAssistant-APK** under **Artifacts**.

## Setup on Your Android Phone
1. Install `app-debug.apk`.
2. Get a free Gemini API Key from [Google AI Studio](https://aistudio.google.com).
3. Open **Liquid Glass Assistant**, paste your API key, and tap **Save API Key**.
4. Tap **Grant Overlay & Mic Permissions** and enable **Display over other apps** + **Microphone**.
5. Tap **Start Notch** — tap the Dynamic Notch bubble anytime to talk to Gemini!
