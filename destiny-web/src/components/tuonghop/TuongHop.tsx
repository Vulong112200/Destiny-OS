"use client";

import { useRef, useState, useSyncExternalStore, type FormEvent } from "react";
import { comparePeople, lunarToSolar, searchPartners } from "@/lib/api";
import { hourName } from "@/lib/laSo";
import { describeApiError } from "@/lib/labels";
import { parseProfile, readProfile, subscribeProfile } from "@/lib/savedProfile";
import {
  RELATIONS,
  type CompatibilityResponse,
  type PartnerSearchResponse,
  type PersonInput,
  type RelationId,
} from "@/lib/tuongHop";
import { BirthDateInput, CARD, HEADING, INPUT, noSuchDate, solarIso, type BirthFields } from "../BirthDateInput";
import { choiceCard } from "../ScenarioPicker";
import { PairResult } from "./PairResult";
import { SearchResult } from "./SearchResult";

type Mode = "pair" | "search";

interface PersonForm {
  name: string;
  birth: BirthFields;
  isLunar: boolean;
  time: string;
  gender: string;
  region: string;
}

const EMPTY: PersonForm = {
  name: "",
  birth: { day: "", month: "", year: "", leap: false },
  isLunar: false,
  time: "",
  gender: "",
  region: "",
};

/** Years when North and South ran different clocks, so the server needs to know which. */
function needsRegion(p: PersonForm): boolean {
  const year = Number(p.birth.year);
  return year >= 1955 && year <= 1975;
}

async function toInput(p: PersonForm): Promise<PersonInput> {
  const { day, month, year, leap } = p.birth;
  const birthDate = p.isLunar
    ? await lunarToSolar({ day: Number(day), month: Number(month), year: Number(year), leap })
    : solarIso(p.birth);
  if (!birthDate) throw new RangeError(noSuchDate(p.birth));
  return {
    name: p.name.trim(),
    birthDate,
    birthTime: p.time || null,
    gender: p.gender,
    region: needsRegion(p) ? p.region : null,
  };
}

type Answer =
  | { mode: "pair"; relation: RelationId; data: CompatibilityResponse }
  | { mode: "search"; relation: RelationId; data: PartnerSearchResponse };

export function TuongHop({ initialMode }: { initialMode: Mode }) {
  const [mode, setMode] = useState<Mode>(initialMode);
  const [relation, setRelation] = useState<RelationId>("LOVER");
  const [me, setMe] = useState(EMPTY);
  const [other, setOther] = useState(EMPTY);
  const [partnerGender, setPartnerGender] = useState("");
  const [answer, setAnswer] = useState<Answer | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const resultRef = useRef<HTMLDivElement>(null);
  const saved = parseProfile(useSyncExternalStore(subscribeProfile, readProfile, () => null));
  const them = RELATIONS.find((r) => r.id === relation)!.them;

  function fillFromSaved() {
    if (!saved) return;
    const [year, month, day] = saved.birthDate.split("-");
    setMe({
      name: saved.callName || saved.fullName,
      birth: { day: String(Number(day)), month: String(Number(month)), year, leap: false },
      isLunar: false,
      time: saved.birthTime,
      gender: saved.gender,
      region: saved.region === "UNKNOWN" ? "" : saved.region,
    });
  }

  async function submit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const first = await toInput(me);
      setAnswer(
        mode === "pair"
          ? { mode, relation, data: await comparePeople(relation, first, await toInput(other)) }
          : { mode, relation, data: await searchPartners(relation, first, partnerGender) },
      );
      requestAnimationFrame(() => resultRef.current?.focus());
    } catch (err) {
      setAnswer(null);
      setError(err instanceof RangeError ? err.message : describeApiError(err).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="space-y-6">
      <form onSubmit={submit} className="space-y-6 print:hidden">
        <section className={CARD}>
          <fieldset>
            <legend className={HEADING}>1. Bạn muốn làm gì?</legend>
            <div className="grid gap-3 sm:grid-cols-2">
              {(
                [
                  ["pair", "Xem hai người cụ thể", "Có ngày sinh của cả hai."],
                  ["search", "Tìm người hợp với tôi", "Chỉ cần ngày sinh của bạn."],
                ] as const
              ).map(([id, label, blurb]) => (
                <label key={id} className={choiceCard(mode === id)}>
                  <input type="radio" name="mode" checked={mode === id} onChange={() => setMode(id)} className="sr-only" />
                  <span className="block font-medium">{label}</span>
                  <span className="mt-1 block text-sm text-slate-600">{blurb}</span>
                </label>
              ))}
            </div>
          </fieldset>
          <fieldset className="mt-8">
            <legend className={HEADING}>2. Người ấy là ai với bạn?</legend>
            <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
              {RELATIONS.map((r) => (
                <label key={r.id} className={choiceCard(relation === r.id)}>
                  <input
                    type="radio"
                    name="relation"
                    checked={relation === r.id}
                    onChange={() => setRelation(r.id)}
                    className="sr-only"
                  />
                  <span className="block font-medium">{r.label}</span>
                  <span className="mt-1 block text-sm text-slate-600">{r.blurb}</span>
                </label>
              ))}
            </div>
          </fieldset>
        </section>

        <section className={CARD}>
          <h2 className={HEADING}>3. Ngày sinh</h2>
          {saved && (
            <button
              type="button"
              onClick={fillFromSaved}
              className="mb-4 text-sm font-medium text-slate-700 underline underline-offset-4"
            >
              Điền thông tin của tôi đã nhớ trên máy này
            </button>
          )}
          <div className={mode === "pair" ? "grid gap-10 md:grid-cols-2" : "max-w-md"}>
            <PersonFields title="Bạn" value={me} onChange={setMe} named={mode === "pair"} />
            {mode === "pair" ? (
              <PersonFields title={`Người kia (${them})`} value={other} onChange={setOther} named />
            ) : (
              <GenderSelect label={`Tìm ${them} là nam hay nữ`} value={partnerGender} onChange={setPartnerGender} />
            )}
          </div>
          <p className="mt-6 text-sm text-slate-600">
            Ngày sinh gửi đi để tính rồi bỏ, máy chủ không lưu. Muốn giữ kết quả thì in ra hoặc lưu PDF.
          </p>
          <button
            type="submit"
            disabled={busy}
            className="mt-4 w-full bg-son px-6 py-3 font-medium text-white hover:opacity-90 disabled:opacity-60 sm:w-auto"
          >
            {busy ? "Đang tính" : mode === "pair" ? "Xem hai người" : "Tìm người hợp"}
          </button>
          {error && (
            <p role="alert" className="mt-4 border-l-4 border-rose-600 bg-rose-50 px-4 py-3 text-rose-900">
              {error}
            </p>
          )}
        </section>
      </form>

      <div ref={resultRef} tabIndex={-1} className="scroll-mt-24 outline-none">
        {answer?.mode === "pair" && <PairResult relation={answer.relation} data={answer.data} />}
        {answer?.mode === "search" && <SearchResult relation={answer.relation} data={answer.data} />}
      </div>
    </div>
  );
}

