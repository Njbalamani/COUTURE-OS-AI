import { FormEvent, useEffect, useState } from "react";
import { api, errorMessage } from "../api/client";
import type {
  Garment,
  OrderStatus,
  ProductionAnalytics,
  ProductionDetail,
  ProductionOrder,
  ProductionStage,
  StageStatus
} from "../api/types";
import { useApi } from "../hooks/useApi";
import { Badge, BarList, Empty, ErrorAlert, Loading, OkAlert, PageHeader, Stat, StatusBadge } from "../components/ui";
import { formatDate, formatMoney, formatNumber, statusLabel } from "../lib/format";

const ORDER_TRANSITIONS: Record<OrderStatus, OrderStatus[]> = {
  PLANNED: ["RELEASED", "CANCELLED"],
  RELEASED: ["IN_PROGRESS", "CANCELLED"],
  IN_PROGRESS: ["QUALITY_HOLD", "COMPLETED", "CANCELLED"],
  QUALITY_HOLD: ["IN_PROGRESS", "COMPLETED", "CANCELLED"],
  COMPLETED: [],
  CANCELLED: []
};

const STAGE_TRANSITIONS: Record<StageStatus, StageStatus[]> = {
  PENDING: ["IN_PROGRESS", "BLOCKED"],
  IN_PROGRESS: ["COMPLETE", "BLOCKED"],
  BLOCKED: ["IN_PROGRESS", "PENDING"],
  COMPLETE: ["IN_PROGRESS"]
};

