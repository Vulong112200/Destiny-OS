import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { buildBook, buildVolume, closingLines, ENGINE_ORDER, pinnaclesOf, splitOpening, volumeEngines, VOLUMES, wordCount } from "./book.ts";

const { result } = JSON.parse(readFileSync(new URL("../data/bai-mau.json", import.meta.url), "utf8"));
const readings = result.evidence.filter((e) => e.ruleId.endsWith("_READING"));
const book = buildBook(result.evidence);
const chapters = book.flatMap((p) => p.chapters);

test("every section is bound exactly once, except what only a volume prints", () => {
  const texts = (sections) => sections.map((s) => `${s.engine}|${s.title}|${s.text}`).sort();
  assert.deepEqual(
    texts(chapters.flatMap((c) => c.sections)),
    texts(readings.flatMap((e) => e.fact.sections.filter((s) => !s.deep).map((s) => ({ ...s, engine: e.engine })))),
  );
  assert.deepEqual(
    chapters.filter((c) => c.topic !== "DUONG_VAN").flatMap((c) => c.timelines.map((t) => t.title)).sort(),
    readings.flatMap((e) => e.fact.timelines.filter((t) => t.periods.some((p) => p.text)).map((t) => t.title)).sort(),
  );
});

test("chapters are numbered without gaps, and none falls through to the leftovers", () => {
  assert.deepEqual(chapters.map((c) => c.number), chapters.map((_, i) => i + 1));
  assert.ok(chapters.length >= 40);
  assert.equal(chapters.some((c) => c.topic === "KHAC"), false);
  assert.ok(closingLines(book).length >= 12);
});

test("an unknown topic is kept, not lost", () => {
  const extra = structuredClone(result.evidence);
  extra.find((e) => e.ruleId === "BAZI_READING").fact.sections[0].topic = "CHUA_BIET";
  const last = buildBook(extra).flatMap((p) => p.chapters).find((c) => c.topic === "KHAC");
  assert.equal(last.sections.length, 1);
});

test("older results and one-card runs keep the plain layout", () => {
  const old = structuredClone(result.evidence);
  old.forEach((e) => e.fact.sections?.forEach((s) => delete s.topic));
  assert.equal(buildBook(old), null);
  assert.equal(buildBook(result.evidence.filter((e) => e.engine === "TAROT")), null);
});

const volume = (engine) => buildVolume(result.evidence, engine).flatMap((p) => p.chapters);

test("every system in the sample has a volume, and only its own words are in it", () => {
  assert.deepEqual(volumeEngines(result.evidence), ENGINE_ORDER);
  assert.equal(new Set(Object.values(VOLUMES).map((v) => v.slug)).size, ENGINE_ORDER.length);
  for (const reading of readings.filter((e) => e.engine !== "TAROT")) {
    const own = volume(reading.engine);
    assert.deepEqual(own.flatMap((c) => c.sections.map((s) => s.text)).sort(), reading.fact.sections.map((s) => s.text).sort());
    assert.equal(own.flatMap((c) => c.timelines).length, reading.fact.timelines.length);
    const written = reading.fact.timelines.flatMap((t) => t.periods.flatMap((p) => [p.text, p.deep])).filter(Boolean);
    const printed = own.flatMap((c) => c.timelines.flatMap((t) => t.periods.map((p) => p.text))).join("\n\n");
    for (const text of written) assert.ok(printed.includes(text));
    assert.deepEqual(own.map((c) => c.number), own.map((_, i) => i + 1));
    assert.equal(own.some((c) => c.topic === "KHAC"), false);
    assert.ok(wordCount(buildVolume(result.evidence, reading.engine)) > 100);
  }
  const noReading = result.evidence.filter((e) => e.ruleId !== "WESTERN_ASTROLOGY_READING");
  assert.deepEqual(buildVolume(noReading, "WESTERN_ASTROLOGY"), []);
});

test("a Tarot volume tells each card once, in its own chapter", () => {
  const cards = volume("TAROT").filter((c) => c.card);
  const draws = result.evidence.filter((e) => e.ruleId === "TAROT_SEEDED_DRAW");
  assert.deepEqual(cards.map((c) => c.card.id).sort(), draws.map((d) => d.fact.cardId).sort());
  for (const c of cards) assert.equal(c.sections.length, 5);
  const texts = volume("TAROT").flatMap((c) => c.sections.map((s) => s.text));
  assert.equal(new Set(texts).size, texts.length);
  // Nothing the engine wrote may be lost when its digests are left out.
  const all = texts.join(" ");
  for (const d of draws) for (const key of ["general", "career", "finance", "relationship", "decision"]) assert.ok(all.includes(d.fact.meaning[key]));
});

test("a volume of an older result keeps every section, without topics or card meanings", () => {
  const old = structuredClone(result.evidence);
  old.forEach((e) => e.fact.sections?.forEach((s) => delete s.topic));
  old.filter((e) => e.ruleId === "TAROT_SEEDED_DRAW").forEach((e) => delete e.fact.meaning);
  for (const reading of old.filter((e) => e.ruleId.endsWith("_READING"))) {
    const own = buildVolume(old, reading.engine).flatMap((p) => p.chapters);
    assert.equal(own.flatMap((c) => c.sections).length, reading.fact.sections.length);
  }
});

test("splitOpening loses no words", () => {
  for (const { text } of chapters.flatMap((c) => c.sections)) {
    const { opening, rest } = splitOpening(text);
    assert.equal([opening, rest].filter(Boolean).join(" ").replace(/\s+/g, " "), text.replace(/\s+/g, " "));
  }
});

test("a card name is never an opening line", () => {
  assert.equal(splitOpening("Knight of Cups (ngược). Lời mời đến chậm.").opening, null);
  assert.equal(splitOpening("Tiền của bạn đi theo vị thế. Rồi tới lượt bạn.").opening, "Tiền của bạn đi theo vị thế.");
});

test("the four pinnacles are read back from the numerology reading, one of them current", () => {
  const four = pinnaclesOf(result.evidence);
  assert.equal(four?.length, 4);
  assert.equal(four.filter((p) => p.current).length, 1);
  assert.ok(four.every((p) => /tuổi/.test(p.ages)));
  assert.equal(pinnaclesOf([]), null);
});
