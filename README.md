# 🪔 Namma Santhe Ledger

### _ನಮ್ಮ ಸಂತೆ ಲೆಡ್ಜರ್ — The Digital Khata for Every Village Vendor_

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/Database-Room%20DB-FF6F00?style=for-the-badge&logo=sqlite&logoColor=white"/>
  <img src="https://img.shields.io/badge/Architecture-MVVM-E65100?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/Min%20SDK-24-1B5E20?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge"/>
</p>

---

## 📖 Project Description

Every Thursday, the Santhe (weekly village market) comes alive. Across Karnataka's towns and rural belts — from Tumkur to Hassan, Raichur to Mysuru — thousands of small vendors set up their stalls at sunrise. They sell vegetables, bangles, street snacks, coconuts, fabrics, and a hundred other essentials. Transactions happen fast, customers are regulars, and trust runs deep.

But that trust creates a quiet problem.

**Udari** — the local word for credit — is the backbone of rural commerce. A regular customer buys ₹200 worth of tomatoes but has only ₹100 today. "Write it down, I'll pay next week." The vendor nods and pulls out a worn pocket diary. A scrawled name. An amount. Sometimes a date. Sometimes not.

By the end of the market day, that diary has twenty such entries. By the end of the month, the vendor has lost track of who owes what. Some customers genuinely forget. Some don't. The vendor — already operating on thin margins — silently absorbs the loss. Not from naivety, but from the lack of a better tool.

**Namma Santhe Ledger** is that better tool.

It is a hyper-focused, offline-first Android application that replaces the pocket diary with a digital khata that any vendor can use — even with limited smartphone experience. The interface is designed for speed: adding an Udari entry takes two taps and five seconds. The app speaks Kannada natively. It runs entirely without internet. And at the end of every market day, it tells the vendor exactly how much they sold, how much they collected, and how much is still owed — clearly, instantly, in numbers they can trust.

This is not a generic accounting app. It is built for one specific person: the woman selling vegetables under a tarpaulin in the Channarayapatna Santhe, the man running a bangle stall in the Mandya market, the snack vendor who has been coming to the same spot every Saturday for fifteen years. It is built for their reality, their language, and their pace.

---

## ✨ Features

### Core Functionality

| Feature                 | Description                                                               |
| ----------------------- | ------------------------------------------------------------------------- |
| ⚡ Quick Entry          | Add Udari or record a payment in 2 steps — customer select → amount entry |
| 🔢 Numeric Keypad       | Large, haptic-feedback keypad optimised for fast field entry              |
| 📒 Customer Ledger      | Full transaction history per customer with running balance                |
| 🔍 Searchable Customers | Real-time search by customer name across the entire ledger                |
| 📊 Daily Summary        | Today's total sales, amount collected, and pending dues at a glance       |
| 💬 WhatsApp Reminder    | One-tap reminder message sent directly to a customer via WhatsApp         |
| 🌐 Bilingual UI         | Full Kannada (ಕನ್ನಡ) and English language support                         |
| 📴 Offline-First        | 100% local storage — works without any internet connection                |

### Business Intelligence

- **Total Outstanding Dashboard** — visible the moment you open the app
- **Net Balance per Customer** — instantly know if a customer has dues or is settled
- **Transaction Timeline** — scrollable history grouped by date with coloured indicators
- **Daily Profit View** — understand your market day in one screen

### Vendor-First UX

- Saffron and green colour palette — culturally rooted, high contrast
- Large touch targets — designed for use at a busy stall, often with one hand
- Kannada string resources — auto-switches when device language is set to ಕನ್ನಡ
- Seed data on first launch — so vendors immediately understand how the app works

---

## 🏗️ Architecture & Tech Stack

Namma Santhe Ledger follows **Clean Architecture** principles with the **MVVM pattern**, ensuring a clear separation between data, business logic, and presentation layers.

```
┌─────────────────────────────────────────────┐
│              UI Layer (Compose)             │
│  HomeScreen · QuickEntry · Ledger · Summary │
└───────────────────┬─────────────────────────┘
                    │ observes StateFlow
┌───────────────────▼─────────────────────────┐
│           ViewModel Layer (Hilt)            │
│  HomeVM · EntryVM · CustomerVM · SummaryVM  │
└───────────────────┬─────────────────────────┘
                    │ calls suspend functions
┌───────────────────▼─────────────────────────┐
│         Repository (LedgerRepository)       │
│      Maps entities ↔ domain models          │
└───────────────────┬─────────────────────────┘
                    │ queries/inserts
┌───────────────────▼─────────────────────────┐
│           Room DB (SantheDatabase)          │
│   CustomerEntity · TransactionEntity        │
│   CustomerDao · TransactionDao              │
└─────────────────────────────────────────────┘
```

