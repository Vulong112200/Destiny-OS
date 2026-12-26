import type { Metadata } from "next";
import { TuongHop } from "@/components/tuonghop/TuongHop";

export const metadata: Metadata = {
  title: "Xem hai người",
  description: "Xem hợp tuổi, hợp mệnh, hợp cung phi giữa hai người, hoặc tìm năm sinh hợp với bạn.",
};

export default async function TuongHopPage({
  searchParams,
}: {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}) {
  const { xem } = await searchParams;
  const mode = xem === "tim" ? "search" : "pair";
  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div className="print:hidden">
        <h1 className="text-4xl font-semibold lg:text-5xl">Xem hai người</h1>
        <p className="mt-2 max-w-2xl font-doc text-lg text-slate-700">
          Đặt hai lá số cạnh nhau, hoặc tìm người hợp với mình theo tuổi, mệnh và cung phi.
        </p>
      </div>
      {/* Keyed so the other link starts from its own mode. */}
      <TuongHop key={mode} initialMode={mode} />
    </div>
  );
}
