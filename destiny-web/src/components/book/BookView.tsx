import { Fragment, type ReactNode } from "react";
import type { LabelRegistries, ScenarioRunResponse } from "@/lib/types";
import { closingLines, splitOpening, type BookPart, type BookSection, type Chapter } from "@/lib/book";
import { DuongVan } from "../charts/DuongVan";
import { MiniLaSo } from "../charts/MiniLaSo";
import { NguHanhWheel } from "../charts/NguHanhWheel";
import { EngineName } from "../EngineName";
import { TarotResultCard } from "../TarotResultCard";
import { Timeline } from "../Timeline";

/** The whole life as one book: contents, foreword, five parts. */
export function BookView({
  parts,
  result,
  labels,
  foreword,
}: {
  parts: BookPart[];
  result: ScenarioRunResponse;
  labels: LabelRegistries;
  foreword: ReactNode;
}) {
  return (
    <div className="space-y-10">
      <Contents parts={parts} />
      {foreword}
      {parts.map((part) => (
        <section
          key={part.id}
          id={part.id}
          className="phan-sach scroll-mt-20 border border-slate-300 bg-white px-5 py-10 shadow-sm sm:px-10 lg:px-16 lg:py-16 print:border-0 print:p-0 print:shadow-none"
        >
          <header className="text-center">
            <p className="font-display text-2xl text-son">Phần {part.numeral}</p>
            <h2 className="mt-1 text-5xl leading-tight font-semibold text-slate-900 lg:text-6xl">{part.title}</h2>
            <p className="mx-auto mt-3 max-w-md font-doc text-lg text-slate-700 italic">{part.blurb}</p>
            <Rule />
          </header>
          <div className="mx-auto max-w-[44rem]">
            {part.chapters.map((chapter, i) => (
              <Fragment key={chapter.topic}>
                {i > 0 && <Rule />}
                <ChapterView chapter={chapter} opensPart={i === 0} parts={parts} result={result} labels={labels} />
              </Fragment>
            ))}
          </div>
        </section>
      ))}
    </div>
  );
}

function Contents({ parts }: { parts: BookPart[] }) {
  return (
    <nav
      aria-label="Mục lục"
      className="muc-luc border border-slate-300 bg-white px-5 py-8 shadow-sm sm:px-10 lg:px-16 print:border-0 print:shadow-none"
    >
      <h2 className="text-center text-4xl font-semibold text-slate-900">Mục lục</h2>
      <div className="mt-6 gap-x-12 sm:columns-2">
        {parts.map((part) => (
          <div key={part.id} className="mb-6 break-inside-avoid print:mb-3">
            <a href={`#${part.id}`} className="font-display text-2xl font-semibold text-son underline-offset-4 hover:underline">
              {part.numeral}. {part.title}
            </a>
            <ol className="mt-1">
              {part.chapters.map((c) => (
                <li key={c.topic}>
                  <a
                    href={`#muc-${c.number}`}
                    className="flex gap-3 py-1.5 font-doc text-slate-700 print:py-0 print:text-sm underline-offset-4 hover:text-slate-900 hover:underline"
                  >
                    <span className="w-6 shrink-0 text-right text-slate-500">{c.number}</span>
                    {c.title}
                  </a>
                </li>
              ))}
            </ol>
          </div>
        ))}
      </div>
    </nav>
  );
}

function ChapterView({
  chapter,
  opensPart,
  parts,
  result,
  labels,
}: {
  chapter: Chapter;
  opensPart: boolean;
  parts: BookPart[];
  result: ScenarioRunResponse;
  labels: LabelRegistries;
}) {
  const closes = chapter.sections.flatMap((s) => (s.close ? [s.close] : []));
  return (
    <article id={`muc-${chapter.number}`} className="flow-root scroll-mt-20 py-2">
      <p className="text-center font-display text-2xl text-indigo-700">{chapter.number}</p>
      <h3 className="mb-6 text-center font-display text-3xl leading-tight font-semibold text-balance text-slate-900 lg:text-4xl">
        {chapter.title}
      </h3>
      {chapter.palace && <MiniLaSo evidence={result.evidence} palace={chapter.palace} />}
      {chapter.note && <Prose text={chapter.note} />}
      {chapter.topic === "LA_BAI" && (
        <div className="mb-6">
          <TarotResultCard evidence={result.evidence} scenarioId={result.scenarioId} />
        </div>
      )}
      {chapter.sections.map((section, i) => (
        <SectionView key={i} section={section} first={i === 0} dropCap={opensPart && i === 0} labels={labels} />
      ))}
      {chapter.topic === "CAN_GI" && <Elements result={result} labels={labels} />}
      {chapter.topic === "CAM_TAY" && <KeepPage parts={parts} />}
      {chapter.timelines.map((timeline) => (
        <Fragment key={timeline.title}>
          {["DUONG_VAN", "THANG"].includes(chapter.topic) && (
            <DuongVan title={timeline.title} periods={timeline.periods} />
          )}
          {chapter.topic !== "DUONG_VAN" && <Timeline {...timeline} title={chapter.topic === "THANG" ? "Đọc từng tháng" : timeline.title} />}
        </Fragment>
      ))}
      {closes.map((line) => (
        <p
          key={line}
          className="cau-chot mx-auto mt-7 max-w-xl border-y border-indigo-300 py-4 text-center font-display text-2xl leading-snug text-balance text-son italic"
        >
          {line}
        </p>
      ))}
    </article>
  );
}

