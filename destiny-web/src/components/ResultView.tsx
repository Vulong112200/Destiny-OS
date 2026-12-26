import type { ReactNode } from "react";
import type { LabelRegistries, ScenarioRunResponse } from "@/lib/types";
import { buildBook } from "@/lib/book";
import { topicConflicts } from "@/lib/reading";
import { asSupportedScenario, SCENARIO_META } from "@/lib/scenarioMeta";
import { BookView } from "./book/BookView";
import { AstrologyChartCard } from "./AstrologyChartCard";
import { BaziChartCard } from "./BaziChartCard";
import { BatTrachCard } from "./BatTrachCard";
import { IChingChartCard } from "./IChingChartCard";
import { engineName } from "@/lib/labels";
import { EngineName, EngineNameList } from "./EngineName";
import { RawFactDetails } from "./RawFactDetails";
import { LabeledBadge } from "./LabeledBadge";
import { NumerologyResultCard } from "./NumerologyResultCard";
import { isSingleReading, ReadingSections } from "./ReadingSections";
import { ScenarioAnswer } from "./ScenarioAnswer";
import { TarotResultCard } from "./TarotResultCard";
import { ZiweiChartCard } from "./ZiweiChartCard";

/**
 * One calculation's full explainability record.
 *
 * <p>Order: the synthesis, the drawn Tarot cards, each system's own reading,
 * then the material behind them: comparison per area, charts and evidence. A
 * Tarot-only result shows its cards first, because they are what it is about.
 * A whole-life reading is bound into one book instead, cards included, and
 * everything after it becomes the appendix.
 *
 * <p>`labels` is optional so every existing caller keeps working; without it
 * the Bát Tự chart renders technical names rather than disappearing, which is
 * the right failure mode for a label table that could not be fetched.
 *
 * <p>`narrativeSlot` is a node rather than data so the caller can stream it in
 * behind its own `<Suspense>` boundary — the narrative can take up to
 * `MAX_ATTEMPTS × chain length × timeout` on the provider's model fallback
 * chain, and none of the hard data below should wait on that. See
 * `NarrativePanel`.
 */
/**
 * Tên tiếng Việt của một hệ, lấy từ bảng nhãn backend trả về.
 *
 * <p>Trước đây `involvedEngines` được render thẳng ra trang, nên người dùng cuối
 * đọc được `ICHING`, `WESTERN_ASTROLOGY` — đúng thứ `CLAUDE.md` §9 cấm. Lùi về
 * chính id khi chưa có nhãn là có chủ đích: mất nhãn thì trang phải suy giảm
 * thành tên kỹ thuật, không được biến thành khoảng trắng.
 */

/** The book for a whole-life reading; null for a topic question, an older result or a very small run. */
export function bookOf(result: ScenarioRunResponse) {
  return result.scenarioId === "LIFE_READING" ? buildBook(result.evidence) : null;
}

/** Tarot draws its cards at the top of the page, so a Tarot-only run has nothing to chart. */
export function hasChartData(result: ScenarioRunResponse): boolean {
  return result.evidence.some((e) => e.engine !== "TAROT");
}

