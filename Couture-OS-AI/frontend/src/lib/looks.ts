import type { Garment } from "../api/types";
import type { FabricLook } from "../three/garmentScene";
import { parsePalette } from "./format";

export interface Look {
  name: string;
  color: string;
  accent: string;
  fabric: FabricLook;
}

export const DEFAULT_LOOKS: Look[] = [
  { name: "Aurora Silk Column", color: "#E8E2D4", accent: "#C9A227", fabric: "silk" },
  { name: "Midnight Satin Gown", color: "#23232B", accent: "#C9A227", fabric: "satin" },
  { name: "Champagne Wool Cape", color: "#CDBFA4", accent: "#8F6E3A", fabric: "wool" }
];

function fabricFor(garment: Garment): FabricLook {
  const key = `${garment.category || ""} ${garment.silhouette || ""}`.toLowerCase();
  if (key.includes("coat") || key.includes("jacket") || key.includes("tailor") || key.includes("cape")) return "wool";
  if (key.includes("gown") || key.includes("evening") || key.includes("satin")) return "satin";
  if (key.includes("shirt") || key.includes("casual") || key.includes("knit") || key.includes("tee")) return "cotton";
  return "silk";
}

export function looksFromGarments(garments: Garment[]): Look[] {
  const looks = garments.slice(0, 3).map((garment) => {
    const palette = parsePalette(garment.paletteJson || garment.collection?.paletteJson);
    const color = palette[0] || "#E8E2D4";
    const accent = palette.find((entry) => entry.toUpperCase() !== color.toUpperCase()) || "#C9A227";
    return {
      name: garment.name,
      color,
      accent,
      fabric: fabricFor(garment)
    } satisfies Look;
  });
  if (!looks.length) return DEFAULT_LOOKS;
  if (looks.length === 1) return [...looks, DEFAULT_LOOKS[1], DEFAULT_LOOKS[2]];
  if (looks.length === 2) return [...looks, DEFAULT_LOOKS[2]];
  return looks;
}
