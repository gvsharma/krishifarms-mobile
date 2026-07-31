# Changelog — KrishiFarms Mobile

## [Unreleased]

### Fixed

- **Play photo/video policy** — remove `READ_MEDIA_IMAGES` / storage permissions; document and expense gallery picks use Android system photo picker (`PickVisualMedia`); strip merged storage permissions via manifest merger

### Added

- **Full Telugu locale coverage** — `Accept-Language` on API calls; catalog/location `name_te` via `LocalizedNames`; Telugu role/status/category labels; filled missing TE keys (sync + procurement wizard)
- **Admin user delete + Play Store legal UX** — `LegalApi` (`GET legal/privacy|account-deletion|legal`) + DTOs on authenticated Retrofit; `UsersApi.deleteMyAccount` (`DELETE users/me`); `AdminApi.deleteUser` + repository; OWNER-only user list delete (not self) with confirm dialog; Settings privacy policy link (API URL with vercel fallback) + Delete account dialog that clears session and logs out; EN + TE strings
- **Role × screen QA (CRM doc)** — audit matrix for OWNER/MANAGER/SUPERVISOR/DRIVER/AGENT/FARMER in CRM `docs/qa/ROLE_SCREEN_AUDIT.md`; notes P0 DRIVER Ops landing bug (`firstAccessibleRoute` omits `field_services`) and fleet stubs
- **Procurement per-bag weighment** — dedicated weighment screen for `pending_weighment` tickets; managers enter each bag weight, totals auto-calculate, submit via existing `POST /procurements/{id}/weighment` aggregate payload (`PROCUREMENT_UPDATE` gated)
- **Field-service vehicle work profiles** — Tractor/implements/Harvester, Trolley, Bolero, DCM, Pump, Drone questions on create; persisted in comments as `[kf:work]…[/kf:work]` JSON (web-compatible); `vehicle_type_id` sent on create; `WorkDetailsCodec` + unit test
- **Ralph Loop 2 (final)** — Field services list + create (`feature/fieldservices/`) with category chips, location cascade, large buttons; farmer form LocationCascade + sync sends `village_id` / `full_name` / `phone_primary`; procurement detail workflow actions (submit / weighment dialog / apply-price / confirm) when ticket is synced
- **ERP parity (Ralph Loop)** — `RoleLabels` (Admin/Owner, Farming/Vehicle Supervisor, …); `LocationCascade` + `LocationRepository` + `AdminApi` districts/mandals/filtered villages; procurement create buyer / payment terms / moisture / rate with `[kf:proc]` notes; `KfPrimaryButton` / `KfTextField`; Field services menu + stub (`FIELD_SERVICE_*`); unit test `RoleLabelsTest`
- **Play Store prep** — release signing via `keystore.properties`; assets in `docs/store-assets/` (512 icon, feature graphic, 2 screenshots); privacy policy HTML draft; upload-key SHA-1/SHA-256 added to Firebase `krishifarms-prod`
- **Admin CRUD (`feature/admin/`)** — Admin hub tile in More + Settings for OWNER/MANAGER; catalog list/create/edit for crop types, vehicle types, activity types, buyers, agents, expense categories, payment modes; villages read-only; users list/create/edit; owner-only delete on catalogs and users; EN + TE strings; dashboard Admin quick action
- **Play Store release guide** — `docs/PLAY_STORE_RELEASE.md` (signing, Firebase SHA, store assets, listing copy, data safety, rollout tracks)
- **More hub (2A)** — bottom-nav More opens `MoreScreen` (RBAC module grid from `DynamicMenuProvider`); Settings is a tile, not the tab itself (`Routes.MORE`)
- **Home / Dashboard polish (2B)** — greeting header, permission-gated quick-action chips (Farmers / Procurement / Documents), Today's summary cards; drawer label "All modules"
- **FCM push** — `firebase-messaging`, `KrishiFirebaseMessagingService`, `DevicesApi` (`POST/DELETE devices/push-tokens`); register after login / revoke on logout; CRM notification channel + pending deep-link extras (`procurement` / `farmer_comment` / `document`)
- **Locale EN/TE** — DataStore `LocalePreferences` + `AppCompatDelegate.setApplicationLocales`; Settings language switcher; `PATCH users/me` with `preferred_locale`; sync from login/`/auth/me`
- **Settings device sessions** — this-device details (model, Android, app version, device_id); `GET/DELETE users/me/sessions`
- **Procurement M2** (`feature/procurement-m2`) — align `ProcurementApi` with Phase 2b backend (create draft, submit, weighment, apply-price, confirm); simplified create wizard (farmer, crop type, bags, weight); `CommentThread` on procurement detail; reference data from `/farmers` + `/crop-types`
- Room v7: `farmers.village_id`; Room v6: `procurement_number`, `status`, `procurement_date` on local procurements table

### Changed

- Role and category display use string resources so Settings language switch updates roles/categories/statuses, not only chrome labels
- `CreateProcurementRequest` payload matches backend (`farmer_id`, `crop_type_id`, `village_id`, `procurement_date`, `bag_count`)
- Sync handler uses `Idempotency-Key` header and updated response envelope
- Settings screen expanded for language, device info, and active logins
- Bottom-nav More always visible; top bar titles Home / More for shell tabs
- Play release guide: Firebase Blaze/SMS OTP marked optional when Phone Auth OTP is not used
