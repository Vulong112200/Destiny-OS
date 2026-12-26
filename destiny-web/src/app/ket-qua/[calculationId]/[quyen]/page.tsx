import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { VolumeView } from "@/components/book/VolumeView";
import { fetchLabels, findCalculation } from "@/lib/api";
import { engineOfSlug, volumeEngines, VOLUMES } from "@/lib/book";

type Params = { params: Promise<{ calculationId: string; quyen: string }> };

export async function generateMetadata({ params }: Params): Promise<Metadata> {
  const engine = engineOfSlug((await params).quyen);
  return { title: engine ? `Quyển ${VOLUMES[engine].name}` : "Kết quả", robots: { index: false, follow: false } };
}

/** The volume of one system out of a stored result. */
export default async function VolumePage({ params }: Params) {
  const { calculationId, quyen } = await params;
  const engine = engineOfSlug(quyen);
  if (!engine) notFound();
  const [result, labels] = await Promise.all([findCalculation(calculationId), fetchLabels()]);
  if (!result || !volumeEngines(result.evidence).includes(engine)) notFound();

  return <VolumeView result={result} engine={engine} labels={labels} base={`/ket-qua/${encodeURIComponent(calculationId)}`} />;
}
