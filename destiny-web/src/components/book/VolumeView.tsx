import Link from "next/link";
import type { ReactNode } from "react";
import { buildVolume, VOLUMES } from "@/lib/book";
import { TRANH } from "@/lib/tranh";
import type { EvidenceDto, LabelRegistries, ScenarioRunResponse } from "@/lib/types";
import { AstrologyChartCard } from "../AstrologyChartCard";
import { BatTrachCard } from "../BatTrachCard";
import { BaziChartCard } from "../BaziChartCard";
import { CanhBao } from "../CanhBao";
import { EvidenceList } from "../EvidenceList";
import { IChingChartCard } from "../IChingChartCard";
import { NumerologyResultCard } from "../NumerologyResultCard";
import { PrintButton } from "../PrintButton";
import { TarotResultCard } from "../TarotResultCard";
import { ZiweiChartCard } from "../ZiweiChartCard";
import { CoverPlate } from "./BookCover";
import { Contents, Parts } from "./BookView";
import { KeSach } from "./KeSach";
import { MucLuc, type TocPart } from "./MucLuc";
import { TranhCo } from "./TranhCo";
import { ViewerName } from "./ViewerName";
import { volumeCover } from "./VolumeFigure";

/** One system's own book: cover, full chart, its reading in parts, then its evidence and no one else's. */
export function VolumeView({
  result,
  engine,
  labels,
  base,
  sample,
  foreword,
  aside,
}: {
  result: ScenarioRunResponse;
  engine: string;
  labels: LabelRegistries;
  /** Path of the whole result, one level above this volume. */
  base: string;
  /** Name on the cover of the sample book. */
  sample?: string;
  foreword?: ReactNode;
  /** Housekeeping under the contents, when this volume is the whole result. */
  aside?: ReactNode;
}) {
  const own = result.evidence.filter((e) => e.engine === engine);
  const volume = VOLUMES[engine];
  const pictures = TRANH[engine] ?? [];
  const parts = buildVolume(own, engine);
  const { figure, line } = volumeCover(engine, own);
  const reading = own.find((e) => e.ruleId.endsWith("_READING"))?.fact;
  const toc: TocPart[] = [
    { id: "la-so", title: engine === "TAROT" ? "Bàn bài" : "Lá số", chapters: [] },
    ...parts.map((p) => ({
      id: p.id,
      title: `${p.numeral}. ${p.title}`,
      chapters: p.chapters.map((c) => ({ id: `muc-${c.number}`, title: c.title })),
    })),
    { id: "can-cu", title: "Căn cứ", chapters: [] },
  ];

  return (
    <div className="space-y-8">
      <section className="bia-sach grid items-center gap-8 py-4 md:grid-cols-[20rem_minmax(0,1fr)] lg:gap-14">
        <CoverPlate
          system={volume.name}
          figure={figure}
          name={sample ?? <ViewerName calculationId={result.calculationId} fallback="Bạn" />}
          epithet={line}
        />
        <div>
          <h1 className="font-display text-4xl leading-tight font-semibold text-balance text-slate-900 lg:text-6xl">
            Quyển {volume.name}
          </h1>
          <p className="mt-4 font-doc text-xl leading-relaxed text-slate-700">{volume.blurb}</p>
          {typeof reading?.title === "string" && (
            <p className="mt-5 border-l-2 border-indigo-500 pl-4 font-display text-2xl text-slate-900">{reading.title}</p>
          )}
          {typeof reading?.basis === "string" && (
            <p className="mt-5 max-w-prose text-sm leading-relaxed text-slate-600">{reading.basis}</p>
          )}
          <div className="mt-7 flex flex-wrap items-center gap-x-6 gap-y-3 print:hidden">
            {!aside && (
              <Link href={base} className="font-medium text-slate-700 underline underline-offset-4 hover:text-slate-900">
                Về trang tổng hợp
              </Link>
            )}
            <PrintButton />
          </div>
        </div>
      </section>

      <div className="grid grid-cols-1 items-start gap-6 lg:grid-cols-[17rem_minmax(0,1fr)] xl:gap-10">
        <aside className="hidden space-y-4 self-start lg:sticky lg:top-20 lg:block print:hidden">
          <MucLuc parts={toc} />
        </aside>
        <div className="min-w-0 space-y-10">
          {parts.length > 0 && <Contents parts={parts} className="lg:hidden print:block" />}
          {pictures[0] && <TranhCo tranh={pictures[0]} first />}
          <CanhBao engines={result.engines.filter((e) => e.engine === engine)} />
          <div id="la-so" className="scroll-mt-20">
            <Chart engine={engine} evidence={own} scenarioId={result.scenarioId} labels={labels} />
          </div>
          {foreword}
          {parts.length > 0 ? (
            <Parts parts={parts} result={{ ...result, evidence: own }} labels={labels} volume lastPicture={pictures[1]} />
          ) : (
            <p className="border border-slate-300 bg-white p-6 font-doc text-lg text-slate-700">
              Môn này hiện mới tính lá số, chưa có bài luận thành chương.
            </p>
          )}
          <section id="can-cu" className="scroll-mt-20 space-y-3 print:hidden">
            <h2 className="text-3xl font-semibold text-slate-900">Căn cứ</h2>
            <EvidenceList evidence={own} labels={labels} />
          </section>
          {aside}
          <KeSach evidence={result.evidence} base={base} current={engine} title="Các quyển khác" />
        </div>
      </div>
    </div>
  );
}

function Chart({
  engine,
  evidence,
  scenarioId,
  labels,
}: {
  engine: string;
  evidence: EvidenceDto[];
  scenarioId: string;
  labels: LabelRegistries;
}) {
  switch (engine) {
    case "ZIWEI":
      return <ZiweiChartCard evidence={evidence} />;
    case "BAZI":
      return <BaziChartCard evidence={evidence} labels={labels} />;
    case "NUMEROLOGY_PYTHAGOREAN":
      return <NumerologyResultCard evidence={evidence} labels={labels} />;
    case "TAROT":
      return <TarotResultCard evidence={evidence} scenarioId={scenarioId} />;
    case "ICHING":
      return <IChingChartCard evidence={evidence} labels={labels} />;
    case "FENGSHUI_KUA":
      return <BatTrachCard evidence={evidence} labels={labels} />;
    default:
      return <AstrologyChartCard evidence={evidence} labels={labels} />;
  }
}
