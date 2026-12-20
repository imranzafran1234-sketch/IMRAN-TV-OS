import { useCallback, useEffect, useState } from "react";
import { ExternalLink, X } from "lucide-react";
import { AndroidSourceView } from "./components/AndroidSourceView";
import { AppIcon } from "./components/AppIcon";
import { AppLibraryView } from "./components/AppLibraryView";
import { BootScreen } from "./components/BootScreen";
import { ControlCenterView } from "./components/ControlCenterView";
import { DownloadApkView } from "./components/DownloadApkView";
import { HomeView } from "./components/HomeView";
import { ImranAiView } from "./components/ImranAiView";
import { MediaView } from "./components/MediaView";
import { RemotePad } from "./components/RemotePad";
import { SettingsView } from "./components/SettingsView";
import { SystemView } from "./components/SystemView";
import { TopBar } from "./components/TopBar";
import { DEFAULT_SETTINGS, MEDIA_ASSETS, TV_APPS_CATALOG } from "./data/tvApps";
import type { ChatEntry, ImranSettings, ScreenId, TvAppItem } from "./types/tvos";
import { playConfirmTone, playNavClick } from "./utils/sound";

const SETTINGS_KEY = "imran_tvos_settings_v1";
const USAGE_KEY = "imran_tvos_usage_v1";
const CHAT_KEY = "imran_tvos_chat_v1";

const INITIAL_CHAT: ChatEntry[] = [
  {
    id: "welcome",
    role: "assistant",
    text: "Selamat datang ke IMRAN AI pada IMRAN TV OS. Anda boleh bertanya dalam Bahasa Melayu tentang Tanix TX6, cadangan hiburan, atau pemasangan APK.",
    timestamp: new Date().toLocaleTimeString("ms-MY", { hour: "2-digit", minute: "2-digit" }),
  },
];

