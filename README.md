# NetPulse SNR - Signal & Speed Optimizer 🚀

**Developed by Thushar K H**  
*BCA with AI, Big Data Analysis and Cyber Security*  
📸 **Instagram**: [`@_7hushar_`](https://instagram.com/_7hushar_)  
✉️ **Email**: `thushar2132l@gmail.com`

NetPulse SNR is a high-performance Android utility app engineered to solve the most common internet speed and buffering problems by measuring **true Signal-to-Noise Ratio (SNR)** rather than misleading "signal bars".

---

## 🌟 Key Features

### 1. 📡 Live SNR Sweet-Spot Walking Radar (Core Innovation)
- **Accurate Real-Time SNR Tracking**:
  - **4G LTE**: Directly extracts `CellSignalStrengthLte.getRssnr()` in decibels ($\text{dB}$).
  - **5G NR**: Measures `CellSignalStrengthNr.getSinr()` (Signal-to-Interference-plus-Noise Ratio).
  - **Wi-Fi**: Computes dynamic SNR against environmental thermal noise floor ($\text{SNR} = \text{RSSI} - (-95\text{ dBm})$).
- **Walking Mode**: Live updating dial & radar (refreshes at 1 Hz) with sweet-spot haptic pulse alerts when moving into peak SNR zones ($> 13\text{ dB}$).
- **Session Peak Recorder**: Remembers the highest SNR spot found in your room or office so you know exactly where to sit for maximum speed.

### 2. 🛡️ Crowd Turbo Shield (Anti-Congestion Airtime Priority)
- **Live Spectrum Congestion Meter**: Real-time calculation ($0\%\text{ to }100\%$) based on carrier **RSRQ**, **packet queue jitter**, and radio traffic load in crowded places (stadiums, malls, concerts, airports).
- **1-Tap Anti-Crowd Pipeline**:
  1. **Carrier Socket Refresh**: Flushes stale connection pools deprioritized by congested cell towers.
  2. **DoH Port 443 Tunneling**: Bypasses congested local carrier UDP port 53 DNS bottlenecks.
  3. **Parallel Airtime Hold**: Locks 6–8 multiplexed keep-alive sockets onto the tower scheduler so the cell tower's Physical Resource Block (PRB) scheduler prioritizes your phone over idle devices.
  4. **Bufferbloat Clamping**: Minimizes queue lag to eliminate hanging web pages.

### 3. 🚨 Anti-Jammer Spectrum Shield & Escape Suite (College/Campus Defense)
- **RF Jammer Signature Detector**: Real-time heuristic monitoring for artificial electromagnetic hash and carrier collapse (RSRQ $\le -17\text{ dB}$, $\text{SNR} \le -5\text{ dB}$ with active RF field).
- **Why College Jammers Can Be Bypassed**:
  1. **5 GHz Wi-Fi Immunity**: Institutional jammers only blast noise on $2.4\text{ GHz}$. Jamming $5\text{ GHz}$ requires $10\times$ more wattage and would knock out the college's own staff/wired AP network.
  2. **Force 5G Standalone (NR Only)**: Standard jammers only target $2\text{G}/3\text{G}/4\text{G}$ ($800–2300\text{ MHz}$) and lack $3.5\text{ GHz N78}$ microwave heads. Forcing **NR Only** via the integrated Radio Engineering Menu bypasses $4\text{G}$ jammers completely!
  3. **Perimeter Escape Radar**: Uses the Inverse-Square Law ($P \propto 1/d^2$) to calculate noise delta as you walk, directing you toward the building perimeter and windows where SNR breaks through.
  4. **VoWiFi (Wi-Fi Calling)**: Routes carrier phone calls over $5\text{ GHz}$ Wi-Fi even when cellular SIM has "No Service".

### 4. ⚡ Internet Speed Booster
- **DNS Benchmark & Fast Switching**: Probes live query latency to Cloudflare (`1.1.1.1`), Google (`8.8.8.8`), Quad9 (`9.9.9.9`), and OpenDNS, highlighting the fastest server.
- **Radio Socket Flush**: Cleans stale OS connection pools and prompts fresh tower handshakes.
- **Wi-Fi Channel & Band Advisor**: Detects if you are bottlenecked on a congested $2.4\text{ GHz}$ band when $5\text{ GHz}$ is available.
- **1-Click Private DNS Settings**: Direct intent shortcut to Android network settings.

### 4. ⏱️ Accurate Speed & Latency Test
- **Ping & Jitter**: Multi-sample ICMP/HTTP edge socket response measurement.
- **Download Test**: Multi-stream bandwidth throughput test up to $150+\text{ Mbps}$ with smooth speedometer gauge.
- **Upload Test**: Upstream payload throughput measurement.
- **Capability Verdict**: Instant ratings for 4K UHD streaming, low-latency online gaming, and video meetings.

### 4. ⚙️ Upgraded Settings & Customization Suite
- **SNR Radar Tuning**:
  - Configurable sampling refresh rate (**500 ms**, **1.0 s**, **2.0 s** Battery Saver).
  - Built-in **Geiger-Counter Audio Mode 🔊** (frequency of clicks increases as you approach sweet spots).
  - Custom sweet-spot haptic vibration trigger threshold ($+10\text{ dB}$, $+13\text{ dB}$, $+16\text{ dB}$).
  - Environmental noise floor calibration (Urban $-90\text{ dBm}$, Default $-95\text{ dBm}$, Rural $-100\text{ dBm}$).
- **Speed Test Tuning**:
  - Units switcher (**$\text{Mbps}$**, **$\text{MB/s}$**, **$\text{Kbps}$**).
  - **Data Saver Mode (Lite Test)**: Uses $8\text{ MB}$ payload instead of $25\text{ MB}$ for limited mobile plans.
  - Configurable ping probe counts (3, 5, 10 probes).
- **Booster & DNS Presets**:
  - Preferred DNS switcher with 1-tap hostname copy (**Cloudflare**, **Google**, **Quad9**, **AdGuard**).
  - Auto-flush connection socket pool on application launch.
- **Developer Profile & Diagnostics**:
  - **Engineered by Thushar K H** profile showcase.
  - Reset session peak SNR records.
  - 1-click **Share Network Diagnostics Report** via WhatsApp / System share sheet.

### 5. 🎨 Developed by Thushar K H Branding
- **Animated Splash Screen**: Features glowing antenna radar emblem and prominent *"Developed by Thushar K H"* attribution.
- **Interactive Developer Header**: Persistent header in all tabs with quick ⚙️ settings shortcut and "About NetPulse" developer modal dialog.

---

## 🛠️ Tech Stack & Architecture
- **Language**: Kotlin 2.0
- **UI Toolkit**: Jetpack Compose + Material 3 (Custom Cyberpunk / Neon Dark Theme)
- **Architecture**: MVVM with Coroutines & StateFlow
- **Radio Telemetry**: Android `TelephonyManager`, `CellInfoLte`, `CellInfoNr`, `WifiManager`
- **Networking**: OkHttp 4.12
- **Minimum SDK**: Android 8.0 (API 26)
- **Target SDK**: Android 15 (API 35)

---

## 🚀 How to Run in Android Studio

1. Open **Android Studio**.
2. Click **Open** (or `File > Open...`).
3. Navigate to:
   ```
   C:\Users\Thushar\.gemini\antigravity\scratch\NetPulseApp
   ```
4. Click **OK** to open the project.
5. Android Studio will automatically sync the Gradle configuration.
6. Connect your Android phone via USB (with Developer Options & USB Debugging enabled) or start an Android Emulator.
7. Click the green **Run ▶** button to install and launch **NetPulse SNR**!

---

## 📱 Pre-built Android APK
- Download and install **`Net_Pulse_1.apk`** directly from the root of this repository (Android 8.0+ / API 26+).
