// =============================================================
//  RF433 Analysis Tool - ESP32-S3 Firmware (WiFi/API Integrated)
//  Interface: Serial CLI and HTTP REST API
//  Modes: SNIFF (Auto/Manual), JAM, REPLAY
// =============================================================

#include <Arduino.h>
#include <WiFi.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>
#include "FS.h"
#include "LittleFS.h"

// ── WiFi Configuration ───────────────────────────────────────
const char* ssid = "iPhone de Hippie";
const char* password = "12345678ab";
const char* serverBaseUrl = "https://incomplete-cameron-turn-pentium.trycloudflare.com";

// ── Pinos ────────────────────────────────────────────────────
#define RX_PIN   10
#define TX_PIN   11

// ── Buffer de captura ─────────────────────────────────────────
#define MAX_PULSES      1000
#define MAX_RECORDINGS    10
#define MAX_REC_NAME      32

// ── Parâmetros do protocolo 433 ───────────────────────────────
#define MIN_SYNC   4000u
#define MAX_SYNC  25000u
#define NOISE_THR    50u

// =============================================================
//  Estado global
// =============================================================
volatile uint16_t timings[MAX_PULSES];
volatile uint16_t pulseCount  = 0;
volatile uint32_t lastTime    = 0;
volatile bool     capturing   = false;
volatile bool     captureDone = false;

enum AppMode {
  MODE_MENU,
  MODE_SNIFF_AUTO,
  MODE_SNIFF_MANUAL,
  MODE_JAM,
  MODE_REPLAY
};
AppMode currentMode = MODE_MENU;

// =============================================================
//  ISR
// =============================================================
void IRAM_ATTR handleInterrupt() {
  if (captureDone) return;
  uint32_t now = micros();
  uint32_t duration = now - lastTime;
  lastTime = now;
  if (duration < NOISE_THR) return;

  if (!capturing) {
    if (duration > MIN_SYNC && duration < MAX_SYNC) {
      capturing = true;
      pulseCount = 0;
      timings[pulseCount++] = (uint16_t)duration;
    }
  } else {
    if (pulseCount < MAX_PULSES) timings[pulseCount++] = (uint16_t)duration;
    if (duration > MAX_SYNC && pulseCount < 50) { capturing = false; return; }
    if (pulseCount >= MAX_PULSES) { capturing = false; captureDone = true; }
  }
}

// =============================================================
//  Mode Implementations (Refactored to be non-blocking where possible)
// =============================================================

void replaySignal(volatile uint16_t* t, uint16_t count, int times = 5) {
  for (int r = 0; r < times; r++) {
    digitalWrite(TX_PIN, LOW);
    delayMicroseconds(t[0]);
    for (int i = 1; i < count; i++) {
      digitalWrite(TX_PIN, (i % 2 != 0) ? HIGH : LOW);
      delayMicroseconds(t[i]);
    }
    digitalWrite(TX_PIN, LOW);
    delay(10);
  }
}

void replaySignalFlat(uint16_t* t, uint16_t count, int times = 5) {
  for (int r = 0; r < times; r++) {
    digitalWrite(TX_PIN, LOW);
    delayMicroseconds(t[0]);
    for (int i = 1; i < count; i++) {
      digitalWrite(TX_PIN, (i % 2 != 0) ? HIGH : LOW);
      delayMicroseconds(t[i]);
    }
    digitalWrite(TX_PIN, LOW);
    delay(10);
  }
}

// =============================================================
//  API Communication
// =============================================================

void uploadSignal(const char* name, volatile uint16_t* t, uint16_t count) {
  if (WiFi.status() != WL_CONNECTED) return;

  HTTPClient http;
  String url = String(serverBaseUrl) + "/upload_signal";
  http.begin(url);
  http.addHeader("Content-Type", "application/json");

  // Allocate a large enough buffer for 5000 timings
  // Each timing is ~5-6 chars in JSON, so 5000 * 7 = 35000 + headers
  DynamicJsonDocument doc(40000); 
  doc["name"] = name;
  doc["count"] = count;
  JsonArray timingsArr = doc.createNestedArray("timings");
  for (int i = 0; i < count; i++) {
    timingsArr.add(t[i]);
  }

  String requestBody;
  serializeJson(doc, requestBody);
  int httpResponseCode = http.POST(requestBody);
  
  if (httpResponseCode > 0) {
    Serial.printf("[API] Signal uploaded, response: %d\n", httpResponseCode);
  } else {
    Serial.printf("[API] Upload failed: %s\n", http.errorToString(httpResponseCode).c_str());
  }
  http.end();
}

