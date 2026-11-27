> **Lightweight Android command agent built for authorized device management, security research, and educational testing.**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-17-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.7-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![Telegram](https://img.shields.io/badge/API-Telegram-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

---

## Overview

**Opx-V3NOM** (`HomeMonitor`) is a lightweight Android application demonstrating a modular command-based architecture using Kotlin, Android Foreground Services, and the Telegram Bot API. It supports automated cloud builds via GitHub Actions without storing sensitive bot credentials in the repository.

---

## Features

- 📱 **Device Status & Heartbeat** — Check live status with timestamps
- 📍 **Location Tracking** — Recent cached fix or active GPS/Network location with Google Maps link
- 🎙️ **Audio Recording** — Configurable duration recording (`1s` to `120s`) in AAC/MPEG-4 format
- 📷 **Dual Camera Capture** — Rear and front camera snapshots via CameraX
- 👥 **Contacts Access** — Export sorted device contacts
- 💬 **SMS Reader** — View recent SMS messages or filter by phone number
- 📂 **File Explorer & Transfer** — Browse storage folders, retrieve files by index, and push remote files directly to the device's `Downloads` folder
- 🔄 **Foreground Service & Persistence** — Runs as a foreground service (`START_STICKY`) with task-removal recovery and auto-start on device boot (`BOOT_COMPLETED`)
- ⚙️ **Automated CI/CD Build** — Build debug APKs and publish GitHub Releases directly from GitHub Actions

---

## Architecture

| Component | Role |
| :--- | :--- |
| `MyApplication.kt` | Initializes the low-importance notification channel required for foreground execution |
| `MainActivity.kt` | Handles runtime permission requests, starts `MonitorService`, and moves the task to background |
| `MonitorService.kt` | Runs an 8-second short-polling loop (`getUpdates`), parses commands, and executes device tasks |
| `BootReceiver.kt` | Automatically restarts `MonitorService` after device reboot (`BOOT_COMPLETED` / `QUICKBOOT_POWERON`) |

---

## 📋 Available Commands

All commands are **case-insensitive** and support `@BotName` suffixes (e.g., `/status@YourBot`).

| Command / Trigger | Description & Usage |
| :--- | :--- |
| `/status` or `/alive` | Check if the device is online and return current timestamp |
| `/location` | Retrieve current GPS/Network location (or recent fix ≤ 3 min) with a Google Maps link |
| `/camera` | Capture a photo using the rear camera and send it to the chat |
| `/frontcam` | Capture a photo using the front camera and send it to the chat |
| `/audio<seconds>` | Record audio for `<seconds>` (e.g., `/audio20` records for 20s; range: `1–120s`) |
| `/audio <seconds>` | Alternative syntax for audio recording (e.g., `/audio 30`; defaults to `10s`) |
| `/audio` | Display usage instructions for audio recording commands |
| `/contacts` | List up to 20 device contacts sorted alphabetically |
| `/sms` | Retrieve the last 20 SMS messages |
| `/sms <number>` | Filter SMS messages matching the last 7 digits of `<number>` |
| `/files` | List up to 20 recent files from device storage and cache their index numbers |
| `/files <number>` | Download/receive the file matching `<number>` from the `/files` list |
| `/filemn` | List top-level folders in external storage (`/sdcard`) |
| `/filemn <folder>` | Browse sub-folders and files inside `<folder>` (supports nested paths like `/filemn WhatsApp/Media`) |
| `/filemn <folder> <number>` | Download/receive the file matching `<number>` from the listed folder |
| *Send Document / Photo* | Sending any file or photo to the bot automatically saves it to the device's `Downloads` folder |

> **Note:** Unrecognized text commands (such as `/start` or `/help`) are ignored silently without returning an error message.

---

## Requirements

- **JDK:** 17 (Temurin / OpenJDK)
- **Gradle:** 8.7+
- **Android SDK:** Compile & Target SDK 35 (AGP 8.5.2, Kotlin 1.9.25)
- **Telegram Credentials:** Bot Token (from `@BotFather`) & Chat ID

---

## Build & Installation

### Option 1: Automated Build via GitHub Actions (Recommended)

1. Fork or clone this repository:
   ```bash
   git clone [https://github.com/OPX-official/Opx-V3NOM.git](https://github.com/OPX-official/Opx-V3NOM.git)

 * Navigate to Actions → Build APK & Publish Release in your GitHub repository.
 * Click Run workflow and provide:
   * bot_token: Your Telegram Bot Token
   * chat_id: Your Telegram Chat ID
   * release_tag: Desired release tag (e.g., v1.0-test)
   * publish_release: true to publish directly to GitHub Releases
 * Download the generated .apk from the workflow artifacts or Releases page and install it on your authorized test device.
Option 2: Local Build (Android Studio / CLI)
 * Open the HomeMonitor project directory in Android Studio (or use Gradle CLI).
 * Set your credentials in HomeMonitor/app/src/main/java/com/homemonitor/MonitorService.kt:
   private const val BOT_TOKEN = "YOUR_BOT_TOKEN"
private const val CHAT_ID = "YOUR_CHAT_ID"

 * Assemble the debug APK:
   cd HomeMonitor
gradle :app:assembleDebug

Tech Stack
 * Language: Kotlin
 * Platform: Android SDK (Target SDK 35)
 * Libraries: CameraX, OkHttp, AndroidX Lifecycle & Coroutines
 * Build System: Gradle 8.7 & Android Gradle Plugin 8.5.2
 * CI/CD: GitHub Actions
 * Integration: Telegram Bot API
Security & Post-Test Cleanup
 * Authentication: By default, the bot responds to the incoming message's chat.id. Keep your bot username private and restrict access during testing.
 * Cleanup: After completing authorized testing, revoke your bot token via /revoke in @BotFather and uninstall the test application from the device.
License
This project is licensed under the MIT License.
Disclaimer
This project is intended strictly for educational purposes, Android development practice, security research, and authorized testing. Use it only on devices you own or have explicit permission to manage and evaluate.

