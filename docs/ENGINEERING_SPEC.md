# RF Toolkit — Android App Engineering Spec
**Version:** 1.0 | **Platform:** Android (Kotlin) | **Min SDK:** 26 (Android 8) | **Target SDK:** 34

---

## 1. Project Overview

An Android application for security researchers to interface with an ESP32-S3 (or Raspberry Pi backend) over **local WiFi** for 433 MHz RF operations: automatic signal capture, manual raw capture, RF jamming, and replay of stored recordings.

The app is the **sole user interface**. The ESP32/RPi exposes a REST API + optional WebSocket on the local network. All RF operations are delegated to the hardware. The app renders state, triggers commands, and stores recordings locally.

---

## 2. Tech Stack

| Layer | Library |
|---|---|
| Language | Kotlin (100%) |
| UI | Jetpack Compose (Material3 disabled — fully custom design system) |
| Navigation | Navigation Compose (single-activity) |
| Networking | Retrofit 2 + OkHttp3 + Gson |
| Real-time state | OkHttp WebSocket **or** coroutine polling (500ms interval) |
| Async | Kotlin Coroutines + Flow |
| State management | ViewModel + StateFlow |
| Local storage | Room DB for recordings metadata + raw file storage in app internal dir |
| DI | Hilt |
| Canvas drawing | Compose `Canvas` API (waveform) |

---

## 3. Architecture

```
com.rftoolkit/
├── data/
│   ├── api/           ← Retrofit interfaces + models
│   ├── local/         ← Room DB (RecordingDao, RecordingEntity)
│   └── repository/    ← RfRepository (combines API + local)
├── domain/
│   └── model/         ← Recording, CaptureResult, SignalBit, DeviceStatus
├── ui/
│   ├── theme/         ← RfTheme, Colors, Typography, Tokens
│   ├── components/    ← Reusable composables
│   ├── splash/
│   ├── menu/
│   ├── capture_auto/
│   ├── capture_manual/
│   ├── jam/
│   ├── recordings/
│   └── replay/
└── MainActivity.kt
```

**Pattern:** MVVM. Each screen has its own `ViewModel` + `UiState` sealed class. Repository is the single source of truth. No shared ViewModel between screens — pass data via navigation arguments.

---

## 4. Design System

### 4.1 Color Palette

**All backgrounds are dark.** There is no light theme. Hardcode all colors — do NOT use MaterialTheme.colorScheme.

```kotlin
object RfColors {
    // ── Backgrounds ─────────────────────────────────────────────
    val screenBg       = Color(0xFF070C16)   // main screen background
    val toolbarBg      = Color(0xFF0C1626)   // top bar
    val cardBg         = Color(0xFF09111E)   // tiles, stat cards, list rows
    val statusBarBg    = Color(0xFF080F1E)   // bottom status strip
    val sectionBg      = Color(0xFF080F1E)   // inner section bg (waveform area, bit dump)
    val splashBg       = Color(0xFF070C16)   // same as screenBg

    // ── Borders ──────────────────────────────────────────────────
    val borderDefault  = Color(0xFF121E2E)
    val borderSubtle   = Color(0xFF0E1A2E)

    // ── Semantic text / accent ───────────────────────────────────
    val textPrimary    = Color(0xFFCDD8EE)   // readable white-ish for filenames, values
    val textMuted      = Color(0xFF1E3A5A)   // dim labels, metadata, subtitles
    val textDim        = Color(0xFF2A4A6A)   // even dimmer, secondary info

    // ── Green (Capture Auto, success, RX LED) ────────────────────
    val green          = Color(0xFF22CC77)
    val greenMid       = Color(0xFF22AA55)
    val greenDark      = Color(0xFF33AA55)
    val greenTileBg    = Color(0xFF08200C)
    val greenTileBdr   = Color(0xFF0E3018)
    val greenTileBdrH  = Color(0xFF1A5A28)   // hover/pressed
    val greenBadgeBg   = Color(0xFF08200C)
    val greenBadgeBdr  = Color(0xFF1A6022)

    // ── Blue (Replay, info, TX LED) ───────────────────────────────
    val blue           = Color(0xFF3377EE)
    val blueMid        = Color(0xFF3377AA)
    val blueDim        = Color(0xFF4A7AAA)
    val blueDimmer     = Color(0xFF1E4A6A)
    val blueTileBg     = Color(0xFF09111E)
    val blueTileBdr    = Color(0xFF0E2040)
    val blueTileBdrH   = Color(0xFF1A4060)

    // ── Amber (Jam, warning) ─────────────────────────────────────
    val amber          = Color(0xFFFFAA22)
    val amberMid       = Color(0xFFAA7711)
    val amberText      = Color(0xFFBB8833)
    val amberBright    = Color(0xFFFF8822)
    val amberTileBg    = Color(0xFF0E0A00)
    val amberTileBdr   = Color(0xFF302010)
    val amberTileBdrH  = Color(0xFF5A3A10)
    val amberNoiseFg   = Color(0xFFAA7700)
    val amberNoiseBg   = Color(0xFF201400)   // inactive bars

    // ── Red (Recording, delete, alert) ────────────────────────────
    val red            = Color(0xFFEE4444)
    val redMid         = Color(0xFFEE5555)
    val redBright      = Color(0xFFBB4444)
    val redTileBg      = Color(0xFF0E0808)
    val redCardBg      = Color(0xFF180808)
    val redCardBdr     = Color(0xFF7A1A1A)

    // ── Gray / Dark (Gravações tile, inactive) ────────────────────
    val grayTileBg     = Color(0xFF0E0E16)
    val grayTileBdr    = Color(0xFF20203A)
    val grayTileBdrH   = Color(0xFF262646)
    val grayTileText   = Color(0xFF3A3A6A)

    // ── LED colors ────────────────────────────────────────────────
    val ledOn          = Color(0xFF22DD22)   // PWR always green
    val ledOff         = Color(0xFF0E2A0E)
    val ledRxActive    = Color(0xFF22CC77)
    val ledTxActive    = Color(0xFFFF8822)
    val ledTxBlue      = Color(0xFF3377EE)   // during replay
}
```

