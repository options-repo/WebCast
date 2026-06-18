# WebCast Open Source Android Workspace

Welcome to the open-source repository for WebCast, developer workspaces, and multi-project Android applications. 

## 👨‍💻 Developer Metadata
- **Lead Developer & Architect**: Himali Bhusal
- **License**: Apache License 2.0 (see [LICENSE](LICENSE) for details)

---

## 📁 Repository Layout

This is a monorepo structure designed to host multiple native Android application projects under the `Android/` subfolder:

```text
WebCast/ (Repository Root)
├── .gitignore            # Version control exclusions
├── LICENSE               # Full text of the Apache License 2.0
├── README.md             # This description and guide file
└── Android/              # Parent folder containing Android applications
    └── WebCast/          # Native Java Chromecast streaming application
        ├── app/          # Main application module
        ├── gradle/       # Standalone Gradle wrapper dependencies
        ├── build.gradle  # Build setup
        └── settings.gradle
```

---

## 📺 WebCast Android App Features

The **WebCast** subproject is a native Android application written in Java that allows users to stream custom network-provided video payloads directly to local Google Chromecast instances.

- **Google Play Services Cast SDK (v21.4.0+)**: Automatically detects and establishes receiver sessions with active smart TVs and streaming sticks.
- **AndroidX MediaRouter Integration (v1.7.0+)**: Built-in visual cast routing dialog controls using the native `MediaRouteButton` widget.
- **Asynchronous Initialization**: Uses standard thread pools to spin up Google Play services out of the main thread, keeping startup times responsive.
- **Smart Formatting Detection**: Supports casting cleartext or secure stream formats (MP4, HLS/M3U8 playlists, MKV files).
- **Fallback Warning Dialogs**: Warns users immediately via Toast notifications if they attempt transmission without being connected to a local Chromecast.

---

## 🛠️ Setup & Compilation Instructions

### Prerequisites
- **JDK 17 or 23** (Ensure `JAVA_HOME` is set to your JDK path).
- **Android SDK Platform 34** and **Build Tools 34.0.0**.

### Quick Build (Command Line)
To compile the WebCast subproject from source and output the debug APK binary:

1. Navigate to the WebCast project folder:
   ```cmd
   cd Android/WebCast
   ```
2. Run the Gradle build:
   ```cmd
   # Windows PowerShell
   $env:JAVA_HOME="C:\Users\himali.bhusal\jdk-23.0.2"   # Set your local JDK path
   $env:PATH="$env:JAVA_HOME\bin;$env:PATH"
   ./gradlew assembleDebug
   
   # Linux/macOS
   ./gradlew assembleDebug
   ```
3. Locate the compiled artifact:
   - File Path: `Android/WebCast/app/build/outputs/apk/debug/app-debug.apk`