### Technology Decisions

| Component    | Technology                              | Why                                            |
| ------------ | --------------------------------------- | ---------------------------------------------- |
| Language     | **Kotlin**                              | Concise, null-safe, coroutine-native           |
| UI           | **Jetpack Compose + Material 3**        | Declarative, fast iteration, modern Android    |
| Architecture | **MVVM + Repository**                   | Testable, separation of concerns               |
| DI           | **Hilt (Dagger)**                       | Compile-time verified, Android lifecycle-aware |
| Database     | **Room DB**                             | Type-safe SQLite, Flow support out of the box  |
| Async        | **Coroutines + Flow**                   | Reactive UI updates without boilerplate        |
| Navigation   | **Navigation Compose**                  | Type-safe routes, back-stack management        |
| Build        | **Gradle Kotlin DSL + Version Catalog** | Reproducible, readable dependency management   |

---

## 📁 Project Structure

```
app/src/main/
├── kotlin/com/namma/santhe/
│   ├── SantheApp.kt                    # @HiltAndroidApp Application class
│   ├── MainActivity.kt                 # Single activity host
│   │
│   ├── di/
│   │   └── AppModule.kt               # Hilt module — DB, DAOs, Repository
│   │
│   ├── data/
│   │   ├── db/
│   │   │   ├── SantheDatabase.kt      # Room DB + seed data callback
│   │   │   ├── entity/
│   │   │   │   ├── CustomerEntity.kt
│   │   │   │   └── TransactionEntity.kt
│   │   │   └── dao/
│   │   │       ├── CustomerDao.kt
│   │   │       └── TransactionDao.kt
│   │   ├── model/
│   │   │   ├── Customer.kt            # Domain model
│   │   │   ├── Transaction.kt         # Domain model
│   │   │   └── DailySummary.kt        # Aggregated summary model
│   │   └── repository/
│   │       └── LedgerRepository.kt
│   │
│   ├── ui/
│   │   ├── theme/
│   │   │   ├── Color.kt               # Saffron + Green palette
│   │   │   ├── Theme.kt
│   │   │   └── Type.kt                # Noto Sans Kannada typography
│   │   ├── navigation/
│   │   │   └── NavGraph.kt            # All screen routes
│   │   ├── screens/
│   │   │   ├── home/
│   │   │   │   ├── HomeScreen.kt
│   │   │   │   └── HomeViewModel.kt
│   │   │   ├── entry/
│   │   │   │   ├── QuickEntryScreen.kt
│   │   │   │   └── EntryViewModel.kt
│   │   │   ├── customer/
│   │   │   │   ├── CustomerLedgerScreen.kt
│   │   │   │   └── CustomerViewModel.kt
│   │   │   └── summary/
│   │   │       ├── DailySummaryScreen.kt
│   │   │       └── SummaryViewModel.kt
│   │   └── components/
│   │       ├── NumericKeypad.kt        # Reusable large-key keypad
│   │       ├── CustomerCard.kt
│   │       ├── TransactionItem.kt
│   │       └── DueBadge.kt
│   │
│   └── util/
│       └── WhatsAppHelper.kt          # wa.me deep link builder
│
├── res/
│   ├── values/strings.xml             # English strings
│   ├── values-kn/strings.xml          # Kannada strings
│   └── font/                          # Noto Sans Kannada
│
└── AndroidManifest.xml
```

---

## 🗃️ Database Schema

### `customers` table

| Column      | Type       | Description                    |
| ----------- | ---------- | ------------------------------ |
| `id`        | INTEGER PK | Auto-generated                 |
| `name`      | TEXT       | Customer full name             |
| `phone`     | TEXT       | 10-digit mobile (for WhatsApp) |
| `createdAt` | INTEGER    | Epoch millis of first entry    |

### `transactions` table

| Column       | Type       | Description                                             |
| ------------ | ---------- | ------------------------------------------------------- |
| `id`         | INTEGER PK | Auto-generated                                          |
| `customerId` | INTEGER FK | References `customers.id` (CASCADE DELETE)              |
| `amount`     | REAL       | Transaction amount in ₹                                 |
| `type`       | TEXT       | `"UDARI"` (credit given) or `"PAYMENT"` (cash received) |
| `note`       | TEXT       | Optional item description                               |
| `date`       | INTEGER    | Epoch millis of transaction                             |

