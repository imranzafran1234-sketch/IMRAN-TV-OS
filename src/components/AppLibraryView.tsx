import { useMemo, useState } from "react";
import { Clock, Search, Star, X } from "lucide-react";
import type { AppCategory, CardScale, TvAppItem } from "../types/tvos";
import { AppIcon } from "./AppIcon";
import { ImranPageHeader } from "./ImranPageHeader";

interface AppLibraryViewProps {
  apps: TvAppItem[];
  usageMap: Record<string, number>;
  favoriteIds: string[];
  recentIds: string[];
  onToggleFavorite: (appId: string) => void;
  cardScale: CardScale;
  focusedIndex: number;
  onFocusIndex: (idx: number) => void;
  onLaunchApp: (app: TvAppItem) => void;
  onBack: () => void;
}

const CATEGORIES: Array<{ id: AppCategory; label: string }> = [
  { id: "semua", label: "Semua" },
  { id: "kegemaran", label: "Kegemaran" },
  { id: "terkini", label: "Baru Digunakan" },
  { id: "penstriman", label: "Penstriman" },
  { id: "media", label: "Media" },
  { id: "utiliti", label: "Utiliti" },
  { id: "permainan", label: "Permainan" },
];

export function AppLibraryView({
  apps,
  usageMap,
  favoriteIds,
  recentIds,
  onToggleFavorite,
  cardScale,
  focusedIndex,
  onFocusIndex,
  onLaunchApp,
  onBack,
}: AppLibraryViewProps) {
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState<AppCategory>("semua");

  const recentApps = useMemo(() => {
    const map = new Map(apps.map((a) => [a.id, a]));
    return recentIds.map((id) => map.get(id)).filter((a): a is TvAppItem => Boolean(a)).slice(0, 6);
  }, [apps, recentIds]);

  const filteredApps = useMemo(() => {
    const q = query.trim().toLowerCase();
    return apps.filter((app) => {
      if (category === "kegemaran" && !favoriteIds.includes(app.id)) return false;
      if (category === "terkini" && !recentIds.includes(app.id)) return false;
      if (
        category !== "semua" &&
        category !== "kegemaran" &&
        category !== "terkini" &&
        app.category !== category
      ) {
        return false;
      }
      if (!q) return true;
      return (
        app.name.toLowerCase().includes(q) ||
        app.packageName.toLowerCase().includes(q) ||
        app.description.toLowerCase().includes(q)
      );
    });
  }, [apps, query, category, favoriteIds, recentIds]);

  const cardMinH =
    cardScale === "large" ? "min-h-[164px]" : cardScale === "compact" ? "min-h-[122px]" : "min-h-[144px]";

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <ImranPageHeader
        sectionLabel="IMRAN APP LIBRARY 2.0"
        subtitle={`${filteredApps.length} daripada ${apps.length} aplikasi · Dalam APK natif Android 9, senarai dikesan terus melalui PackageManager.`}
        onBack={onBack}
      />

      {/* Recently Used Strip */}
      {recentApps.length > 0 && (
        <section className="space-y-2.5">
          <div className="flex items-center gap-2 text-xs font-semibold text-slate-300">
            <Clock className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} />
            <span>Baru Digunakan</span>
          </div>
          <div className="flex items-center gap-3 overflow-x-auto pb-1">
            {recentApps.map((app) => (
              <button
                key={`recent-${app.id}`}
                type="button"
                onClick={() => onLaunchApp(app)}
                className="tv-card shrink-0 rounded-2xl tv-glass px-4 py-2.5 flex items-center gap-3 cursor-pointer"
              >
                <div className="h-9 w-9 rounded-xl overflow-hidden ring-1 ring-white/10 shrink-0">
                  <AppIcon appId={app.id} iconKey={app.iconKey} className="h-9 w-9" />
                </div>
                <span className="text-xs font-semibold text-white whitespace-nowrap">{app.name}</span>
              </button>
            ))}
          </div>
        </section>
      )}

      {/* Search + Category Segmented Bar */}
      <div className="flex flex-col lg:flex-row gap-4 lg:items-center justify-between">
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
            className="w-full pl-11 pr-10 py-3 rounded-xl bg-[#070E1C]/90 border border-white/10 text-sm text-white placeholder:text-slate-500 focus:outline-none focus:border-[var(--tv-accent)] transition-colors"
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

        <div className="flex items-center gap-1 p-1 rounded-xl tv-glass overflow-x-auto">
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
                  color: active ? "var(--tv-accent)" : "rgba(203,213,225,0.78)",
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
        <div className="rounded-2xl tv-glass p-12 text-center">
          <p className="text-base text-white font-medium">Tiada aplikasi dalam pilihan ini.</p>
          <p className="text-sm text-slate-400 mt-1">Cuba kata kunci lain atau pilih kategori Semua.</p>
          <button
            type="button"
            onClick={() => {
              setQuery("");
              setCategory("semua");
            }}
            className="mt-5 px-5 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer"
            style={{ background: "var(--tv-accent-gradient)" }}
          >
            Set Semula Penapis
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
          {filteredApps.map((app, i) => {
            const isFocused = focusedIndex === i;
            const isFav = favoriteIds.includes(app.id);
            const count = usageMap[app.id] ?? app.defaultUsage;
            return (
              <div
                key={app.id}
                className={`tv-card relative rounded-2xl tv-glass p-5 text-left flex flex-col justify-between ${cardMinH} ${
                  isFocused ? "tv-card-focused" : ""
                }`}
                onMouseEnter={() => onFocusIndex(i)}
              >
                <div className="flex items-start justify-between gap-3">
                  <button
                    type="button"
                    data-focus-idx={i}
                    onClick={() => onLaunchApp(app)}
                    className="h-12 w-12 rounded-xl overflow-hidden shadow-md ring-1 ring-white/10 shrink-0 cursor-pointer"
                  >
                    <AppIcon appId={app.id} iconKey={app.iconKey} className="h-12 w-12" />
                  </button>

                  <div className="flex items-center gap-2">
                    <div className="text-right text-[11px] text-slate-400 leading-snug tabular-nums">
                      <div>{app.isLeanback ? "Leanback TV" : "Standard"}</div>
                      <div className="text-slate-500 font-mono">{count}×</div>
                    </div>
                    <button
                      type="button"
                      onClick={() => onToggleFavorite(app.id)}
                      aria-label={isFav ? `Buang ${app.name} daripada kegemaran` : `Tambah ${app.name} ke kegemaran`}
                      className="h-8 w-8 rounded-lg bg-white/[0.06] hover:bg-white/[0.12] flex items-center justify-center cursor-pointer"
                    >
                      <Star
                        className="h-4 w-4"
                        style={{
                          color: isFav ? "#fbbf24" : "#94a3b8",
                          fill: isFav ? "#fbbf24" : "none",
                        }}
                      />
                    </button>
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => onLaunchApp(app)}
                  className="mt-4 text-left cursor-pointer"
                >
                  <h2 className="text-lg font-semibold text-white truncate">{app.name}</h2>
                  <p className="text-xs text-slate-400 mt-1 line-clamp-2 leading-relaxed">{app.description}</p>
                  <p className="text-[11px] text-slate-500 mt-2 truncate font-mono">{app.packageName}</p>
                </button>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
