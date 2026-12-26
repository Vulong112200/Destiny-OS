import type { EvidenceDto, LabelRegistries, NumerologyNumberFact } from "@/lib/types";
import { BangTen } from "./charts/BangTen";
import { LabeledBadge } from "./LabeledBadge";

/**
 * Renders the five Pythagorean numbers `NumerologyEngine` computes, plus the
 * already-authored Vietnamese interpretation for each
 * (`NumerologyNumberMeanings.java`) that `NumerologyEngine.buildEvidence` now
 * exposes in `evidence.fact.meaning`.
 *
 * Mirrors `TarotResultCard`'s contract for the same underlying situation
 * (hand-authored static text, not AI-generated, not computed at runtime):
 * hard data (the number) shown before the reading, a visually distinct
 * "Giải thích" panel, and a source-citation line at the end. Renders nothing
 * when Numerology did not take part in this run, matching every other engine
 * card in `ResultView`.
 */

const NUMBER_ORDER = [
  "NUMEROLOGY_LIFE_PATH",
  "NUMEROLOGY_EXPRESSION",
  "NUMEROLOGY_SOUL_URGE",
  "NUMEROLOGY_PERSONALITY",
  "NUMEROLOGY_BIRTHDAY",
] as const;

/**
 * Vietnamese names for each number type. A name TRANSLATION (standard
 * vocabulary already converged in Vietnamese numerology writing), not
 * interpretive content — the same distinction `tarotCards.ts` draws for card
 * names versus `TarotCardMeaning` text. The interpretation itself always
 * comes from `evidence.fact.meaning`, never authored here.
 */
const NUMBER_LABELS_VI: Record<string, string> = {
  NUMEROLOGY_LIFE_PATH: "Số Chủ Đạo",
  NUMEROLOGY_EXPRESSION: "Số Sứ Mệnh",
  NUMEROLOGY_SOUL_URGE: "Số Linh Hồn",
  NUMEROLOGY_PERSONALITY: "Số Nhân Cách",
  NUMEROLOGY_BIRTHDAY: "Số Ngày Sinh",
};

function label(labels: LabelRegistries, type: string, key: unknown): string {
  if (typeof key !== "string") return "—";
  return labels[type]?.[key] ?? key;
}

export function NumerologyResultCard({
  evidence,
  labels,
}: {
  evidence: EvidenceDto[];
  labels: LabelRegistries;
}) {
  const numbers = NUMBER_ORDER.map((ruleId) => ({
    ruleId,
    ev: evidence.find((e) => e.engine === "NUMEROLOGY_PYTHAGOREAN" && e.ruleId === ruleId),
  })).filter((n): n is { ruleId: (typeof NUMBER_ORDER)[number]; ev: EvidenceDto } => n.ev !== undefined);

  const hasReading = evidence.some((e) => e.ruleId === "NUMEROLOGY_PYTHAGOREAN_READING");

  if (numbers.length === 0) {
    return null;
  }
  const name = numbers.map(({ ev }) => ev.fact.normalizedName).find((n) => typeof n === "string") as string | undefined;

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <div>
        <h2 className="text-lg font-semibold text-slate-900">Thần số học (Pythagoras)</h2>
        <p className="mt-1 text-xs text-slate-500">
          Các con số tính từ tên và ngày sinh.
        </p>
      </div>

      {name && (
        <div className="mt-5">
          <BangTen name={name} />
        </div>
      )}

      <div className="mt-6 space-y-5">
        {numbers.map(({ ruleId, ev }) => {
          const fact = ev.fact as unknown as NumerologyNumberFact;
          const meaning = fact.meaning;
          const polarity = meaning
            ? { technical: meaning.polarity, labelVi: label(labels, "Polarity", meaning.polarity) }
            : null;

          return (
            <div key={ev.evidenceId} className="border-t border-slate-100 pt-4 first:border-t-0 first:pt-0">
              <div className="flex flex-wrap items-baseline justify-between gap-2">
                <h3 className="text-sm font-semibold text-slate-900">{NUMBER_LABELS_VI[ruleId]}</h3>
                <div className="flex items-center gap-2">
                  {fact.isMasterNumber && (
                    <span
                      title="Số Bậc Thầy — không rút gọn về 1 chữ số"
                      className="rounded-full bg-amber-100 px-2 py-0.5 text-xs font-medium text-amber-800"
                    >
                      Số Bậc Thầy
                    </span>
                  )}
                  <span className="text-2xl font-bold text-slate-900">{fact.value}</span>
                </div>
              </div>

              {fact.normalizedName && (
                <p className="mt-0.5 text-xs text-slate-500">
                  Tính từ tên đã chuẩn hoá: {fact.normalizedName}
                </p>
              )}

              {meaning && (
                <div className="mt-2 rounded-lg border border-slate-200 bg-slate-50 p-3">
                  <div className="mb-1.5 flex flex-wrap items-center justify-between gap-2">
                    <h4 className="text-xs font-semibold uppercase tracking-wide text-slate-600">
                      Từ khóa và tính chất
                    </h4>
                    {polarity && <LabeledBadge value={polarity} />}
                  </div>
                  {!hasReading && <p className="text-sm text-slate-800">{meaning.text}</p>}
                  {meaning.keywords.length > 0 && (
                    <p className="mt-2 text-xs text-slate-600">
                      Từ khoá: {meaning.keywords.join(" · ")}
                    </p>
                  )}
                </div>
              )}
            </div>
          );
        })}
      </div>

      {/*
        Tên tiếng Anh được nêu một lần ở đây thay vì gắn vào từng nhãn.
        Trước đây mỗi nhãn mang theo phần tiếng Anh trong ngoặc — "Số Chủ Đạo
        (Life Path)" — nên năm dòng đầu của thẻ này đọc như một bảng song ngữ
        chứ không phải một trang tiếng Việt. Vẫn giữ lại vì chúng là thứ người
        đọc cần khi đối chiếu với tài liệu nước ngoài, chỉ là không đặt ở chỗ
        chen ngang.
      */}
      <p className="mt-4 text-xs text-slate-500">
        Tên tiếng Anh để đối chiếu tài liệu nước ngoài: Life Path, Expression, Soul Urge,
        Personality, Birthday; Số Bậc Thầy là Master Number.
      </p>

      <p className="mt-3 border-t border-slate-100 pt-3 text-xs text-slate-500">
        Theo Thần số học Pythagoras.
      </p>
    </section>
  );
}
