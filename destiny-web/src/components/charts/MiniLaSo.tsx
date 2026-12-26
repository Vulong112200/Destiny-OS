import type { EvidenceDto } from "@/lib/types";
import { facingOf, PLACE } from "@/lib/laSo";

interface Cell {
  branch: string;
  palace: string;
  majors: { name: string }[];
}

/** A thumbnail of the Tử Vi chart: where this palace sits, and the three that face it. */
export function MiniLaSo({ evidence, palace }: { evidence: EvidenceDto[]; palace: string }) {
  const cells = evidence.find((e) => e.ruleId === "ZIWEI_CHART")?.fact.cells as Cell[] | undefined;
  const cell = cells?.find((c) => c.palace === palace);
  if (!cells || !cell) return null;
  const facing = facingOf(cells, cell.branch);
  const stars = cell.majors.map((m) => m.name).join(", ") || "vô chính diệu";

  return (
    <figure className="mx-auto mb-5 w-44 break-inside-avoid sm:float-right sm:mb-3 sm:ml-7">
      <div
        role="img"
        aria-label={`Vị trí cung ${palace} trên lá số, tại ${cell.branch}. Ba cung chiếu về: ${facing.map((c) => c.palace).join(", ")}.`}
        className="grid aspect-square grid-cols-4 grid-rows-4 gap-0.5 border border-slate-400 p-0.5 font-sans"
      >
        {cells.map((c) => (
          <span
            key={c.branch}
            style={{ gridArea: PLACE[c.branch] }}
            className={`flex items-center justify-center text-xs ${
              c === cell
                ? "bg-son font-semibold text-white"
                : facing.includes(c)
                  ? "bg-indigo-200 text-slate-900"
                  : "bg-slate-100 text-slate-600"
            }`}
          >
            {c.branch}
          </span>
        ))}
        <span
          style={{ gridArea: "2 / 2 / 4 / 4" }}
          className="flex items-center justify-center text-center font-display text-lg leading-tight font-semibold text-slate-900"
        >
          {palace}
        </span>
      </div>
      <figcaption className="mt-2 text-center font-sans text-xs leading-snug text-slate-600">
        Cung {palace}: {stars}. Ô vàng là ba cung chiếu về.
      </figcaption>
    </figure>
  );
}
