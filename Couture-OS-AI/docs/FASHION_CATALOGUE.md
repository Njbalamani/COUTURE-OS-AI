# Fashion Catalogue

## Catalogue model

```mermaid
erDiagram
  FASHION_BRAND ||--o{ COLLECTION : owns
  FASHION_BRAND ||--o{ DESIGNER : employs
  COLLECTION ||--o{ GARMENT : includes
  DESIGNER ||--o{ GARMENT : designs
  GARMENT ||--o{ GARMENT_COMPONENT : composed_of
  FABRIC ||--o{ GARMENT_COMPONENT : selected_for
  SUPPLIER ||--o{ FABRIC : supplies
  GARMENT ||--o{ DESIGN_ASSET : documented_by
  GARMENT ||--o{ DESIGN_REVISION : revised_by
  COLLECTION ||--o{ SAMPLE : sampled_by
```

The catalogue is not a flat product list. It connects creative identity, garment construction, material provenance and digital assets.

## Garment attributes

| Attribute | Purpose | Example |
|---|---|---|
| `name` | Editorial name | Aurora Gown |
| `sku` | Tenant-unique identifier | AUR-GWN-001 |
| `category` | Merchandising family | Eveningwear |
| `silhouette` | Shape language | Column |
| `description` | Design intent | “Liquid column in champagne silk.” |
| `status` | Lifecycle state | `AI_CONCEPT`, `DRAFT`, `SAMPLE`, `APPROVED`, `IN_PRODUCTION` |
| `aiGenerated` | Provenance flag | true for AI concepts |
| `glbUrl` | Optional 3D model | `/api/assets/...` |
| `colorway` | Commercial colour name | Champagne Dawn |
| `paletteJson` | Colour story | `["#C9A227","#0B0B0D"]` |
| `sellPrice` | Commercial price | `2450.00` |

## Collection attributes

Name, season, year, description, hero tagline, lifecycle status, palette JSON and cover image URL. Collections group garments, samples and showrooms.

## Material catalogue

| Entity | Key attributes |
|---|---|
| Supplier | Name, country, contact, certifications, rating, sustainability score |
| Fabric | Name, SKU, composition, weight GSM, price/metre, colour, properties, care, sustainability score, stretch % |
| Material batch | Batch code, metres, origin country, received date, traceability code, status |
| Inventory item | Kind (fabric/garment), location, quantity, unit, reorder point |

## Filtering and search

Implemented:

- Collection-scoped garment listing: `GET /api/garments?collectionId=...`.
- Status and lifecycle grouping in the UI.
- Audit text filter (client-side over the current page).
- Inventory/batch summary filtering in the textiles page.

Not implemented:

- Elasticsearch/OpenSearch.
- Full-text garment search.
- Faceted catalogue search across all attributes.
- Marketplace or external catalogue synchronisation.

## Catalogue management workflow

```mermaid
flowchart LR
  Brand[Create brand] --> Collection[Create collection]
  Collection --> Garment[Create garment]
  Designer --> Garment
  Garment --> Component[Add components]
  Fabric --> Component
  Garment --> Asset[Upload images / GLB]
  Garment --> Revision[Add revision]
  Garment --> Status[Advance lifecycle]
  Status --> Showroom[Add to showroom]
```

## Data quality rules

- SKU unique within tenant.
- Garment must belong to a tenant-owned collection.
- Component fabric must belong to the tenant.
- AI concepts cannot jump directly to approved; a reviewer note is required.
- Upload content type and size are validated.
- Status transitions follow the declared state graph.

## Seed catalogue

`DataSeeder.java` creates the demo tenant `maison-aurelia` with three brands, designers, six garments, fabrics, suppliers, batches, inventory, production orders, quality records, sustainability records and the published `aurora-runway` showroom. This is synthetic demonstration data.
