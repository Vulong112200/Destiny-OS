/** Types and choices of the two-person pages; the shapes mirror `CompatibilityResponse` and `PartnerSearchResponse`. */

export type RelationId = "FRIEND" | "LOVER" | "SPOUSE" | "COLLEAGUE" | "MENTOR" | "CHILD" | "PARENT";

/** `them` names the other person in a sentence. */
export const RELATIONS: { id: RelationId; label: string; blurb: string; them: string }[] = [
  { id: "FRIEND", label: "Bạn bè", blurb: "Chơi có vui, có bền không", them: "người bạn" },
  { id: "LOVER", label: "Người yêu", blurb: "Hút nhau ở đâu, lệch ở đâu", them: "người yêu" },
  { id: "SPOUSE", label: "Vợ chồng", blurb: "Sống chung một nhà thì sao", them: "vợ hoặc chồng" },
  { id: "COLLEAGUE", label: "Đồng nghiệp, làm ăn", blurb: "Chia việc và chia tiền thế nào", them: "người làm cùng" },
  { id: "MENTOR", label: "Quý nhân", blurb: "Ai nâng được bạn lên", them: "quý nhân" },
  { id: "CHILD", label: "Con cái", blurb: "Hiểu con, hoặc xem năm sinh con", them: "con" },
  { id: "PARENT", label: "Cha mẹ", blurb: "Gỡ những chỗ hay va", them: "cha hoặc mẹ" },
];

export interface Aspect {
  id: string;
  system: string;
  title: string;
  first: string;
  second: string;
  outcome: string;
  lean: number;
  text: string[];
}

export interface Passage {
  title: string;
  text: string;
}

export interface CompatibilityResponse {
  result: { headline: string; summary: string; topic: string; focus: string[]; aspects: Aspect[]; missing: string[] };
  own: { name: string; readings: Passage[] }[];
}

export interface YearMatch {
  year: number;
  name: string;
  branch: string;
  aspects: Aspect[];
}

export interface PartnerSearchResponse {
  topic: string;
  traits: { title: string; value: string }[];
  readings: Passage[];
  years: YearMatch[];
}

export interface PersonInput {
  name: string;
  birthDate: string;
  birthTime: string | null;
  gender: string;
  region: string | null;
}

/** The systems present, in the order they first appear. */
export function systemsOf(aspects: Aspect[]): string[] {
  return [...new Set(aspects.map((a) => a.system))];
}

/** Aspects to read first, then the rest in their own order. */
export function focusFirst(aspects: Aspect[], focus: string[]): Aspect[] {
  return [...focus.flatMap((id) => aspects.filter((a) => a.id === id)), ...aspects.filter((a) => !focus.includes(a.id))];
}

/**
 * Years ranked by the chosen systems only. The sort is stable, so ties keep the
 * server's order. Years where a chosen system has a bad match sink below equal sums.
 */
export function rankYears(years: YearMatch[], systems: string[]): (YearMatch & { score: number })[] {
  return years
    .map((y) => {
      const own = y.aspects.filter((a) => systems.includes(a.system));
      return { ...y, aspects: own, score: own.reduce((n, a) => n + a.lean, 0) };
    })
    .sort((a, b) => b.score - a.score || worst(b) - worst(a));
}

function worst(y: YearMatch): number {
  return Math.min(0, ...y.aspects.map((a) => a.lean));
}
