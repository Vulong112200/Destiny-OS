import type { EvidenceDto, LabelRegistries } from "@/lib/types";
import { TuTru } from "./charts/TuTru";
import { NguHanhWheel } from "./charts/NguHanhWheel";

/**
 * Renders the Bát Tự Tứ Trụ chart as hard data, reconstructed from the
 * evidence records `BaziEngine` emits.
 *
 * <p>This component reads `EvidenceDto.fact` rather than a dedicated DTO on
 * purpose. `Evidence` is the project's explainability record — the thing the
 * "Vì sao có kết quả này?" panel is built from — so a chart rendered from
 * evidence is a chart that cannot drift away from what the audit trail says.
 * The cost is that facts hold technical names (`GIAP`, `TY_KIEN`), which is
 * what `labels` is for.
 *
 * <p>Everything shown here is chart data. The interpretation is the BAZI_READING
 * evidence, rendered by `ReadingSections`.
 */

const PILLAR_ORDER = ["YEAR", "MONTH", "DAY", "HOUR"] as const;
const ELEMENT_ORDER = ["WOOD", "FIRE", "EARTH", "METAL", "WATER"] as const;

// `BaziDungThanResolver.Pattern` — a "cách phổ thông" name, not a `TenGod`
// (Kiến Lộc/Kình Dương in particular have no TenGod label of their own).
const DUNG_THAN_PATTERN_LABELS: Record<string, string> = {
  CHINH_TAI: "Chính Tài",
  THIEN_TAI: "Thiên Tài",
  THIEN_AN: "Thiên Ấn",
  CHINH_QUAN: "Chính Quan",
  CHINH_AN: "Chính Ấn",
  THUONG_QUAN: "Thương Quan",
  THAT_SAT: "Thất Sát",
  THUC_THAN: "Thực Thần",
  KIEN_LOC: "Kiến Lộc",
  KINH_DUONG: "Kình Dương",
};

/** Falls back to the technical name so a missing label degrades, never blanks. */
function label(labels: LabelRegistries, type: string, key: unknown): string {
  if (typeof key !== "string") return "—";
  return labels[type]?.[key] ?? key;
}

function factOf(evidence: EvidenceDto[], ruleId: string): Record<string, unknown> | null {
  return evidence.find((e) => e.ruleId === ruleId)?.fact ?? null;
}

function asStringArray(value: unknown): string[] {
  return Array.isArray(value) ? value.filter((v): v is string => typeof v === "string") : [];
}

function asCounts(value: unknown): Record<string, number> {
  if (value === null || typeof value !== "object") return {};
  return value as Record<string, number>;
}

type LuckPillarFact = {
  ordinal: number;
  stem: string;
  branch: string;
  startAgeYears: number;
  startDate: string;
};

function asLuckPillars(value: unknown): LuckPillarFact[] {
  return Array.isArray(value) ? (value as LuckPillarFact[]) : [];
}

/**
 * "8 năm 4 tháng", dropping the parts that are zero.
 *
 * The engine reports years, months and days because the tradition's own
 * conversion produces all three; showing "8 tuổi" alone would round away a
 * distinction the calculation actually made.
 */
function startAgeText(fact: Record<string, unknown>): string {
  const parts: string[] = [];
  const years = Number(fact.startAgeYears ?? 0);
  const months = Number(fact.startAgeMonths ?? 0);
  const days = Number(fact.startAgeDays ?? 0);
  if (years > 0) parts.push(`${years} năm`);
  if (months > 0) parts.push(`${months} tháng`);
  if (days > 0) parts.push(`${days} ngày`);
  return parts.length > 0 ? parts.join(" ") : "ngay từ khi sinh";
}

/** "2000-12-01T00:06:48" as "00:06 ngày 1/12/2000"; the date alone when the hour is unknown. */
function momentText(iso: string, withTime: boolean): string {
  const [date, time = ""] = iso.split("T");
  const day = date.split("-").reverse().map(Number).join("/");
  return withTime ? `${time.slice(0, 5)} ngày ${day}` : day;
}

