import { labelOf } from "@/lib/labels";
import type { EvidenceDto, LabelRegistries } from "@/lib/types";
import { animalName, ConGiap } from "../icons/ConGiap";

const POSITIONS = ["YEAR", "MONTH", "DAY", "HOUR"];
export const ELEMENT_COLOR: Record<string, string> = {
  WOOD: "var(--color-moc)", FIRE: "var(--color-hoa)", EARTH: "var(--color-tho)",
  METAL: "var(--color-kim)", WATER: "var(--color-thuy)",
};

/** The four pillars as four tablets: stem above, branch and its animal below, each in the colour of its element. */
export function TuTru({ evidence, labels }: { evidence: EvidenceDto[]; labels: LabelRegistries }) {
  const pillars = POSITIONS.map((p) => evidence.find((e) => e.ruleId === `BAZI_PILLAR_${p}`)?.fact).filter((f) => f !== undefined);
  if (pillars.length === 0) return null;
  const name = (type: string, value: unknown) => labelOf(labels, type, String(value), String(value));
  return (
    <ol className="mx-auto grid max-w-2xl break-inside-avoid grid-cols-2 gap-3 sm:auto-cols-fr sm:grid-flow-col sm:grid-cols-none print:auto-cols-fr print:grid-flow-col print:grid-cols-none">
      {pillars.map((p) => {
        const day = p.position === "DAY";
        const branch = String(p.branch);
        return (
          <li
            key={String(p.position)}
            className={`border bg-white px-2 pt-3 pb-4 text-center ${day ? "border-2 border-son" : "border-slate-300"}`}
          >
            <p className="text-xs text-slate-600">{name("PillarPosition", p.position)}</p>
            <p className="mt-1 font-display text-4xl leading-tight font-semibold" style={{ color: ELEMENT_COLOR[String(p.stemElement)] }}>
              {name("HeavenlyStem", p.stem)}
            </p>
            <p className="text-xs text-slate-600">{name("FiveElement", p.stemElement)}</p>
            <div style={{ color: ELEMENT_COLOR[String(p.branchElement)] }}>
              <ConGiap branch={branch} className="mx-auto mt-3 h-20 w-20" />
              <p className="font-display text-3xl leading-tight font-semibold">{name("EarthlyBranch", branch)}</p>
            </div>
            <p className="text-xs text-slate-600">
              {animalName(branch)}, {name("FiveElement", p.branchElement)}
            </p>
            <p className="mt-2 border-t border-slate-200 pt-2 text-xs font-medium text-slate-800">
              {day ? "Nhật Chủ, là bạn" : name("TenGod", p.stemTenGod)}
            </p>
          </li>
        );
      })}
    </ol>
  );
}
