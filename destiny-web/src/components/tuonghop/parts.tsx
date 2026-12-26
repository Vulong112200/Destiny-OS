import type { Passage } from "@/lib/tuongHop";

const LEANS: Record<string, { word: string; tone: string }> = {
  "1": { word: "Thuận", tone: "bg-cat/15 text-cat" },
  "0": { word: "Vừa", tone: "bg-slate-100 text-slate-700" },
  "-1": { word: "Cần để tâm", tone: "bg-hung/15 text-hung" },
};

export function LeanBadge({ lean, label }: { lean: number; label?: string }) {
  const { word, tone } = LEANS[String(lean)];
  return (
    <span className={`inline-block rounded-full px-2.5 py-0.5 text-sm font-medium whitespace-nowrap ${tone}`}>
      {label ? (
        <>
          {label}
          <span className="sr-only">, {word}</span>
        </>
      ) : (
        word
      )}
    </span>
  );
}

/** Toggles for the ways of matching; the last one on cannot be switched off. */
export function SystemFilter({
  all,
  chosen,
  onChange,
}: {
  all: string[];
  chosen: string[];
  onChange: (chosen: string[]) => void;
}) {
  return (
    <fieldset className="print:hidden">
      <legend className="mb-2 text-sm font-semibold text-slate-900">Xem theo kiểu hợp nào</legend>
      <div className="flex flex-wrap gap-2">
        {all.map((system) => {
          const on = chosen.includes(system);
          return (
            <label
              key={system}
              className={`cursor-pointer rounded-full border px-3 py-1.5 text-sm font-medium has-focus-visible:outline-2 ${
                on ? "border-son bg-son text-white" : "border-slate-400 bg-white text-slate-700"
              }`}
            >
              <input
                type="checkbox"
                className="sr-only"
                checked={on}
                disabled={on && chosen.length === 1}
                onChange={() => onChange(all.filter((s) => (s === system ? !on : chosen.includes(s))))}
              />
              {on && <span aria-hidden>✓ </span>}
              {system}
            </label>
          );
        })}
      </div>
    </fieldset>
  );
}

export function Passages({ passages }: { passages: Passage[] }) {
  return passages.map((p) => (
    <section key={p.title} className="mt-5">
      <h4 className="font-display text-xl font-semibold text-slate-900">{p.title}</h4>
      {p.text.split("\n\n").map((line, i) => (
        <p key={i} className="mt-2 max-w-prose font-doc text-lg leading-[1.75] text-slate-800">
          {line}
        </p>
      ))}
    </section>
  ));
}
