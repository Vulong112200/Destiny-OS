/**
 * The name printed on a book cover. It lives in this browser only: for the
 * session, or longer when the user ticked "remember". A shared link therefore
 * opens with no name on the cover.
 */
const PREFIX = "destiny-os:ten:";

export function readName(calculationId: string): string | null {
  try {
    return window.sessionStorage.getItem(PREFIX + calculationId) ?? window.localStorage.getItem(PREFIX + calculationId);
  } catch {
    return null;
  }
}

export function writeName(calculationId: string, name: string, keep: boolean): void {
  if (name === "") return;
  try {
    (keep ? window.localStorage : window.sessionStorage).setItem(PREFIX + calculationId, name);
  } catch {
    // Storage blocked or full: the cover simply has no name.
  }
}

export function forgetNames(): void {
  try {
    for (const store of [window.localStorage, window.sessionStorage]) {
      Object.keys(store)
        .filter((k) => k.startsWith(PREFIX))
        .forEach((k) => store.removeItem(k));
    }
  } catch {
    // Nothing was stored.
  }
}