### 4.2 Typography

Use **Roboto Mono** (or JetBrains Mono) for **everything**. Import via Google Fonts or bundle TTF. No serif, no regular sans-serif.

```kotlin
// In your theme:
val RfFontFamily = FontFamily(
    Font(R.font.roboto_mono_regular, FontWeight.Normal),
    Font(R.font.roboto_mono_medium,  FontWeight.Medium),
)

// Text styles used across the app:
val RfType = object {
    val screenTitle   = TextStyle(fontFamily=RfFontFamily, fontSize=20.sp, fontWeight=FontWeight.Medium, letterSpacing=4.sp, color=RfColors.blue)
    val screenSub     = TextStyle(fontFamily=RfFontFamily, fontSize=10.sp, letterSpacing=2.sp, color=Color(0xFF1E4A77))
    val toolbarTitle  = TextStyle(fontFamily=RfFontFamily, fontSize=11.sp, fontWeight=FontWeight.Medium, letterSpacing=1.sp, color=Color(0xFF6A9ACC))
    val tileLabel     = TextStyle(fontFamily=RfFontFamily, fontSize=10.sp, fontWeight=FontWeight.Medium, letterSpacing=0.5.sp, lineHeight=14.sp)
    val statLabel     = TextStyle(fontFamily=RfFontFamily, fontSize=8.sp, letterSpacing=0.5.sp, color=RfColors.textMuted)
    val statValue     = TextStyle(fontFamily=RfFontFamily, fontSize=13.sp, fontWeight=FontWeight.Medium)
    val modeLabel     = TextStyle(fontFamily=RfFontFamily, fontSize=20.sp, fontWeight=FontWeight.Medium, letterSpacing=2.sp)
    val captureMsg    = TextStyle(fontFamily=RfFontFamily, fontSize=11.sp, letterSpacing=1.sp)
    val captureSub    = TextStyle(fontFamily=RfFontFamily, fontSize=9.sp, color=RfColors.textMuted)
    val bodySmall     = TextStyle(fontFamily=RfFontFamily, fontSize=9.sp, letterSpacing=0.5.sp)
    val badgeText     = TextStyle(fontFamily=RfFontFamily, fontSize=9.sp, fontWeight=FontWeight.Medium)
    val metaText      = TextStyle(fontFamily=RfFontFamily, fontSize=8.sp, color=RfColors.textMuted)
    val listFileName  = TextStyle(fontFamily=RfFontFamily, fontSize=10.sp, fontWeight=FontWeight.Medium, color=Color(0xFF4A7AAA))
    val progressPct   = TextStyle(fontFamily=RfFontFamily, fontSize=9.sp, color=RfColors.textMuted)
    val freqLabel     = TextStyle(fontFamily=RfFontFamily, fontSize=8.sp, letterSpacing=2.sp, color=RfColors.textMuted)
}
```

### 4.3 Spacing & Shape

```kotlin
object RfTokens {
    val screenPadding  = 10.dp
    val cardPadding    = 8.dp
    val cardRadius     = 6.dp     // inner cards, stat cards
    val tileRadius     = 8.dp     // menu tiles
    val rowRadius      = 4.dp     // list rows
    val badgeRadius    = 3.dp
    val buttonRadius   = 4.dp
    val waveHeight     = 42.dp
    val tileIconSize   = 26.dp
    val statCardHeight = 46.dp
    val toolbarHeight  = 36.dp
    val statusBarH     = 20.dp
    val ledSize        = 7.dp
    val dotSize        = 7.dp
}
```

### 4.4 Reusable Components

