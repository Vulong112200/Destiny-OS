import Image from "next/image";
import type { Tranh } from "@/lib/tranh";

/** An old picture with its caption and the page it came from. */
export function TranhCo({ tranh, first = false }: { tranh: Tranh; first?: boolean }) {
  return (
    <figure className="mx-auto w-fit max-w-full break-inside-avoid text-center">
      <Image
        src={tranh.src}
        width={tranh.width}
        height={tranh.height}
        alt={tranh.alt}
        sizes="(min-width: 1024px) 44rem, 100vw"
        priority={first}
        // Eager even below the fold: a lazy picture is missing from a printed volume.
        loading={first ? undefined : "eager"}
        className="mx-auto h-auto max-h-[34rem] w-auto max-w-full border border-slate-400 bg-white p-1.5 shadow-md print:max-h-[16cm] print:shadow-none"
      />
      <figcaption className="mx-auto mt-3 max-w-prose font-doc text-sm text-slate-600 italic">
        {tranh.caption}{" "}
        <a href={tranh.source} target="_blank" rel="noreferrer" className="underline underline-offset-2 hover:text-slate-900 print:hidden">
          Nguồn ảnh
        </a>
      </figcaption>
    </figure>
  );
}
