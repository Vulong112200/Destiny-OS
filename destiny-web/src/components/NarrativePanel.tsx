import { getOrGenerateNarrative, isFallbackNarrative } from "@/lib/api";
import { LabeledBadge } from "./LabeledBadge";
import { NarrativeRegenerateButton } from "./NarrativeRegenerateButton";

/**
 * The AI/fallback narrative, fetched independently of the rest of the page.
 *
 * <p>This is its own async component so it can be streamed in behind a
 * `<Suspense>` boundary instead of being awaited alongside the calculation.
 * The reason is a measured one: the OpenRouter provider walks a model
 * fallback chain, and its worst case is `MAX_ATTEMPTS × chain length ×
 * timeout-ms` — 100s with the shipped two-model chain at a 25s timeout. The
 * result page used to `Promise.all` this with the calculation itself, so a
 * slow or exhausted free model held back the hard data too.
 *
 * <p>That inversion was also backwards on principle. The narrative is
 * commentary on the hard data and never a replacement for it (CLAUDE.md §9);
 * it is the one part of this page that may legitimately arrive late, be
 * degraded, or be a deterministic fallback. Making everything else wait for
 * it gave the least authoritative section the most scheduling power.
 *
 * <p>Lý do dùng bản soạn sẵn hiện thành chữ ở mục "Tổng luận này dựa vào đâu",
 * để phân biệt được "AI đang tắt" với "model bị giới hạn" mà không phải mở log.
 */
export async function NarrativePanel({ calculationId, title = "Tổng luận" }: { calculationId: string; title?: string }) {
  const narrative = await getOrGenerateNarrative(calculationId);

  if (!narrative) {
    return (
      <section
        id="dien-giai"
        className="scroll-mt-20 rounded-2xl border border-slate-200 bg-white p-6 lg:p-8 text-sm text-slate-600"
      >
        <h2 className="mb-1 text-2xl font-semibold text-slate-900">{title}</h2>
        <p>
          Chưa viết được tổng luận cho lần này. Lời luận của từng môn bên dưới vẫn đầy đủ.
        </p>
        <div className="mt-3">
          <NarrativeRegenerateButton calculationId={calculationId} />
        </div>
      </section>
    );
  }

  const laFallback = isFallbackNarrative(narrative);
  const paragraphs = narrative.summary.split(/\n{2,}/);
  const { gist, action } = shortVersion(paragraphs);

  return (
    <section
      id="dien-giai"
      className="scroll-mt-20 rounded-2xl border border-indigo-200 bg-indigo-50 p-6 lg:p-8 shadow-sm"
    >
      <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
        <h2 className="text-3xl font-semibold text-slate-900">{title}</h2>
        <span className="text-xs text-slate-600">
          Nguồn diễn giải: <LabeledBadge value={narrative.source} />
          {narrative.model && <span className="ml-1">· {narrative.model}</span>}
        </span>
      </div>

      <ul className="max-w-prose list-outside list-disc space-y-2 pl-5 font-doc text-lg leading-relaxed text-slate-900">
        {gist.map((sentence, i) => (
          <li key={i}>{sentence}</li>
        ))}
      </ul>
      {action && (
        <p className="mt-4 max-w-prose rounded-lg border-l-4 border-son bg-white px-4 py-3 leading-relaxed text-slate-900">
          {action}
        </p>
      )}

      {paragraphs.length > 1 && (
        <details className="mt-4">
          <summary className="cursor-pointer font-medium text-indigo-700">Đọc cả bài tổng luận</summary>
          <div className="mt-3 max-w-prose space-y-3 font-doc text-lg leading-relaxed text-slate-800">
            {paragraphs.slice(0, -1).map((paragraph, i) => (
              <p key={i}>{paragraph}</p>
            ))}
          </div>
        </details>
      )}

      <div className="mt-5">
        <NarrativeList title="Để bạn tự hỏi" items={narrative.reflectionQuestions} />
      </div>

      <details className="mt-4 text-sm">
        <summary className="cursor-pointer font-medium text-indigo-700">Tổng luận này dựa vào đâu</summary>
        <div className="mt-3 grid gap-4 md:grid-cols-2">
          <NarrativeList title="Tín hiệu chính" items={narrative.keySignals} />
          <NarrativeList title="Chỗ các môn lệch nhau" items={narrative.conflicts} />
          <NarrativeList title="Lưu ý" items={narrative.cautions} />
        </div>
        {laFallback && (
          <div className="mt-3 flex flex-wrap items-center gap-x-3 gap-y-2 text-xs text-slate-600">
            <span>
              Bản này do hệ thống ghép từ lời luận soạn sẵn, không phải AI viết. Lý do:{" "}
              {narrative.fallbackReason.labelVi}.
            </span>
            <NarrativeRegenerateButton calculationId={calculationId} />
          </div>
        )}
      </details>
    </section>
  );
}

/**
 * Three sentences and one action out of the full text. Both writers, the model
 * and the built-in one, open with the answer, give each area its own paragraph
 * and close with what to do.
 */
function shortVersion(paragraphs: string[]): { gist: string[]; action: string | null } {
  const sentences = (text: string) => text.split(/(?<=[.!?])\s+/);
  const last = paragraphs.length > 1 ? paragraphs[paragraphs.length - 1] : null;
  const [opening, ...areas] = last ? paragraphs.slice(0, -1) : paragraphs;
  // The built-in text repeats the question before it answers.
  const first = sentences(opening);
  const answer = first.slice(Math.max(0, first.findIndex((s) => s.startsWith("Nhìn chung"))));
  const gist = [answer[0], ...areas.map((a) => sentences(a)[0]).slice(0, 2), ...answer.slice(1)].slice(0, 3);
  return { gist, action: last };
}

/** Placeholder shown while the narrative is still being generated. */
export function NarrativePanelSkeleton({ title = "Tổng luận" }: { title?: string }) {
  return (
    <section
      id="dien-giai"
      className="scroll-mt-20 rounded-2xl border border-indigo-200 bg-indigo-50 p-6 lg:p-8"
      aria-busy="true"
    >
      <h2 className="text-3xl font-semibold text-slate-900">{title}</h2>
      <p className="mt-2 text-sm text-indigo-600">
        Đang viết tổng luận. Lời luận của từng môn bên dưới đã sẵn sàng, bạn cứ đọc trước.
      </p>
      <div className="mt-4 space-y-2">
        <div className="h-3 w-full animate-pulse rounded bg-indigo-100" />
        <div className="h-3 w-11/12 animate-pulse rounded bg-indigo-100" />
        <div className="h-3 w-4/6 animate-pulse rounded bg-indigo-100" />
      </div>
    </section>
  );
}

function NarrativeList({ title, items }: { title: string; items: string[] }) {
  if (items.length === 0) return null;
  return (
    <div>
      <h3 className="text-xs font-semibold uppercase tracking-wide text-indigo-700">{title}</h3>
      <ul className="mt-1 list-inside list-disc space-y-1 text-sm text-slate-700">
        {items.map((item, i) => (
          <li key={i}>{item}</li>
        ))}
      </ul>
    </div>
  );
}