#### RfToolbar
```
┌─────────────────────────────────────────┐
│ [←]  TITLE TEXT              [status•] │  height=36dp, bg=toolbarBg
│      (11sp mono medium)                 │
└─────────────────────────────────────────┘
```
- Back arrow: icon `ArrowLeft`, 16dp, color=blue, clickable area 36x36dp
- Title: left-aligned after arrow (8dp gap), uppercase, letterSpacing 1sp
- Right: optional `StatusDot` composable OR small text label
- Bottom border: 1dp, color=borderDefault

#### StatusDot
A 7dp circle. Colors:
- `.Green` → `#22CC77`
- `.Amber` → `#FFAA22`
- `.Red`   → `#EE4444`
- `.Off`   → `#152030`

#### StatCard
```
┌─────────────┐
│  SYNC        │  bg=cardBg, border=borderDefault, radius=cardRadius
│  24099µs     │  label: 8sp muted | value: 13sp medium
└─────────────┘
```
Value color changes based on semantic: green/amber/red/blue passed as param.

#### RfButton
```
[ ← Voltar ]   [ ▶ Transmitir ]   [ ⏹ Parar ]
```
- Height: 32dp, border-radius=4dp, 1dp border
- Variants: `.Blue` `.Green` `.Red` `.Amber` `.Disabled`
- Font: 10sp mono medium, uppercase, letterSpacing 0.5sp
- Icon: 12sp Tabler icon + 3dp gap + text
- Tap feedback: scale to 0.96f, alpha 0.7, 80ms spring

| Variant | bg | border | text |
|---|---|---|---|
| Blue | `#08182A` | `#1A4A7A` | `#4A88BB` |
| Green | `#08180C` | `#1A5A22` | `#33AA55` |
| Red | `#180808` | `#7A1A1A` | `#BB4444` |
| Amber | `#181208` | `#7A5A1A` | `#BB8833` |
| Disabled | `#0E0E16` | `#20203A` | `#3A3A6A` |

#### NoiseBarRow
A row of N animated vertical bars simulating RF noise.
- Bar width: 4dp, radius: 2dp
- Height: random 6–30dp each, randomized on init
- Active animation: `scaleY` oscillates 0.25→1.0→0.25 using `infiniteTransition`
  - Each bar has random `durationMillis` between 70–140ms
  - Each bar has random `initialOffsetMillis` between 0–200ms
- Inactive: bars frozen at ~25% height, dim color
- Row height: 36dp, `Arrangement.Bottom` alignment

#### WaveformCanvas
A Compose `Canvas` composable that draws an RF signal waveform.
- Accepts a `List<Int>` of bit values (0/1) or a predefined demo sequence
- Stroke: 1.5dp, color passed as param
- Algorithm: step function — HIGH=top 15% of height, LOW=bottom 15%, each bit occupies `width/bits` px
- Wrapped in a `Box` with bg=sectionBg, border=borderSubtle, radius=4dp, height=42dp

#### BitChip
A tiny chip showing decoded bit pattern.
- Size: auto-fit to text + 2dp horiz / 1dp vert padding
- Radius: 2dp
- Variants: `1` (green), `0` (blue), `F` (purple `#8855BB`), `X` (amber)

| Variant | bg | text |
|---|---|---|
| 1 | `#08200C` | `#22CC77` |
| 0 | `#08101E` | `#3377EE` |
| F | `#100820` | `#8855BB` |
| X | `#181808` | `#AAAA33` |

#### RecordingRow
```
┌──────────────────────────────────────────────────┐
│ 📄  portao_garagem_01.raw            [▶]  [🗑]   │
│     124 bits · Sync 24099µs · 28 Mai 2026        │
└──────────────────────────────────────────────────┘
```
- Row bg: cardBg, border=borderDefault, radius=rowRadius, padding=6dp horiz/8dp vert
- Icon: file icon, 16dp, color=textMuted
- Filename: 10sp medium blue
- Meta: 8sp muted (bits, sync, date)
- Right buttons: 28dp square each
  - Play: bg=`#08180C` border=`#1A5A22` icon=green
  - Delete: bg=`#180808` border=`#7A1A1A` icon=red
- Delete: animate opacity 0 + scale 0.9 over 250ms before removal (SwipeToDismiss or tap)

---

## 5. Navigation

Single `NavHost`. Routes:

```
splash → menu → capture_auto
              → capture_manual
              → jam
              → recordings → replay/{filename}
```

All transitions: `EnterTransition.None / ExitTransition.None` (instant cut). The "hardware" feel of embedded UI has no slide animations. Optional: a 16ms crossfade.

Back navigation: hardware back + toolbar back arrow both pop the stack.

---

## 6. Screens

---

### 6.1 Splash Screen

**Route:** `splash`
**ViewModel:** none (pure UI, auto-navigate)

**Layout (full screen, centered column):**
```
┌─────────────────────────────────────────┐
│                                         │
│            📡  (icon 32dp)              │
│         RF TOOLKIT  (20sp, blue)        │
│   433MHz Replay & Analysis  (10sp)      │
│                                         │
│  [████████░░░░░░░░░░░]  (progress bar)  │
│  ESP32-S3 · v1.0 · WiFi  (8sp, dim)    │
│                                         │
└─────────────────────────────────────────┘
```

