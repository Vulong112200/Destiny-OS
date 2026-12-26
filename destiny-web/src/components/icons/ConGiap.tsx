import { RING } from "@/lib/laSo";

/** The twelve animals of the branches, one line drawing each, drawn for this project on a 64×64 grid. */
const ANIMALS: Record<string, { name: string; d: string }> = {
  RAT: { name: "chuột", d: "M10 44c0-12 10-20 22-20 8 0 14 4 20 12l4 6c-4 4-10 5-16 5H18c-5 0-8-1-8-3zM34 25a7 7 0 1 1 11 5M46 37h.1M10 44c-6 2-7 10 2 11 8 1 18-2 28 0M24 47l-2 5M40 47l2 5M56 41l5-3M56 43l5 1" },
  OX: { name: "trâu", d: "M20 24C10 24 5 16 7 8c4 6 9 8 15 9M44 24c10 0 15-8 13-16-4 6-9 8-15 9M22 17h20c4 8 3 16 0 24-1 8-3 14-10 14s-9-6-10-14c-3-8-4-16 0-24zM20 26l-9 2 8 5M44 26l9 2-8 5M27 29h.1M37 29h.1M25 44c4-3 10-3 14 0M29 48h.1M35 48h.1" },
  TIGER: { name: "hổ", d: "M16 20c-4-8 4-12 9-7M48 20c4-8-4-12-9-7M25 13c4-2 10-2 14 0 9 3 13 10 13 19 0 13-9 22-20 22s-20-9-20-22c0-9 4-16 13-19zM28 18h8M29 22h6M32 18v7M24 31h.1M40 31h.1M29 38h6l-3 3zM32 41c0 5-7 6-9 3M32 41c0 5 7 6 9 3M13 34l7 1M14 40l7-1M51 34l-7 1M50 40l-7-1" },
  RABBIT: { name: "mèo", d: "M15 28L14 9l12 9c4-1 8-1 12 0l12-9-1 19c3 5 3 10 1 14-3 7-10 11-18 11s-15-4-18-11c-2-4-2-9 1-14zM24 32v3M40 32v3M30 40h4l-2 2zM32 42c-1 4-5 4-7 2M32 42c1 4 5 4 7 2M6 36l12 2M6 44l12-2M58 36l-12 2M58 44l-12-2" },
  DRAGON: { name: "rồng", d: "M58 30l-10-6-8-2-4-10 0 8-8-8 2 9c-9 2-13 8-12 15 1 8 9 10 9 15 0 6-9 7-17 3M58 30c-2 6-8 7-14 6l-6 0c-4 1-4 5-1 8 6 6 4 14-4 15-9 2-19-1-27-5M42 27h.1M56 29c4-1 5-4 4-7M50 36l3 5M44 36l1 6M18 34l-7-2 6 8-7 1M55 28h.1" },
  SNAKE: { name: "rắn", d: "M44 10c8-1 13 3 13 8 0 4-5 6-11 6-9 0-14 3-14 8 0 6 18 4 18 13 0 8-12 11-24 11-9 0-19-2-19-8 0-5 8-6 14-5 5 1 5 5 1 5M44 10c-14 0-24 8-24 19 0 8 7 12 14 14M50 16h.1M57 18l5 1M61 17v4" },
  HORSE: { name: "ngựa", d: "M34 8l3 8c8 5 12 13 15 21 1 4-2 7-6 6l-10-7c0 8 3 12 7 20M34 8l-6 7C16 20 11 32 11 56M40 25h.1M48 38h.1M28 15c-3 2-3 5-1 7-5 1-6 5-4 8-5 1-6 5-3 9-5 2-5 6-2 9" },
  GOAT: { name: "dê", d: "M24 20C14 22 8 16 9 8c6-1 14 3 17 10M40 20c10 2 16-4 15-12-6-1-14 3-17 10M24 20c4-3 12-3 16 0 3 7 2 15-1 22-2 5-4 7-7 7s-5-2-7-7c-3-7-4-15-1-22zM22 26l-9 3 9 4M42 26l9 3-9 4M27 30h.1M37 30h.1M29 42h6M29 49c0 5 1 7 3 10 2-3 3-5 3-10" },
  MONKEY: { name: "khỉ", d: "M32 8c11 0 18 8 18 19 0 6-2 9-5 13-2 8-7 13-13 13s-11-5-13-13c-3-4-5-7-5-13C14 16 21 8 32 8zM14 24c-6-2-10 2-9 7s6 7 11 5M50 24c6-2 10 2 9 7s-6 7-11 5M32 22c-4-5-13-4-13 3 0 5 4 7 4 11 0 8 4 12 9 12s9-4 9-12c0-4 4-6 4-11 0-7-9-8-13-3zM26 28h.1M38 28h.1M30 35h.1M34 35h.1M27 41c3 3 7 3 10 0" },
  ROOSTER: { name: "gà", d: "M20 18c-1-4 1-7 4-8 1-3 5-3 6 0 3-1 5 1 4 4M20 18l-9 3 8 4M20 18c4-5 12-5 14 1 2 8 6 10 11 7 3-9 9-13 15-10-3 3-3 6-2 9 2 14-8 24-20 24-11 0-18-7-18-16 0-5 1-9-1-15zM26 20h.1M19 25c-3 4-1 8 2 8M30 34c4 7 13 8 18 2M33 49v8M41 49v8M29 57h8M38 57h8" },
  DOG: { name: "chó", d: "M21 14c7-3 15-3 22 0 4 6 5 12 4 19 0 4-4 6-5 10-2 6-5 10-10 10s-8-4-10-10c-1-4-5-6-5-10-1-7 0-13 4-19zM21 14c-9-3-14 4-14 14 0 7 6 10 10 5M43 14c9-3 14 4 14 14 0 7-6 10-10 5M26 27h.1M38 27h.1M28 37h8l-4 4zM32 41v4M27 46c3 2 7 2 10 0" },
  PIG: { name: "lợn", d: "M18 20L12 9l13 5c5-1 9-1 14 0l13-5-6 11c5 5 7 10 7 16 0 11-9 18-21 18S11 47 11 36c0-6 2-11 7-16zM32 32c6 0 9 3 9 7s-3 7-9 7-9-3-9-7 3-7 9-7zM29 38v3M35 38v3M23 28h.1M41 28h.1" },
};

/** The branch in a year name such as "Canh Ngọ". */
export function branchOfYear(name: string): string {
  return Object.keys(ANIMALS)[RING.indexOf(name.split(" ")[1])] ?? "";
}

export function animalName(branch: string): string {
  return ANIMALS[branch]?.name ?? "";
}

export function ConGiap({ branch, className }: { branch: string; className?: string }) {
  const animal = ANIMALS[branch];
  if (!animal) return null;
  return (
    <svg
      viewBox="0 0 64 64"
      aria-hidden
      className={className}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.6"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      {/* The round caps turn the zero-length strokes into eyes. */}
      <path d={animal.d} />
    </svg>
  );
}
