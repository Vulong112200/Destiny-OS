import assert from "node:assert/strict";
import { test } from "node:test";
import { focusFirst, rankYears } from "./tuongHop.ts";

const year = (year, tuoi, menh) => ({
  year,
  aspects: [
    { id: "TUOI", system: "Tuổi", lean: tuoi },
    { id: "MENH", system: "Bản mệnh", lean: menh },
  ],
});

test("years rank by the chosen systems only, and a clash sinks below an even match", () => {
  const years = [year(1990, 1, -1), year(1991, 0, 0), year(1992, -1, 1)];
  assert.deepEqual(rankYears(years, ["Tuổi", "Bản mệnh"]).map((y) => y.year), [1991, 1990, 1992]);
  assert.deepEqual(rankYears(years, ["Tuổi"]).map((y) => y.year), [1990, 1991, 1992]);
  assert.deepEqual(rankYears(years, ["Bản mệnh"]).map((y) => y.year), [1992, 1991, 1990]);
});

test("focus comes first and nothing is lost or doubled", () => {
  const aspects = ["A", "B", "C"].map((id) => ({ id }));
  assert.deepEqual(focusFirst(aspects, ["C", "X"]).map((a) => a.id), ["C", "A", "B"]);
});
