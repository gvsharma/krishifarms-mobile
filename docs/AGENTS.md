# KrishiFarms Mobile — Agent & Developer Guide

**Primary onboarding doc for agentic IDEs (Cursor, Copilot, etc.) and engineers starting a new session.**

| | |
|---|---|
| **Audience** | AI coding agents, Android developers, reviewers |
| **Branch** | `main` (stable integration branch) |
| **Package** | `com.krishifarms.mobile` |
| **When to read** | First file in every new session before editing code |

---

## Quick orientation

**KrishiFarms Mobile** is an internal Android CRM for agricultural supply-chain operations: farmers, procurement, workforce, expenses, and document capture. It is **offline-first** — all writes go to Room immediately; a centralized sync engine pushes to a **FastAPI** backend when online.

| Layer | Stack |
|-------|-------|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM + Clean Architecture (feature packages) |
| DI | Hilt + KSP |
| Local DB | Room v4 (`app/schemas/`) |
| Network | Retrofit, OkHttp, Kotlinx Serialization |
| Background | WorkManager + Hilt Worker |
| Navigation | Navigation Compose (drawer shell) |
| i18n | `values/strings.xml` + `values-te/strings.xml` |

**Gradle:** single `:app` module today. **Target** multi-module split and bottom-nav shell are specified in [PRODUCT_ARCHITECTURE.md](PRODUCT_ARCHITECTURE.md) (execution Phase 4; see commented blocks in `settings.gradle.kts`).

**API bases:** debug → `https://api-staging.krishifarms.com/api/v1/` · release → `https://api.krishifarms.com/api/v1/`

> **Doc note:** [ARCHITECTURE.md](ARCHITECTURE.md) uses package name `com.krishifarms.crm` in places — **actual code uses `com.krishifarms.mobile`**.

---

## Session startup checklist

Read these files **in order** before implementing or refactoring:

| # | Purpose | Path |
|---|---------|------|
| 1 | Agent guide (this file) | `docs/AGENTS.md` |
| 2 | Project overview & build | `README.md` |
| 3 | **Product architecture (target state)** | `docs/PRODUCT_ARCHITECTURE.md` |
| 4 | Layer architecture reference | `docs/ARCHITECTURE.md` |
| 5 | Sync engine reference | `docs/SYNC_ENGINE.md` |
| 6 | **RBAC implementation plan** | `docs/RBAC_IMPLEMENTATION_PLAN.md` |
| 7 | Design system (colors, type, components) | `docs/DESIGN_SYSTEM.md`, `docs/MATERIAL_DESIGN.md`, `core/ui/theme/` |
| 8 | Navigation & stubs | `core/navigation/MainNavGraph.kt`, `Routes.kt` |
| 9 | Database schema | `core/database/KrishiFarmsDatabase.kt`, `entity/Entities.kt`, `dao/Daos.kt` |
| 10 | Sync registration | `core/sync/SyncEngine.kt`, `core/sync/di/SyncModule.kt`, `core/sync/handler/` |
| 11 | Reference feature (copy patterns) | `feature/farmer/` or `feature/procurement/` |
| 12 | Strings (both locales) | `app/src/main/res/values/strings.xml`, `values-te/strings.xml` |

Then grep for the feature route in `MainNavGraph.kt` to see if it is wired or still a `FeatureStubScreen`.

---

## Repository map

### Top-level directories

| Path | Description |
|------|-------------|
| `app/` | Android application module — all Kotlin source, resources, Room schemas |
| `app/src/main/java/com/krishifarms/mobile/` | Root package (`KrishiFarmsApplication`, `MainActivity`) |
| `app/src/main/res/` | Compose themes, custom fonts (`font/`), bilingual strings, drawables, `file_paths.xml` |
| `app/schemas/` | Exported Room database JSON schemas (CI / migration reference) |
| `docs/` | Product architecture, layer design, sync, and agent documentation |
| `gradle/` | Version catalog (`libs.versions.toml`) and Gradle wrapper |
| `.cursor/rules/` | Cursor agent rules (incl. documentation maintenance) |
| `build.gradle.kts` | Root Gradle plugins |
| `settings.gradle.kts` | Module includes (`:app` only; future splits commented) |

