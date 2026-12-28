# Geek Room BVIMR

Internal chapter management Android application for **Geek Room BVIMR** — a college tech society chapter part of the 25k+ active coders Geek Room community.

Built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase Authentication (Google Sign-In via Jetpack Credential Manager)**, and **Cloud Firestore** with real-time synchronization and hardened zero-trust security rules.

---

## Features

- **Home Command Center**
  - Live meeting check-in spotlight when a session is open (`LIVE`)
  - Animated 2×2 KPI dashboard (Members, Attendance %, Active Events, Projects)
  - Personal assigned event tasks & active event readiness roadmap
  - Quick access to chapter resources (Brand Kit, Playbooks, Handbooks, Links)
  - Dark Obsidian / Light theme toggle & profile editing

- **Attendance Management Hub**
  - **Sessions**: View live, scheduled, and closed meetings with venue, agenda, and time
  - **Code-Verified Self Check-In**: Members check in using the session code displayed at the meeting (verified server-side inside `firestore.rules`)
  - **Admin Roll Call**: Admins can toggle meeting status (`SCHEDULED` / `LIVE` / `CLOSED`) and mark any member `PRESENT`, `LATE`, `EXCUSED`, or `ABSENT`
  - **My Log & Analytics**: Personal attendance history plus live turnout bars per meeting and per member

- **Core, Crew & Members Directory**
  - Search and filter by tier (`Core Team`, `Crew`, `Member`) and domain (`App Dev`, `Web Dev`, `AI & ML`, `UI / UX`, `DSA & CP`, `Cloud & DevOps`, `Management`, `Media & PR`)
  - **Split PII Contact Privacy**: Email and phone numbers are stored in a separate protected `/member_contacts` collection accessible only to the member and verified admins; public dev/social handles (GitHub, LinkedIn, Discord) are visible to the chapter
  - Detailed member sheet displaying bio, skills, all mapped event roles & task explanations, and published projects

- **Events & Role Mapping + Project Showcase**
  - **Events & Roles**: Track event status (`PLANNING`, `UPCOMING`, `ONGOING`, `COMPLETED`), readiness progress bar, venue, and lead
  - **Task Mapping**: Map any member to any event with their exact role title and task description; assigned members can update their own progress notes and status
  - **Member Projects**: Showcase software, AI, and design builds with tech stack tags, status badges, GitHub/Demo links, and admin-controlled `FEATURED` highlighting

- **Admin Control Panel**
  - Dedicated management panel visible only to verified chapter admins
  - Full CRUD for **Meetings**, **Events**, **Role & Task Mappings**, **Roster & Roles**, and **Chapter Resources**
  - One-tap **Initialize Starter Meeting, Event & Docs** button to bootstrap an empty chapter

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & UI | Kotlin, Jetpack Compose, Material 3 (Adaptive `NavigationBar` / `NavigationRail`) |
| Architecture | MVVM (`ViewModel`, `StateFlow`, `Result<T>` mutations, Repository pattern) |
| Typography | `Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono` (bundled in `app/src/main/res/font/`) |
| Authentication | Firebase Auth + Google Sign-In (`androidx.credentials` Credential Manager) |
| Database | Cloud Firestore (named database, real-time `snapshots()` Flows) |
| Images | Coil (`io.coil-kt:coil-compose`) + official Geek Room logo & adaptive launcher icon |

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge activity host
├── auth/
│   └── GoogleAuthHelper.kt          # Credential Manager sign-in & safe sign-out
├── data/
│   ├── Models.kt                    # Firestore @Keep/@DocumentId models & enums
│   ├── ChapterRepository.kt         # Real-time snapshots() Flows & validated CRUD
│   └── FirestoreErrorHandler.kt     # Structured JSON error logging & UI messages
└── ui/
    ├── AppNavigation.kt             # Auth-gated root shell & adaptive navigation
    ├── components/
    │   └── GeekRoomComponents.kt    # Branded badges, KPI cards, dot-grid background
    ├── screens/
    │   ├── AuthScreen.kt            # Branded Google Sign-In screen
    │   ├── DashboardScreen.kt       # Command Center home tab
    │   ├── AttendanceScreen.kt      # Sessions, roll call, My Log & analytics
    │   ├── PeopleScreen.kt          # Core/Crew/Member directory & detail sheet
    │   ├── EventsProjectsScreen.kt  # Event role map & member project showcase
    │   ├── AdminScreen.kt           # Admin Control Panel
    │   └── FormsAndSheets.kt        # Material 3 CRUD bottom sheets & dialogs
    ├── theme/
    │   ├── Color.kt                 # Geek Room teal (#29B6C4) & orange (#FF7A2F) tokens
    │   ├── Type.kt                  # Custom Google Font typography
    │   └── Theme.kt                 # Dark obsidian & light M3 color schemes
    └── viewmodel/
        └── ChapterViewModel.kt      # Lifecycle-safe state flows & mutations

firebase-blueprint.json              # Intermediate data schema blueprint
firestore.rules                      # Hardened zero-trust RBAC & validation rules
firebase.json                        # Single-database Firestore emulator config
firestore.test.js                    # Rules test suite (@firebase/rules-unit-testing)
geek-room-bvimr.apk                  # Debug APK copy at project root
```

---

## Firestore Collections & Access Control

| Collection | Purpose | Access Policy |
|---|---|---|
| `/admins/{adminUid}` | Trusted admin UID registry | Self/Admin read, Admin write |
| `/members/{memberId}` | Non-PII member profile & tier | Signed-in chapter read; self edits safe fields; Admin edits roles/tiers |
| `/member_contacts/{memberId}` | Private PII (email, phone) | Owner & verified Admin only |
| `/meetings/{meetingId}` | Meetings & check-in codes | Signed-in chapter read; Admin write |
| `/attendance/{recordId}` | Attendance logs (`{meetingId}_{uid}`) | Signed-in chapter read; self check-in requires `LIVE` meeting + matching code; Admin manages all |
| `/events/{eventId}` | Chapter events & progress | Signed-in chapter read; Admin write |
| `/event_assignments/{id}` | Member ↔ Event role & task map | Signed-in chapter read; Admin creates/deletes; assigned member updates own task status/notes |
| `/projects/{projectId}` | Member project showcase | Signed-in chapter read; owner edits own; Admin can toggle `featured` |
| `/resources/{resourceId}` | Handbooks, brand kit, links | Signed-in chapter read; Admin write |

- **Bootstrapped Admin**: `yashkhera8678@gmail.com` (verified Google Sign-In) is granted admin privileges automatically in `firestore.rules`. Additional admins can be registered via `/admins/{uid}`.

---

## Build & Verification

### Compile & Build Debug APK
```bash
./gradlew :app:assembleDebug
```
The compiled debug APK is generated at:
- `app/build/outputs/apk/debug/app-debug.apk`
- `geek-room-bvimr.apk` (project root copy)

### Run Firestore Security Rules Tests
With the Firebase CLI and Node.js installed locally:
```bash
firebase emulators:start --only firestore --project demo-no-project
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## Notes

- **Application ID**: `com.aistudio.geekroombvimr.grxmpq`
- **Minimum SDK**: API 24 (Android 7.0)
- **Signing**: Debug builds use the runtime debug keystore registered with Firebase Auth for Google Sign-In.
- Do not commit sensitive API keys or `debug.keystore` to public repositories.
