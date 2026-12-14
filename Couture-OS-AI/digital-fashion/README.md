# Digital Fashion

COUTURE OS AI includes a deliberately stylised digital fashion experience built with React Three Fiber. It is an editorial visualisation, not a physical cloth simulation.

## Implemented

| Capability | Status | Implementation |
|---|---|---|
| Procedural dress form | Implemented | `frontend/src/three/garmentScene.tsx` |
| Garment part variants | Implemented | `DressForm`, `GarmentPart` |
| Fabric look and hotspot labels | Implemented | `FabricLook`, `three-hotspot` styles |
| GLB garment loading | Implemented | `GlbModel` via `@react-three/drei` |
| Virtual showroom scene | Implemented | `ShowroomCanvas`, runway and pedestal |
| Public showroom | Implemented | `/showcase/:slug`, `PublicShowcase.tsx` |
| AI concept visualisation | Implemented | `AI_CONCEPT` garments can be displayed with safe fallbacks |
| True cloth physics | Not implemented | No simulation engine or collision solver |
| Virtual try-on on user photography | Not implemented | Planned |

## Visual identity

The scene uses an obsidian runway, champagne-gold accents, rose and violet lighting, and a restrained editorial composition. All artwork in `assets/illustrations/` is original SVG created for this project.

## Asset policy

Only upload models and images you have rights to use. The backend validates file type and size, but operators remain responsible for content licensing and privacy.
