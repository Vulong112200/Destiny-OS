import { forgetNames } from "./viewerName";

/**
 * Birth details kept in this browser, only after the user ticks the box that
 * asks for it. They never go to the server from here.
 */
export interface SavedProfile {
  fullName: string;
  birthDate: string;
  birthTime: string;
  gender: "" | "MALE" | "FEMALE";
  region: string;
  provinceId: string;
  /** Name for the book cover; absent in profiles saved before it existed. */
  callName?: string;
}

const STORAGE_KEY = "destiny-os:ho-so";

/** The raw string, because `useSyncExternalStore` compares snapshots by identity. */
export function readProfile(): string | null {
  try {
    return window.localStorage.getItem(STORAGE_KEY);
  } catch {
    return null;
  }
}

export function parseProfile(raw: string | null): SavedProfile | null {
  try {
    const v = JSON.parse(raw ?? "null") as SavedProfile | null;
    const complete =
      v !== null &&
      [v.fullName, v.birthDate, v.birthTime, v.gender, v.region, v.provinceId].every((f) => typeof f === "string");
    return complete ? v : null;
  } catch {
    return null;
  }
}

/** `null` deletes it, together with every name kept for a book cover. */
export function writeProfile(profile: SavedProfile | null): void {
  if (!profile) forgetNames();
  try {
    if (profile) window.localStorage.setItem(STORAGE_KEY, JSON.stringify(profile));
    else window.localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Storage blocked or full: nothing is remembered, the form still works.
  }
  // Browsers only announce changes to other tabs.
  window.dispatchEvent(new StorageEvent("storage", { key: STORAGE_KEY }));
}

export function subscribeProfile(fn: () => void): () => void {
  window.addEventListener("storage", fn);
  return () => window.removeEventListener("storage", fn);
}
