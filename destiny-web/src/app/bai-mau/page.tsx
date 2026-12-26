import type { Metadata } from "next";
import { BookCover } from "@/components/book/BookCover";
import { ResultView } from "@/components/ResultView";
import sample from "@/data/bai-mau.json";
import type { LabelRegistries, ScenarioRunResponse } from "@/lib/types";

export const metadata: Metadata = {
  title: "Bài mẫu",
  description: "Đọc trọn một cuốn luận giải mẫu của Nguyễn Văn A, một người không có thật.",
};

/** A static page: it opens even when the backend is asleep. `ScenarioApiIntegrationTest` writes the data. */
export default function SamplePage() {
  const result = sample.result as unknown as ScenarioRunResponse;
  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <BookCover result={result} sample="Nguyễn Văn A" />
      <ResultView result={result} labels={sample.labels as LabelRegistries} base="/bai-mau" />
    </div>
  );
}
