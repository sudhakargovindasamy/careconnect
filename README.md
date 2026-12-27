# CareConnect

Android intergenerational connection & mentorship app built from [CareConnect_Project_Report.pdf](document/CareConnect_Project_Report.pdf).

> Connecting Generations. Creating Belonging.

## What's Built

- **Stack**: Kotlin, Jetpack Compose (Material 3), MVVM, pure Kotlin `domain/` layer
- **Design**: Warm cream background, deep navy text, soft sage primary, muted peach secondary; `>=16sp` body text, `>=48dp` touch targets
- **Modules**:
  - **Auth & 18+ Gate**: Create account, email sign-in, quick demo role switcher (`Meera 64`, `Arjun 21`, `Dr. Ananya Rao`, `Admin`)
  - **Find My Connection (P1)**: Weighted `MatchScorer` (interests 30%, purpose 25%, style/personality 15%, availability 15%, language 10%, age fit 5%) with human-readable match reasons
  - **Connections**: Active, pending requests (sent/received), saved favourites, history, mutual-acceptance lock
  - **Messages**: Unlocks only on `ACCEPTED`, daily conversation starter, voice-note stub, inline `ScamDetector` warnings, one-tap Report & Block
  - **Mentorship**: Verified mentors list + goal-based requests (Young → Mentor)
  - **Create a New Friend**: Reuses `MatchScorer` with friendship filter
  - **Stories Across Generations**: Feed, theme filter, publish story, report story
  - **Admin Moderation Console**: Reports queue, mentor verification, user suspend/reactivate, story moderation
- **Security Rules**: [firestore.rules](firestore.rules) ready for Firebase Emulator & production (requires `admin: true` custom claim for admin accounts)
- **Out of Scope (per report)**: No donations, fundraising, NGO donation, Give Care, or dating-app swipe UI

## Open & Run

Quick runner script:
- `./scripts/run.sh preview` — smoke test + start interactive web preview at `http://localhost:8000`
- `./scripts/run.sh test` — run web smoke tests + Gradle unit tests (if installed)
- `./scripts/run.sh android` — build debug APK (if Gradle/Android SDK installed)

Android Studio:
1. Open `/home/sudhakar/Projects/careconnect` in **Android Studio** (JDK 17+ recommended).
2. Let Gradle sync.
3. Run unit tests: `./gradlew test` (or right-click `DomainLogicTest.kt` → Run).
4. Run `app` on emulator/device and pick any demo account on the Welcome screen.

## Connecting Firebase Later

Replace `InMemoryRepository` in `AppViewModel.kt` with a `FirestoreRepository` implementing `CareConnectRepository`, add `google-services.json`, and deploy `firestore.rules`. Set admin role via Firebase Admin SDK: `auth.setCustomUserClaims(uid, { admin: true })`.

Key field mappings required by `firestore.rules` (`hasExactFields`):
- `users`: `verified` → `verifiedStatus`, `privacy` → `privacySettings`, add `photoUrl` + `createdAt` (`FieldValue.serverTimestamp()`), omit `id`/`email`/`phone`/`age`.
- `messages`: `scamWarning` → `flagged` (default `false` on create), omit `id`/`connectionId`.
- `stories`: omit `id`/`authorName`/`authorCategory`.
- All `Set<String>` fields serialize as `List<String>`; all timestamp fields use `FieldValue.serverTimestamp()`.
- Add a non-PII `publicProfiles/{userId}` collection for cross-user discovery since `users/{userId}` is owner/admin read-only.
- User self-delete requires a Cloud Function/Admin SDK (rules restrict `users` delete to admins).
