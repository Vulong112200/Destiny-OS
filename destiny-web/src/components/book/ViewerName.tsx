"use client";

import { useSyncExternalStore } from "react";
import { readName } from "@/lib/viewerName";

const never = () => () => {};

/** The reader's name when this browser knows it, else the fallback. */
export function ViewerName({ calculationId, fallback }: { calculationId: string; fallback: string }) {
  return useSyncExternalStore(never, () => readName(calculationId), () => null) ?? fallback;
}