**Net Balance formula:** `SUM(UDARI amounts) - SUM(PAYMENT amounts)` per customer

---

## 🚀 Installation & Setup Guide

### Prerequisites

Before you begin, ensure the following are installed on your development machine:

| Tool               | Version                          | Download                                                             |
| ------------------ | -------------------------------- | -------------------------------------------------------------------- |
| **Android Studio** | Hedgehog (2023.1.1) or newer     | [developer.android.com/studio](https://developer.android.com/studio) |
| **JDK**            | 17 (bundled with Android Studio) | Included in Android Studio                                           |
| **Android SDK**    | API 34 (Android 14)              | Via SDK Manager in Android Studio                                    |
| **Git**            | Any recent version               | [git-scm.com](https://git-scm.com)                                   |
| **Kotlin**         | 1.9.22 (managed by Gradle)       | Auto-downloaded                                                      |

> **Note for Windows users:** Ensure `ANDROID_HOME` and `JAVA_HOME` environment variables are set correctly. Android Studio's setup wizard handles this automatically.

---

### Step 1 — Clone the Repository

```bash
git clone https://github.com/your-org/namma-santhe-ledger.git
cd namma-santhe-ledger
```

---

### Step 2 — Open in Android Studio

1. Launch **Android Studio**
2. Click **File → Open**
3. Navigate to the cloned `namma-santhe-ledger` folder and click **OK**
4. Wait for the **Gradle sync** to complete (this may take 2–5 minutes on first run as dependencies download)
5. You will see a "Gradle sync finished" message in the bottom status bar

> If Gradle sync fails, go to **File → Invalidate Caches / Restart → Invalidate and Restart**

---

### Step 3 — Configure an Emulator or Physical Device

#### Option A — Android Emulator (Recommended for Development)

1. In Android Studio, click **Tools → Device Manager**
2. Click **Create Device**
3. Select **Pixel 6** (or any device with API 24+)
4. Choose system image: **API 34 (Android 14) — x86_64**
5. Click **Finish** — the AVD will be created
6. Click the **▶ Play** button next to your new AVD to start it

#### Option B — Physical Android Device

1. On your Android phone: go to **Settings → About Phone**
2. Tap **Build Number** seven times to enable Developer Options
3. Go to **Settings → Developer Options → Enable USB Debugging**
4. Connect your phone via USB cable
5. Accept the "Allow USB debugging?" prompt on your phone
6. Your device should appear in the Android Studio device dropdown

---

### Step 4 — Build and Run

#### Via Android Studio (GUI)

1. Select your target device from the toolbar dropdown
2. Click the **▶ Run** button (or press `Shift + F10`)
3. Android Studio will build the APK and install it on your device/emulator
4. The app will launch automatically showing the Home screen with seed data

#### Via Command Line

```bash
# Debug build
./gradlew assembleDebug

# Install directly to connected device
./gradlew installDebug

# Run all unit tests
./gradlew test

# Run instrumented (on-device) tests
./gradlew connectedAndroidTest

# Build release APK (requires keystore — see Release Build section)
./gradlew assembleRelease
```

The debug APK will be generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

---

### Step 5 — Verify the Installation

Once the app launches, confirm these work correctly:

- [ ] Home screen shows 3 seed customers (Raju, Savitha, Manjunath) with their due amounts
- [ ] Total Outstanding card at the top shows a non-zero amount
- [ ] Tapping the `+` FAB opens the Quick Entry screen
- [ ] Entering ₹100 and tapping "Add Udari" updates the customer's balance immediately
- [ ] Customer name search filters the list in real-time
- [ ] Tapping the bar chart icon opens Daily Summary
- [ ] Tapping a customer opens their full transaction ledger

---

## 🏭 Release Build (APK for Distribution)

### Generate a Signing Keystore

```bash
keytool -genkey -v \
  -keystore santhe_release.jks \
  -alias santhe_key \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Follow the prompts to set a password and fill in your details.

### Configure Signing in `app/build.gradle.kts`

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("santhe_release.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = "santhe_key"
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
```

### Build the Signed APK

```bash
KEYSTORE_PASSWORD=yourpassword KEY_PASSWORD=yourpassword ./gradlew assembleRelease
```

The signed APK will be at:

```
app/build/outputs/apk/release/app-release.apk
```

---

## 🌐 Enabling Kannada Language

The app automatically switches to Kannada (ಕನ್ನಡ) when the device language is set to Kannada.

**To test Kannada on an emulator:**

1. Go to **Settings → System → Language & Input → Languages**
2. Tap **Add a language → Kannada (ಕನ್ನಡ)**
3. Drag Kannada to the top of the list
4. Relaunch the app — all labels will appear in Kannada

---

## 🧪 Running Tests

```bash
# Unit tests (no device needed)
./gradlew test

# Specific test class
./gradlew test --tests "com.namma.santhe.HomeViewModelTest"

# Instrumented tests (requires emulator or device)
./gradlew connectedAndroidTest

# Test coverage report
./gradlew jacocoTestReport
# Report generated at: app/build/reports/jacoco/jacocoTestReport/html/index.html
```

### Test Coverage

| Test File              | Type         | What it Tests                         |
| ---------------------- | ------------ | ------------------------------------- |
| `CustomerDaoTest`      | Instrumented | DB insert, search, balance queries    |
| `LedgerRepositoryTest` | Unit         | Repository logic with fake DAOs       |
| `HomeViewModelTest`    | Unit         | Search filtering, StateFlow emissions |

---

## 📱 Supported Devices

| Requirement     | Minimum               | Recommended     |
| --------------- | --------------------- | --------------- |
| Android Version | 7.0 (Nougat) — API 24 | 12.0+ (API 31+) |
| RAM             | 2 GB                  | 3 GB+           |
| Storage         | 50 MB free            | 100 MB free     |
| Screen          | 5.0" HD (720p)        | 5.5"+ FHD       |
| Architecture    | arm64-v8a, x86_64     | arm64-v8a       |

The app does **not** require an internet connection, camera, GPS, or any special hardware permissions beyond vibration.

---

## 🤝 Contributing

Contributions that serve the core mission — helping small vendors — are warmly welcomed.

```bash
# Fork the repository, then:
git checkout -b feature/your-feature-name
git commit -m "feat: describe what you added"
git push origin feature/your-feature-name
# Open a Pull Request on GitHub
```

### Contribution Guidelines

- Follow the existing MVVM structure — UI logic stays in ViewModels, not Composables
- All new strings must be added to both `values/strings.xml` and `values-kn/strings.xml`
- New screens must have a corresponding ViewModel test
- Keep the Quick Entry flow at 2 steps maximum — this is a core UX constraint

### Roadmap / Open Issues

- [ ] SMS fallback reminder (for customers without WhatsApp)
- [ ] Weekly/monthly summary export as PDF
- [ ] Vendor profile with market name and location
- [ ] Multi-market support (vendors who attend multiple Santhes)
- [ ] Backup to Google Drive
- [ ] UPI payment deep links (PhonePe / GPay)

---

## 🌍 Impact

Namma Santhe Ledger is more than an app — it is a small piece of infrastructure for the informal economy.

Karnataka alone has over **2,000 weekly markets** (Santhes), each with hundreds of vendors. Across rural India, an estimated **12 crore** people participate in the unorganised retail sector. These vendors operate without accounting software, bank credit, or formal bookkeeping. Bad debts are a silent drain on their livelihoods.

By replacing a pocket diary with a structured digital ledger — one that calculates balances automatically, reminds customers via WhatsApp, and shows a clear end-of-day report — this app directly supports:

- **Financial inclusion** — introducing structured bookkeeping to the unorganised sector
- **Micro-business stability** — reducing bad debt for vendors operating on thin margins
- **Digital India** — moving the Santhe economy from paper to pixels, one market day at a time

---

## 📄 License

```
MIT License

Copyright (c) 2025 Namma Santhe Ledger Contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
```

---

## 🙏 Acknowledgements

This project was built with deep respect for the vendors of Karnataka's village markets — the women and men who wake before sunrise, travel to distant Santhes, and serve their communities with trust and perseverance. Their pocket diaries inspired every design decision made here.

_"ಸಂತೆಯ ವ್ಯಾಪಾರಿ ಕಷ್ಟಪಟ್ಟು ದುಡಿಯುತ್ತಾನೆ, ಲೆಕ್ಕ ಮರೆಯಬಾರದು."_
_(The Santhe vendor works hard — the accounts must not be forgotten.)_

---

<p align="center">
  Built with ❤️ for the Santhe economy of Karnataka
  <br/>
  <sub>ಕರ್ನಾಟಕದ ಸಂತೆ ಆರ್ಥಿಕತೆಗಾಗಿ ❤️ ನಿಂದ ನಿರ್ಮಿಸಲಾಗಿದೆ</sub>
</p>
