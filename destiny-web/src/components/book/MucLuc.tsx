"use client";

import { useEffect, useRef, useState } from "react";

export interface TocPart {
  id: string;
  title: string;
  chapters: { id: string; title: string }[];
}

/** Contents beside the text, marking the chapter being read and keeping it in view. */
export function MucLuc({ parts }: { parts: TocPart[] }) {
  const [here, setHere] = useState<string | null>(null);
  const box = useRef<HTMLElement>(null);

  useEffect(() => {
    const targets = parts
      .flatMap((p) => p.chapters)
      .map((c) => document.getElementById(c.id))
      .filter((el) => el !== null);
    // A thin band near the top of the window: whatever crosses it is being read.
    const observer = new IntersectionObserver(
      (entries) => entries.forEach((e) => e.isIntersecting && setHere(e.target.id)),
      { rootMargin: "-20% 0px -75% 0px" },
    );
    targets.forEach((el) => observer.observe(el));
    return () => observer.disconnect();
  }, [parts]);

  useEffect(() => {
    const nav = box.current;
    const link = nav?.querySelector<HTMLElement>("[aria-current]");
    // scrollIntoView would move the page too, so only the list itself is scrolled.
    if (nav && link) nav.scrollTop = link.offsetTop - nav.clientHeight / 2;
  }, [here]);

  return (
    <nav
      ref={box}
      aria-label="Mục lục bên cạnh"
      className="relative max-h-[calc(100vh-7rem)] overflow-y-auto border border-slate-300 bg-white p-4 text-sm"
    >
      {parts.map((part) => (
        <div key={part.id} className="mb-4 last:mb-0">
          <a href={`#${part.id}`} className="font-display text-lg font-semibold text-son hover:underline">
            {part.title}
          </a>
          <ol className="mt-1 border-l border-slate-300">
            {part.chapters.map((c) => (
              <li key={c.id}>
                <a
                  href={`#${c.id}`}
                  aria-current={here === c.id ? "location" : undefined}
                  className="-ml-px block border-l-2 border-transparent py-1.5 pl-3 text-slate-700 hover:text-slate-900 aria-[current]:border-son aria-[current]:font-semibold aria-[current]:text-slate-900"
                >
                  {c.title}
                </a>
              </li>
            ))}
          </ol>
        </div>
      ))}
    </nav>
  );
}
