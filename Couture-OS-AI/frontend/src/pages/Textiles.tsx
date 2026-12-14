import { FormEvent, useMemo, useState } from "react";
import { api, errorMessage } from "../api/client";
import type { Fabric, InventoryItem, MaterialBatch, MaterialRecommendation, Supplier } from "../api/types";
import { useApi } from "../hooks/useApi";
import { Badge, ErrorAlert, Empty, Loading, OkAlert, PageHeader, StatusBadge, Stat, Swatches } from "../components/ui";
import { formatDate, formatMoney, formatNumber } from "../lib/format";

export default function Textiles() {
  const fabrics = useApi<Fabric[]>(() => api.get("/fabrics"));
  const suppliers = useApi<Supplier[]>(() => api.get("/suppliers"));
  const batches = useApi<MaterialBatch[]>(() => api.get("/batches"));
  const inventory = useApi<InventoryItem[]>(() => api.get("/inventory"));
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [fabricForm, setFabricForm] = useState({
    supplierId: "",
    name: "",
    sku: "",
    composition: "",
    weightGsm: "180",
    pricePerMeter: "",
    colorHex: "#C9A227",
    sustainabilityScore: "60"
  });
  const [batchForm, setBatchForm] = useState({ fabricId: "", batchCode: "", quantityMeters: "100", originCountry: "", notes: "" });
  const [materialCategory, setMaterialCategory] = useState("Eveningwear");
  const [materials, setMaterials] = useState<MaterialRecommendation | null>(null);

  const stats = useMemo(() => {
    const released = batches.data?.filter((batch) => batch.status === "RELEASED").length || 0;
    const meters = batches.data?.reduce((total, batch) => total + Number(batch.quantityMeters || 0), 0) || 0;
    const flagged = inventory.data?.filter(
      (item) => item.reorderPoint !== undefined && item.reorderPoint !== null && item.quantity <= item.reorderPoint
    ).length || 0;
    return { released, meters, flagged };
  }, [batches.data, inventory.data]);

  function flash(text: string) {
    setMessage(text);
    setError(null);
  }

  function fail(err: unknown) {
    setError(errorMessage(err));
    setMessage(null);
  }

  async function createFabric(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    try {
      const fabric = await api.post<Fabric>("/fabrics", {
        supplierId: fabricForm.supplierId ? Number(fabricForm.supplierId) : null,
        name: fabricForm.name,
        sku: fabricForm.sku,
        composition: fabricForm.composition || null,
        weightGsm: Number(fabricForm.weightGsm) || null,
        pricePerMeter: fabricForm.pricePerMeter ? Number(fabricForm.pricePerMeter) : null,
        colorHex: fabricForm.colorHex,
        sustainabilityScore: Number(fabricForm.sustainabilityScore) || null
      });
      await fabrics.reload();
      setFabricForm({ ...fabricForm, name: "", sku: "", composition: "", pricePerMeter: "" });
      if (!batchForm.fabricId) setBatchForm({ ...batchForm, fabricId: String(fabric.id) });
      flash(`${fabric.name} entered the fabric library.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function createBatch(event: FormEvent) {
    event.preventDefault();
    if (!batchForm.fabricId) return fail("Choose a fabric for the batch.");
    setBusy(true);
    try {
      const batch = await api.post<MaterialBatch>("/batches", {
        fabricId: Number(batchForm.fabricId),
        batchCode: batchForm.batchCode,
        quantityMeters: Number(batchForm.quantityMeters),
        originCountry: batchForm.originCountry || null,
        notes: batchForm.notes || null
      });
      await batches.reload();
      setBatchForm({ ...batchForm, batchCode: "", quantityMeters: "100", originCountry: "", notes: "" });
      flash(`Batch ${batch.batchCode} received · traceability ${batch.traceabilityCode}.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function setBatchStatus(batch: MaterialBatch, status: string) {
    setBusy(true);
    try {
      await api.patch(`/batches/${batch.id}/status`, { status });
      await batches.reload();
      flash(`${batch.batchCode} marked ${status.replaceAll("_", " ")}.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function recommendMaterials() {
    setBusy(true);
    try {
      const result = await api.post<MaterialRecommendation>("/intelligence/material-recommend", {
        category: materialCategory,
        priorities: ["sustainability", "traceability"]
      });
      setMaterials(result);
      setError(null);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  if (fabrics.loading && !fabrics.data) return <Loading label="Opening the textile library" />;
  if (fabrics.error) return <ErrorAlert message={fabrics.error} />;

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Textiles & Materials"
        title={
          <>
            Provenance in
            <br />
            every <em>thread</em>.
          </>
        }
        description="Fabric library, supplier network, traceable batches and inventory levels. Batch release gates keep untested material out of sampling."
        actions={<Badge tone="gold">{fabrics.data?.length || 0} fabrics</Badge>}
      />

      <ErrorAlert message={error} />
      <OkAlert message={message} />

      <div className="grid cols-4">
        <Stat label="Fabric library" value={formatNumber(fabrics.data?.length || 0)} note={<><strong>{suppliers.data?.length || 0}</strong> suppliers</>} />
        <Stat label="Batches released" value={formatNumber(stats.released)} note={<><strong>{batches.data?.length || 0}</strong> total batches</>} />
        <Stat label="Metres on file" value={formatNumber(stats.meters, 0)} note="Received batch volume" />
        <Stat label="Below reorder" value={formatNumber(stats.flagged)} note="Inventory watchlist" />
      </div>

      <div className="split section-gap">
        <div className="panel flush">
          <div className="panel-head" style={{ padding: "22px 24px 0" }}>
            <h2>Fabric library</h2>
            <span className="hint">Composition · price · score</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Fabric</th>
                  <th>Supplier</th>
                  <th>Composition</th>
                  <th>Gsm</th>
                  <th>€/m</th>
                  <th>Score</th>
                </tr>
              </thead>
              <tbody>
                {fabrics.data?.map((fabric) => (
                  <tr key={fabric.id}>
                    <td>
                      <div className="row" style={{ gap: 8 }}>
                        <span className="swatch" style={{ background: fabric.colorHex || "#E8E2D4", width: 14, height: 14 }} />
                        <div>
                          <strong>{fabric.name}</strong>
                          <span className="sub">{fabric.sku}</span>
                        </div>
                      </div>
                    </td>
                    <td>{fabric.supplier?.name || "—"}</td>
                    <td className="small">{fabric.composition || "—"}</td>
                    <td>{fabric.weightGsm || "—"}</td>
                    <td>{formatMoney(fabric.pricePerMeter)}</td>
                    <td>{fabric.sustainabilityScore ?? "—"}</td>
                  </tr>
                ))}
                {!fabrics.data?.length ? (
                  <tr>
                    <td colSpan={6}><Empty>No fabrics yet.</Empty></td>
                  </tr>
                ) : null}
              </tbody>
            </table>
          </div>
        </div>

        <div className="stack">
          <div className="panel">
            <div className="panel-head">
              <h2>Add fabric</h2>
              <span className="hint">Library entry</span>
            </div>
            <form className="form-grid" onSubmit={createFabric}>
              <label className="field">
                Supplier
                <select
                  value={fabricForm.supplierId}
                  onChange={(event) => setFabricForm({ ...fabricForm, supplierId: event.target.value })}
                >
                  <option value="">Unassigned</option>
                  {suppliers.data?.map((supplier) => (
                    <option key={supplier.id} value={supplier.id}>{supplier.name}</option>
                  ))}
                </select>
              </label>
              <label className="field">
                Name
                <input value={fabricForm.name} onChange={(event) => setFabricForm({ ...fabricForm, name: event.target.value })} required />
              </label>
              <label className="field">
                SKU
                <input value={fabricForm.sku} onChange={(event) => setFabricForm({ ...fabricForm, sku: event.target.value })} required />
              </label>
              <label className="field">
                Colour
                <input type="color" value={fabricForm.colorHex} onChange={(event) => setFabricForm({ ...fabricForm, colorHex: event.target.value })} />
              </label>
              <label className="field full">
                Composition
                <input
                  value={fabricForm.composition}
                  onChange={(event) => setFabricForm({ ...fabricForm, composition: event.target.value })}
                  placeholder="72% silk, 28% wool"
                />
              </label>
              <label className="field">
                Weight (gsm)
                <input
                  type="number"
                  min={10}
                  max={2000}
                  value={fabricForm.weightGsm}
                  onChange={(event) => setFabricForm({ ...fabricForm, weightGsm: event.target.value })}
                />
              </label>
              <label className="field">
                Price / metre
                <input
                  type="number"
                  min={0}
                  value={fabricForm.pricePerMeter}
                  onChange={(event) => setFabricForm({ ...fabricForm, pricePerMeter: event.target.value })}
                />
              </label>
              <label className="field">
                Sustainability score
                <input
                  type="number"
                  min={0}
                  max={100}
                  value={fabricForm.sustainabilityScore}
                  onChange={(event) => setFabricForm({ ...fabricForm, sustainabilityScore: event.target.value })}
                />
              </label>
              <button className="btn full" type="submit" disabled={busy || !fabricForm.name || !fabricForm.sku}>
                Add to library
              </button>
            </form>
          </div>

          <div className="panel">
            <div className="panel-head">
              <h2>AI material proposals</h2>
              <span className="hint">Development data</span>
            </div>
            <div className="row">
              <input value={materialCategory} onChange={(event) => setMaterialCategory(event.target.value)} />
              <button className="btn ghost small" type="button" onClick={recommendMaterials} disabled={busy}>
                Suggest
              </button>
            </div>
            {materials ? (
              <div className="list-tight section-gap">
                {materials.materials.map((material) => (
                  <div key={material.name} style={{ flexDirection: "column", alignItems: "stretch", gap: 6 }}>
                    <div className="row between">
                      <strong>{material.name}</strong>
                      <span className="tiny muted">{Math.round(material.score * 100)}%</span>
                    </div>
                    <span className="tiny muted">{material.composition}</span>
                    <Swatches colors={material.palette} />
                  </div>
                ))}
              </div>
            ) : (
              <Empty>Ask for material proposals by category.</Empty>
            )}
          </div>
        </div>
      </div>

      <div className="split section-gap">
        <div className="panel">
          <div className="panel-head">
            <h2>Material batches</h2>
            <span className="hint">Traceability</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Batch</th>
                  <th>Fabric</th>
                  <th>Metres</th>
                  <th>Trace code</th>
                  <th>Status</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {batches.data?.map((batch) => (
                  <tr key={batch.id}>
                    <td>
                      <strong>{batch.batchCode}</strong>
                      <span className="sub">{formatDate(batch.receivedAt)}</span>
                    </td>
                    <td>{batch.fabric?.name}</td>
                    <td>{formatNumber(batch.quantityMeters, 0)}</td>
                    <td className="code">{batch.traceabilityCode}</td>
                    <td><StatusBadge status={batch.status} /></td>
                    <td>
                      <div className="row">
                        {batch.status !== "RELEASED" ? (
                          <button className="btn ghost small" type="button" disabled={busy} onClick={() => setBatchStatus(batch, "RELEASED")}>
                            Release
                          </button>
                        ) : null}
                        {batch.status !== "QUARANTINED" ? (
                          <button className="btn danger small" type="button" disabled={busy} onClick={() => setBatchStatus(batch, "QUARANTINED")}>
                            Hold
                          </button>
                        ) : null}
                      </div>
                    </td>
                  </tr>
                ))}
                {!batches.data?.length ? (
                  <tr><td colSpan={6}><Empty>No batches received.</Empty></td></tr>
                ) : null}
              </tbody>
            </table>
          </div>
        </div>

        <div className="panel">
          <div className="panel-head">
            <h2>Receive batch</h2>
            <span className="hint">Goods in</span>
          </div>
          <form className="form-grid" onSubmit={createBatch}>
            <label className="field full">
              Fabric
              <select
                value={batchForm.fabricId}
                onChange={(event) => setBatchForm({ ...batchForm, fabricId: event.target.value })}
                required
              >
                <option value="">Choose fabric</option>
                {fabrics.data?.map((fabric) => (
                  <option key={fabric.id} value={fabric.id}>{fabric.name} · {fabric.sku}</option>
                ))}
              </select>
            </label>
            <label className="field">
              Batch code
              <input value={batchForm.batchCode} onChange={(event) => setBatchForm({ ...batchForm, batchCode: event.target.value })} required />
            </label>
            <label className="field">
              Quantity (m)
              <input
                type="number"
                min={0}
                value={batchForm.quantityMeters}
                onChange={(event) => setBatchForm({ ...batchForm, quantityMeters: event.target.value })}
              />
            </label>
            <label className="field full">
              Origin country
              <input value={batchForm.originCountry} onChange={(event) => setBatchForm({ ...batchForm, originCountry: event.target.value })} />
            </label>
            <label className="field full">
              Notes
              <textarea value={batchForm.notes} onChange={(event) => setBatchForm({ ...batchForm, notes: event.target.value })} />
            </label>
            <button className="btn full" type="submit" disabled={busy || !batchForm.batchCode || !batchForm.fabricId}>
              Receive batch
            </button>
          </form>
        </div>
      </div>

      <div className="panel section-gap">
        <div className="panel-head">
          <h2>Inventory positions</h2>
          <span className="hint">Warehouse ledger</span>
        </div>
        {inventory.data?.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Kind</th>
                  <th>Item</th>
                  <th>Location</th>
                  <th>Quantity</th>
                  <th>Reorder point</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {inventory.data.map((item) => {
                  const low =
                    item.reorderPoint !== undefined && item.reorderPoint !== null && item.quantity <= item.reorderPoint;
                  return (
                    <tr key={item.id}>
                      <td><Badge>{item.kind}</Badge></td>
                      <td><strong>{item.fabric?.name || item.garment?.name || "—"}</strong></td>
                      <td>{item.location}</td>
                      <td>{formatNumber(item.quantity, 1)} {item.unit}</td>
                      <td>{item.reorderPoint ?? "—"}</td>
                      <td>{low ? <Badge tone="red">Reorder</Badge> : <Badge tone="green">Healthy</Badge>}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        ) : (
          <Empty>No inventory records.</Empty>
        )}
      </div>
    </div>
  );
}
