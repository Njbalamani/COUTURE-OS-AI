# Project Overview

## Vision

COUTURE OS AI is a luxury fashion operating system that connects the poetry of haute couture with the discipline of modern software. It gives a fashion house one tenant-aware workspace for collections, garments, fabrics, suppliers, ateliers, production, sustainability, AI-assisted concepts and digital showrooms.

The design language is editorial and futuristic: obsidian, champagne gold, ivory, burgundy, midnight navy, rose and violet; anime-inspired original artwork; a quiet interface that lets the clothes lead.

## Problem statement

Fashion teams often work across disconnected spreadsheets, image folders, sample messages, factory emails and sustainability trackers. Creative decisions lose their context; a garment's fabric, revisions, production stage, quality record and showroom story are rarely available in one place. Small ateliers also lack an affordable, coherent way to experiment with AI concepts without pretending that synthetic intelligence is production truth.

COUTURE OS AI addresses that fragmentation with:

- One tenant-scoped source of truth from collection to component to production.
- Material and supplier traceability connected to garment decisions.
- Explainable AI assistance for classification, palettes, trends, demand and materials.
- A digital showroom experience that can be published without exposing private studio data.
- Explicit guardrails so AI-generated concepts cannot be silently approved.

## Objectives

1. Provide a coherent couture studio workspace with eleven purpose-built screens.
2. Preserve tenant isolation across all studio-owned records.
3. Connect creative, material, production and sustainability workflows.
4. Offer transparent, development-safe AI assistance with visible limitations.
5. Deliver a premium visual experience that still remains usable and responsive.
6. Make the system runnable locally with H2 and in containers with PostgreSQL/Flyway.
7. Document, test and package the implementation so another engineer can maintain it.

## Scope

### Implemented

| Domain | Implemented capability |
|---|---|
| Identity | JWT login, user roles, tenant context, audit log |
| Brand | Brand identity, designers, collections and lifecycle |
| Design | Garments, components, revisions, samples, design assets |
| Materials | Suppliers, fabrics, batches, inventory |
| Production | Orders, ordered stages, quality inspections |
| Sustainability | Material recovery, CO2 savings and partner records |
| Intelligence | Classification, similarity, trends, palettes, design, demand and material recommendations |
| Experience | Dashboard, studio, garment lab, textiles, manufacturing, sustainability, showroom, audit, login and public showcase |
| Digital fashion | Procedural and GLB garment visualisation, virtual runway |
| Operations | Docker Compose, Kubernetes manifests, health endpoints, tests and documentation |

### Planned or conceptual

- Outfit generation, virtual try-on on customer photographs and wardrobe ownership.
- Collaborative personalisation and consent-based style profiles.
- Live trend ingestion, marketplace connectors, shopping cart, checkout and payment.
- Production-scale image index, model registry, drift monitoring and human-in-the-loop labelling.
- Multi-language editorial content and accessibility certification.

## Personas

| Persona | Primary goals |
|---|---|
| Creative director / brand manager | Steer collections, approve concepts, publish showrooms |
| Designer | Develop garments, palettes, components and revisions |
| Manufacturer | Plan orders, stages and quality inspections |
| Sustainability officer | Trace materials and record recovery outcomes |
| Analyst | Read collection and production signals |
| Public visitor | Experience a published showroom without studio access |

## User journeys

```mermaid
journey
  title A couture concept becomes a showroom story
  section Discover
    Sign in to the atelier: 4: Designer
    Read collection dashboard: 5: Designer
    Review trend and palette intelligence: 4: Designer
  section Create
    Draft garment and components: 5: Designer
    Generate AI concept: 3: Designer
    Record reviewer note and approve: 5: Brand manager
  section Make
    Plan production order: 4: Manufacturer
    Pass quality inspection: 4: Manufacturer
    Log sustainability outcome: 4: Sustainability officer
  section Present
    Assemble digital runway: 5: Brand manager
    Publish public showcase: 5: Brand manager
    Explore showroom: 5: Visitor
```

## Success principles

- **Creative trust:** every AI output is explainable and labelled.
- **Operational truth:** a garment is more than an image; it has a bill of materials, revisions and production state.
- **Tenant safety:** studio data is scoped by tenant, not merely hidden in the UI.
- **Visual restraint:** luxury comes from hierarchy and negative space, not visual noise.
- **Honest engineering:** no fake screenshots, invented integrations or unverified deployment claims.

## Non-goals for v1

COUTURE OS AI v1 is not a consumer e-commerce checkout, a physical cloth simulator, a production fashion classifier, a live trend-scraping platform or a payment processor. Those remain future architecture.
