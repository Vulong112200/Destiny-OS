import Link from "next/link";

export default function NotFound() {
  return (
    <div className="mx-auto max-w-xl space-y-4 py-12 text-center">
      <h1 className="text-2xl font-bold">Không có trang này</h1>
      <p className="text-slate-600">Đường dẫn có thể đã gõ sai hoặc trang không còn nữa.</p>
      <Link href="/" className="font-medium underline underline-offset-4">
        Về trang chủ
      </Link>
    </div>
  );
}
