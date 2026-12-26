import type { ReactNode } from "react";
import type { EvidenceDto } from "@/lib/types";
import { ChanDung, figureFor } from "../icons/ChanDung";
import { TarotFace } from "../tarot/TarotFace";

/** Bottom line first, solid is true. */
const TRIGRAM_LINES: Record<string, boolean[]> = {
  KIEN: [true, true, true],
  DOAI: [true, true, false],
  LY: [true, false, true],
  CHAN: [true, false, false],
  TON: [false, true, true],
  KHAM: [false, true, false],
  CAN: [false, false, true],
  KHON: [false, false, false],
};

/** What stands on a volume's cover, always taken from this very chart, and the line under it. */
export function volumeCover(engine: string, evidence: EvidenceDto[]): { figure: ReactNode; line: string } {
  const factOf = (rule: string) => evidence.find((e) => e.ruleId === rule)?.fact;
  const title = String(factOf(`${engine}_READING`)?.title ?? "");

  switch (engine) {
    case "ZIWEI": {
      const cells = factOf("ZIWEI_CHART")?.cells as { palace: string; majors: { name: string }[] }[] | undefined;
      const figure = figureFor(cells?.find((c) => c.palace === "Mệnh")?.majors[0]?.name ?? "", undefined);
      return { figure: figure && <ChanDung figure={figure} />, line: figure?.epithet ?? title };
    }
    case "BAZI": {
      const figure = figureFor(undefined, factOf("BAZI_PILLAR_DAY")?.stem as string | undefined);
      return { figure: figure && <ChanDung figure={figure} />, line: figure?.epithet ?? title };
    }
    case "NUMEROLOGY_PYTHAGOREAN":
      return {
        figure: <span className="block font-display text-7xl leading-none">{String(factOf("NUMEROLOGY_LIFE_PATH")?.value ?? "")}</span>,
        line: "Số Chủ Đạo",
      };
    case "TAROT": {
      const draws = evidence.filter((e) => e.ruleId === "TAROT_SEEDED_DRAW");
      const first = draws[0]?.fact;
      return {
        figure: first && (
          <div className="mx-auto w-4/5">
            <TarotFace
              plain
              card={{ id: String(first.cardId), name: String(first.cardName), reversed: first.orientation === "REVERSED" }}
            />
          </div>
        ),
        line: `${draws.length} lá bài`,
      };
    }
    case "ICHING": {
      const lines = factOf("ICHING_DRAWN_LINES")?.lines;
      const yang = Array.isArray(lines) ? lines.map((l) => String(l).endsWith("YANG")) : [];
      return { figure: <Lines yang={yang} />, line: title };
    }
    case "FENGSHUI_KUA": {
      const trigram = evidence.map((e) => e.fact.trigram).find((t) => typeof t === "string") as string | undefined;
      return { figure: <Lines yang={TRIGRAM_LINES[trigram ?? ""] ?? []} />, line: title || "Tám hướng" };
    }
    default:
      return { figure: <Sky />, line: title || "Lá số lúc sinh" };
  }
}

/** Solid and broken bars, the first one at the bottom. */
function Lines({ yang }: { yang: boolean[] }) {
  return (
    <svg viewBox={`0 0 64 ${yang.length * 10 - 4 || 1}`} aria-hidden className="mx-auto w-3/4 fill-current">
      {yang.map((solid, i) => {
        const y = (yang.length - 1 - i) * 10;
        return solid ? (
          <rect key={i} y={y} width="64" height="6" />
        ) : (
          <path key={i} d={`M0 ${y}h27v6h-27zM37 ${y}h27v6h-27z`} />
        );
      })}
    </svg>
  );
}

/** Twelve signs around the horizon. */
function Sky() {
  return (
    <svg viewBox="0 0 64 64" aria-hidden fill="none" stroke="currentColor" strokeWidth="1.4">
      <circle cx="32" cy="32" r="28" />
      <circle cx="32" cy="32" r="20" />
      <circle cx="32" cy="32" r="3" />
      {Array.from({ length: 12 }, (_, i) => (
        <path key={i} d="M32 4v8" transform={`rotate(${i * 30} 32 32)`} />
      ))}
      <path d="M4 32h16M44 32h16" />
    </svg>
  );
}
