import { labelOf } from "@/lib/labels";
import type { EvidenceDto, LabelRegistries } from "@/lib/types";
import { ELEMENT_COLOR } from "./TuTru";

const ORDER = ["WOOD", "FIRE", "EARTH", "METAL", "WATER"];

/** How strong each element stands in this chart, in the degrees of Thiệu Vĩ Hoa's method. */
export function CuongDo({ evidence, labels }: { evidence: EvidenceDto[]; labels: LabelRegistries }) {
  const degrees = evidence.find((e) => e.ruleId === "BAZI_DAY_MASTER_STRENGTH")?.fact.elementDegrees as
    | Record<string, number>
    | undefined;
  const self = String(evidence.find((e) => e.ruleId === "BAZI_PILLAR_DAY")?.fact.stemElement);
  if (!degrees || !ORDER.includes(self)) return null;
  const max = Math.max(1, ...ORDER.map((e) => degrees[e] ?? 0));
  // An element is fed by the one before it in the generating order.
  const feeds = ORDER[(ORDER.indexOf(self) + 4) % 5];

  return (
    <figure className="mx-auto my-6 max-w-xl break-inside-avoid font-sans">
      <figcaption className="mb-3 text-sm font-semibold text-slate-900">Sức của năm hành trong lá số</figcaption>
      <dl className="space-y-2.5">
        {ORDER.map((element) => {
          const value = degrees[element] ?? 0;
          return (
            <div key={element} className="grid grid-cols-[6.5rem_minmax(0,1fr)_3rem] items-center gap-3 text-sm">
              <dt className="text-right leading-tight text-slate-800">
                {labelOf(labels, "FiveElement", element, element)}
                {(element === self || element === feeds) && (
                  <span className="block text-xs text-slate-600">{element === self ? "là bạn" : "nuôi bạn"}</span>
                )}
              </dt>
              <dd className="h-4 bg-slate-100">
                <span className="block h-full" style={{ width: `${(value / max) * 100}%`, background: ELEMENT_COLOR[element] }} />
              </dd>
              <dd className="text-slate-700 tabular-nums">{value === 0 ? "vắng" : `${value}°`}</dd>
            </div>
          );
        })}
      </dl>
      <p className="mt-3 text-xs text-slate-600">
        Tính theo cách cho điểm của Thiệu Vĩ Hoa. Độ dài so các hành trong lá số này với nhau, không so với người khác.
      </p>
    </figure>
  );
}