### `core/` packages (`com.krishifarms.mobile.core`)

| Package | Description |
|---------|-------------|
| `core/common` | `Result`, `SyncStatus`, `Resource`, `IdGenerator`, `NetworkMonitor`, dispatchers |
| `core/di` | Hilt: `AppModule`, `NetworkModule`, `DatabaseModule`, `RepositoryModule` |
| `core/network` | Retrofit services, DTOs, interceptors (`DeviceHeadersInterceptor`, auth), `safeApiCall`, token refresh |
| `core/database` | `KrishiFarmsDatabase`, entities, DAOs, type converters, `SyncMetadata` |
| `core/data` | Shared repository impls (e.g. `SyncRepositoryImpl`) |
| `core/domain` | Shared domain models and repository interfaces |
| `core/security` | RBAC — `SessionManager`, `PermissionManager`, `NavigationGuard`, `MenuRegistry`, dynamic menu |
| `core/navigation` | `KrishiFarmsNavHost`, `MainNavGraph`, `MainBottomNav`, `Routes`, guarded navigation |
| `core/sync` | **Sync engine** — `SyncEngine`, handlers, workers, conflict resolver, DI |
| `core/ui` | Canopia-inspired M3 theme (`theme/`), `KfCard`, `SyncStatusIcon`, `SyncStatusIndicator`, `SyncDebugScreen`, placeholders |
| `core/security` | **Planned (RBAC):** `session/`, `rbac/` — see [RBAC_IMPLEMENTATION_PLAN.md](RBAC_IMPLEMENTATION_PLAN.md) |
| `core/util` | `ImageCompressor`, `DocumentFileManager`, `CameraXCapture`, attachment storage |

### `feature/` packages

| Package | Description |
|---------|-------------|
| `feature/auth` | Login, JWT session, encrypted token storage, session gate |
| `feature/dashboard` | Home KPI cards, pull-to-refresh stats |
| `feature/farmer` | **Reference module** — farmer CRUD, list/detail/form, `FarmerSyncHandler` |
| `feature/procurement` | Procurement list, detail, create form, `ProcurementSyncHandler` |
| `feature/expense` | Expense list, detail, form, bill picker, `ExpenseSyncHandler` |
| `feature/worker` | Workers, work orders, attendance, `WorkerSyncHandler` |
| `feature/document` | Document list, CameraX capture, upload, preview, `DocumentSyncHandler` |
| `feature/comments` | Universal comment thread — `CommentApi`, `CommentThread`, Farmer detail embed (M1) |
| `feature/settings` | Settings — profile, language, device info, sessions, logout, sync debug |
| `feature/more` | Flipkart-style More hub — RBAC module grid (`MoreScreen`) |
| `feature/devices` | FCM push token registration (`DevicesApi`, `PushTokenRegistrar`) |
| `feature/users` | Self-service profile + sessions (`UsersApi`) |

Each feature follows: `data/` → `domain/` → `presentation/` → `di/` → `navigation/` (when wired).

---

## Module implementation status

