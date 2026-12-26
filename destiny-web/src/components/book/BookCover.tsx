import Link from "next/link";
import type { ReactNode } from "react";
import type { ScenarioRunResponse } from "@/lib/types";
import { ChanDung, figureFor } from "../icons/ChanDung";
import { PrintButton } from "../PrintButton";
import { ViewerName } from "./ViewerName";

/** The bound cover on its own: gold on leather. Also stands on the home page. */
export function CoverPlate({
  figure,
  name,
  epithet,
  system = "DESTINY OS",
}: {
  figure: ReactNode;
  name: ReactNode;
  epithet: string;
  /** Printed at the head of the cover: the system a volume belongs to. */
  system?: string;
}) {
  return (
    <div className="mx-auto w-full max-w-88 bg-da bg-[radial-gradient(circle_at_30%_18%,#5a4330,#33261b_62%,#241a12)] p-4 text-kimnhu shadow-[0_24px_50px_-18px_#2a1c0e,inset_10px_0_14px_-10px_#000] print:shadow-none print:[print-color-adjust:exact]">
      <div className="border border-kimnhu/70 p-1.5">
        <div className="flex aspect-[3/4] flex-col items-center justify-between border border-kimnhu/40 px-5 py-8 text-center">
          <p className={system === "DESTINY OS" ? "font-sans text-xs tracking-[0.2em]" : "font-display text-3xl font-semibold"}>{system}</p>
          <div className="space-y-6">
            <div className="mx-auto w-28 sm:w-32">{figure}</div>
            <div>
              <p className="font-display text-xl italic">Cuốn sách của</p>
              <p className="mt-1 font-display text-4xl leading-tight font-semibold text-balance break-words">{name}</p>
            </div>
          </div>
          <p className="font-display text-lg italic">{epithet}</p>
        </div>
      </div>
    </div>
  );
}

/** Opens the book: the cover, and beside it whose life this is according to each system. */
export function BookCover({ result, sample }: { result: ScenarioRunResponse; sample?: string }) {
  const factOf = (rule: string) => result.evidence.find((e) => e.ruleId === rule)?.fact;
  const cells = factOf("ZIWEI_CHART")?.cells as { palace: string; majors: { name: string }[] }[] | undefined;
  const menh = cells?.find((c) => c.palace === "Mệnh");
  const figure = figureFor(menh && (menh.majors[0]?.name ?? ""), factOf("BAZI_PILLAR_DAY")?.stem as string | undefined);
  const titles = ["ZIWEI", "BAZI", "NUMEROLOGY_PYTHAGOREAN"]
    .map((engine) => factOf(`${engine}_READING`)?.title)
    .filter((t) => typeof t === "string");
  const question = result.context?.question;

  return (
    <section className="bia-sach grid items-center gap-8 py-4 md:grid-cols-[22rem_minmax(0,1fr)] lg:gap-14 lg:py-8">
      <CoverPlate
        figure={figure && <ChanDung figure={figure} />}
        name={sample ?? <ViewerName calculationId={result.calculationId} fallback="Bạn" />}
        epithet={figure?.epithet ?? "Một đời người"}
      />
      <div>
        <h1 className="font-display text-4xl leading-tight font-semibold text-balance text-slate-900 lg:text-6xl">
          {sample ? "Một cuốn sách mẫu, đọc từ đầu tới cuối" : "Cuốn sách về cuộc đời bạn"}
        </h1>
        {figure && (
          <p className="mt-4 font-doc text-xl leading-relaxed text-slate-700">
            {figure.name}, {figure.epithet.charAt(0).toLowerCase() + figure.epithet.slice(1)}. {figure.line}
          </p>
        )}
        <ul className="mt-6 space-y-1.5 border-l-2 border-indigo-500 pl-4 font-display text-xl text-slate-900">
          {titles.map((title) => (
            <li key={title}>{title}</li>
          ))}
        </ul>
        {question && <p className="mt-6 font-doc text-lg text-slate-700 italic">Bạn hỏi: “{question}”</p>}
        {sample ? (
          <p className="mt-6 max-w-prose leading-relaxed text-slate-700">
            Nguyễn Văn A là người không có thật, sinh 9:30 ngày 20/5/1990 theo một ngày sinh bịa. Lá số và lời luận thì
            chạy bằng đúng bộ tính bạn sẽ dùng.
          </p>
        ) : null}
        <div className="mt-7 flex flex-wrap items-center gap-x-6 gap-y-3 print:hidden">
          <Link
            href="/trung-tam-quyet-dinh"
            className={
              sample
                ? "bg-son px-6 py-3.5 font-semibold text-white hover:bg-son-dam"
                : "font-medium text-slate-700 underline underline-offset-4 hover:text-slate-900"
            }
          >
            {sample ? "Xem cuốn của bạn" : "Hỏi một câu khác"}
          </Link>
          <PrintButton />
        </div>
      </div>
    </section>
  );
}
