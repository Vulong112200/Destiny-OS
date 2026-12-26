import Link from "next/link";
import { CoverPlate } from "@/components/book/BookCover";
import { ALL_FIGURES, ChanDung, figureFor } from "@/components/icons/ChanDung";
import sample from "@/data/bai-mau.json";
import { buildBook, splitOpening } from "@/lib/book";
import { ENGINE_OPTIONS, EXTRA_ENGINES, MAIN_ENGINES, MODES } from "@/lib/engineOptions";
import type { EngineId } from "@/lib/engineOptions";
import type { EvidenceDto } from "@/lib/types";

const STEPS = [
  ["Điền tờ phiếu", "Ngày sinh, giờ sinh nếu bạn biết, và họ tên cho Thần số học. Không cần tạo tài khoản."],
  ["Máy lập lá số", "Các môn cùng tính theo công thức cố định, rồi mỗi môn kể phần của mình."],
  ["Bạn đọc cuốn sách", "Một cuốn chung cho cả đời bạn, và mỗi môn một quyển riêng. In ra giấy hoặc lưu PDF đều được."],
];

const FAQ = [
  [
    "Ai viết lời luận?",
    "Lá số do máy tính theo công thức. Lời luận do dự án soạn sẵn theo từng sao, từng cung, có dùng AI khi soạn. Riêng lời mở đầu có thể do AI viết từ chính những lời luận ấy, và trang kết quả ghi rõ khi nào là AI.",
  ],
  [
    "Có chính xác không?",
    "Phép tính thì đối chiếu được, và mỗi kết quả đều kèm căn cứ. Còn ý nghĩa của lá số là chuyện của truyền thống, khoa học chưa chứng minh. Hãy đọc để tham khảo và tự ngẫm, đừng dùng thay cho bác sĩ, luật sư hay sổ sách.",
  ],
  [
    "Không biết giờ sinh thì sao?",
    "Vẫn xem được. Tử Vi cần giờ sinh nên phần ấy sẽ vắng, Bát Tự bớt một trụ, còn các môn khác luận bình thường.",
  ],
  [
    "Tên tôi có bị lộ khi gửi link không?",
    "Tên trên bìa chỉ nằm trong trình duyệt của bạn, người mở link sẽ thấy bìa không tên. Nội dung bên trong thì ai có link đều đọc được, nên hãy gửi cho người bạn tin.",
  ],
];

/** A real page of the sample book, so the excerpt can never drift from what the engines write. */
const excerpt = buildBook(sample.result.evidence as unknown as EvidenceDto[])
  ?.flatMap((p) => p.chapters)
  .find((c) => c.topic === "GOC_KHUAT");

