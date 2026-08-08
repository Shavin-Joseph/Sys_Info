# KWAS SysLens (v1.0.0)

**KWAS SysLens** is a professional-grade, ultra-transparent system diagnostics tool developed by **KWAS Technologies**. Designed with a classic "Swiss-style" minimalist aesthetic, it provides extreme transparency into the inner workings of Android devices, surfacing low-level hardware parameters and "ultra-hidden" kernel metrics that are typically inaccessible to standard users.

---

## 🌟 Key Features

### 🛡️ Expert Tools & Security
A specialized suite for power users and developers:
- **Root & Bootloader**: Instant detection of root binary presence and bootloader lock status.
- **Hidden System Menus**: Direct shortcuts to the "Radio Info" menu (`*#*#4636#*#*`) for forcing 5G/LTE and advanced network configurations.
- **System Shortcuts**: One-tap access to Developer Options and Usage Statistics.

### 🔍 Extreme System Transparency
KWAS SysLens parses deep into the Linux kernel interfaces (`/proc`) to provide raw, high-fidelity data:
- **Expert Insights**: Every section includes professional tips to help you interpret complex metrics like CPU load averages and context switches.
- **Processor Diagnostics**: Real-time load averages, task-switching activity, and exhaustive CPU flag mapping.
- **Memory (RAM) Analysis**: Detailed breakdown including virtual memory (VM) page fault statistics.

### 📶 Ultra Network Suite
- **Full Transparency**: SSID, BSSID, Signal Strength (RSSI), and precise Link Speeds.
- **Global Updates**: Integrated GitHub release tracking to ensure you always have the latest diagnostic engine.

### 🔋 Power & Storage Auditing
- **Battery Health**: Real-time current discharge (mA), charge counter, voltage, and calculated mAh capacity.
- **Partition Table**: Complete list of internal mount points, block devices, and filesystem types (ext4, f2fs, etc.).

### 🏛️ Classic Professional UI
- **Eye-Comfort Design**: A neutral, grayscale palette optimized for professional use without eye strain.
- **Precision Typography**: Rigid alignment using Monospace fonts for technical data to ensure perfect character-level clarity.
- **Minimalist Aesthetic**: Focus on content hierarchy and high-density information display.

---

## 🛠️ Technical Architecture

- **UI Framework**: Jetpack Compose (Material 3)
- **Language**: 100% Kotlin
- **Architecture**: MVVM (Model-View-ViewModel) with Kotlin Coroutines and StateFlow for reactive data updates.
- **Data Layer**: Direct low-level file parsing of `/proc` filesystem and Android System Properties (`getprop`).
- **Minimum SDK**: Android 7.0 (API 24)
- **Target SDK**: Android 15 (API 37)

---

## 📦 Permissions Used
KWAS SysLens requires the following permissions solely for local diagnostic purposes:
- `ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION`: To retrieve Wi-Fi SSID and signal details.
- `ACCESS_WIFI_STATE` & `ACCESS_NETWORK_STATE`: To audit network connectivity.
- `READ_PHONE_STATE`: To identify mobile network operator details.

*Note: No data is ever transmitted externally. All processing is strictly local.*

---

## 🏢 About KWAS Technologies
**KWAS SysLens** is a product of **KWAS Technologies**, dedicated to building precision utility tools for the modern digital era.

- **Website**: [www.kwas.tech](https://www.kwas.tech)
- **Support**: [info@kwas.tech](mailto:info@kwas.tech)
- **Developer**: KWAS Technologies

---

## 🚀 Release Information
- **Current Version**: 1.0.0
- **Release Date**: August 2026
- **Status**: Google Play Store Ready

---
© 2026 KWAS Technologies. All rights reserved.
