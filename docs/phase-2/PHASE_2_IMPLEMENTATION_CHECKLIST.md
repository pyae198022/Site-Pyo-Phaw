# PHASE 2 — IMPLEMENTATION CHECKLIST

## Implementation Tasks in Dependency Order

### 1. Database Configuration & Prerequisites

**Blocking prerequisites (code/config changes required BEFORE migrations can run):**
- [ ] Add `spring-boot-starter-data-jpa` dependency to `pom.xml` (currently MISSING)
- [ ] Remove the `DataSourceAutoConfiguration` exclusion from `Application.java` (currently excluded)
- [ ] Configure `spring.datasource.*` and `spring.flyway.*` properties
- [ ] Fix the mis-indented `management:` block in `application.yml` (currently nested under `spring:`)
- [ ] Use the confirmed database name: `sait_pyo_phaw` (replaces the existing default `agripredict`)
- [ ] Keep `spring.jpa.hibernate.ddl-auto=validate` (Flyway-managed; `validate` never modifies the schema)
- [ ] Enable `spring.flyway.enabled=true` only when a database is configured
- [ ] Verify HikariCP connection pool settings
- [ ] Test database connection without schema migration

**Configuration steps:**
- [ ] Verify PostgreSQL 17 is installed and accessible
- [ ] Create the `sait_pyo_phaw` database
- [ ] Configure database connection in `application.yml` using environment variables:
  - `AGRI_PREDICT_DB_URL=jdbc:postgresql://localhost:5432/sait_pyo_phaw`
  - `AGRI_PREDICT_DB_USERNAME=sait_pyo_phaw`
  - `AGRI_PREDICT_DB_PASSWORD=← placeholder`
- [ ] Set `spring.flyway.baseline-on-migrate=false` for new database
- [ ] Set `spring.flyway.validate-on-migrate=true`

### 2. Flyway Migrations

Create migration files in `src/main/resources/db/migration/`:
- [ ] `V1__users.sql` — Create `users` table with all columns, constraints, indexes
- [ ] `V2__farmer_profiles.sql` — Create `farmer_profiles` table; FK to `users` (RESTRICT)
- [ ] `V3__regions_and_townships.sql` — Create `regions` and `townships` tables; FK townships→regions (RESTRICT); `UNIQUE (region_id, name)` natural key for idempotent seeding
- [ ] `V4__farms.sql` — Create `farms` table; FK to `farmer_profiles` (RESTRICT) and `townships` (RESTRICT); `township_id` NOT NULL; no `region_id`; CHECK for area and GPS pair+range
- [ ] `V5__crop_categories.sql` — Create `crop_categories` table; add unique name constraint
- [ ] `V6__crops.sql` — Create `crops` table; FK to `crop_categories` and `farmer_profiles`; `category_id` NOT NULL; crop_type CHECK + ownership CHECK; `UNIQUE (id, crop_type)`; partial unique indexes `uq_official_crop_name` and `uq_custom_crop_name`
- [ ] `V7__crop_varieties.sql` — Create `crop_varieties` table; `crop_type` CHECK(`crop_type` = 'OFFICIAL'); composite FK `(crop_id, crop_type) → crops(id, crop_type)` (sole crop FK, no simple `crop_id` FK); `UNIQUE (id, crop_id)` for the `farm_crops` composite FK
- [ ] `V8__farm_crops.sql` — Create `farm_crops` table; FK to `farms` and `crops`; no `crop_type` column; `crop_variety_id` optional (nullable); composite FK `(crop_variety_id, crop_id) → crop_varieties(id, crop_id)` only (no separate simple variety FK); status CHECK; sown_area CHECK
- [ ] `V9__predictions.sql` — Create `predictions` table; `farmer_id` NOT NULL FK→`farmer_profiles` (RESTRICT); FK to `farms` (SET NULL); status CHECK; `UNIQUE (farmer_id, idempotency_key)`; input_snapshot/result_snapshot JSONB
- [ ] `V10__indexes.sql` — Add remaining performance indexes only (B-tree); do NOT create FK-referenced UNIQUE constraints here (they belong in V6/V7)
- [ ] `V11__myanmar_location_seeds.sql` — Insert the 15 region records only
- [ ] `V12__crop_category_seeds.sql` — Insert standard crop categories (optional)
- [ ] `V13__official_crop_seeds.sql` — Insert official crop records (optional)
- [ ] `V14__myanmar_township_reference_data.sql` — Add `name_mm`/`source_pcode`; seed 356 active townships with deterministic UUIDv5 IDs; require empty table
- [ ] `V15__crop_variety_seeds.sql` — Insert crop variety records for sample official crops (optional)

