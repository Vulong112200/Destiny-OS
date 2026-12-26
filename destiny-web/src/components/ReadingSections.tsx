import type { EvidenceDto, LabelRegistries, ScenarioRunResponse } from "@/lib/types";
import { EngineName } from "./EngineName";

interface Section {
  title: string;
  dimension: string;
  text: string;
}

/** Reading order when several systems took part; anything else follows as it came. */
const ENGINE_ORDER = ["BAZI", "ZIWEI", "NUMEROLOGY_PYTHAGOREAN", "TAROT"];

function sectionsOf(evidence: EvidenceDto): Section[] {
  return Array.isArray(evidence.fact.sections) ? (evidence.fact.sections as Section[]) : [];
}

/** Every engine that writes a reading stores it as one evidence row named `<ENGINE>_READING`. */
export function readingsOf(result: ScenarioRunResponse): EvidenceDto[] {
  const rank = (e: EvidenceDto) => (ENGINE_ORDER.indexOf(e.engine) + ENGINE_ORDER.length + 1) % (ENGINE_ORDER.length + 1);
  return result.evidence
    .filter((e) => e.ruleId.endsWith("_READING"))
    .sort((a, b) => rank(a) - rank(b));
}

/** One system with its own reading: there is nothing to compare it with. */
export function isSingleReading(result: ScenarioRunResponse): boolean {
  return result.engines.length === 1 && readingsOf(result).length === 1;
}

/**
 * The written reading of each system, one article per system.
 *
 * What answers the chosen topic starts open; the rest is one click away, so a
 * career question is not buried under twelve Tử Vi palaces.
 */
export function ReadingSections({
  result,
  labels,
}: {
  result: ScenarioRunResponse;
  labels?: LabelRegistries;
}) {
  const wholeLife = result.scenarioId === "LIFE_READING";
  const relevant = new Set((result.dimensions ?? []).map((d) => d.technical));

  function startsOpen(engine: string, section: Section, index: number): boolean {
    if (index === 0) return true;
    if (section.dimension === "OTHER") {
      // In Tarot these are the cards in their places, which is the reading itself.
      return engine === "TAROT" || (wholeLife && engine !== "ZIWEI");
    }
    return relevant.has(section.dimension);
  }

  return readingsOf(result).map((evidence) => (
    <article
      key={evidence.evidenceId}
      id={`luan-${evidence.engine}`}
      className="scroll-mt-20 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm lg:p-8"
    >
      <header className="mb-2">
        <p className="text-sm font-medium text-indigo-700">
          <EngineName id={evidence.engine} labels={labels} />
        </p>
        <h2 className="mt-1 text-2xl font-semibold text-slate-900">{String(evidence.fact.title ?? "")}</h2>
      </header>

      <div className="divide-y divide-slate-100">
        {sectionsOf(evidence).map((section, i) => (
          <details key={i} open={startsOpen(evidence.engine, section, i)} className="group py-4">
            <summary className="flex cursor-pointer list-none items-baseline justify-between gap-3 text-lg font-semibold text-slate-900">
              {section.title}
              <span aria-hidden className="shrink-0 text-slate-400 transition-transform group-open:rotate-90">
                ›
              </span>
            </summary>
            <div className="mt-2 max-w-prose space-y-3 leading-relaxed text-slate-700">
              {section.text.split("\n\n").map((paragraph, j) => (
                <p key={j}>{paragraph}</p>
              ))}
            </div>
          </details>
        ))}
      </div>

      <p className="mt-4 border-t border-slate-100 pt-3 text-xs text-slate-500">
        {String(evidence.fact.basis ?? "")}
      </p>
    </article>
  ));
}
