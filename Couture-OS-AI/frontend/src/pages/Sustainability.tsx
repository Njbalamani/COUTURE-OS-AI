import { FormEvent, useState } from "react";
import { api, errorMessage } from "../api/client";
import type { Garment, SustainabilityAnalytics, SustainabilityRecord, SustainabilityType } from "../api/types";
import { useApi } from "../hooks/useApi";
import { Badge, BarList, Empty, ErrorAlert, Loading, OkAlert, PageHeader, Stat, StatusBadge } from "../components/ui";
import { formatDate, formatNumber, statusLabel } from "../lib/format";

const TYPES: SustainabilityType[] = ["REUSE", "REPAIR", "RECYCLE", "MATERIAL_RECOVERY", "DISPOSAL"];

export default function Sustainability() {
  const analytics = useApi<SustainabilityAnalytics>(() => api.get("/sustainability/analytics"));
  const records = useApi<SustainabilityRecord[]>(() => api.get("/sustainability/records"));
  const garments = useApi<Garment[]>(() => api.get("/garments"));
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [form, setForm] = useState({
    garmentId: "",
    recordType: "REUSE",
    materialRecoveredKg: "",
    co2SavedKg: "",
    partnerName: "",
    notes: ""
  });

  function flash(text: string) {
    setMessage(text);
    setError(null);
  }

  function fail(err: unknown) {
    setError(errorMessage(err));
    setMessage(null);
  }

  async function createRecord(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    try {
      const record = await api.post<SustainabilityRecord>("/sustainability/records", {
        garmentId: form.garmentId ? Number(form.garmentId) : null,
        recordType: form.recordType,
        materialRecoveredKg: form.materialRecoveredKg ? Number(form.materialRecoveredKg) : null,
        co2SavedKg: form.co2SavedKg ? Number(form.co2SavedKg) : null,
        partnerName: form.partnerName || null,
        notes: form.notes || null
      });
      await Promise.all([records.reload(), analytics.reload()]);
      setForm({ ...form, materialRecoveredKg: "", co2SavedKg: "", partnerName: "", notes: "" });
      flash(`${record.recordType} record logged.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function updateStatus(record: SustainabilityRecord, status: string) {
    setBusy(true);
    try {
      await api.patch(`/sustainability/records/${record.id}/status`, { status });
      await Promise.all([records.reload(), analytics.reload()]);
      flash(`Record ${record.id} → ${status}.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  if (analytics.loading && !analytics.data) return <Loading label="Auditing circularity records" />;
  if (analytics.error) return <ErrorAlert message={analytics.error} />;

  const typeBars = analytics.data
    ? Object.entries(analytics.data.byType).map(([type, entry]) => ({
        label: statusLabel(type),
        value: entry.count,
        max: Math.max(...Object.values(analytics.data!.byType).map((item) => item.count), 1)
      }))
    : [];

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Circular Fashion"
        title={
          <>
            Nothing leaves
            <br />
            without a <em>record</em>.
          </>
        }
        description="Log reuse, repair, recycling and material recovery with partner attribution. Circularity is computed from recovered versus disposed mass, not marketing claims."
        actions={<Badge tone="gold">{formatNumber(analytics.data?.materialRecoveredKg || 0, 1)} kg recovered</Badge>}
      />

      <ErrorAlert message={error} />
      <OkAlert message={message} />

      <div className="grid cols-4">
        <Stat
          label="Circularity"
          value={<>{formatNumber(analytics.data?.circularityPercent || 0, 1)}<small>%</small></>}
          note="Recovered / (recovered + disposed)"
        />
        <Stat
          label="Material recovered"
          value={<>{formatNumber(analytics.data?.materialRecoveredKg || 0, 1)}<small>kg</small></>}
          note={`${analytics.data?.records || 0} records logged`}
        />
        <Stat
          label="CO₂ avoided"
          value={<>{formatNumber(analytics.data?.co2SavedKg || 0, 1)}<small>kg</small></>}
          note="Reported by recovery partners"
        />
        <Stat
          label="Verified records"
          value={formatNumber(analytics.data?.verified || 0)}
          note={`${formatNumber(analytics.data?.materialDisposedKg || 0, 1)} kg disposed`}
        />
      </div>

      <div className="split section-gap">
        <div className="panel">
          <div className="panel-head">
            <h2>Recovery ledger</h2>
            <span className="hint">{records.data?.length || 0} records</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Type</th>
                  <th>Garment</th>
                  <th>Recovered</th>
                  <th>CO₂ saved</th>
                  <th>Partner</th>
                  <th>Date</th>
                  <th>Status</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {records.data?.map((record) => (
                  <tr key={record.id}>
                    <td><Badge tone={record.recordType === "DISPOSAL" ? "red" : "gold"}>{statusLabel(record.recordType)}</Badge></td>
                    <td>{record.garment?.name || "—"}</td>
                    <td>{formatNumber(record.materialRecoveredKg, 1)} kg</td>
                    <td>{formatNumber(record.co2SavedKg, 1)} kg</td>
                    <td>{record.partnerName || "—"}</td>
                    <td>{formatDate(record.recordedAt)}</td>
                    <td><StatusBadge status={record.status} /></td>
                    <td>
                      <div className="row">
                        {record.status === "LOGGED" ? (
                          <button className="btn ghost small" type="button" disabled={busy} onClick={() => updateStatus(record, "VERIFIED")}>
                            Verify
                          </button>
                        ) : null}
                        {record.status !== "CLOSED" ? (
                          <button className="btn ghost small" type="button" disabled={busy} onClick={() => updateStatus(record, "CLOSED")}>
                            Close
                          </button>
                        ) : null}
                      </div>
                    </td>
                  </tr>
                ))}
                {!records.data?.length ? (
                  <tr><td colSpan={8}><Empty>No circularity records yet.</Empty></td></tr>
                ) : null}
              </tbody>
            </table>
          </div>
        </div>

        <div className="stack">
          <div className="panel">
            <div className="panel-head">
              <h2>Log outcome</h2>
              <span className="hint">Material journey</span>
            </div>
            <form className="form-grid" onSubmit={createRecord}>
              <label className="field">
                Record type
                <select value={form.recordType} onChange={(event) => setForm({ ...form, recordType: event.target.value })}>
                  {TYPES.map((type) => (
                    <option key={type} value={type}>{statusLabel(type)}</option>
                  ))}
                </select>
              </label>
              <label className="field">
                Garment (optional)
                <select value={form.garmentId} onChange={(event) => setForm({ ...form, garmentId: event.target.value })}>
                  <option value="">Unlinked</option>
                  {garments.data?.map((garment) => (
                    <option key={garment.id} value={garment.id}>{garment.name}</option>
                  ))}
                </select>
              </label>
              <label className="field">
                Material recovered (kg)
                <input
                  type="number"
                  min={0}
                  step="0.1"
                  value={form.materialRecoveredKg}
                  onChange={(event) => setForm({ ...form, materialRecoveredKg: event.target.value })}
                />
              </label>
              <label className="field">
                CO₂ saved (kg)
                <input
                  type="number"
                  min={0}
                  step="0.1"
                  value={form.co2SavedKg}
                  onChange={(event) => setForm({ ...form, co2SavedKg: event.target.value })}
                />
              </label>
              <label className="field full">
                Partner
                <input value={form.partnerName} onChange={(event) => setForm({ ...form, partnerName: event.target.value })} />
              </label>
              <label className="field full">
                Notes
                <textarea value={form.notes} onChange={(event) => setForm({ ...form, notes: event.target.value })} />
              </label>
              <button className="btn full" type="submit" disabled={busy}>
                Log record
              </button>
            </form>
          </div>
          <div className="panel">
            <div className="panel-head">
              <h2>By outcome</h2>
              <span className="hint">Record count</span>
            </div>
            {typeBars.some((bar) => bar.value > 0) ? <BarList items={typeBars} /> : <Empty>No outcomes recorded.</Empty>}
            <div className="ai-disclaimer section-gap">
              <strong>Methodology</strong>
              <br />
              Circularity compares recovered mass against recovered plus disposed mass. Missing weights reduce accuracy;
              verification by a maker or sustainability officer is required before records are treated as assured.
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