**Migration Guidelines**:
- Do NOT insert demo users, farms, or predictions
- Only essential master data (15 regions, 356 active townships, category definitions)
- Each schema migration must be safe/idempotent where possible (`CREATE TABLE IF NOT EXISTS`, `INSERT ... ON CONFLICT DO NOTHING`); V14 instead guards on an empty `townships` table and aborts rather than overwriting data
- Migrations must be reversible only via re-application, not automatic drop

### 3. Seed Data

- [ ] Region seeds: 15 Myanmar States/Regions/Naypyidaw
- [ ] Township seeds: Map 356 active townships to the 15 project regions (V14, from the approved verified dataset)
- [ ] Crop category seeds: Standard categories (e.g., "Food Crops", "Cash Crops", "Vegetables", "Fruits")
- [ ] Do NOT insert: demo farmers, farms, or predictions
- [ ] Seed data must be idempotent using valid natural conflict keys: regions/categories by their unique natural key; township V14 additionally requires an empty `townships` table and unique `source_pcode`
- [ ] Verify dataset license before using actual Myanmar location data (MIMU commercial-use permission is still pending)

### 4. JPA Entities

Create JPA entity classes (in `com.agripredict.entity` package):
- [ ] `User` entity — map all `users` columns; JPA Auditing for `created_at`/`updated_at`; soft delete via `status` column and `deleted_at`
- [ ] `FarmerProfile` entity — map all `farmer_profiles` columns; FK to `User` (RESTRICT); `@OneToOne`; NO GPS fields (GPS lives on `Farm`)
- [ ] `Region` entity — map all `regions` columns; `@OneToMany(mappedBy = "region")` townships
- [ ] `Township` entity — map all `townships` columns; FK to `Region` (RESTRICT); `@ManyToOne`; `(region_id, name)` natural key
- [ ] `Farm` entity — map all `farms` columns; FK to `FarmerProfile` (RESTRICT); `township` `@ManyToOne` (NOT NULL, RESTRICT); latitude/longitude nullable; `@OneToMany(mappedBy = "farm")` farm_crops; NO `region_id`, NO `gps_provided`
- [ ] `CropCategory` entity — map all `crop_categories` columns; `@OneToMany(mappedBy = "category")` crops
- [ ] `Crop` entity — map all `crops` columns; `@ManyToOne` category (NOT NULL); `@ManyToOne` farmer (optional); `cropType` CHECK + ownership CHECK; `UNIQUE (id, crop_type)`; partial unique indexes `uq_official_crop_name`/`uq_custom_crop_name`
- [ ] `CropVariety` entity — map all `crop_varieties` columns; composite FK to `Crop` via `@JoinColumns({crop_id, crop_type})` (RESTRICT); `@ManyToOne`; `UNIQUE (id, crop_id)`
- [ ] `FarmCrop` entity — map all `farm_crops` columns; `@ManyToOne` farm; `@ManyToOne` crop; `@ManyToOne` variety (optional); NO `crop_type`; status CHECK; sown_area CHECK; sowing/harvest date validation via `@AssertTrue` or `@PrePersist`/`@PreUpdate`; map composite variety FK via `@JoinColumns` on shared `crop_id`
- [ ] `Prediction` entity — map all `predictions` columns; `farmer_id` NOT NULL FK→`FarmerProfile` (RESTRICT); FK to `Farm` (SET NULL); `predictionType` CHECK; status CHECK; JSONB columns for snapshots; `UNIQUE (farmer_id, idempotency_key)`; retry count constraints

