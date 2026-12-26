export default function Loading() {
  return (
    <div role="status" className="space-y-6">
      <div className="rounded-2xl border border-slate-200 bg-white p-6 lg:p-8">
        <p className="text-slate-600">Đang mở kết quả…</p>
        <div aria-hidden className="mt-4 h-7 w-3/4 max-w-xl animate-pulse rounded bg-slate-100" />
      </div>
      <div aria-hidden className="h-64 animate-pulse rounded-2xl border border-slate-200 bg-white" />
    </div>
  );
}