**Progress bar:**
- Width: 170dp, height: 3dp, radius: 2dp
- Background: `#0E1E30`
- Fill: `#3377AA`
- Animation: `animateDpAsState` or `Animatable` from 0dp → 170dp, duration=2200ms, `LinearEasing`

**Icon:** `Icons.Outlined.Wifi` or a custom RF antenna vector. Color `#1E5A99`, 34dp.

**Auto-navigate:** `LaunchedEffect(Unit) { delay(2400); navController.navigate("menu") { popUpTo("splash"){inclusive=true} } }`

---

### 6.2 Main Menu

**Route:** `menu`
**ViewModel:** `MenuViewModel`

**UiState:**
```kotlin
data class MenuUiState(
    val isConnected: Boolean = false,
    val frequency: String = "433.92 MHz",
    val uptimeSeconds: Int = 0
)
```

**Layout:**
```
┌─────────────────────────────────────────┐
│  📡 RF Toolkit              433MHz  [•] │  ← RfToolbar (no back arrow)
├─────────────────────────────────────────┤
│                                         │
│  ┌───────────────┐  ┌───────────────┐   │
│  │    📡         │  │    🎙         │   │  ← 2x2 grid, equal cells
│  │  CAPTURA      │  │  CAPTURA      │   │
│  │   AUTO        │  │  MANUAL       │   │
│  └───────────────┘  └───────────────┘   │
│  ┌───────────────┐  ┌───────────────┐   │
│  │    ⚡         │  │    💾         │   │
│  │  JAM          │  │  GRAVAÇÕES    │   │
│  │  433MHz       │  │               │   │
│  └───────────────┘  └───────────────┘   │
│                                         │
├─────────────────────────────────────────┤
│  Serial USB          433.92 MHz  00:00  │  ← status bar (when WiFi is impl: "WiFi ✓ 192.168.1.x")
└─────────────────────────────────────────┘
```

**Grid tiles:**
Use `LazyVerticalGrid(GridCells.Fixed(2))` or a 2×2 `Column + Row` layout. Each tile is a `Box(modifier = Modifier.weight(1f).aspectRatio(1f))`.

| Tile | Icon | Label | Border color | Text/Icon color | Pressed bg |
|---|---|---|---|---|---|
| Captura Auto | `ti-scan` / `Icons.Outlined.Search` | "CAPTURA\nAUTO" | `#0E3018` | `#22AA55` | `#0E1826` |
| Captura Manual | `ti-microphone` / `Icons.Outlined.Mic` | "CAPTURA\nMANUAL" | `#0E2040` | `#3377AA` | `#0E1826` |
| Jam 433MHz | `ti-bolt` / `Icons.Outlined.BoltOutlined` | "JAM\n433MHz" | `#302010` | `#AA8822` | `#1A1208` |
| Gravações | `ti-database` / custom vector | "GRAVAÇÕES" | `#181828` | `#4A4A7A` | `#131318` |

Tile corner radius: 8dp. Padding inside tile: 8dp. Icon 24–26dp. Text 2 lines centered below icon, 5dp gap.
Pressed state: `Modifier.clickable(indication=rememberRipple(color=Color.White.copy(alpha=0.05f)), ...)` + scale 0.96f on press.

**Status bar (bottom strip):**
- Height: 20dp, bg=`#080F1E`, horizontal padding 10dp
- Left: "WiFi" (or connection label) — 9sp muted
- Center: frequency "433.92 MHz" — 9sp, color=`#1A5A99`
- Right: uptime clock "MM:SS" — 9sp muted, updated every second via `LaunchedEffect` + `delay(1000)`

---

### 6.3 Captura Auto

**Route:** `capture_auto`
**ViewModel:** `CaptureAutoViewModel`

**UiState:**
```kotlin
sealed class CaptureAutoUiState {
    object Listening : CaptureAutoUiState()
    data class Captured(
        val syncPulse: Int,
        val bitCount: Int,
        val durationMs: Int,
        val bits: List<SignalBit>,  // SignalBit = enum { ONE, ZERO, F, X }
        val rawTimings: List<Int>
    ) : CaptureAutoUiState()
    object Saving : CaptureAutoUiState()
    data class Saved(val filename: String) : CaptureAutoUiState()
    data class Error(val msg: String) : CaptureAutoUiState()
}
```

**Layout — LISTENING state:**
```
┌─────────────────────────────────────────┐
│ ←  CAPTURA AUTO                     [•G]│
├─────────────────────────────────────────┤
│                                         │
│             📡  (pulsing, green)        │
│          À ESCUTA...  (11sp green)      │
│  Aguarda pulso de sync > 4000µs         │
│                                         │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐ │
│  │  SYNC   │  │  BITS   │  │ DURAÇÃO │ │
│  │   --    │  │   --    │  │   --    │ │
│  └─────────┘  └─────────┘  └─────────┘ │
│                                         │
├─────────────────────────────────────────┤
│ [✕ Cancelar]                            │
└─────────────────────────────────────────┘
```

