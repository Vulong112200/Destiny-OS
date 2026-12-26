/** The traditional layout: twelve fixed branches around the edge of a 4×4 square (row / column). */
export const PLACE: Record<string, string> = {
  "Tỵ": "1 / 1", "Ngọ": "1 / 2", "Mùi": "1 / 3", "Thân": "1 / 4",
  "Thìn": "2 / 1", "Dậu": "2 / 4",
  "Mão": "3 / 1", "Tuất": "3 / 4",
  "Dần": "4 / 1", "Sửu": "4 / 2", "Tý": "4 / 3", "Hợi": "4 / 4",
};

/** Clockwise from Tý; the four palaces read together sit 0, 4, 6 and 8 steps apart. */
export const RING = ["Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"];

/** "09:30" as "Tỵ". Giờ Tý runs from 23:00 to 1:00. */
export function hourName(time: string): string {
  return RING[Math.floor((Number(time.slice(0, 2)) + 1) / 2) % 12];
}

/** The three palaces that face this one. */
export function facingOf<T extends { branch: string }>(cells: T[], branch: string): T[] {
  return [4, 6, 8].map((step) => cells.find((c) => c.branch === RING[(RING.indexOf(branch) + step) % 12])!);
}