export function ResultView({
  result,
  labels = {},
  narrativeSlot = null,
}: {
  result: ScenarioRunResponse;
  labels?: LabelRegistries;
  narrativeSlot?: ReactNode;
}) {
  const scenario = asSupportedScenario(result.scenarioId);
  const alone = isSingleReading(result);
  const conflicts = topicConflicts(result);
  const cardsFirst = !hasChartData(result);
  const book = bookOf(result);
  const cards = <TarotResultCard evidence={result.evidence} scenarioId={result.scenarioId} />;

  return (
    <div className="space-y-8">
      {book ? (
        <>
          <BookView parts={book} result={result} labels={labels} foreword={narrativeSlot} />
          <header id="phu-luc" className="phan-sach scroll-mt-20 pt-6 text-center">
            <h2 className="text-4xl font-semibold text-slate-900">Phụ lục</h2>
            <p className="mt-2 font-doc text-slate-700 italic">Lá số đầy đủ, chỗ các môn lệch nhau và căn cứ của từng lời luận.</p>
          </header>
        </>
      ) : (
        <>
          {cardsFirst && cards}
          {narrativeSlot}
          {!cardsFirst && cards}
          <ReadingSections result={result} labels={labels} />
        </>
      )}

      {result.enginesOutsideScenario?.length > 0 && (
        <p className="rounded-md bg-slate-100 px-4 py-3 text-sm text-slate-700">
          <EngineNameList ids={result.enginesOutsideScenario} labels={labels} /> không phải môn thường dùng cho{" "}
          <span className="font-medium">{scenario ? SCENARIO_META[scenario].labelVi : "chủ đề này"}</span>. Bạn đã
          chọn nên vẫn được luận, chỉ là kết luận chung dựa vào phần này ít hơn.
        </p>
      )}

      {!alone && <ScenarioAnswer result={result} scenario={scenario} labels={labels} />}

      {!alone && conflicts.length > 0 && (
        <section id="mau-thuan" className="scroll-mt-20">
          <h2 className="mb-3 text-lg font-semibold text-slate-900">
            {/*
              Không đặt cứng "giữa các phương pháp". Từ 2026-09-01 Kinh Dịch có
              thể tự mâu thuẫn với chính nó — một lời quẻ mang cả chữ tốt lẫn chữ
              xấu phát ra hai Signal đối cực, nên `involvedEngines` chỉ có MỘT
              phần tử. Nói với người đọc rằng hai hệ bất đồng trong khi thực tế
              là một lời quẻ tự nói cả tốt cả xấu là mô tả sai bằng chứng.
            */}
            {conflicts.every((c) => c.involvedEngines.length < 2)
              ? "Điểm cần lưu ý: bằng chứng không thống nhất"
              : "Điểm khác biệt giữa các phương pháp"}
          </h2>
          <div className="grid grid-cols-1 gap-3 xl:grid-cols-2">
            {conflicts.map((conflict, i) => (
              <div key={i} className="rounded-lg border border-rose-200 bg-rose-50 p-4">
                <div className="mb-1 flex flex-wrap items-center gap-2">
                  <LabeledBadge value={conflict.type} />
                  {conflict.dimension && <LabeledBadge value={conflict.dimension} />}
                </div>
                <p className="text-sm text-slate-700">{conflict.description}</p>
                <p className="mt-1 text-xs text-slate-500">
                  {conflict.involvedEngines.length === 1
                    ? `Trong cùng một hệ: ${engineName(conflict.involvedEngines[0], labels)}`
                    : `Liên quan: ${conflict.involvedEngines
                        .map((id) => engineName(id, labels))
                        .join(", ")}`}
                </p>
              </div>
            ))}
          </div>
        </section>
      )}

      {/*
        Hard data, shown independently of any AI narrative (CLAUDE.md §9).
        Each card renders nothing when its engine did not take part, so this
        costs an absent section rather than an empty one. Laid out as a grid
        because these are reference panels a user compares against each other
        - stacking them was most of the scrolling this page used to demand.
      */}
      {hasChartData(result) && (
        <section id="du-lieu" className="scroll-mt-20 space-y-4">
          <h2 className="text-lg font-semibold text-slate-900">Dữ liệu tính toán</h2>
          {/* Bát Tự is a wide four-pillar table; it gets its own full-width row. */}
          <BaziChartCard evidence={result.evidence} labels={labels} />
          <ZiweiChartCard evidence={result.evidence.filter((e) => e.engine === "ZIWEI")} />
          <div className="grid grid-cols-1 gap-4 xl:grid-cols-2">
            <NumerologyResultCard evidence={result.evidence} labels={labels} />
            <BatTrachCard evidence={result.evidence} labels={labels} />
            <AstrologyChartCard evidence={result.evidence} labels={labels} />
            <IChingChartCard evidence={result.evidence} labels={labels} />
          </div>
        </section>
      )}

      <section id="bang-chung" className="scroll-mt-20 space-y-3 print:hidden">
        <h2 className="text-lg font-semibold text-slate-900">Vì sao có kết quả này?</h2>
        <details className="rounded-lg border border-slate-200 bg-white p-4">
          <summary className="cursor-pointer text-sm font-semibold text-slate-900">
            Toàn bộ bằng chứng ({result.evidence.filter((ev) => !ev.ruleId.endsWith("_READING")).length})
          </summary>
          <div className="mt-4 grid grid-cols-1 gap-3 xl:grid-cols-2">
            {result.evidence.filter((ev) => !ev.ruleId.endsWith("_READING")).map((ev) => (
              <div key={ev.evidenceId} className="rounded-md bg-slate-50 p-3 text-sm">
                <div className="mb-1 flex flex-wrap items-center gap-2 text-xs text-slate-500">
                  <EngineName
                    id={ev.engine}
                    labels={labels}
                    className="font-medium text-slate-700"
                  />
                  {ev.school && <span>· {ev.school}</span>}
                  {ev.dimension && <LabeledBadge value={ev.dimension} />}
                  {/*
                    `ruleId` là định danh kỹ thuật của một luật tính toán
                    (~40 mã, không có bảng nhãn tiếng Việt và cũng không nên
                    có: chúng là thứ để đối chiếu với mã nguồn, không phải để
                    đọc). Ghi rõ nó là mã kỹ thuật, thay vì in trần ra như thể
                    một từ tiếng Việt vừa bị quên dịch.
                  */}
                  <span className="text-slate-500">
                    · mã kỹ thuật{" "}
                    <code className="font-mono">{ev.ruleId}</code> (phiên bản {ev.ruleVersion})
                  </span>
                </div>
                <RawFactDetails fact={ev.fact} labels={labels} />
                {ev.source && <p className="mt-1 text-xs text-slate-500">Nguồn: {ev.source}</p>}
              </div>
            ))}
          </div>
        </details>

        {result.signals.length > 0 && (
          <details className="rounded-lg border border-slate-200 bg-white p-4">
            <summary className="cursor-pointer text-sm font-semibold text-slate-900">
              Toàn bộ tín hiệu ({result.signals.length})
            </summary>
            <div className="mt-4 grid gap-2 sm:grid-cols-2 xl:grid-cols-3">
              {result.signals.map((sig) => (
                <div key={sig.signalId} className="rounded-md bg-slate-50 p-3 text-xs">
                  <div className="flex flex-wrap items-center gap-1.5">
                    <EngineName
                      id={sig.engine}
                      labels={labels}
                      className="font-medium text-slate-700"
                    />
                    <LabeledBadge value={sig.dimension} />
                    <LabeledBadge value={sig.polarity} />
                    <LabeledBadge value={sig.strength} />
                    {sig.critical && (
                      <span className="rounded-full bg-rose-600 px-2 py-0.5 font-medium text-white">
                        Quan trọng
                      </span>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </details>
        )}
      </section>
    </div>
  );
}
