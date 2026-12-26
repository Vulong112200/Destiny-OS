"use client";

import Link from "next/link";
import type { SupportedScenarioType } from "@/lib/types";
import { SCENARIO_META, SCENARIO_ORDER } from "@/lib/scenarioMeta";

/** A selectable card wrapping a visually hidden radio or checkbox; the ring is its keyboard focus. */
export function choiceCard(selected: boolean) {
  return `relative block cursor-pointer rounded-xl border p-4 text-slate-900 transition-colors has-focus-visible:ring-2 has-focus-visible:ring-slate-900 has-focus-visible:ring-offset-2 ${
    selected ? "border-son bg-son-nhat" : "border-slate-200 bg-white hover:border-slate-400"
  }`;
}

/**
 * Topic, focus and question. Focus and question change no calculation: they
 * tell the written synthesis what the user actually wants answered.
 */
export function ScenarioPicker({
  scenarioType,
  onScenarioChange,
  focusId,
  onFocusChange,
  question,
  onQuestionChange,
}: {
  scenarioType: SupportedScenarioType;
  onScenarioChange: (value: SupportedScenarioType) => void;
  focusId: string;
  onFocusChange: (value: string) => void;
  question: string;
  onQuestionChange: (value: string) => void;
}) {
  const meta = SCENARIO_META[scenarioType];
  const activeFocus = meta.focuses.find((f) => f.id === focusId) ?? null;

  function selectScenario(next: SupportedScenarioType) {
    onScenarioChange(next);
    // A focus belongs to its scenario; carrying "Đổi việc" into "Tài chính"
    // would leave a label that no longer means anything.
    onFocusChange("");
  }

  function selectFocus(id: string) {
    const next = focusId === id ? "" : id;
    onFocusChange(next);
    // Only ever *offer* the hint - never overwrite something the user typed.
    if (next !== "" && question.trim() === "") {
      const hint = meta.focuses.find((f) => f.id === next)?.questionHint;
      if (hint) onQuestionChange(hint);
    }
  }

  return (
    <div className="space-y-6">
      <fieldset>
        <legend className="mb-4 font-display text-2xl font-semibold text-slate-900">
          2. Bạn muốn xem chuyện gì?
        </legend>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {SCENARIO_ORDER.map((type) => {
            const item = SCENARIO_META[type];
            const selected = scenarioType === type;
            return (
              <label
                key={type}
                className={choiceCard(selected)}
              >
                <input
                  type="radio"
                  name="scenarioType"
                  value={type}
                  checked={selected}
                  onChange={() => selectScenario(type)}
                  className="sr-only"
                />
                <span className="block font-medium">{item.labelVi}</span>
                <span className="mt-1 block text-sm text-slate-600">
                  {item.blurb}
                </span>
              </label>
            );
          })}
        </div>
        <p className="mt-3 text-xs text-slate-500">
          Chưa có câu hỏi cụ thể thì chọn Luận giải tổng quan. Muốn xem hợp tuổi, hợp mệnh thì sang{" "}
          <Link href="/tuong-hop" className="underline underline-offset-4">
            Xem hai người
          </Link>
          .
        </p>
      </fieldset>

      <fieldset>
        <legend className="mb-1 font-display text-2xl font-semibold text-slate-900">
          Cụ thể hơn một chút
        </legend>
        <p className="mb-3 text-xs text-slate-500">
          Câu hỏi không đổi lá số hay lá bài, chỉ giúp lời luận nói đúng chuyện của bạn.
        </p>

        {meta.focuses.length > 0 && (
        <div className="mb-4 flex flex-wrap gap-2">
          {meta.focuses.map((focus) => {
            const selected = focusId === focus.id;
            return (
              <button
                key={focus.id}
                type="button"
                onClick={() => selectFocus(focus.id)}
                aria-pressed={selected}
                className={`rounded-full border px-4 py-1.5 text-sm transition-colors ${
                  selected
                    ? "border-son bg-son-nhat text-slate-900"
                    : "border-slate-300 bg-white text-slate-700 hover:border-slate-500"
                }`}
              >
                {focus.label}
              </button>
            );
          })}
        </div>
        )}

        <label className="block">
          <span className="mb-1 block text-sm text-slate-600">
            Câu hỏi của bạn{" "}
            <span className="text-slate-500">(không bắt buộc, nhưng nên có)</span>
          </span>
          <textarea
            value={question}
            onChange={(e) => onQuestionChange(e.target.value)}
            rows={3}
            maxLength={500}
            placeholder={
              activeFocus?.questionHint ?? "Ví dụ: Tôi có nên nhận lời mời công việc này không?"
            }
            className="w-full rounded-md border border-slate-300 px-3 py-2 text-slate-900"
          />
          <span className="mt-1 flex justify-between text-xs text-slate-500">
            <span>
              Câu hỏi được lưu cùng kết quả để bạn mở lại.
            </span>
            <span className="shrink-0 tabular-nums">{question.length}/500</span>
          </span>
        </label>
      </fieldset>
    </div>
  );
}
