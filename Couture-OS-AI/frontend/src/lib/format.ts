export function formatMoney(value?: number | null, currency = "EUR"): string {
  if (value === undefined || value === null || Number.isNaN(value)) return "—";
  return new Intl.NumberFormat("en-IE", { style: "currency", currency, maximumFractionDigits: 0 }).format(value);
}

export function formatNumber(value?: number | null, digits = 0): string {
  if (value === undefined || value === null || Number.isNaN(value)) return "—";
  return new Intl.NumberFormat("en-IE", { maximumFractionDigits: digits }).format(value);
}

export function formatDate(value?: string | null): string {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "—";
  return new Intl.DateTimeFormat("en-IE", { dateStyle: "medium" }).format(date);
}

export function formatDateTime(value?: string | null): string {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "—";
  return new Intl.DateTimeFormat("en-IE", { dateStyle: "medium", timeStyle: "short" }).format(date);
}

export function statusLabel(status: string): string {
  return status
    .toLowerCase()
    .split("_")
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(" ");
}

export function toneForStatus(status: string): "gold" | "green" | "red" | "blue" | "muted" {
  const value = status.toUpperCase();
  if (["APPROVED", "COMPLETE", "RELEASED", "PASS", "VERIFIED", "PUBLISHED"].includes(value)) return "green";
  if (["AI_CONCEPT", "CONCEPT", "PLANNED", "LOGGED", "DRAFT"].includes(value)) return "blue";
  if (["FAIL", "QUALITY_HOLD", "BLOCKED", "REJECTED", "CANCELLED", "QUARANTINED"].includes(value)) return "red";
  if (["IN_PRODUCTION", "IN_PROGRESS", "SAMPLE", "SAMPLING", "IN_TESTING"].includes(value)) return "gold";
  return "muted";
}

export function parsePalette(paletteJson?: string | null, fallback: string[] = ["#C9A227", "#E8E2D4"]): string[] {
  if (!paletteJson) return fallback;
  try {
    const parsed = JSON.parse(paletteJson);
    if (Array.isArray(parsed)) {
      const colors = parsed.filter((entry): entry is string => typeof entry === "string" && entry.startsWith("#"));
      if (colors.length) return colors;
    }
  } catch {
    const colors = paletteJson.split(",").map((entry) => entry.trim()).filter((entry) => entry.startsWith("#"));
    if (colors.length) return colors;
  }
  return fallback;
}

export function readFileAsBase64(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => {
      const result = String(reader.result || "");
      resolve(result.includes(",") ? result.split(",")[1] : result);
    };
    reader.onerror = () => reject(reader.error);
    reader.readAsDataURL(file);
  });
}

export function fileToObjectUrl(file: File): string {
  return URL.createObjectURL(file);
}
