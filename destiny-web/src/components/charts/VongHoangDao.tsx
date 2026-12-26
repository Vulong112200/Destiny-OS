import { labelOf } from "@/lib/labels";
import type { EvidenceDto, LabelRegistries } from "@/lib/types";

const SIGNS = ["ARIES", "TAURUS", "GEMINI", "CANCER", "LEO", "VIRGO", "LIBRA", "SCORPIO", "SAGITTARIUS", "CAPRICORN", "AQUARIUS", "PISCES"];
/** U+FE0E keeps the glyph a line drawing where the system would swap in an emoji. */
const text = (glyph: string) => `${glyph}\uFE0E`;
const POINTS = [
  ["SUN", "☉", "Mặt Trời"], ["MOON", "☽", "Mặt Trăng"], ["MERCURY", "☿", "Sao Thủy"], ["VENUS", "♀", "Sao Kim"],
  ["MARS", "♂", "Sao Hỏa"], ["JUPITER", "♃", "Sao Mộc"], ["SATURN", "♄", "Sao Thổ"], ["URANUS", "♅", "Thiên Vương"],
  ["NEPTUNE", "♆", "Hải Vương"],
] as const;
const C = 200;
/** Two glyphs closer than this many degrees would overlap. */
const GAP = 11;

/** The birth sky as a wheel: twelve signs, the bodies where they stood, and the angles between them. */
export function VongHoangDao({ evidence, labels }: { evidence: EvidenceDto[]; labels: LabelRegistries }) {
  const longitude = (name: string) => {
    const value = evidence.find((e) => e.ruleId === `ASTROLOGY_${name}`)?.fact.eclipticLongitudeDegrees;
    return typeof value === "number" ? value : null;
  };
  const bodies = POINTS.flatMap(([key, glyph, name]) => {
    const lon = longitude(key);
    return lon === null ? [] : [{ key, glyph, name, lon, at: lon }];
  }).sort((a, b) => a.lon - b.lon);
  if (bodies.length === 0) return null;
  // ponytail: one forward pass; a crowd straddling 0° Aries could still touch, relax both ways if it is ever seen.
  bodies.forEach((b, i) => {
    if (i > 0) b.at = Math.max(b.lon, bodies[i - 1].at + GAP);
  });

  const ascendant = longitude("ASCENDANT");
  // The rising sign sits on the left; the zodiac runs counter-clockwise from it.
  const start = ascendant === null ? 0 : Math.floor(ascendant / 30) * 30;
  const xy = (lon: number, r: number) => {
    const a = ((lon - start + 180) * Math.PI) / 180;
    // Rounded, so the server and the browser print the same digits.
    return [C + r * Math.cos(a), C - r * Math.sin(a)].map((v) => Math.round(v * 100) / 100);
  };
  const line = (lon: number, from: number, to: number) => {
    const [[x1, y1], [x2, y2]] = [xy(lon, from), xy(lon, to)];
    return { x1, y1, x2, y2 };
  };
  const aspects = evidence
    .filter((e) => e.ruleId.startsWith("ASTROLOGY_ASPECT_") && e.fact.aspectType !== "CONJUNCTION")
    .flatMap(({ fact }) => {
      const [a, b] = [longitude(String(fact.bodyA)), longitude(String(fact.bodyB))];
      return a === null || b === null ? [] : [{ a, b, easy: ["TRINE", "SEXTILE"].includes(String(fact.aspectType)) }];
    });

  return (
    <figure className="mx-auto max-w-lg break-inside-avoid">
      <svg
        viewBox="0 0 400 400"
        role="img"
        aria-label={`Vòng hoàng đạo lúc sinh: ${bodies.map((b) => `${b.name} ở ${labelOf(labels, "ZodiacSign", SIGNS[Math.floor(b.lon / 30)], "")}`).join(", ")}`}
        className="w-full text-slate-900"
      >
        <circle cx={C} cy={C} r="190" className="fill-slate-50 stroke-slate-500" />
        <circle cx={C} cy={C} r="152" className="fill-white stroke-slate-500" />
        <circle cx={C} cy={C} r="104" className="fill-none stroke-slate-300" />
        {SIGNS.map((sign, i) => {
          const [x, y] = xy(i * 30 + 15, 171);
          return (
            <g key={sign}>
              <line {...line(i * 30, 104, 190)} className="stroke-slate-300" />
              <text x={x} y={y + 1} textAnchor="middle" className="fill-son" style={{ fontSize: 16 }}>{text(String.fromCodePoint(0x2648 + i))}</text>
              <text x={x} y={y + 11} textAnchor="middle" className="fill-slate-700 font-sans" style={{ fontSize: 8.5 }}>
                {labelOf(labels, "ZodiacSign", sign, sign)}
              </text>
            </g>
          );
        })}
        {aspects.map(({ a, b, easy }, i) => {
          const [[x1, y1], [x2, y2]] = [xy(a, 104), xy(b, 104)];
          return (
            <line
              key={i} x1={x1} y1={y1} x2={x2} y2={y2} strokeWidth="1.3"
              strokeDasharray={easy ? undefined : "5 3"} className={easy ? "stroke-cat" : "stroke-hung"}
            />
          );
        })}
        {ascendant !== null && (
          <g className="stroke-son" strokeWidth="2">
            <line {...line(ascendant, 104, 152)} />
          </g>
        )}
        {bodies.map((b) => {
          const [x, y] = xy(b.at, 128);
          return (
            <g key={b.key}>
              <line {...line(b.lon, 104, 111)} className="stroke-slate-900" strokeWidth="1.5" />
              <text x={x} y={y + 7} textAnchor="middle" className="fill-slate-900" style={{ fontSize: 21 }}>{text(b.glyph)}</text>
            </g>
          );
        })}
      </svg>
      <figcaption className="mt-3 space-y-2 text-sm text-slate-700">
        <span className="flex flex-wrap justify-center gap-x-4 gap-y-1">
          {POINTS.filter(([key]) => longitude(key) !== null).map(([key, glyph, name]) => (
            <span key={key}><span aria-hidden className="text-base text-slate-900">{text(glyph)}</span> {name}</span>
          ))}
        </span>
        <span className="block text-center text-xs text-slate-600">
          Nét xanh liền: góc hòa hợp. Nét đỏ đứt: góc căng.{ascendant !== null && " Vạch đỏ son bên trái: Cung Mọc."}
        </span>
      </figcaption>
    </figure>
  );
}
