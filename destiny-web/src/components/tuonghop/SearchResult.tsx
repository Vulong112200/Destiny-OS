"use client";

import { useState } from "react";
import { rankYears, RELATIONS, systemsOf, type PartnerSearchResponse, type RelationId } from "@/lib/tuongHop";
import { CARD } from "../BirthDateInput";
import { animalName, ConGiap } from "../icons/ConGiap";
import { PrintButton } from "../PrintButton";
import { Method } from "./PairResult";
import { LeanBadge, Passages, SystemFilter } from "./parts";

const FIRST_SHOWN = 6;

export function SearchResult({ relation, data }: { relation: RelationId; data: PartnerSearchResponse }) {
  const all = systemsOf(data.years.flatMap((y) => y.aspects));
  const [chosen, setChosen] = useState(all);
  const [open, setOpen] = useState(false);
  const { label, them } = RELATIONS.find((r) => r.id === relation)!;
  const ranked = rankYears(data.years, chosen);

  return (
    <div className="space-y-6">
      <section className={CARD}>
        <p className="font-medium text-son">{label}</p>
        <h2 className="mt-1 font-display text-4xl font-semibold text-balance text-slate-900">Những năm sinh hợp với bạn</h2>
        <p className="mt-2 mb-5 max-w-prose text-slate-700">
          {data.topic} Năm sinh chỉ cho biết ba điều: tuổi, bản mệnh và cung phi. Xếp từ hợp nhất xuống.
        </p>
        <SystemFilter all={all} chosen={chosen} onChange={setChosen} />
        <ol className="mt-6 grid gap-4 sm:grid-cols-2">
          {ranked.slice(0, open ? undefined : FIRST_SHOWN).map((y) => (
            <li key={y.year} className="break-inside-avoid border border-slate-300 p-4">
              <div className="flex items-center gap-4">
                <ConGiap branch={y.branch} className="h-16 w-16 shrink-0 text-indigo-700" />
                <div>
                  <p className="font-display text-3xl leading-tight font-semibold text-slate-900">{y.year}</p>
                  <p className="text-sm text-slate-600">
                    {y.name}, tuổi {animalName(y.branch)}
                  </p>
                </div>
              </div>
              <ul className="mt-3 flex flex-wrap gap-1.5">
                {y.aspects.map((a) => (
                  <li key={a.id}>
                    <LeanBadge lean={a.lean} label={a.outcome} />
                  </li>
                ))}
              </ul>
              <details className="mt-3">
                <summary className="cursor-pointer text-sm font-medium text-indigo-700">Đọc vì sao</summary>
                {y.aspects.map((a) => (
                  <div key={a.id} className="mt-3">
                    <p className="text-sm font-semibold text-slate-900">
                      {a.system}: {a.first} và {a.second}
                    </p>
                    <p className="mt-1 font-doc leading-relaxed text-slate-800">{a.text.join(" ")}</p>
                  </div>
                ))}
              </details>
            </li>
          ))}
        </ol>
        {ranked.length > FIRST_SHOWN && (
          <button
            type="button"
            onClick={() => setOpen(!open)}
            className="mt-5 font-medium text-slate-900 underline underline-offset-4 print:hidden"
          >
            {open ? "Thu gọn" : `Xem cả ${ranked.length} năm`}
          </button>
        )}
      </section>

      <section className={CARD}>
        <h3 className="font-display text-3xl font-semibold text-slate-900">Nét của người hợp với bạn</h3>
        <p className="mt-2 max-w-prose text-slate-700">
          Biết ngày sinh của ai đó thì xem được những điều này, bằng mục &quot;Xem hai người cụ thể&quot;.
        </p>
        <dl className="mt-5 divide-y divide-slate-200 border-y border-slate-200">
          {data.traits.map((t) => (
            <div key={t.title} className="grid gap-1 py-3 sm:grid-cols-[12rem_1fr]">
              <dt className="font-medium text-slate-600">{t.title}</dt>
              <dd className="text-slate-900">{t.value}</dd>
            </div>
          ))}
        </dl>
        {data.readings.length > 0 && (
          <>
            <h3 className="mt-8 font-display text-3xl font-semibold text-slate-900">Lá số của bạn nói gì về {them}</h3>
            <Passages passages={data.readings} />
          </>
        )}
        <p className="mt-6">
          <PrintButton />
        </p>
      </section>
      <Method />
    </div>
  );
}
