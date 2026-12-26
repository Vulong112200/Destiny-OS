"use client";

import { useEffect } from "react";

/**
 * Prints the page, or saves it as PDF through the browser's own dialog.
 * Folded sections are opened for the paper copy and folded again afterwards;
 * listening to the print events covers Ctrl+P too.
 */
export function PrintButton() {
  useEffect(() => {
    let opened: HTMLDetailsElement[] = [];
    const before = () => {
      opened = [...document.querySelectorAll<HTMLDetailsElement>("main details:not([open])")].filter(
        (d) => !d.closest(".print\\:hidden"),
      );
      opened.forEach((d) => (d.open = true));
    };
    const after = () => {
      opened.forEach((d) => (d.open = false));
      opened = [];
    };
    window.addEventListener("beforeprint", before);
    window.addEventListener("afterprint", after);
    return () => {
      window.removeEventListener("beforeprint", before);
      window.removeEventListener("afterprint", after);
    };
  }, []);

  return (
    <button
      type="button"
      onClick={() => window.print()}
      className="font-medium text-slate-700 underline underline-offset-4 hover:text-slate-900"
    >
      In hoặc lưu PDF
    </button>
  );
}
