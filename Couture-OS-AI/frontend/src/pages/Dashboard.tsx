import { Link } from "react-router-dom";
import { api } from "../api/client";
import type { Dashboard as DashboardData } from "../api/types";
import { useApi } from "../hooks/useApi";
import { useAuth } from "../state/AuthContext";
import { BarList, Empty, ErrorAlert, Loading, PageHeader, Stat, StatusBadge, Swatches } from "../components/ui";
import { formatNumber, parsePalette, statusLabel } from "../lib/format";

const modules = [
  { to: "/studio", label: "Design Studio", note: "Concepts, components, revisions" },
  { to: "/garment-studio", label: "3D Garment Lab", note: "Stylized preview, GLB assets" },
  { to: "/intelligence", label: "Fashion Intelligence", note: "Trends, palette, forecast" },
  { to: "/textiles", label: "Textiles & Materials", note: "Fabrics, batches, inventory" },
  { to: "/manufacturing", label: "Manufacturing", note: "Orders, stages, quality" },
  { to: "/sustainability", label: "Circular Fashion", note: "Recovery and traceability" }
];

export default function Dashboard() {
  const { session } = useAuth();
  const { data, loading, error } = useApi<DashboardData>(() => api.get("/analytics/dashboard"));

  if (loading && !data) return <Loading label="Composing the command deck" />;
  if (error) return <ErrorAlert message={error} />;
  if (!data) return <Empty />;

  const { summary } = data;
  const garmentBars = Object.entries(data.garmentsByStatus)
    .filter(([, value]) => value > 0)
    .map(([status, value]) => ({ label: statusLabel(status), value, max: summary.garments }));
  const productionBars = Object.entries(data.productionByStatus)
    .filter(([, value]) => value > 0)
    .map(([status, value]) => ({ label: statusLabel(status), value, max: summary.productionOrders }));

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Command Deck"
        title={
          <>
            Good to see you,
            <br />
            <em>{session?.user.fullName.split(" ")[0]}</em>.
          </>
        }
        description={`${session?.tenant.name} at a glance — collections, atelier output, production and circularity. All figures are scoped to your tenant.`}
        actions={
          <>
            <Link className="btn" to="/studio">
              New Concept
            </Link>
            <Link className="btn ghost" to="/intelligence">
              Open Intelligence
            </Link>
          </>
        }
      />

      <div className="grid cols-4">
        <Stat
          label="Garments in flight"
          value={formatNumber(summary.garments)}
          note={<><strong>{summary.aiConcepts}</strong> AI concepts awaiting review</>}
        />
        <Stat
          label="Approved atelier pieces"
          value={formatNumber(summary.approvedGarments)}
          note={<><strong>{summary.samplesPending}</strong> samples pending</>}
        />
        <Stat
          label="Production orders"
          value={formatNumber(summary.productionOrders)}
          note={<><strong>{summary.qualityFailures}</strong> quality failures logged</>}
        />
        <Stat
          label="Material recovered"
          value={
            <>
              {formatNumber(data.sustainability.materialRecoveredKg, 1)}
              <small>kg</small>
            </>
          }
          note={<><strong>{formatNumber(data.sustainability.co2SavedKg, 1)} kg</strong> CO₂ avoided</>}
        />
      </div>

      <div className="split section-gap">
        <div className="grid cols-2">
          <div className="panel">
            <div className="panel-head">
              <h2>Development pipeline</h2>
              <span className="hint">Garment lifecycle</span>
            </div>
            {garmentBars.length ? <BarList items={garmentBars} /> : <Empty>No garments yet.</Empty>}
          </div>
          <div className="panel">
            <div className="panel-head">
              <h2>Making floor</h2>
              <span className="hint">Order status</span>
            </div>
            {productionBars.length ? <BarList items={productionBars} /> : <Empty>No production orders yet.</Empty>}
          </div>
        </div>
        <div className="panel">
          <div className="panel-head">
            <h2>Atelier signal</h2>
            <span className="hint">Latest trends</span>
          </div>
          {data.recentTrends.length ? (
            <div className="list-tight">
              {data.recentTrends.map((trend) => (
                <div key={trend.id} style={{ flexDirection: "column", gap: 6 }}>
                  <div className="row between" style={{ width: "100%" }}>
                    <strong>{trend.title}</strong>
                    <StatusBadge status={trend.direction} />
                  </div>
                  <div className="row between" style={{ width: "100%" }}>
                    <span className="tiny muted">
                      {trend.season} · {trend.category} · {Math.round(trend.confidence * 100)}% confidence
                    </span>
                    <Swatches colors={parsePalette(trend.colorHexes)} />
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <Empty>No trend signals yet — run a trend analysis.</Empty>
          )}
          <Link className="btn ghost small section-gap" to="/intelligence">
            Generate new signals
          </Link>
        </div>
      </div>

      <div className="grid cols-2 section-gap">
        <div className="panel">
          <div className="panel-head">
            <h2>Collections</h2>
            <span className="hint">{summary.collections} active</span>
          </div>
          {data.collections.length ? (
            <div className="list-tight">
              {data.collections.map((collection) => (
                <div key={collection.id}>
                  <div>
                    <strong>{collection.name}</strong>
                    <span className="sub tiny muted">
                      {collection.season} {collection.year} · {collection.garments} garments
                    </span>
                  </div>
                  <StatusBadge status={collection.lifecycleStatus} />
                </div>
              ))}
            </div>
          ) : (
            <Empty>No collections yet.</Empty>
          )}
        </div>
        <div className="panel">
          <div className="panel-head">
            <h2>House ledger</h2>
            <span className="hint">Operations snapshot</span>
          </div>
          <div className="grid cols-2" style={{ gap: 12 }}>
            {[
              ["Brands", summary.brands],
              ["Fabrics", summary.fabricLibrary],
              ["Suppliers", summary.suppliers],
              ["Trend signals", summary.trendSignals],
              ["Showrooms", summary.showrooms],
              ["Inventory records", summary.inventoryRecords]
            ].map(([label, value]) => (
              <div key={label} className="row between" style={{ borderBottom: "1px solid var(--line)", padding: "10px 0" }}>
                <span className="tiny muted">{label}</span>
                <span className="serif" style={{ fontSize: 22 }}>
                  {formatNumber(value as number)}
                </span>
              </div>
            ))}
          </div>
          <div className="ai-disclaimer section-gap">
            <strong>Development data</strong>
            <br />
            Seeded atelier data powers this demo. AI outputs are labelled as development data and never presented as
            certified production truth.
          </div>
        </div>
      </div>

      <div className="gallery section-gap">
        {modules.map((module) => (
          <Link key={module.to} className="look-card" to={module.to}>
            <div>
              <div className="eyebrow">Module</div>
              <h3>{module.label}</h3>
            </div>
            <span className="tiny muted">{module.note}</span>
          </Link>
        ))}
      </div>
    </div>
  );
}