**Layout — CAPTURED state:**
```
┌─────────────────────────────────────────┐
│ ←  CAPTURA AUTO                     [•G]│
├─────────────────────────────────────────┤
│  ✓ Capturado    Sync: 24099µs | 124 bits│
│  ┌─────────────────────────────────────┐│
│  │  ~~~WAVEFORM CANVAS~~~              ││  42dp high
│  └─────────────────────────────────────┘│
│  ┌─────────────────────────────────────┐│
│  │  1 X 0 F 1 1 1 1 1 X F 1 1 1 1 1 1 ││  BitChips wrapped, scrollable if needed
│  │  X F 1 1 X F 1 X 0 0 0 0 F X 0 F X ││
│  └─────────────────────────────────────┘│
├─────────────────────────────────────────┤
│ [↓ Guardar]  [▶ Replay]  [↺ Novo]       │
└─────────────────────────────────────────┘
```

**Polling/WebSocket:** While in LISTENING state, poll `GET /capture/status` every 500ms. When status returns `{ state: "captured", data: {...} }`, transition to CAPTURED.

**Pulse animation (antenna icon during LISTENING):**
```kotlin
val infiniteTransition = rememberInfiniteTransition()
val scale by infiniteTransition.animateFloat(
    initialValue = 1f, targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
        animation = tween(550, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
    )
)
val alpha by infiniteTransition.animateFloat(
    initialValue = 1f, targetValue = 0.65f,
    animationSpec = infiniteRepeatable(
        animation = tween(550, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
    )
)
// apply to icon: Modifier.scale(scale).alpha(alpha)
```

**Stat cards while LISTENING:** all 3 show `--` in muted color.
**Stat cards after CAPTURED:** Sync = green, Bits = green, Duração = green.

**"Guardar" button behavior:**
1. POST `/signals` with raw timings array
2. Also write to local Room DB + file (`/data/data/.../files/recordings/capture_XXXX.raw`)
3. Button becomes `[✓ Guardado!]` in disabled variant for 2s then reverts

**"Novo" → calls `POST /capture/reset` then re-enters LISTENING state.**

---

### 6.4 Captura Manual

**Route:** `capture_manual`
**ViewModel:** `CaptureManualViewModel`

**UiState:**
```kotlin
sealed class CaptureManualUiState {
    object Idle : CaptureManualUiState()
    data class Recording(
        val samples: Int,
        val elapsedSeconds: Float,
        val bufferPercent: Int
    ) : CaptureManualUiState()
    data class Stopped(
        val samples: Int,
        val elapsedSeconds: Float
    ) : CaptureManualUiState()
}
```

**Layout — IDLE state:**
```
┌─────────────────────────────────────────┐
│ ←  CAPTURA MANUAL                   [•] │
├─────────────────────────────────────────┤
│                                         │
│              🎙  (blue, static)         │
│            PRONTO  (11sp blue)          │
│  Grava tudo raw sem filtro de sync      │
│                                         │
│  ┌──────────┐  ┌──────────┐  ┌────────┐│
│  │ AMOSTRAS │  │ DURAÇÃO  │  │ BUFFER ││
│  │    0     │  │   0.0s   │  │   0%   ││
│  └──────────┘  └──────────┘  └────────┘│
│                                         │
├─────────────────────────────────────────┤
│ [← Voltar]           [⏺ Gravar]         │
└─────────────────────────────────────────┘
```

**Layout — RECORDING state:**
```
┌─────────────────────────────────────────┐
│ ←  CAPTURA MANUAL                   [•R]│
├─────────────────────────────────────────┤
│                                         │
│   ● A gravar raw...   (red, pulsing)    │
│                                         │
│   ▃▆▂▇▄▃▆▂▇▄▃▆▂▇▄▃   (noise bars)     │
│                                         │
│  ┌──────────┐  ┌──────────┐  ┌────────┐│
│  │ AMOSTRAS │  │ DURAÇÃO  │  │ BUFFER ││
│  │  1423    │  │  3.2s    │  │  23%   ││  ← live update every 100ms
│  └──────────┘  └──────────┘  └────────┘│
│                                         │
├─────────────────────────────────────────┤
│ [← Voltar]           [⏹ Parar]          │
└─────────────────────────────────────────┘
```

**API behavior:**
- Gravar → `POST /capture/manual/start` → start polling `GET /capture/manual/status` every 100ms for live stats
- Parar → `POST /capture/manual/stop` → get final data → transition to Stopped state with option to save

**Noise bars during RECORDING:** 16 bars, animated. Use `NoiseBarRow` component (see §4.4). Start animation when state=RECORDING, stop when STOPPED.

**BUFFER stat:** shown in amber if >60%, red if >85%.

---

### 6.5 Jam 433MHz

