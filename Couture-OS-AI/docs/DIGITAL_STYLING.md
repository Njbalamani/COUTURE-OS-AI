# Digital Styling

## Scope

Digital styling in COUTURE OS AI means **design assistance**: seasonal palettes, concept directions, fabric selection and garment composition. It does not mean a fully autonomous stylist or virtual try-on.

## Implemented styling workflow

```mermaid
flowchart TB
  Brief[Season + category + notes] --> Design[Design recommendation]
  Brief --> Palette[Palette intelligence]
  Brief --> Materials[Material recommendation]
  Design --> Review[Designer review]
  Palette --> Review
  Materials --> Review
  Review --> Garment[Garment draft]
  Garment --> Components[Components + fabrics]
  Components --> Showroom[Stylised digital look]
  Showroom --> Public[Optional published showcase]
```

## Styling inputs

| Input | Source | Example |
|---|---|---|
| Season | User | `SS26` |
| Category | User | `Eveningwear` |
| Palette hints | User | `#C9A227`, `#0B0B0D` |
| Notes | User | “liquid drape, restrained gold” |
| Priorities | User | `sustainability`, `drape` |
| Fabric attributes | Database | composition, weight, stretch, price, score |
| Garment attributes | Database | silhouette, colourway, collection |

## Styling outputs

- Three concept-only design recommendations with palette, silhouette, fabric story and rationale.
- Seasonal palette families with hex colours.
- Material rankings with transparent scores.
- Trend signals with confidence and source labels.
- Garment record and component composition for human refinement.

## Outfit generation

```mermaid
flowchart LR
  Wardrobe[Digital wardrobe] -.planned.-> Outfit[Outfit generator]
  Occasion[Occasion + weather + preference] -.planned.-> Outfit
  Outfit -.planned.-> Ranker[Outfit ranker]
  Ranker -.planned.-> Feedback[User feedback]
```

**Not implemented.** There is no outfit entity, no wardrobe ownership, no occasion model and no outfit generation API. The UI does not claim to create complete outfits automatically.

## User preference management

**Not implemented for styling.** The only persisted user attributes are identity, role and tenant. A safe future design requires:

1. Explicit consent and deletion controls.
2. Separation of sensitive body data from preference data.
3. Purpose limitation and retention periods.
4. A preference schema version and audit trail.
5. No use of private images for model training without separate consent.

## Human review

AI-generated garments start as `AI_CONCEPT`. The backend requires a reviewer note before transition to `APPROVED`. This is a deliberate styling governance control: AI can propose; a human must accept responsibility.

## Limitations

- Recommendations are not personalised across sessions.
- Palette harmony is rule-based, not trend-trained.
- No size, fit, body-shape or fabric-drape physics.
- No virtual try-on on photography.
- Visual output is stylised and should not be used as a production tech pack.
