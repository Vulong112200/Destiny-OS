"use client";

import { useState } from "react";

export interface TimelineData {
  title: string;
  periods: {
    label: string;
    title: string;
    current: boolean;
    /** 1 favourable, 0 balanced, -1 needs care. */
    lean: number;
    text: string;
  }[];
}

function leanOf(lean: number): { word: string; tone: string } {
  if (lean > 0) return { word: "thuận", tone: "text-cat" };
  if (lean < 0) return { word: "cần giữ", tone: "text-hung" };
  return { word: "bình bình", tone: "text-slate-600" };
}

/** A first line of its own is a label, such as "Nghề" or "Tiền". */
function Paragraph({ text }: { text: string }) {
  const [label, body] = text.includes("\n") ? text.split("\n", 2) : [null, text];
  return (
    <p>
      {label && <strong className="block font-sans text-sm font-semibold text-indigo-700">{label}</strong>}
      {body}
    </p>
  );
}

/** A run of periods, one readable at a time; on paper all of them are printed. */
export function Timeline({ title, periods, level = 3 }: TimelineData & { level?: 3 | 4 }) {
  const Title = `h${level}` as const;
  const Period = level === 3 ? "h4" : "h5";
  const [open, setOpen] = useState(() => Math.max(0, periods.findIndex((p) => p.current)));

  return (
    <section className="border-t border-slate-100 py-4">
      <Title className="font-display text-xl font-semibold text-slate-900">{title}</Title>
      <div role="group" aria-label={title} className="mt-3 grid grid-cols-3 gap-2 sm:grid-cols-4 xl:grid-cols-6 print:hidden">
        {periods.map((p, i) => {
          const { word, tone } = leanOf(p.lean);
          return (
            <button
              key={p.label}
              type="button"
              aria-pressed={i === open}
              onClick={() => setOpen(i)}
              className={`rounded-lg border px-2 py-2 text-left text-sm ${
                i === open ? "border-son bg-son-nhat" : "border-slate-200 bg-white hover:border-slate-400"
              }`}
            >
              <span className="block font-medium text-slate-900">{p.label}</span>
              <span className={`block text-xs ${tone}`}>{word}</span>
              {p.current && <span className="block text-xs font-semibold text-son">đang ở đây</span>}
            </button>
          );
        })}
      </div>
      <div aria-live="polite">
        {periods.map((p, i) => (
          <div key={p.label} className={`mt-4 ${i === open ? "" : "hidden print:block"}`}>
            <Period className="font-semibold text-slate-900">
              {!p.title.startsWith(p.label) && <span className="hidden print:inline">{p.label}. </span>}
              {p.title}
            </Period>
            <div className="mt-1 max-w-prose space-y-3 font-doc text-lg leading-relaxed text-slate-800">
              {p.text.split("\n\n").map((paragraph, j) => (
                <Paragraph key={j} text={paragraph} />
              ))}
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
