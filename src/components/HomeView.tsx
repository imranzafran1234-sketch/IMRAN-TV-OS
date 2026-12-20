import {
  ArrowRight,
  Cpu,
  Film,
  Grid2X2,
  HardDrive,
  Mic,
  Settings,
  SlidersHorizontal,
  Sparkles,
  Wifi,
} from "lucide-react";
import { MEDIA_ASSETS } from "../data/tvApps";
import type { CardScale, ScreenId, TvAppItem } from "../types/tvos";
import { AppIcon } from "./AppIcon";

interface HomeViewProps {
  apps: TvAppItem[];
  usageMap: Record<string, number>;
  cardScale: CardScale;
  focusedIndex: number;
  onFocusIndex: (idx: number) => void;
  onNavigate: (screen: ScreenId) => void;
  onLaunchApp: (app: TvAppItem) => void;
}

function getGreeting(): string {
  const hour = new Date().getHours();
  if (hour < 12) return "Selamat Pagi";
  if (hour < 15) return "Selamat Tengah Hari";
  if (hour < 19) return "Selamat Petang";
  return "Selamat Malam";
}

export function HomeView({
  apps,
  usageMap,
  cardScale,
  focusedIndex,
  onFocusIndex,
  onNavigate,
  onLaunchApp,
}: HomeViewProps) {
  const frequentApps = [...apps]
    .sort((a, b) => (usageMap[b.id] ?? b.defaultUsage) - (usageMap[a.id] ?? a.defaultUsage))
    .slice(0, 5);

  const recommendedCinema = apps.find((a) => a.id === "netflix") ?? apps[0];
  const recommendedMusic = apps.find((a) => a.id === "spotify") ?? apps[1];

  const primaryCardMinH =
    cardScale === "large" ? "min-h-[156px]" : cardScale === "compact" ? "min-h-[118px]" : "min-h-[136px]";

  const recommendedApps = apps.filter((a) => a.recommended);
  const marqueeApps = recommendedApps.length > 0 ? recommendedApps : apps.slice(0, 4);
  const recommendedArtMap: Record<string, string> = {
    smarttube: MEDIA_ASSETS.mediaShowcase,
    netflix: MEDIA_ASSETS.recCinema,
    spotify: MEDIA_ASSETS.recMusic,
    kodi: MEDIA_ASSETS.wallpaper,
    disney: MEDIA_ASSETS.aiOrb,
    plex: MEDIA_ASSETS.recCinema,
  };

  // Spatial focus map for D-pad navigation:
  // 0: IMRAN AI Hero
  // 1: IMRAN MEDIA Showcase card
  // 2: Useful System Widget (opens IMRAN SYSTEM)
  // 3..6: 4 Recommended / Main App & Content cards
  // 7..11: Bottom Dock — 5 Favourite Apps
  // 12: Bottom Dock — Pusat Aplikasi (Library)
  // 13: Bottom Dock — Pusat Kawalan (Control Center)
  // 14: Bottom Dock — Tetapan (Settings)

  return (
    <div className="screen-enter w-full min-h-[calc(100vh-92px)] px-5 md:px-8 lg:px-10 2xl:px-14 pb-8 pt-2 flex flex-col justify-between gap-6">
      {/* BAHAGIAN ATAS: Aplikasi Disyorkan Besar (Animasi Bergerak Perlahan Ke Kanan) */}
      <section aria-label="Aplikasi disyorkan" className="w-full">
        <div className="flex items-center justify-between mb-3">
          <div className="flex items-center gap-2.5">
            <Sparkles className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
            <h2
              className="text-lg md:text-xl font-bold text-white tracking-tight"
              style={{ fontFamily: "var(--font-display)" }}
            >
              Aplikasi Disyorkan
            </h2>
          </div>
          <span className="text-xs text-slate-400 hidden sm:inline">
            Bergerak perlahan ke kanan · Halakan tetikus untuk berhenti seketika
          </span>
        </div>

        <div className="marquee-viewport relative w-full overflow-hidden rounded-3xl py-1">
          <div className="pointer-events-none absolute inset-y-0 left-0 w-8 md:w-12 z-10 bg-gradient-to-r from-[#040616]/22 to-transparent" />
          <div className="pointer-events-none absolute inset-y-0 right-0 w-8 md:w-12 z-10 bg-gradient-to-l from-[#040616]/22 to-transparent" />

          <div className="marquee-track-right">
            {[0, 1].map((dupIdx) => (
              <div key={dupIdx} className="flex items-stretch gap-5 pr-5" aria-hidden={dupIdx === 1}>
                {marqueeApps.map((app) => {
                  const art = recommendedArtMap[app.id] ?? MEDIA_ASSETS.aiOrb;
                  return (
                    <button
                      key={`${dupIdx}-${app.id}`}
                      type="button"
                      tabIndex={dupIdx === 1 ? -1 : 0}
                      onClick={() => onLaunchApp(app)}
                      className="tv-card group relative shrink-0 w-[320px] sm:w-[390px] xl:w-[440px] min-h-[168px] xl:min-h-[190px] overflow-hidden rounded-3xl bg-[#070E1C] p-6 text-left cursor-pointer flex flex-col justify-between"
                    >
                      <img
                        src={art}
                        alt=""
                        aria-hidden="true"
                        referrerPolicy="no-referrer"
                        className="absolute inset-0 h-full w-full object-cover opacity-55 transition-transform duration-700 group-hover:scale-105"
                      />
                      <div
                        className="absolute inset-0"
                        style={{
                          background: `linear-gradient(115deg, #03060D 12%, rgba(7,14,28,0.82) 56%, ${app.accentHex}38 100%)`,
                        }}
                      />

                      <div className="relative z-10 flex items-center justify-between gap-4">
                        <div className="h-16 w-16 rounded-2xl overflow-hidden shadow-lg shrink-0 ring-1 ring-white/15">
                          <AppIcon appId={app.id} iconKey={app.iconKey} className="h-16 w-16" />
                        </div>
                        <span className="text-[11px] font-medium uppercase tracking-wider text-slate-300">
                          {app.category}
                        </span>
                      </div>

                      <div className="relative z-10 mt-4">
                        <div className="flex items-end justify-between gap-3">
                          <div className="min-w-0">
                            <h3
                              className="text-xl xl:text-2xl font-bold text-white truncate"
                              style={{ fontFamily: "var(--font-display)" }}
                            >
                              {app.name}
                            </h3>
                            <p className="mt-1 text-xs text-slate-300 line-clamp-1">{app.description}</p>
                          </div>
                          <span
                            className="shrink-0 h-9 w-9 rounded-xl flex items-center justify-center text-[#03060D] transition-transform duration-300 group-hover:translate-x-0.5"
                            style={{ background: "var(--tv-accent-gradient)" }}
                          >
                            <ArrowRight className="h-4 w-4" />
                          </span>
                        </div>
                      </div>
                    </button>
                  );
                })}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* BAHAGIAN TENGAH: Adaptive AI Hero + Media Showcase + Useful Info Widget */}
      <section aria-label="Utama IMRAN TV OS" className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        {/* Card 0: Ruang Khas IMRAN AI (Adaptive AI Hero) */}
        <button
          type="button"
          data-focus-idx={0}
          onMouseEnter={() => onFocusIndex(0)}
          onClick={() => onNavigate("ai")}
          className={`tv-card group relative lg:col-span-6 overflow-hidden rounded-3xl bg-[#070E1C] text-left cursor-pointer min-h-[258px] lg:min-h-[300px] 2xl:min-h-[360px] flex flex-col justify-end p-7 2xl:p-9 ${
            focusedIndex === 0 ? "tv-card-focused" : ""
          }`}
        >
          <img
            src={MEDIA_ASSETS.aiOrb}
            alt="Ruang khas Adaptive AI IMRAN TV OS"
            referrerPolicy="no-referrer"
            className="absolute inset-0 h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
          />
          <div className="absolute inset-0 bg-gradient-to-t from-[#03060D] via-[#070E1C]/65 to-transparent" />
          <div className="relative z-10 max-w-xl">
            <div className="flex items-center gap-2 text-xs font-medium mb-2" style={{ color: "var(--tv-accent)" }}>
              <Sparkles className="h-4 w-4" />
              <span>IMRAN AI · Adaptive Smart TV Assistant</span>
            </div>
            <h1
              className="text-2xl sm:text-3xl md:text-4xl font-bold text-white leading-tight text-balance"
              style={{ fontFamily: "var(--font-display)" }}
            >
              {getGreeting()}, sedia untuk hiburan pintar?
            </h1>
            <p className="mt-2 text-sm text-slate-300 leading-relaxed max-w-md">
              Tanya soalan, cari cadangan filem, atau dapatkan panduan Tanix TX6 terus dari ruang tamu anda.
            </p>
            <div className="mt-4 flex flex-wrap items-center gap-4 text-xs font-medium">
              <span
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl text-[#03060D] font-semibold"
                style={{ background: "var(--tv-accent-gradient)" }}
              >
                Buka IMRAN AI <ArrowRight className="h-3.5 w-3.5" />
              </span>
              <span className="text-slate-300 inline-flex items-center gap-1.5">
                <Mic className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} />
                Input Suara & Teks
              </span>
            </div>
          </div>
        </button>

        {/* Card 1: IMRAN MEDIA Showcase */}
        <button
          type="button"
          data-focus-idx={1}
          onMouseEnter={() => onFocusIndex(1)}
          onClick={() => onNavigate("media")}
          className={`tv-card group relative lg:col-span-3 overflow-hidden rounded-3xl bg-[#070E1C] text-left cursor-pointer min-h-[258px] lg:min-h-[300px] 2xl:min-h-[360px] flex flex-col justify-end p-6 2xl:p-8 ${
            focusedIndex === 1 ? "tv-card-focused" : ""
          }`}
        >
          <img
            src={MEDIA_ASSETS.mediaShowcase}
            alt="Pusat media tempatan IMRAN MEDIA"
            referrerPolicy="no-referrer"
            className="absolute inset-0 h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
          />
          <div className="absolute inset-0 bg-gradient-to-t from-[#03060D] via-[#070E1C]/62 to-transparent" />
          <div className="relative z-10">
            <div className="inline-flex items-center gap-1.5 text-xs font-medium mb-1.5" style={{ color: "var(--tv-accent-3)" }}>
              <Film className="h-3.5 w-3.5" />
              <span>IMRAN MEDIA</span>
            </div>
            <h2 className="text-2xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
              Pusat Media
            </h2>
            <p className="mt-1.5 text-xs text-slate-300 leading-relaxed">
              Video 1080p, muzik ruang tamu dan galeri tempatan daripada storan atau USB.
            </p>
          </div>
        </button>

        {/* Card 2: Widget Maklumat Berguna (Tanix TX6 Status & Storage Summary) */}
        <button
          type="button"
          data-focus-idx={2}
          onMouseEnter={() => onFocusIndex(2)}
          onClick={() => onNavigate("system")}
          className={`tv-card lg:col-span-3 rounded-3xl tv-glass p-6 2xl:p-8 text-left cursor-pointer min-h-[258px] lg:min-h-[300px] 2xl:min-h-[360px] flex flex-col justify-between ${
            focusedIndex === 2 ? "tv-card-focused" : ""
          }`}
        >
          <div className="flex items-center justify-between gap-2">
            <span className="text-xs font-medium" style={{ color: "var(--tv-accent)" }}>
              IMRAN SYSTEM
            </span>
            <Cpu className="h-4 w-4 text-slate-400" />
          </div>

          <div className="space-y-4">
            <div>
              <div className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                Tanix TX6
              </div>
              <div className="text-xs text-slate-400 mt-0.5">Allwinner H6 · Android 9 (API 28)</div>
            </div>

            <div className="space-y-2.5 text-xs tabular-nums" style={{ fontFamily: "var(--font-mono)" }}>
              <div className="flex items-center justify-between">
                <span className="text-slate-400 font-sans">RAM Peranti</span>
                <span className="text-white">4 GB</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-400 font-sans">Storan Dalaman</span>
                <span className="text-white">55.26 GB</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-400 font-sans">Resolusi Paparan</span>
                <span className="text-white">1920 × 1080</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-400 font-sans">Rangkaian</span>
                <span className="inline-flex items-center gap-1" style={{ color: "var(--tv-accent)" }}>
                  <Wifi className="h-3 w-3" /> Sedia
                </span>
              </div>
            </div>
          </div>

          <div className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-200">
            Lihat info & kod Android <ArrowRight className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} />
          </div>
        </button>
      </section>

      {/* BAHAGIAN TENGAH 2: Kad Aplikasi Utama & Cadangan Kandungan */}
      <section aria-label="Cadangan aplikasi dan kandungan">
        <div className="flex items-center justify-between mb-3.5">
          <div>
            <h2 className="text-lg md:text-xl font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
              Cadangan Aplikasi & Kandungan
            </h2>
          </div>
          <span className="text-xs text-slate-400 hidden sm:inline">
            Guna D-pad atau tetikus untuk memilih · Tekan OK untuk buka
          </span>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 items-stretch">
          {/* Card 3: Cinema recommendation */}
          <button
            type="button"
            data-focus-idx={3}
            onMouseEnter={() => onFocusIndex(3)}
            onClick={() => onLaunchApp(recommendedCinema)}
            className={`tv-card group relative overflow-hidden rounded-2xl bg-[#070E1C] text-left cursor-pointer ${primaryCardMinH} flex flex-col justify-between p-5 ${
              focusedIndex === 3 ? "tv-card-focused" : ""
            }`}
          >
            <img
              src={MEDIA_ASSETS.recCinema}
              alt="Cadangan tontonan filem 1080p"
              referrerPolicy="no-referrer"
              className="absolute inset-0 h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-[#03060D] via-[#070E1C]/62 to-[#03060D]/30" />
            <div className="relative z-10 h-11 w-11 rounded-xl overflow-hidden shadow-md ring-1 ring-white/15">
              <AppIcon appId={recommendedCinema.id} iconKey={recommendedCinema.iconKey} className="h-11 w-11" />
            </div>
            <div className="relative z-10">
              <div className="text-[11px] text-slate-300">Filem & Siri · 1080p</div>
              <div className="text-lg font-bold text-white mt-0.5" style={{ fontFamily: "var(--font-display)" }}>
                {recommendedCinema.name}
              </div>
            </div>
          </button>

          {/* Card 4: Music recommendation */}
          <button
            type="button"
            data-focus-idx={4}
            onMouseEnter={() => onFocusIndex(4)}
            onClick={() => onLaunchApp(recommendedMusic)}
            className={`tv-card group relative overflow-hidden rounded-2xl bg-[#070E1C] text-left cursor-pointer ${primaryCardMinH} flex flex-col justify-between p-5 ${
              focusedIndex === 4 ? "tv-card-focused" : ""
            }`}
          >
            <img
              src={MEDIA_ASSETS.recMusic}
              alt="Cadangan muzik ruang tamu"
              referrerPolicy="no-referrer"
              className="absolute inset-0 h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-[#03060D] via-[#070E1C]/62 to-[#03060D]/30" />
            <div className="relative z-10 h-11 w-11 rounded-xl overflow-hidden shadow-md ring-1 ring-white/15">
              <AppIcon appId={recommendedMusic.id} iconKey={recommendedMusic.iconKey} className="h-11 w-11" />
            </div>
            <div className="relative z-10">
              <div className="text-[11px] text-slate-300">Muzik & Audio</div>
              <div className="text-lg font-bold text-white mt-0.5" style={{ fontFamily: "var(--font-display)" }}>
                {recommendedMusic.name}
              </div>
            </div>
          </button>

          {/* Card 5: Control Center quick card */}
          <button
            type="button"
            data-focus-idx={5}
            onMouseEnter={() => onFocusIndex(5)}
            onClick={() => onNavigate("control")}
            className={`tv-card rounded-2xl tv-glass p-5 text-left cursor-pointer ${primaryCardMinH} flex flex-col justify-between ${
              focusedIndex === 5 ? "tv-card-focused" : ""
            }`}
          >
            <div
              className="h-10 w-10 rounded-xl flex items-center justify-center"
              style={{ backgroundColor: "var(--tv-accent-soft)", color: "var(--tv-accent)" }}
            >
              <SlidersHorizontal className="h-5 w-5" />
            </div>
            <div>
              <div className="text-lg font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
                Control Center
              </div>
              <p className="text-xs text-slate-400 mt-0.5">Tema pantas, bunyi, animasi & main semula boot</p>
            </div>
          </button>

          {/* Card 6: Download APK hub */}
          <button
            type="button"
            data-focus-idx={6}
            onMouseEnter={() => onFocusIndex(6)}
            onClick={() => onNavigate("apk")}
            className={`tv-card rounded-2xl tv-glass p-5 text-left cursor-pointer ${primaryCardMinH} flex flex-col justify-between ${
              focusedIndex === 6 ? "tv-card-focused" : ""
            }`}
          >
            <div className="h-10 w-10 rounded-xl flex items-center justify-center bg-indigo-500/15 text-indigo-300">
              <HardDrive className="h-5 w-5" />
            </div>
            <div>
              <div className="text-lg font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
                Muat Turun APK
              </div>
              <p className="text-xs text-slate-400 mt-0.5">GitHub Actions, ZIP Android Studio & panduan Tanix TX6</p>
            </div>
          </button>
        </div>
      </section>

      {/* BAHAGIAN BAWAH: Dock Bar Aplikasi Kegemaran + Pintasan Tetapan + Pusat Aplikasi */}
      <section aria-label="Bar aplikasi kegemaran" className="mt-1">
        <div className="rounded-3xl tv-glass p-4 md:p-5">
          <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4">
            {/* Favourite Apps Dock */}
            <div className="flex flex-1 min-w-0 items-center gap-3 overflow-x-auto pb-1 lg:pb-0">
              {frequentApps.map((app, i) => {
                const idx = 7 + i;
                const isFocused = focusedIndex === idx;
                return (
                  <button
                    key={app.id}
                    type="button"
                    data-focus-idx={idx}
                    onMouseEnter={() => onFocusIndex(idx)}
                    onClick={() => onLaunchApp(app)}
                    className={`tv-card shrink-0 w-[138px] lg:w-auto lg:flex-1 lg:min-w-[140px] rounded-2xl bg-[#070E1C]/90 px-4 py-3.5 text-left cursor-pointer flex items-center gap-3 ${
                      isFocused ? "tv-card-focused" : ""
                    }`}
                  >
                    <div className="h-10 w-10 rounded-xl overflow-hidden shadow-md ring-1 ring-white/10 shrink-0">
                      <AppIcon appId={app.id} iconKey={app.iconKey} className="h-10 w-10" />
                    </div>
                    <div className="min-w-0">
                      <div className="text-xs font-semibold text-white truncate">{app.name}</div>
                      <div className="text-[10px] text-slate-400 capitalize truncate">{app.category}</div>
                    </div>
                  </button>
                );
              })}
            </div>

            <div className="hidden lg:block h-10 w-px bg-white/10 shrink-0" />

            {/* Dock System Shortcuts: App Center, Control Center, Settings */}
            <div className="flex items-center gap-2.5 shrink-0">
              <button
                type="button"
                data-focus-idx={12}
                onMouseEnter={() => onFocusIndex(12)}
                onClick={() => onNavigate("library")}
                className={`tv-card px-4 py-3 rounded-2xl bg-[#070E1C]/90 text-xs font-medium text-white cursor-pointer inline-flex items-center gap-2 whitespace-nowrap ${
                  focusedIndex === 12 ? "tv-card-focused" : ""
                }`}
              >
                <Grid2X2 className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
                Pusat Aplikasi
              </button>

              <button
                type="button"
                data-focus-idx={13}
                onMouseEnter={() => onFocusIndex(13)}
                onClick={() => onNavigate("control")}
                className={`tv-card px-4 py-3 rounded-2xl bg-[#070E1C]/90 text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 whitespace-nowrap ${
                  focusedIndex === 13 ? "tv-card-focused" : ""
                }`}
              >
                <SlidersHorizontal className="h-4 w-4 text-indigo-300" />
                Kawalan
              </button>

              <button
                type="button"
                data-focus-idx={14}
                onMouseEnter={() => onFocusIndex(14)}
                onClick={() => onNavigate("settings")}
                className={`tv-card px-4 py-3 rounded-2xl bg-[#070E1C]/90 text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 whitespace-nowrap ${
                  focusedIndex === 14 ? "tv-card-focused" : ""
                }`}
              >
                <Settings className="h-4 w-4 text-slate-300" />
                Tetapan
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
