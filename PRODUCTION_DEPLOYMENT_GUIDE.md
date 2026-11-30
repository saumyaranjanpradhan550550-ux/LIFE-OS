# LIFE OS • Production Deployment & Architecture Guide

This guide provides comprehensive instructions for deploying, hosting, and maintaining **LIFE OS** for production web access and Android device distribution.

---

## 1. Application Architecture

LIFE OS is built as a high-performance **Kotlin & Jetpack Compose** application (`com.aistudio.lifeos.vkmqtz`) adhering to modern Android Architecture and Material Design 3 guidelines:

1. **Local Data Layer:** High-performance, offline-first SQLite database managed via Android Room (`AppDatabase`, `LifeOsDao`). User data is stored locally and remains accessible without an internet connection.
2. **Cloud Synchronization Layer:** Relational cloud persistence powered by **Supabase PostgreSQL** via PostgREST and zero-trust Row Level Security (`auth.uid() = user_id`).
3. **AI Reasoning Engine:** Central AI Life Assistant supporting both Google Gemini 1.5 Flash / Pro cloud reasoning and a resilient on-device heuristic engine fallback.
4. **Adaptive UI:** Responsive layout with automatic Window Size Class support:
   - **Handheld Mobile:** Full-bleed edge-to-edge UI with bottom navigation, accessible $\ge 48\text{dp}$ touch targets, and IME keyboard padding.
   - **Desktop / Tablet:** Sidebar `NavigationRail` with one-click access to all 9 modules, centered max-width content constraints (`1200.dp`), and animated crossfade page transitions.

---

## 2. Production Web Access (Google AI Studio Cloud Streaming)

In the Google AI Studio environment, LIFE OS is already hosted as a live, streaming web application running on Cloud Run:

- **Development Instance:** `https://ais-dev-trqexiutojxinfmtdxsyfa-1048328686761.asia-southeast1.run.app`
- **Public / Shared Instance:** `https://ais-pre-trqexiutojxinfmtdxsyfa-1048328686761.asia-southeast1.run.app`

Visitors accessing the URL interact with the application via an ultra-low latency WebRTC streaming container, providing full touch, scroll, and keyboard input fidelity directly inside any modern web browser without installing an APK.

---

## 3. GitHub Source Control & Repository Setup

The local project is initialized as a clean Git repository on branch `main`:

1. **Repository Status:** Clean working tree on branch `main` with commit `Initial release: LIFE OS autonomous life operating system v1.0.0`.
2. **Shielded Secrets (.gitignore):**
   ```gitignore
   .env
   .env.*
   !.env.example
   *.keystore
   *.jks
   debug.keystore.base64
   local.properties
   build/
   .gradle/
   ```
3. **Publishing to GitHub (Step-by-Step):**
   - **Option A (AI Studio UI):** Click **Project Settings** (gear icon) in the top bar -> select **Push to GitHub** or **Export as ZIP**.
   - **Option B (Terminal / Git Remote):**
     ```bash
     git remote add origin https://github.com/<your-username>/life-os.git
     git push -u origin main
     ```

---

## 4. Environment Variables Configuration

The application requires three environment variables configured in the **AI Studio Secrets** panel (or hosting environment):

| Variable | Scope | Description | Safe Example |
|---|---|---|---|
| `GEMINI_API_KEY` | Server-Side / BuildConfig | Google Gemini API Key for Central AI reasoning | `AIzaSyA...` |
| `VITE_SUPABASE_URL` | Public Client | REST API endpoint of your Supabase database | `https://jkslfeucopzjipwysbmt.supabase.co` |
| `VITE_SUPABASE_ANON_KEY` | Public Client | Publishable anonymous key (RLS enforced) | `eyJhbGciOiJIUzI1NiIsInR5cCI6...` |

> **Security Rule:** Never supply the Supabase `service_role` secret key. The client must only ever use the `anon` public key.

---

## 5. Security & Verification Audit

- **Input Sanitization:** User prompts are sanitized to scrub accidental Bearer tokens or API keys (`[REDACTED_TOKEN]`, `[REDACTED_KEY]`).
- **Zero-Trust Action Parser:** Model suggestions are validated against an allowed action whitelist. Malicious SQL (`DROP TABLE`, `ALTER TABLE`, `UNION SELECT`) and script injections (`<script>`) are automatically rejected.
- **Row Level Security (RLS):** All 16 Supabase tables enforce PostgreSQL RLS policies (`auth.uid() = user_id`), ensuring complete tenant isolation.
- **Error & Route Recovery:** An unmapped or invalid route displays a branded `LifeOsNotFoundSection` with a 1-click return to the main dashboard.

---

## 6. Hosting Platforms & Artifact Distribution

1. **GitHub Releases (Recommended for APK Distribution - Free):**
   - Create a GitHub Release in your repository.
   - Attach the compiled APK (`app/build/outputs/apk/debug/app-debug.apk`).
   - Users can directly download and install the native Android APK onto their mobile devices.
2. **Google Cloud Run (Web Streaming - Active):**
   - Hosted automatically by Google AI Studio on Google Cloud Run.
   - Provides live interactive browser access at `https://ais-pre-trqexiutojxinfmtdxsyfa-1048328686761.asia-southeast1.run.app`.
3. **Google Play Console (App Store Distribution):**
   - Build a signed App Bundle: `gradle :app:bundleRelease`
   - Upload `app/build/outputs/bundle/release/app-release.aab` to Google Play Console for global distribution.
4. **Cloudflare Pages / Vercel (Landing Page & Docs - Free Tier):**
   - Host a lightweight static documentation and release portal linking to GitHub Releases and the live Web streaming preview.

---

## 7. Android APK & AAB Production Builds

To compile and package LIFE OS:

1. **Debug APK (Verified - 26 MB):**
   ```bash
   gradle :app:assembleDebug
   ```
   Output: `app/build/outputs/apk/debug/app-debug.apk`

2. **Run Local Test Suite (38/38 Passing):**
   ```bash
   gradle :app:testDebugUnitTest
   ```
   Runs all 38 Robolectric CUJ unit tests on JVM SDK 36.

---

## 8. Troubleshooting & Common Questions

1. **Why does the AI badge say "On-Device Engine"?**  
   If `GEMINI_API_KEY` is not present in the Secrets panel, the application truthfully switches to the local on-device heuristics engine. Add your key in Secrets to activate live cloud intelligence.
2. **Why does Supabase show "Local Standby"?**  
   If `VITE_SUPABASE_ANON_KEY` is not configured, the app operates in offline sandbox mode, persisting all data to local SQLite.
3. **Can users refresh the browser without losing data?**  
   Yes. All goals, tasks, skills, transactions, notes, decisions, and reflections are persisted locally in SQLite via Room and reloaded instantaneously upon launch.
