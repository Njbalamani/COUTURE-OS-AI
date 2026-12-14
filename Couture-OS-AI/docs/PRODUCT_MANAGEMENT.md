# Product Management

## Scope

Product management covers the studio's internal product lifecycle: collections, garments, samples, material inventory, production orders, ordered stages, quality inspections and sustainability records. It is **not** a consumer shopping-cart or checkout system.

## Lifecycle

```mermaid
stateDiagram-v2
  [*] --> AI_CONCEPT: AI generated
  [*] --> DRAFT: Human created
  AI_CONCEPT --> DRAFT: review accepted
  AI_CONCEPT --> IN_REVIEW: send for review
  DRAFT --> IN_REVIEW
  DRAFT --> SAMPLE
  DRAFT --> ARCHIVED
  IN_REVIEW --> DRAFT
  IN_REVIEW --> SAMPLE
  IN_REVIEW --> ARCHIVED
  SAMPLE --> APPROVED
  SAMPLE --> IN_REVIEW
  SAMPLE --> ARCHIVED
  APPROVED --> IN_PRODUCTION
  APPROVED --> ARCHIVED
  IN_PRODUCTION --> APPROVED
  IN_PRODUCTION --> ARCHIVED
  ARCHIVED --> DRAFT
```

AI concept approval additionally requires a reviewer note at the API boundary.

## Production workflow

```mermaid
flowchart LR
  Garment[Approved garment] --> Order[Production order]
  Order --> Stages[Ordered stages]
  Stages --> Progress[Stage status updates]
  Progress --> Inspection[Quality inspection]
  Inspection --> Pass{Pass?}
  Pass -- yes --> Complete[Order progress]
  Pass -- no --> Rework[Rework / hold]
  Complete --> Sustainability[Sustainability record]
```

## Inventory

| Kind | Tracked fields |
|---|---|
| Fabric | Fabric reference, location, quantity, unit, reorder point |
| Garment | Garment reference, location, quantity in units, reorder point |

Inventory is a relational record, not a warehouse-management integration. There is no barcode scanner, purchase order, supplier portal or automated reorder engine.

## Quality

Inspections attach to an order and optionally a stage. Fields: inspection type, result, defects found, inspector, notes, timestamp. The UI surfaces inspection history; there is no statistical process control or AQL sampling engine.

## Sustainability

Records capture record type, recovered material kg, CO2 saved kg, status, partner and date. Analytics compute total recovered, disposed and circularity percentage.

## Shopping, cart and checkout

**Not implemented.** There is no cart, checkout, shipping, tax, payment, order fulfilment or customer account. The showroom is a presentation experience. Any future commerce module must be designed with PCI-aware payment handling and consumer privacy controls.

## Product analytics

Implemented internal analytics:

- Garment counts and status distribution.
- Collection progress.
- Production order/stage load.
- Quality inspection outcomes.
- Trend signals.
- Sustainability recovery and circularity.

Not implemented: sell-through, conversion, returns, customer lifetime value, market benchmarking.

## Workflow invariants

1. Garment must belong to a tenant-owned collection.
2. Components reference tenant-owned materials.
3. Status transitions follow the declared graph.
4. AI concepts require review before approval.
5. Production stages remain ordered and auditable.
6. Public showroom visibility requires publish state.
