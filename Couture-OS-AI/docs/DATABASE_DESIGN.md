# Database Design

## ER diagram

```mermaid
erDiagram
  TENANT ||--o{ USER_ACCOUNT : has
  TENANT ||--o{ FASHION_BRAND : owns
  TENANT ||--o{ AUDIT_LOG : records
  FASHION_BRAND ||--o{ COLLECTION : creates
  FASHION_BRAND ||--o{ DESIGNER : employs
  COLLECTION ||--o{ GARMENT : contains
  COLLECTION ||--o{ SAMPLE : requests
  COLLECTION ||--o{ VIRTUAL_SHOWROOM : stages
  DESIGNER ||--o{ GARMENT : designs
  GARMENT ||--o{ GARMENT_COMPONENT : built_from
  GARMENT ||--o{ DESIGN_REVISION : revised_by
  GARMENT ||--o{ DESIGN_ASSET : documented_by
  GARMENT ||--o{ PRODUCTION_ORDER : produced_by
  GARMENT ||--o{ SUSTAINABILITY_RECORD : measured_by
  SUPPLIER ||--o{ FABRIC : provides
  FABRIC ||--o{ MATERIAL_BATCH : arrives_as
  FABRIC ||--o{ GARMENT_COMPONENT : selected_for
  FABRIC ||--o{ INVENTORY_ITEM : stocked_as
  GARMENT ||--o{ INVENTORY_ITEM : stocked_as
  PRODUCTION_ORDER ||--o{ PRODUCTION_STAGE : has
  PRODUCTION_ORDER ||--o{ QUALITY_INSPECTION : checked_by
  PRODUCTION_STAGE ||--o{ QUALITY_INSPECTION : sampled_at
```

## Tenancy

`TenantEntity` is the mapped superclass for studio-owned tables and contributes:

| Column | Type | Notes |
|---|---|---|
| `tenant_id` | bigint | Indexed, non-null; resolved from JWT |
| `created_at` | timestamp | Set on insert |
| `updated_at` | timestamp | Updated on change |

Repositories must query by tenant id. The database does not rely on a schema-per-tenant model in v1.

## Identity tables

### `tenant`

| Column | Type | Notes |
|---|---|---|
| `id` | bigint PK | Identity |
| `name` | varchar | Display name |
| `slug` | varchar unique | Login tenant key, e.g. `maison-aurelia` |
| `plan` | varchar | Defaults to `ATELIER` |
| `status` | varchar | Defaults to `ACTIVE` |
| `created_at` | timestamp | Creation time |

### `user_account`

Unique constraint `uk_user_tenant_email (tenant_id, email)`.

| Column | Type | Notes |
|---|---|---|
| `id` | bigint PK | Identity |
| `tenant_id` | bigint | Tenant scope |
| `email` | varchar(160) | Login identifier |
| `password_hash` | varchar(120) | BCrypt; never serialised |
| `full_name` | varchar(120) | Display name |
| `role` | varchar(40) | BRAND_MANAGER, DESIGNER, MANUFACTURER, SUSTAINABILITY_OFFICER, ANALYST, VIEWER |
| `active` | boolean | Disabled users cannot authenticate |

### `audit_log`

`id`, `tenant_id`, `actor_email`, `action`, `entity_type`, `entity_id`, `details`, `ip_address`, `created_at`.

## Brand and design tables

| Table | Key fields | Relationships |
|---|---|---|
| `fashion_brand` | id, name, tagline, story, logo_url, founded_year | Tenant-owned; has collections and designers |
| `designer` | id, full_name, email, bio, specialty | Belongs to brand; creates garments |
| `collection` | id, name, season, year, description, hero_tagline, lifecycle_status, palette_json, cover_image_url | Belongs to brand; has garments, samples, showrooms |
| `garment` | id, name, sku, category, silhouette, description, status, ai_generated, glb_url, colorway, palette_json, sell_price | Collection, designer; components, revisions, assets, orders, sustainability |
| `garment_component` | id, name, component_type, quantity, notes | Garment and optional fabric |
| `design_revision` | id, revision_number, summary, changes_json, ai_generated, created_by | Garment |
| `design_asset` | id, name, asset_type, url, storage_key, ai_generated, content_type, size_bytes, checksum, uploaded_by | Garment, collection |
| `sample` | id, sample_code, status, due_date, notes | Collection, garment |

Garment statuses include `DRAFT`, `SAMPLE`, `AI_CONCEPT`, `APPROVED`, `IN_PRODUCTION`; collection lifecycle includes `CONCEPT` and later stages. AI concepts require explicit review before approval.

## Material tables

| Table | Key fields | Relationships |
|---|---|---|
| `supplier` | id, name, country, contact_email, phone, certifications, rating, sustainability_score | Has fabrics |
| `fabric` | id, name, sku, composition, weight_gsm, price_per_meter, color_hex, properties_json, sustainability_score, care_instructions, stretch_percent | Supplier; batches, components, inventory |
| `material_batch` | id, batch_code, quantity_meters, origin_country, received_at, traceability_code, status, notes | Fabric |
| `inventory_item` | id, kind, location, quantity, unit, reorder_point | Fabric or garment |

`supplier.rating` is a `Double` without precision/scale because rating is not a fixed-decimal currency field. Fabric prices use `BigDecimal`.

## Production tables

| Table | Key fields | Relationships |
|---|---|---|
| `production_order` | id, order_number, quantity, status, line_name, due_date, unit_cost, factory_name | Garment; stages and inspections |
| `production_stage` | id, name, sequence, status, planned_hours, actual_hours, started_at, completed_at | Order |
| `quality_inspection` | id, inspection_type, result, defects_found, inspector, notes, inspected_at | Order, optional stage |

Stages are ordered by `sequence`; the API enforces valid stage transitions and quality results.

## Sustainability table

`sustainability_record`: garment (optional), record_type, material_recovered_kg, co2_saved_kg, status, notes, partner_name, recorded_at. Analytics compute recovered mass, CO2 savings, disposal mass and circularity percentage.

## Experience and intelligence tables

| Table | Key fields |
|---|---|
| `fashion_trend` | season, category, title, direction, confidence, source, summary, color_hexes, observed_at |
| `virtual_showroom` | collection, name, slug unique, theme_json, published, hero_image_url, soundtrack_url, description |

`virtual_showroom.slug` drives the public route `/showcase/:slug`; only published showrooms should be publicly readable.

## Migration strategy

- Canonical PostgreSQL migration: `backend/src/main/resources/db/migration/V1__initial_schema.sql`.
- Flyway runs automatically on backend startup in the default profile.
- Hibernate `ddl-auto: validate` confirms entity/schema alignment in PostgreSQL.
- H2 profile uses `create-drop` and Flyway disabled for fast tests.
- Add new schema changes as `V2__...sql`, never edit an applied migration.

## Indexing and integrity

- Primary keys are identity bigints.
- Tenant-owned queries should use composite indexes beginning with `tenant_id`.
- Unique constraints include tenant/email and showroom slug.
- Foreign keys preserve collection → garment, supplier → fabric and order → stage integrity.
- Deleting a parent with dependent records is intentionally restricted unless a service defines a safe cascade.