**Route:** `jam`
**ViewModel:** `JamViewModel`

**UiState:**
```kotlin
sealed class JamUiState {
    object Inactive : JamUiState()
    data class Active(
        val elapsedSeconds: Float,
        val pulseCount: Int
    ) : JamUiState()
}
```

**Layout:**
```
┌─────────────────────────────────────────┐
│ ←  JAM 433MHz                       [•A]│
├─────────────────────────────────────────┤
│                                         │
│          ⚡  (bolt icon, 30dp)           │
│         433.92 MHz  (20sp amber)        │
│         Inativo / Jamming...            │
│                                         │
│   ▃▆▂▇▄▃▆▂▇▄▃▆▂▇▄▃▆▂▇▄▃   (20 bars)  │  ← noise bars, full width
│                                         │
│  ┌────────────────┐  ┌────────────────┐ │
│  │    DURAÇÃO     │  │   PULSOS TX    │ │
│  │     0.0s       │  │      0         │ │
│  └────────────────┘  └────────────────┘ │
│                                         │
├─────────────────────────────────────────┤
│ [← Voltar]    [⚡ Iniciar Jam] or [⏹]   │
└─────────────────────────────────────────┘
```

**State transitions:**
- INACTIVE: bolt icon static amber (`#AA7711`), subtitle "Inativo" dim amber, noise bars dim/frozen, StatusDot=Amber, TX LED off
- ACTIVE: bolt icon pulsing animation (same as antenna pulse), subtitle "Jamming..." red (`#EE5555`), StatusDot=Red, noise bars animated amber, TX LED blinking amber

**Pulsos TX:** increments by random 20–85 every 100ms (simulated; real value from `GET /jam/status`)
**Duração:** ticking every 100ms

**Back while ACTIVE:** shows an `AlertDialog`:
> "Jam ativo. Parar antes de sair?"
> [Cancelar] [Parar e Sair]

---

### 6.6 Gravações

**Route:** `recordings`
**ViewModel:** `RecordingsViewModel`

**UiState:**
```kotlin
data class RecordingsUiState(
    val recordings: List<Recording> = emptyList(),
    val isLoading: Boolean = false
)

data class Recording(
    val id: String,
    val filename: String,
    val bitCount: Int,
    val syncPulse: Int,
    val capturedAt: LocalDateTime,
    val fileSize: Long
)
```

**Layout:**
```
┌─────────────────────────────────────────┐
│ ←  GRAVAÇÕES                  3 ficheiros│
├─────────────────────────────────────────┤
│  ┌───────────────────────────────────┐  │
│  │ 📄  portao_garagem_01.raw  [▶][🗑]│  │
│  │     124 bits · Sync 24099µs · ... │  │
│  └───────────────────────────────────┘  │
│  ┌───────────────────────────────────┐  │
│  │ 📄  portao_garagem_02.raw  [▶][🗑]│  │
│  │     124 bits · Sync 24098µs · ... │  │
│  └───────────────────────────────────┘  │
│  ...                                    │
├─────────────────────────────────────────┤
│ [← Voltar]                              │
└─────────────────────────────────────────┘
```

**Empty state:**
```
             💾
     Nenhuma gravação
     Captura um sinal primeiro
```
Center of body, icon 28dp muted blue, text 10sp muted.

**LazyColumn** with `verticalArrangement = 5.dp` item spacing.

**Delete behavior:**
1. Tap trash icon → `AlertDialog` "Eliminar gravação?" [Cancelar] [Eliminar]
2. On confirm: animate row out (alpha 0, scaleY 0.8, 250ms), then remove from list + DB + API call `DELETE /signals/{id}`
3. Update count badge in toolbar

**Play button → navigate to `replay/{filename}?id={id}`**

**On enter:** `LaunchedEffect(Unit) { viewModel.loadRecordings() }` — loads from Room DB + syncs with `GET /signals` if connected.

---

### 6.7 Replay

**Route:** `replay/{filename}`
**ViewModel:** `ReplayViewModel`
**Args:** `filename: String`, `recordingId: String`

**UiState:**
```kotlin
sealed class ReplayUiState {
    object Idle : ReplayUiState()
    data class Transmitting(
        val currentRep: Int,
        val totalReps: Int = 5,
        val progressFraction: Float
    ) : ReplayUiState()
    data class Done(val repsCompleted: Int) : ReplayUiState()
    data class Error(val msg: String) : ReplayUiState()
}
```

**Layout:**
```
┌─────────────────────────────────────────┐
│ ←  REPLAY                          [•] │
├─────────────────────────────────────────┤
│  portao_garagem_01.raw  (9sp blue-dim)  │
│                                         │
│  ┌─────────────────────────────────────┐│
│  │  ~~~WAVEFORM CANVAS (blue)~~~       ││  42dp
│  └─────────────────────────────────────┘│
│                                         │
│  ┌────────────────┐  ┌────────────────┐ │
│  │  REPETIÇÕES    │  │    ESTADO      │ │
│  │    0 / 5       │  │   Aguardar     │ │
│  └────────────────┘  └────────────────┘ │
│                                         │
│  [████████░░░░░░░░]  (progress bar)     │
│                                         │
├─────────────────────────────────────────┤
│ [← Voltar]     [▶ Transmitir x5]        │
└─────────────────────────────────────────┘
```

