import type { ReactNode } from "react";
import { toneForStatus } from "../lib/format";

export function Badge({ children, tone }: { children: ReactNode; tone?: "gold" | "green" | "red" | "blue" | "muted" }) {
  return <span className={`badge ${tone || ""}`}>{children}</span>;
}

export function StatusBadge({ status, ai }: { status: string; ai?: boolean }) {
  return (
    <span className={`badge ${toneForStatus(status)}`}>
      {ai ? <em style={{ fontFamily: "var(--serif)", fontStyle: "normal", color: "var(--gold)" }}>AI ·</em> : null}
      {status.replaceAll("_", " ")}
    </span>
  );
}

export function PageHeader({
  eyebrow,
  title,
  description,
  actions
}: {
  eyebrow: string;
  title: ReactNode;
  description?: string;
  actions?: ReactNode;
}) {
  return (
    <div className="page-head">
      <div>
        <div className="eyebrow">{eyebrow}</div>
        <h1>{title}</h1>
        {description ? <p>{description}</p> : null}
      </div>
      {actions ? <div className="actions">{actions}</div> : null}
    </div>
  );
}

export function Loading({ label = "Loading atelier data" }: { label?: string }) {
  return (
    <div className="loading">
      <span className="spinner" />
      {label}
    </div>
  );
}

export function ErrorAlert({ message }: { message?: string | null }) {
  if (!message) return null;
  return <div className="alert">{message}</div>;
}

export function OkAlert({ message }: { message?: string | null }) {
  if (!message) return null;
  return <div className="alert ok">{message}</div>;
}

export function Empty({ children = "No records yet." }: { children?: ReactNode }) {
  return <div className="empty">{children}</div>;
}

export function BarList({ items }: { items: { label: string; value: number; max: number; suffix?: string }[] }) {
  return (
    <div className="bar-list">
      {items.map((item) => (
        <div className="bar-row" key={item.label}>
          <span>{item.label}</span>
          <div className="bar-track">
            <div className="bar-fill" style={{ width: `${item.max ? Math.min(100, (item.value / item.max) * 100) : 0}%` }} />
          </div>
          <em>{item.value}{item.suffix || ""}</em>
        </div>
      ))}
    </div>
  );
}

export function Swatches({ colors }: { colors: string[] }) {
  return (
    <div className="swatch-row">
      {colors.map((color) => (
        <span className="swatch" key={color} title={color} style={{ background: color }} />
      ))}
    </div>
  );
}

export function Stat({ label, value, note }: { label: string; value: ReactNode; note?: ReactNode }) {
  return (
    <div className="panel kpi">
      <span className="kpi-label">{label}</span>
      <span className="kpi-value">{value}</span>
      {note ? <span className="kpi-note">{note}</span> : null}
    </div>
  );
}
