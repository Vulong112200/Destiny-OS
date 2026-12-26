"use client";

import { useState } from "react";
import { focusFirst, RELATIONS, systemsOf, type CompatibilityResponse, type RelationId } from "@/lib/tuongHop";
import { CARD } from "../BirthDateInput";
import { animalName, branchOfYear, ConGiap } from "../icons/ConGiap";
import { PrintButton } from "../PrintButton";
import { LeanBadge, Passages, SystemFilter } from "./parts";

export function PairResult({ relation, data }: { relation: RelationId; data: CompatibilityResponse }) {
  const { result, own } = data;
  const all = systemsOf(result.aspects);
  const [chosen, setChosen] = useState(all);
  const shown = focusFirst(result.aspects, result.focus).filter((a) => chosen.includes(a.system));
  const age = result.aspects.find((a) => a.id === "TUOI")!;
  const count = (lean: number) => result.aspects.filter((a) => a.lean === lean).length;

  return (
    <div className="space-y-6">
      <section className={`${CARD} text-center`}>
        <p className="font-medium text-son">{RELATIONS.find((r) => r.id === relation)!.label}</p>
        <div className="mx-auto mt-4 grid max-w-xl grid-cols-2 gap-4">
          {[age.first, age.second].map((year, i) => (
            <div key={i} className="min-w-0">
              <ConGiap branch={branchOfYear(year)} className="mx-auto h-24 w-24 text-indigo-700" />
              <p className="mt-2 font-display text-3xl font-semibold break-words text-slate-900">{own[i].name}</p>
              <p className="text-sm text-slate-600">
                {year}, tuổi {animalName(branchOfYear(year))}
              </p>
            </div>
          ))}
        </div>
        <h2 className="mt-8 font-display text-4xl font-semibold text-balance text-slate-900">{result.headline}</h2>
        <p className="mt-2 text-slate-700">
          {count(1)} mục thuận, {count(0)} mục vừa, {count(-1)} mục cần để tâm
        </p>
        <p className="mx-auto mt-5 max-w-prose text-left font-doc text-lg leading-[1.75] text-slate-800">{result.summary}</p>
        <p className="mt-6">
          <PrintButton />
        </p>
      </section>

      <section className={CARD}>
        <h3 className="font-display text-3xl font-semibold text-slate-900">Từng mục</h3>
        <p className="mt-2 mb-5 max-w-prose text-slate-700">{result.topic}</p>
        <SystemFilter all={all} chosen={chosen} onChange={setChosen} />
        <ol className="mt-6 divide-y divide-slate-200 border-t border-slate-200">
          {shown.map((a) => (
            <li key={a.id} className="break-inside-avoid py-6">
              <div className="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-1">
                <h4 className="font-display text-2xl font-semibold text-slate-900">{a.title}</h4>
                <LeanBadge lean={a.lean} />
              </div>
              <p className="mt-1 text-sm text-slate-600">
                {a.system}: {a.first} và {a.second}. <strong className="text-slate-900">{a.outcome}</strong>
                {result.focus.includes(a.id) && ". Nên đọc trước"}
              </p>
              {a.text.map((line, i) => (
                <p key={i} className="mt-3 max-w-prose font-doc text-lg leading-[1.75] text-slate-800">
                  {line}
                </p>
              ))}
            </li>
          ))}
        </ol>
        {result.missing.length > 0 && (
          <div className="mt-4 border-l-4 border-amber-500 bg-amber-50 px-5 py-4 text-slate-800">
            <p className="font-medium">Chưa xem được</p>
            <ul className="mt-1 space-y-1">
              {result.missing.map((m) => (
                <li key={m}>{m}</li>
              ))}
            </ul>
          </div>
        )}
      </section>

      {own.map((o, i) => (
        <section key={i} className={CARD}>
          <h3 className="font-display text-3xl font-semibold break-words text-slate-900">Lá số riêng của {o.name} nói gì</h3>
          <p className="mt-2 text-slate-700">Trong đoạn này, &quot;bạn&quot; là {o.name}.</p>
          <Passages passages={o.readings} />
        </section>
      ))}
      <Method />
    </div>
  );
}

export function Method() {
  return (
    <details className="border border-slate-300 bg-white px-5 py-4 text-slate-700">
      <summary className="cursor-pointer font-medium text-slate-900">Cách tính và giới hạn</summary>
      <p className="mt-3 max-w-prose leading-relaxed">
        Các quan hệ hợp, xung, sinh, khắc lấy theo bảng truyền thống. Mọi mục nặng như nhau, đây là lựa chọn của dự án, và vì
        thế không có điểm phần trăm. Chưa xét Hình và Hại, vì các nguồn còn nói khác nhau. Lời luận do dự án soạn, có dùng AI.
        Không bảng nào đo được cách hai người đối xử với nhau, nên đừng dùng kết quả này để ép hay ngăn ai.
      </p>
    </details>
  );
}
