/** The systems on offer and the three ways to combine them; shared by the home page and the form. */

export type EngineId = "BAZI" | "ZIWEI" | "NUMEROLOGY_PYTHAGOREAN" | "TAROT" | "ICHING" | "FENGSHUI_KUA" | "WESTERN_ASTROLOGY";
export type Mode = "all" | "one" | "pick";

/** The four systems with a full written reading come first; the rest are extras. */
export const MAIN_ENGINES: EngineId[] = ["BAZI", "ZIWEI", "NUMEROLOGY_PYTHAGOREAN", "TAROT"];
export const EXTRA_ENGINES: EngineId[] = ["ICHING", "FENGSHUI_KUA", "WESTERN_ASTROLOGY"];

export const ENGINE_OPTIONS: Record<EngineId, { label: string; blurb: string; needs: string }> = {
  BAZI: {
    label: "Bát Tự",
    blurb: "Khí chất, thế mạnh, điều lá số đang cần và mười năm bạn đang đi qua.",
    needs: "Ngày sinh. Có thêm giờ và giới tính thì luận sâu hơn.",
  },
  ZIWEI: {
    label: "Tử Vi",
    blurb: "Mười hai cung của đời sống: bản thân, công việc, tiền bạc, hôn nhân, nhà cửa.",
    needs: "Ngày sinh, giờ sinh, giới tính.",
  },
  NUMEROLOGY_PYTHAGOREAN: {
    label: "Thần số học",
    blurb: "Con số trong ngày sinh và họ tên, năm cá nhân và các đỉnh cao đời người.",
    needs: "Họ tên đầy đủ, ngày sinh.",
  },
  TAROT: {
    label: "Tarot",
    blurb: "Một câu hỏi đang vướng, nhìn qua những lá bài vừa rút.",
    needs: "Không cần thông tin cá nhân.",
  },
  ICHING: {
    label: "Kinh Dịch",
    blurb: "Gieo một quẻ cho việc đang hỏi, xem hào động và quẻ biến.",
    needs: "Không cần thông tin cá nhân.",
  },
  FENGSHUI_KUA: {
    label: "Phong Thủy Bát Trạch",
    blurb: "Cung Phi của bạn và hướng nhà hợp hay không hợp.",
    needs: "Ngày sinh, giới tính, nên có hướng nhà.",
  },
  WESTERN_ASTROLOGY: {
    label: "Chiêm tinh phương Tây",
    blurb: "Mặt Trời, Cung Mọc, các hành tinh và góc chiếu lúc bạn sinh.",
    needs: "Ngày sinh, giờ sinh, nơi sinh.",
  },
};

export const MODES: { id: Mode; label: string; blurb: string; engines: EngineId[] }[] = [
  {
    id: "all",
    label: "Xem tổng hợp",
    blurb: "Bát Tự, Tử Vi, Thần số học và Tarot cùng luận, rồi gộp thành một bài.",
    engines: MAIN_ENGINES,
  },
  { id: "one", label: "Xem một môn", blurb: "Đi sâu vào đúng một môn bạn tin.", engines: ["BAZI"] },
  { id: "pick", label: "Tự chọn môn", blurb: "Ghép vài môn với nhau, ví dụ Bát Tự với Tarot.", engines: ["BAZI", "TAROT"] },
];

/** Reads `?kieu=` and `?mon=`. Anything unrecognised falls back to the combined reading. */
export function parseSelection(kieu: unknown, mon: unknown): { mode: Mode; engines: EngineId[] } {
  if (typeof mon === "string" && Object.hasOwn(ENGINE_OPTIONS, mon)) {
    return { mode: "one", engines: [mon as EngineId] };
  }
  const mode = MODES.find((m) => m.id === kieu) ?? MODES[0];
  return { mode: mode.id, engines: mode.engines };
}
