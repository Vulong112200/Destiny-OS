import type { SupportedScenarioType } from "./types";

/**
 * Results run in this browser, newest first.
 *
 * Holds only the id, the topic and the time. The question and the birth details
 * are never written here: this list outlives the tab and may be read by anyone
 * using the same computer.
 */
export interface RecentResult {
  id: string;
  scenario: SupportedScenarioType;
  at: string;
}

const CAP = 20;
const STORAGE_KEY = "destiny-os:lich-su";
const EMPTY: RecentResult[] = [];

let cached: RecentResult[] | null = null;
const listeners = new Set<() => void>();

function isRecent(value: unknown): value is RecentResult {
  const v = value as RecentResult | null;
  return typeof v?.id === "string" && typeof v.scenario === "string" && typeof v.at === "string";
}

function write(next: RecentResult[]) {
  cached = next;
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
  } catch {
    // Storage blocked or full: the list still works until the tab closes.
  }
  listeners.forEach((fn) => fn());
}

export function readRecent(): RecentResult[] {
  if (cached === null) {
    try {
      const parsed: unknown = JSON.parse(window.localStorage.getItem(STORAGE_KEY) ?? "[]");
      cached = Array.isArray(parsed) ? parsed.filter(isRecent) : EMPTY;
    } catch {
      cached = EMPTY;
    }
  }
  return cached;
}

/** The server has no list; `useSyncExternalStore` needs the same reference every time. */
export function readRecentOnServer(): RecentResult[] {
  return EMPTY;
}

export function rememberResult(id: string, scenario: SupportedScenarioType): void {
  // Another tab may have added to the list since this one last read it.
  cached = null;
  const rest = readRecent().filter((r) => r.id !== id);
  write([{ id, scenario, at: new Date().toISOString() }, ...rest].slice(0, CAP));
}

export function clearRecent(): void {
  write(EMPTY);
}

export function subscribeRecent(fn: () => void): () => void {
  const onStorage = (e: StorageEvent) => {
    if (e.key !== STORAGE_KEY && e.key !== null) return;
    cached = null;
    fn();
  };
  listeners.add(fn);
  window.addEventListener("storage", onStorage);
  return () => {
    listeners.delete(fn);
    window.removeEventListener("storage", onStorage);
  };
}