void pollCommand() {
  if (WiFi.status() != WL_CONNECTED) return;

  HTTPClient http;
  String url = String(serverBaseUrl) + "/poll_command";
  http.begin(url);
  int httpResponseCode = http.GET();

  if (httpResponseCode == 200) {
    String payload = http.getString();
    DynamicJsonDocument doc(1024);
    deserializeJson(doc, payload);

    String action = doc["action"];
    if (action == "IDLE") return;

    Serial.println("[API] Received command: " + action);

    if (action == "SNIFF_AUTO") {
      currentMode = MODE_SNIFF_AUTO;
    } else if (action == "SNIFF_RAW") {
      int duration = doc["params"]["duration"];
      if (duration <= 0) duration = 5;
      runSniffRawAPI(duration);
    } else if (action == "JAM") {
      currentMode = MODE_JAM;
    } else if (action == "REPLAY") {
      JsonArray replayTimings = doc["params"]["timings"];
      int count = doc["params"]["count"];
      if (count > 0 && count <= MAX_PULSES) {
        Serial.printf("[API] Replaying signal with %d pulses...\n", count);
        static uint16_t replayBuf[MAX_PULSES];
        for (int i = 0; i < count; i++) {
          replayBuf[i] = replayTimings[i];
        }
        replaySignalFlat(replayBuf, count, 10); // Replay 10 times
      }
    } else if (action == "STOP") {
      currentMode = MODE_MENU;
    }
  }
  http.end();
}

void runSniffRawAPI(int durationSeconds) {
  Serial.printf("[*] Starting RAW sniff for %d seconds...\n", durationSeconds);
  
  // We'll use a local buffer for this capture to avoid messing with the global one mid-poll
  static uint16_t rawCaptureBuf[MAX_PULSES];
  uint16_t rawCaptureCount = 0;
  
  unsigned long startTime = millis();
  unsigned long durationMs = durationSeconds * 1000;
  uint32_t lastT = micros();
  int lastState = digitalRead(RX_PIN);

  while (millis() - startTime < durationMs) {
    int state = digitalRead(RX_PIN);
    if (state != lastState) {
      uint32_t now = micros();
      uint32_t duration = now - lastT;
      lastT = now;
      lastState = state;

      if (duration >= NOISE_THR && rawCaptureCount < MAX_PULSES) {
        rawCaptureBuf[rawCaptureCount++] = (uint16_t)min(duration, (uint32_t)65535);
      }
    }
    
    // Safety break if buffer full
    if (rawCaptureCount >= MAX_PULSES) {
      Serial.println("[!] RAW buffer full, stopping early.");
      break;
    }
    
    // Yield occasionally for background tasks (WiFi, etc)
    if (rawCaptureCount % 50 == 0) delay(0); 
  }

  Serial.printf("[+] RAW capture finished. Pulsos: %d\n", rawCaptureCount);
  if (rawCaptureCount > 0) {
    uploadSignal("RAW_CAPTURE", rawCaptureBuf, rawCaptureCount);
  }
}

void runSniffAutoAPI() {
  Serial.println("[*] Sniffing for API...");
  noInterrupts();
  pulseCount = 0;
  capturing = false;
  captureDone = false;
  interrupts();
  attachInterrupt(digitalPinToInterrupt(RX_PIN), handleInterrupt, CHANGE);

  unsigned long start = millis();
  while (!captureDone && (millis() - start < 30000)) { // 30s timeout
    delay(10);
  }
  detachInterrupt(digitalPinToInterrupt(RX_PIN));

  if (captureDone) {
    Serial.println("[+] Signal captured! Uploading...");
    uploadSignal("API_CAPTURE", timings, pulseCount);
  } else {
    Serial.println("[!] Sniff timeout");
  }
  currentMode = MODE_MENU;
}

void runJamAPI() {
  Serial.println("[*] Jamming for API...");
  unsigned long start = millis();
  while (millis() - start < 10000) { // Jam for 10s by default via API
    uint16_t onTime = random(100, 1500);
    uint16_t offTime = random(100, 1500);
    digitalWrite(TX_PIN, HIGH);
    delayMicroseconds(onTime);
    digitalWrite(TX_PIN, LOW);
    delayMicroseconds(offTime);
    
    // Check for stop command frequently? Or just time out.
  }
  Serial.println("[+] Jamming finished");
  currentMode = MODE_MENU;
}

// =============================================================
//  Setup & Loop
// =============================================================

void setup() {
  Serial.begin(115200);
  pinMode(RX_PIN, INPUT);
  pinMode(TX_PIN, OUTPUT);
  digitalWrite(TX_PIN, LOW);

  // LittleFS
  if (!LittleFS.begin(true)) Serial.println("[!] LittleFS fail");

  // WiFi
  WiFi.mode(WIFI_STA);
  WiFi.begin(ssid, password);
  Serial.print("[WiFi] Connecting");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500); Serial.print(".");
  }
  Serial.println("\n[WiFi] Connected: " + WiFi.localIP().toString());
}

void loop() {
  // 1. Poll API for commands if idle
  if (currentMode == MODE_MENU) {
    static unsigned long lastPoll = 0;
    if (millis() - lastPoll > 2000) {
      pollCommand();
      lastPoll = millis();
    }
  }

  // 2. Execute Modes
  switch (currentMode) {
    case MODE_SNIFF_AUTO:
      runSniffAutoAPI();
      break;
    case MODE_JAM:
      runJamAPI();
      break;
    default:
      break;
  }

  // 3. Serial CLI fallback (Optional, keeps old logic)
  if (Serial.available()) {
    char c = Serial.read();
    if (c == '1') currentMode = MODE_SNIFF_AUTO;
    if (c == '3') currentMode = MODE_JAM;
    // ... other serial logic can be ported here
  }

  delay(10);
}
