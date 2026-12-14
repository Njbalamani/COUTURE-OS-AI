import { FormEvent, useEffect, useMemo, useRef, useState } from "react";
import { api, errorMessage } from "../api/client";
import type { DesignAsset, Garment, GarmentStatus } from "../api/types";
import { useApi } from "../hooks/useApi";
import { Badge, Empty, ErrorAlert, Loading, OkAlert, PageHeader, StatusBadge, Swatches } from "../components/ui";
import { formatDate, parsePalette } from "../lib/format";
import { GarmentCanvas, type FabricLook, type GarmentPart } from "../three/garmentScene";

const TRANSITIONS: Record<GarmentStatus, GarmentStatus[]> = {
  AI_CONCEPT: ["DRAFT", "IN_REVIEW"],
  DRAFT: ["IN_REVIEW", "SAMPLE", "ARCHIVED"],
  IN_REVIEW: ["DRAFT", "SAMPLE", "ARCHIVED"],
  SAMPLE: ["APPROVED", "IN_REVIEW", "ARCHIVED"],
  APPROVED: ["IN_PRODUCTION", "ARCHIVED"],
  IN_PRODUCTION: ["APPROVED", "ARCHIVED"],
  ARCHIVED: ["DRAFT"]
};

const FABRICS: { key: FabricLook; label: string }[] = [
  { key: "silk", label: "Silk" },
  { key: "satin", label: "Satin" },
  { key: "wool", label: "Wool" },
  { key: "cotton", label: "Cotton" }
];

