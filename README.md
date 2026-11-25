# M.Ebanking — Offline-first Android Banking Demo

A complete, **fully offline** mobile-banking demo app built with Kotlin and
Jetpack Compose. All data lives in a local Room database seeded on first launch;
the app declares **no `INTERNET` permission** and performs no network calls.

## Stack

- Kotlin + Jetpack Compose (Material 3), single-activity Navigation Compose
- Room 2.8 (18 entities) with KSP, seeded idempotently on first launch
- Coroutines + `StateFlow` + MVVM, repositories behind domain interfaces
- Manual DI (`AppContainer` / `ViewModelFactory`) — no reflection-based DI
- CameraX 1.7 + bundled ML Kit barcode model (on-device QR scanning)
- ZXing core 3.5.4 (EMVCo/VietQR QR generation)
- Money is always `Long` VND; no floating-point currency math

## Feature overview

| Area | Highlights |
|---|---|
| Auth & security | PBKDF2-SHA256 password hashing, role-based access (customer/officer), session timeout, `FLAG_SECURE`, no sensitive logging |
| Accounts & transfers | Multi-account, atomic Room transactions, OTP + face-verification simulation, receipts |
| VietQR | Standards-compliant EMVCo/NAPAS payload builder + parser (CRC-16/CCITT-FALSE), real scannable QR, camera scanner with manual-entry fallback |
| Bills | Electricity/water/internet bill payment with paid-history |
| Lifestyle | Flight, hotel, cinema and shop simulators (fully local) |
| Officer tools | Customer lookup, account approval/management dashboard |
| Branch locator | Offline road-graph path finding on a bundled JSON graph |
| Chatbot | Offline rule-based intent matching stored in Room |

## Project layout

```
app/src/main/java/com/mebanking/app/
├── MainActivity.kt              # single activity, FLAG_SECURE, Compose entry
├── di/                          # AppContainer + ViewModelFactory
├── domain/                      # models, services, pure utilities (incl. VietQrPayload)
├── data/local/                  # Room database, DAOs, entities, seeder, security
├── data/repository/             # repository implementations
├── data/navigation/             # offline road-graph loader
└── ui/                          # Compose screens, ViewModels, shared components
app/src/test/                    # JVM unit tests (Robolectric where needed)
app/src/androidTest/             # instrumented Compose UI tests
docs/agent/                      # phase reports (reconnaissance → delivery)
```

## Build & test

```bash
./gradlew assembleDebug            # debug APK (applicationId suffix .debug)
./gradlew assembleRelease          # release APK
./gradlew testDebugUnitTest        # 493 JVM unit tests
./gradlew lintDebug                # Android Lint
./gradlew connectedDebugAndroidTest # Compose UI tests (requires device/emulator)
```

On Windows use `gradlew.bat`.

Debug and release builds can coexist because debug uses the
`com.mebanking.app.debug` application ID.

## Demo credentials

| Role | Username | Password |
|---|---|---|
| Customer | `customer1` | `Password@123` |
| Officer | `officer1` | `Password@123` |

The login screen also has one-tap demo cards that fill these credentials.

## Trying VietQR

1. Log in as `customer1` and open **QR của tôi** to display your EMVCo QR.
2. Open **Chuyển tiền → 📷 Quét QR** on another device/emulator to scan it,
   or choose **Nhập tay** on an emulator without a camera and enter an account
   number such as `200123456789`.
3. The destination account, amount (dynamic QR) and note are filled in
   automatically after CRC / NAPAS-GUID / BIN validation.

The demo bank BIN is `970999`; replace it with the BIN issued by NAPAS before
any real deployment.

## Documentation

Phase reports and gate decisions live in `docs/agent/`:

- `project_status.md` — phase gates and verification evidence
- `phase_00/` — reconnaissance, offline/security dependency audit
- `phase_03/` — domain services, UI integration
- `phase_04/` — test, transaction-integrity, security and offline audits
- `phase_05/` — release verification, traceability matrix, demo script

## Known limitations

- Face verification, OTP delivery and bank transfer settlement are **local
  simulators**, not real integrations.
- Interest/amortization formulas, fee policies and utility pricing are blocked
  pending business sign-off (see `phase_03/open_questions.md`).
- Demo seed users and the simulated BIN must not be shipped as production data.
