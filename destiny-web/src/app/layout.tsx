import type { Metadata } from "next";
import Link from "next/link";
import { Be_Vietnam_Pro, Cormorant_Garamond, Geist_Mono, Literata } from "next/font/google";
import { Disclaimer } from "@/components/Disclaimer";
import { NavLink } from "@/components/NavLink";
import "./globals.css";

/**
 * Be Vietnam Pro, not Geist.
 *
 * Geist was loaded with `subsets: ["latin"]`, which does not cover Vietnamese
 * diacritics - so every ế, ữ and ọ on a Vietnamese-first product fell back to
 * a system font mid-sentence. (It never actually rendered at all, because
 * globals.css also set `font-family: Arial` on body and won; fixing only that
 * would have surfaced the subset problem instead of the Arial one.) Be Vietnam
 * Pro is drawn for this language and covers it properly.
 */
const sans = Be_Vietnam_Pro({
  variable: "--font-be-vietnam",
  subsets: ["latin", "vietnamese"],
  weight: ["400", "500", "600", "700"],
  display: "swap",
});

/** Headings. Covers Vietnamese, unlike most display serifs. */
const cormorant = Cormorant_Garamond({
  variable: "--font-cormorant",
  subsets: ["latin", "vietnamese"],
  weight: ["500", "600", "700"],
  style: ["normal", "italic"],
  display: "swap",
});

/** The body of a reading: drawn for long texts on a screen. */
const literata = Literata({
  variable: "--font-literata",
  subsets: ["latin", "vietnamese"],
  style: ["normal", "italic"],
  display: "swap",
});

/** Kept for calculation ids and hashes, which are hex and never Vietnamese. */
const geistMono = Geist_Mono({
  variable: "--font-geist-mono",
  subsets: ["latin"],
  display: "swap",
});

export const metadata: Metadata = {
  title: { default: "Destiny OS", template: "%s · Destiny OS" },
  description: "Xem Bát Tự, Tử Vi, Thần số học và Tarot cho một chuyện bạn đang cân nhắc.",
};

const NAV_ITEMS = [
  { href: "/trung-tam-quyet-dinh", label: "Xem luận giải" },
  { href: "/tuong-hop", label: "Hai người" },
  { href: "/bai-mau", label: "Bài mẫu" },
  { href: "/lich-su", label: "Lịch sử" },
];

/** Reference and diagnostic pages: reachable everywhere, but not what a visitor came for. */
const FOOTER_ITEMS = [
  { href: "/he-thong", label: "Hệ thống và phương pháp" },
  { href: "/nhat-ky", label: "Nhật ký lỗi" },
];

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="vi"
      className={`${sans.variable} ${cormorant.variable} ${literata.variable} ${geistMono.variable} h-full antialiased`}
    >
      <body className="flex min-h-full flex-col bg-slate-50 font-sans text-slate-900">
        {/*
          Sticky, because the result page is long by nature - it carries a
          chart, an evidence trail and a conflict list that a user is meant to
          be able to compare against each other. Losing the nav at the top of
          that is what made "kéo xuống liên tục" feel like being stranded.
        */}
        <header className="print:hidden sticky top-0 z-30 border-b border-slate-200 bg-white/90 backdrop-blur">
          <div className="mx-auto flex w-full max-w-[1600px] flex-wrap items-center justify-between gap-x-2 gap-y-1 px-4 py-3 sm:px-6 lg:px-10">
            <Link href="/" className="flex shrink-0 items-center gap-2 font-display text-2xl font-bold text-slate-900">
              <span aria-hidden className="flex h-8 w-8 items-center justify-center bg-son text-sm font-bold text-white">
                洛
              </span>
              Destiny OS
            </Link>
            <nav className="flex flex-wrap items-center gap-1">
              {NAV_ITEMS.map((item) => (
                <NavLink key={item.href} href={item.href} label={item.label} />
              ))}
            </nav>
          </div>
        </header>
        {/*
          The shell is deliberately wide (1600px) and each page narrows itself
          to what its own content needs, rather than the shell capping every
          page at a reading width. A result page is a dashboard - a chart, a
          sidebar and an evidence table meant to be seen together - while an
          article-shaped page still sets its own `max-w-*`. Capping here at
          max-w-5xl forced the dashboard into a column and produced the
          endless scroll this replaces.
        */}
        <main className="mx-auto w-full max-w-[1600px] flex-1 px-4 py-6 sm:px-6 lg:px-10">
          {children}
        </main>
        <footer className="mt-10 bg-da text-slate-200 print:bg-transparent">
          <nav aria-label="Trang phụ" className="print:hidden flex flex-wrap justify-center gap-x-6 gap-y-2 px-4 pt-6 text-sm">
            {FOOTER_ITEMS.map((item) => (
              <Link key={item.href} href={item.href} className="text-slate-100 underline-offset-4 hover:underline">
                {item.label}
              </Link>
            ))}
          </nav>
          <Disclaimer />
        </footer>
      </body>
    </html>
  );
}