function PersonFields({
  title,
  value,
  onChange,
  named,
}: {
  title: string;
  value: PersonForm;
  onChange: (value: PersonForm) => void;
  named: boolean;
}) {
  const set = (patch: Partial<PersonForm>) => onChange({ ...value, ...patch });
  return (
    <fieldset className="min-w-0 space-y-4">
      <legend className="mb-3 font-display text-xl font-semibold text-son">{title}</legend>
      {named && (
        <label className="block text-sm">
          <span className="mb-1 block text-slate-600">Tên gọi</span>
          <input
            type="text"
            required
            pattern=".*\S.*"
            maxLength={40}
            value={value.name}
            onChange={(e) => set({ name: e.target.value })}
            className={INPUT}
          />
        </label>
      )}
      <BirthDateInput
        birth={value.birth}
        onBirth={(birth) => set({ birth })}
        isLunar={value.isLunar}
        onLunar={(isLunar) => set({ isLunar })}
      />
      <label className="block text-sm">
        <span className="mb-1 block text-slate-600">
          Giờ sinh <span className="text-slate-500">(bỏ trống nếu không biết)</span>
        </span>
        <input type="time" value={value.time} onChange={(e) => set({ time: e.target.value })} className={INPUT} />
        {value.time && <span className="mt-2 block font-medium text-slate-900">Giờ {hourName(value.time)}</span>}
      </label>
      <GenderSelect label="Giới tính" value={value.gender} onChange={(gender) => set({ gender })} />
      {needsRegion(value) && (
        <label className="block text-sm">
          <span className="mb-1 block text-slate-600">Sinh ở miền nào (thời ấy hai miền dùng giờ khác nhau)</span>
          <select required value={value.region} onChange={(e) => set({ region: e.target.value })} className={INPUT}>
            <option value="">Chưa chọn</option>
            <option value="NORTH">Miền Bắc</option>
            <option value="SOUTH">Miền Nam</option>
          </select>
        </label>
      )}
    </fieldset>
  );
}

function GenderSelect({ label, value, onChange }: { label: string; value: string; onChange: (value: string) => void }) {
  return (
    <label className="mt-4 block text-sm">
      <span className="mb-1 block text-slate-600">{label}</span>
      <select required value={value} onChange={(e) => onChange(e.target.value)} className={INPUT}>
        <option value="">Chưa chọn</option>
        <option value="MALE">Nam</option>
        <option value="FEMALE">Nữ</option>
      </select>
    </label>
  );
}
