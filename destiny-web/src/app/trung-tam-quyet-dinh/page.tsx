import { DecisionCenterForm } from "@/components/DecisionCenterForm";

export default function DecisionCenterPage() {
  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Trung tâm quyết định</h1>
        <p className="mt-1 max-w-2xl text-slate-600">
          Xem tổng hợp nhiều môn, đi sâu một môn, hoặc tự ghép những môn bạn thích.
        </p>
      </div>
      <DecisionCenterForm />
    </div>
  );
}
