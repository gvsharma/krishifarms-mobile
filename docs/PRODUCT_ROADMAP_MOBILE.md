# KrishiFarms Mobile — Product Roadmap (M1–M6)

Phased rollout for the Android app. Aligns with [PRODUCT_ARCHITECTURE.md](PRODUCT_ARCHITECTURE.md) backend phases where noted.

## M1 — Material, accountability, comments shell ✅ (this branch)

| Deliverable | Status |
|-------------|--------|
| Material 3 theme + Helvetica typography | ✅ |
| Device headers (`X-Device-Id`, `X-Client-Type`) | ✅ |
| Universal `CommentThread` + Farmer detail embed | ✅ |
| Settings shell (profile, role, logout, sync debug link) | ✅ |
| `GET auth/me` on app resume | ✅ |
| Delete action RBAC hardening (Manager, `*_DELETE`) | ✅ |

## M2 — Comments + tags everywhere

- Embed `CommentThread` on procurement, expense, worker, document detail screens
- Tag chips UI (`TAG_VIEW` / `TAG_MANAGE`)
- Offline comment draft (local-only until online)
- Language toggle in Settings (en/te)

## M3 — Bottom navigation shell

- Replace drawer-primary with 5-tab bottom nav (Home, Operations, Collect, Finance, More)
- Dashboard as Home tab; move Settings/Sync under More
- Biometric app lock (optional)

## M4 — Collections fast-entry

- Collection fast-entry flow (P0 field ops)
- Farmer payments list + create
- Global search overlay

## M5 — Finance completion

- Expense / payment approval flows
- Outgoing payments module
- Pull sync worker + conflict resolution UI

## M6 — Fleet + scale

- Vehicles, trips, assets, rentals screens
- FCM push + deep links
- Multi-module Gradle split (`:core:ui`, `:feature:*`)
- Production hardening (ProGuard rules audit, CI)

---

**Current branch:** `feature/material-comments-phase1`  
**Next recommended:** M2 — roll comments to remaining detail screens + tags.
