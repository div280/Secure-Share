# SecureShare - Secure Android Document Sharing System
### Client-side encrypted document sharing with zero-trust cloud storage, access control, and PII masking.

---

## Features

- **AES-256 Client-Side Encryption** - documents are encrypted on-device before upload; cloud storage never sees plaintext
- **Firebase Authentication** - only verified users can upload or access documents
- **PII Detection & Masking** - auto-detects and masks phone numbers, email IDs, and identity numbers before encryption
- **Time-Bound Access Control** - set expiry on shared documents; access automatically revoked after deadline
- **Access Revocation** - sender can revoke access at any time, instantly
- **Access Logging** - every document access attempt is logged for transparency and accountability
- **Zero-Trust Storage Model** - encrypted files in Firebase Storage are unreadable without device-side decryption keys

---

## Tech Stack

- Kotlin (Android)
- Android Studio
- Firebase Authentication
- Firebase Storage
- Firebase Firestore
- AES-256 Encryption (Android Cryptographic Libraries)

---

## System Architecture

```
User Device (Android)
│
├── Authentication (Firebase Auth)
├── File Selection & Validation
├── PII Detection & Masking
├── AES-256 Encryption  <--- keys never leave device
│
▼
Firebase Storage (encrypted files only)
Firebase Firestore (metadata: owner, expiry, permissions)
│
▼
Recipient Device (Android)
├── Authorization Check
├── Download Encrypted File
└── AES-256 Decryption (local)
```

---

## Project Preview

| Login & Auth | File Upload |
|---|---|
| <img width="250" height="500" alt="Login" src="https://github.com/user-attachments/assets/f4b2b0ec-d467-499a-8ba7-3ec0f23a2a0d" /> | <img width="250" height="500" alt="File Upload" src="https://github.com/user-attachments/assets/e1bd500a-3732-4245-9848-66f2a6abaa7d" /> |

| Access Control | Access Logs |
|---|---|
| <img width="250" height="500" alt="Access Control" src="https://github.com/user-attachments/assets/e2e0a39c-4346-4299-b9b9-e0ee64026ff2" /> | <img width="250" height="500" alt="Access Logs" src="https://github.com/user-attachments/assets/9edee255-9c25-4bc3-b230-d4d8a246e502" /> |

## Installation & Setup

### Prerequisites
- Android Studio (latest stable)
- Android device or emulator running Android 8.0+
- Firebase project with Authentication and Storage enabled

### Clone the repository
```bash
git clone https://github.com/div280/Secure-Share.git
cd Secure-Share
```

### Firebase Setup
1. Go to [Firebase Console](https://console.firebase.google.com) → create a new project
2. Enable **Email/Password Authentication**
3. Enable **Firebase Storage** and **Firestore Database**
4. Download `google-services.json` → place it in the `app/` directory

### Build & Run
Open the project in Android Studio → let Gradle sync → Run on device or emulator

---

## Security Highlights

| Threat | How SecureShare Handles It |
|---|---|
| Cloud provider breach | Files stored encrypted; keys never reach server |
| Unauthorized access | Firebase Auth + authorization checks before every operation |
| Oversharing | Time-bound links + manual revocation by sender |
| Identity exposure | Optional PII masking before encryption |
| Audit gaps | Full access logging for every document interaction |

---

## Limitations

- Android only (iOS/Web support planned)
- Requires internet connectivity

---

