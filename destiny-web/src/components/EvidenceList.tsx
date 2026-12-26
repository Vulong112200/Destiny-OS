import type { EvidenceDto, LabelRegistries } from "@/lib/types";
import { EngineName } from "./EngineName";
import { LabeledBadge } from "./LabeledBadge";
import { RawFactDetails } from "./RawFactDetails";

/** Every computed fact behind a reading, folded; the written readings themselves are not repeated. */
export function EvidenceList({ evidence, labels }: { evidence: EvidenceDto[]; labels: LabelRegistries }) {
  return (
    <details className="rounded-lg border border-slate-200 bg-white p-4">
      <summary className="cursor-pointer text-sm font-semibold text-slate-900">
        Toàn bộ bằng chứng ({evidence.filter((ev) => !ev.ruleId.endsWith("_READING")).length})
      </summary>
      <div className="mt-4 grid grid-cols-1 gap-3 xl:grid-cols-2">
        {evidence.filter((ev) => !ev.ruleId.endsWith("_READING")).map((ev) => (
          <div key={ev.evidenceId} className="rounded-md bg-slate-50 p-3 text-sm">
            <div className="mb-1 flex flex-wrap items-center gap-2 text-xs text-slate-500">
              <EngineName
                id={ev.engine}
                labels={labels}
                className="font-medium text-slate-700"
              />
              {ev.school && <span>· {ev.school}</span>}
              {ev.dimension && <LabeledBadge value={ev.dimension} />}
              {/*
                `ruleId` là định danh kỹ thuật của một luật tính toán
                (~40 mã, không có bảng nhãn tiếng Việt và cũng không nên
                có: chúng là thứ để đối chiếu với mã nguồn, không phải để
                đọc). Ghi rõ nó là mã kỹ thuật, thay vì in trần ra như thể
                một từ tiếng Việt vừa bị quên dịch.
              */}
              <span className="text-slate-500">
                · mã kỹ thuật{" "}
                <code className="font-mono">{ev.ruleId}</code> (phiên bản {ev.ruleVersion})
              </span>
            </div>
            <RawFactDetails fact={ev.fact} labels={labels} />
            {ev.source && <p className="mt-1 text-xs text-slate-500">Nguồn: {ev.source}</p>}
          </div>
        ))}
      </div>
    </details>
  );
}
