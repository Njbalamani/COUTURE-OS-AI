import { FormEvent, useEffect, useMemo, useState } from "react";
import { api, errorMessage } from "../api/client";
import type {
  Collection,
  DesignRecommendation,
  Fabric,
  Garment,
  GarmentComponent,
  GarmentStatus,
  Revision
} from "../api/types";
import { useApi } from "../hooks/useApi";
import {
  Badge,
  Empty,
  ErrorAlert,
  Loading,
  OkAlert,
  PageHeader,
  StatusBadge,
  Swatches
} from "../components/ui";
import { formatDate, formatMoney, parsePalette } from "../lib/format";

interface Lifecycle {
  garment: Garment;
  components: GarmentComponent[];
  revisions: Revision[];
}

const TRANSITIONS: Record<GarmentStatus, GarmentStatus[]> = {
  AI_CONCEPT: ["DRAFT", "IN_REVIEW"],
  DRAFT: ["IN_REVIEW", "SAMPLE", "ARCHIVED"],
  IN_REVIEW: ["DRAFT", "SAMPLE", "ARCHIVED"],
  SAMPLE: ["APPROVED", "IN_REVIEW", "ARCHIVED"],
  APPROVED: ["IN_PRODUCTION", "ARCHIVED"],
  IN_PRODUCTION: ["APPROVED", "ARCHIVED"],
  ARCHIVED: ["DRAFT"]
};

