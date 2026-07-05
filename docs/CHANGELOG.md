# Changelog — KrishiFarms Mobile

## [Unreleased]

### Added

- **Procurement M2** (`feature/procurement-m2`) — align `ProcurementApi` with Phase 2b backend (create draft, submit, weighment, apply-price, confirm); simplified create wizard (farmer, crop type, bags, weight); `CommentThread` on procurement detail; reference data from `/farmers` + `/crop-types`
- Room v6: `procurement_number`, `status`, `procurement_date` on local procurements table

### Changed

- `CreateProcurementRequest` payload matches backend (`farmer_id`, `crop_type_id`, `village_id`, `procurement_date`, `bag_count`)
- Sync handler uses `Idempotency-Key` header and updated response envelope
