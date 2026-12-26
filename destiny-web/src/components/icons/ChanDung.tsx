/**
 * One line drawing per chính tinh and per Nhật Chủ, drawn for this project.
 * Paths sit on a 64×64 grid and take the colour of the text around them.
 */
interface Figure {
  name: string;
  epithet: string;
  line: string;
  d: string;
}

const STAR_FIGURES: Record<string, Figure> = {
  "Tử Vi": {
    name: "Tử Vi", epithet: "Người giữ trục", line: "Đứng yên một chỗ mà cả bầu trời xoay quanh.",
    d: "M32 6l4 14 14-4-10 11 12 9-15 0-5 15-5-15-15 0 12-9-10-11 14 4zM14 58h36M20 52h24",
  },
  "Liêm Trinh": {
    name: "Liêm Trinh", epithet: "Ngọn lửa có vạch kẻ", line: "Nóng, thẳng, và biết rõ đâu là giới hạn.",
    d: "M32 6c3 10 14 15 14 28a14 14 0 0 1-28 0c0-7 5-9 6-16 4 2 5 5 5 8 4-5 5-12 3-20zM32 32c4 5 6 7 6 11a6 6 0 0 1-12 0c0-4 3-6 6-11zM12 56h40",
  },
  "Thiên Đồng": {
    name: "Thiên Đồng", epithet: "Dòng nước hiền", line: "Mềm đến mức không ai nỡ giận lâu.",
    d: "M32 12c7 6 9 13 9 20 0 5-4 8-9 8s-9-3-9-8c0-7 2-14 9-20zM23 26c-7-1-12 0-16 3 3 8 9 11 17 11M41 26c7-1 12 0 16 3-3 8-9 11-17 11M8 50q6-5 12 0t12 0 12 0 12 0",
  },
  "Vũ Khúc": {
    name: "Vũ Khúc", epithet: "Đồng tiền thép", line: "Nói ít, làm chắc, đếm đủ.",
    d: "M32 10a22 22 0 1 0 0 44 22 22 0 1 0 0-44zM32 15a17 17 0 1 0 0 34 17 17 0 1 0 0-34zM25 25h14v14h-14zM32 18v4M32 42v4M18 32h4M42 32h4",
  },
  "Thái Dương": {
    name: "Thái Dương", epithet: "Người thắp sáng", line: "Cho đi trước, rồi mới nhớ tới mình.",
    d: "M32 20a12 12 0 1 0 0 24 12 12 0 1 0 0-24zM32 6v8M32 50v8M6 32h8M50 32h8M13.6 13.6l5.7 5.7M44.7 44.7l5.7 5.7M50.4 13.6l-5.7 5.7M19.3 44.7l-5.7 5.7",
  },
  "Thiên Cơ": {
    name: "Thiên Cơ", epithet: "Bộ óc xoay", line: "Thấy đường vòng trước khi thấy bức tường.",
    d: "M32 10a22 22 0 1 0 0 44 22 22 0 1 0 0-44zM10 32h44M32 10c-9 6-12 13-12 22s3 16 12 22M32 10c9 6 12 13 12 22s-3 16-12 22M15 19c10 5 24 5 34 0M15 45c10-5 24-5 34 0M32 54v6M24 60h16",
  },
  "Thiên Phủ": {
    name: "Thiên Phủ", epithet: "Kho đầy", line: "Có bạn ở đó, người ta biết trong nhà còn gạo.",
    d: "M8 28l24-16 24 16zM13 28v26h38V28M8 54h48M26 54V38h12v16M19 34h4M41 34h4M32 12V6",
  },
  "Thái Âm": {
    name: "Thái Âm", epithet: "Vầng trăng trên nước", line: "Không gọi ai, mà ai cũng ngẩng lên.",
    d: "M38 8a18 18 0 1 0 8 30A20 20 0 0 1 38 8zM8 50q6-4 12 0t12 0 12 0 12 0M16 57q5-3 10 0t10 0 10 0",
  },
  "Tham Lang": {
    name: "Tham Lang", epithet: "Cành đào giữa hội", line: "Đi tới đâu, chỗ đó có tiếng cười.",
    d: "M32 26a6 6 0 1 0 0 12 6 6 0 1 0 0-12zM32 26c-6-5-6-14 0-18 6 4 6 13 0 18zM38 30c4-7 12-9 18-4-2 7-10 10-17 7zM36 37c7 2 12 9 9 16-7 1-13-6-13-14zM28 37c-7 2-12 9-9 16 7 1 13-6 13-14zM26 30c-4-7-12-9-18-4 2 7 10 10 17 7z",
  },
  "Cự Môn": {
    name: "Cự Môn", epithet: "Cánh cửa hay hỏi", line: "Nghe câu chuyện, và nghe cả chỗ hở của nó.",
    d: "M10 56V14h44v42M6 14h52M10 8h44M18 56V22h28v34M32 22v34M28 38v4M36 38v4M6 56h52",
  },
  "Thiên Tướng": {
    name: "Thiên Tướng", epithet: "Người giữ ấn", line: "Đồ quan trọng, người ta gửi cho bạn.",
    d: "M26 8h12v8c0 4 6 6 6 12H20c0-6 6-8 6-12zM14 28h36v12H14zM18 40v6h28v-6M20 54h24M24 34h16",
  },
  "Thiên Lương": {
    name: "Thiên Lương", epithet: "Tán che", line: "Mưa nắng gì, vẫn có người đứng nhờ dưới bóng bạn.",
    d: "M8 30c2-14 12-20 24-20s22 6 24 20c-4-4-8-4-12 0-4-4-8-4-12 0-4-4-8-4-12 0-4-4-8-4-12 0zM32 10V5M32 30v24M24 58h16M10 32v6M54 32v6",
  },
  "Thất Sát": {
    name: "Thất Sát", epithet: "Lưỡi gươm đi trước", line: "Quyết xong rồi mới báo.",
    d: "M32 4l5 8v28H27V12zM32 12v28M18 40h28M20 44h24M29 44v12h6V44M28 60h8",
  },
  "Phá Quân": {
    name: "Phá Quân", epithet: "Con sóng mở bờ", line: "Bức tường nào cũng đáng thử gõ một lần.",
    d: "M6 48c10 0 12-6 14-16C23 18 34 10 48 14c-6 2-8 6-7 10 6-2 12 0 15 5-6-1-10 1-11 5-2 8-9 14-19 14zM6 56q7-4 13 0t13 0 13 0 13 0M30 30c2-5 6-8 11-9",
  },
};

