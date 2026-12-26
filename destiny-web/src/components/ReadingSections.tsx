import { topicDimensions } from "@/lib/reading";
import { asSupportedScenario, tarotMeaningKeyFor } from "@/lib/scenarioMeta";
import { tarotCardNameVi, tarotPositionLabelVi } from "@/lib/tarotCards";
import type { EvidenceDto, LabelRegistries, ScenarioRunResponse } from "@/lib/types";
import { EngineName } from "./EngineName";
import { Timeline, type TimelineData } from "./Timeline";

interface Section {
  title: string;
  dimension: string;
  text: string;
  /** One closing line; absent on results stored before it was written. */
  close?: string;
}

/** Reading order when several systems took part; anything else follows as it came. */
const ENGINE_ORDER = ["BAZI", "ZIWEI", "NUMEROLOGY_PYTHAGOREAN", "TAROT", "ICHING", "FENGSHUI_KUA"];

function sectionsOf(evidence: EvidenceDto): Section[] {
  return Array.isArray(evidence.fact.sections) ? (evidence.fact.sections as Section[]) : [];
}

/** Absent on results stored before periods were written. */
function timelinesOf(evidence: EvidenceDto): TimelineData[] {
  return Array.isArray(evidence.fact.timelines) ? (evidence.fact.timelines as TimelineData[]) : [];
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
 * Tarot read for the topic: every card in its place, in the text written for
 * that topic, instead of each card's general meaning plus a topic digest of four.
 */
function tarotTopicSections(result: ScenarioRunResponse, dimension: string): Section[] {
  return result.evidence
    .filter((e) => e.ruleId === "TAROT_SEEDED_DRAW")
    .flatMap((e) => {
      const text = (e.fact.meaning as Record<string, unknown> | undefined)?.[dimension.toLowerCase()];
      if (typeof text !== "string" || text.trim() === "") return [];
      const name = tarotCardNameVi(String(e.fact.cardId ?? ""), String(e.fact.cardName ?? ""));
      const place = tarotPositionLabelVi(String(e.fact.position ?? ""));
      return [{ title: `${place}: ${name}${e.fact.orientation === "REVERSED" ? " (ngược)" : ""}`, dimension, text }];
    });
}

/** Splits one reading into what answers the question and everything else, main topic first. */
function splitByTopic(result: ScenarioRunResponse, evidence: EvidenceDto, topic: string[]) {
  let sections = sectionsOf(evidence);
  if (evidence.engine === "TAROT") {
    const dimension = tarotMeaningKeyFor(asSupportedScenario(result.scenarioId)).toUpperCase();
    const cards = tarotTopicSections(result, dimension);
    if (cards.length > 0) sections = [...cards, ...sections.filter((s) => s.dimension !== dimension)];
  }
  const of = (dimensions: string[]) => dimensions.flatMap((d) => sections.filter((s) => s.dimension === d));
  // DECISION sections are advice for life at large ("one evening a week off from
  // the housework"), so they answer only when the reading has nothing closer.
  const main = of(topic.filter((d) => d !== "DECISION"));
  const answers = main.length > 0 ? main : of(topic);
  return { answers, rest: sections.filter((s) => !answers.includes(s)) };
}

function SectionList({ sections, isOpen }: { sections: Section[]; isOpen: (section: Section, index: number) => boolean }) {
  return (
    <div className="divide-y divide-slate-100">
      {sections.map((section, i) => (
        <details key={i} open={isOpen(section, i)} className="group py-4">
          <summary className="flex cursor-pointer list-none items-baseline justify-between gap-3 font-display text-2xl leading-snug font-semibold text-slate-900">
            {section.title}
            <span aria-hidden className="shrink-0 text-slate-500 transition-transform group-open:rotate-90">
              ›
            </span>
          </summary>
          <div className="mt-2 max-w-prose space-y-3 font-doc text-lg leading-relaxed text-slate-800">
            {section.text.split("\n\n").map((paragraph, j) => (
              <p key={j}>{paragraph}</p>
            ))}
            {section.close && <p className="font-display text-xl text-son italic">{section.close}</p>}
          </div>
        </details>
      ))}
    </div>
  );
}

/**
 * The written reading of each system, one article per system.
 *
 * A topic question shows only what answers it; the rest of the reading waits
 * in one closed block, so a career question is not buried under twelve Tử Vi
 * palaces. A whole-life reading shows every section.
 */
export function ReadingSections({
  result,
  labels,
}: {
  result: ScenarioRunResponse;
  labels?: LabelRegistries;
}) {
  const topic = topicDimensions(result);

  return readingsOf(result).map((evidence) => {
    const timelines = timelinesOf(evidence).map((timeline) => <Timeline key={timeline.title} {...timeline} />);
    const split = topic && splitByTopic(result, evidence, topic);
    const timelinesAnswer = topic === null || topic.includes("TIMING");

    return (
      <article
        key={evidence.evidenceId}
        id={`luan-${evidence.engine}`}
        className="scroll-mt-20 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm lg:p-8"
      >
        <header className="mb-2">
          <p className="text-sm font-medium text-indigo-700">
            <EngineName id={evidence.engine} labels={labels} />
          </p>
          <h2 className="mt-1 text-3xl font-semibold text-slate-900">{String(evidence.fact.title ?? "")}</h2>
        </header>

        {split === null ? (
          <SectionList
            sections={sectionsOf(evidence)}
            isOpen={(section, i) => i === 0 || section.dimension !== "OTHER" || evidence.engine !== "ZIWEI"}
          />
        ) : split.answers.length > 0 ? (
          <SectionList sections={split.answers} isOpen={() => true} />
        ) : (
          <p className="py-4 text-slate-700">Môn này không có phần luận riêng cho chủ đề bạn hỏi.</p>
        )}
        {timelinesAnswer && timelines}

        {split !== null && (split.rest.length > 0 || (!timelinesAnswer && timelines.length > 0)) && (
          <details className="mt-2 rounded-lg bg-slate-50 px-4 py-3">
            <summary className="cursor-pointer text-sm font-medium text-slate-700">
              Phần khác, ngoài câu hỏi này
            </summary>
            <SectionList sections={split.rest} isOpen={() => false} />
            {!timelinesAnswer && timelines}
          </details>
        )}

        <p className="mt-4 border-t border-slate-100 pt-3 text-xs text-slate-500">
          {String(evidence.fact.basis ?? "")}
        </p>
      </article>
    );
  });
}
