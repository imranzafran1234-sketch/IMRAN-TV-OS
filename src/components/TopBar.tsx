import { useEffect, useState } from "react";
import { Wifi, WifiOff } from "lucide-react";
import type { ScreenId } from "../types/tvos";
import { ImranLogo } from "./ImranLogo";

interface TopBarProps {
  activeScreen: ScreenId;
  showSystemInfo: boolean;
  onNavigate: (screen: ScreenId) => void;
  onReplayBoot: () => void;
}

const NAV_ITEMS: Array<{ id: ScreenId; label: string }> = [
  { id: "home", label: "Home" },
  { id: "library", label: "Apps" },
  { id: "live", label: "Live TV" },
  { id: "movies", label: "Movies" },
  { id: "series", label: "Series" },
  { id: "games", label: "Games" },
  { id: "music", label: "Music" },
  { id: "tools", label: "Utiliti" },
  { id: "input", label: "Input / HDMI" },
  { id: "ai", label: "AI" },
  { id: "settings", label: "Settings" },
];

export function TopBar({ activeScreen, showSystemInfo, onNavigate, onReplayBoot }: TopBarProps) {
  const [now, setNow] = useState(() => new Date());
  const [online, setOnline] = useState(() => (typeof navigator !== "undefined" ? navigator.onLine : true));

  useEffect(() => {
    const clock = window.setInterval(() => setNow(new Date()), 15_000);
    const handleOnline = () => setOnline(true);
    const handleOffline = () => setOnline(false);
    window.addEventListener("online", handleOnline);
    window.addEventListener("offline", handleOffline);
    return () => {
      window.clearInterval(clock);
      window.removeEventListener("online", handleOnline);
      window.removeEventListener("offline", handleOffline);
    };
  }, []);

  const formattedTime = now.toLocaleTimeString("ms-MY", {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  });

  const formattedDate = now.toLocaleDateString("ms-MY", {
    weekday: "short",
    day: "numeric",
    month: "short",
    year: "numeric",
  });

  return (
    <header className="relative z-20 w-full px-5 md:px-8 lg:px-10 2xl:px-14 pt-5 pb-3">
      <div className="w-full flex items-center justify-between gap-6">
        {/* Zone 1: IMRAN SMART TV Brand */}
        <button
          type="button"
          onClick={onReplayBoot}
          title="Main semula animasi pembukaan IMRAN SMART TV"
          className="flex items-center gap-3 shrink-0 cursor-pointer group focus:outline-none focus-visible:ring-2 focus-visible:ring-[var(--tv-accent)] rounded-xl pr-2"
        >
          <ImranLogo size={38} className="transition-transform duration-200 group-hover:scale-105" />
          <span
            className="text-lg md:text-xl font-bold tracking-[0.08em] text-white whitespace-nowrap"
            style={{ fontFamily: "var(--font-display)" }}
          >
            IMRAN <span style={{ color: "var(--tv-accent)" }}>SMART TV</span>
          </span>
        </button>

        {/* Zone 2: Clean unified Smart TV navigation bar */}
        <nav
          aria-label="Navigasi utama IMRAN SMART TV"
          className="hidden xl:flex items-center gap-1 p-1 rounded-2xl tv-glass"
        >
          {NAV_ITEMS.map((item) => {
            const isActive =
              activeScreen === item.id || (activeScreen === "source" && item.id === "system");
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onNavigate(item.id)}
                className="relative px-4 py-2 rounded-xl text-xs font-medium whitespace-nowrap shrink-0 cursor-pointer transition-colors focus:outline-none focus-visible:ring-2 focus-visible:ring-[var(--tv-accent)]"
                style={{
                  backgroundColor: isActive ? "var(--tv-accent-soft)" : "transparent",
                  color: isActive ? "var(--tv-accent)" : "rgba(226, 232, 240, 0.78)",
                }}
              >
                {item.label}
              </button>
            );
          })}
        </nav>

        {/* Zone 3: Wi-Fi status, System status summary, Digital Clock & Date */}
        <div className="flex items-center gap-4 md:gap-5 shrink-0">
          <div className="hidden sm:flex items-center gap-3 text-xs text-slate-300 whitespace-nowrap">
            <span className="inline-flex items-center gap-1.5">
              {online ? (
                <Wifi className="h-4 w-4 shrink-0" style={{ color: "var(--tv-accent)" }} />
              ) : (
                <WifiOff className="h-4 w-4 shrink-0 text-slate-500" />
              )}
              <span>{online ? "Wi-Fi Aktif" : "Luar Talian"}</span>
            </span>
            {showSystemInfo && (
              <>
                <span aria-hidden="true" className="text-slate-600">
                  ·
                </span>
                <span className="hidden md:inline text-slate-400">Tanix TX6 · Android 9</span>
              </>
            )}
          </div>

          <div className="h-7 w-px bg-white/10 hidden sm:block" />

          <div className="text-right leading-tight tabular-nums" style={{ fontFamily: "var(--font-mono)" }}>
            <div className="text-lg md:text-2xl font-semibold text-white">{formattedTime}</div>
            <div className="text-[11px] text-slate-400 whitespace-nowrap">{formattedDate}</div>
          </div>
        </div>
      </div>

      {/* Tablet / smaller viewport clean scrollable nav */}
      <nav
        aria-label="Navigasi skrin"
        className="w-full mt-3 flex xl:hidden items-center gap-2 overflow-x-auto pb-1"
      >
        {NAV_ITEMS.map((item) => {
          const isActive =
            activeScreen === item.id || (activeScreen === "source" && item.id === "system");
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onNavigate(item.id)}
              className="px-3.5 py-1.5 rounded-xl text-xs font-medium whitespace-nowrap shrink-0 cursor-pointer transition-colors border"
              style={{
                backgroundColor: isActive ? "var(--tv-accent-soft)" : "rgba(10, 17, 32, 0.55)",
                borderColor: isActive ? "var(--tv-accent-ring)" : "rgba(148, 163, 184, 0.12)",
                color: isActive ? "var(--tv-accent)" : "rgba(203, 213, 225, 0.8)",
              }}
            >
              {item.label}
            </button>
          );
        })}
      </nav>
    </header>
  );
}