export default function Studio() {
  const collections = useApi<Collection[]>(() => api.get("/collections"));
  const garments = useApi<Garment[]>(() => api.get("/garments"));
  const fabrics = useApi<Fabric[]>(() => api.get("/fabrics"));
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [season, setSeason] = useState("SS26");
  const [aiCategory, setAiCategory] = useState("Eveningwear");
  const [recommendation, setRecommendation] = useState<DesignRecommendation | null>(null);

  const [form, setForm] = useState({
    collectionId: "",
    name: "",
    sku: "",
    category: "Eveningwear",
    silhouette: "",
    colorway: "",
    sellPrice: "",
    description: ""
  });
  const [statusTarget, setStatusTarget] = useState("");
  const [statusNote, setStatusNote] = useState("");
  const [componentForm, setComponentForm] = useState({ name: "", componentType: "SHELL", fabricId: "", quantity: "1" });
  const [revisionSummary, setRevisionSummary] = useState("");

  const lifecycle = useApi<Lifecycle | null>(
    () => (selectedId ? api.get<Lifecycle>(`/garments/${selectedId}/lifecycle`) : Promise.resolve(null)),
    [selectedId]
  );

  useEffect(() => {
    if (selectedId === null && garments.data?.length) setSelectedId(garments.data[0].id);
  }, [garments.data, selectedId]);

  useEffect(() => {
    if (!form.collectionId && collections.data?.length) {
      setForm((current) => ({ ...current, collectionId: String(collections.data![0].id) }));
    }
  }, [collections.data, form.collectionId]);

  const selected = lifecycle.data?.garment || garments.data?.find((garment) => garment.id === selectedId) || null;
  const availableTransitions = selected ? TRANSITIONS[selected.status] : [];
  const palette = useMemo(() => parsePalette(selected?.paletteJson || selected?.collection?.paletteJson), [selected]);

  useEffect(() => {
    setStatusTarget("");
    setStatusNote("");
  }, [selectedId]);

  function flash(text: string) {
    setMessage(text);
    setError(null);
  }

  function fail(err: unknown) {
    setError(errorMessage(err));
    setMessage(null);
  }

  async function createGarment(event: FormEvent) {
    event.preventDefault();
    if (!form.collectionId) return fail("Choose a collection first.");
    setBusy(true);
    try {
      const created = await api.post<Garment>("/garments", {
        collectionId: Number(form.collectionId),
        name: form.name,
        sku: form.sku,
        category: form.category,
        silhouette: form.silhouette || null,
        colorway: form.colorway || null,
        description: form.description || null,
        sellPrice: form.sellPrice ? Number(form.sellPrice) : null,
        aiGenerated: false
      });
      await garments.reload();
      setSelectedId(created.id);
      setForm((current) => ({ ...current, name: "", sku: "", silhouette: "", colorway: "", sellPrice: "", description: "" }));
      flash(`Draft created · ${created.name} (${created.sku})`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function changeStatus(event: FormEvent) {
    event.preventDefault();
    if (!selected || !statusTarget) return;
    setBusy(true);
    try {
      await api.patch(`/garments/${selected.id}/status`, { status: statusTarget, note: statusNote || null });
      await Promise.all([garments.reload(), lifecycle.reload()]);
      flash(`${selected.name} moved to ${statusTarget.replaceAll("_", " ")}`);
      setStatusTarget("");
      setStatusNote("");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function addComponent(event: FormEvent) {
    event.preventDefault();
    if (!selected) return;
    setBusy(true);
    try {
      await api.post(`/garments/${selected.id}/components`, {
        name: componentForm.name,
        componentType: componentForm.componentType,
        fabricId: componentForm.fabricId ? Number(componentForm.fabricId) : null,
        quantity: Number(componentForm.quantity || 1)
      });
      await lifecycle.reload();
      setComponentForm({ name: "", componentType: "SHELL", fabricId: "", quantity: "1" });
      flash("Bill of materials updated.");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function addRevision(event: FormEvent) {
    event.preventDefault();
    if (!selected || !revisionSummary.trim()) return;
    setBusy(true);
    try {
      await api.post(`/garments/${selected.id}/revisions`, { summary: revisionSummary, aiGenerated: false });
      await lifecycle.reload();
      setRevisionSummary("");
      flash("Revision recorded.");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function runRecommendation() {
    setBusy(true);
    try {
      const result = await api.post<DesignRecommendation>("/intelligence/design-recommend", {
        season,
        category: aiCategory
      });
      setRecommendation(result);
      setError(null);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function createConcept(title: string, silhouette: string, colors: string[], category: string) {
    if (!form.collectionId) return fail("Choose a collection before creating an AI concept.");
    setBusy(true);
    try {
      const created = await api.post<Garment>("/garments", {
        collectionId: Number(form.collectionId),
        name: title,
        sku: `AI-${Date.now().toString().slice(-6)}`,
        category,
        silhouette,
        paletteJson: JSON.stringify(colors),
        colorway: colors[0] || null,
        aiGenerated: true
      });
      await garments.reload();
      setSelectedId(created.id);
      flash(`AI concept created · ${created.name}. Review before approval — a note is required.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  if (garments.loading && !garments.data) return <Loading label="Pulling atelier records" />;
  if (garments.error) return <ErrorAlert message={garments.error} />;

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Design Studio"
        title={
          <>
            Concepts, cut
            <br />
            and <em>consequence</em>.
          </>
        }
        description="Move a look from concept to sample with an explicit lifecycle, bill of materials, revisions and reviewer notes. AI concepts stay labelled until a human approves them."
        actions={<Badge tone="gold">{garments.data?.length || 0} garments</Badge>}
      />

      <ErrorAlert message={error} />
      <OkAlert message={message} />

      <div className="split">
        <div className="panel flush">
          <div className="panel-head" style={{ padding: "22px 24px 0" }}>
            <h2>Atelier register</h2>
            <span className="hint">Select a garment</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Garment</th>
                  <th>Collection</th>
                  <th>Status</th>
                  <th>Price</th>
                </tr>
              </thead>
              <tbody>
                {garments.data?.map((garment) => (
                  <tr
                    key={garment.id}
                    onClick={() => setSelectedId(garment.id)}
                    style={{ cursor: "pointer", background: garment.id === selectedId ? "rgba(201,162,39,0.06)" : undefined }}
                  >
                    <td>
                      <strong>{garment.name}</strong>
                      <span className="sub">{garment.sku} · {garment.category || "unclassified"}</span>
                    </td>
                    <td>{garment.collection?.name}</td>
                    <td>
                      <StatusBadge status={garment.status} ai={garment.aiGenerated} />
                    </td>
                    <td>{formatMoney(garment.sellPrice)}</td>
                  </tr>
                ))}
                {!garments.data?.length ? (
                  <tr>
                    <td colSpan={4}>
                      <Empty>No garments yet. Create a draft or ask AI for a concept.</Empty>
                    </td>
                  </tr>
                ) : null}
              </tbody>
            </table>
          </div>
        </div>

        <div className="panel">
          {selected ? (
            <>
              <div className="panel-head">
                <h2>{selected.name}</h2>
                <StatusBadge status={selected.status} ai={selected.aiGenerated} />
              </div>
              <div className="row between">
                <span className="tiny muted">{selected.sku}</span>
                <span className="tiny muted">{selected.collection?.name}</span>
              </div>
              <div className="row between section-gap">
                <Swatches colors={palette} />
                <span className="small muted">{formatMoney(selected.sellPrice)}</span>
              </div>
              <p className="small muted section-gap">{selected.description || "No atelier note yet."}</p>
              {selected.aiGenerated ? (
                <div className="ai-disclaimer section-gap">
                  <strong>AI concept</strong>
                  <br />
                  This look was generated. Approving it requires a reviewer note and keeps the AI origin in the audit
                  trail.
                </div>
              ) : null}

              <div className="section-title">Lifecycle</div>
              <form className="stack" onSubmit={changeStatus}>
                <label className="field">
                  Move to
                  <select value={statusTarget} onChange={(event) => setStatusTarget(event.target.value)}>
                    <option value="">Choose next state</option>
                    {availableTransitions.map((status) => (
                      <option key={status} value={status}>
                        {status.replaceAll("_", " ")}
                      </option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  Reviewer note {selected.aiGenerated && statusTarget === "APPROVED" ? "(required)" : "(optional)"}
                  <input
                    value={statusNote}
                    onChange={(event) => setStatusNote(event.target.value)}
                    placeholder="What changed and why it is ready?"
                  />
                </label>
                <button className="btn" disabled={busy || !statusTarget} type="submit">
                  Record transition
                </button>
              </form>

              <div className="section-title">Bill of materials</div>
              {lifecycle.data?.components.length ? (
                <div className="list-tight">
                  {lifecycle.data.components.map((component) => (
                    <div key={component.id}>
                      <div>
                        <strong>{component.name}</strong>
                        <span className="sub tiny muted">{component.componentType || "component"} × {component.quantity}</span>
                      </div>
                      <span className="small muted">{component.fabric?.name || "fabric TBD"}</span>
                    </div>
                  ))}
                </div>
              ) : (
                <Empty>No components recorded.</Empty>
              )}
              <form className="form-grid section-gap" onSubmit={addComponent}>
                <label className="field">
                  Component
                  <input
                    value={componentForm.name}
                    onChange={(event) => setComponentForm({ ...componentForm, name: event.target.value })}
                    required
                    placeholder="Bodice shell"
                  />
                </label>
                <label className="field">
                  Type
                  <select
                    value={componentForm.componentType}
                    onChange={(event) => setComponentForm({ ...componentForm, componentType: event.target.value })}
                  >
                    {["SHELL", "LINING", "TRIM", "HARDWARE", "INTERFACING"].map((type) => (
                      <option key={type} value={type}>
                        {type}
                      </option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  Fabric
                  <select
                    value={componentForm.fabricId}
                    onChange={(event) => setComponentForm({ ...componentForm, fabricId: event.target.value })}
                  >
                    <option value="">Unassigned</option>
                    {fabrics.data?.map((fabric) => (
                      <option key={fabric.id} value={fabric.id}>
                        {fabric.name}
                      </option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  Quantity
                  <input
                    type="number"
                    min={1}
                    value={componentForm.quantity}
                    onChange={(event) => setComponentForm({ ...componentForm, quantity: event.target.value })}
                  />
                </label>
                <button className="btn ghost full" type="submit" disabled={busy || !componentForm.name}>
                  Add component
                </button>
              </form>

              <div className="section-title">Revisions</div>
              {lifecycle.data?.revisions.length ? (
                <div className="list-tight">
                  {lifecycle.data.revisions.slice(0, 4).map((revision) => (
                    <div key={revision.id}>
                      <div>
                        <strong>r{revision.revisionNumber} · {revision.summary}</strong>
                        <span className="sub tiny muted">{revision.createdBy} · {formatDate(revision.createdAt)}</span>
                      </div>
                      {revision.aiGenerated ? <Badge tone="gold">AI</Badge> : null}
                    </div>
                  ))}
                </div>
              ) : (
                <Empty>No revisions yet.</Empty>
              )}
              <form className="row section-gap" onSubmit={addRevision}>
                <input
                  style={{ flex: 1 }}
                  value={revisionSummary}
                  onChange={(event) => setRevisionSummary(event.target.value)}
                  placeholder="Describe this revision"
                />
                <button className="btn ghost small" type="submit" disabled={busy || !revisionSummary.trim()}>
                  Add revision
                </button>
              </form>
            </>
          ) : (
            <Empty>Select a garment to inspect its lifecycle.</Empty>
          )}
        </div>
      </div>

      <div className="split even section-gap">
        <div className="panel">
          <div className="panel-head">
            <h2>New draft</h2>
            <span className="hint">Human-authored</span>
          </div>
          <form className="form-grid" onSubmit={createGarment}>
            <label className="field">
              Collection
              <select
                value={form.collectionId}
                onChange={(event) => setForm({ ...form, collectionId: event.target.value })}
                required
              >
                <option value="">Choose collection</option>
                {collections.data?.map((collection) => (
                  <option key={collection.id} value={collection.id}>
                    {collection.name} · {collection.season} {collection.year}
                  </option>
                ))}
              </select>
            </label>
            <label className="field">
              Name
              <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required />
            </label>
            <label className="field">
              SKU
              <input
                value={form.sku}
                onChange={(event) => setForm({ ...form, sku: event.target.value })}
                required
                placeholder="MA-SS26-014"
              />
            </label>
            <label className="field">
              Category
              <input value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })} />
            </label>
            <label className="field">
              Silhouette
              <input
                value={form.silhouette}
                onChange={(event) => setForm({ ...form, silhouette: event.target.value })}
                placeholder="Column, A-line…"
              />
            </label>
            <label className="field">
              Sell price (EUR)
              <input
                type="number"
                min={0}
                value={form.sellPrice}
                onChange={(event) => setForm({ ...form, sellPrice: event.target.value })}
              />
            </label>
            <label className="field full">
              Atelier note
              <textarea
                value={form.description}
                onChange={(event) => setForm({ ...form, description: event.target.value })}
                placeholder="Construction intent, fabric story, styling notes"
              />
            </label>
            <button className="btn full" type="submit" disabled={busy || !form.name || !form.sku}>
              Create draft
            </button>
          </form>
        </div>

        <div className="panel">
          <div className="panel-head">
            <h2>AI concept studio</h2>
            <span className="hint">Development data</span>
          </div>
          <div className="form-grid">
            <label className="field">
              Season
              <input value={season} onChange={(event) => setSeason(event.target.value)} />
            </label>
            <label className="field">
              Category
              <input value={aiCategory} onChange={(event) => setAiCategory(event.target.value)} />
            </label>
            <button className="btn ghost full" onClick={runRecommendation} disabled={busy} type="button">
              Generate three concepts
            </button>
          </div>
          {recommendation ? (
            <div className="stack section-gap">
              {recommendation.recommendations.map((concept) => (
                <div key={concept.title} className="panel" style={{ background: "rgba(255,255,255,0.02)" }}>
                  <div className="row between">
                    <strong className="serif" style={{ fontSize: 19 }}>{concept.title}</strong>
                    <span className="score-ring">{Math.round(concept.confidence * 100)}%</span>
                  </div>
                  <div className="tiny muted section-gap">{concept.silhouette} · {concept.trendAnchor}</div>
                  <Swatches colors={concept.colors} />
                  <div className="chips section-gap">
                    {concept.materials.map((material) => (
                      <span className="pill" key={material}>{material}</span>
                    ))}
                  </div>
                  <p className="small muted section-gap">{concept.rationale}</p>
                  <button
                    className="btn ghost small"
                    type="button"
                    onClick={() => createConcept(concept.title, concept.silhouette, concept.colors, aiCategory)}
                    disabled={busy}
                  >
                    Create as AI concept
                  </button>
                </div>
              ))}
              <div className="ai-disclaimer">
                <strong>Concept only</strong>
                <br />
                These are AI-assisted ideas from a development model. They are not approved designs and require human
                review before sampling.
              </div>
            </div>
          ) : (
            <Empty>No concepts generated yet.</Empty>
          )}
        </div>
      </div>
    </div>
  );
}