**Progress bar:** width=full, height=4dp, radius=2dp, bg=`#09111E`, fill=blue, animates as reps complete.

**Transmit x5 flow:**
1. `POST /replay/{id}?reps=5`
2. Poll `GET /replay/status` every 350ms
3. On each rep completion: update `currentRep`, animate progress bar fraction
4. StatusDot → Green during TX, TX LED blinks blue
5. On completion: button text changes to "↺ Repetir", StatusDot → Off
6. `DONE` state: "Estado" card shows "Concluído!" in green

**ESTADO stat card colors:**
- "Aguardar" → blue
- "TX..." → green
- "Concluído!" → green
- "Erro" → red

---

## 7. Network Layer

### 7.1 Configuration

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideRetrofit(prefs: SharedPreferences): Retrofit {
        val baseUrl = prefs.getString("esp_ip", "http://192.168.4.1") + "/"
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient.Builder()
                .connectTimeout(3, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build())
            .build()
    }
}
```

The IP is configurable via a Settings screen (long-press on toolbar title in Menu, or a dedicated settings gear). Default: `192.168.4.1` (ESP32 AP mode) or any LAN IP.

### 7.2 API Endpoints

```kotlin
interface RfApiService {

    // ── Device status ────────────────────────────────────────────
    @GET("status")
    suspend fun getStatus(): DeviceStatusResponse
    // Returns: { connected: bool, frequency: "433.92", uptime_s: int, mode: "idle|capturing|jamming" }

    // ── Capture Auto ─────────────────────────────────────────────
    @POST("capture/start")
    suspend fun startCapture(): BaseResponse

    @GET("capture/status")
    suspend fun getCaptureStatus(): CaptureStatusResponse
    // Returns: { state: "listening|captured|error", sync_us: int, bit_count: int,
    //            duration_ms: int, timings: [int], bits: ["1","0","F","X"] }

    @POST("capture/reset")
    suspend fun resetCapture(): BaseResponse

    // ── Capture Manual ───────────────────────────────────────────
    @POST("capture/manual/start")
    suspend fun startManualCapture(): BaseResponse

    @GET("capture/manual/status")
    suspend fun getManualStatus(): ManualStatusResponse
    // Returns: { samples: int, elapsed_ms: int, buffer_percent: int }

    @POST("capture/manual/stop")
    suspend fun stopManualCapture(): ManualResultResponse

    // ── Signals / Recordings ─────────────────────────────────────
    @GET("signals")
    suspend fun listSignals(): List<SignalResponse>

    @POST("signals")
    suspend fun saveSignal(@Body body: SaveSignalRequest): SaveSignalResponse
    // Body: { filename: string, sync_us: int, bit_count: int, timings: [int] }

    @DELETE("signals/{id}")
    suspend fun deleteSignal(@Path("id") id: String): BaseResponse

    // ── Replay ───────────────────────────────────────────────────
    @POST("replay/{id}")
    suspend fun triggerReplay(
        @Path("id") id: String,
        @Query("reps") reps: Int = 5
    ): BaseResponse

    @GET("replay/status")
    suspend fun getReplayStatus(): ReplayStatusResponse
    // Returns: { state: "idle|transmitting|done|error", current_rep: int, total_reps: int }

    // ── Jam ──────────────────────────────────────────────────────
    @POST("jam/start")
    suspend fun startJam(): BaseResponse

    @POST("jam/stop")
    suspend fun stopJam(): BaseResponse

    @GET("jam/status")
    suspend fun getJamStatus(): JamStatusResponse
    // Returns: { active: bool, elapsed_ms: int, pulse_count: int }
}
```

### 7.3 Polling Strategy

Use `flow { while(isActive) { emit(api.call()); delay(intervalMs) } }` in the repository.

| Screen | Endpoint | Interval |
|---|---|---|
| Menu | `/status` | 2000ms |
| Capture Auto (listening) | `/capture/status` | 500ms |
| Capture Manual (recording) | `/capture/manual/status` | 100ms |
| Jam (active) | `/jam/status` | 100ms |
| Replay (transmitting) | `/replay/status` | 350ms |

Cancel the flow with `viewModelScope` — it cancels automatically when ViewModel is cleared.

### 7.4 Error Handling

All API calls wrapped in `try/catch`. On failure:
- Connection refused / timeout → show a snackbar "Sem ligação ao dispositivo" with Retry action
- HTTP 4xx/5xx → show error message from response body
- During capture: transition to `Error` state, show "Erro na captura" with retry option

---

## 8. Local Storage

### 8.1 Room Database

```kotlin
@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey val id: String,           // UUID
    val filename: String,
    val bitCount: Int,
    val syncPulse: Int,
    val capturedAt: Long,                 // epoch millis
    val filePath: String,                 // absolute path to .raw file
    val fileSize: Long
)

