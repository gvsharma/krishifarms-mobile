# Changelog — KrishiFarms Mobile

## [Unreleased]

### Added

- **Admin CRUD (`feature/admin/`)** — Admin hub tile in More + Settings for OWNER/MANAGER; catalog list/create/edit for crop types, vehicle types, activity types, buyers, agents, expense categories, payment modes; villages read-only; users list/create/edit (no delete); owner-only delete on catalogs; EN + TE strings; dashboard Admin quick action
- **Play Store release guide** — `docs/PLAY_STORE_RELEASE.md` (signing, Firebase SHA, store assets, listing copy, data safety, rollout tracks)
- **More hub (2A)** — bottom-nav More opens `MoreScreen` (RBAC module grid from `DynamicMenuProvider`); Settings is a tile, not the tab itself (`Routes.MORE`)
- **Home / Dashboard polish (2B)** — greeting header, permission-gated quick-action chips (Farmers / Procurement / Documents), Today's summary cards; drawer label "All modules"
- **FCM push** — `firebase-messaging`, `KrishiFirebaseMessagingService`, `DevicesApi` (`POST/DELETE devices/push-tokens`); register after login / revoke on logout; CRM notification channel + pending deep-link extras (`procurement` / `farmer_comment` / `document`)
- **Locale EN/TE** — DataStore `LocalePreferences` + `AppCompatDelegate.setApplicationLocales`; Settings language switcher; `PATCH users/me` with `preferred_locale`; sync from login/`/auth/me`
- **Settings device sessions** — this-device details (model, Android, app version, device_id); `GET/DELETE users/me/sessions`
- **Procurement M2** (`feature/procurement-m2`) — align `ProcurementApi` with Phase 2b backend (create draft, submit, weighment, apply-price, confirm); simplified create wizard (farmer, crop type, bags, weight); `CommentThread` on procurement detail; reference data from `/farmers` + `/crop-types`
- Room v6: `procurement_number`, `status`, `procurement_date` on local procurements table

### Changed

- `CreateProcurementRequest` payload matches backend (`farmer_id`, `crop_type_id`, `village_id`, `procurement_date`, `bag_count`)
- Sync handler uses `Idempotency-Key` header and updated response envelope
- Settings screen expanded for language, device info, and active logins
- Bottom-nav More always visible; top bar titles Home / More for shell tabs
