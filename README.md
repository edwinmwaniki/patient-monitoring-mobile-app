# Easy Care — Patient Monitoring Mobile App

An Android application designed to support healthcare workers in monitoring patients remotely. The app enables real-time symptom tracking, prescription management, contact tracing, and travel history logging, with push notifications and SMS-based verification.

---

## Features

- **Patient Registration & Verification** — Multi-step onboarding with phone number verification via SMS OTP
- **Symptom Monitoring** — Patients submit periodic symptom reports; healthcare workers receive alerts on status changes
- **Prescription Management** — View active prescriptions with scheduled medication reminders via local notifications
- **Contact Tracing** — Log and manage close contacts with autocomplete support using device contacts
- **Flight / Travel History** — Record airline, flight number, seat, and arrival date for travel-linked case tracking
- **Health Status Tracking** — Patient status classification with approval workflow for healthcare workers
- **Geo-location** — Captures patient location (reverse geocoded to address) for regional monitoring
- **Push Notifications** — Firebase Cloud Messaging (FCM) for real-time alerts to patients and health workers
- **PIN Lock Screen** — App-level passcode lock for data security
- **Offline Support** — Local SQLite database caches data for offline access

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| Platform | Android (min SDK 23, target SDK 32) |
| UI | Material Design, Jetpack Navigation, ConstraintLayout |
| Networking | Volley |
| Local Storage | SQLite (custom `DBHelper`) |
| Push Notifications | Firebase Cloud Messaging (FCM) |
| Authentication | SMS OTP via Google Play Services Auth |
| Navigation | Jetpack Navigation Component (Safe Args) |
| Multi-step Forms | Material Stepper (`stepstone`) |
| Phone Validation | libphonenumber, Country Code Picker |
| Lock Screen | `amirarcane/lock-screen` |

---

## Project Structure

```
app/src/main/java/com/edwin/hbc/
├── MainActivity.java               # Entry & login flow
├── HomeActivity.java               # Main host activity post-login
├── SplashActivity.java             # Launch screen
├── RegisterActivity.java           # Patient registration flow
├── VerificationActivity.java       # SMS OTP verification
├── LockScreenActivity.java         # PIN lock screen
├── HomeFragment.java               # Dashboard / patient overview
├── MonitoringFragment.java         # Symptom submission & monitoring
├── StatusFragment.java             # Patient status selection
├── PrescriptionsFragment.java      # Prescription list with reminders
├── PrescriptionDetailsFragment.java
├── AllContactsFragment.java        # Close contacts list
├── AddContactsFragment.java        # Add new contacts
├── AllFlightsFragment.java         # Travel history list
├── AddFlightsFragment.java         # Log new flight
├── FlightFragment.java             # Flight form step
├── BiodataFragment.java            # Patient bio-data display
├── SettingsFragment.java           # App settings
├── Patient.java                    # Patient data model
├── MyDBHelper.java                 # SQLite database helper
├── DataManager.java                # Shared data/state manager
├── MyFirebaseMessagingService.java # FCM push notification handler
├── MyNotificationPublisher.java    # Local notification scheduler
├── SmsBroadcastReceiver.java       # SMS retrieval receiver
└── SharedPreferenceManager.java    # Preferences wrapper
```

---

## Getting Started

### Prerequisites

- Android Studio Chipmunk or later
- Android device or emulator running API 23+
- A Firebase project with `google-services.json` configured

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/edwinmwaniki/patient-monitoring-mobile-app.git
   cd patient-monitoring-mobile-app
   ```

2. Open the project in Android Studio.

3. Place your `google-services.json` inside `app/`.

4. Sync Gradle and build the project.

5. Run on a device or emulator.

---

## Permissions

| Permission | Purpose |
|---|---|
| `INTERNET` | API communication |
| `READ_CONTACTS` | Contact autocomplete for tracing |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Patient geolocation capture |
| `VIBRATE` | Notification alerts |

---

## Author

**Edwin Mwaniki**  
[GitHub](https://github.com/edwinmwaniki)