@Dao
interface RecordingDao {
    @Query("SELECT * FROM recordings ORDER BY capturedAt DESC")
    fun getAllFlow(): Flow<List<RecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(r: RecordingEntity)

    @Delete
    suspend fun delete(r: RecordingEntity)

    @Query("DELETE FROM recordings WHERE id = :id")
    suspend fun deleteById(id: String)
}
```

### 8.2 Raw File Storage

Raw timings stored as binary int array in `context.filesDir/recordings/{filename}.raw`.
Format: first 4 bytes = count N, then N×4 bytes (int32 LE) = timing values in µs.

```kotlin
suspend fun saveRawFile(filename: String, timings: List<Int>): File {
    val dir = File(context.filesDir, "recordings").also { it.mkdirs() }
    val file = File(dir, "$filename.raw")
    file.outputStream().use { out ->
        val buf = ByteBuffer.allocate(4 + timings.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(timings.size)
        timings.forEach { buf.putInt(it) }
        out.write(buf.array())
    }
    return file
}
```

---

## 9. LED Indicators (Toolbar)

Three dots shown in the top-right of every screen (except splash).

```
PWR ●   RX ●   TX ●
```

These are `StatusDot` composables of 7dp each, with 8dp spacing.

| LED | Color when ON | Blinks? | Trigger |
|---|---|---|---|
| PWR | `#22DD22` | No | Always on |
| RX | `#22CC77` | Yes (500ms toggle) | While in LISTENING or RECORDING state |
| TX | `#FF8822` | Yes (130ms toggle) | While TRANSMITTING or JAMMING |
| TX | `#3377EE` | Yes (380ms toggle) | During REPLAY |

Blink implementation: `LaunchedEffect(isActive) { while(isActive) { ledOn=!ledOn; delay(intervalMs) } }`

---

## 10. Animations Summary

| Animation | Target | Type | Duration | Easing |
|---|---|---|---|---|
| Pulse (antenna/bolt) | `scale` 1.0→1.25, `alpha` 1.0→0.65 | infiniteRepeatable Reverse | 550ms each way | FastOutSlowIn |
| Noise bars height | `scaleY` 0.25→1.0 | infiniteRepeatable Reverse per bar | 70–140ms (random) | LinearEasing |
| Splash progress bar | `width` 0→170dp | tween | 2200ms | LinearEasing |
| Replay progress bar | `fraction` 0→1 | animateFloatAsState | 300ms per step | LinearEasing |
| Row delete | `alpha` 1→0, `scaleY` 1→0.8 | tween | 250ms | EaseOut |
| Button press | `scale` 1→0.96, `alpha` 1→0.7 | spring | 80ms | — |
| Screen transition | none (cut) | — | — | — |

---

## 11. Settings Screen (minimal)

Accessible via long-press on toolbar title in Menu, or an icon in toolbar:

```
┌─────────────────────────────────────────┐
│ ←  CONFIGURAÇÃO                         │
├─────────────────────────────────────────┤
│  IP do dispositivo:                     │
│  [________________________]             │
│  Ex: 192.168.4.1 (AP) ou 192.168.1.x   │
│                                         │
│  Modo de ligação:                       │
│  [● WiFi]  [ Serial (futuro)]           │
│                                         │
│  [Guardar]  [Testar ligação]            │
└─────────────────────────────────────────┘
```

Stored in `SharedPreferences`. "Testar ligação" calls `GET /status` and shows result inline.

---

## 12. Dependency Versions (build.gradle)

```kotlin
dependencies {
    implementation("androidx.compose.ui:ui:1.6.0")
    implementation("androidx.compose.material3:material3:1.2.0")  // used minimally
    implementation("androidx.navigation:navigation-compose:2.7.6")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("com.google.dagger:hilt-android:2.50")
    ksp("com.google.dagger:hilt-android-compiler:2.50")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}
```

---

## 13. AndroidManifest Permissions

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
<!-- No Bluetooth, no location — WiFi only -->
```

---

## 14. Quick Implementation Order

1. Design system (`RfColors`, `RfType`, `RfTokens`) in `ui/theme/`
2. Reusable components (`RfToolbar`, `StatCard`, `RfButton`, `WaveformCanvas`, `NoiseBarRow`, `BitChip`, `RecordingRow`)
3. Navigation graph skeleton (all routes, empty screens)
4. Splash screen (pure UI)
5. Menu screen (UI + basic ViewModel with fake data)
6. Capture Auto (full flow — most complex)
7. Capture Manual
8. Jam
9. Recordings list + local Room DB
10. Replay
11. Network layer (Retrofit) — swap fake data for real API calls
12. Settings screen + IP configuration
13. LED animations + connection state propagation