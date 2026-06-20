# SecureShare - Android Project

This is a **native Android** implementation of SecureShare using Kotlin, Room, and Android KeyStore.

## 🚀 How to Run

Since this is an Android project, you cannot run it directly in a web environment (like Replit's Node.js environment).
You need to **copy these files into Android Studio**.

### Step 1: Create a New Android Project
1. Open **Android Studio**.
2. Create a new project: **"Empty Compose Activity"**.
3. Set package name to: `com.secureshare` (or refactor the code to match yours).
4. Language: **Kotlin**.

### Step 2: Add Dependencies
Open `build.gradle (Module: app)` and add these dependencies inside `dependencies { ... }`:

```gradle
// Jetpack Compose
implementation "androidx.compose.ui:ui:1.4.3"
implementation "androidx.compose.material:material:1.4.3"
implementation "androidx.activity:activity-compose:1.7.2"

// Room (Database)
implementation "androidx.room:room-runtime:2.5.2"
implementation "androidx.room:room-ktx:2.5.2"
kapt "androidx.room:room-compiler:2.5.2"

// Firebase
implementation platform('com.google.firebase:firebase-bom:32.1.1')
implementation 'com.google.firebase:firebase-auth-ktx'
implementation 'com.google.android.gms:play-services-auth:20.6.0'

// Coroutines
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.6.4'
```

*Note: You also need to add the `google-services` plugin and `kapt` plugin.*

### Step 3: Copy Files
Copy the files from the `android_project/` folder in this workspace to your Android project's `src/main/java/` folder.

Structure:
- `com.secureshare.auth.AuthManager`
- `com.secureshare.data.AppDatabase`
- `com.secureshare.data.SecureFile`
- `com.secureshare.data.SecureFileDao`
- `com.secureshare.ui.MainActivity`
- `com.secureshare.utils.CryptoManager`

### Step 4: Setup Firebase
1. Go to Firebase Console -> Create Project.
2. Add Android App -> Download `google-services.json`.
3. Place `google-services.json` in your project's `app/` folder.
4. Enable **Authentication** (Email/Password) in Firebase Console.

## 🔑 Key Features Implemented
1. **AES Encryption**: `CryptoManager.kt` uses Android KeyStore.
2. **Local Storage**: Files are encrypted and saved to internal storage.
3. **Room Database**: Metadata (filename, owner) stored in SQLite.
4. **Firebase Auth**: Only used for Login/Signup.
