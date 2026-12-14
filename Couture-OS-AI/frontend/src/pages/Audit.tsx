import { useState } from "react";
import { api } from "../api/client";
import type { AuditPage } from "../api/types";
import { useApi } from "../hooks/useApi";
import { Badge, Empty, ErrorAlert, Loading, PageHeader, Stat } from "../components/ui";
import { formatDateTime } from "../lib/format";
import { useAuth } from "../state/AuthContext";

export default function Audit() {
  const { session } = useAuth();
  const [page, setPage] = useState(0);
  const [query, setQuery] = useState("");
  const audit = useApi<AuditPage>(() => api.get(`/audit?page=${page}&size=25`), [page]);
  const allowed = session?.user.role === "BRAND_MANAGER" || session?.user.role === "ANALYST";

  if (!allowed) {
    return (
      <div className="fade-in">
        <PageHeader
          eyebrow="Governance"
          title="Audit trail"
          description="The audit ledger is restricted to brand managers and analysts."
        />
        <div className="panel">
          <Empty>
            Your role ({session?.user.role.replaceAll("_", " ")}) cannot read the tenant audit trail. Ask a brand
            manager for access.
          </Empty>
        </div>
      </div>
    );
  }

  const filtered = audit.data?.content.filter((entry) => {
    if (!query.trim()) return true;
    const haystack = `${entry.actorEmail || ""} ${entry.action} ${entry.entityType || ""} ${entry.details || ""}`.toLowerCase();
    return haystack.includes(query.toLowerCase());
  });

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Governance"
        title={
          <>
            Every decision
            <br />
            leaves a <em>trace</em>.
          </>
        }
        description="Tenant-scoped audit entries for approvals, lifecycle changes, AI imports, quality events and showroom publishing."
        actions={<Badge tone="gold">{audit.data?.totalElements || 0} entries</Badge>}
      />

      {audit.error ? <ErrorAlert message={audit.error} /> : null}

      <div className="grid cols-3">
        <Stat label="Total entries" value={audit.data?.totalElements || 0} note="Tenant scoped" />
        <Stat label="Page" value={`${(audit.data?.page || 0) + 1}/${Math.max(audit.data?.totalPages || 1, 1)}`} note="25 per page" />
        <Stat label="Filtered" value={filtered?.length || 0} note={query ? `Matching "${query}"` : "No filter"} />
      </div>

      <div className="panel section-gap">
        <div className="panel-head">
          <h2>Audit ledger</h2>
          <input
            style={{ maxWidth: 280 }}
            placeholder="Filter action, actor, entity…"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
          />
        </div>
        {audit.loading && !audit.data ? (
          <Loading label="Reading the ledger" />
        ) : filtered?.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>When</th>
                  <th>Actor</th>
                  <th>Action</th>
                  <th>Entity</th>
                  <th>Details</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((entry) => (
                  <tr key={entry.id}>
                    <td className="small">{formatDateTime(entry.createdAt)}</td>
                    <td>{entry.actorEmail || "system"}</td>
                    <td><Badge tone="gold">{entry.action}</Badge></td>
                    <td className="small">
                      {entry.entityType || "—"}
                      {entry.entityId ? <span className="sub">id {entry.entityId}</span> : null}
                    </td>
                    <td className="small muted">{entry.details || "—"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <Empty>{query ? "No entries match this filter." : "No audit entries yet."}</Empty>
        )}
        <div className="row between section-gap">
          <button className="btn ghost small" type="button" disabled={page <= 0} onClick={() => setPage((value) => Math.max(0, value - 1))}>
            Previous
          </button>
          <span className="tiny muted">
            Page {(audit.data?.page || 0) + 1} of {Math.max(audit.data?.totalPages || 1, 1)}
          </span>
          <button
            className="btn ghost small"
            type="button"
            disabled={!audit.data || page + 1 >= audit.data.totalPages}
            onClick={() => setPage((value) => value + 1)}
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
}