function loadSettings(): ImranSettings {
  try {
    const raw = window.localStorage.getItem(SETTINGS_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    return { ...DEFAULT_SETTINGS, ...(JSON.parse(raw) as Partial<ImranSettings>) };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function loadUsage(): Record<string, number> {
  try {
    const raw = window.localStorage.getItem(USAGE_KEY);
    if (!raw) return {};
    return JSON.parse(raw) as Record<string, number>;
  } catch {
    return {};
  }
}

function loadChat(): ChatEntry[] {
  try {
    const raw = window.localStorage.getItem(CHAT_KEY);
    if (!raw) return INITIAL_CHAT;
    const parsed = JSON.parse(raw) as ChatEntry[];
    return Array.isArray(parsed) && parsed.length > 0 ? parsed : INITIAL_CHAT;
  } catch {
    return INITIAL_CHAT;
  }
}

// Spatial D-pad movement graph for the upgraded IMRAN HOME layout (indices 0..14)
// Row 1: 0 (IMRAN AI), 1 (Media), 2 (System Widget)
// Row 2: 3 (Cinema), 4 (Music), 5 (Control Center), 6 (APK Project)
// Row 3 (Bottom Dock): 7..11 (Favourite apps), 12 (Pusat Aplikasi), 13 (Kawalan), 14 (Tetapan)
function moveHomeFocus(current: number, key: string): number {
  switch (key) {
    case "ArrowRight":
      if (current >= 0 && current < 2) return current + 1;
      if (current >= 3 && current < 6) return current + 1;
      if (current >= 7 && current < 14) return current + 1;
      return current;
    case "ArrowLeft":
      if (current > 0 && current <= 2) return current - 1;
      if (current > 3 && current <= 6) return current - 1;
      if (current > 7 && current <= 14) return current - 1;
      return current;
    case "ArrowDown":
      if (current === 0) return 3;
      if (current === 1) return 5;
      if (current === 2) return 6;
      if (current === 3) return 7;
      if (current === 4) return 9;
      if (current === 5) return 11;
      if (current === 6) return 14;
      return current;
    case "ArrowUp":
      if (current === 3 || current === 4) return 0;
      if (current === 5) return 1;
      if (current === 6) return 2;
      if (current === 7 || current === 8) return 3;
      if (current === 9 || current === 10) return 4;
      if (current === 11 || current === 12) return 5;
      if (current === 13 || current === 14) return 6;
      return current;
    default:
      return current;
  }
}

export default function App() {
  const [settings, setSettings] = useState<ImranSettings>(() => loadSettings());
  const [usageMap, setUsageMap] = useState<Record<string, number>>(() => loadUsage());
  const [chatMessages, setChatMessages] = useState<ChatEntry[]>(() => loadChat());

  const [showBoot, setShowBoot] = useState<boolean>(() => settings.showBootAnimation);
  const [screen, setScreen] = useState<ScreenId>("home");
  const [homeFocus, setHomeFocus] = useState<number>(0);
  const [libraryFocus, setLibraryFocus] = useState<number>(0);
  const [launchedApp, setLaunchedApp] = useState<TvAppItem | null>(null);
  const [online, setOnline] = useState<boolean>(() => (typeof navigator !== "undefined" ? navigator.onLine : true));

  useEffect(() => {
    const on = () => setOnline(true);
    const off = () => setOnline(false);
    window.addEventListener("online", on);
    window.addEventListener("offline", off);
    return () => {
      window.removeEventListener("online", on);
      window.removeEventListener("offline", off);
    };
  }, []);

  useEffect(() => {
    try {
      window.localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
    } catch {
      // Ignore storage quota errors
    }
  }, [settings]);

  useEffect(() => {
    try {
      window.localStorage.setItem(USAGE_KEY, JSON.stringify(usageMap));
    } catch {
      // Ignore storage quota errors
    }
  }, [usageMap]);

  useEffect(() => {
    try {
      window.localStorage.setItem(CHAT_KEY, JSON.stringify(chatMessages.slice(-40)));
    } catch {
      // Ignore storage quota errors
    }
  }, [chatMessages]);

  // Apply theme token preset onto root document element
  useEffect(() => {
    document.documentElement.setAttribute("data-theme", settings.theme);
  }, [settings.theme]);

  const navigateTo = useCallback(
    (next: ScreenId) => {
      playConfirmTone(settings.navSounds);
      setScreen(next);
      setLaunchedApp(null);
      window.scrollTo({ top: 0, behavior: "smooth" });
    },
    [settings.navSounds],
  );

  const launchApp = useCallback(
    (app: TvAppItem) => {
      playConfirmTone(settings.navSounds);
      setUsageMap((prev) => ({
        ...prev,
        [app.id]: (prev[app.id] ?? app.defaultUsage) + 1,
      }));
      setLaunchedApp(app);
    },
    [settings.navSounds],
  );

  const handleRemoteKey = useCallback(
    (key: string) => {
      if (showBoot) {
        if (key === "Enter" || key === "Escape") {
          setShowBoot(false);
        }
        return;
      }

      if (launchedApp) {
        if (key === "Escape" || key === "Enter") {
          playNavClick(settings.navSounds);
          setLaunchedApp(null);
        }
        return;
      }

      if (key === "Escape") {
        if (screen !== "home") {
          playNavClick(settings.navSounds);
          setScreen(screen === "source" ? "system" : "home");
        }
        return;
      }

      if (screen === "home") {
        if (key === "ArrowUp" || key === "ArrowDown" || key === "ArrowLeft" || key === "ArrowRight") {
          playNavClick(settings.navSounds);
          setHomeFocus((prev) => {
            const next = moveHomeFocus(prev, key);
            const el = document.querySelector(`[data-focus-idx="${next}"]`) as HTMLElement | null;
            el?.scrollIntoView({ block: "nearest", behavior: "smooth" });
            return next;
          });
        } else if (key === "Enter") {
          const el = document.querySelector(`[data-focus-idx="${homeFocus}"]`) as HTMLButtonElement | null;
          el?.click();
        }
      } else if (screen === "library") {
        const cards = Array.from(document.querySelectorAll<HTMLButtonElement>("[data-focus-idx]"));
        const maxIdx = Math.max(0, cards.length - 1);
        const cols = window.innerWidth >= 1280 ? 4 : window.innerWidth >= 1024 ? 3 : window.innerWidth >= 640 ? 2 : 1;

        if (key === "ArrowRight") {
          playNavClick(settings.navSounds);
          setLibraryFocus((prev) => Math.min(maxIdx, prev + 1));
        } else if (key === "ArrowLeft") {
          playNavClick(settings.navSounds);
          setLibraryFocus((prev) => Math.max(0, prev - 1));
        } else if (key === "ArrowDown") {
          playNavClick(settings.navSounds);
          setLibraryFocus((prev) => Math.min(maxIdx, prev + cols));
        } else if (key === "ArrowUp") {
          playNavClick(settings.navSounds);
          setLibraryFocus((prev) => Math.max(0, prev - cols));
        } else if (key === "Enter") {
          const el = document.querySelector(`[data-focus-idx="${libraryFocus}"]`) as HTMLButtonElement | null;
          el?.click();
        }
      }
    },
    [showBoot, launchedApp, screen, homeFocus, libraryFocus, settings.navSounds],
  );

  // Global keyboard remote listener (skips when typing in inputs/textareas)
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      const target = e.target as HTMLElement | null;
      const isTyping =
        target?.tagName === "INPUT" || target?.tagName === "TEXTAREA" || target?.isContentEditable;

      if (isTyping && e.key !== "Escape") {
        return;
      }

      if (
        e.key === "ArrowUp" ||
        e.key === "ArrowDown" ||
        e.key === "ArrowLeft" ||
        e.key === "ArrowRight" ||
        e.key === "Escape"
      ) {
        if (screen === "home" || screen === "library" || launchedApp || showBoot) {
          e.preventDefault();
          handleRemoteKey(e.key);
        } else if (e.key === "Escape") {
          e.preventDefault();
          handleRemoteKey("Escape");
        }
      } else if (e.key === "Enter" && !isTyping) {
        const activeTag = document.activeElement?.tagName;
        if (activeTag !== "BUTTON" && activeTag !== "A") {
          e.preventDefault();
          handleRemoteKey("Enter");
        }
      }
    };

    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [handleRemoteKey, screen, launchedApp, showBoot]);

  const motionClass =
    settings.animationLevel === "none"
      ? "motion-none"
      : settings.animationLevel === "minimal"
        ? "motion-minimal"
        : "";

  return (
    <div className={`relative min-h-screen bg-[#03060D] text-[#F1F5F9] overflow-x-hidden ${motionClass}`}>
      {/* Deep navy Smart TV OS atmospheric backdrop */}
      <div className="pointer-events-none fixed inset-0 z-0">
        <img
          src={MEDIA_ASSETS.wallpaper}
          alt=""
          aria-hidden="true"
          referrerPolicy="no-referrer"
          className="h-full w-full object-cover opacity-75"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              "linear-gradient(180deg, rgba(3,6,13,0.68) 0%, rgba(5,10,22,0.52) 48%, rgba(3,6,13,0.92) 100%)",
          }}
        />
      </div>

      {/* IMRAN BOOT in-app startup screen */}
      {showBoot && <BootScreen onComplete={() => setShowBoot(false)} />}

      {/* Main TV OS Launcher Canvas */}
      <div className="relative z-10 flex flex-col min-h-screen">
        <TopBar
          activeScreen={screen}
          showSystemInfo={settings.showSystemInfo}
          onNavigate={navigateTo}
          onReplayBoot={() => setShowBoot(true)}
        />

        <main className="flex-1">
          {screen === "home" && (
            <HomeView
              apps={TV_APPS_CATALOG}
              usageMap={usageMap}
              cardScale={settings.cardScale}
              focusedIndex={homeFocus}
              onFocusIndex={setHomeFocus}
              onNavigate={navigateTo}
              onLaunchApp={launchApp}
            />
          )}

          {screen === "library" && (
            <AppLibraryView
              apps={TV_APPS_CATALOG}
              usageMap={usageMap}
              cardScale={settings.cardScale}
              focusedIndex={libraryFocus}
              onFocusIndex={setLibraryFocus}
              onLaunchApp={launchApp}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "media" && (
            <MediaView
              onBack={() => navigateTo("home")}
              onOpenLibrary={() => navigateTo("library")}
            />
          )}

          {screen === "control" && (
            <ControlCenterView
              settings={settings}
              online={online}
              onChange={(patch) => {
                playNavClick(settings.navSounds);
                setSettings((prev) => ({ ...prev, ...patch }));
              }}
              onReplayBoot={() => setShowBoot(true)}
              onNavigate={navigateTo}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "system" && (
            <SystemView
              installedCount={TV_APPS_CATALOG.length}
              onNavigate={navigateTo}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "apk" && (
            <DownloadApkView
              onNavigate={navigateTo}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "ai" && (
            <ImranAiView
              messages={chatMessages}
              voiceEnabled={settings.aiVoiceEnabled}
              onAddMessage={(entry) => setChatMessages((prev) => [...prev, entry])}
              onClearHistory={() => setChatMessages(INITIAL_CHAT)}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "settings" && (
            <SettingsView
              settings={settings}
              onChange={(patch) => {
                playNavClick(settings.navSounds);
                setSettings((prev) => ({ ...prev, ...patch }));
              }}
              onReset={() => {
                playConfirmTone(settings.navSounds);
                setSettings(DEFAULT_SETTINGS);
              }}
              onReplayBoot={() => setShowBoot(true)}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "source" && <AndroidSourceView onBack={() => navigateTo("system")} />}
        </main>
      </div>

      {/* App Launch Confirmation Overlay */}
      {launchedApp && (
        <div
          className="fixed inset-0 z-40 flex items-center justify-center bg-black/75 backdrop-blur-sm p-6"
          role="dialog"
          aria-modal="true"
          aria-label={`Melancarkan ${launchedApp.name}`}
          onClick={() => setLaunchedApp(null)}
        >
          <div
            className="w-full max-w-lg rounded-3xl tv-glass border border-white/15 p-7 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-start justify-between gap-4">
              <div className="flex items-center gap-4">
                <div
                  className="h-14 w-14 rounded-2xl flex items-center justify-center shrink-0"
                  style={{
                    backgroundColor: `${launchedApp.accentHex}24`,
                    color: launchedApp.accentHex,
                  }}
                >
                  <AppIcon iconKey={launchedApp.iconKey} className="h-7 w-7" />
                </div>
                <div>
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    {launchedApp.name}
                  </h2>
                  <p className="text-xs text-slate-400 mt-0.5" style={{ fontFamily: "var(--font-mono)" }}>
                    {launchedApp.packageName}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setLaunchedApp(null)}
                aria-label="Tutup dialog"
                className="text-slate-400 hover:text-white cursor-pointer"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <p className="mt-5 text-sm text-slate-300 leading-relaxed">{launchedApp.description}</p>

            <div className="mt-4 rounded-xl bg-black/40 border border-white/[0.08] p-3.5 text-xs text-slate-400">
              Pada pratonton pelayar ini, pelancaran aplikasi disimulasikan. Apabila dipasang sebagai APK pada{" "}
              <span className="text-slate-200">Tanix TX6 (Android 9)</span>, IMRAN HOME memanggil{" "}
              <span className="text-slate-200" style={{ fontFamily: "var(--font-mono)" }}>
                PackageManager.getLeanbackLaunchIntentForPackage()
              </span>{" "}
              untuk membuka aplikasi sebenar.
            </div>

            <div className="mt-6 flex items-center justify-end gap-3">
              <button
                type="button"
                onClick={() => navigateTo("source")}
                className="px-4 py-2.5 rounded-xl bg-white/[0.08] text-xs font-medium text-slate-200 hover:bg-white/[0.14] cursor-pointer inline-flex items-center gap-1.5"
              >
                <ExternalLink className="h-3.5 w-3.5" />
                Lihat Kod Kotlin
              </button>
              <button
                type="button"
                onClick={() => setLaunchedApp(null)}
                className="px-5 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer"
                style={{ background: "var(--tv-accent-gradient)" }}
              >
                OK (Tutup)
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Toggleable on-screen D-pad tester */}
      <RemotePad onKey={handleRemoteKey} />
    </div>
  );
}
