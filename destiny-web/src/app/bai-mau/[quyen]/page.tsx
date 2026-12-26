import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { VolumeView } from "@/components/book/VolumeView";
import sample from "@/data/bai-mau.json";
import { engineOfSlug, volumeEngines, VOLUMES } from "@/lib/book";
import type { LabelRegistries, ScenarioRunResponse } from "@/lib/types";

const result = sample.result as unknown as ScenarioRunResponse;

export const dynamicParams = false;

export function generateStaticParams() {
  return volumeEngines(result.evidence).map((id) => ({ quyen: VOLUMES[id].slug }));
}

type Params = { params: Promise<{ quyen: string }> };

export async function generateMetadata({ params }: Params): Promise<Metadata> {
  const engine = engineOfSlug((await params).quyen);
  return engine ? { title: `Quyển ${VOLUMES[engine].name} mẫu`, description: VOLUMES[engine].blurb } : {};
}

export default async function SampleVolumePage({ params }: Params) {
  const engine = engineOfSlug((await params).quyen);
  if (!engine) notFound();
  return (
    <VolumeView
      result={result}
      engine={engine}
      labels={sample.labels as LabelRegistries}
      base="/bai-mau"
      sample="Nguyễn Văn A"
    />
  );
}
