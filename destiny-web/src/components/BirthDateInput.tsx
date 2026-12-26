"use client";

import { useEffect, useState } from "react";
import { lunarToSolar } from "@/lib/api";
import { describeApiError } from "@/lib/labels";

export const INPUT = "w-full rounded-md border border-slate-400 bg-white px-3 py-2.5 text-base text-slate-900";
export const CARD = "border border-slate-300 bg-white p-5 shadow-sm outline outline-1 -outline-offset-8 outline-slate-200 sm:p-9 lg:p-10";
export const HEADING = "mb-4 font-display text-2xl font-semibold text-slate-900";

export interface BirthFields {
  day: string;
  month: string;
  year: string;
  leap: boolean;
}

/** `yyyy-MM-dd`, or null for a date that does not exist, such as 31/2. */
export function solarIso({ day, month, year }: BirthFields): string | null {
  const iso = `${year}-${month.padStart(2, "0")}-${day.padStart(2, "0")}`;
  const parsed = new Date(`${iso}T00:00:00Z`);
  // Some engines roll 31/2 over to March instead of rejecting it.
  return !Number.isNaN(parsed.getTime()) && parsed.toISOString().startsWith(iso) ? iso : null;
}

export function noSuchDate({ day, month, year }: BirthFields): string {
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

/** Day, month, year and the lunar tick, with the date read back underneath. */
export function BirthDateInput({
  birth,
  onBirth,
  isLunar,
  onLunar,
}: {
  birth: BirthFields;
  onBirth: (birth: BirthFields) => void;
  isLunar: boolean;
  onLunar: (isLunar: boolean) => void;
}) {
  return (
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
              onChange={(e) => onBirth({ ...birth, [key]: e.target.value })}
              className={INPUT}
            />
          ))}
        </div>
        {isLunar && (
          <label className="mt-2 flex items-center gap-2 text-slate-600">
            <input
              type="checkbox"
              checked={birth.leap}
              onChange={(e) => onBirth({ ...birth, leap: e.target.checked })}
            />
            Sinh vào tháng nhuận
          </label>
        )}
      </fieldset>
      <label className="mt-2 flex items-center gap-2 text-slate-600">
        <input type="checkbox" checked={isLunar} onChange={(e) => onLunar(e.target.checked)} />
        Ngày trên là ngày âm lịch
      </label>
      <BirthDateEcho isLunar={isLunar} birth={birth} />
    </div>
  );
}
