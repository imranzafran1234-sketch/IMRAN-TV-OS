import { useMemo, useState } from "react";
import { ArrowLeft, Search, X } from "lucide-react";
import type { AppCategory, CardScale, TvAppItem } from "../types/tvos";
import { AppIcon } from "./AppIcon";

interface AppLibraryViewProps {
  apps: TvAppItem[];
  usageMap: Record<string, number>;
  cardScale: CardScale;
  focusedIndex: number;
  onFocusIndex: (idx: number) => void;
  onLaunchApp: (app: TvAppItem) => void;
  onBack: () => void;
  onFilteredCountChange?: (count: number) => void;
}

const CATEGORIES: Array<{ id: AppCategory; label: string }> = [
  { id: "semua", label: "Semua" },
  { id: "penstriman", label: "Penstriman" },
  { id: "media", label: "Media" },
  { id: "utiliti", label: "Utiliti" },
  { id: "permainan", label: "Permainan" },
];

export function AppLibraryView({
  apps,
  usageMap,
  cardScale,
  focusedIndex,
  onFocusIndex,
  onLaunchApp,
  onBack,
}: AppLibraryViewProps) {
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState<AppCategory>("semua");

  const filteredApps = useMemo(() => {
    const q = query.trim().toLowerCase();
    return apps.filter((app) => {
      if (category !== "semua" && app.category !== category) return false;
      if (!q) return true;
      return (
        app.name.toLowerCase().includes(q) ||
        app.packageName.toLowerCase().includes(q) ||
        app.description.toLowerCase().includes(q)
      );
    });
  }, [apps, query, category]);

  const cardMinH =
    cardScale === "large" ? "min-h-[160px]" : cardScale === "compact" ? "min-h-[118px]" : "min-h-[138px]";

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            IMRAN App Library
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            {filteredApps.length} daripada {apps.length} aplikasi pratonton Tanix TX6 · Dalam APK natif, senarai ini dikesan secara automatik melalui PackageManager Android 9.
          </p>
        </div>

        <button
          type="button"
          onClick={onBack}
          className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 whitespace-nowrap"
        >
          <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
          Kembali ke Utama
        </button>
      </div>

      {/* Search + Category Segmented Bar */}
      <div className="flex flex-col md:flex-row gap-4 md:items-center justify-between">
        <div className="relative flex-1 max-w-xl">
          <Search className="h-4 w-4 text-slate-400 absolute left-4 top-1/2 -translate-y-1/2 pointer-events-none" />
          <input
            type="text"
            value={query}
            onChange={(e) => {
              setQuery(e.target.value);
              onFocusIndex(0);
            }}
            placeholder="Cari nama aplikasi atau nama pakej..."
            aria-label="Cari aplikasi"
            className="w-full pl-11 pr-10 py-3 rounded-xl bg-[#0C1017] border border-white/10 text-sm text-white placeholder:text-slate-500 focus:outline-none focus:border-[var(--tv-accent)] transition-colors"
          />
          {query && (
            <button
              type="button"
              onClick={() => setQuery("")}
              aria-label="Padam carian"
              className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-white cursor-pointer"
            >
              <X className="h-4 w-4" />
            </button>
          )}
        </div>

        <div className="flex items-center gap-1 p-1 rounded-xl bg-[#0C1017] border border-white/[0.08] overflow-x-auto">
          {CATEGORIES.map((cat) => {
            const active = category === cat.id;
            return (
              <button
                key={cat.id}
                type="button"
                onClick={() => {
                  setCategory(cat.id);
                  onFocusIndex(0);
                }}
                className="px-3.5 py-2 rounded-lg text-xs font-medium whitespace-nowrap shrink-0 cursor-pointer transition-colors"
                style={{
                  backgroundColor: active ? "var(--tv-accent-soft)" : "transparent",
                  color: active ? "var(--tv-accent)" : "rgba(203,213,225,0.75)",
                }}
              >
                {cat.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* App Grid */}
      {filteredApps.length === 0 ? (
        <div className="rounded-2xl bg-[#0C1017] border border-white/10 p-12 text-center">
          <p className="text-base text-white font-medium">Tiada aplikasi sepadan dengan carian anda.</p>
          <p className="text-sm text-slate-400 mt-1">Cuba kata kunci lain atau pilih kategori Semua.</p>
          <button
            type="button"
            onClick={() => {
              setQuery("");
              setCategory("semua");
            }}
            className="mt-5 px-5 py-2.5 rounded-xl text-xs font-medium text-[#05070A] cursor-pointer"
            style={{ backgroundColor: "var(--tv-accent)" }}
          >
            Set Semula Carian
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
          {filteredApps.map((app, i) => {
            const isFocused = focusedIndex === i;
            const count = usageMap[app.id] ?? app.defaultUsage;
            return (
              <button
                key={app.id}
                type="button"
                data-focus-idx={i}
                onMouseEnter={() => onFocusIndex(i)}
                onClick={() => onLaunchApp(app)}
                className={`tv-card rounded-2xl bg-[#0C1017] p-5 text-left cursor-pointer flex flex-col justify-between ${cardMinH} ${
                  isFocused ? "tv-card-focused" : ""
                }`}
              >
                <div className="flex items-start justify-between gap-3">
                  <div
                    className="h-12 w-12 rounded-xl flex items-center justify-center shrink-0"
                    style={{
                      backgroundColor: `${app.accentHex}22`,
                      color: app.accentHex,
                    }}
                  >
                    <AppIcon iconKey={app.iconKey} className="h-6 w-6" />
                  </div>
                  <div className="text-right text-[11px] text-slate-400 leading-snug tabular-nums">
                    <div>{app.isLeanback ? "Leanback TV" : "Standard"}</div>
                    <div className="text-slate-500" style={{ fontFamily: "var(--font-mono)" }}>
                      {count}× dibuka
                    </div>
                  </div>
                </div>

                <div className="mt-4">
                  <h2 className="text-lg font-semibold text-white truncate">{app.name}</h2>
                  <p className="text-xs text-slate-400 mt-1 line-clamp-2 leading-relaxed">{app.description}</p>
                  <p
                    className="text-[11px] text-slate-500 mt-2 truncate"
                    style={{ fontFamily: "var(--font-mono)" }}
                  >
                    {app.packageName}
                  </p>
                </div>
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
}