export function BaziChartCard({
  evidence,
  labels,
}: {
  evidence: EvidenceDto[];
  labels: LabelRegistries;
}) {
  const baziEvidence = evidence.filter((e) => e.engine === "BAZI");
  if (baziEvidence.length === 0) {
    return null;
  }

  const boundary = factOf(baziEvidence, "BAZI_BOUNDARY");
  const tally = factOf(baziEvidence, "BAZI_ELEMENT_TALLY");
  const pillars = PILLAR_ORDER.map((position) => ({
    position,
    fact: factOf(baziEvidence, `BAZI_PILLAR_${position}`),
  })).filter((p) => p.fact !== null);

  const hasHourPrecision = boundary?.hasHourPrecision === true;
  const luck = factOf(baziEvidence, "BAZI_LUCK_CYCLES");
  const dayMasterStrength = factOf(baziEvidence, "BAZI_DAY_MASTER_STRENGTH");
  const dayMasterStrengthSchool = baziEvidence.find(
    (e) => e.ruleId === "BAZI_DAY_MASTER_STRENGTH",
  )?.school;
  const dungThan = factOf(baziEvidence, "BAZI_DUNG_THAN");
  const dungThanSchool = baziEvidence.find((e) => e.ruleId === "BAZI_DUNG_THAN")?.school;

  return (
    <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <div>
        <h2 className="text-lg font-semibold text-slate-900">Lá số Tứ Trụ (Bát Tự)</h2>
        <p className="mt-1 text-xs text-slate-500">
          Bảng số liệu đằng sau lời luận Bát Tự.
        </p>
      </div>

      {boundary && (
        <p className="rounded-md bg-slate-50 px-3 py-2 text-xs text-slate-600">
          {typeof boundary.localSolarDateTime === "string" && (
            <>
              Tính cho lúc sinh:{" "}
              <span className="font-medium">{momentText(boundary.localSolarDateTime, hasHourPrecision)}</span>{" "}
              dương lịch
              {hasHourPrecision && " (đã chỉnh theo giờ mặt trời nếu có nơi sinh)"} ·{" "}
            </>
          )}
          Năm Bát Tự: <span className="font-medium">{String(boundary.baziYear)}</span> ·{" "}
          {label(labels, "BaziYearBoundary", boundary.yearBoundary)} · Tiết Khí lúc sinh:{" "}
          <span className="font-medium">{label(labels, "SolarTerm", boundary.solarTermAtBirth)}</span>{" "}
          · Tháng theo Tiết Khí:{" "}
          <span className="font-medium">
            {label(labels, "EarthlyBranch", boundary.solarMonthBranch)}
          </span>
        </p>
      )}

      {!hasHourPrecision && (
        <p className="rounded-md bg-amber-50 px-3 py-2 text-xs text-amber-900">
          Chưa có giờ sinh nên lá số được luận trên ba trụ Năm, Tháng, Ngày. Nếu bạn sinh sau 23 giờ, Trụ Ngày
          sẽ là của ngày hôm sau.
        </p>
      )}

      <TuTru evidence={evidence} labels={labels} />

      <div className="overflow-x-auto">
        <table className="w-full min-w-[32rem] border-collapse text-sm">
          <caption className="sr-only">
            Bảng Tứ Trụ: mỗi cột là một trụ, gồm Thiên Can, Địa Chi, Ngũ Hành, Tàng Can và Thập Thần
          </caption>
          <thead>
            <tr className="text-left text-xs uppercase tracking-wide text-slate-500">
              <th scope="col" className="w-28 py-2 font-medium">
                &nbsp;
              </th>
              {pillars.map(({ position }) => (
                <th key={position} scope="col" className="py-2 font-medium">
                  {label(labels, "PillarPosition", position)}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            <tr>
              <th scope="row" className="py-2 text-left text-xs font-medium text-slate-500">
                Thiên Can
              </th>
              {pillars.map(({ position, fact }) => (
                <td key={position} className="py-2 text-base font-semibold text-slate-900">
                  {label(labels, "HeavenlyStem", fact!.stem)}
                  {position === "DAY" && (
                    <span className="ml-2 rounded-full bg-slate-900 px-2 py-0.5 text-xs font-medium text-white">
                      Nhật Chủ
                    </span>
                  )}
                </td>
              ))}
            </tr>
            <tr>
              <th scope="row" className="py-2 text-left text-xs font-medium text-slate-500">
                Địa Chi
              </th>
              {pillars.map(({ position, fact }) => (
                <td key={position} className="py-2 text-base font-semibold text-slate-900">
                  {label(labels, "EarthlyBranch", fact!.branch)}
                </td>
              ))}
            </tr>
            <tr>
              <th scope="row" className="py-2 text-left text-xs font-medium text-slate-500">
                Ngũ Hành (Can · Chi)
              </th>
              {pillars.map(({ position, fact }) => (
                <td key={position} className="py-2 text-slate-700">
                  {label(labels, "FiveElement", fact!.stemElement)}
                  <span className="text-slate-500"> · </span>
                  {label(labels, "FiveElement", fact!.branchElement)}
                  <span className="ml-1 text-xs text-slate-500">
                    ({label(labels, "YinYang", fact!.stemPolarity)})
                  </span>
                </td>
              ))}
            </tr>
            <tr>
              <th scope="row" className="py-2 text-left text-xs font-medium text-slate-500">
                Tàng Can
              </th>
              {pillars.map(({ position, fact }) => (
                <td key={position} className="py-2 text-slate-700">
                  {asStringArray(fact!.hiddenStems)
                    .map((stem) => label(labels, "HeavenlyStem", stem))
                    .join(", ")}
                  {fact!.hiddenStemRoleOrderingDisputed === true && (
                    <span
                      title="Hai nguồn tham chiếu xếp thứ tự trung khí / dư khí khác nhau cho địa chi này. Hệ thống ghi nhận cả bộ can ẩn nhưng không xếp vai, và không dùng thứ tự này vào bất kỳ phép tính nào."
                      className="ml-1 cursor-help text-xs text-amber-700"
                    >
                      (thứ tự vai: nguồn chưa thống nhất)
                    </span>
                  )}
                </td>
              ))}
            </tr>
            {pillars.some(({ position }) => position === "DAY") && (
              <tr>
                <th scope="row" className="py-2 text-left text-xs font-medium text-slate-500">
                  Thập Thần (theo Can)
                </th>
                {pillars.map(({ position, fact }) => (
                  <td key={position} className="py-2 text-slate-700">
                    {position === "DAY"
                      ? "— (chính là Nhật Chủ)"
                      : label(labels, "TenGod", fact!.stemTenGod)}
                  </td>
                ))}
              </tr>
            )}
            {pillars.some(({ position }) => position === "DAY") && (
              <tr>
                <th scope="row" className="py-2 text-left text-xs font-medium text-slate-500">
                  Thập Thần (Tàng Can)
                </th>
                {pillars.map(({ position, fact }) => (
                  <td key={position} className="py-2 text-xs text-slate-600">
                    {asStringArray(fact!.hiddenStemTenGods)
                      .map((god) => label(labels, "TenGod", god))
                      .join(", ") || "—"}
                  </td>
                ))}
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {tally && (
        <div className="break-inside-avoid">
          <h3 className="text-sm font-semibold text-slate-900">Số đếm Ngũ Hành</h3>
          <p className="mb-2 text-xs text-slate-500">
            Ba nhóm đếm riêng, mỗi nhóm nhìn lá số từ một lớp.
          </p>
          {/*
            Ba vòng riêng, không phải một. Xem Javadoc của NguHanhWheel: gộp
            chúng lại là dựng lại bằng hình đúng phép cộng mà dữ liệu vừa từ
            chối ngay ở đoạn trên.
          */}
          <div className="mb-3 flex break-inside-avoid flex-wrap items-start justify-center gap-2">
            <NguHanhWheel title="Theo Thiên Can" counts={asCounts(tally.stems)} labels={labels} />
            <NguHanhWheel title="Theo Địa Chi" counts={asCounts(tally.branches)} labels={labels} />
            <NguHanhWheel
              title="Theo Tàng Can"
              counts={asCounts(tally.hiddenStems)}
              labels={labels}
            />
          </div>
          <p className="mb-2 text-center text-xs text-slate-500">
            Đơn vị: số lần xuất hiện. Vòng ngoài là quan hệ tương sinh, đường đứt bên trong là
            tương khắc. Diện tích hình tròn tỉ lệ với số đếm.
          </p>

          <details className="print:hidden rounded-md border border-slate-200 bg-slate-50 p-3">
            <summary className="cursor-pointer text-xs font-medium text-slate-600">
              Xem dạng bảng
            </summary>
            <div className="mt-3 overflow-x-auto">
            <table className="w-full min-w-[28rem] border-collapse text-sm">
              <thead>
                <tr className="text-left text-xs uppercase tracking-wide text-slate-500">
                  <th scope="col" className="w-40 py-1.5 font-medium">
                    Nhóm
                  </th>
                  {ELEMENT_ORDER.map((element) => (
                    <th key={element} scope="col" className="py-1.5 font-medium">
                      {label(labels, "FiveElement", element)}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {(
                  [
                    ["stems", "Theo Thiên Can"],
                    ["branches", "Theo Địa Chi"],
                    ["hiddenStems", "Theo Tàng Can"],
                  ] as const
                ).map(([key, groupLabel]) => {
                  const counts = asCounts(tally[key]);
                  return (
                    <tr key={key}>
                      <th scope="row" className="py-1.5 text-left text-xs font-medium text-slate-600">
                        {groupLabel}
                      </th>
                      {ELEMENT_ORDER.map((element) => (
                        <td key={element} className="py-1.5 tabular-nums text-slate-800">
                          {counts[element] ?? 0}
                        </td>
                      ))}
                    </tr>
                  );
                })}
              </tbody>
            </table>
            </div>
          </details>
        </div>
      )}

      {(luck || dayMasterStrength || dungThan) && (
        <details className="print:hidden rounded-md bg-slate-50 px-4 py-3">
          <summary className="cursor-pointer text-sm font-semibold text-slate-900">
            Cách tính Đại Vận, cường độ Nhật Chủ và Dụng Thần
          </summary>
          <div className="mt-4 space-y-5">
          {luck && (
            <div>
              <h3 className="text-sm font-semibold text-slate-900">Đại Vận (các vận 10 năm)</h3>
              <p className="mb-2 text-xs text-slate-500">
                Mỗi vận dài mười năm. Lời luận cho từng vận nằm ở mục Đại Vận của bài Bát Tự.
              </p>

              <dl className="mb-3 grid grid-cols-1 gap-x-6 gap-y-1 text-sm sm:grid-cols-2">
                <div className="flex gap-2">
                  <dt className="text-slate-500">Chiều vận</dt>
                  <dd className="font-medium text-slate-900">
                    {label(labels, "LuckCycleDirection", luck.direction)}
                  </dd>
                </div>
                <div className="flex gap-2">
                  <dt className="text-slate-500">Khởi vận lúc</dt>
                  <dd className="font-medium text-slate-900">{startAgeText(luck)}</dd>
                </div>
                <div className="flex gap-2">
                  <dt className="text-slate-500">Đếm tới tiết</dt>
                  <dd className="text-slate-800">{label(labels, "SolarTerm", luck.boundaryTerm)}</dd>
                </div>
                <div className="flex gap-2">
                  <dt className="text-slate-500">Khoảng cách</dt>
                  {/* The day count is what every Bát Tự text states, so it is the
                      one number a reader can check this against by hand. */}
                  <dd className="tabular-nums text-slate-800">
                    {String(luck.distanceDays ?? "—")} ngày {String(luck.distanceHours ?? 0)} giờ
                  </dd>
                </div>
              </dl>

              <div className="overflow-x-auto">
                <table className="w-full min-w-[30rem] border-collapse text-sm">
                  <thead>
                    <tr className="text-left text-xs uppercase tracking-wide text-slate-500">
                      <th scope="col" className="w-16 py-1.5 font-medium">
                        Vận
                      </th>
                      <th scope="col" className="py-1.5 font-medium">
                        Thiên Can
                      </th>
                      <th scope="col" className="py-1.5 font-medium">
                        Địa Chi
                      </th>
                      <th scope="col" className="py-1.5 font-medium">
                        Từ tuổi
                      </th>
                      <th scope="col" className="py-1.5 font-medium">
                        Từ ngày
                      </th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {asLuckPillars(luck.pillars).map((pillar) => (
                      <tr key={pillar.ordinal}>
                        <th scope="row" className="py-1.5 text-left text-xs font-medium text-slate-600">
                          {pillar.ordinal}
                        </th>
                        <td className="py-1.5 text-slate-800">
                          {label(labels, "HeavenlyStem", pillar.stem)}
                        </td>
                        <td className="py-1.5 text-slate-800">
                          {label(labels, "EarthlyBranch", pillar.branch)}
                        </td>
                        <td className="py-1.5 tabular-nums text-slate-800">{pillar.startAgeYears}</td>
                        <td className="py-1.5 tabular-nums text-slate-600">{pillar.startDate}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {dayMasterStrength && (
            <div>
              <h3 className="text-sm font-semibold text-slate-900">Cường độ Nhật Chủ</h3>
              <p className="mb-2 text-xs text-slate-500">
                Theo {dayMasterStrengthSchool ?? "Thiệu Vĩ Hoa"}.
              </p>

              <div className="mb-3 flex flex-wrap items-center gap-2">
                <span
                  className={`rounded-full px-3 py-1 text-sm font-semibold ${
                    dayMasterStrength.vuong === true
                      ? "bg-emerald-100 text-emerald-900"
                      : "bg-slate-200 text-slate-800"
                  }`}
                >
                  {dayMasterStrength.vuong === true ? "Vượng (thân cường)" : "Yếu (thân nhược)"}
                </span>
                <span className="text-xs text-slate-500">
                  Phe mình {String(dayMasterStrength.ownSideDegrees)} /{" "}
                  {String(dayMasterStrength.totalDegrees)} độ ({" "}
                  {dayMasterStrength.totalDegrees
                    ? Math.round(
                        (Number(dayMasterStrength.ownSideDegrees) /
                          Number(dayMasterStrength.totalDegrees)) *
                          1000,
                      ) / 10
                    : 0}
                  % · ngưỡng 40%)
                </span>
                <span className="text-xs text-slate-500">
                  Nắm lệnh: {label(labels, "FiveElement", dayMasterStrength.seasonalElement)}
                </span>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full min-w-[28rem] border-collapse text-sm">
                  <thead>
                    <tr className="text-left text-xs uppercase tracking-wide text-slate-500">
                      {ELEMENT_ORDER.map((element) => (
                        <th key={element} scope="col" className="py-1.5 font-medium">
                          {label(labels, "FiveElement", element)}
                        </th>
                      ))}
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    <tr>
                      {ELEMENT_ORDER.map((element) => (
                        <td key={element} className="py-1.5 tabular-nums text-slate-800">
                          {asCounts(dayMasterStrength.elementDegrees)[element] ?? 0}°
                        </td>
                      ))}
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {dungThan && (
            <div>
              <h3 className="text-sm font-semibold text-slate-900">Dụng Thần</h3>
              <p className="mb-2 text-xs text-slate-500">
                Theo {dungThanSchool ?? "Thiệu Vĩ Hoa"}.
              </p>
              <div className="flex flex-wrap items-center gap-2">
                <span className="rounded-full bg-emerald-100 px-3 py-1 text-sm font-semibold text-emerald-900">
                  {label(labels, "FiveElement", dungThan.dungThan)}
                </span>
                <span className="text-xs text-slate-500">
                  Cách:{" "}
                  {DUNG_THAN_PATTERN_LABELS[String(dungThan.pattern)] ?? String(dungThan.pattern)}
                </span>
                {asStringArray(dungThan.hyThan).length > 0 && (
                  <span className="text-xs text-slate-500">
                    Hỷ Thần:{" "}
                    {asStringArray(dungThan.hyThan)
                      .map((el) => label(labels, "FiveElement", el))
                      .join(", ")}
                  </span>
                )}
                {asStringArray(dungThan.kyThan).length > 0 && (
                  <span className="text-xs text-slate-500">
                    Kỵ Thần:{" "}
                    {asStringArray(dungThan.kyThan)
                      .map((el) => label(labels, "FiveElement", el))
                      .join(", ")}
                  </span>
                )}
              </div>
            </div>
          )}
          </div>
        </details>
      )}
    </section>
  );
}
