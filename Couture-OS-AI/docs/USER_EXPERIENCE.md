# User Experience

## Design language

COUTURE OS AI is designed as a quiet luxury atelier, not a generic admin dashboard.

| Token | Value |
|---|---|
| Obsidian | `#08070C` / `#0B0B0D` |
| Champagne gold | `#C9A227` / `#D8B46A` |
| Warm ivory | `#E8E2D4` |
| Pearl white | `#FFF9EF` |
| Deep burgundy | `#7A2E2E` |
| Midnight navy | `#101418` / `#2C3550` |
| Soft rose | `#E5A5C2` |
| Electric violet | `#9B6CFF` |
| Silver | `#B9A47C` / `#8C8C8C` |

Typography pairs an editorial serif for display with a clean sans-serif for operations and monospace for metadata. Section headers use eyebrow labels, large serif titles and restrained descriptions.

## Navigation

```mermaid
flowchart TB
  Login[Login] --> Dashboard
  Dashboard --> Atelier[Atelier group]
  Atelier --> Collections[Collections / Studio]
  Atelier --> Garment[Garment lab]
  Atelier --> Intelligence
  Dashboard --> Production[Production group]
  Production --> Textiles
  Production --> Manufacturing
  Production --> Sustainability
  Dashboard --> Experience[Experience group]
  Experience --> Showroom
  Experience --> Audit
  Public[Public showcase] --> ShowroomScene[3D runway]
```

## Pages

| Route | Page | Purpose |
|---|---|---|
| `/login` | Login | Tenant-aware demo sign-in |
| `/` | Dashboard | Studio pulse, collections, production and trends |
| `/studio` | Studio | Collections and samples |
| `/garment-studio` | Garment Studio | Garments, components, revisions, lifecycle |
| `/intelligence` | Intelligence | AI concepts, classification, trends, palettes, forecasts |
| `/textiles` | Textiles | Suppliers, fabrics, batches, inventory |
| `/manufacturing` | Manufacturing | Orders, stages, quality inspections |
| `/sustainability` | Sustainability | Recovery, CO2, circularity |
| `/showroom` | Showroom | Curated digital looks and publishing |
| `/audit` | Audit | Role-restricted tenant audit ledger |
| `/showcase/:slug` | Public Showcase | Published immersive collection |

## Primary journeys

### Designer creates a concept

1. Sign in and read the dashboard.
2. Open Intelligence for palette and trend signals.
3. Create or select a collection in Studio.
4. Add a garment and components in Garment Studio.
5. Optionally classify an image or request a concept.
6. Review AI output; a reviewer note is required before approval.

### Manufacturer moves an order

1. Open Manufacturing.
2. Create a production order for an eligible garment.
3. Add ordered stages.
4. Update stage status and record inspections.
5. Dashboard and analytics reflect the current load.

### Brand manager publishes a showroom

1. Curate looks in Showroom.
2. Choose theme and collection.
3. Publish the showroom.
4. Share `/showcase/aurora-runway` without exposing private studio data.

## Interface components

| Component | Responsibility |
|---|---|
| `Layout` | Grouped navigation, brand mark, session identity |
| `PageHeader` | Editorial eyebrow, title, description, actions |
| `Stat` | High-level metric |
| `Badge` / `StatusBadge` | State and provenance |
| `BarList` | Ranked distributions |
| `Swatches` | Palette display |
| `ErrorAlert` / `OkAlert` | Accessible feedback |
| `Empty` | Intentional zero-state |
| `Loading` | Atelier loading state |
| `GarmentCanvas` / `ShowroomCanvas` | Stylised 3D visuals |

## Responsive behaviour

- Navigation collapses for narrow screens; content grids reflow.
- Forms use full-width controls on mobile.
- Tables become horizontally scrollable rather than losing columns.
- The 3D canvas uses bounded aspect ratios and reduced visual density on small screens.

## Accessibility and content

- Semantic headings and labels are used for forms.
- Error and success messages are rendered as live text blocks, not colour alone.
- Focus styles are preserved in the CSS.
- Decorative SVG artwork has titles/descriptions.
- The interface does not rely on animation for comprehension.

## Screenshot policy

Screenshots in `assets/screenshots/` are captured from the running application. Conceptual artwork is clearly stored under `assets/illustrations/` and is never presented as a working interface.
