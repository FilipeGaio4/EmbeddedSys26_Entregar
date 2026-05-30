# RF Toolkit: 433MHz Analysis and Replay System

A distributed embedded system designed for security research and analysis of 433MHz radio frequency signals. The project enables capturing, analyzing, and replaying raw RF pulses using a three-tier architecture.

## 1. System Architecture

The system consists of three main components:

### 1.1 Android Controller (Client)
A modern Android application built with **Kotlin** and **Jetpack Compose**. It serves as the user interface and central controller.
- **Pattern:** MVVM (Model-View-ViewModel).
- **Stack:** Hilt (DI), Room (Local Database), Retrofit (Networking), Coroutines (Async).
- **Features:** Real-time waveform visualization, pulse timing analysis, and remote device management.

### 1.2 Raspberry Pi Backend (Relay)
A **FastAPI** server that acts as a command orchestrator and signal repository. It bridges the gap between the mobile app and the RF hardware.
- **Command Queue:** Asynchronous queue for issuing actions to the ESP32.
- **Signal Repository:** Stores captured raw timings for historical analysis and multi-device replay.
- **Relay:** Enables remote operation over private networks (via Tailscale).

### 1.3 ESP32-S3 Hardware (Transceiver)
Custom firmware running on an **ESP32-S3** microcontroller interfaced with 433MHz RX/TX modules.
- **Acquisition:** High-precision interrupt-driven pulse timing acquisition (microsecond resolution).
- **Transmission:** Raw timing replay for signal emulation.
- **Modes:** 
  - `SNIFF_AUTO`: Automatic sync-pulse detection and signal acquisition.
  - `SNIFF_RAW`: Continuous raw pulse recording.
  - `JAM`: Broadband noise generation for interference testing.
  - `REPLAY`: High-fidelity signal re-transmission.

## 2. Component Interaction

1. The **Android App** issues a command (e.g., `SNIFF_AUTO`) to the **Raspberry Pi** via a `POST /issue_command` request.
2. The **ESP32**, polling the Pi via `GET /poll_command`, receives the instruction and enters acquisition mode.
3. Upon signal detection, the **ESP32** captures raw timings and uploads them back to the Pi via `POST /upload_signal`.
4. The **Android App** polls the signal repository and renders the resulting waveform and pulse list for the user.

## 3. Setup and Deployment

### 3.1 Backend (Raspberry Pi)
1. Install dependencies: `pip install -r server/requirements.txt`.
2. Run the server: `python server/main.py`.
3. (Optional) Ensure Tailscale is active for remote access.

### 3.2 Hardware (ESP32-S3)
1. Open `esp32_wifi_integrated/esp32_wifi_integrated.ino` in Arduino IDE.
2. Update the `ssid`, `password`, and `serverBaseUrl` variables.
3. Flash the firmware to the ESP32-S3.

### 3.3 Mobile (Android)
1. Open the project in Android Studio.
2. Build the APK: `./gradlew assembleDebug`.
3. Install on a device or emulator (e.g., Waydroid).
4. In the app Settings, configure the IP address of the Raspberry Pi.

## 4. Academic Context
This project was developed for the **Embedded Systems Class (2026)** as a study of distributed IoT architectures, real-time signal processing, and modern mobile control interfaces.
