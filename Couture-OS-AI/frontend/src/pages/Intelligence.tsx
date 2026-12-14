import { useState } from "react";
import { api, errorMessage } from "../api/client";
import type {
  AiModelInfo,
  ClassifyResult,
  Collection,
  DemandResult,
  MaterialRecommendation,
  PaletteResult,
  SimilarityResult,
  Trend,
  TrendAnalysisResult
} from "../api/types";
import { useApi } from "../hooks/useApi";
import { Badge, Empty, ErrorAlert, Loading, OkAlert, PageHeader, StatusBadge, Swatches } from "../components/ui";
import { readFileAsBase64, formatNumber } from "../lib/format";

const TABS = ["Visual analysis", "Trend radar", "Palette", "Demand", "Materials"] as const;
type Tab = (typeof TABS)[number];

export default function Intelligence() {
  const models = useApi<AiModelInfo>(() => api.get("/intelligence/models"));
  const trends = useApi<Trend[]>(() => api.get("/trends"));
  const collections = useApi<Collection[]>(() => api.get("/collections"));
  const [tab, setTab] = useState<Tab>("Visual analysis");
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [file, setFile] = useState<File | null>(null);
  const [classify, setClassify] = useState<ClassifyResult | null>(null);
  const [similar, setSimilar] = useState<SimilarityResult | null>(null);

  const [season, setSeason] = useState("SS26");
  const [region, setRegion] = useState("EU");
  const [persistTrends, setPersistTrends] = useState(true);
  const [trendResult, setTrendResult] = useState<TrendAnalysisResult | null>(null);

  const [paletteBase, setPaletteBase] = useState("#C9A227");
  const [paletteCollection, setPaletteCollection] = useState("");
  const [paletteResult, setPaletteResult] = useState<PaletteResult | null>(null);

  const [history, setHistory] = useState(
    [
      { period: "W1", units: 120 },
      { period: "W2", units: 132 },
      { period: "W3", units: 128 },
      { period: "W4", units: 145 },
      { period: "W5", units: 158 }
    ]
  );
  const [horizon, setHorizon] = useState(4);
  const [demand, setDemand] = useState<DemandResult | null>(null);

  const [materialCategory, setMaterialCategory] = useState("Eveningwear");
  const [materials, setMaterials] = useState<MaterialRecommendation | null>(null);

  function flash(text: string) {
    setMessage(text);
    setError(null);
  }

  function fail(err: unknown) {
    setError(errorMessage(err));
    setMessage(null);
  }

  async function analyzeImage() {
    if (!file) return fail("Choose an image to analyze.");
    setBusy(true);
    try {
      const imageBase64 = await readFileAsBase64(file);
      const [classification, similarity] = await Promise.all([
        api.post<ClassifyResult>("/intelligence/classify", { imageBase64, filename: file.name }),
        api.post<SimilarityResult>("/intelligence/similarity", { imageBase64, topK: 4 })
      ]);
      setClassify(classification);
      setSimilar(classification ? similarity : null);
      flash("Visual analysis complete — development model output.");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function analyzeTrends() {
    setBusy(true);
    try {
      const result = await api.post<TrendAnalysisResult>("/intelligence/trend-analysis", {
        season,
        region,
        persist: persistTrends
      });
      setTrendResult(result);
      if (persistTrends) await trends.reload();
      flash(persistTrends ? "Trend signals generated and saved to the house ledger." : "Trend signals generated.");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function generatePalette() {
    setBusy(true);
    try {
      const result = await api.post<PaletteResult>("/intelligence/palette", {
        season,
        baseHex: paletteBase,
        collectionId: paletteCollection ? Number(paletteCollection) : undefined
      });
      setPaletteResult(result);
      if (paletteCollection) await collections.reload();
      flash(paletteCollection ? "Palette generated and attached to the collection." : "Palette generated.");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function forecast() {
    setBusy(true);
    try {
      const result = await api.post<DemandResult>("/intelligence/forecast", { history, horizon });
      setDemand(result);
      flash("Demand forecast generated from the supplied series.");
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
        season,
        priorities: ["sustainability", "drape"]
      });
      setMaterials(result);
      setError(null);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Fashion Intelligence"
        title={
          <>
            Signal over
            <br />
            <em>noise</em>.
          </>
        }
        description="Classify looks, read trend direction, compose palettes and forecast demand. Every model reports its development dataset and version so decisions stay accountable."
        actions={
          models.data ? (
            <Badge tone="gold">{models.data.dataset.samples} development samples</Badge>
          ) : (
            <Badge>AI service</Badge>
          )
        }
      />

      <ErrorAlert message={error} />
      <OkAlert message={message} />

      {models.data ? (
        <div className="grid cols-2">
          {models.data.models.map((model) => (
            <div className="panel" key={model.name}>
              <div className="row between">
                <div>
                  <div className="eyebrow">{model.task}</div>
                  <strong className="serif" style={{ fontSize: 22 }}>{model.name}</strong>
                </div>
                <div className="score-ring">{Math.round(model.metrics.accuracy * 100)}%</div>
              </div>
              <div className="row between section-gap">
                <span className="tiny muted">{model.framework} · v{model.version}</span>
                <span className="tiny muted">
                  macro F1 {model.metrics.macroF1.toFixed(2)} · {model.metrics.testSamples} test samples
                </span>
              </div>
              <div className="chips section-gap">
                {model.classes.map((label) => (
                  <span className="pill" key={label}>{label}</span>
                ))}
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="ai-disclaimer">
          <strong>AI service offline?</strong>
          <br />
          The backend proxies these calls to the FastAPI service. Check the AI service and try again.
        </div>
      )}

      <div className="tab-row section-gap">
        {TABS.map((item) => (
          <button key={item} className={`tab${tab === item ? " active" : ""}`} onClick={() => setTab(item)} type="button">
            {item}
          </button>
        ))}
      </div>

      {tab === "Visual analysis" ? (
        <div className="split">
          <div className="panel">
            <div className="panel-head">
              <h2>Look analysis</h2>
              <span className="hint">Image in · signal out</span>
            </div>
            <div className="stack">
              <input type="file" accept="image/*" onChange={(event) => setFile(event.target.files?.[0] || null)} />
              <button className="btn" type="button" onClick={analyzeImage} disabled={busy || !file}>
                Classify & find similar
              </button>
            </div>
            {classify ? (
              <div className="stack section-gap">
                <div className="row between">
                  <strong className="serif" style={{ fontSize: 26 }}>{classify.category} · {classify.silhouette}</strong>
                  <div className="score-ring">{Math.round(classify.confidence * 100)}%</div>
                </div>
                <Swatches colors={classify.dominantColors} />
                <div className="chips">
                  {classify.styleTags.map((tag) => (
                    <span className="pill" key={tag}>{tag}</span>
                  ))}
                </div>
                <p className="small muted">{classify.explanation}</p>
                <div className="list-tight">
                  {classify.distribution.map((entry) => (
                    <div key={entry.label}>
                      <span>{entry.label}</span>
                      <span className="small muted">{(entry.probability * 100).toFixed(1)}%</span>
                    </div>
                  ))}
                </div>
                <div className="ai-disclaimer">
                  <strong>Development data</strong>
                  <br />
                  {classify.modelVersion} · trained on {classify.dataset.samples} labelled development samples.
                  Not a certified production classifier.
                </div>
              </div>
            ) : (
              <Empty>Upload a look to receive a classification.</Empty>
            )}
          </div>
          <div className="panel">
            <div className="panel-head">
              <h2>Nearest archive looks</h2>
              <span className="hint">{similar ? `${similar.indexSize} indexed` : "Similarity"}</span>
            </div>
            {similar ? (
              <div className="list-tight">
                {similar.matches.map((match) => (
                  <div key={match.assetLabel}>
                    <div>
                      <strong>{match.assetLabel}</strong>
                      <span className="sub tiny muted">{match.category}</span>
                    </div>
                    <div className="stack" style={{ alignItems: "flex-end", gap: 6 }}>
                      <span className="tiny muted">{Math.round(match.score * 100)}% match</span>
                      <Swatches colors={match.palette} />
                    </div>
                  </div>
                ))}
                <div className="ai-disclaimer section-gap">{similar.note}</div>
              </div>
            ) : (
              <Empty>Run an image analysis to see the archive neighbourhood.</Empty>
            )}
          </div>
        </div>
      ) : null}

      {tab === "Trend radar" ? (
        <div className="split">
          <div className="panel">
            <div className="panel-head">
              <h2>Generate trend signals</h2>
              <span className="hint">Seasonal radar</span>
            </div>
            <div className="form-grid">
              <label className="field">
                Season
                <input value={season} onChange={(event) => setSeason(event.target.value)} />
              </label>
              <label className="field">
                Region
                <input value={region} onChange={(event) => setRegion(event.target.value)} />
              </label>
            </div>
            <label className="row section-gap" style={{ fontSize: 11 }}>
              <input
                type="checkbox"
                style={{ width: "auto" }}
                checked={persistTrends}
                onChange={(event) => setPersistTrends(event.target.checked)}
              />
              Save generated signals to the tenant ledger
            </label>
            <button className="btn section-gap" type="button" onClick={analyzeTrends} disabled={busy}>
              Analyze season
            </button>
            {trendResult ? (
              <div className="stack section-gap">
                {trendResult.trends.map((trend) => (
                  <div className="panel" key={trend.title} style={{ background: "rgba(255,255,255,0.02)" }}>
                    <div className="row between">
                      <strong className="serif" style={{ fontSize: 21 }}>{trend.title}</strong>
                      <StatusBadge status={trend.direction} />
                    </div>
                    <div className="tiny muted">{trend.category} · {Math.round(trend.confidence * 100)}% confidence</div>
                    <p className="small muted section-gap">{trend.summary}</p>
                    <Swatches colors={trend.colorHexes} />
                  </div>
                ))}
              </div>
            ) : (
              <Empty>No analysis run for this session.</Empty>
            )}
          </div>
          <div className="panel">
            <div className="panel-head">
              <h2>Saved trend ledger</h2>
              <span className="hint">{trends.data?.length || 0} signals</span>
            </div>
            {trends.data?.length ? (
              <div className="list-tight">
                {trends.data.map((trend) => (
                  <div key={trend.id}>
                    <div>
                      <strong>{trend.title}</strong>
                      <span className="sub tiny muted">{trend.season} · {trend.category} · {trend.source}</span>
                    </div>
                    <div className="stack" style={{ alignItems: "flex-end", gap: 6 }}>
                      <span className="tiny muted">{Math.round(trend.confidence * 100)}%</span>
                      <Swatches colors={(trend.colorHexes || "").split(",").filter(Boolean)} />
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <Empty>No saved signals yet.</Empty>
            )}
          </div>
        </div>
      ) : null}

      {tab === "Palette" ? (
        <div className="split">
          <div className="panel">
            <div className="panel-head">
              <h2>Colour direction</h2>
              <span className="hint">Seasonal palettes</span>
            </div>
            <div className="form-grid">
              <label className="field">
                Season
                <input value={season} onChange={(event) => setSeason(event.target.value)} />
              </label>
              <label className="field">
                Base colour
                <input type="color" value={paletteBase} onChange={(event) => setPaletteBase(event.target.value)} />
              </label>
              <label className="field full">
                Attach to collection (optional)
                <select value={paletteCollection} onChange={(event) => setPaletteCollection(event.target.value)}>
                  <option value="">Do not persist</option>
                  {collections.data?.map((collection) => (
                    <option key={collection.id} value={collection.id}>
                      {collection.name} · {collection.season} {collection.year}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <button className="btn section-gap" type="button" onClick={generatePalette} disabled={busy}>
              Compose palettes
            </button>
            <Empty>Palettes are stored on the collection when selected, and audited as an AI palette save.</Empty>
          </div>
          <div className="panel">
            <div className="panel-head">
              <h2>Palettes</h2>
              <span className="hint">{paletteResult ? "Generated" : "Awaiting input"}</span>
            </div>
            {paletteResult ? (
              <div className="stack">
                {paletteResult.palettes.map((palette) => (
                  <div key={palette.name} className="panel" style={{ background: "rgba(255,255,255,0.02)" }}>
                    <div className="row between">
                      <strong className="serif" style={{ fontSize: 22 }}>{palette.name}</strong>
                      <span className="tiny muted">{palette.mood}</span>
                    </div>
                    <Swatches colors={palette.colors} />
                    <p className="small muted section-gap">{palette.rationale}</p>
                  </div>
                ))}
              </div>
            ) : (
              <Empty>No palettes generated yet.</Empty>
            )}
          </div>
        </div>
      ) : null}

      {tab === "Demand" ? (
        <div className="split">
          <div className="panel">
            <div className="panel-head">
              <h2>Demand forecast</h2>
              <span className="hint">History → horizon</span>
            </div>
            <div className="list-tight">
              {history.map((point, index) => (
                <div key={point.period}>
                  <span className="tiny muted">{point.period}</span>
                  <input
                    style={{ width: 120 }}
                    type="number"
                    min={0}
                    value={point.units}
                    onChange={(event) =>
                      setHistory((current) =>
                        current.map((entry, entryIndex) =>
                          entryIndex === index ? { ...entry, units: Number(event.target.value) } : entry
                        )
                      )
                    }
                  />
                </div>
              ))}
            </div>
            <label className="field section-gap">
              Forecast horizon
              <input
                type="number"
                min={1}
                max={12}
                value={horizon}
                onChange={(event) => setHorizon(Number(event.target.value))}
              />
            </label>
            <button className="btn section-gap" type="button" onClick={forecast} disabled={busy}>
              Forecast units
            </button>
          </div>
          <div className="panel">
            <div className="panel-head">
              <h2>Forecast points</h2>
              <span className="hint">{demand ? `${demand.method}` : "Awaiting input"}</span>
            </div>
            {demand ? (
              <div className="list-tight">
                {demand.points.map((point) => (
                  <div key={point.period}>
                    <strong>{point.period}</strong>
                    <span className="small muted">
                      {formatNumber(point.forecast)} units
                      <span className="tiny muted"> · {formatNumber(point.lower)}–{formatNumber(point.upper)}</span>
                    </span>
                  </div>
                ))}
                <div className="ai-disclaimer section-gap">
                  Confidence {Math.round(demand.confidence * 100)}% from {demand.observations} observations. Forecasts
                  are decision support for development planning, not confirmed orders.
                </div>
              </div>
            ) : (
              <Empty>No forecast yet.</Empty>
            )}
          </div>
        </div>
      ) : null}

      {tab === "Materials" ? (
        <div className="split">
          <div className="panel">
            <div className="panel-head">
              <h2>Material intelligence</h2>
              <span className="hint">Drape · sustainability</span>
            </div>
            <div className="form-grid">
              <label className="field">
                Category
                <input value={materialCategory} onChange={(event) => setMaterialCategory(event.target.value)} />
              </label>
              <label className="field">
                Season
                <input value={season} onChange={(event) => setSeason(event.target.value)} />
              </label>
            </div>
            <button className="btn section-gap" type="button" onClick={recommendMaterials} disabled={busy}>
              Recommend materials
            </button>
          </div>
          <div className="panel">
            <div className="panel-head">
              <h2>Textile proposals</h2>
              <span className="hint">{materials ? materials.modelVersion : "Awaiting input"}</span>
            </div>
            {materials ? (
              <div className="list-tight">
                {materials.materials.map((material) => (
                  <div key={material.name} style={{ flexDirection: "column", alignItems: "stretch", gap: 8 }}>
                    <div className="row between">
                      <strong>{material.name}</strong>
                      <span className="score-ring" style={{ width: 44, height: 44 }}>{Math.round(material.score * 100)}</span>
                    </div>
                    <span className="tiny muted">{material.composition}</span>
                    <Swatches colors={material.palette} />
                    <div className="chips">
                      {material.reasons.map((reason) => (
                        <span className="pill" key={reason}>{reason}</span>
                      ))}
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <Empty>No material proposals yet.</Empty>
            )}
          </div>
        </div>
      ) : null}

      {models.loading && !models.data ? <Loading label="Connecting to the intelligence layer" /> : null}
    </div>
  );
}