const STEM_FIGURES: Record<string, Figure> = {
  GIAP: {
    name: "Giáp Mộc", epithet: "Cây lớn giữa trời", line: "Đã mọc hướng nào thì khó uốn sang hướng khác.",
    d: "M32 58V26M32 40l-10-8M32 36l10-8M20 32a10 10 0 0 1-4-18 12 12 0 0 1 16-8 12 12 0 0 1 16 8 10 10 0 0 1-4 18M22 58h20",
  },
  AT: {
    name: "Ất Mộc", epithet: "Dây leo tìm nắng", line: "Tường nào cũng có khe, và bạn luôn tìm ra.",
    d: "M20 60c0-12 20-12 20-24S22 26 26 14c1-4 5-7 9-6M39 42c6-4 12-3 15 1-5 4-11 4-15-1zM26 28c-7-4-13-2-16 2 5 5 12 4 16-2zM33 18c4-5 10-6 15-3-3 5-10 7-15 3zM26 50c-6-3-11-1-14 2 5 4 11 3 14-2z",
  },
  BINH: {
    name: "Bính Hỏa", epithet: "Mặt trời lên", line: "Vui hay giận đều hiện ra mặt.",
    d: "M16 42a16 16 0 0 1 32 0M6 42h52M12 50h40M20 58h24M32 18V8M14 26l-6-6M50 26l6-6",
  },
  DINH: {
    name: "Đinh Hỏa", epithet: "Ngọn đèn trong phòng", line: "Ngồi gần thì ấm, và nhìn rõ từng nét chữ.",
    d: "M32 10c4 6 7 9 7 14a7 7 0 0 1-14 0c0-5 3-8 7-14zM32 31v5M18 36h28c0 7-6 11-14 11s-14-4-14-11zM32 47v7M22 58h20M24 54h16",
  },
  MAU: {
    name: "Mậu Thổ", epithet: "Dãy núi yên", line: "Chuyện ầm ĩ tới tai bạn cũng lắng đi vài phần.",
    d: "M4 54l18-34 10 16 8-12 20 30zM16 31l6 4 5-5M35 32l5 3 5-4M12 12h10M44 12h8",
  },
  KY: {
    name: "Kỷ Thổ", epithet: "Thửa ruộng nuôi người", line: "Chẳng nổi bật, mà cả nhà sống nhờ nó.",
    d: "M6 34h52v22H6zM6 41h52M6 48h52M20 34c-1-10-6-13-11-14 0 8 4 12 11 14zM20 34V22M42 34c1-10 6-13 11-14 0 8-4 12-11 14zM42 34V20M31 34V12M31 20c-4-2-5-5-5-8 4 1 5 4 5 8M31 26c4-2 5-5 5-8-4 1-5 4-5 8",
  },
  CANH: {
    name: "Canh Kim", epithet: "Quặng chưa mài", line: "Thẳng, nặng tay, thấy sai là nói.",
    d: "M14 46l-4-14 10-16 18-6 14 10 4 16-12 14H24zM20 16l8 14-18 2M28 30l24-10M28 30l6 20M28 30l28 6",
  },
  TAN: {
    name: "Tân Kim", epithet: "Viên ngọc đã giũa", line: "Lệch một nét là bạn thấy ngay.",
    d: "M18 12h28l12 14-26 30L6 26zM6 26h52M18 12l6 14 8 30 8-30 6-14M24 26l8-14 8 14",
  },
  NHAM: {
    name: "Nhâm Thủy", epithet: "Dòng sông lớn", line: "Gặp đá thì vòng, chứ ít khi dừng.",
    d: "M4 18q7-6 14 0t14 0 14 0 14 0M4 30q7-6 14 0t14 0 14 0 14 0M4 42q7-6 14 0t14 0 14 0 14 0M4 54q7-6 14 0t14 0 14 0 14 0",
  },
  QUY: {
    name: "Quý Thủy", epithet: "Sương sớm", line: "Không ai nghe tiếng, mà sáng ra lá đã ướt.",
    d: "M32 8c6 9 10 14 10 20a10 10 0 0 1-20 0c0-6 4-11 10-20zM14 32c3 5 5 7 5 10a5 5 0 0 1-10 0c0-3 2-5 5-10zM50 32c3 5 5 7 5 10a5 5 0 0 1-10 0c0-3 2-5 5-10zM10 56c14-6 30-6 44 0",
  },
};

/** Mệnh with no chính tinh of its own. */
const EMPTY_MENH: Figure = {
  name: "Vô chính diệu", epithet: "Tấm gương sáng", line: "Chưa treo tranh, nên soi được nhiều cảnh.",
  d: "M32 6a20 20 0 1 0 0 40 20 20 0 1 0 0-40zM32 11a15 15 0 1 0 0 30 15 15 0 1 0 0-30zM24 24c2-4 5-6 9-6M32 46v12M24 58h16",
};

export const ALL_FIGURES: Figure[] = [...Object.values(STAR_FIGURES), ...Object.values(STEM_FIGURES)];

/** @param star chính tinh at Mệnh, `""` when there is none; @param stem technical name of the day stem */
export function figureFor(star: string | undefined, stem: string | undefined): Figure | null {
  if (star !== undefined) return STAR_FIGURES[star] ?? EMPTY_MENH;
  return (stem && STEM_FIGURES[stem]) || null;
}

export function ChanDung({ figure, className }: { figure: Figure; className?: string }) {
  return (
    <svg
      viewBox="0 0 64 64"
      aria-hidden
      className={className}
      fill="none"
      stroke="currentColor"
      strokeWidth="1.4"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d={figure.d} />
    </svg>
  );
}
