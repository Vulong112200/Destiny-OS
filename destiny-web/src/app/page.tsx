import Link from "next/link";
import { ENGINE_OPTIONS, EXTRA_ENGINES, MAIN_ENGINES, MODES } from "@/lib/engineOptions";
import type { EngineId } from "@/lib/engineOptions";

export default function HomePage() {
  return (
    <div className="mx-auto max-w-5xl space-y-14 py-6 lg:py-12">
      <section className="max-w-3xl">
        <h1 className="text-3xl leading-tight font-bold text-balance text-slate-900 lg:text-5xl lg:leading-tight">
          Bạn đang cân nhắc chuyện gì?
        </h1>
        <p className="mt-4 text-lg leading-relaxed text-slate-600">
          Bát Tự, Tử Vi, Thần số học và Tarot cùng nhìn vào câu hỏi của bạn. Bạn đọc lời luận của từng môn, thấy
          chỗ nào các môn đồng ý và chỗ nào lệch nhau.
        </p>
        <Link
          href="/trung-tam-quyet-dinh"
          className="mt-6 inline-block rounded-md bg-son px-6 py-3 font-semibold text-white hover:bg-son-dam"
        >
          Xem luận giải
        </Link>
      </section>

      <section>
        <h2 className="text-xl font-semibold text-slate-900">Ba cách xem</h2>
        <div className="mt-4 grid gap-4 sm:grid-cols-3">
          {MODES.map((mode) => (
            <Link
              key={mode.id}
              href={`/trung-tam-quyet-dinh?kieu=${mode.id}`}
              className="rounded-2xl border border-slate-200 bg-white p-5 transition-colors hover:border-son"
            >
              <span className="block font-semibold text-slate-900">{mode.label}</span>
              <span className="mt-1 block text-sm leading-relaxed text-slate-600">{mode.blurb}</span>
            </Link>
          ))}
        </div>
      </section>

      <section>
        <h2 className="text-xl font-semibold text-slate-900">Chọn thẳng một môn</h2>
        <div className="mt-4 grid gap-x-8 sm:grid-cols-2">
          {[...MAIN_ENGINES, ...EXTRA_ENGINES].map((id) => (
            <EngineLink key={id} id={id} />
          ))}
        </div>
      </section>

      <section className="max-w-3xl border-t border-slate-200 pt-8">
        <h2 className="text-xl font-semibold text-slate-900">Kết quả từ đâu ra?</h2>
        <p className="mt-2 leading-relaxed text-slate-600">
          Lá số được tính theo công thức cố định, cùng dữ liệu sinh thì luôn ra cùng một lá số. Quẻ và lá bài chỉ
          lấy một lần cho mỗi lượt xem rồi giữ nguyên. Mỗi kết quả đều kèm phần dữ liệu và căn cứ để
          bạn tự đối chiếu.
        </p>
        <Link
          href="/he-thong"
          className="mt-3 inline-block font-medium text-slate-900 underline decoration-slate-300 underline-offset-4 hover:decoration-son"
        >
          Phương pháp và nguồn của từng môn
        </Link>
      </section>
    </div>
  );
}

function EngineLink({ id }: { id: EngineId }) {
  const engine = ENGINE_OPTIONS[id];
  return (
    <Link
      href={`/trung-tam-quyet-dinh?mon=${id}`}
      className="group border-t border-slate-200 py-4"
    >
      <span className="block font-semibold text-slate-900 group-hover:text-son">{engine.label}</span>
      <span className="mt-1 block text-sm leading-relaxed text-slate-600">{engine.blurb}</span>
      <span className="mt-1 block text-sm text-slate-500">{engine.needs}</span>
    </Link>
  );
}