**Entity Design Guidelines**:
- Use `@Id` + `@GeneratedValue(strategy = GenerationType.UUID)` for UUIDs (JPA/Hibernate generates the UUID; the DB column has NO default, do NOT use `gen_random_uuid()` or `GenerationType.AUTO`, and do NOT use `@IdClass`);
- Use `@CreationTimestamp`/`@UpdateTimestamp` for `created_at`/`updated_at`
- Use `@JsonIgnoreProperties` or DTO projection when returning entities via API
- Use `fetch = FetchType.LAZY` by default
- Do NOT use `CascadeType.ALL`; use RESTRICT/SET NULL for FK policies
- Implement `Serializable` for all entities

### 5. Relationships

- [ ] Configure `@OneToOne(User)` on `FarmerProfile` with `optional = false`; `fetch = LAZY`; `cascade = {PERSIST}`
- [ ] Configure `@ManyToOne(FarmerProfile)` on `Farm` with `optional = false`; `fetch = LAZY`; `cascade = {PERSIST}`
- [ ] Configure `@ManyToOne(Township)` on `Farm` with `optional = false`; `fetch = LAZY`; `onDelete = ReferentialAction.RESTRICT`
- [ ] Configure `@ManyToOne(Region)` on `Township` with `optional = false`; `fetch = LAZY`; `cascade = {PERSIST}`; `onDelete = ReferentialAction.RESTRICT`
- [ ] Configure `@ManyToOne(CropCategory)` on `Crop` with `optional = false`; `fetch = LAZY` (category required for all crops)
- [ ] Configure `@ManyToOne(FarmerProfile)` on `Crop` with `optional = true`; `fetch = LAZY`; official crops have NULL; custom crops must have farmer_id
- [ ] Configure composite `@ManyToOne(Crop)` on `CropVariety` via `@JoinColumns` on `(crop_id, crop_type)` with `optional = false`; `fetch = LAZY`; `onDelete = ReferentialAction.RESTRICT`; no separate simple `crop_id` FK
- [ ] Configure `@ManyToOne(Farm)` on `FarmCrop` with `optional = false`; `fetch = LAZY`; `cascade = {PERSIST}`; `onDelete = ReferentialAction.RESTRICT`
- [ ] Configure `@ManyToOne(Crop)` on `FarmCrop` with `optional = false`; `fetch = LAZY`; `cascade = {PERSIST}`; `onDelete = ReferentialAction.RESTRICT`
- [ ] Configure `@ManyToOne(FarmerProfile)` on `Prediction` with `optional = false`; `fetch = LAZY`; `onDelete = ReferentialAction.RESTRICT`
- [ ] Configure `@ManyToOne(Farm)` on `Prediction` with `optional = true`; `fetch = LAZY`; `cascade = {DETACH}`; `onDelete = ReferentialAction.SET NULL`
- [ ] Add `@SQLRestriction` or native queries for case-insensitive name uniqueness on crops

### 6. Repositories

Create Spring Data JPA repositories:
- [ ] `UserRepository` — `findByEmailIgnoreCase(String email)`; `findByStatusAndDeletedAtIsNullOrderByCreatedAtDesc(String status)`
- [ ] `FarmerProfileRepository` — `findByUserId(UUID userId)`; `findByStatus(String status)`
- [ ] `RegionRepository` — `findByStatusOrderByName(String status)`; `findByNameIgnoreCase(String name)`
- [ ] `TownshipRepository` — `findByRegionIdOrderByName(UUID regionId)`; `findByRegionIdAndStatus(UUID regionId, String status)`
- [ ] `FarmRepository` — `findByFarmerIdOrderByCreatedAtDesc(UUID farmerId)`; `findByFarmerIdAndStatus(UUID farmerId, String status)`
- [ ] `CropCategoryRepository` — `findByStatusOrderByName(String status)`; `findByNameIgnoreCase(String name)`
- [ ] `CropRepository` — `findByCategoryIdOrderByName(UUID categoryId)`; `findByFarmerIdAndCropTypeOrderByName(UUID farmerId, String cropType)`; `findByNameIgnoreCaseAndFarmerId(String name, UUID farmerId)`
- [ ] `CropVarietyRepository` — `findByCropIdOrderByName(UUID cropId)`; `findByCropIdAndStatus(UUID cropId, String status)`
- [ ] `FarmCropRepository` — `findByFarmIdOrderBySowingDateDesc(UUID farmId)`; `findByFarmIdAndCropId(UUID farmId, UUID cropId)`; `findByStatusOrderBySowingDateDesc(String status)`
- [ ] `PredictionRepository` — `findByFarmerIdOrderByStartedAtDesc(UUID farmerId)`; `findByFarmerIdAndPredictionTypeOrderByStartedAtDesc(UUID farmerId, String predictionType)`; `findByIdempotencyKeyAndFarmerId(UUID idempotencyKey, UUID farmerId)`; `findByStatusAndStartedAfter(String status, Instant startedAfter)`; `findByStatusAndCompletedAfter(String status, Instant completedAfter)`

