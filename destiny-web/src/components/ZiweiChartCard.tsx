import type { EvidenceDto } from "@/lib/types";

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
  tuan: boolean;
  triet: boolean;
}

/** The traditional layout: twelve fixed branches around the edge of a 4×4 square (row / column). */
const PLACE: Record<string, string> = {
  "Tỵ": "1 / 1", "Ngọ": "1 / 2", "Mùi": "1 / 3", "Thân": "1 / 4",
  "Thìn": "2 / 1", "Dậu": "2 / 4",
  "Mão": "3 / 1", "Tuất": "3 / 4",
  "Dần": "4 / 1", "Sửu": "4 / 2", "Tý": "4 / 3", "Hợi": "4 / 4",
};

/** Lá số Tử Vi 12 cung. Renders nothing when Tử Vi did not take part. */
export function ZiweiChartCard({ evidence }: { evidence: EvidenceDto[] }) {
  const fact = evidence.find((e) => e.ruleId === "ZIWEI_CHART")?.fact;
  if (!fact) return null;
  const cells = fact.cells as Cell[];

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 className="text-lg font-semibold text-slate-900">Lá số Tử Vi</h2>
      <div className="mt-4 overflow-x-auto">
        <div className="grid min-w-[44rem] grid-cols-4 grid-rows-[repeat(4,minmax(9rem,auto))] gap-px border border-slate-300 bg-slate-300">
          {cells.map((cell) => (
            <div
              key={cell.branch}
              style={{ gridArea: PLACE[cell.branch] }}
              className={`flex flex-col p-2 text-xs ${cell.currentDecade ? "bg-amber-50" : "bg-white"}`}
            >
              <div className="flex justify-between gap-1 text-slate-500">
                <span className="font-semibold text-indigo-700">
                  {cell.palace}
                  {cell.body && " · Thân"}
                </span>
                <span>{cell.stem} {cell.branch}</span>
              </div>
              <div className="mt-1 space-y-0.5 text-sm font-semibold text-slate-900">
                {cell.majors.map((star) => (
                  <div key={star.name}>
                    {star.name}
                    {star.brightness && (
                      <span className="ml-1 text-xs font-normal text-slate-500">{star.brightness}</span>
                    )}
                  </div>
                ))}
              </div>
              {cell.transforms.length > 0 && (
                <div className="font-medium text-rose-700">{cell.transforms.join(", ")}</div>
              )}
              <div className="mt-1 leading-snug text-slate-600">{cell.minors.join(", ")}</div>
              <div className="mt-auto flex justify-between gap-1 pt-1 text-slate-500">
                <span>
                  {cell.decadeStart} đến {cell.decadeStart + 9} tuổi
                </span>
                <span>{[cell.tuan && "Tuần", cell.triet && "Triệt"].filter(Boolean).join(", ")}</span>
              </div>
            </div>
          ))}
          <dl
            style={{ gridArea: "2 / 2 / 4 / 4" }}
            className="grid content-center gap-2 bg-slate-50 p-4 text-center text-sm text-slate-700"
          >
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
      <p className="mt-2 text-xs text-slate-500">Ô nền vàng là Đại Hạn bạn đang đi qua.</p>
    </section>
  );
}

function Row({ label, value }: { label: string; value: unknown }) {
  return (
    <div>
      <dt className="inline text-slate-500">{label}: </dt>
      <dd className="inline font-medium text-slate-900">{String(value)}</dd>
    </div>
  );
}
