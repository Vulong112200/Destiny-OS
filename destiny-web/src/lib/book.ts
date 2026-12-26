import type { EvidenceDto } from "./types";

/**
 * Binds the readings of every system into one book about a life: five parts,
 * each chapter gathering what all systems say about one matter.
 *
 * Every engine tags its sections with a `topic`; this file only decides the
 * order and the headings. Nothing is dropped: a section whose topic is not
 * listed here goes to the last chapter, "Những điều khác".
 */
export interface BookSection {
  engine: string;
  topic?: string;
  title: string;
  dimension: string;
  /** Paragraphs separated by a blank line. */
  text: string;
  close?: string;
}

export interface BookTimeline {
  engine: string;
  title: string;
  periods: { label: string; title: string; current: boolean; lean: number; text: string }[];
}

export interface Chapter {
  topic: string;
  number: number;
  title: string;
  /** The Tử Vi palace this chapter is about, for the small chart beside it. */
  palace?: string;
  /** Text that belongs to the book rather than to any system. */
  note?: string;
  sections: BookSection[];
  timelines: BookTimeline[];
}

export interface BookPart {
  id: string;
  numeral: string;
  title: string;
  blurb: string;
  chapters: Chapter[];
}

interface ChapterPlan {
  topic: string;
  title: string;
  palace?: string;
  note?: string;
  /** Start of the timeline titles that belong here. */
  timeline?: string;
}

const PLAN: { numeral: string; title: string; blurb: string; chapters: ChapterPlan[] }[] = [
  {
    numeral: "I",
    title: "Gốc rễ",
    blurb: "Bạn là ai trước khi đời gọi bạn bằng nghề nghiệp hay vai vế.",
    chapters: [
      { topic: "CHAN_DUNG", title: "Chân dung của bạn", palace: "Mệnh" },
      { topic: "MUA_SINH", title: "Mùa bạn sinh ra" },
      { topic: "SUC_LUC", title: "Cái tôi mạnh hay mềm" },
      { topic: "NOI_BAT", title: "Nét nổi bật nhất" },
      { topic: "GOC_KHUAT", title: "Góc khuất ít ai thấy" },
      { topic: "NANG_KHIEU", title: "Năng khiếu trời cho" },
      { topic: "MENH_CUC", title: "Bạn và hoàn cảnh, ai nâng ai" },
      { topic: "CACH_CUC", title: "Cách cục của lá số" },
      { topic: "SAO_THEO_MENH", title: "Những sao đi cùng bạn" },
      { topic: "CON_SO", title: "Những con số trong tên và ngày sinh" },
      { topic: "SO_VANG", title: "Những con số vắng mặt" },
      { topic: "TINH_THAN", title: "Đời sống bên trong", palace: "Phúc Đức" },
      { topic: "NOI_LO", title: "Nỗi lo đi theo bạn" },
      { topic: "NUA_DOI_SAU", title: "Nửa đời sau" },
    ],
  },
  {
    numeral: "II",
    title: "Thân thế",
    blurb: "Nghề nghiệp, tiền bạc, mái nhà và những con đường bạn đi.",
    chapters: [
      { topic: "NGHE", title: "Nghề hợp với bạn", palace: "Quan Lộc" },
      { topic: "CACH_LAM", title: "Cách bạn làm việc" },
      { topic: "LAM_CHU", title: "Làm thuê hay làm chủ" },
      { topic: "SAI_CHO", title: "Dấu hiệu bạn đang ở sai chỗ" },
      { topic: "TIEN_VAO", title: "Tiền tới với bạn bằng đường nào", palace: "Tài Bạch" },
      { topic: "TIEN_RA", title: "Tiền rời đi bằng đường nào" },
      { topic: "NHA_CUA", title: "Nhà cửa và chốn ở", palace: "Điền Trạch" },
      { topic: "RA_NGOAI", title: "Khi bạn bước ra ngoài", palace: "Thiên Di" },
      { topic: "BAN_BE", title: "Bạn bè và đồng nghiệp", palace: "Nô Bộc" },
    ],
  },
  {
    numeral: "III",
    title: "Nhân hòa",
    blurb: "Những người đi cùng bạn, và cách bạn đi cùng họ.",
    chapters: [
      { topic: "CHA_ME", title: "Cha mẹ và người trên", palace: "Phụ Mẫu" },
      { topic: "ANH_CHI_EM", title: "Anh chị em", palace: "Huynh Đệ" },
      { topic: "BAN_DOI", title: "Người bạn đời", palace: "Phu Thê" },
      { topic: "CACH_YEU", title: "Cách bạn yêu" },
      { topic: "XUNG_DOT", title: "Chuyện hay cãi đi cãi lại" },
      { topic: "CON_CAI", title: "Con cái và những gì bạn tạo ra", palace: "Tử Tức" },
      { topic: "NGUOI_NEN_GAN", title: "Người bạn nên ở gần" },
    ],
  },
  {
    numeral: "IV",
    title: "Thiên thời",
    blurb: "Lúc nào nên đi, lúc nào nên giữ.",
    chapters: [
      { topic: "SUC_BEN", title: "Sức bền để đi đường dài", palace: "Tật Ách" },
      {
        topic: "DUONG_VAN",
        title: "Đường vận cả đời",
        note: "Nhìn xa một lần trước khi đọc từng chặng. Đường đi lên là chặng thuận, đi xuống là chặng cần giữ. Chặng cần giữ không phải chặng xấu, nó là lúc nên đi chậm và ôm ít việc hơn.",
      },
      { topic: "DAI_HAN", title: "Mười năm một chặng, theo Tử Vi", timeline: "Đại Hạn" },
      { topic: "DAI_VAN", title: "Mười năm một chặng, theo Bát Tự", timeline: "Đại Vận" },
      { topic: "DINH_CAO", title: "Đỉnh cao bạn đang đi qua" },
      { topic: "NAM_NAY", title: "Năm nay" },
      { topic: "THANG", title: "Mười hai tháng", timeline: "Mười hai tháng" },
    ],
  },
  {
    numeral: "V",
    title: "Đúc kết",
    blurb: "Gấp sách lại, mang theo vài điều.",
    chapters: [
      { topic: "CAN_GI", title: "Điều lá số đang cần" },
      { topic: "MAU_HUONG", title: "Màu, hướng và giờ hợp với bạn" },
      { topic: "MANH_NHAT", title: "Chỗ dày nhất của lá số" },
      { topic: "MONG_NHAT", title: "Chỗ mỏng nhất của lá số" },
      { topic: "NEN_LAM", title: "Việc nên làm" },
      { topic: "QUE", title: "Quẻ của lúc này" },
      { topic: "LA_BAI", title: "Những lá bài của lúc này" },
      { topic: "KHAC", title: "Những điều khác" },
      {
        topic: "CAM_TAY",
        title: "Trang cầm tay",
        note: "Nếu chỉ nhớ được một trang, hãy nhớ trang này.",
      },
      {
        topic: "KHONG_QUYET",
        title: "Điều lá số không quyết thay bạn",
        note:
          "Lá số kể về thời tiết, không cầm lái. Hai người sinh cùng một giờ vẫn sống hai cuộc đời khác nhau, vì mỗi sáng họ chọn khác nhau.\n\n" +
          "Chuyện sức khỏe thì hỏi bác sĩ, chuyện giấy tờ thì hỏi người rành luật, chuyện tiền lớn thì tính bằng sổ sách. Cuốn này chỉ giúp bạn nhìn mình kỹ hơn một chút trước khi quyết.",
      },
      {
        topic: "LOI_KHEP",
        title: "Lời khép",
        note:
          "Có đoạn bạn đọc và gật đầu, có đoạn bạn thấy không phải mình. Giữ lại đoạn đầu, bỏ qua đoạn sau, thế là đọc đúng cách.\n\n" +
          "Chọn một việc nhỏ trong những trang vừa rồi và làm trong tuần này. Một việc làm được đáng giá hơn bốn mươi điều đọc xong.",
      },
    ],
  },
];