export default function Manufacturing() {
  const orders = useApi<ProductionOrder[]>(() => api.get("/production/orders"));
  const garments = useApi<Garment[]>(() => api.get("/garments"));
  const analytics = useApi<ProductionAnalytics>(() => api.get("/production/analytics"));
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [orderTarget, setOrderTarget] = useState("");
  const [form, setForm] = useState({
    garmentId: "",
    orderNumber: "",
    quantity: "100",
    lineName: "Line A",
    dueDate: "",
    unitCost: "",
    factoryName: "Atelier Workshop"
  });
  const [inspection, setInspection] = useState({ type: "INLINE", result: "PASS", defects: "0", inspector: "", notes: "" });

  const detail = useApi<ProductionDetail | null>(
    () => (selectedId ? api.get<ProductionDetail>(`/production/orders/${selectedId}`) : Promise.resolve(null)),
    [selectedId]
  );

  useEffect(() => {
    if (selectedId === null && orders.data?.length) setSelectedId(orders.data[0].id);
  }, [orders.data, selectedId]);

  const selected = detail.data?.order || orders.data?.find((order) => order.id === selectedId) || null;
  const eligibleGarments = garments.data?.filter(
    (garment) => garment.status === "APPROVED" || garment.status === "IN_PRODUCTION"
  );

  function flash(text: string) {
    setMessage(text);
    setError(null);
  }

  function fail(err: unknown) {
    setError(errorMessage(err));
    setMessage(null);
  }

  async function refresh() {
    await Promise.all([orders.reload(), detail.reload(), analytics.reload(), garments.reload()]);
  }

  async function createOrder(event: FormEvent) {
    event.preventDefault();
    if (!form.garmentId) return fail("Choose an approved garment.");
    setBusy(true);
    try {
      const created = await api.post<ProductionDetail>("/production/orders", {
        garmentId: Number(form.garmentId),
        orderNumber: form.orderNumber,
        quantity: Number(form.quantity),
        lineName: form.lineName || null,
        dueDate: form.dueDate || null,
        unitCost: form.unitCost ? Number(form.unitCost) : null,
        factoryName: form.factoryName || null
      });
      await refresh();
      setSelectedId(created.order.id);
      setForm({ ...form, orderNumber: "", unitCost: "" });
      flash(`Order ${created.order.orderNumber} created with default stages.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function changeOrderStatus(target: string) {
    if (!selected) return;
    setBusy(true);
    try {
      await api.patch(`/production/orders/${selected.id}/status`, { status: target });
      await refresh();
      flash(`Order ${selected.orderNumber} → ${target.replaceAll("_", " ")}.`);
      setOrderTarget("");
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function changeStage(stage: ProductionStage, status: string) {
    setBusy(true);
    try {
      await api.patch(`/production/stages/${stage.id}/status`, { status });
      await refresh();
      flash(`${stage.name} → ${status.replaceAll("_", " ")}.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function recordInspection(event: FormEvent) {
    event.preventDefault();
    if (!selected) return;
    setBusy(true);
    try {
      await api.post("/production/inspections", {
        orderId: selected.id,
        inspectionType: inspection.type,
        result: inspection.result,
        defectsFound: Number(inspection.defects || 0),
        inspector: inspection.inspector || null,
        notes: inspection.notes || null
      });
      await refresh();
      setInspection({ ...inspection, defects: "0", notes: "" });
      flash(
        inspection.result === "FAIL"
          ? "Inspection recorded — order moved to quality hold."
          : "Inspection recorded."
      );
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  if (orders.loading && !orders.data) return <Loading label="Opening the making floor" />;
  if (orders.error) return <ErrorAlert message={orders.error} />;

  const orderBars = analytics.data
    ? Object.entries(analytics.data.ordersByStatus).map(([status, value]) => ({
        label: statusLabel(status),
        value,
        max: analytics.data!.totalOrders
      }))
    : [];
  const stageBars = analytics.data
    ? analytics.data.stagesByStatus.map((entry) => ({
        label: statusLabel(entry.status),
        value: entry.count,
        max: Math.max(...analytics.data!.stagesByStatus.map((item) => item.count), 1)
      }))
    : [];

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Manufacturing"
        title={
          <>
            From approval
            <br />
            to <em>atelier floor</em>.
          </>
        }
        description="Only approved garments enter production. Stages advance through an explicit graph, quality failures create holds, and completed stages close the order."
        actions={<Badge tone="gold">{analytics.data?.totalUnits || 0} units planned</Badge>}
      />

      <ErrorAlert message={error} />
      <OkAlert message={message} />

      <div className="grid cols-4">
        <Stat label="Active orders" value={formatNumber(analytics.data?.totalOrders || 0)} note={<><strong>{formatMoney(analytics.data?.plannedCost || 0)}</strong> planned cost</>} />
        <Stat label="Units" value={formatNumber(analytics.data?.totalUnits || 0)} note="Across all orders" />
        <Stat label="Inspections" value={formatNumber(analytics.data?.inspections || 0)} note={<><strong>{analytics.data?.passed || 0}</strong> passed · <strong>{analytics.data?.failed || 0}</strong> failed</>} />
        <Stat label="Defect rate" value={<>{formatNumber(analytics.data?.defectRatePercent || 0, 1)}<small>%</small></>} note={`${analytics.data?.defects || 0} defects logged`} />
      </div>

      <div className="grid cols-2 section-gap">
        <div className="panel">
          <div className="panel-head">
            <h2>Order pipeline</h2>
            <span className="hint">By status</span>
          </div>
          {orderBars.some((bar) => bar.value > 0) ? <BarList items={orderBars} /> : <Empty>No orders yet.</Empty>}
        </div>
        <div className="panel">
          <div className="panel-head">
            <h2>Stage load</h2>
            <span className="hint">All orders</span>
          </div>
          {stageBars.some((bar) => bar.value > 0) ? <BarList items={stageBars} /> : <Empty>No stages yet.</Empty>}
        </div>
      </div>

      <div className="split section-gap">
        <div className="panel flush">
          <div className="panel-head" style={{ padding: "22px 24px 0" }}>
            <h2>Production orders</h2>
            <span className="hint">Select to inspect</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Order</th>
                  <th>Garment</th>
                  <th>Line</th>
                  <th>Qty</th>
                  <th>Due</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {orders.data?.map((order) => (
                  <tr
                    key={order.id}
                    onClick={() => setSelectedId(order.id)}
                    style={{ cursor: "pointer", background: order.id === selectedId ? "rgba(201,162,39,0.06)" : undefined }}
                  >
                    <td>
                      <strong>{order.orderNumber}</strong>
                      <span className="sub">{order.factoryName || "Atelier"}</span>
                    </td>
                    <td>{order.garment?.name}</td>
                    <td>{order.lineName || "—"}</td>
                    <td>{order.quantity}</td>
                    <td>{formatDate(order.dueDate)}</td>
                    <td><StatusBadge status={order.status} /></td>
                  </tr>
                ))}
                {!orders.data?.length ? (
                  <tr><td colSpan={6}><Empty>No production orders.</Empty></td></tr>
                ) : null}
              </tbody>
            </table>
          </div>
        </div>

        <div className="panel">
          {selected ? (
            <>
              <div className="panel-head">
                <h2>{selected.orderNumber}</h2>
                <StatusBadge status={selected.status} />
              </div>
              <div className="row between">
                <span className="tiny muted">{selected.garment?.name}</span>
                <span className="tiny muted">{formatDate(selected.dueDate)}</span>
              </div>
              <div className="row between section-gap">
                <span className="small muted">{selected.quantity} units · {selected.lineName || "unassigned line"}</span>
                <span className="small muted">{formatMoney(selected.unitCost)} / unit</span>
              </div>

              {ORDER_TRANSITIONS[selected.status].length ? (
                <div className="row section-gap">
                  <select value={orderTarget} onChange={(event) => setOrderTarget(event.target.value)}>
                    <option value="">Move order to…</option>
                    {ORDER_TRANSITIONS[selected.status].map((status) => (
                      <option key={status} value={status}>{status.replaceAll("_", " ")}</option>
                    ))}
                  </select>
                  <button className="btn ghost small" type="button" disabled={busy || !orderTarget} onClick={() => changeOrderStatus(orderTarget)}>
                    Apply
                  </button>
                </div>
              ) : (
                <div className="ai-disclaimer section-gap">This order is closed. No further transitions are allowed.</div>
              )}

              <div className="section-title">Stages</div>
              {detail.data?.stages.length ? (
                <div className="list-tight">
                  {detail.data.stages.map((stage) => (
                    <div key={stage.id} style={{ flexDirection: "column", alignItems: "stretch", gap: 8 }}>
                      <div className="row between">
                        <strong>{stage.sequence}. {stage.name}</strong>
                        <StatusBadge status={stage.status} />
                      </div>
                      <div className="row between">
                        <span className="tiny muted">
                          {stage.plannedHours ? `${stage.plannedHours}h planned` : "no estimate"} · {stage.startedAt ? `started ${formatDate(stage.startedAt)}` : "not started"}
                        </span>
                        <div className="row">
                          {STAGE_TRANSITIONS[stage.status].map((status) => (
                            <button
                              key={status}
                              className="btn ghost small"
                              type="button"
                              disabled={busy}
                              onClick={() => changeStage(stage, status)}
                            >
                              {statusLabel(status)}
                            </button>
                          ))}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <Empty>No stages recorded.</Empty>
              )}

              <div className="section-title">Quality inspections</div>
              {detail.data?.inspections.length ? (
                <div className="list-tight">
                  {detail.data.inspections.map((entry) => (
                    <div key={entry.id}>
                      <div>
                        <strong>{entry.inspectionType}</strong>
                        <span className="sub tiny muted">
                          {entry.inspector || "unassigned"} · {formatDate(entry.inspectedAt)}
                        </span>
                      </div>
                      <div className="stack" style={{ alignItems: "flex-end", gap: 4 }}>
                        <StatusBadge status={entry.result} />
                        <span className="tiny muted">{entry.defectsFound} defects</span>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <Empty>No inspections recorded.</Empty>
              )}

              <form className="form-grid section-gap" onSubmit={recordInspection}>
                <label className="field">
                  Type
                  <select value={inspection.type} onChange={(event) => setInspection({ ...inspection, type: event.target.value })}>
                    {["INLINE", "END_LINE", "FINAL", "AQL"].map((type) => (
                      <option key={type} value={type}>{type}</option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  Result
                  <select value={inspection.result} onChange={(event) => setInspection({ ...inspection, result: event.target.value })}>
                    {["PASS", "FAIL", "CONDITIONAL"].map((result) => (
                      <option key={result} value={result}>{result}</option>
                    ))}
                  </select>
                </label>
                <label className="field">
                  Defects found
                  <input
                    type="number"
                    min={0}
                    value={inspection.defects}
                    onChange={(event) => setInspection({ ...inspection, defects: event.target.value })}
                  />
                </label>
                <label className="field">
                  Inspector
                  <input value={inspection.inspector} onChange={(event) => setInspection({ ...inspection, inspector: event.target.value })} />
                </label>
                <label className="field full">
                  Notes
                  <input value={inspection.notes} onChange={(event) => setInspection({ ...inspection, notes: event.target.value })} />
                </label>
                <button className="btn full" type="submit" disabled={busy}>
                  Record inspection
                </button>
              </form>
            </>
          ) : (
            <Empty>Select an order to inspect stages and quality.</Empty>
          )}
        </div>
      </div>

      <div className="split even section-gap">
        <div className="panel">
          <div className="panel-head">
            <h2>Create production order</h2>
            <span className="hint">Approved garments only</span>
          </div>
          <form className="form-grid" onSubmit={createOrder}>
            <label className="field full">
              Garment
              <select value={form.garmentId} onChange={(event) => setForm({ ...form, garmentId: event.target.value })} required>
                <option value="">Choose approved garment</option>
                {eligibleGarments?.map((garment) => (
                  <option key={garment.id} value={garment.id}>
                    {garment.name} · {garment.sku} · {garment.status}
                  </option>
                ))}
              </select>
            </label>
            <label className="field">
              Order number
              <input value={form.orderNumber} onChange={(event) => setForm({ ...form, orderNumber: event.target.value })} required />
            </label>
            <label className="field">
              Quantity
              <input
                type="number"
                min={1}
                value={form.quantity}
                onChange={(event) => setForm({ ...form, quantity: event.target.value })}
              />
            </label>
            <label className="field">
              Line
              <input value={form.lineName} onChange={(event) => setForm({ ...form, lineName: event.target.value })} />
            </label>
            <label className="field">
              Due date
              <input type="date" value={form.dueDate} onChange={(event) => setForm({ ...form, dueDate: event.target.value })} />
            </label>
            <label className="field">
              Unit cost (EUR)
              <input
                type="number"
                min={0}
                value={form.unitCost}
                onChange={(event) => setForm({ ...form, unitCost: event.target.value })}
              />
            </label>
            <label className="field">
              Factory
              <input value={form.factoryName} onChange={(event) => setForm({ ...form, factoryName: event.target.value })} />
            </label>
            <button className="btn full" type="submit" disabled={busy || !form.garmentId || !form.orderNumber}>
              Create order
            </button>
          </form>
          <div className="ai-disclaimer section-gap">
            <strong>Workflow rule</strong>
            <br />
            Production orders can only be created for APPROVED or IN_PRODUCTION garments. Creating an order moves the
            garment into production.
          </div>
        </div>

        <div className="panel">
          <div className="panel-head">
            <h2>Line capacity</h2>
            <span className="hint">Orders · units</span>
          </div>
          {analytics.data && Object.keys(analytics.data.lineCapacity).length ? (
            <div className="list-tight">
              {Object.entries(analytics.data.lineCapacity).map(([line, stats]) => (
                <div key={line}>
                  <strong>{line}</strong>
                  <span className="small muted">
                    {stats.orders} orders · {formatNumber(stats.units)} units
                  </span>
                </div>
              ))}
            </div>
          ) : (
            <Empty>No line allocation yet.</Empty>
          )}
          <div className="section-title">Maker notes</div>
          <p className="small muted">
            Stage completion automatically completes an order when every stage is COMPLETE. A FAIL inspection moves the
            order to QUALITY_HOLD; a PASS returns it to IN_PROGRESS.
          </p>
        </div>
      </div>
    </div>
  );
}
