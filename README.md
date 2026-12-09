# CYBERA AI — Your Personal Smart Assistant

A complete, modular **Java 17 Swing** desktop personal smart assistant built with **FlatLaf**, **Gson**, **Maven**, **ScheduledExecutorService**, and **JUnit 5**. Designed with clean Object-Oriented Programming and SOLID principles, CYBERA AI operates 100% locally out of the box without requiring paid APIs, while offering optional OpenWeatherMap and OpenAI-compatible API integrations.

---

## Features & 13 Integrated Modules

1. **Dashboard** — Personalized welcome, live date/time clock, assistant status, quick command buttons, recent conversations, today's tasks, instant quick-note capture, and live JVM/OS telemetry.
2. **AI Chat** — Interactive bubble-based conversation UI with timestamps, animated typing indicator, Enter-key support, quick suggestion chips, clear chat, persistent history, and intent-driven local command routing.
3. **Voice Assistant** — Asynchronous Speech-to-Text (STT) and Text-to-Speech (TTS) powered by Windows 10/11 `System.Speech` and Java Sound microphone diagnostics, with non-blocking worker threads and graceful text fallback.
4. **Smart Calculator** — Interactive keypad + keyboard expression parser supporting `+`, `-`, `*`, `/`, `%`, `^`, `sqrt()`, parentheses, decimal math, history tape, and division-by-zero / syntax validation.
5. **Notes Manager** — Create, edit, delete, search, pin, and organize notes by category with creation & modification timestamps and JSON persistence.
6. **Task Manager** — Full CRUD, priority levels (`HIGH`, `MEDIUM`, `LOW`), due date validation (`yyyy-MM-dd`), pending/completed filtering, search, and completion progress statistics.
7. **Reminder Manager** — Schedule reminders (`yyyy-MM-dd HH:mm`) with quick presets (`+1 min`, `+15 min`, `+1 hr`), background `ScheduledExecutorService` polling, and alert notifications.
8. **Weather Module** — Optional OpenWeatherMap integration (city search, temperature, feels-like, humidity, wind speed, vector weather icons) with clear setup instructions when unconfigured.
9. **Password Generator** — Cryptographically strong password generation via `java.security.SecureRandom`, configurable length (6–64), character set toggles, strength meter, and one-click clipboard copy.
10. **Unit Converter** — Bidirectional conversions for `km ↔ miles`, `kg ↔ lbs`, `°C ↔ °F`, and `meters ↔ feet` with validation.
11. **Chat History** — Searchable conversation archive with timestamps, sender roles, intent tags, and full message inspection.
12. **Settings** — Persistent user preferences (display name, default city, temperature units, voice auto-speak, notification sounds, optional external AI endpoint/model).
13. **About & System Information** — Live OS, OS version, architecture, Java version, processor count, available/max memory, and application uptime.

---

## Architecture Overview

```text
src/main/java/com/nova/
├── Main.java                       # Application entry point
├── app/NovaApplication.java        # Dependency wiring, demo seed data, lifecycle
├── config/AppConfig.java           # Branding, palette constants, .env & env var resolution
├── models/                         # Domain POJOs (ChatMessage, Note, Task, Reminder, UserSettings)
├── storage/                        # Atomic-safe JsonStorage + domain Repositories
├── utilities/                      # Calculator, PasswordGenerator, UnitConverter, DateTimeUtil
├── services/                       # VoiceService, WeatherService, BrowserService, ReminderService, SystemInfoService, AiProvider
├── assistant/                      # IntentDetector, CommandProcessor, ResponseGenerator, AssistantEngine
└── ui/                             # Theme, RoundedPanel, IconFactory, MainFrame + 13 module panels
```

---

## Prerequisites

- **Java Development Kit (JDK) 17** or newer
- **Apache Maven 3.8+**
- **Windows 10 or Windows 11** (recommended for full native voice & desktop app launch features; core Swing UI runs cross-platform)

---

## Installation & Execution

### 1. Build and Run Tests

```bash
mvn clean install
```

### 2. Run the Desktop Application

```bash
mvn exec:java
```

### 3. Optional: Package Standalone Executable JAR

The project includes `maven-shade-plugin` so `mvn package` (or `mvn clean install`) produces a self-contained shaded JAR in `target/`:

```bash
mvn clean package
java -jar target/cybera-smart-assistant-1.0.0-shaded.jar
```

---

## Optional Configuration (.env)

Copy `.env.example` to `.env` in the project root (or set OS environment variables). **Never commit `.env` or hardcode API keys.**

```dotenv
OPENWEATHER_API_KEY=your_openweathermap_key_here
CYBERA_AI_API_KEY=your_openai_compatible_key_here
CYBERA_AI_ENDPOINT=https://api.openai.com/v1/chat/completions
CYBERA_AI_MODEL=gpt-4o-mini
```

- **Weather Module**: Requires `OPENWEATHER_API_KEY`. Without it, the Weather module displays setup instructions.
- **External AI Mode**: Optional. Enable in **Settings** and provide `CYBERA_AI_API_KEY`. Without it, CYBERA AI uses its built-in local `AssistantEngine` for all commands.

---

## Voice Assistant Notes (Windows 10 / 11)

- **TTS & STT Out-of-the-Box**: Uses Windows built-in `System.Speech` via non-blocking background workers plus `javax.sound.sampled` microphone permission checks.
- **If Speech Recognition Fails**: Ensure a Windows Speech language pack is installed and microphone access is enabled in **Windows Settings → Privacy & Security → Microphone**. You can always use the built-in text fallback bar.
- **Optional External Speech Engines**: To swap in **FreeTTS** (offline Java TTS) or **Vosk** (`com.alphacephei:vosk` for offline cross-platform STT), implement a new `VoiceService` adapter and add the corresponding dependency/model path to `pom.xml`.

---

## Example Assistant Commands

Try these in **AI Chat** or **Voice Assistant**:
- `"Hello"` / `"Good morning"`
- `"What is your name?"`
- `"What can you do?"`
- `"What time is it?"` / `"What is today's date?"`
- `"Calculate 250 * 45"`
- `"Convert 10 kilometers to miles"`
- `"Generate a password"`
- `"Create a note: Review Java Swing layout"`
- `"Show my tasks"`
- `"Open Google"` / `"Search Java tutorials"` / `"Open Notepad"`
- `"System status"`
- `"Tell me a joke"`
- `"Exit"`
