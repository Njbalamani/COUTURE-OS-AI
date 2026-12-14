# Styling Engine

This folder describes the styling domain boundary. COUTURE OS AI currently supports **design assistance** and **palette/material styling signals**, not a fully autonomous personal stylist.

## Capability status

| Capability | Status | Notes |
|---|---|---|
| Seasonal design recommendations | Implemented | `POST /api/intelligence/design-recommend` → AI `POST /v1/design/recommend` |
| Palette generation | Implemented | `POST /api/intelligence/palette` |
| Material scoring for a category | Implemented | `POST /api/intelligence/material-recommend` |
| Garment component composition | Implemented | `GarmentComponent` entity and garment studio UI |
| Styling rules persisted per user | Not implemented | No user style-profile entity exists |
| Outfit generation / virtual try-on | Not implemented | Planned conceptual module |
| Automated look book publication | Partially implemented | Showrooms can be published; look sequencing is curated, not generated |

## Implemented styling inputs

- Season, garment category, palette hints and free-text notes.
- Fabric composition, weight, price, stretch, sustainability score and colour.
- Garment category, silhouette, colourway and collection context.
- AI confidence and development-data metadata.

## Boundary

A production styling engine should add consent-based preference storage, wardrobe ownership, occasion and body-fit metadata, human review, and a feedback loop. Those are deliberately marked **planned** rather than simulated in the current UI.
