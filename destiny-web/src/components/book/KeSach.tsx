import Link from "next/link";
import { buildVolume, volumeEngines, VOLUMES, wordCount } from "@/lib/book";
import type { EvidenceDto } from "@/lib/types";
import { volumeCover } from "./VolumeFigure";

/** The shelf: one bound volume per system that took part. */
export function KeSach({
  evidence,
  base,
  current,
  title = "Mỗi môn một quyển",
}: {
  evidence: EvidenceDto[];
  base: string;
  /** Engine whose volume is open now; it is left off the shelf. */
  current?: string;
  title?: string;
}) {
  const engines = volumeEngines(evidence).filter((id) => id !== current);
  if (engines.length === 0) return null;
  return (
    <section id="ke-sach" className="scroll-mt-20 print:hidden">
      <h2 className="text-3xl font-semibold text-slate-900">{title}</h2>
      <p className="mt-1 font-doc text-slate-700">Muốn đọc kỹ môn nào thì mở quyển của môn đó.</p>
      <ul className="mt-5 grid grid-cols-[repeat(auto-fill,minmax(8.5rem,1fr))] gap-x-5 gap-y-8">
        {engines.map((id) => {
          const own = evidence.filter((e) => e.engine === id);
          const parts = buildVolume(own, id);
          const { figure, line } = volumeCover(id, own);
          const chapters = parts.reduce((n, p) => n + p.chapters.length, 0);
          return (
            <li key={id}>
              <Link href={`${base}/${VOLUMES[id].slug}`} className="group block">
                <div className="flex aspect-[3/4] flex-col items-center justify-between gap-2 bg-da bg-[radial-gradient(circle_at_30%_18%,#5a4330,#33261b_62%,#241a12)] p-4 text-center text-kimnhu shadow-[0_14px_28px_-14px_#2a1c0e,inset_8px_0_10px_-8px_#000] transition-transform group-hover:-translate-y-1">
                  <span className="font-display text-xl leading-tight font-semibold">{VOLUMES[id].name}</span>
                  <div className="w-14">{figure}</div>
                  <span className="font-display text-sm leading-tight italic">{line}</span>
                </div>
                <span className="mt-3 block text-sm font-semibold text-slate-900 underline-offset-4 group-hover:underline">
                  Quyển {VOLUMES[id].name}
                </span>
                <span className="block text-sm text-slate-600">
                  {chapters > 0
                    ? `${chapters} mục, ${wordCount(parts).toLocaleString("vi-VN")} chữ`
                    : "Mới có lá số, chưa có bài luận"}
                </span>
              </Link>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
