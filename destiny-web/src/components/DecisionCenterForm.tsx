"use client";

import { useEffect, useState, useSyncExternalStore, useTransition } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { lunarToSolar, runScenario } from "@/lib/api";
import { describeApiError } from "@/lib/labels";
import { pushLog } from "@/lib/logBuffer";
import { findVnProvince, VN_PROVINCES } from "@/lib/vnProvinces";
import { SCENARIO_META } from "@/lib/scenarioMeta";
import { ENGINE_OPTIONS, EXTRA_ENGINES, MAIN_ENGINES, MODES } from "@/lib/engineOptions";
import type { EngineId, Mode } from "@/lib/engineOptions";
import { rememberResult } from "@/lib/recentResults";
import { hourName } from "@/lib/laSo";
import { writeName } from "@/lib/viewerName";
import { parseProfile, readProfile, subscribeProfile, writeProfile } from "@/lib/savedProfile";
import { choiceCard, ScenarioPicker } from "./ScenarioPicker";
import { TarotRitual } from "./tarot/TarotRitual";
// Giá trị, không phải kiểu — nên tách khỏi khối `import type` bên dưới.
import { TAROT_MAX_CARDS } from "@/lib/types";
import type {
  CompassDirectionName,
  IChingCastingMethod,
  SupportedScenarioType,
  TarotSpreadName,
} from "@/lib/types";

const ICHING_METHOD_OPTIONS: { value: IChingCastingMethod; label: string }[] = [
  { value: "THREE_COINS", label: "Tam Tiền (rút xu, nhanh)" },
  { value: "YARROW", label: "Thi Thảo (cỏ thi, cổ điển)" },
  { value: "MAI_HOA_NUMBER", label: "Mai Hoa — theo 2 con số" },
  { value: "MAI_HOA_TIME", label: "Mai Hoa — theo thời điểm hiện tại" },
];

/**
 * `cardCount: null` nghĩa là spread không có số lá của riêng nó — chỉ `FREE_FORM`,
 * và người dùng phải tự chọn.
 */
const SPREAD_OPTIONS: {
  value: TarotSpreadName;
  label: string;
  cardCount: number | null;
  note?: string;
}[] = [
  { value: "PAST_PRESENT_FUTURE", label: "Quá khứ – Hiện tại – Tương lai", cardCount: 3 },
  { value: "CHOICE_A_B", label: "Lựa chọn A – B", cardCount: 2 },
  { value: "SITUATION_CHALLENGE_ADVICE", label: "Tình huống – Thử thách – Lời khuyên", cardCount: 3 },
  { value: "HORSESHOE_FIVE", label: "Móng ngựa", cardCount: 5 },
  { value: "CELTIC_CROSS", label: "Thập tự Celtic", cardCount: 10 },
  {
    value: "FREE_FORM",
    label: "Tự do — bạn chọn số lá",
    cardCount: null,
    note: "Không gán ý nghĩa cho vị trí nào cả.",
  },
];

function spreadMeta(value: TarotSpreadName) {
  return SPREAD_OPTIONS.find((o) => o.value === value) ?? SPREAD_OPTIONS[0];
}

/** Only matters for births from 1955 to 1975, when the two regions ran different clocks. */
const REGION_OPTIONS: { value: string; label: string }[] = [
  { value: "UNKNOWN", label: "Chưa rõ / không áp dụng" },
  { value: "NORTH", label: "Miền Bắc" },
  { value: "SOUTH", label: "Miền Nam" },
];

/**
 * Compass order, not best-to-worst: which direction is favourable depends on the
 * person's Kua, so any fixed ordering by desirability would be wrong for most
 * users.
 */
const DIRECTION_OPTIONS: { value: CompassDirectionName; label: string }[] = [
  { value: "NORTH", label: "Bắc" },
  { value: "NORTHEAST", label: "Đông Bắc" },
  { value: "EAST", label: "Đông" },
  { value: "SOUTHEAST", label: "Đông Nam" },
  { value: "SOUTH", label: "Nam" },
  { value: "SOUTHWEST", label: "Tây Nam" },
  { value: "WEST", label: "Tây" },
  { value: "NORTHWEST", label: "Tây Bắc" },
];

