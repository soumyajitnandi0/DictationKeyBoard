# 🎤 DictationKB - Voice Input Android Keyboard

A professional Android Input Method Editor (IME) that transforms voice into text using Groq's Whisper API. Features a beautiful, minimalist interface with press-and-hold recording and intelligent text insertion.

## ✨ Features

### 🎯 **Core Functionality**
- **Voice-to-Text**: Press and hold to record, release to transcribe
- **Custom IME**: Seamless integration with Android's input system
- **Professional UI**: Clean, modern Material Design interface
- **Real-time Feedback**: Visual indicators for recording states

### 🎨 **User Interface**
- **Single Button Design**: Large, prominent microphone button
- **Visual States**: Idle → Recording (pulse animation) → Processing → Complete
- **Symmetrical Layout**: Balanced design with settings and backspace buttons
- **Smooth Animations**: Gentle pulse ring during recording

### ⌨️ **Smart Input Features**
- **Press & Hold Recording**: Start recording on press, stop on release
- **Intelligent Backspace**: 
  - Single tap: Delete one character
  - Long press: Continuous deletion (100ms intervals)
- **Settings Access**: Quick access to keyboard management
- **Status Feedback**: Clear success/error messages

## 🏗️ Architecture

### **Core Components**
```
app/src/main/java/com/example/dictationkb/
├── ime/
│   └── VoiceKeyboardService.kt          # Main IME service
├── audio/
│   └── AudioRecorder.kt                 # Audio recording & processing
├── data/
│   ├── network/
│   │   ├── GroqApi.kt                   # Groq Whisper API interface
│   │   └── RetrofitClient.kt            # HTTP client setup
│   └── repository/
│       └── TranscriptionRepository.kt   # Audio transcription logic
└── MainActivity.kt                       # App launcher & permissions
```

### **Technology Stack**
- **Language**: Kotlin
- **UI Framework**: Android Views (non-Compose)
- **Networking**: Retrofit2 + OkHttp3
- **Audio**: MediaRecorder (M4A format)
- **Coroutines**: Asynchronous operations
- **API**: Groq Whisper Large v3

## 🚀 Setup Instructions