export default function HomePage() {
  const cover = figureFor("Thái Âm", undefined)!;
  const passage = excerpt && splitOpening(excerpt.sections[0].text);
  return (
    <div className="mx-auto max-w-6xl space-y-20 pt-4 pb-10 lg:space-y-28 lg:pt-10">
      <section className="grid items-center gap-10 md:grid-cols-[minmax(0,1fr)_20rem] lg:gap-20">
        <div>
          <h1 className="text-5xl leading-[1.1] font-semibold text-balance text-slate-900 lg:text-7xl">
            Đời bạn, đọc như một cuốn sách
          </h1>
          <p className="mt-6 max-w-xl font-doc text-xl leading-relaxed text-slate-700">
            Tử Vi, Bát Tự, Thần số học và Tarot cùng kể về một người: bạn là ai, hợp nghề gì, thương ai, lúc nào nên đi
            và lúc nào nên giữ.
          </p>
          <div className="mt-8 flex flex-wrap items-center gap-x-7 gap-y-4">
            <span className="hidden sm:inline">
              <Cta />
            </span>
            <Link href="/bai-mau" className="font-medium text-slate-900 underline decoration-slate-400 underline-offset-4 hover:decoration-son">
              Đọc thử trọn cuốn mẫu
            </Link>
          </div>
        </div>
        <CoverPlate figure={<ChanDung figure={cover} />} name="Bạn" epithet={cover.epithet} />
      </section>

      <section>
        <h2 className="text-center text-4xl font-semibold text-slate-900 lg:text-5xl">Bạn mang dáng nào?</h2>
        <p className="mx-auto mt-3 max-w-xl text-center font-doc text-lg text-slate-700">
          Mười bốn chính tinh của Tử Vi và mười Nhật Chủ của Bát Tự. Lá số của bạn sẽ gọi tên một trong số đó.
        </p>
        <ul className="mt-8 grid grid-cols-2 gap-px border border-slate-300 bg-slate-300 sm:grid-cols-4 lg:grid-cols-8">
          {ALL_FIGURES.map((figure) => (
            <li key={figure.name} className="bg-white px-2 py-5 text-center">
              <ChanDung figure={figure} className="mx-auto h-14 w-14 text-indigo-700" />
              <p className="mt-2 font-display text-xl font-semibold text-slate-900">{figure.name}</p>
              <p className="text-sm text-slate-600">{figure.epithet}</p>
            </li>
          ))}
        </ul>
      </section>

      {excerpt && passage && (
        <section className="border border-slate-300 bg-white px-6 py-12 shadow-sm sm:px-12 lg:px-24">
          <p className="text-center font-display text-xl text-son">Trích cuốn mẫu, mục {excerpt.number}</p>
          <h2 className="mt-1 text-center text-4xl font-semibold text-slate-900">{excerpt.title}</h2>
          <p className="mx-auto mt-6 max-w-2xl font-display text-3xl leading-snug text-slate-900 italic">{passage.opening}</p>
          <p className="mx-auto mt-4 max-w-2xl font-doc text-lg leading-[1.75] text-slate-800">{passage.rest}</p>
          <p className="mt-7 text-center">
            <Link href="/bai-mau" className="font-medium text-son underline underline-offset-4">
              Đọc tiếp cuốn mẫu
            </Link>
          </p>
        </section>
      )}

      <section>
        <h2 className="text-4xl font-semibold text-slate-900">Ba bước</h2>
        <ol className="mt-6 grid gap-8 md:grid-cols-3">
          {STEPS.map(([title, text], i) => (
            <li key={title} className="border-t-2 border-indigo-500 pt-4">
              <p className="font-display text-2xl font-semibold text-slate-900">
                {i + 1}. {title}
              </p>
              <p className="mt-2 leading-relaxed text-slate-700">{text}</p>
            </li>
          ))}
        </ol>
      </section>

      <section>
        <h2 className="text-4xl font-semibold text-slate-900">Chọn cách xem</h2>
        <div className="mt-6 grid gap-4 sm:grid-cols-3">
          {MODES.map((mode) => (
            <Link
              key={mode.id}
              href={`/trung-tam-quyet-dinh?kieu=${mode.id}`}
              className="border border-slate-300 bg-white p-6 transition-colors hover:border-son"
            >
              <span className="block font-display text-2xl font-semibold text-slate-900">{mode.label}</span>
              <span className="mt-1 block leading-relaxed text-slate-700">{mode.blurb}</span>
            </Link>
          ))}
        </div>
        <div className="mt-4 grid gap-4 sm:grid-cols-2">
          {[
            ["/tuong-hop", "Xem hai người có hợp không", "Bạn bè, người yêu, vợ chồng, đồng nghiệp, quý nhân, con cái, cha mẹ."],
            ["/tuong-hop?xem=tim", "Tìm người hợp với bạn", "Những năm sinh hợp tuổi, hợp mệnh, hợp cung phi, xếp từ hợp nhất."],
          ].map(([href, label, blurb]) => (
            <Link key={href} href={href} className="border border-slate-300 bg-white p-6 transition-colors hover:border-son">
              <span className="block font-display text-2xl font-semibold text-slate-900">{label}</span>
              <span className="mt-1 block leading-relaxed text-slate-700">{blurb}</span>
            </Link>
          ))}
        </div>
        <h3 className="mt-10 font-display text-2xl font-semibold text-slate-900">Hoặc chọn thẳng một môn</h3>
        <div className="mt-3 grid gap-x-10 sm:grid-cols-2">
          {[...MAIN_ENGINES, ...EXTRA_ENGINES].map((id) => (
            <EngineLink key={id} id={id} />
          ))}
        </div>
      </section>

      <section className="mx-auto max-w-3xl">
        <h2 className="text-4xl font-semibold text-slate-900">Hỏi trước khi xem</h2>
        <div className="mt-5 divide-y divide-slate-300 border-y border-slate-300">
          {FAQ.map(([q, a]) => (
            <details key={q} className="group">
              <summary className="flex cursor-pointer list-none items-baseline justify-between gap-4 py-4 font-display text-2xl font-semibold text-slate-900">
                {q}
                <span aria-hidden className="text-son transition-transform group-open:rotate-45">
                  +
                </span>
              </summary>
              <p className="pb-5 font-doc text-lg leading-relaxed text-slate-800">{a}</p>
            </details>
          ))}
        </div>
        <div className="mt-8 flex flex-wrap items-center gap-x-7 gap-y-4">
          <Cta />
          <Link href="/he-thong" className="font-medium text-slate-900 underline decoration-slate-400 underline-offset-4 hover:decoration-son">
            Phương pháp và nguồn của từng môn
          </Link>
        </div>
      </section>

      <div className="sticky bottom-0 -mx-4 border-t border-slate-300 bg-slate-50 px-4 py-3 sm:hidden">
        <Cta wide />
      </div>
    </div>
  );
}

function Cta({ wide = false }: { wide?: boolean }) {
  return (
    <Link
      href="/trung-tam-quyet-dinh"
      className={`bg-son px-7 py-4 text-center font-semibold text-white hover:bg-son-dam ${wide ? "block" : "inline-block"}`}
    >
      Xem cuốn của bạn
    </Link>
  );
}

function EngineLink({ id }: { id: EngineId }) {
  const engine = ENGINE_OPTIONS[id];
  return (
    <Link href={`/trung-tam-quyet-dinh?mon=${id}`} className="group border-t border-slate-300 py-4">
      <span className="block font-display text-xl font-semibold text-slate-900 group-hover:text-son">{engine.label}</span>
      <span className="mt-1 block leading-relaxed text-slate-700">{engine.blurb}</span>
      <span className="mt-1 block text-sm text-slate-600">{engine.needs}</span>
    </Link>
  );
}