Status reflects **code completeness** and **navigation wiring** in `MainNavGraph.kt` (verified against `main`). **Target phase** column maps to the phased rollout in [PRODUCT_ARCHITECTURE.md §11](PRODUCT_ARCHITECTURE.md#11-screen-by-screen-implementation-plan).

| Module | Code | Nav wired | Target phase | Notes |
|--------|:----:|:---------:|:------------:|-------|
| **Auth** | ✅ | ✅ | 1 | JWT + RBAC session (`SessionManager`, permissions/modules on login); debug legacy fallback when permissions empty |
| **Dashboard** | ✅ | ✅ | 1 | Home greeting, quick actions, KPI summary cards |
| **Farmer** | ✅ | ✅ | 1–2 | Full CRUD + `FarmerSyncHandler` — **copy this for new entities**; tabbed detail in Phase 2 |
| **Procurement** | ✅ | ✅ | 1 | List, detail, create, per-bag weighment screen; sync is create-focused |
| **Worker** | ✅ | ✅ | 1 | Workers, work orders, attendance + `WorkerSyncHandler` → `:feature:workforce` |
| **Expense** | ✅ | ✅ | 2–3 | List, detail, form + `ExpenseSyncHandler`; approval flow Phase 3 |
| **Document** | ✅ | ✅ | 1 | List, CameraX capture, upload, preview |
| **Sync engine** | ✅ | — | 1–3 | Queue, handlers, WorkManager — see [SYNC_ENGINE.md](SYNC_ENGINE.md); pull sync Phase 3 |
| **Design system** | 🔶 | — | 1 | Canopia M3 theme + Helvetica stack; see [MATERIAL_DESIGN.md](MATERIAL_DESIGN.md), [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) |
| **Comments** | ✅ | embed | M1 | `CommentThread` on farmer detail; online-only — see [modules/COMMENTS.md](modules/COMMENTS.md) |
| **Device headers** | ✅ | — | M1 | `DeviceHeadersInterceptor` — `X-Device-Id`, `X-Client-Type: mobile` |
| **Bottom navigation** | ✅ | ✅ | 1 | 5-tab shell; More → `MoreScreen` hub (not Settings) |
| **Global search** | ❌ | — | 2 | Per-list filter only today |
| **Farms** | 🔶 | stub | 1 | Room entity exists; UI is `FeatureStubScreen` |
| **Collections** | ❌ | stub | 2 | Fast-entry flow — P0 for Phase 2 |
| **Farmer payments** | ❌ | stub | 2 | |
| **Payments** | 🔶 | stub | 3 | Room entity exists; UI stub |
| **Vehicles / Trips** | ❌ | stub | 4 | Combined fleet hub |
| **Assets / Rentals** | ❌ | stub | 4 | |
| **Settings** | ✅ | ✅ | 1 | Profile, roles, language EN/TE, device details, sessions — `SettingsScreen` |
| **More hub** | ✅ | ✅ | 1 | Flipkart-style RBAC module grid — `MoreScreen` |
| **Sync status UI** | ✅ | ✅ | 1 | `SyncDebugScreen` at `Routes.SYNC` |
| **Biometric auth** | ❌ | — | 2 | Not started |
| **FCM / Push** | ✅ | ✅ | 1 | Token register/revoke + messaging service + notification channel |
| **Multi-module Gradle** | ❌ | — | 4 | Single `:app` today |

Legend: ✅ complete · 🔶 partial · ❌ not started / stub only

**Keep this table current** when you ship or stub a module (see [Documentation maintenance contract](#documentation-maintenance-contract)).

---

## How to implement a new feature

### Step-by-step (with pattern sources)

| Step | Action | Copy from |
|------|--------|-----------|
| 1 | Confirm entity does not already exist | `core/database/entity/Entities.kt`, `dao/Daos.kt` |
| 2 | Add Room entity + DAO + migration if needed | `FarmerEntity` pattern in `Entities.kt` |
| 3 | Add domain model + repository interface | `feature/farmer/domain/` |
| 4 | Add Retrofit API + DTOs + mapper | `feature/farmer/data/remote/`, `data/mapper/` |
| 5 | Implement repository (Room first, enqueue sync) | `feature/farmer/data/repository/FarmerRepositoryImpl.kt` |
| 6 | Add `SyncHandler` + register in `SyncModule.kt` | `core/sync/handler/FarmerSyncHandler.kt` |
| 7 | Create Hilt module (`@Binds` repo, `@Provides` API) | `feature/farmer/di/FarmerModule.kt` |
| 8 | Build list / detail / form screens + ViewModels + UiState | `feature/farmer/presentation/` |
| 9 | Define routes | `Routes.kt` or `feature/<name>/navigation/<Name>Routes.kt` |
| 10 | Add `NavGraphBuilder` extension | `feature/farmer/navigation/FarmerNavigation.kt` |
| 11 | Wire in `MainNavGraph` NavHost; remove stub | `core/navigation/MainNavGraph.kt` |
| 12 | Add drawer destination if new top-level module | `Routes.kt` → `MainFeatureDestinations` |
| 13 | Add strings **in both** `strings.xml` and `strings-te.xml` | Existing `nav_*`, `*_title` keys |
| 14 | Update module status table in this file + `README.md` | § Module implementation status |

### Target package layout

```
feature/<name>/
├── data/
│   ├── remote/       # Retrofit API + DTOs
│   ├── mapper/       # Entity ↔ Domain ↔ DTO
│   └── repository/   # RepositoryImpl
├── domain/
│   ├── model/
│   └── repository/   # Interface
├── presentation/
│   ├── list/         # Screen + ViewModel + UiState
│   ├── detail/
│   └── form/
├── di/<Name>Module.kt
└── navigation/<Name>Navigation.kt
```

### Naming conventions

| Artifact | Pattern | Example |
|----------|---------|---------|
| Screen | `<Entity><Action>Screen` | `FarmerListScreen` |
| ViewModel | `<Entity><Action>ViewModel` | `FarmerListViewModel` |
| UiState | `<Entity><Action>UiState` | `FarmerListUiState` |
| Repository | `<Entity>Repository` | `FarmerRepository` |
| Entity | `<Entity>Entity` | `FarmerEntity` |
| Hilt module | `<Feature>Module` | `FarmerModule` |

---

## Architecture invariants

Do not violate these without an architecture review and doc updates.

### Offline-first

1. User action → write to **Room immediately** → UI shows success.
2. Repository sets `SyncStatus.PENDING_*` on embedded `SyncMetadata`.
3. Repository enqueues via **`OfflineSyncEngine`** (`enqueueCreate` / `enqueueUpdate` / `enqueueDelete`).
4. **WorkManager** (`SyncWorker`) processes `sync_queue` when online.

### Sync queue (centralized — no per-feature workers)

- Queue table: `sync_queue` (`SyncOperationEntity`).
- Handlers: one `SyncHandler` per entity type, registered in `core/sync/di/SyncModule.kt` via Hilt multibinding (`@StringKey("FARMER")`, etc.).
- Document/media uploads: `DocumentSyncHandler` + `DocumentUploadWorker` — **do not** build a parallel upload pipeline.
- Legacy feature workers (`FarmerSyncWorker`, `ExpenseSyncWorker`) delegate to the central engine; do not add new ones.

### MVVM + Clean Architecture

```
Compose Screen  →  ViewModel (StateFlow<UiState>)  →  Repository interface
                                                          ↓
                                              RepositoryImpl (Room + Retrofit + SyncEngine)
```

- ViewModels expose `StateFlow` with `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ...)`.
- Reads always return `Flow` from Room.
- Domain layer has no Android imports.

### Hilt

- Core bindings: `core/di/`.
- Feature bindings: `feature/<name>/di/<Name>Module.kt`.
- Retrofit APIs: `@Provides` from `@Named("authenticated_retrofit") Retrofit`.

### Navigation wiring

```
MainActivity
  └── KrishiFarmsNavHost          # Session gate (loading → login → main)
        └── MainNavGraph          # Drawer + TopAppBar + feature NavHost
              ├── farmerGraph()
              ├── workerRoutes()
              ├── documentRoutes()
              └── FeatureStubScreen  # unimplemented modules
```

Session gate: `KrishiFarmsNavHost` observes `AuthViewModel.sessionState`.

---

## Do NOT do (common agent mistakes)

| Mistake | Why it's wrong | Do instead |
|---------|----------------|------------|
| Duplicate sync logic in feature workers | Central engine replaced ad-hoc sync | `OfflineSyncEngine.enqueue()` + `SyncHandler` |
| Use `feature/farmers` package | Does not exist; use `feature/farmer` | `feature/farmer/` |
| Skip `values-te/strings.xml` | App is bilingual (en + te) | Add every new `R.string.*` in both files |
| Hardcode user-facing text in Compose | Breaks i18n | `stringResource(R.string.*)` |
| Block UI on network for reads | Violates offline-first | Always read from Room `Flow` |
| Create parallel media upload pipeline | Document infra already exists | `DocumentRepository` + `DocumentUploadWorker` |
| Forget `SyncModule` handler registration | Ops sit in queue forever | `@Binds @IntoMap @StringKey("ENTITY")` |
| Wire nav without removing stub | Duplicate or dead routes | Replace `FeatureStubScreen` composable |
| Trust ARCHITECTURE.md package name | Doc says `com.krishifarms.crm` | Use `com.krishifarms.mobile` |
| Leave module status tables stale | Misleading for next agent session | Update `docs/AGENTS.md` + `README.md` |
| Add Gradle modules without team agreement | Repo is single-module monolith today | Keep code in `:app` until split is executed |

---

## Testing & build commands

**Prerequisites:** JDK 17, Android SDK 35, `local.properties` with `sdk.dir=...`

```bash
# Debug APK
./gradlew assembleDebug

# Install on device/emulator
./gradlew installDebug

# Unit tests
./gradlew test

# Lint (when configured)
./gradlew lint
```

Debug builds use the **staging** API. Release uses production URL and ProGuard.

No CI workflows (`.github/workflows`) are configured yet.

---

## Cursor Cloud specific instructions

Environment provisioning (JDK 17, Android SDK 35, `local.properties`) is handled by the Cloud Agent update script; the notes below are durable caveats, not setup steps.

- **JDK must be 17, not 21.** The base image ships JDK 21 as system default, which KSP/Hilt/AGP 8.7 do not build cleanly against. Setup installs `openjdk-17` and exports `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` (plus `ANDROID_HOME=$HOME/android-sdk`) in `~/.bashrc`. Interactive shells pick this up; if you invoke Gradle from a non-login shell and hit obscure compile failures, first confirm `java -version` reports 17.
- **`local.properties` is gitignored** and points at `$HOME/android-sdk`. The update script recreates it on every startup, so do not commit it.
- **Standard commands** live in the "Testing & build commands" section above (`assembleDebug`, `testDebugUnitTest`, `lintDebug`). All three work headless.
- **`./gradlew lintDebug` currently exits non-zero** on a single pre-existing error (`StateFlowValueCalledInComposition` in `core/ui/rbac/DeleteActionFab.kt`); lint itself is functional — the failure is a real code issue, not an environment problem.
- **No `/dev/kvm`** → the emulator only runs under software emulation (QEMU TCG). It is usable but very slow: cold boot ~7 min, and heavy interaction triggers system/SystemUI ANR dialogs (tap "Wait"). Launch headless with:
  `emulator -avd <name> -no-accel -no-snapshot -no-audio -no-boot-anim -gpu swiftshader_indirect -no-window`.
  A `pixel_5` AVD named `krishi_test` on `system-images;android-35;google_apis;x86_64` is already created.
- **The app is login-gated behind Firebase Phone OTP** (`Send OTP` → backend `POST /auth/firebase-login`). The emulator has **no outbound network egress**, and OTP delivery needs a real/test phone number, so the login flow cannot be completed end-to-end in the cloud VM without a Firebase test phone number and network access. The login screen renders and accepts input; getting past it requires those externally-provided credentials.

---

## Documentation maintenance contract

**Every code change must update relevant docs in the same PR/commit.** Cursor enforces this via `.cursor/rules/documentation-maintenance.mdc`.

| Change type | Update |
|-------------|--------|
| New / completed feature module | Module table in **this file** + `README.md` § Implemented Modules |
| New package or top-level dir | Repository map in **this file** |
| Navigation route added/removed | **this file** (status table) + `README.md` § Navigation |
| Sync engine behavior | `docs/SYNC_ENGINE.md` |
| Architecture / layer boundaries | `docs/ARCHITECTURE.md` |
| Product scope / phases / design system | `docs/PRODUCT_ARCHITECTURE.md`, `docs/DESIGN_SYSTEM.md` |
| RBAC / permissions / role gating | `docs/RBAC_IMPLEMENTATION_PLAN.md` |
| Build / SDK / API URL changes | `README.md` Quick Reference |
| New doc file | `README.md` Documentation section + link from **this file** |

**`docs/AGENTS.md` is the single source of truth for agent onboarding.** Keep the module status table accurate — never leave it stale after shipping or stubbing a feature.

---

## Related documentation

| Document | Purpose |
|----------|---------|
| [README.md](../README.md) | Human-readable overview, tech stack, build instructions |
| [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) | **Design tokens:** Canopia-inspired colors, typography, shapes, `KfCard` |
| [MATERIAL_DESIGN.md](MATERIAL_DESIGN.md) | **M3 + Helvetica** on Android |
| [PRODUCT_ROADMAP_MOBILE.md](PRODUCT_ROADMAP_MOBILE.md) | Phased M1–M6 mobile rollout |
| [modules/COMMENTS.md](modules/COMMENTS.md) | Universal comments integration guide |
| [MATERIAL_DESIGN.md](MATERIAL_DESIGN.md) | **M3 theme:** Helvetica stack, device headers, M1 component patterns |
| [PRODUCT_ROADMAP_MOBILE.md](PRODUCT_ROADMAP_MOBILE.md) | **Mobile phases:** M0–M4 rollout plan |
| [modules/COMMENTS.md](modules/COMMENTS.md) | Comments API, `CommentThread`, RBAC, embedding pattern |
| [PRODUCT_ARCHITECTURE.md](PRODUCT_ARCHITECTURE.md) | **Product spec:** multi-module layout, design system, bottom nav, roles, wireframes, phased rollout, migration |
| [RBAC_IMPLEMENTATION_PLAN.md](RBAC_IMPLEMENTATION_PLAN.md) | **RBAC rollout:** permission-driven UI, session model, navigation guards, migration phases |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Layer reference: Clean Architecture, Room schema, security, sync protocol |
| [SYNC_ENGINE.md](SYNC_ENGINE.md) | Sync queue, handlers, WorkManager, conflict resolution, UI components |
| [CONTRIBUTING.md](../CONTRIBUTING.md) | Contribution guidelines incl. doc update expectations for humans |

---

## Known open items

| Item | Detail |
|------|--------|
| Login field | App sends `mobile` in `LoginRequest` — backend accepts `mobile` (maps to `user.phone`) or `email` |
| RBAC | Login/refresh return `roles`, `permissions`, `accessibleModules`; debug uses `RBAC_STRICT_MODE=false` legacy fallback |
| Sync debug route | Wire `SyncDebugScreen` at `Routes.SYNC` (currently `FeatureStubScreen`) |
| Settings | Profile, language EN/TE, device details, sessions, logout |
| Comments | Online-only on farmer detail; offline cache planned M3 |
| Multi-module Gradle split | Commented in `settings.gradle.kts`; not executed |
| CI | No GitHub Actions; Android SDK not in CI |
| ARCHITECTURE.md package name | Target doc uses `com.krishifarms.crm`; code uses `com.krishifarms.mobile` |

---

*Last verified against branch `feature/device-push-notifications`. Update this file when module status or repo structure changes.*
