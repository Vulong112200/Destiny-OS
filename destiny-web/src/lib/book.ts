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
  /** The chart facts this rests on. */
  because?: string;
  /** Printed only in this system's own volume. */
  deep?: boolean;
}

export interface BookTimeline {
  engine: string;
  title: string;
  periods: { label: string; title: string; current: boolean; lean: number; text: string; deep?: string }[];
}

export interface Chapter {
  topic: string;
  number: number;
  title: string;
  /** The Tarot card this chapter is about. */
  card?: { id: string; name: string; reversed: boolean };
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
      { topic: "MUOI_NAM", title: "Mười năm tới", timeline: "Mười năm tới" },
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

/** Reading order wherever several systems stand side by side. */
export const ENGINE_ORDER = [
  "ZIWEI", "BAZI", "NUMEROLOGY_PYTHAGOREAN", "TAROT", "ICHING", "FENGSHUI_KUA", "WESTERN_ASTROLOGY",
];

/** Position in {@link ENGINE_ORDER}; a system not listed there comes last. */
export function engineRank(engine: string): number {
  const i = ENGINE_ORDER.indexOf(engine);
  return i < 0 ? ENGINE_ORDER.length : i;
}

/** Fewer written chapters than this is a leaflet; the plain layout serves it better. */
const MIN_CHAPTERS = 6;

const CHAPTER_PLANS = PLAN.flatMap((p) => p.chapters);

function sectionsOf(e: EvidenceDto): BookSection[] {
  return ((e.fact.sections ?? []) as Omit<BookSection, "engine">[]).map((s) => ({ ...s, engine: e.engine }));
}

type Periods = BookTimeline["periods"];

/** Without what only a volume prints; a timeline that is all depth goes away. */
export function briefTimelines<T extends { periods: Periods }>(timelines: T[]): T[] {
  return timelines
    .map((t) => ({ ...t, periods: t.periods.filter((p) => p.text !== "") }))
    .filter((t) => t.periods.length > 0);
}

function timelinesOf(e: EvidenceDto): BookTimeline[] {
  return ((e.fact.timelines ?? []) as Omit<BookTimeline, "engine">[]).map((t) => ({ ...t, engine: e.engine }));
}

/** With the depth joined on. */
function fullTimelinesOf(e: EvidenceDto): BookTimeline[] {
  return timelinesOf(e).map((t) => ({
    ...t,
    periods: t.periods.map((p) => ({ ...p, text: [p.text, p.deep].filter(Boolean).join("\n\n") })),
  }));
}

function chapterOf(t: BookTimeline): string {
  return CHAPTER_PLANS.find((c) => c.timeline && t.title.startsWith(c.timeline))?.topic ?? "KHAC";
}

/** Null for results stored before sections had topics, and for runs too small to fill a book. */
export function buildBook(evidence: EvidenceDto[]): BookPart[] | null {
  const readings = evidence
    .filter((e) => e.ruleId.endsWith("_READING"))
    .sort((a, b) => engineRank(a.engine) - engineRank(b.engine));
  const sections = readings.flatMap(sectionsOf).filter((s) => !s.deep);
  const timelines = briefTimelines(readings.flatMap(timelinesOf));
  if (!sections.some((s) => s.topic)) return null;

  const known = new Set(CHAPTER_PLANS.map((c) => c.topic));
  const topicOf = (s: BookSection) => (s.topic && known.has(s.topic) ? s.topic : "KHAC");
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

export interface VolumePlan {
  slug: string;
  /** Short name of the system, printed on the cover. */
  name: string;
  blurb: string;
  parts: { title: string; blurb: string; topics: string[] }[];
}

/** One book per system: its own cover, its own parts, one chapter per section. */
export const VOLUMES: Record<string, VolumePlan> = {
  ZIWEI: {
    slug: "tu-vi",
    name: "Tử Vi",
    blurb: "Mười hai cung của một đời người, đọc từ cung Mệnh đi ra.",
    parts: [
      {
        title: "Cung Mệnh",
        blurb: "Sao nào đứng ở cửa, và bạn mang theo những gì từ lúc sinh ra.",
        topics: ["CHAN_DUNG", "GOC_KHUAT", "NANG_KHIEU", "MENH_CUC", "CACH_CUC", "SAO_THEO_MENH", "VONG_SAO", "TINH_THAN", "NUA_DOI_SAU"],
      },
      {
        title: "Việc và của",
        blurb: "Bốn cung nói về nghề, tiền, chốn ở và những chuyến đi.",
        topics: ["NGHE", "LAM_CHU", "TIEN_VAO", "NHA_CUA", "RA_NGOAI"],
      },
      {
        title: "Người quanh bạn",
        blurb: "Năm cung nói về những người bạn không đi qua đời một mình.",
        topics: ["BAN_DOI", "CON_CAI", "CHA_ME", "ANH_CHI_EM", "BAN_BE"],
      },
      {
        title: "Chỗ dày, chỗ mỏng",
        blurb: "Nhìn lại cả lá số: dựa vào đâu, giữ gìn chỗ nào.",
        topics: ["SUC_BEN", "NOI_LO", "MANH_NHAT", "MONG_NHAT"],
      },
      { title: "Các chặng hạn", blurb: "Mười năm một chặng, từng năm, rồi từng tháng.", topics: ["DAI_HAN", "NAM_NAY", "MUOI_NAM", "THANG"] },
    ],
  },
  BAZI: {
    slug: "bat-tu",
    name: "Bát Tự",
    blurb: "Bốn trụ của giờ phút bạn ra đời, và điều lá số đang cần.",
    parts: [
      {
        title: "Nhật Chủ",
        blurb: "Bạn là hành nào, sinh vào mùa nào, khỏe hay mềm.",
        topics: ["CHAN_DUNG", "MUA_SINH", "SUC_LUC", "NOI_BAT", "GOC_KHUAT"],
      },
      {
        title: "Bốn trụ",
        blurb: "Năm, tháng, ngày, giờ: mỗi trụ giữ một quãng đời.",
        topics: ["NHAT_TRU", "TRU_NAM", "TRU_THANG", "TRU_GIO", "GAP_NHAU"],
      },
      {
        title: "Điều lá số có và cần",
        blurb: "Thập Thần nào nhiều, nào vắng, và hành giúp bạn cân lại.",
        topics: ["CACH_CUC", "MUOI_THAN", "HANH_VUA", "CAN_GI", "DIEU_HAU", "HY_THAN", "KY_THAN", "MAU_HUONG", "NEN_LAM"],
      },
      {
        title: "Nghề và tiền",
        blurb: "Bạn làm việc thế nào, tiền tới và đi ra sao.",
        topics: ["NGHE", "CACH_LAM", "SAI_CHO", "HOC_HANH", "TIEN_VAO", "TIEN_RA"],
      },
      {
        title: "Người bên cạnh",
        blurb: "Từ người bạn đời tới cha mẹ, con cái và người đỡ đường.",
        topics: ["BAN_DOI", "CACH_YEU", "XUNG_DOT", "NGUOI_NEN_GAN", "CHA_ME", "ANH_CHI_EM", "CON_CAI", "QUY_NHAN"],
      },
      {
        title: "Chốn ở và sức bền",
        blurb: "Nơi bạn về, nơi bạn đi, và nhịp sống giữ bạn đi được lâu.",
        topics: ["NHA_CUA", "DI_XA", "SUC_BEN"],
      },
      {
        title: "Đường vận",
        blurb: "Mười năm một chặng, từng năm, rồi từng tháng.",
        topics: ["DAI_VAN", "NAM_NAY", "MUOI_NAM", "THANG"],
      },
    ],
  },
  NUMEROLOGY_PYTHAGOREAN: {
    slug: "than-so-hoc",
    name: "Thần số học",
    blurb: "Những con số trong ngày sinh và họ tên của bạn.",
    parts: [
      { title: "Các con số của bạn", blurb: "Năm con số chính, và những số vắng mặt.", topics: ["CHAN_DUNG", "CON_SO", "GAP_NHAU", "SO_VANG"] },
      { title: "Con số trong đời thường", blurb: "Nghề, tiền và chuyện thương yêu.", topics: ["NGHE", "TIEN_VAO", "CACH_YEU"] },
      { title: "Con số theo thời gian", blurb: "Năm nay, mười năm tới, từng tháng, bốn đỉnh cao và nửa đời sau.", topics: ["NAM_NAY", "MUOI_NAM", "THANG", "DINH_CAO", "NUA_DOI_SAU", "NEN_LAM"] },
    ],
  },
  TAROT: {
    slug: "tarot",
    name: "Tarot",
    blurb: "Những lá bài bạn đã rút, đọc từng lá một.",
    parts: [{ title: "Từng lá bài", blurb: "Đọc chậm từng lá, rồi nhìn lại cả bàn.", topics: ["LA_BAI"] }],
  },
  ICHING: {
    slug: "kinh-dich",
    name: "Kinh Dịch",
    blurb: "Quẻ bạn gieo cho việc đang hỏi.",
    parts: [{ title: "Quẻ của lúc này", blurb: "Từ tình thế, tới chỗ đang động, tới việc nên làm.", topics: ["QUE"] }],
  },
  FENGSHUI_KUA: {
    slug: "bat-trach",
    name: "Bát Trạch",
    blurb: "Cung mệnh của bạn và tám hướng quanh nhà.",
    parts: [{ title: "Bạn và tám hướng", blurb: "Hướng nào hợp, hướng nào nên tránh.", topics: ["CHAN_DUNG", "NHA_CUA", "MAU_HUONG"] }],
  },
  WESTERN_ASTROLOGY: {
    slug: "chiem-tinh",
    name: "Chiêm tinh",
    blurb: "Bầu trời đúng lúc bạn sinh ra.",
    parts: [
      {
        title: "Mặt Trời, Mặt Trăng, Cung Mọc",
        blurb: "Bạn là ai, điều gì làm bạn yên, và người ta thấy gì trước.",
        topics: ["CHAN_DUNG", "MAT_TRANG", "CUNG_MOC", "NGUYEN_TO"],
      },
      {
        title: "Nghĩ, yêu, làm",
        blurb: "Ba hành tinh đi nhanh và con đường ngoài đời.",
        topics: ["SAO_THUY", "CACH_YEU", "SAO_HOA", "NGHE"],
      },
      {
        title: "Những hành tinh đi chậm",
        blurb: "Chỗ được nâng, chỗ phải học, chỗ khác người và chỗ hay mơ.",
        topics: ["SAO_MOC", "SAO_THO", "SAO_THIEN_VUONG", "SAO_HAI_VUONG"],
      },
      { title: "Mười hai Nhà", blurb: "Từng góc đời, mỗi góc một cung.", topics: ["CAC_NHA"] },
      { title: "Các góc chiếu", blurb: "Hành tinh nào nói chuyện với hành tinh nào.", topics: ["GOC_HOP", "GOC_THUAN", "GOC_CANG"] },
    ],
  },
};

/** The systems that took part in a run and have a volume, in reading order. */
export function volumeEngines(evidence: EvidenceDto[]): string[] {
  const ran = new Set(evidence.map((e) => e.engine));
  return ENGINE_ORDER.filter((id) => ran.has(id));
}

export function engineOfSlug(slug: string): string | undefined {
  return Object.keys(VOLUMES).find((id) => VOLUMES[id].slug === slug);
}

const CARD_AREAS = [
  ["career", "CAREER", "Trong công việc"],
  ["finance", "FINANCE", "Trong chuyện tiền"],
  ["relationship", "RELATIONSHIP", "Trong tình cảm"],
  ["decision", "DECISION", "Nếu đang phải quyết định"],
] as const;

type Draft = Omit<Chapter, "number">;

/**
 * One chapter per card with everything written about it. The engine's own
 * digests by area repeat these same texts, so they are left out here.
 */
function tarotChapters(evidence: EvidenceDto[], sections: BookSection[]): Draft[] {
  const draws = evidence.filter((e) => e.ruleId === "TAROT_SEEDED_DRAW");
  const chapters: Draft[] = sections
    .filter((s) => s.dimension === "OTHER")
    .map((s) => {
      const draw = draws.find((d) => {
        const general = (d.fact.meaning as Record<string, unknown> | undefined)?.general;
        return typeof general === "string" && s.text.endsWith(general);
      });
      const areas = CARD_AREAS.flatMap(([key, dimension, title]) => {
        const text = (draw?.fact.meaning as Record<string, unknown> | undefined)?.[key];
        return typeof text === "string" && text !== "" ? [{ engine: s.engine, title, dimension, text }] : [];
      });
      return {
        topic: "LA_BAI",
        title: s.title,
        sections: [s, ...areas],
        timelines: [],
        card: draw && {
          id: String(draw.fact.cardId),
          name: String(draw.fact.cardName),
          reversed: draw.fact.orientation === "REVERSED",
        },
      };
    });
  const everyCardFound = chapters.filter((c) => c.card).length === draws.length && draws.length > 0;
  return everyCardFound ? chapters : sections.map(chapterFrom);
}

/** What the volume adds to a palace is printed inside that palace's chapter. */
function palaceChapters(sections: BookSection[]): Draft[] {
  const chapters: Draft[] = [];
  for (const s of sections) {
    const home = s.deep && chapters.find((c) => c.topic === s.topic);
    if (home) home.sections.push(s);
    else chapters.push(chapterFrom(s));
  }
  return chapters;
}

function chapterFrom(section: BookSection): Draft {
  const plan = CHAPTER_PLANS.find((c) => c.topic === section.topic);
  return {
    topic: section.topic ?? "KHAC",
    title: section.title,
    palace: section.engine === "ZIWEI" ? plan?.palace : undefined,
    sections: [section],
    timelines: [],
  };
}

/** The volume of one system. Empty when that system computed a chart but wrote no reading. */
export function buildVolume(evidence: EvidenceDto[], engine: string): BookPart[] {
  const own = evidence.filter((e) => e.engine === engine);
  const readings = own.filter((e) => e.ruleId.endsWith("_READING"));
  const sections = readings.flatMap(sectionsOf);
  const chapters: Draft[] = [
    ...(engine === "TAROT" ? tarotChapters(own, sections) : engine === "ZIWEI" ? palaceChapters(sections) : sections.map(chapterFrom)),
    ...readings.flatMap(fullTimelinesOf).map((t) => ({ topic: chapterOf(t), title: t.title, sections: [], timelines: [t] })),
  ];

  const plans = VOLUMES[engine].parts;
  const planned = new Set(plans.flatMap((p) => p.topics));
  let number = 0;
  return [
    ...plans.map((p) => ({ ...p, own: p.topics.flatMap((t) => chapters.filter((c) => c.topic === t)) })),
    // Results stored before sections had topics land here whole.
    { title: "Bài luận", blurb: "Những phần chưa xếp vào mục nào.", own: chapters.filter((c) => !planned.has(c.topic)) },
  ]
    .filter((p) => p.own.length > 0)
    .map((p, i) => ({
      id: `phan-${i + 1}`,
      numeral: ["I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"][i],
      title: p.title,
      blurb: p.blurb,
      chapters: p.own.map((c) => ({ ...c, number: (number += 1) })),
    }));
}

/** Vietnamese words are written apart, so counting the gaps counts the words. */
export function wordCount(parts: BookPart[]): number {
  return parts
    .flatMap((p) => p.chapters)
    .flatMap((c) => [...c.sections.map((s) => s.text), ...c.timelines.flatMap((t) => t.periods.map((p) => p.text))])
    .reduce((n, text) => n + text.split(/\s+/).filter(Boolean).length, 0);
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

export interface Pinnacle {
  order: number;
  value: number;
  ages: string;
  current: boolean;
}

/**
 * The four numerology pinnacles in order, read from the headings the engine writes
 * ("Đỉnh cao thứ 2, số 7 (29 đến 37 tuổi)"), so stored results get the drawing too.
 * Null unless all four are there.
 */
export function pinnaclesOf(evidence: EvidenceDto[]): Pinnacle[] | null {
  const found = evidence
    .filter((e) => e.ruleId === "NUMEROLOGY_PYTHAGOREAN_READING")
    .flatMap(sectionsOf)
    .flatMap((s) => [
      { line: s.title, current: true },
      ...s.text.split("\n").map((line) => ({ line, current: false })),
    ])
    .flatMap(({ line, current }) => {
      const m = /^Đỉnh cao thứ (\d), số (\d+) \(([^)]+)\)/.exec(line);
      return m ? [{ order: Number(m[1]), value: Number(m[2]), ages: m[3], current }] : [];
    })
    .sort((a, b) => a.order - b.order);
  return found.map((p) => p.order).join() === "1,2,3,4" ? found : null;
}
