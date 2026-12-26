import type { Metadata } from "next";
import { DecisionCenterForm } from "@/components/DecisionCenterForm";
import { parseSelection } from "@/lib/engineOptions";

export const metadata: Metadata = { title: "Xem luận giải" };

export default async function DecisionCenterPage({
  searchParams,
}: {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}) {
  const { kieu, mon } = await searchParams;
  const { mode, engines } = parseSelection(kieu, mon);

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div>
        <h1 className="text-4xl font-semibold lg:text-5xl">Phiếu xem luận giải</h1>
        <p className="mt-2 max-w-2xl font-doc text-lg text-slate-700">
          Xem tổng hợp nhiều môn, đi sâu một môn, hoặc tự ghép những môn bạn thích.
        </p>
      </div>
      {/* Keyed so a link with another preset starts from that preset. */}
      <DecisionCenterForm key={`${mode}:${engines.join()}`} initialMode={mode} initialEngines={engines} />
    </div>
  );
}
