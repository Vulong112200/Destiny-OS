import type { EngineOutcomeDto, LabelRegistries } from "@/lib/types";
import { EngineName } from "./EngineName";

/** The charts already say these in their own place. */
const SAID_ON_CHART = /_SECTION_BLOCKED_|^BAZI_NO_HOUR_PILLAR$|^KUA_NO_FACING_DIRECTION$|^NOT_APPLICABLE$/;

/** What the reader should know before trusting a chart, such as a birth date two conventions read differently. */
export function CanhBao({ engines, labels }: { engines: EngineOutcomeDto[]; labels?: LabelRegistries }) {
  const notes = engines.flatMap((e) =>
    (e.warnings ?? []).filter((w) => !SAID_ON_CHART.test(w.code)).map((w) => ({ ...w, engine: e.engine })),
  );
  if (notes.length === 0) return null;
  return (
    <ul aria-label="Điều cần biết về lá số" className="space-y-2 border-l-4 border-amber-500 bg-amber-50 px-5 py-4 text-slate-800">
      {notes.map((n) => (
        <li key={`${n.engine}-${n.code}`}>
          {labels && (
            <>
              <EngineName id={n.engine} labels={labels} className="font-semibold" />:{" "}
            </>
          )}
          {n.message}
        </li>
      ))}
    </ul>
  );
}
