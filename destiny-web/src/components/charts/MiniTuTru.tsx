import { labelOf } from "@/lib/labels";
import type { EvidenceDto, LabelRegistries } from "@/lib/types";
import { ELEMENT_COLOR } from "./TuTru";

/** Which pillars each chapter is about. */
export const PILLARS_OF: Record<string, string[]> = {
  NHAT_TRU: ["DAY"],
  TRU_NAM: ["YEAR"],
  TRU_THANG: ["MONTH"],
  TRU_GIO: ["HOUR"],
  GAP_NHAU: ["YEAR", "MONTH", "DAY", "HOUR"],
  BAN_DOI: ["DAY"],
  CON_CAI: ["HOUR"],
};

/** The four pillars in small, with the ones this chapter reads set apart. */
export function MiniTuTru({
  evidence,
  labels,
  marked,
}: {
  evidence: EvidenceDto[];
  labels: LabelRegistries;
  marked: string[];
}) {
  const pillars = ["YEAR", "MONTH", "DAY", "HOUR"]
    .map((p) => evidence.find((e) => e.ruleId === `BAZI_PILLAR_${p}`)?.fact)
    .filter((f) => f !== undefined);
  if (pillars.length === 0) return null;
  const name = (type: string, value: unknown) => labelOf(labels, type, String(value), String(value));
  return (
    <ol className="mx-auto mb-7 flex max-w-sm break-inside-avoid break-after-avoid justify-center gap-2 text-center">
      {pillars.map((p) => {
        const on = marked.includes(String(p.position));
        return (
          <li
            key={String(p.position)}
            aria-current={on ? "true" : undefined}
            className={`flex-1 border py-2 ${on ? "border-son bg-son-nhat" : "border-slate-200"}`}
          >
            <span className="block text-xs text-slate-600">{name("PillarPosition", p.position)}</span>
            <span className="block font-display text-2xl leading-tight font-semibold" style={{ color: ELEMENT_COLOR[String(p.stemElement)] }}>
              {name("HeavenlyStem", p.stem)}
            </span>
            <span className="block font-display text-2xl leading-tight font-semibold" style={{ color: ELEMENT_COLOR[String(p.branchElement)] }}>
              {name("EarthlyBranch", p.branch)}
            </span>
          </li>
        );
      })}
    </ol>
  );
}
