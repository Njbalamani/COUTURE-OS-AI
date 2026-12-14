# Digital Fashion

## Capability statement

COUTURE OS AI provides a **stylised digital fashion experience**: procedural garment forms, fabric-inspired materials, a runway scene, GLB loading and a public showcase. It is not a physical cloth simulator, a virtual try-on product or a production-grade 3D asset pipeline.

## Implemented scene architecture

```mermaid
flowchart TB
  Canvas[GarmentCanvas / ShowroomCanvas]
  Canvas --> Lights[Lighting rig]
  Canvas --> Pedestal[Pedestal + runway]
  Canvas --> DressForm[DressForm]
  Canvas --> Parts[GarmentPart variants]
  Canvas --> Fabric[FabricLook materials]
  Canvas --> GLB[GlbModel loader]
  Canvas --> Hotspots[Three.js HTML hotspots]
  Canvas --> Controls[Orbit controls]
```

Source: `frontend/src/three/garmentScene.tsx`.

## Digital runway workflow

```mermaid
sequenceDiagram
  actor M as Brand manager
  participant S as Showroom page
  participant B as Backend
  participant V as Public showcase
  M->>S: Select collection and theme
  S->>B: Save showroom
  M->>S: Publish
  S->>B: PATCH /api/showrooms/{id}/publish
  B-->>S: Published
  V->>B: GET /api/public/showrooms/{slug}
  B-->>V: Collection + garment look data
  V->>V: Build procedural or GLB scene
```

## Visual system

| Element | Treatment |
|---|---|
| Runway | Obsidian reflective plane with gold edge light |
| Dress form | Ivory/gold procedural torso |
| Garments | Parameterised silhouettes and fabric looks |
| Lighting | Warm key, rose/violet rim, soft ambient |
| Hotspots | Anchored labels for fabric and construction |
| Motion | Slow orbit and idle animation, not physical simulation |

## Asset support

- `glbUrl` on a garment can point to an uploaded GLB.
- Backend upload limits are 25 MB request, 25 MB model and 15 MB image by configuration.
- Current scene falls back to procedural garments when no GLB is available.
- Uploaded assets are tenant-scoped metadata; bytes are stored under `UPLOAD_DIR` or the container volume.

## Public showroom

- Route: `/showcase/:slug`.
- Default seed slug: `aurora-runway`.
- Public endpoint: `/api/public/showrooms/{slug}`.
- Only published showrooms should be discoverable.
- The public view exposes collection/look presentation data, not costs, suppliers or audit logs.

## Not implemented

- Cloth physics, collision, gravity or true drape.
- Body scanning, measurements or size recommendation.
- Virtual try-on on a user photograph.
- AR placement.
- Production render farm or asset optimisation pipeline.
- Marketplace purchase from the showroom.

## Security and consent

Only upload images/models with rights and consent. Treat body-related imagery as sensitive personal data. Do not use public showrooms to expose private client images. Validate MIME type, size and ownership before storage or display.