function SectionView({
  section,
  first,
  dropCap,
  labels,
}: {
  section: BookSection;
  first: boolean;
  dropCap: boolean;
  labels: LabelRegistries;
}) {
  const { opening, rest } = splitOpening(section.text);
  return (
    <section className={first ? "" : "mt-7"}>
      <h4 className="font-sans text-sm leading-relaxed text-slate-600">
        <span className="font-semibold text-indigo-700">
          <EngineName id={section.engine} labels={labels} />
        </span>
        <span aria-hidden> · </span>
        {section.title}
      </h4>
      {opening && (
        <p className="mt-1.5 font-display text-2xl leading-snug font-medium text-slate-900 italic">{opening}</p>
      )}
      <Prose text={rest} dropCap={dropCap && rest.length > 200} />
    </section>
  );
}

function Prose({ text, dropCap = false }: { text: string; dropCap?: boolean }) {
  const seen = new Set<string>();
  if (text === "") return null;
  return (
    <div className="mt-3 space-y-4 font-doc text-lg leading-[1.75] text-slate-800">
      {text.split("\n\n").map((paragraph, i) => (
        <p
          key={i}
          className={
            i === 0 && dropCap
              ? "first-letter:float-left first-letter:mt-1.5 first-letter:mr-1.5 first-letter:font-display first-letter:text-[3.6rem] first-letter:leading-[0.8] first-letter:font-semibold first-letter:text-son"
              : undefined
          }
        >
          {withStars(paragraph, seen)}
        </p>
      ))}
    </div>
  );
}

const STARS =
  /(Tử Vi|Liêm Trinh|Thiên Đồng|Vũ Khúc|Thái Dương|Thiên Cơ|Thiên Phủ|Thái Âm|Tham Lang|Cự Môn|Thiên Tướng|Thiên Lương|Thất Sát|Phá Quân|Hóa Lộc|Hóa Quyền|Hóa Khoa|Hóa Kỵ|Tả Phù|Hữu Bật|Văn Xương|Văn Khúc|Thiên Khôi|Thiên Việt|Lộc Tồn|Kình Dương|Đà La|Hỏa Tinh|Linh Tinh|Địa Không|Địa Kiếp|Tỷ Kiên|Kiếp Tài|Thực Thần|Thương Quan|Chính Tài|Thiên Tài|Chính Quan|Chính Ấn|Thiên Ấn)/;

/** Sets each star in bold the first time a section names it. */
function withStars(paragraph: string, seen: Set<string>): ReactNode[] {
  return paragraph.split(STARS).map((piece, i) => {
    if (i % 2 === 0 || seen.has(piece)) return piece;
    seen.add(piece);
    return (
      <strong key={i} className="font-semibold text-slate-900">
        {piece}
      </strong>
    );
  });
}

/** Three wheels, never one: the three layers are counted apart and must not be added up. */
function Elements({ result, labels }: { result: ScenarioRunResponse; labels: LabelRegistries }) {
  const tally = result.evidence.find((e) => e.ruleId === "BAZI_ELEMENT_TALLY")?.fact as
    | Record<string, Record<string, unknown>>
    | undefined;
  if (!tally) return null;
  return (
    <div className="mt-6 break-inside-avoid">
      <div className="flex flex-wrap justify-center gap-2">
        <NguHanhWheel title="Theo Thiên Can" counts={tally.stems} labels={labels} />
        <NguHanhWheel title="Theo Địa Chi" counts={tally.branches} labels={labels} />
        <NguHanhWheel title="Theo Tàng Can" counts={tally.hiddenStems} labels={labels} />
      </div>
      <p className="text-center text-xs text-slate-600">
        Số lần mỗi hành xuất hiện trong lá số, đếm riêng theo ba lớp. Vòng nét đứt là hành vắng mặt.
      </p>
    </div>
  );
}

function KeepPage({ parts }: { parts: BookPart[] }) {
  return (
    <dl className="mt-5 grid gap-x-10 gap-y-4 border border-indigo-300 bg-indigo-50 p-5 sm:grid-cols-2 sm:p-7">
      {closingLines(parts).map(({ chapter, line }) => (
        <div key={line} className="break-inside-avoid">
          <dt className="font-sans text-xs font-medium text-indigo-700">{chapter}</dt>
          <dd className="mt-0.5 font-display text-xl leading-snug text-slate-900">{line}</dd>
        </div>
      ))}
    </dl>
  );
}

/** A thin line with a diamond at its middle. */
function Rule() {
  return (
    <div aria-hidden className="mx-auto my-9 flex w-48 items-center gap-3 text-indigo-500">
      <span className="h-px flex-1 bg-current" />
      <span className="h-2 w-2 rotate-45 border border-current" />
      <span className="h-px flex-1 bg-current" />
    </div>
  );
}
