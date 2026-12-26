import type { BookTimeline } from "@/lib/book";

const LEVELS = ["thuận", "bình bình", "cần giữ"];

/** "36 đến 45 tuổi" as 36, "Tháng 4" as 4. */
function shortLabel(label: string): string {
  return label.split(" đến ")[0].replace("Tháng ", "");
}

/**
 * A run of periods on three written levels. There is no scale between them and
 * no number behind them, so the line only ever touches the three rows.
 */
export function DuongVan({ title, periods }: Pick<BookTimeline, "title" | "periods">) {
  const n = periods.length;
  const row = (lean: number) => 1 - Math.sign(lean);
  const x = (i: number) => ((i + 0.5) / n) * 100;
  const y = (lean: number) => ((row(lean) + 0.5) / 3) * 100;

  return (
    <figure className="my-6 break-inside-avoid font-sans">
      <figcaption className="mb-3 text-sm font-semibold text-slate-900">{title}</figcaption>
      <div className="grid grid-cols-[4.5rem_minmax(0,1fr)] gap-x-2">
        <div aria-hidden className="grid h-32 grid-rows-3 text-xs text-slate-600">
          {LEVELS.map((level) => (
            <span key={level} className="flex items-center justify-end">
              {level}
            </span>
          ))}
        </div>
        <div
          role="img"
          aria-label={`${title}: ${periods.map((p) => `${p.label} ${LEVELS[row(p.lean)]}${p.current ? ", đang ở đây" : ""}`).join("; ")}`}
          className="relative h-32 border-b border-l border-slate-300"
        >
          <svg viewBox="0 0 100 100" preserveAspectRatio="none" className="absolute inset-0 h-full w-full">
            {[1, 0, -1].map((lean) => (
              <line key={lean} x1="0" x2="100" y1={y(lean)} y2={y(lean)} className="stroke-slate-200" vectorEffect="non-scaling-stroke" />
            ))}
            <polyline
              points={periods.map((p, i) => `${x(i)},${y(p.lean)}`).join(" ")}
              fill="none"
              strokeWidth="2"
              strokeLinejoin="round"
              className="stroke-indigo-500"
              vectorEffect="non-scaling-stroke"
            />
          </svg>
          {periods.map((p, i) => (
            <span
              key={p.label}
              title={`${p.label}: ${LEVELS[row(p.lean)]}`}
              style={{ left: `${x(i)}%`, top: `${y(p.lean)}%` }}
              className="absolute flex h-7 w-7 -translate-x-1/2 -translate-y-1/2 items-center justify-center"
            >
              <span
                className={`block rounded-full ${p.lean > 0 ? "bg-cat" : p.lean < 0 ? "bg-hung" : "bg-slate-500"} ${
                  p.current ? "h-4 w-4 ring-2 ring-slate-900 ring-offset-2 ring-offset-white" : "h-2.5 w-2.5 ring-2 ring-white"
                }`}
              />
            </span>
          ))}
        </div>
        <span />
        <div aria-hidden className="relative mt-1.5 h-9 text-xs text-slate-600">
          {periods.map((p, i) => (
            <span
              key={p.label}
              style={{ left: `${x(i)}%` }}
              className={`absolute -translate-x-1/2 text-center ${p.current ? "font-semibold text-slate-900" : ""} ${
                n > 8 && i % 2 === 1 ? "top-4" : ""
              }`}
            >
              {shortLabel(p.label)}
            </span>
          ))}
        </div>
      </div>
      <p className="text-right text-xs text-slate-600">
        {!periods[0].label.startsWith("Tháng") &&
          `Số bên dưới là ${periods[0].label.includes("tuổi") ? "tuổi âm" : /^\d{4}/.test(periods[0].label) ? "năm" : "ngày"} bắt đầu mỗi chặng. `}
        {periods.some((p) => p.current) && "Chấm có viền là chặng bạn đang ở."}
      </p>
    </figure>
  );
}