const INPUT = "w-full rounded-md border border-slate-400 bg-white px-3 py-2.5 text-base text-slate-900";
const CARD = "border border-slate-300 bg-white p-5 shadow-sm outline outline-1 -outline-offset-8 outline-slate-200 sm:p-9 lg:p-10";
const HEADING = "mb-4 font-display text-2xl font-semibold text-slate-900";

interface BirthFields {
  day: string;
  month: string;
  year: string;
  leap: boolean;
}

/** `yyyy-MM-dd`, or null for a date that does not exist, such as 31/2. */
function solarIso({ day, month, year }: BirthFields): string | null {
  const iso = `${year}-${month.padStart(2, "0")}-${day.padStart(2, "0")}`;
  const parsed = new Date(`${iso}T00:00:00Z`);
  // Some engines roll 31/2 over to March instead of rejecting it.
  return !Number.isNaN(parsed.getTime()) && parsed.toISOString().startsWith(iso) ? iso : null;
}

function noSuchDate({ day, month, year }: BirthFields): string {
  return `Dương lịch không có ngày ${day}/${month}/${year}. Bạn kiểm tra lại ngày sinh nhé.`;
}

/**
 * Says back which solar date the run will use. A lunar tick left on by mistake
 * moves the birthday by weeks and changes every system, with nothing else on
 * the form to give it away.
 */
function BirthDateEcho({ isLunar, birth }: { isLunar: boolean; birth: BirthFields }) {
  const { day, month, year, leap } = birth;
  const key = `${day}/${month}/${year}${leap ? " nhuận" : ""}`;
  const complete = day !== "" && month !== "" && /^\d{4}$/.test(year);
  const [converted, setConverted] = useState<{ key: string; date?: string; problem?: string } | null>(null);

  useEffect(() => {
    if (!isLunar || !complete) return;
    let stale = false;
    const timer = window.setTimeout(() => {
      lunarToSolar({ day: Number(day), month: Number(month), year: Number(year), leap }).then(
        (date) => !stale && setConverted({ key, date }),
        (err) => !stale && setConverted({ key, problem: describeApiError(err).message }),
      );
    }, 300);
    return () => {
      stale = true;
      window.clearTimeout(timer);
    };
  }, [isLunar, complete, day, month, year, leap, key]);

  let text = "";
  if (isLunar) {
    if (complete && converted?.key === key) {
      text = converted.date
        ? `Âm lịch ${key} là ${converted.date.split("-").reverse().map(Number).join("/")} dương lịch. Mọi môn sẽ tính theo ngày dương này.`
        : (converted.problem ?? "");
    }
  } else if (complete) {
    text = solarIso(birth)
      ? `Ngày ${Number(day)} tháng ${Number(month)} năm ${year}, dương lịch.`
      : noSuchDate(birth);
  }
  return (
    <p aria-live="polite" className="mt-2 font-medium text-slate-900">
      {text}
    </p>
  );
}

/**
 * The intake form: which systems, which topic, then only the personal details
 * those systems need. COMPATIBILITY is not offered because it needs two charts.
 *
 * Birth details are entered once and reused by every system. Required fields
 * use the browser's own validation, so what is missing is pointed at in place.
 */
