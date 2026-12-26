import type { EvidenceDto } from "@/lib/types";
import { PLACE } from "@/lib/laSo";

interface Cell {
  branch: string;
  palace: string;
  /** Absent on results stored before Tử Vi 1.3. */
  lean?: number;
}

const LEANS: Record<string, { word: string; tone: string }> = {
  "1": { word: "thuận", tone: "bg-cat/15 text-cat" },
  "0": { word: "vừa", tone: "bg-slate-100 text-slate-700" },
  "-1": { word: "cần giữ", tone: "bg-hung/15 text-hung" },
};

/** The twelve palaces in their places, each saying which way it leans. */
export function BanDoCung({ evidence }: { evidence: EvidenceDto[] }) {
  const cells = evidence.find((e) => e.ruleId === "ZIWEI_CHART")?.fact.cells as Cell[] | undefined;
  if (!cells?.every((c) => c.lean !== undefined)) return null;

  return (
    <figure className="mx-auto mb-7 max-w-lg break-inside-avoid">
      <ul className="grid aspect-square grid-cols-4 grid-rows-4 gap-1 border border-slate-400 p-1 font-sans">
        {cells.map((c) => {
          const { word, tone } = LEANS[String(c.lean)];
          return (
            <li
              key={c.branch}
              style={{ gridArea: PLACE[c.branch] }}
              className={`flex flex-col items-center justify-center text-center leading-tight ${tone}`}
            >
              <span className="text-xs font-semibold sm:text-sm">{c.palace}</span>
              <span className="text-xs">{word}</span>
            </li>
          );
        })}
        <li
          aria-hidden
          style={{ gridArea: "2 / 2 / 4 / 4" }}
          className="flex items-center justify-center text-center text-balance font-display text-2xl leading-tight font-semibold text-slate-900"
        >
          Mười hai cung, thuận và khó
        </li>
      </ul>
      <figcaption className="mt-2 text-center font-sans text-xs leading-snug text-slate-600">
        Mỗi cung tính cả sao tại chỗ và ba cung chiếu về. Chữ &quot;cần giữ&quot; là chỗ nên để tâm, không phải điềm xấu.
      </figcaption>
    </figure>
  );
}
