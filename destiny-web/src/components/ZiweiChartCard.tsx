"use client";

import { useState } from "react";
import { facingOf, PLACE } from "@/lib/laSo";
import type { EvidenceDto } from "@/lib/types";
import { ChanDung, figureFor } from "./icons/ChanDung";

interface Cell {
  branch: string;
  stem: string;
  palace: string;
  body: boolean;
  majors: { name: string; brightness: string }[];
  minors: string[];
  transforms: string[];
  decadeStart: number;
  currentDecade: boolean;
  smallYear: string;
  /** Absent on results stored before the yearly Tiểu Hạn was shown. */
  currentSmallYear?: boolean;
  tuan: boolean;
  triet: boolean;
}

/** Lá số Tử Vi 12 cung. Renders nothing when Tử Vi did not take part. */
export function ZiweiChartCard({ evidence }: { evidence: EvidenceDto[] }) {
  const [picked, setPicked] = useState<string | null>(null);
  const [showMinors, setShowMinors] = useState(false);
  const fact = evidence.find((e) => e.ruleId === "ZIWEI_CHART")?.fact;
  if (!fact) return null;
  const cells = fact.cells as Cell[];

  const cell = cells.find((c) => c.branch === picked) ?? null;
  const lines = cell ?? cells.find((c) => c.palace === "Mệnh");
  const facing = cell ? facingOf(cells, cell.branch) : [];
  const sections = (evidence.find((e) => e.ruleId === "ZIWEI_READING")?.fact.sections ?? []) as {
    title: string;
    text: string;
  }[];
  const reading = cell && sections.find((s) => s.title.includes(`cung ${cell.palace} `));

  function frameClass(c: Cell): string {
    if (c === cell) return "z-10 ring-2 ring-son";
    if (facing.includes(c)) return "z-10 ring-2 ring-indigo-500";
    return "";
  }

  return (
    <section className="break-inside-avoid rounded-xl border border-slate-200 bg-white p-3 shadow-sm sm:p-6">
      <h2 className="text-lg font-semibold text-slate-900">Lá số Tử Vi</h2>
      <p className="mt-1 text-sm text-slate-600 print:hidden">
        Chạm vào một cung để đọc lời luận và thấy ba cung chiếu về nó.
      </p>
      <button
        type="button"
        aria-pressed={showMinors}
        onClick={() => setShowMinors(!showMinors)}
        className="mt-2 rounded-md border border-slate-300 px-3 py-2 text-sm text-slate-700 sm:hidden print:hidden"
      >
        {showMinors ? "Ẩn sao phụ" : "Hiện sao phụ"}
      </button>
      <div className="mt-4 overflow-x-auto p-0.5">
        <div
          className={`grid grid-cols-4 grid-rows-[repeat(4,minmax(7rem,auto))] gap-px border border-slate-300 bg-slate-300 sm:min-w-[44rem] sm:grid-rows-[repeat(4,minmax(9rem,auto))] print:min-w-0 ${
            showMinors ? "min-w-[44rem]" : ""
          }`}
        >
          {cells.map((c) => (
            <button
              key={c.branch}
              type="button"
              aria-pressed={c === cell}
              onClick={() => setPicked(c === cell ? null : c.branch)}
              style={{ gridArea: PLACE[c.branch] }}
              className={`relative flex min-w-0 flex-col p-1 text-left text-xs sm:p-2 ${
                c.currentDecade ? "bg-amber-50" : "bg-white"
              } ${frameClass(c)}`}
            >
              <span className="flex w-full flex-wrap justify-between gap-x-1 text-slate-500">
                <span className="font-semibold text-indigo-700">
                  {c.palace}
                  {c.body && " · Thân"}
                </span>
                <span>
                  {c.stem} {c.branch}
                </span>
              </span>
              <span className="mt-1 block space-y-0.5 font-semibold text-slate-900 sm:text-sm">
                {c.majors.map((star) => (
                  <span key={star.name} className="block">
                    <StarIcon name={star.name} />
                    {star.name}
                    {star.brightness && (
                      <span className="block text-xs font-normal text-slate-500 sm:ml-1 sm:inline">{star.brightness}</span>
                    )}
                  </span>
                ))}
              </span>
              {c.transforms.length > 0 && (
                <span className="block font-medium text-rose-700">{c.transforms.join(", ")}</span>
              )}
              <span className={`mt-1 leading-snug text-slate-600 sm:block print:block ${showMinors ? "block" : "hidden"}`}>
                {c.minors.join(", ")}
              </span>
              {c.currentSmallYear && <span className="mt-1 block font-semibold text-son">Tiểu Hạn năm nay</span>}
              <span className="mt-auto flex w-full flex-wrap justify-between gap-x-1 pt-1 text-slate-500">
                <span>
                  {c.decadeStart} đến {c.decadeStart + 9}
                  <span className="hidden sm:inline"> tuổi</span>
                </span>
                <span>{[c.tuan && "Tuần", c.triet && "Triệt"].filter(Boolean).join(", ")}</span>
              </span>
            </button>
          ))}
          <dl
            style={{ gridArea: "2 / 2 / 4 / 4" }}
            className="relative grid content-center gap-2 bg-slate-50 p-2 text-center text-xs text-slate-700 sm:p-4 sm:text-sm"
          >
            {lines && <TamHop from={lines.branch} to={facingOf(cells, lines.branch).map((c) => c.branch)} />}
            <Row label="Sinh ngày âm" value={fact.lunarDate} />
            <Row label="Năm, giờ" value={`${fact.yearName}, giờ ${fact.hourName}`} />
            <Row label="Âm dương" value={fact.yinYang} />
            <Row label="Bản mệnh" value={fact.destiny} />
            <Row label="Cục" value={fact.cuc} />
            {fact.currentAge != null && (
              <Row label={`Năm ${fact.currentYear}`} value={`${fact.currentAge} tuổi âm`} />
            )}
          </dl>
        </div>
      </div>
      <p className="mt-2 text-xs text-slate-500">
        Ô nền vàng là Đại Hạn bạn đang đi qua. Dòng cuối mỗi ô là tuổi âm của Đại Hạn ở cung đó.
        Đường nối ở giữa đi từ cung {lines?.palace} tới ba cung chiếu về nó.
      </p>

      <div aria-live="polite" className="print:hidden">
        {cell && (
          <div className="mt-4 rounded-lg bg-slate-50 p-4">
            <h3 className="font-semibold text-slate-900">{reading ? reading.title : `Cung ${cell.palace}`}</h3>
            <p className="mt-1 text-sm text-slate-600">
              Ba cung chiếu về: {facing.map((c) => c.palace).join(", ")}.
            </p>
            {reading && (
              <div className="mt-2 max-w-prose space-y-3 leading-relaxed text-slate-700">
                {reading.text.split("\n\n").map((paragraph, i) => (
                  <p key={i}>{paragraph}</p>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    </section>
  );
}

/** Where each branch touches the edge of the middle square, on a 4×4 scale. */
const EDGE: Record<string, [number, number]> = {
  "Tỵ": [0, 0], "Ngọ": [1, 0], "Mùi": [3, 0], "Thân": [4, 0],
  "Thìn": [0, 1], "Dậu": [4, 1], "Mão": [0, 3], "Tuất": [4, 3],
  "Dần": [0, 4], "Sửu": [1, 4], "Tý": [3, 4], "Hợi": [4, 4],
};

/** The tam hợp triangle and the line to the palace opposite. */
function TamHop({ from, to }: { from: string; to: string[] }) {
  const [a, opposite, b] = to;
  const points = [from, a, b].map((c) => EDGE[c].join(",")).join(" ");
  const [[x1, y1], [x2, y2]] = [EDGE[from], EDGE[opposite]];
  return (
    <svg aria-hidden viewBox="0 0 4 4" preserveAspectRatio="none" className="absolute inset-0 h-full w-full stroke-indigo-300" fill="none">
      <polygon points={points} strokeWidth="1.5" vectorEffect="non-scaling-stroke" />
      <line x1={x1} y1={y1} x2={x2} y2={y2} strokeWidth="1.5" strokeDasharray="5 4" vectorEffect="non-scaling-stroke" />
    </svg>
  );
}

function StarIcon({ name }: { name: string }) {
  const figure = figureFor(name, undefined);
  return figure && <ChanDung figure={figure} className="mb-0.5 hidden h-9 w-9 text-indigo-600 sm:block print:hidden" />;
}

function Row({ label, value }: { label: string; value: unknown }) {
  return (
    <div className="relative">
      <dt className="inline text-slate-500">{label}: </dt>
      <dd className="inline font-medium text-slate-900">{String(value)}</dd>
    </div>
  );
}
