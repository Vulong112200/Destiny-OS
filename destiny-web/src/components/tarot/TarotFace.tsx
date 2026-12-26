import Image from "next/image";
import { tarotCardImagePath, tarotCardNameVi } from "@/lib/tarotCards";

/** One card, face up and still: for a chapter about it, and for paper. */
export function TarotFace({
  card,
  plain = false,
}: {
  card: { id: string; name: string; reversed: boolean };
  /** Leaves the name off, where something beside the picture already says it. */
  plain?: boolean;
}) {
  const name = `${tarotCardNameVi(card.id, card.name)}${card.reversed ? " (ngược)" : ""}`;
  return (
    <figure className="break-inside-avoid">
      {/* Eager: a lazy picture that was never scrolled to prints as a blank. */}
      <Image
        src={tarotCardImagePath(card.id)}
        alt=""
        width={330}
        height={554}
        loading="eager"
        className={`h-auto w-full border border-slate-300 ${card.reversed ? "rotate-180" : ""}`}
      />
      {!plain && <figcaption className="mt-2 text-center font-sans text-xs text-slate-600">{name}</figcaption>}
    </figure>
  );
}