export default function GarmentStudio() {
  const garments = useApi<Garment[]>(() => api.get("/garments"));
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [color, setColor] = useState("#E8E2D4");
  const [accent, setAccent] = useState("#C9A227");
  const [fabric, setFabric] = useState<FabricLook>("silk");
  const [spin, setSpin] = useState(true);
  const [part, setPart] = useState<GarmentPart>(null);
  const [glbUrl, setGlbUrl] = useState<string | null>(null);
  const [activeAsset, setActiveAsset] = useState<number | null>(null);
  const [statusTarget, setStatusTarget] = useState("");
  const [statusNote, setStatusNote] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const fileRef = useRef<HTMLInputElement>(null);
  const glbRef = useRef<string | null>(null);

  const selected = garments.data?.find((garment) => garment.id === selectedId) || null;
  const palette = useMemo(
    () => parsePalette(selected?.paletteJson || selected?.collection?.paletteJson),
    [selected]
  );
  const assets = useApi<DesignAsset[]>(
    () => (selectedId ? api.get<DesignAsset[]>(`/assets?garmentId=${selectedId}`) : Promise.resolve([])),
    [selectedId]
  );

  useEffect(() => {
    if (selectedId === null && garments.data?.length) setSelectedId(garments.data[0].id);
  }, [garments.data, selectedId]);

  useEffect(() => {
    setPart(null);
    setGlbUrl((current) => {
      if (current) URL.revokeObjectURL(current);
      return null;
    });
    glbRef.current = null;
    setActiveAsset(null);
    if (selected) {
      setColor(palette[0] || "#E8E2D4");
      setAccent(palette[1] || "#C9A227");
    }
    // palette derives from selected; intentional reset per garment
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selected?.id]);

  useEffect(() => {
    return () => {
      if (glbRef.current) URL.revokeObjectURL(glbRef.current);
    };
  }, []);

  function flash(text: string) {
    setMessage(text);
    setError(null);
  }

  function fail(err: unknown) {
    setError(errorMessage(err));
    setMessage(null);
  }

  async function loadAsset(asset: DesignAsset) {
    setBusy(true);
    try {
      const blob = await api.download(`/assets/${asset.id}/download`);
      if (glbRef.current) URL.revokeObjectURL(glbRef.current);
      const url = URL.createObjectURL(blob);
      glbRef.current = url;
      setGlbUrl(url);
      setActiveAsset(asset.id);
      flash(`Loaded ${asset.name} into the 3D stage.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function upload(event: FormEvent) {
    event.preventDefault();
    if (!selected) return;
    const file = fileRef.current?.files?.[0];
    if (!file) return fail("Choose a .glb file to upload.");
    const form = new FormData();
    form.append("file", file);
    form.append("assetType", "GLB");
    form.append("garmentId", String(selected.id));
    form.append("name", file.name);
    setBusy(true);
    try {
      const asset = await api.upload<DesignAsset>("/assets/upload", form);
      await assets.reload();
      if (fileRef.current) fileRef.current.value = "";
      await loadAsset(asset);
      flash(`${asset.name} uploaded and staged.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function saveLook() {
    if (!selected) return;
    setBusy(true);
    try {
      const updated = await api.put<Garment>(`/garments/${selected.id}`, {
        collectionId: selected.collection.id,
        designerId: selected.designer?.id ?? null,
        name: selected.name,
        sku: selected.sku,
        category: selected.category,
        silhouette: selected.silhouette,
        description: selected.description,
        colorway: color,
        paletteJson: JSON.stringify([color, accent]),
        sellPrice: selected.sellPrice,
        glbUrl: activeAsset
          ? assets.data?.find((asset) => asset.id === activeAsset)?.url || `/api/assets/${activeAsset}/download`
          : selected.glbUrl,
        aiGenerated: selected.aiGenerated
      });
      await garments.reload();
      flash(`Look saved for ${updated.name}.`);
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
      await garments.reload();
      flash(`${selected.name} moved to ${statusTarget.replaceAll("_", " ")}.`);
      setStatusTarget("");
      setStatusNote("");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  if (garments.loading && !garments.data) return <Loading label="Opening the 3D atelier" />;
  if (garments.error) return <ErrorAlert message={garments.error} />;

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="3D Garment Lab"
        title={
          <>
            Light, fabric,
            <br />
            <em>silhouette</em>.
          </>
        }
        description="A stylized couture preview with parametric drape, component hotspots and GLB loading. This is an art-directed visualization, not a physical cloth simulation."
        actions={
          <label className="field" style={{ minWidth: 260 }}>
            Garment
            <select value={selectedId ?? ""} onChange={(event) => setSelectedId(Number(event.target.value))}>
              {garments.data?.map((garment) => (
                <option key={garment.id} value={garment.id}>
                  {garment.name} · {garment.sku}
                </option>
              ))}
            </select>
          </label>
        }
      />

      <ErrorAlert message={error} />
      <OkAlert message={message} />

      {selected ? (
        <div className="split">
          <div className="stack">
            <div className="three-stage">
              <GarmentCanvas
                color={color}
                accent={accent}
                fabric={fabric}
                spin={spin}
                highlight={part}
                onPart={setPart}
                glbUrl={glbUrl}
              />
              <span className="three-hint">
                {glbUrl ? "Loaded GLB · orbit to inspect" : "Procedural couture form · drag to orbit"}
              </span>
            </div>
            <div className="ai-disclaimer">
              <strong>Visualization note</strong>
              <br />
              The procedural form is a stylized preview built from geometry and material parameters. It does not
              simulate real cloth physics, fit or tensile behaviour. Uploaded GLB files are displayed as supplied by
              your atelier.
            </div>
          </div>

          <div className="stack">
            <div className="panel">
              <div className="panel-head">
                <h2>{selected.name}</h2>
                <StatusBadge status={selected.status} ai={selected.aiGenerated} />
              </div>
              <div className="row between">
                <span className="tiny muted">{selected.collection?.name}</span>
                <span className="tiny muted">{selected.category || "unclassified"}</span>
              </div>
              <div className="section-title">Look palette</div>
              <Swatches colors={palette} />
              <div className="range-row section-gap">
                <label className="field" style={{ flex: 1 }}>
                  Garment colour
                  <input type="color" value={color} onChange={(event) => setColor(event.target.value)} />
                </label>
                <label className="field" style={{ flex: 1 }}>
                  Accent / metal
                  <input type="color" value={accent} onChange={(event) => setAccent(event.target.value)} />
                </label>
              </div>
              <div className="section-title">Fabric character</div>
              <div className="chips">
                {FABRICS.map((option) => (
                  <button
                    key={option.key}
                    type="button"
                    className={`pill${fabric === option.key ? " active" : ""}`}
                    onClick={() => setFabric(option.key)}
                  >
                    {option.label}
                  </button>
                ))}
              </div>
              <div className="row between section-gap">
                <button className="btn ghost small" type="button" onClick={() => setSpin((value) => !value)}>
                  {spin ? "Pause turntable" : "Start turntable"}
                </button>
                <button className="btn small" type="button" onClick={saveLook} disabled={busy}>
                  Save look
                </button>
              </div>
            </div>

            <div className="panel">
              <div className="panel-head">
                <h2>Component hotspots</h2>
                <span className="hint">Select a part</span>
              </div>
              {part ? (
                <>
                  <div className="row between">
                    <strong className="serif" style={{ fontSize: 24, textTransform: "capitalize" }}>{part}</strong>
                    <Badge tone="gold">highlighted</Badge>
                  </div>
                  <p className="small muted section-gap">
                    {part === "bodice" && `Structured bodice in ${fabric}, colour ${color.toUpperCase()}.`}
                    {part === "skirt" && `Parametric drape with a soft hem wave, rendered in ${fabric}.`}
                    {part === "trim" && `Metal trim at neckline, waist and pedestal in ${accent.toUpperCase()}.`}
                  </p>
                  <button className="btn ghost small" type="button" onClick={() => setPart(null)}>
                    Clear highlight
                  </button>
                </>
              ) : (
                <Empty>Click a hotspot on the 3D form to inspect a component.</Empty>
              )}
            </div>

            <div className="panel">
              <div className="panel-head">
                <h2>Garment files</h2>
                <span className="hint">GLB assets</span>
              </div>
              <form className="stack" onSubmit={upload}>
                <input ref={fileRef} type="file" accept=".glb,model/gltf-binary" />
                <button className="btn ghost small" type="submit" disabled={busy}>
                  Upload GLB to garment
                </button>
              </form>
              {assets.loading ? <Loading label="Reading files" /> : null}
              {assets.data?.length ? (
                <div className="list-tight section-gap">
                  {assets.data.map((asset) => (
                    <div key={asset.id}>
                      <div>
                        <strong>{asset.name}</strong>
                        <span className="sub tiny muted">
                          {asset.assetType} · {formatDate(asset.createdAt)}
                        </span>
                      </div>
                      <button className="btn ghost small" type="button" onClick={() => loadAsset(asset)} disabled={busy}>
                        {activeAsset === asset.id ? "Staged" : "Stage"}
                      </button>
                    </div>
                  ))}
                </div>
              ) : (
                <Empty>No files uploaded for this garment.</Empty>
              )}
              {glbUrl ? (
                <button
                  className="btn ghost small section-gap"
                  type="button"
                  onClick={() => {
                    if (glbRef.current) URL.revokeObjectURL(glbRef.current);
                    glbRef.current = null;
                    setGlbUrl(null);
                    setActiveAsset(null);
                  }}
                >
                  Return to procedural form
                </button>
              ) : null}
            </div>

            <div className="panel">
              <div className="panel-head">
                <h2>Lifecycle</h2>
                <span className="hint">Human review</span>
              </div>
              <form className="stack" onSubmit={changeStatus}>
                <select value={statusTarget} onChange={(event) => setStatusTarget(event.target.value)}>
                  <option value="">Choose next state</option>
                  {TRANSITIONS[selected.status].map((status) => (
                    <option key={status} value={status}>
                      {status.replaceAll("_", " ")}
                    </option>
                  ))}
                </select>
                <input
                  value={statusNote}
                  onChange={(event) => setStatusNote(event.target.value)}
                  placeholder={
                    selected.aiGenerated && statusTarget === "APPROVED"
                      ? "Reviewer note required for AI concept approval"
                      : "Optional reviewer note"
                  }
                />
                <button className="btn ghost small" type="submit" disabled={busy || !statusTarget}>
                  Record transition
                </button>
              </form>
            </div>
          </div>
        </div>
      ) : (
        <Empty>No garments available for the 3D lab.</Empty>
      )}
    </div>
  );
}