export function DecisionCenterForm({
  initialMode,
  initialEngines,
}: {
  initialMode: Mode;
  initialEngines: EngineId[];
}) {
  const router = useRouter();
  const [mode, setMode] = useState<Mode>(initialMode);
  const [engines, setEngines] = useState<ReadonlySet<EngineId>>(new Set(initialEngines));
  const [scenarioType, setScenarioType] = useState<SupportedScenarioType>("LIFE_READING");
  const [focusId, setFocusId] = useState("");
  const [question, setQuestion] = useState("");

  const [fullName, setFullName] = useState("");
  const [callName, setCallName] = useState("");
  const [isLunar, setIsLunar] = useState(false);
  // Three separate boxes, not `type="date"`: that one follows the browser's
  // language, so on an English browser 01/12 is silently read as 12 January.
  const [birth, setBirth] = useState<BirthFields>({ day: "", month: "", year: "", leap: false });
  const [remember, setRemember] = useState(false);
  const saved = parseProfile(useSyncExternalStore(subscribeProfile, readProfile, () => null));
  const [birthTime, setBirthTime] = useState("");
  const [gender, setGender] = useState<"" | "MALE" | "FEMALE">("");
  const [region, setRegion] = useState("UNKNOWN");
  const [provinceId, setProvinceId] = useState("");
  const [useCustomCoords, setUseCustomCoords] = useState(false);
  const [customLatitude, setCustomLatitude] = useState("");
  const [customLongitude, setCustomLongitude] = useState("");

  const [spread, setSpread] = useState<TarotSpreadName>("PAST_PRESENT_FUTURE");
  const [freeFormCount, setFreeFormCount] = useState(3);
  const [pickedPositions, setPickedPositions] = useState<number[]>([]);
  const [pickCardsMyself, setPickCardsMyself] = useState(false);
  const [fsFacing, setFsFacing] = useState<CompassDirectionName | "">("");
  const [ichingMethod, setIChingMethod] = useState<IChingCastingMethod>("THREE_COINS");
  const [ichingUpperNumber, setIChingUpperNumber] = useState("");
  const [ichingLowerNumber, setIChingLowerNumber] = useState("");

  const [running, setRunning] = useState(false);
  // Stays true until the result page is on screen, so the form cannot be sent twice.
  const [navigating, startNavigation] = useTransition();
  const submitting = running || navigating;
  const [error, setError] = useState<string | null>(null);

  const province = provinceId === "" ? null : findVnProvince(provinceId);
  const effectiveLatitude = useCustomCoords
    ? (customLatitude === "" ? null : Number(customLatitude))
    : province?.latitude ?? null;
  const effectiveLongitude = useCustomCoords
    ? (customLongitude === "" ? null : Number(customLongitude))
    : province?.longitude ?? null;

  // Số lá lượt bốc này sẽ lật. FREE_FORM lấy từ người dùng, còn lại là thuộc
  // tính của spread — nên chỉ có một chỗ tính, không nhân đôi giữa form và payload.
  const tarotCardsNeeded = spreadMeta(spread).cardCount ?? freeFormCount;

  const has = (id: EngineId) => engines.has(id);
  const needsDate = [...engines].some((id) => id !== "TAROT" && id !== "ICHING");
  const asksTime = has("BAZI") || has("ZIWEI") || has("WESTERN_ASTROLOGY");
  const asksGender = has("BAZI") || has("ZIWEI") || has("FENGSHUI_KUA");
  const asksPlace = has("BAZI") || has("ZIWEI") || has("WESTERN_ASTROLOGY");
  const asksRegion = has("BAZI") || has("ZIWEI") || has("FENGSHUI_KUA");
  // In the combined reading a missing hour or gender drops Tử Vi and keeps the
  // rest; when the user asked for Tử Vi by name, both are required.
  const ziweiRequired = has("ZIWEI") && mode !== "all";
  const ziweiSkipped = has("ZIWEI") && (birthTime === "" || gender === "");
  const timeRequired = ziweiRequired || has("WESTERN_ASTROLOGY");
  const genderRequired = ziweiRequired || has("FENGSHUI_KUA");
  const hasSettings = has("TAROT") || has("ICHING") || has("FENGSHUI_KUA");

  function changeMode(next: (typeof MODES)[number]) {
    setMode(next.id);
    setEngines(new Set(next.engines));
  }

  function toggleEngine(id: EngineId) {
    if (mode === "one") {
      setEngines(new Set([id]));
      return;
    }
    const next = new Set(engines);
    if (!next.delete(id)) next.add(id);
    setEngines(next);
  }

  function fillFromSaved() {
    if (!saved) return;
    setFullName(saved.fullName);
    setCallName(saved.callName ?? "");
    setIsLunar(false);
    const [year, month, day] = saved.birthDate.split("-");
    setBirth({ day: String(Number(day)), month: String(Number(month)), year, leap: false });
    setBirthTime(saved.birthTime);
    setGender(saved.gender);
    setRegion(saved.region);
    setUseCustomCoords(false);
    setProvinceId(saved.provinceId);
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (submitting) return;
    setError(null);
    if (engines.size === 0) {
      setError("Chọn ít nhất một môn ở bước 1.");
      return;
    }
    const enteredSolar = needsDate && !isLunar ? solarIso(birth) : "";
    if (enteredSolar === null) {
      setError(noSuchDate(birth));
      return;
    }

    setRunning(true);
    try {
      const solarDate =
        needsDate && isLunar
          ? await lunarToSolar({
              day: Number(birth.day),
              month: Number(birth.month),
              year: Number(birth.year),
              leap: birth.leap,
            })
          : enteredSolar;
      if (needsDate && remember) {
        writeProfile({ fullName: fullName.trim(), birthDate: solarDate, birthTime, gender, region, provinceId, callName: callName.trim() });
      }
      const focus = SCENARIO_META[scenarioType].focuses.find((f) => f.id === focusId) ?? null;
      const trimmedQuestion = question.trim();
      const result = await runScenario(scenarioType, {
        context: {
          question: trimmedQuestion === "" ? null : trimmedQuestion,
          focusId: focus?.id ?? null,
          focusLabel: focus?.label ?? null,
        },
        numerology: has("NUMEROLOGY_PYTHAGOREAN") ? { fullName: fullName.trim(), birthDate: solarDate } : null,
        // Still sent on the Tarot payload as well: `TarotRequest.question`
        // predates the request-level context and other callers may rely on it.
        tarot: has("TAROT")
          ? {
              spread,
              seed: null,
              question: trimmedQuestion || null,
              cardCount: spread === "FREE_FORM" ? freeFormCount : null,
              // Chỉ gửi khi đã chọn đủ; danh sách thiếu sẽ bị backend từ chối.
              pickedPositions:
                pickCardsMyself && pickedPositions.length === tarotCardsNeeded ? pickedPositions : null,
            }
          : null,
        bazi: has("BAZI")
          ? {
              birthDate: solarDate,
              // Empty means "not known", never a stand-in hour.
              birthTime: birthTime === "" ? null : birthTime,
              region,
              longitude: effectiveLongitude,
              gender: gender === "" ? null : gender,
            }
          : null,
        ziwei:
          has("ZIWEI") && birthTime !== "" && gender !== ""
            ? { birthDate: solarDate, birthTime, gender, region, longitude: effectiveLongitude }
            : null,
        fengShui:
          has("FENGSHUI_KUA") && gender !== ""
            ? {
                birthDate: solarDate,
                birthTime: null,
                gender,
                region,
                longitude: effectiveLongitude,
                facingDirection: fsFacing === "" ? null : fsFacing,
              }
            : null,
        astrology:
          has("WESTERN_ASTROLOGY") && effectiveLatitude !== null && effectiveLongitude !== null
            ? {
                birthDate: solarDate,
                birthTime,
                latitudeDegrees: effectiveLatitude,
                longitudeDegrees: effectiveLongitude,
              }
            : null,
        iching: has("ICHING")
          ? {
              method: ichingMethod,
              seed: null,
              upperNumber: ichingMethod === "MAI_HOA_NUMBER" ? Number(ichingUpperNumber) : null,
              lowerNumber: ichingMethod === "MAI_HOA_NUMBER" ? Number(ichingLowerNumber) : null,
            }
          : null,
      });
      rememberResult(result.calculationId, scenarioType);
      // Never sent to the server: the cover reads it back from this browser.
      if (needsDate) writeName(result.calculationId, callName.trim() || fullName.trim(), remember);
      startNavigation(() => router.push(`/ket-qua/${result.calculationId}`));
    } catch (err) {
      const { message, code, status } = describeApiError(err);
      pushLog({
        level: "error",
        origin: "client",
        kind: "action",
        message,
        code: code ?? undefined,
        status: status ?? undefined,
        // Chỉ tên các môn được chọn. Không bao giờ là nội dung người dùng nhập.
        detail: { scenarioType, enginesRequested: [...engines] },
      });
      setError(
        [message, code ? `mã lỗi: ${code}` : null, status ? `HTTP ${status}` : null]
          .filter(Boolean)
          .join(" · "),
      );
    } finally {
      setRunning(false);
    }
  }

  function engineChoices(ids: EngineId[]) {
    return (
      <div className="grid gap-3 sm:grid-cols-2">
        {ids.map((id) => {
          const option = ENGINE_OPTIONS[id];
          const selected = has(id);
          return (
            <label key={id} className={choiceCard(selected)}>
              <input
                type={mode === "one" ? "radio" : "checkbox"}
                name="engine"
                value={id}
                checked={selected}
                onChange={() => toggleEngine(id)}
                className="sr-only"
              />
              <span className="flex justify-between gap-2 font-medium">
                {option.label}
                {selected && <span aria-hidden className="text-son">✓</span>}
              </span>
              <span className="mt-1 block text-sm text-slate-600">
                {option.blurb}
              </span>
              <span className="mt-2 block text-xs text-slate-500">
                {option.needs}
              </span>
            </label>
          );
        })}
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="max-w-4xl space-y-6">
      <section className={CARD}>
        <fieldset>
          <legend className={HEADING}>1. Bạn muốn xem kiểu nào?</legend>
          <div className="grid gap-3 sm:grid-cols-3">
            {MODES.map((item) => (
              <label key={item.id} className={choiceCard(mode === item.id)}>
                <input
                  type="radio"
                  name="mode"
                  value={item.id}
                  checked={mode === item.id}
                  onChange={() => changeMode(item)}
                  className="sr-only"
                />
                <span className="block font-medium">{item.label}</span>
                <span className="mt-1 block text-sm text-slate-600">
                  {item.blurb}
                </span>
              </label>
            ))}
          </div>
        </fieldset>

        {mode === "all" ? (
          <details className="mt-5">
            <summary className="cursor-pointer text-sm font-medium text-indigo-700">Xem thêm môn khác</summary>
            <fieldset className="mt-3">
              <legend className="sr-only">Môn xem thêm</legend>
              {engineChoices(EXTRA_ENGINES)}
            </fieldset>
          </details>
        ) : (
          <fieldset className="mt-6">
            <legend className="mb-3 text-sm font-semibold text-slate-900">
              {mode === "one" ? "Chọn một môn" : "Chọn những môn muốn ghép"}
            </legend>
            {engineChoices([...MAIN_ENGINES, ...EXTRA_ENGINES])}
          </fieldset>
        )}
      </section>

      <section className={CARD}>
        <ScenarioPicker
          scenarioType={scenarioType}
          onScenarioChange={setScenarioType}
          focusId={focusId}
          onFocusChange={setFocusId}
          question={question}
          onQuestionChange={setQuestion}
        />
      </section>

      {needsDate && (
        <section className={CARD}>
          <h2 className={HEADING}>3. Thông tin của bạn</h2>
          {saved && (
            <div className="mb-4 flex flex-wrap items-center gap-x-4 gap-y-2 rounded-md bg-slate-50 px-3 py-2 text-sm text-slate-700">
              <span>
                Đã nhớ trên máy này: {saved.fullName && `${saved.fullName}, `}sinh{" "}
                {saved.birthDate.split("-").reverse().join("/")}
              </span>
              <button type="button" onClick={fillFromSaved} className="font-medium underline underline-offset-4">
                Điền giúp tôi
              </button>
              <button
                type="button"
                onClick={() => {
                  setRemember(false);
                  writeProfile(null);
                }}
                className="font-medium text-rose-800 underline underline-offset-4"
              >
                Xóa khỏi máy
              </button>
            </div>
          )}
          <div className="grid gap-4 sm:grid-cols-2">
            {has("NUMEROLOGY_PYTHAGOREAN") && (
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">Họ tên đầy đủ trên giấy khai sinh</span>
                <input
                  type="text"
                  required
                  pattern=".*\S.*"
                  title="Nhập họ tên đầy đủ"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  placeholder="Nguyễn Văn A"
                  className={INPUT}
                />
              </label>
            )}
            {scenarioType === "LIFE_READING" && (
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">
                  Bạn muốn được gọi là <span className="text-slate-500">(không bắt buộc, chỉ in lên bìa sách)</span>
                </span>
                <input
                  type="text"
                  maxLength={40}
                  value={callName}
                  onChange={(e) => setCallName(e.target.value)}
                  placeholder="An"
                  className={INPUT}
                />
              </label>
            )}
            <div className="text-sm">
              <fieldset>
                <legend className="mb-1 text-slate-600">Ngày sinh ({isLunar ? "âm lịch" : "dương lịch"})</legend>
                <div className="grid grid-cols-3 gap-2">
                  {(
                    [
                      ["day", "Ngày", 1, isLunar ? 30 : 31],
                      ["month", "Tháng", 1, 12],
                      ["year", "Năm", 1900, 2100],
                    ] as const
                  ).map(([key, label, min, max]) => (
                    <input
                      key={key}
                      type="number"
                      required
                      min={min}
                      max={max}
                      aria-label={`${label} sinh ${isLunar ? "âm lịch" : "dương lịch"}`}
                      placeholder={label}
                      value={birth[key]}
                      onChange={(e) => setBirth({ ...birth, [key]: e.target.value })}
                      className={INPUT}
                    />
                  ))}
                </div>
                {isLunar && (
                  <label className="mt-2 flex items-center gap-2 text-slate-600">
                    <input
                      type="checkbox"
                      checked={birth.leap}
                      onChange={(e) => setBirth({ ...birth, leap: e.target.checked })}
                    />
                    Sinh vào tháng nhuận
                  </label>
                )}
              </fieldset>
              <label className="mt-2 flex items-center gap-2 text-slate-600">
                <input type="checkbox" checked={isLunar} onChange={(e) => setIsLunar(e.target.checked)} />
                Ngày trên là ngày âm lịch
              </label>
              <BirthDateEcho isLunar={isLunar} birth={birth} />
            </div>
            {asksTime && (
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">
                  Giờ sinh {!timeRequired && <span className="text-slate-500">(bỏ trống nếu không biết)</span>}
                </span>
                <input
                  type="time"
                  required={timeRequired}
                  value={birthTime}
                  onChange={(e) => setBirthTime(e.target.value)}
                  className={INPUT}
                />
                {birthTime !== "" && (
                  <span aria-live="polite" className="mt-2 block font-medium text-slate-900">
                    {birthTime}, giờ {hourName(birthTime)}
                  </span>
                )}
              </label>
            )}
            {asksGender && (
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">
                  Giới tính {!genderRequired && <span className="text-slate-500">(để tính chiều Đại Vận)</span>}
                </span>
                <select
                  required={genderRequired}
                  value={gender}
                  onChange={(e) => setGender(e.target.value as "" | "MALE" | "FEMALE")}
                  className={INPUT}
                >
                  <option value="">Chưa chọn</option>
                  <option value="MALE">Nam</option>
                  <option value="FEMALE">Nữ</option>
                </select>
              </label>
            )}
            {asksPlace && (
              <div className="text-sm">
                {!useCustomCoords && (
                  <label className="block">
                    <span className="mb-1 block text-slate-600">
                      Nơi sinh{" "}
                      {!has("WESTERN_ASTROLOGY") && (
                        <span className="text-slate-500">(không bắt buộc, để chỉnh giờ theo mặt trời)</span>
                      )}
                    </span>
                    <select
                      required={has("WESTERN_ASTROLOGY")}
                      value={provinceId}
                      onChange={(e) => setProvinceId(e.target.value)}
                      className={INPUT}
                    >
                      <option value="">Chưa chọn</option>
                      {VN_PROVINCES.map((p) => (
                        <option key={p.id} value={p.id}>
                          {p.name}
                          {p.formerProvinces.length > 0 ? ` (gồm ${p.formerProvinces.join(", ")} cũ)` : ""}
                        </option>
                      ))}
                    </select>
                  </label>
                )}
                <label className="mt-2 flex items-center gap-2 text-slate-600">
                  <input
                    type="checkbox"
                    checked={useCustomCoords}
                    onChange={(e) => setUseCustomCoords(e.target.checked)}
                  />
                  Tôi biết tọa độ nơi sinh
                </label>
                {useCustomCoords && (
                  <div className="mt-2 grid grid-cols-2 gap-2">
                    <input
                      type="number"
                      step="any"
                      min={-90}
                      max={90}
                      required
                      aria-label="Vĩ độ"
                      value={customLatitude}
                      onChange={(e) => setCustomLatitude(e.target.value)}
                      placeholder="Vĩ độ, 10.8"
                      className={INPUT}
                    />
                    <input
                      type="number"
                      step="any"
                      min={-180}
                      max={180}
                      required
                      aria-label="Kinh độ"
                      value={customLongitude}
                      onChange={(e) => setCustomLongitude(e.target.value)}
                      placeholder="Kinh độ, 106.7"
                      className={INPUT}
                    />
                  </div>
                )}
              </div>
            )}
            {asksRegion && (
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">
                  Miền <span className="text-slate-500">(chỉ cần nếu sinh từ 1955 đến 1975)</span>
                </span>
                <select value={region} onChange={(e) => setRegion(e.target.value)} className={INPUT}>
                  {REGION_OPTIONS.map((opt) => (
                    <option key={opt.value} value={opt.value}>
                      {opt.label}
                    </option>
                  ))}
                </select>
              </label>
            )}
          </div>

          <label className="mt-4 flex items-start gap-2 text-sm text-slate-700">
            <input
              type="checkbox"
              checked={remember}
              onChange={(e) => setRemember(e.target.checked)}
              className="mt-1"
            />
            <span>
              Nhớ thông tin này cho lần sau. Chỉ lưu trong trình duyệt này, ai dùng chung máy cũng có thể thấy, và
              bạn xóa được bất cứ lúc nào.
            </span>
          </label>

          {mode === "all" && ziweiSkipped && (
            <p className="mt-4 rounded-md bg-amber-50 px-3 py-2 text-sm text-amber-900">
              Tử Vi cần cả giờ sinh và giới tính. Thiếu một trong hai thì bài tổng hợp sẽ không có phần Tử Vi,
              các môn còn lại vẫn luận bình thường.
            </p>
          )}
          {has("WESTERN_ASTROLOGY") && (
            <p className="mt-4 text-xs text-slate-500">Chiêm tinh đọc giờ sinh theo giờ Việt Nam.</p>
          )}
        </section>
      )}

      {hasSettings && (
        <section className={`${CARD} space-y-6`}>
          <h2 className={HEADING}>
            {needsDate ? "4" : "3"}. Rút bài và tùy chọn
          </h2>

          {has("TAROT") && (
            <div className="space-y-3">
              <h3 className="text-sm font-semibold text-slate-900">Tarot</h3>
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">Kiểu trải bài</span>
                <select
                  value={spread}
                  onChange={(e) => {
                    setSpread(e.target.value as TarotSpreadName);
                    setPickedPositions([]);
                  }}
                  className={`${INPUT} max-w-md`}
                >
                  {SPREAD_OPTIONS.map((opt) => (
                    <option key={opt.value} value={opt.value}>
                      {opt.label} ({opt.cardCount === null ? "1 đến 10 lá" : `${opt.cardCount} lá`})
                    </option>
                  ))}
                </select>
              </label>

              {spread === "FREE_FORM" && (
                <label className="block text-sm">
                  <span className="mb-1 block text-slate-600">Số lá muốn bốc (các lá không mang tên vị trí)</span>
                  <input
                    type="number"
                    min={1}
                    max={TAROT_MAX_CARDS}
                    value={freeFormCount}
                    onChange={(e) => {
                      const clamped = Math.min(TAROT_MAX_CARDS, Math.max(1, Number(e.target.value) || 1));
                      setFreeFormCount(clamped);
                      setPickedPositions((prev) => prev.slice(0, clamped));
                    }}
                    className="w-24 rounded-md border border-slate-300 px-3 py-2 text-slate-900"
                  />
                </label>
              )}

              <label className="flex items-center gap-2 text-sm text-slate-700">
                <input
                  type="checkbox"
                  checked={pickCardsMyself}
                  onChange={(e) => {
                    setPickCardsMyself(e.target.checked);
                    if (!e.target.checked) setPickedPositions([]);
                  }}
                />
                Tôi muốn tự tay chọn lá
              </label>
              {pickCardsMyself && (
                <TarotRitual cardsNeeded={tarotCardsNeeded} picked={pickedPositions} onChange={setPickedPositions} />
              )}
              {pickCardsMyself && pickedPositions.length !== tarotCardsNeeded && (
                <p className="text-xs text-amber-700">
                  Còn thiếu {tarotCardsNeeded - pickedPositions.length} lá. Nếu gửi bây giờ, bài sẽ được rút từ trên
                  bộ xuống thay cho lựa chọn của bạn.
                </p>
              )}
            </div>
          )}

          {has("ICHING") && (
            <div className="space-y-3">
              <h3 className="text-sm font-semibold text-slate-900">Kinh Dịch</h3>
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">Cách gieo quẻ</span>
                <select
                  value={ichingMethod}
                  onChange={(e) => setIChingMethod(e.target.value as IChingCastingMethod)}
                  className={`${INPUT} max-w-md`}
                >
                  {ICHING_METHOD_OPTIONS.map((opt) => (
                    <option key={opt.value} value={opt.value}>
                      {opt.label}
                    </option>
                  ))}
                </select>
              </label>
              {ichingMethod === "MAI_HOA_NUMBER" && (
                <div className="grid max-w-md grid-cols-2 gap-3">
                  <label className="block text-sm">
                    <span className="mb-1 block text-slate-600">Số thứ nhất</span>
                    <input
                      type="number"
                      required
                      min={1}
                      value={ichingUpperNumber}
                      onChange={(e) => setIChingUpperNumber(e.target.value)}
                      className={INPUT}
                    />
                  </label>
                  <label className="block text-sm">
                    <span className="mb-1 block text-slate-600">Số thứ hai</span>
                    <input
                      type="number"
                      required
                      min={1}
                      value={ichingLowerNumber}
                      onChange={(e) => setIChingLowerNumber(e.target.value)}
                      className={INPUT}
                    />
                  </label>
                </div>
              )}
            </div>
          )}

          {has("FENGSHUI_KUA") && (
            <div className="space-y-3">
              <h3 className="text-sm font-semibold text-slate-900">Phong Thủy Bát Trạch</h3>
              <label className="block text-sm">
                <span className="mb-1 block text-slate-600">Hướng nhà hoặc hướng phòng</span>
                <select
                  value={fsFacing}
                  onChange={(e) => setFsFacing(e.target.value as CompassDirectionName | "")}
                  className={`${INPUT} max-w-md`}
                >
                  <option value="">Chưa xác định</option>
                  {DIRECTION_OPTIONS.map((opt) => (
                    <option key={opt.value} value={opt.value}>
                      {opt.label}
                    </option>
                  ))}
                </select>
              </label>
              {fsFacing === "" && (
                <p className="text-xs text-amber-700">
                  Chưa có hướng thì chỉ biết Cung Phi của bạn, chưa nói được nhà hợp hay không.
                </p>
              )}
            </div>
          )}
        </section>
      )}

      {error && (
        <div role="alert" className="rounded-md bg-rose-50 px-4 py-3 text-sm text-rose-800">
          <p>{error}</p>
          <p className="mt-1 text-xs">
            Chi tiết nằm ở{" "}
            <Link href="/nhat-ky" className="font-medium underline underline-offset-2">
              Nhật ký
            </Link>
            , có nút sao chép để gửi khi cần báo lỗi.
          </p>
        </div>
      )}

      <div className="sticky bottom-0 -mx-4 border-t border-slate-200 bg-slate-50/95 px-4 py-3 backdrop-blur sm:mx-0 sm:px-0">
        <button
          type="submit"
          disabled={submitting}
          className="w-full rounded-md bg-son px-4 py-4 text-base font-semibold text-white hover:bg-son-dam disabled:opacity-50"
        >
          {submitting ? "Đang luận…" : "Xem luận giải"}
        </button>
      </div>
    </form>
  );
}
