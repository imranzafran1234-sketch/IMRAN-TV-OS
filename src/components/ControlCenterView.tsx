import {
  Info,
  Mic,
  Monitor,
  Palette,
  Play,
  SlidersHorizontal,
  Sparkles,
  Volume2,
  VolumeX,
  Wifi,
  WifiOff,
  Zap,
} from "lucide-react";
import { THEME_OPTIONS } from "../data/tvApps";
import type { ImranSettings, ScreenId } from "../types/tvos";
import { ImranPageHeader } from "./ImranPageHeader";

interface ControlCenterViewProps {
  settings: ImranSettings;
  online: boolean;
  onChange: (patch: Partial<ImranSettings>) => void;
  onReplayBoot: () => void;
  onNavigate: (screen: ScreenId) => void;
  onBack: () => void;
}

export function ControlCenterView({
  settings,
  online,
  onChange,
  onReplayBoot,
  onNavigate,
  onBack,
}: ControlCenterViewProps) {
  const navConn = (navigator as Navigator & { connection?: { effectiveType?: string; downlink?: number } }).connection;

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <ImranPageHeader
        sectionLabel="IMRAN CONTROL CENTER"
        subtitle="Status rangkaian, kawalan audio dalaman, animasi GPU Mali-T720 dan pintasan tetapan Android 9."
        onBack={onBack}
      />

      {/* Quick Toggle Tiles */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <button
          type="button"
          onClick={() => onChange({ navSounds: !settings.navSounds })}
          className={`tv-card rounded-2xl tv-glass p-6 text-left cursor-pointer flex flex-col justify-between min-h-[156px] ${
            settings.navSounds ? "tv-card-focused" : ""
          }`}
        >
          <div className="flex items-center justify-between">
            <div
              className="h-11 w-11 rounded-xl flex items-center justify-center"
              style={{
                backgroundColor: settings.navSounds ? "var(--tv-accent-soft)" : "rgba(148,163,184,0.1)",
                color: settings.navSounds ? "var(--tv-accent)" : "#94a3b8",
              }}
            >
              {settings.navSounds ? <Volume2 className="h-5 w-5" /> : <VolumeX className="h-5 w-5" />}
            </div>
            <span className="text-xs font-medium" style={{ color: settings.navSounds ? "var(--tv-accent)" : "#94a3b8" }}>
              {settings.navSounds ? "Aktif" : "Senyap"}
            </span>
          </div>
          <div>
            <div className="text-lg font-semibold text-white">Bunyi Navigasi</div>
            <div className="text-xs text-slate-400 mt-0.5">Kesan klik halus semasa guna D-pad</div>
          </div>
        </button>

        <button
          type="button"
          onClick={() =>
            onChange({
              animationLevel:
                settings.animationLevel === "smooth"
                  ? "minimal"
                  : settings.animationLevel === "minimal"
                    ? "none"
                    : "smooth",
            })
          }
          className="tv-card rounded-2xl tv-glass p-6 text-left cursor-pointer flex flex-col justify-between min-h-[156px]"
        >
          <div className="flex items-center justify-between">
            <div className="h-11 w-11 rounded-xl flex items-center justify-center bg-indigo-500/15 text-indigo-300">
              <Zap className="h-5 w-5" />
            </div>
            <span className="text-xs font-medium text-indigo-300">
              {settings.animationLevel === "smooth"
                ? "Lancar"
                : settings.animationLevel === "minimal"
                  ? "Minimum"
                  : "Tiada"}
            </span>
          </div>
          <div>
            <div className="text-lg font-semibold text-white">Mod Animasi</div>
            <div className="text-xs text-slate-400 mt-0.5">Tekan untuk optimumkan GPU TX6</div>
          </div>
        </button>

        <button
          type="button"
          onClick={() => onChange({ aiVoiceEnabled: !settings.aiVoiceEnabled })}
          className="tv-card rounded-2xl tv-glass p-6 text-left cursor-pointer flex flex-col justify-between min-h-[156px]"
        >
          <div className="flex items-center justify-between">
            <div
              className="h-11 w-11 rounded-xl flex items-center justify-center"
              style={{
                backgroundColor: settings.aiVoiceEnabled ? "var(--tv-accent-soft)" : "rgba(148,163,184,0.1)",
                color: settings.aiVoiceEnabled ? "var(--tv-accent)" : "#94a3b8",
              }}
            >
              <Mic className="h-5 w-5" />
            </div>
            <span className="text-xs font-medium" style={{ color: settings.aiVoiceEnabled ? "var(--tv-accent)" : "#94a3b8" }}>
              {settings.aiVoiceEnabled ? "Dibenarkan" : "Dimatikan"}
            </span>
          </div>
          <div>
            <div className="text-lg font-semibold text-white">Suara IMRAN AI</div>
            <div className="text-xs text-slate-400 mt-0.5">Input mikrofon jika perkakasan sokong</div>
          </div>
        </button>

        <button
          type="button"
          onClick={() => onChange({ showSystemInfo: !settings.showSystemInfo })}
          className="tv-card rounded-2xl tv-glass p-6 text-left cursor-pointer flex flex-col justify-between min-h-[156px]"
        >
          <div className="flex items-center justify-between">
            <div className="h-11 w-11 rounded-xl flex items-center justify-center bg-sky-500/15 text-sky-300">
              <Monitor className="h-5 w-5" />
            </div>
            <span className="text-xs font-medium text-sky-300">
              {settings.showSystemInfo ? "Dipaparkan" : "Disorok"}
            </span>
          </div>
          <div>
            <div className="text-lg font-semibold text-white">Info Sistem Atas</div>
            <div className="text-xs text-slate-400 mt-0.5">Ringkasan Tanix TX6 · Android 9</div>
          </div>
        </button>
      </div>

      {/* Theme Quick Picker + Network/Android Shortcuts */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        <section className="lg:col-span-7 rounded-3xl tv-glass p-6 space-y-4">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2 text-sm font-semibold text-white">
              <SlidersHorizontal className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
              <span>Tukar Tema Pantas</span>
            </div>
            <button
              type="button"
              onClick={() => onNavigate("personalization")}
              className="text-xs font-medium inline-flex items-center gap-1.5 cursor-pointer"
              style={{ color: "var(--tv-accent)" }}
            >
              <Palette className="h-3.5 w-3.5" />
              Buka Personalization
            </button>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
            {THEME_OPTIONS.slice(0, 6).map((t) => {
              const active = settings.theme === t.id;
              return (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => onChange({ theme: t.id })}
                  className={`tv-card rounded-2xl bg-[#070E1C]/90 p-4 text-left cursor-pointer ${
                    active ? "tv-card-focused" : ""
                  }`}
                >
                  <div className="h-3.5 w-12 rounded-full mb-3" style={{ background: t.swatch }} />
                  <div className="text-sm font-semibold text-white">{t.label}</div>
                  <div className="text-[11px] text-slate-400 mt-0.5">{t.note}</div>
                </button>
              );
            })}
          </div>
        </section>

        <section className="lg:col-span-5 rounded-3xl tv-glass p-6 flex flex-col justify-between space-y-5">
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5 text-sm font-semibold text-white">
                {online ? (
                  <Wifi className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
                ) : (
                  <WifiOff className="h-4 w-4 text-slate-500" />
                )}
                <span>Status Rangkaian</span>
              </div>
              <span className="text-xs text-slate-300">{online ? "Dalam Talian" : "Luar Talian"}</span>
            </div>
            <div className="grid grid-cols-2 gap-2.5 text-xs">
              <div className="rounded-xl bg-black/35 border border-white/10 p-3">
                <div className="text-slate-400">Jenis Sambungan</div>
                <div className="text-white font-mono mt-0.5">{navConn?.effectiveType?.toUpperCase() ?? "Tidak tersedia"}</div>
              </div>
              <div className="rounded-xl bg-black/35 border border-white/10 p-3">
                <div className="text-slate-400">Kelajuan Anggaran</div>
                <div className="text-white font-mono mt-0.5">{navConn?.downlink ? `${navConn.downlink} Mbps` : "Tidak tersedia"}</div>
              </div>
            </div>
            <p className="text-xs text-slate-400 leading-relaxed">
              Dalam APK natif Android 9, Control Center turut menyediakan pintasan terus ke Tetapan Wi-Fi, Paparan, Bunyi & kawalan kelantangan `AudioManager` sebenar.
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <button
              type="button"
              onClick={onReplayBoot}
              className="tv-card px-4 py-3 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-white cursor-pointer inline-flex items-center justify-center gap-2"
            >
              <Play className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} />
              Mainkan Boot
            </button>
            <button
              type="button"
              onClick={() => onNavigate("ai")}
              className="tv-card px-4 py-3 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-white cursor-pointer inline-flex items-center justify-center gap-2"
            >
              <Sparkles className="h-3.5 w-3.5 text-indigo-300" />
              Buka IMRAN AI
            </button>
          </div>
        </section>
      </div>

      {/* Honest boundary notice */}
      <div className="rounded-2xl tv-glass p-4 flex items-start gap-3">
        <Info className="h-4 w-4 shrink-0 mt-0.5" style={{ color: "var(--tv-accent)" }} />
        <p className="text-xs text-slate-300 leading-relaxed">
          Control Center tidak mendakwa boleh menukar tetapan sistem Android yang dilindungi tanpa kebenaran atau akses root.
        </p>
      </div>
    </div>
  );
}