const ENGINE_ORDER = ["ZIWEI", "BAZI", "NUMEROLOGY_PYTHAGOREAN", "TAROT", "ICHING", "FENGSHUI_KUA"];

/** Fewer written chapters than this is a leaflet; the plain layout serves it better. */
const MIN_CHAPTERS = 6;

/** Null for results stored before sections had topics, and for runs too small to fill a book. */
export function buildBook(evidence: EvidenceDto[]): BookPart[] | null {
  const readings = evidence
    .filter((e) => e.ruleId.endsWith("_READING"))
    .sort((a, b) => ENGINE_ORDER.indexOf(a.engine) - ENGINE_ORDER.indexOf(b.engine));
  const sections = readings.flatMap((e) =>
    ((e.fact.sections ?? []) as Omit<BookSection, "engine">[]).map((s) => ({ ...s, engine: e.engine })),
  );
  const timelines = readings.flatMap((e) =>
    ((e.fact.timelines ?? []) as Omit<BookTimeline, "engine">[]).map((t) => ({ ...t, engine: e.engine })),
  );
  if (!sections.some((s) => s.topic)) return null;

  const plans = PLAN.flatMap((p) => p.chapters);
  const known = new Set(plans.map((c) => c.topic));
  const topicOf = (s: BookSection) => (s.topic && known.has(s.topic) ? s.topic : "KHAC");
  const chapterOf = (t: BookTimeline) =>
    plans.find((c) => c.timeline && t.title.startsWith(c.timeline))?.topic ?? "KHAC";
  const decades = timelines.filter((t) => ["DAI_HAN", "DAI_VAN"].includes(chapterOf(t)));

  let number = 0;
  let written = 0;
  const parts = PLAN.map(({ numeral, title, blurb, chapters }) => ({
    id: `phan-${numeral}`,
    numeral,
    title,
    blurb,
    chapters: chapters.flatMap(({ topic, title: chapterTitle, palace, note }) => {
      const own = sections.filter((s) => topicOf(s) === topic);
      const time = topic === "DUONG_VAN" ? decades : timelines.filter((t) => chapterOf(t) === topic);
      const filled = own.length > 0 || time.length > 0;
      if (!filled && (!note || topic === "DUONG_VAN")) return [];
      if (filled) written += 1;
      number += 1;
      return [{ topic, number, title: chapterTitle, palace, note, sections: own, timelines: time }];
    }),
  }));
  return written < MIN_CHAPTERS ? null : parts.filter((p) => p.chapters.length > 0);
}

/** The closing lines of the whole book, for the page to keep. */
export function closingLines(parts: BookPart[]): { chapter: string; line: string }[] {
  return parts.flatMap((p) =>
    p.chapters.flatMap((c) => c.sections.flatMap((s) => (s.close ? [{ chapter: c.title, line: s.close }] : []))),
  );
}

/** The first sentence, when it is short enough to stand alone as an opening line, and the rest. */
export function splitOpening(text: string): { opening: string | null; rest: string } {
  const match = /^([^\n]{12,170}?[.!?]"?)(?:\s+|$)/.exec(text);
  // A card name ("Knight of Cups (ngược).") is a label, not a sentence anyone would open with.
  const spoken = match && /[^\x00-\x7F]/.test(match[1].replace("(ngược)", ""));
  return spoken ? { opening: match[1], rest: text.slice(match[0].length) } : { opening: null, rest: text };
}
