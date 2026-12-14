# Database

The canonical schema lives in `backend/src/main/resources/db/migration/V1__initial_schema.sql` and is applied by Flyway. This folder is the database operations index; it does not contain a second copy of the schema, which avoids migration drift.

## Supported databases

| Profile | Database | Schema management |
|---|---|---|
| Default production-style | PostgreSQL 16 | Flyway, `ddl-auto: validate` |
| `h2` | H2 in PostgreSQL mode | Hibernate `create-drop`; Flyway disabled |

## Core table groups

| Group | Tables |
|---|---|
| Tenancy & identity | `tenant`, `user_account`, `audit_log` |
| Brand & design | `fashion_brand`, `designer`, `collection`, `garment`, `garment_component`, `design_revision`, `design_asset`, `sample` |
| Materials | `supplier`, `fabric`, `material_batch`, `inventory_item` |
| Production | `production_order`, `production_stage`, `quality_inspection` |
| Sustainability | `sustainability_record` |
| Experience | `fashion_trend`, `virtual_showroom` |

All tenant-owned tables carry `tenant_id`. Foreign keys preserve collection → garment → component/revision, supplier → fabric, and order → stage relationships. See `docs/DATABASE_DESIGN.md` for the ER diagram and constraints.

## Local PostgreSQL

```bash
docker compose up -d postgres
```

The Compose database is `coutureos`, user `couture`, password from `DB_PASSWORD` (default development value `couture`). Apply migrations by starting the backend; Flyway runs automatically.