**Repository Guidelines**:
- Use Spring Data JPA native queries `@Query` for complex filtering
- Use `@Param` for named parameters
- Implement custom queries for pagination (`Pageable`); default page size 10; max page size 100
- Add Querydsl support if type-safe queries are needed
- Implement `ExistsQuery` for idempotency check before creating prediction

### 7. Database Tests

- [ ] Write integration tests using `@DataJpaTest`; transaction rollback after each test
- [ ] Test case-insensitive email uniqueness on `users`
- [ ] Test case-insensitive crop name uniqueness (official within category; custom within farmer)
- [ ] Test status constraint CHECK on all tables
- [ ] Test CHECK constraints on numeric precision (area > 0; farms lat/lon pair+range; retry_count >= 0)
- [ ] Test crop ownership CHECK: official ⇒ farmer_id NULL; custom ⇒ farmer_id NOT NULL; category_id NOT NULL
- [ ] Test farm GPS CHECK: both NULL or both present within ranges (no `gps_provided` column)
- [ ] Test farm township NOT NULL and township→farms RESTRICT
- [ ] Test predictions.farmer_id NOT NULL and `UNIQUE (farmer_id, idempotency_key)`
- [ ] Test foreign key RESTRICT behavior (cannot delete referenced records)
- [ ] Test prediction idempotency: duplicate request returns existing prediction
- [ ] Test farm crop status transitions: PLANNED → GROWING/CANCELLED; GROWING → HARVESTED/CANCELLED
- [ ] Test prediction status timeline: PENDING → SUCCESS/FAILED; timestamps populated correctly
- [ ] Test JSONB snapshot schema_version presence and format
- [ ] Test soft delete: `users.status = 'DELETED'` does not physical delete; `farmer_profiles.status = 'ARCHIVED'` restrictions
- [ ] Test unique constraint `(farmer_id, idempotency_key)` on predictions
- [ ] Test composite indexes perform well for pagination and filtering
- [ ] Test migration roll-forward on a clean database (Flyway Community has no `undo`; schema changes are re-applied, not auto-dropped)

### 8. Migration Validation

- [ ] Run `./mvnw flyway:migrate`; verify all 14 migrations apply successfully
- [ ] Run `./mvnw flyway:info`; verify migration status and version tracking
- [ ] Run `./mvnw flyway:baseline` only if adopting an existing schema (not needed for a brand-new database)
- [ ] Verify database schema matches expected ERD; use `./mvnw flyway:info` and `psql \d` commands
- [ ] Test migration on fresh database (delete data, re-run all migrations)
- [ ] Verify seed data is idempotent (re-run migration; no duplicate records)
- [ ] Check Flyway `baseline-on-migrate` behavior; set correctly for new vs. existing database

### 9. Referential Integrity Tests

