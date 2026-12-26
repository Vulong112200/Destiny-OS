import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { buildBook, closingLines, splitOpening } from "./book.ts";

const { result } = JSON.parse(readFileSync(new URL("../data/bai-mau.json", import.meta.url), "utf8"));
const readings = result.evidence.filter((e) => e.ruleId.endsWith("_READING"));
const book = buildBook(result.evidence);
const chapters = book.flatMap((p) => p.chapters);

test("every section and period is bound exactly once", () => {
  const texts = (sections) => sections.map((s) => `${s.engine}|${s.title}|${s.text}`).sort();
  assert.deepEqual(
    texts(chapters.flatMap((c) => c.sections)),
    texts(readings.flatMap((e) => e.fact.sections.map((s) => ({ ...s, engine: e.engine })))),
  );
  assert.deepEqual(
    chapters.filter((c) => c.topic !== "DUONG_VAN").flatMap((c) => c.timelines.map((t) => t.title)).sort(),
    readings.flatMap((e) => e.fact.timelines.map((t) => t.title)).sort(),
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
