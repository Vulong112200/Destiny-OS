"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, useSyncExternalStore } from "react";
import { clearRecent, readRecent, readRecentOnServer, subscribeRecent } from "@/lib/recentResults";
import { asSupportedScenario, SCENARIO_META } from "@/lib/scenarioMeta";

export function HistoryView() {
  const router = useRouter();
  const recent = useSyncExternalStore(subscribeRecent, readRecent, readRecentOnServer);
  const [calculationId, setCalculationId] = useState("");

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    const trimmed = calculationId.trim();
    if (trimmed) {
      router.push(`/ket-qua/${encodeURIComponent(trimmed)}`);
    }
  }

  return (
    <>
      {recent.length === 0 ? (
        <div className="rounded-2xl border border-slate-200 bg-white p-6 text-slate-600">
          <p>Chưa có lần xem nào trên trình duyệt này.</p>
          <Link
            href="/trung-tam-quyet-dinh"
            className="mt-4 inline-block rounded-md bg-son px-4 py-2 text-sm font-semibold text-white hover:bg-son-dam"
          >
            Xem luận giải
          </Link>
        </div>
      ) : (
        <section>
          <ul className="divide-y divide-slate-100 rounded-2xl border border-slate-200 bg-white">
            {recent.map((item) => {
              const scenario = asSupportedScenario(item.scenario);
              return (
                <li key={item.id}>
                  <Link
                    href={`/ket-qua/${encodeURIComponent(item.id)}`}
                    className="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-1 px-5 py-4 hover:bg-slate-50"
                  >
                    <span className="font-medium text-slate-900">
                      {scenario ? SCENARIO_META[scenario].labelVi : "Luận giải"}
                    </span>
                    <time dateTime={item.at} className="text-sm text-slate-500">
                      {new Date(item.at).toLocaleString("vi-VN", { dateStyle: "short", timeStyle: "short" })}
                    </time>
                  </Link>
                </li>
              );
            })}
          </ul>
          <div className="mt-3 flex flex-wrap items-start justify-between gap-3 text-sm text-slate-500">
            <p className="max-w-md">
              Kết quả chưa bấm lưu có thể đã hết hạn và bị xóa. Xóa danh sách này không xóa kết quả.
            </p>
            <button
              type="button"
              onClick={clearRecent}
              className="font-medium text-slate-700 underline underline-offset-4 hover:text-slate-900"
            >
              Xóa danh sách
            </button>
          </div>
        </section>
      )}

      <form onSubmit={handleSubmit}>
        <label htmlFor="ma-lan-tinh" className="mb-1 block text-sm text-slate-600">
          Mở kết quả bằng mã lần tính
        </label>
        <div className="flex gap-2">
          <input
            id="ma-lan-tinh"
            type="text"
            value={calculationId}
            onChange={(e) => setCalculationId(e.target.value)}
            placeholder="calc-a38e8f45-…"
            className="min-w-0 flex-1 rounded-md border border-slate-300 bg-white px-3 py-2 font-mono text-sm text-slate-900"
          />
          <button
            type="submit"
            className="rounded-md bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-700"
          >
            Mở
          </button>
        </div>
      </form>
    </>
  );
}
