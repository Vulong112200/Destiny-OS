import type { Metadata } from "next";
import { HistoryView } from "@/components/HistoryView";

export const metadata: Metadata = { title: "Lịch sử" };

export default function HistoryPage() {
  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Lịch sử</h1>
        <p className="mt-1 text-slate-600">
          Những lần xem gần đây, chỉ ghi trên trình duyệt này. Danh sách giữ chủ đề và thời gian, không giữ câu
          hỏi hay thông tin sinh của bạn.
        </p>
      </div>
      <HistoryView />
    </div>
  );
}
