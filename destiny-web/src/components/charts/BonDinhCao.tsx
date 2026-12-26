import { pinnaclesOf } from "@/lib/book";
import type { EvidenceDto } from "@/lib/types";

/** Numerology's four pinnacles as four peaks in the order they are climbed. */
export function BonDinhCao({ evidence }: { evidence: EvidenceDto[] }) {
  const peaks = pinnaclesOf(evidence);
  if (!peaks) return null;

  return (
    <figure className="mx-auto mb-7 max-w-xl break-inside-avoid font-sans">
      <ol className="grid grid-cols-4 border-b border-slate-400">
        {peaks.map((p) => (
          <li key={p.order} className="flex flex-col items-center text-center">
            <span className="flex h-10 items-end pb-1 text-xs font-semibold text-son">{p.current && "Đang đi qua"}</span>
            <span className="relative block w-full">
              <svg viewBox="0 0 100 80" className="block w-full" aria-hidden>
                <path
                  d="M0 80 L38 18 Q50 2 62 18 L100 80 Z"
                  className={p.current ? "fill-son" : "fill-slate-200"}
                />
              </svg>
              <span
                className={`absolute inset-x-0 bottom-1 font-display text-2xl font-semibold sm:text-4xl ${p.current ? "text-white" : "text-slate-900"}`}
              >
                <span className="sr-only">Đỉnh cao thứ {p.order}, số </span>
                {p.value}
              </span>
            </span>
          </li>
        ))}
      </ol>
      <ol className="grid grid-cols-4 pt-2 text-center text-xs leading-snug text-slate-700">
        {peaks.map((p) => (
          <li key={p.order}>{p.ages}</li>
        ))}
      </ol>
      <figcaption className="mt-2 text-center text-xs leading-snug text-slate-600">
        Bốn đỉnh cao của đời bạn, theo tuổi. Bốn ngọn vẽ bằng nhau vì không chặng nào hơn chặng nào.
      </figcaption>
    </figure>
  );
}
