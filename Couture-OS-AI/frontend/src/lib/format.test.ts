import { describe, expect, it } from "vitest";
import { formatMoney, parsePalette, statusLabel, toneForStatus } from "./format";

describe("format helpers", () => {
  it("formats currency without cents", () => {
    expect(formatMoney(1850)).toContain("1,850");
    expect(formatMoney(undefined)).toBe("—");
  });

  it("humanises statuses", () => {
    expect(statusLabel("AI_CONCEPT")).toBe("Ai Concept");
    expect(statusLabel("IN_PRODUCTION")).toBe("In Production");
  });

  it("maps status tone", () => {
    expect(toneForStatus("APPROVED")).toBe("green");
    expect(toneForStatus("QUALITY_HOLD")).toBe("red");
    expect(toneForStatus("IN_PROGRESS")).toBe("gold");
  });

  it("parses palettes defensively", () => {
    expect(parsePalette('["#111111","#222222"]')).toEqual(["#111111", "#222222"]);
    expect(parsePalette("#111111,#222222")).toEqual(["#111111", "#222222"]);
    expect(parsePalette("broken")).toEqual(["#C9A227", "#E8E2D4"]);
  });
});