### **Prerequisites**
- Android Studio Arctic Fox or later
- Android SDK 24+ (API level 24)
- Groq API key ([Get one here](https://console.groq.com/))

### **1. Clone the Repository**
```bash
git clone https://github.com/yourusername/DictationKB.git
cd DictationKB
```

### **2. Configure API Key**
Create or update `local.properties` in the project root:
```properties
GROQ_API_KEY=your_groq_api_key_here
```

**Example:**
```properties
GROQ_API_KEY=gsk_XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
```

### **3. Build & Install**
```bash
# Sync Gradle dependencies
./gradlew build

# Install on device/emulator
./gradlew installDebug
```

### **4. Enable the Keyboard**
1. **Open Settings** → **System** → **Languages & input**
2. **Tap "On-screen keyboard"**
3. **Tap "Manage on-screen keyboards"**
4. **Enable "DictationKB"**
5. **Switch input method** using the keyboard switcher in your nav bar

## 📱 Usage

### **Basic Voice Input**
1. **Open any text field** (messages, notes, search, etc.)
2. **Switch to DictationKB** using the input method switcher
3. **Press and hold** the microphone button
4. **Speak clearly** while holding
5. **Release the button** to stop recording
6. **Wait for transcription** (shows "Processing...")
7. **Text appears** at cursor position

### **Advanced Features**
- **Settings Button** (left): Opens keyboard management
- **Backspace Button** (right): 
  - Tap: Delete one character
  - Hold: Continuous deletion
- **Visual Feedback**: 
  - Blue pulse ring during recording
  - Progress spinner during processing
  - Status text for results

## 🔧 Configuration

### **Build Configuration**
The app automatically reads your Groq API key from `local.properties` during build time. This ensures:
- ✅ **Secure storage** (already in .gitignore)
- ✅ **No hardcoded keys** in source code
- ✅ **Easy deployment** across different environments

### **Customization Options**
- **Colors**: Modify `app/src/main/res/values/colors.xml`
- **Layout**: Adjust `app/src/main/res/layout/keyboard_view.xml`
- **Animations**: Customize pulse timing in `VoiceKeyboardService.kt`
- **API Settings**: Change model or endpoint in `GroqApi.kt`

## 📊 API Integration

### **Groq Whisper API**
- **Endpoint**: `https://api.groq.com/openai/v1/audio/transcriptions`
- **Model**: `whisper-large-v3`
- **Format**: M4A audio files
- **Response**: JSON with transcribed text

### **Request Format**
```http
POST /audio/transcriptions
Authorization: Bearer YOUR_API_KEY
Content-Type: multipart/form-data

file: [audio_file.m4a]
model: whisper-large-v3
response_format: json
```

## 🛠️ Development

### **Project Structure**
```
DictationKB/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/dictationkb/
│   │   │   ├── ime/                    # IME service
│   │   │   ├── audio/                  # Audio processing
│   │   │   ├── data/                   # Network & repository
│   │   │   └── MainActivity.kt         # App launcher
│   │   ├── res/
│   │   │   ├── drawable/               # Custom drawables
│   │   │   ├── layout/                 # UI layouts
│   │   │   ├── values/                 # Colors, strings
│   │   │   └── xml/                    # IME configuration
│   │   └── AndroidManifest.xml         # App permissions
│   └── build.gradle.kts                # App dependencies
├── gradle/
│   └── libs.versions.toml              # Dependency versions
├── local.properties                     # API keys (gitignored)
└── README.md                           # This file
```

### **Key Dependencies**
```kotlin
// Networking
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.google.code.gson:gson:2.10.1")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

// UI
implementation("androidx.core:core-ktx:1.17.0")
implementation("androidx.appcompat:appcompat:1.7.1")
```

### **Building from Source**
```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test
```

## 🔒 Permissions

### **Required Permissions**
- **`RECORD_AUDIO`**: Voice recording capability
- **`INTERNET`**: API communication
- **`BIND_INPUT_METHOD`**: IME service binding

### **Permission Flow**
1. **App Launch**: Requests microphone permission
2. **IME Service**: Automatically granted system permissions
3. **Runtime**: Handles permission denials gracefully

## 🐛 Troubleshooting

### **Common Issues**

#### **Keyboard Not Appearing**
- ✅ **Enable in Settings** → System → Languages & input → On-screen keyboard
- ✅ **Switch input method** using nav bar keyboard switcher
- ✅ **Restart device** if issues persist

#### **Recording Fails**
- ✅ **Check microphone permission** in app settings
- ✅ **Ensure Groq API key** is set in `local.properties`
- ✅ **Verify internet connection** for API calls

#### **Build Errors**
- ✅ **Sync Gradle** after adding API key
- ✅ **Clean and rebuild** project
- ✅ **Check Android SDK** version compatibility

### **Debug Information**
- **Logs**: Check Android Studio Logcat
- **API Calls**: Monitor network requests in Logcat
- **Permissions**: Verify in Settings → Apps → DictationKB → Permissions

## 🤝 Contributing

### **Development Setup**
1. **Fork the repository**
2. **Create feature branch**: `git checkout -b feature/amazing-feature`
3. **Make changes** and test thoroughly
4. **Commit changes**: `git commit -m 'Add amazing feature'`
5. **Push to branch**: `git push origin feature/amazing-feature`
6. **Open Pull Request**

### **Code Style**
- **Kotlin**: Follow official style guide
- **Android**: Use Material Design principles
- **Architecture**: Follow MVVM pattern
- **Testing**: Include unit tests for new features

## 🙏 Acknowledgments

- **Groq**: For providing the Whisper API
- **Android**: For the IME framework
- **Material Design**: For UI inspiration
- **Open Source Community**: For the amazing libraries

## Feature Requests

We welcome feature requests! Please:
1. **Check existing issues** first
2. **Describe the feature** clearly
3. **Explain the use case**
4. **Provide examples** if possible

---

**Made with ❤️ for the Android community**

*Transform your voice into text with the power of AI and beautiful design.*
