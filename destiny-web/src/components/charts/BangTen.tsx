/** Pythagorean value of a letter: A is 1, I is 9, J is 1 again. */
const valueOf = (letter: string) => ((letter.charCodeAt(0) - 65) % 9) + 1;

/** The name letter by letter with the number each one carries, and which of the nine never appear. */
export function BangTen({ name }: { name: string }) {
  const words = name.toUpperCase().split(/[^A-Z]+/).filter(Boolean);
  if (words.length === 0) return null;
  const counts = Array.from({ length: 9 }, (_, i) => words.join("").split("").filter((l) => valueOf(l) === i + 1).length);
  return (
    <figure className="break-inside-avoid">
      <figcaption className="mb-3 text-sm font-semibold text-slate-900">Những con số trong tên</figcaption>
      <div className="flex flex-wrap gap-x-6 gap-y-3">
        {words.map((word, i) => (
          <div key={i} className="flex">
            {word.split("").map((letter, j) => (
              <span key={j} className="-ml-px w-8 border border-slate-300 text-center first:ml-0">
                <span className="block py-0.5 font-display text-xl font-semibold text-slate-900">{letter}</span>
                <span className="block border-t border-slate-300 bg-slate-50 py-0.5 text-sm text-son tabular-nums">{valueOf(letter)}</span>
              </span>
            ))}
          </div>
        ))}
      </div>
      <ol aria-label="Số lần mỗi con số xuất hiện trong tên" className="mt-5 grid w-60 grid-cols-3 border-t border-l border-slate-400">
        {counts.map((count, i) => (
          <li key={i} className={`border-r border-b border-slate-400 py-2 text-center ${count === 0 ? "bg-slate-50" : ""}`}>
            <span className={`block font-display text-3xl leading-none font-semibold ${count === 0 ? "text-slate-500" : "text-son"}`}>{i + 1}</span>
            <span className="text-xs text-slate-600">{count === 0 ? "vắng" : `${count} chữ`}</span>
          </li>
        ))}
      </ol>
      <p className="mt-2 text-xs text-slate-600">Tên đã bỏ dấu. Mỗi chữ cái ứng với một số từ 1 đến 9 theo bảng Pythagoras.</p>
    </figure>
  );
}
