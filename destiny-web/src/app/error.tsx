"use client";

import Link from "next/link";

export default function ErrorPage({ retry }: { error: Error & { digest?: string }; retry: () => void }) {
  return (
    <div role="alert" className="mx-auto max-w-xl space-y-4 py-12 text-center">
      <h1 className="text-2xl font-bold">Chưa mở được trang này</h1>
      <p className="text-slate-600">
        Có thể hệ thống tính toán đang không phản hồi. Bạn chờ một lát rồi thử lại.
      </p>
      <div className="flex flex-wrap items-center justify-center gap-4">
        <button
          type="button"
          onClick={() => retry()}
          className="rounded-md bg-son px-5 py-2.5 text-sm font-semibold text-white hover:bg-son-dam"
        >
          Thử lại
        </button>
        <Link href="/" className="text-sm font-medium underline underline-offset-4">
          Về trang chủ
        </Link>
      </div>
    </div>
  );
}