- [ ] Test that deleting a `User` with associated `FarmerProfile` fails (RESTRICT)
- [ ] Test that deleting a `FarmerProfile` with associated `Farms` fails (RESTRICT)
- [ ] Test that deleting a `Region` with associated `Townships` fails (RESTRICT)
- [ ] Test that deleting a `Township` with associated `Farms` fails (RESTRICT)
- [ ] Test that deleting a `CropCategory` with associated `Crops` fails (RESTRICT)
- [ ] Test that deleting a `Crop` with associated `CropVarieties` fails (RESTRICT)
- [ ] Test that deleting a `Farm` with associated `FarmCrops` fails (RESTRICT)
- [ ] Test that deleting a `Crop` with associated `FarmCrops` fails (RESTRICT)
- [ ] Test that deleting a `CropVariety` with associated `FarmCrops` fails (RESTRICT)
- [ ] Test that deleting a `FarmerProfile` with associated `Predictions` fails (RESTRICT)
- [ ] Test that deleting a `Farm` with associated `Predictions` sets `farm_id` to NULL (SET NULL)
- [ ] Test CASCADE behavior is NOT used; only RESTRICT and SET NULL

### 10. Backup/Restore Verification

- [ ] Execute `pg_dump` backup of the `sait_pyo_phaw` database
- [ ] Restore backup to a fresh PostgreSQL instance
- [ ] Run all Flyway migrations on restored database; verify schema matches
- [ ] Verify data integrity after restore (counts, constraints, indexes)
- [ ] Test point-in-time recovery scenario (if using PostgreSQL backup features)
- [ ] Document backup frequency and retention policy

### 11. Additional Checklist Items

- [ ] Review all 10 tables for missing fields (per specification)
- [ ] Verify no GPS columns on `farmer_profiles`; GPS only on `farms` (no `gps_provided` anywhere)
- [ ] Verify `farms.township_id` NOT NULL; no `farms.region_id`; no `farmer_profiles.township_id`
- [ ] Verify `crops.category_id` NOT NULL and `UNIQUE (id, crop_type)` present
- [ ] Verify `predictions.farmer_id` NOT NULL
- [ ] Verify all relationships have correct cardinality per ERD
- [ ] Confirm all Foreign Key policies (RESTRICT/SET NULL) are correct
- [ ] Verify all UNIQUE and CHECK constraints are defined
- [ ] Verify all soft-delete rules are implemented (no physical deletion)
- [ ] Verify custom crop ownership rules (Farmers → own custom crops only)
- [ ] Verify variety-to-crop consistency (varieties only on official crops)
- [ ] Verify prediction snapshot rules (input required; result nullable; schema_version)
- [ ] Verify idempotency behavior (unique constraint; duplicate returns existing)
- [ ] Verify migration dependencies (V1→V15 order)
- [ ] Verify indexing redundancy (no unnecessary indexes)
- [ ] Verify PostgreSQL and JPA compatibility (dialect, types)
- [ ] Verify consistency with existing `AGENTS.md` (10-phase roadmap, preservation rules)
- [ ] Identify any conflicting or technically impossible requirements under "Open Questions"

### 12. Final Steps

- [ ] Add PostgreSQL CHECK constraint on `farms` for GPS pair+range: `(latitude IS NULL AND longitude IS NULL) OR (latitude IS NOT NULL AND longitude IS NOT NULL AND latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180)`
- [ ] Add variety ownership enforcement: `crop_variety_id` must belong to the same crop (`crop_id`) selected in `farm_crops`; `crop_variety_id` remains nullable
- [ ] Verify ML model output unit (compare training target vs. stored TONS)
- [ ] Document conversion responsibility in Spring Boot ML integration layer
- [ ] Verify the Mermaid ERD (`PHASE_2_ERD.md`) matches the final implemented schema
- [ ] Update `application.yml` with correct database configuration (see Section 1 prerequisites)
- [ ] Add `spring-boot-starter-data-jpa` to `pom.xml` (Flyway PostgreSQL support is bundled in `flyway-core` for Boot 3.2.x)
- [ ] Remove `DataSourceAutoConfiguration` exclusion from `Application.java`
- [ ] Run `./mvnw clean test`; verify all database tests pass
- [ ] Commit all changes; do not modify existing React or Python source files
- [ ] Record any open questions or technical conflicts for future resolution
- [ ] Await approval before Phase 3 (Authentication)