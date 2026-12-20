import { useCallback, useEffect, useMemo, useState } from "react";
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
import { PersonalizationView } from "./components/PersonalizationView";
import { RemotePad } from "./components/RemotePad";
import { SettingsView } from "./components/SettingsView";
import { SystemView } from "./components/SystemView";
import { TopBar } from "./components/TopBar";
import { MusicPlayerView, ScreensaverOverlay, TvCategoryHubView, TvToolsView } from "./components/TvHubViews";
import {
  BUILTIN_WALLPAPERS,
  DEFAULT_PERSONALIZATION,
  DEFAULT_SETTINGS,
  MEDIA_ASSETS,
  THEME_OPTIONS,
  TV_APPS_CATALOG,
} from "./data/tvApps";
import type {
  ChatEntry,
  ImranSettings,
  PersonalizationConfig,
  ScreenId,
  ThemePreset,
  TvAppItem,
  UserThemeProfile,
} from "./types/tvos";
import { type NavDirection, playConfirmTone, playNavMove, unlockNavAudio } from "./utils/sound";

const SETTINGS_KEY = "imran_tvos_settings_v1";
const USAGE_KEY = "imran_tvos_usage_v1";
const CHAT_KEY = "imran_tvos_chat_v1";
const PERSONALIZATION_KEY = "imran_smarttv_personalization_v2";
const PROFILES_KEY = "imran_smarttv_profiles_v2";
const FAVORITES_KEY = "imran_smarttv_favorites_v2";
const RECENTS_KEY = "imran_smarttv_recents_v2";

const INITIAL_CHAT: ChatEntry[] = [
  {
    id: "welcome",
    role: "assistant",
    text: "Selamat datang ke IMRAN AI pada IMRAN SMART TV V2. Anda boleh bertanya dalam Bahasa Melayu tentang Tanix TX6, cadangan hiburan, atau pemasangan APK.",
    timestamp: new Date().toLocaleTimeString("ms-MY", { hour: "2-digit", minute: "2-digit" }),
  },
];

const FORCE_NAV_SOUND_FLAG = "imran_smarttv_nav_sound_forced_v1";

function loadSettings(): ImranSettings {
  try {
    const raw = window.localStorage.getItem(SETTINGS_KEY);
    const parsed = raw
      ? { ...DEFAULT_SETTINGS, ...(JSON.parse(raw) as Partial<ImranSettings>) }
      : DEFAULT_SETTINGS;
    if (!window.localStorage.getItem(FORCE_NAV_SOUND_FLAG)) {
      window.localStorage.setItem(FORCE_NAV_SOUND_FLAG, "1");
      return { ...parsed, navSounds: true };
    }
    return parsed;
  } catch {
    return DEFAULT_SETTINGS;
  }
}

const MOUNTAIN_WP_FLAG = "imran_smarttv_mountain_wp_applied_v1";

function loadPersonalization(): PersonalizationConfig {
  try {
    const raw = window.localStorage.getItem(PERSONALIZATION_KEY);
    const parsed = raw
      ? { ...DEFAULT_PERSONALIZATION, ...(JSON.parse(raw) as Partial<PersonalizationConfig>) }
      : DEFAULT_PERSONALIZATION;

    if (!window.localStorage.getItem(MOUNTAIN_WP_FLAG)) {
      window.localStorage.setItem(MOUNTAIN_WP_FLAG, "1");
      return { ...parsed, wallpaperId: "mountain-stars", customWallpaperUrl: null };
    }
    return parsed;
  } catch {
    return DEFAULT_PERSONALIZATION;
  }
}

function loadProfiles(): UserThemeProfile[] {
  try {
    const raw = window.localStorage.getItem(PROFILES_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw) as UserThemeProfile[];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function loadStringArray(key: string): string[] {
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return [];
    const parsed = JSON.parse(raw) as string[];
    return Array.isArray(parsed) ? parsed.filter((x) => typeof x === "string") : [];
  } catch {
    return [];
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

function directionFromKey(key: string): NavDirection {
  if (key === "ArrowLeft") return "left";
  if (key === "ArrowRight") return "right";
  if (key === "ArrowUp") return "up";
  if (key === "ArrowDown") return "down";
  return "neutral";
}

// Spatial D-pad movement graph for the preserved Home Screen layout (indices 0..14)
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
  const [personalization, setPersonalization] = useState<PersonalizationConfig>(() => loadPersonalization());
  const [profiles, setProfiles] = useState<UserThemeProfile[]>(() => loadProfiles());
  const [favoriteIds, setFavoriteIds] = useState<string[]>(() => loadStringArray(FAVORITES_KEY));
  const [recentIds, setRecentIds] = useState<string[]>(() => loadStringArray(RECENTS_KEY));
  const [usageMap, setUsageMap] = useState<Record<string, number>>(() => loadUsage());
  const [chatMessages, setChatMessages] = useState<ChatEntry[]>(() => loadChat());

  // Cinematic Startup Animation plays ONLY on initial app launch, never on returning to Home
  const [showBoot, setShowBoot] = useState<boolean>(
    () => settings.showBootAnimation && personalization.startupCinematic,
  );
  const [screen, setScreen] = useState<ScreenId>("home");
  const [homeFocus, setHomeFocus] = useState<number>(0);
  const [libraryFocus, setLibraryFocus] = useState<number>(0);
  const [launchedApp, setLaunchedApp] = useState<TvAppItem | null>(null);
  const [screensaverOpen, setScreensaverOpen] = useState<boolean>(false);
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

  // Buka kunci audio pada interaksi pertama & mainkan bunyi lembut apabila fokus berpindah ke mana-mana kad/butang
  useEffect(() => {
    const onUnlock = () => unlockNavAudio();
    const onFocusIn = (e: FocusEvent) => {
      if (!settings.navSounds) return;
      const target = e.target as HTMLElement | null;
      if (!target) return;
      if (target.tagName === "INPUT" || target.tagName === "TEXTAREA") return;
      if (target.tagName === "BUTTON" || target.classList.contains("tv-card")) {
        playNavMove(true, "right");
      }
    };
    window.addEventListener("pointerdown", onUnlock, { passive: true });
    window.addEventListener("keydown", onUnlock, { passive: true });
    window.addEventListener("touchstart", onUnlock, { passive: true });
    window.addEventListener("focusin", onFocusIn);
    return () => {
      window.removeEventListener("pointerdown", onUnlock);
      window.removeEventListener("keydown", onUnlock);
      window.removeEventListener("touchstart", onUnlock);
      window.removeEventListener("focusin", onFocusIn);
    };
  }, [settings.navSounds]);

  useEffect(() => {
    try {
      window.localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
    } catch {
      // Ignore storage quota errors
    }
  }, [settings]);

  useEffect(() => {
    try {
      window.localStorage.setItem(PERSONALIZATION_KEY, JSON.stringify(personalization));
    } catch {
      // Ignore storage quota errors (e.g. oversized gallery image)
    }
  }, [personalization]);

  useEffect(() => {
    try {
      window.localStorage.setItem(PROFILES_KEY, JSON.stringify(profiles));
    } catch {
      // Ignore storage quota errors
    }
  }, [profiles]);

  useEffect(() => {
    try {
      window.localStorage.setItem(FAVORITES_KEY, JSON.stringify(favoriteIds));
    } catch {
      // Ignore storage quota errors
    }
  }, [favoriteIds]);

  useEffect(() => {
    try {
      window.localStorage.setItem(RECENTS_KEY, JSON.stringify(recentIds.slice(0, 12)));
    } catch {
      // Ignore storage quota errors
    }
  }, [recentIds]);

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

  // Apply theme preset, interface style, and custom color variables onto root element
  useEffect(() => {
    const root = document.documentElement;
    root.setAttribute("data-theme", settings.theme);
    root.setAttribute("data-style", personalization.interfaceStyle);

    root.style.setProperty("--tv-accent", personalization.accentColor);
    root.style.setProperty("--tv-accent-2", personalization.primaryColor);
    root.style.setProperty("--tv-accent-3", personalization.glowColor);
    root.style.setProperty("--tv-accent-ring", personalization.accentColor);
    root.style.setProperty(
      "--tv-accent-glow",
      personalization.glowEffects ? `${personalization.glowColor}55` : "rgba(56,189,248,0.12)",
    );
    root.style.setProperty(
      "--tv-accent-gradient",
      `linear-gradient(135deg, ${personalization.primaryColor} 0%, ${personalization.accentColor} 54%, ${personalization.glowColor} 100%)`,
    );
  }, [settings.theme, personalization]);

  // Auto Theme Scheduler (checks local hour on mount & every 60s)
  useEffect(() => {
    if (!personalization.autoScheduleEnabled) return;
    const applyScheduledTheme = () => {
      const hour = new Date().getHours();
      const isDay =
        personalization.dayStartHour < personalization.nightStartHour
          ? hour >= personalization.dayStartHour && hour < personalization.nightStartHour
          : hour >= personalization.dayStartHour || hour < personalization.nightStartHour;
      const targetTheme = isDay ? personalization.dayTheme : personalization.nightTheme;
      const preset = THEME_OPTIONS.find((t) => t.id === targetTheme);
      setSettings((prev) => (prev.theme === targetTheme ? prev : { ...prev, theme: targetTheme }));
      if (preset) {
        setPersonalization((prev) =>
          prev.primaryColor === preset.primary && prev.accentColor === preset.accent && prev.glowColor === preset.glow
            ? prev
            : { ...prev, primaryColor: preset.primary, accentColor: preset.accent, glowColor: preset.glow },
        );
      }
    };
    applyScheduledTheme();
    const id = window.setInterval(applyScheduledTheme, 60_000);
    return () => window.clearInterval(id);
  }, [
    personalization.autoScheduleEnabled,
    personalization.dayStartHour,
    personalization.nightStartHour,
    personalization.dayTheme,
    personalization.nightTheme,
  ]);

  const activeWallpaper = useMemo(() => {
    if (personalization.customWallpaperUrl) return personalization.customWallpaperUrl;
    return BUILTIN_WALLPAPERS.find((w) => w.id === personalization.wallpaperId)?.src ?? MEDIA_ASSETS.wallpaper;
  }, [personalization.customWallpaperUrl, personalization.wallpaperId]);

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
      setRecentIds((prev) => [app.id, ...prev.filter((id) => id !== app.id)].slice(0, 12));
      setLaunchedApp(app);
    },
    [settings.navSounds],
  );

  const handleToggleFavorite = useCallback(
    (appId: string) => {
      playConfirmTone(settings.navSounds);
      setFavoriteIds((prev) => (prev.includes(appId) ? prev.filter((id) => id !== appId) : [...prev, appId]));
    },
    [settings.navSounds],
  );

  const handleHomeFocusChange = useCallback(
    (idx: number) => {
      setHomeFocus((prev) => {
        if (prev !== idx) {
          playNavMove(settings.navSounds, idx > prev ? "right" : "left");
        }
        return idx;
      });
    },
    [settings.navSounds],
  );

  const handleLibraryFocusChange = useCallback(
    (idx: number) => {
      setLibraryFocus((prev) => {
        if (prev !== idx) {
          playNavMove(settings.navSounds, idx > prev ? "right" : "left");
        }
        return idx;
      });
    },
    [settings.navSounds],
  );

  const handleApplyPersonalization = useCallback(
    (nextTheme: ThemePreset, nextConfig: PersonalizationConfig) => {
      playConfirmTone(settings.navSounds);
      setSettings((prev) => ({ ...prev, theme: nextTheme }));
      setPersonalization(nextConfig);
    },
    [settings.navSounds],
  );

  const handleSaveProfile = useCallback(
    (name: string, theme: ThemePreset, config: PersonalizationConfig) => {
      playConfirmTone(settings.navSounds);
      const profile: UserThemeProfile = {
        id: `prof-${Date.now()}`,
        name: name.trim() || "Profil Pengguna",
        theme,
        personalization: config,
        updatedAt: new Date().toLocaleDateString("ms-MY"),
      };
      setProfiles((prev) => [profile, ...prev].slice(0, 12));
    },
    [settings.navSounds],
  );

  const handleDeleteProfile = useCallback(
    (id: string) => {
      playNavMove(settings.navSounds, "down");
      setProfiles((prev) => prev.filter((p) => p.id !== id));
    },
    [settings.navSounds],
  );

  const handleResetPersonalization = useCallback(() => {
    playConfirmTone(settings.navSounds);
    setSettings((prev) => ({ ...prev, theme: DEFAULT_SETTINGS.theme }));
    setPersonalization(DEFAULT_PERSONALIZATION);
  }, [settings.navSounds]);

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
          playNavMove(settings.navSounds, "down");
          setLaunchedApp(null);
        }
        return;
      }

      if (key === "Escape") {
        if (screen !== "home") {
          playNavMove(settings.navSounds, "left");
          setScreen(screen === "source" ? "system" : "home");
        }
        return;
      }

      const dir = directionFromKey(key);

      if (screen === "home") {
        if (key === "ArrowUp" || key === "ArrowDown" || key === "ArrowLeft" || key === "ArrowRight") {
          playNavMove(settings.navSounds, dir);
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
          playNavMove(settings.navSounds, "right");
          setLibraryFocus((prev) => Math.min(maxIdx, prev + 1));
        } else if (key === "ArrowLeft") {
          playNavMove(settings.navSounds, "left");
          setLibraryFocus((prev) => Math.max(0, prev - 1));
        } else if (key === "ArrowDown") {
          playNavMove(settings.navSounds, "down");
          setLibraryFocus((prev) => Math.min(maxIdx, prev + cols));
        } else if (key === "ArrowUp") {
          playNavMove(settings.navSounds, "up");
          setLibraryFocus((prev) => Math.max(0, prev - cols));
        } else if (key === "Enter") {
          const el = document.querySelector(`[data-focus-idx="${libraryFocus}"]`) as HTMLButtonElement | null;
          el?.click();
        }
      } else if (key === "ArrowUp" || key === "ArrowDown" || key === "ArrowLeft" || key === "ArrowRight") {
        // Tactile directional move sound on other pages too (Control Center, Personalization, Media, System, Settings)
        playNavMove(settings.navSounds, dir);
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
        } else {
          handleRemoteKey(e.key);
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
      {/* Exact user-provided starry purple & blue mountain wallpaper (full clarity, zero blur) */}
      <div className="pointer-events-none fixed inset-0 z-0">
        <img
          src={activeWallpaper}
          alt=""
          aria-hidden="true"
          referrerPolicy="no-referrer"
          className="h-full w-full object-cover opacity-100"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              "linear-gradient(180deg, rgba(2,4,14,0.16) 0%, rgba(2,4,14,0.0) 45%, rgba(2,4,14,0.22) 100%)",
          }}
        />
      </div>

      {/* IMRAN SMART TV Cinematic Startup Animation */}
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
              onFocusIndex={handleHomeFocusChange}
              onNavigate={(next) => {
                if (next === "ai" && !settings.useSystemDigitalAssistant && settings.autoLaunchCustomAi && settings.customAiAppId) {
                  const target = TV_APPS_CATALOG.find((a) => a.id === settings.customAiAppId);
                  if (target) {
                    launchApp(target);
                    return;
                  }
                }
                navigateTo(next);
              }}
              onLaunchApp={launchApp}
            />
          )}

          {screen === "library" && (
            <AppLibraryView
              apps={TV_APPS_CATALOG}
              usageMap={usageMap}
              favoriteIds={favoriteIds}
              recentIds={recentIds}
              onToggleFavorite={handleToggleFavorite}
              cardScale={settings.cardScale}
              focusedIndex={libraryFocus}
              onFocusIndex={handleLibraryFocusChange}
              onLaunchApp={launchApp}
              onBack={() => navigateTo("home")}
            />
          )}

          {(screen === "live" || screen === "movies" || screen === "series" || screen === "games" || screen === "input") && (
            <TvCategoryHubView
              mode={screen}
              apps={TV_APPS_CATALOG}
              onLaunchApp={launchApp}
              onNavigate={navigateTo}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "music" && <MusicPlayerView onBack={() => navigateTo("home")} />}

          {screen === "tools" && (
            <TvToolsView
              online={online}
              onNavigate={navigateTo}
              onOpenScreensaver={() => setScreensaverOpen(true)}
              onClearChatCache={() => setChatMessages(INITIAL_CHAT)}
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
                playNavMove(settings.navSounds, "neutral");
                setSettings((prev) => ({ ...prev, ...patch }));
              }}
              onReplayBoot={() => setShowBoot(true)}
              onNavigate={navigateTo}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "personalization" && (
            <PersonalizationView
              settings={settings}
              personalization={personalization}
              profiles={profiles}
              onApply={handleApplyPersonalization}
              onSaveProfile={handleSaveProfile}
              onDeleteProfile={handleDeleteProfile}
              onResetAll={handleResetPersonalization}
              onReplayBoot={() => setShowBoot(true)}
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
              apps={TV_APPS_CATALOG}
              settings={settings}
              onLaunchApp={launchApp}
              onUpdateSettings={(patch) => {
                playNavMove(settings.navSounds, "neutral");
                setSettings((prev) => ({ ...prev, ...patch }));
              }}
              onAddMessage={(entry) => setChatMessages((prev) => [...prev, entry])}
              onClearHistory={() => setChatMessages(INITIAL_CHAT)}
              onBack={() => navigateTo("home")}
            />
          )}

          {screen === "settings" && (
            <SettingsView
              settings={settings}
              apps={TV_APPS_CATALOG}
              onChange={(patch) => {
                playNavMove(settings.navSounds, "neutral");
                setSettings((prev) => ({ ...prev, ...patch }));
              }}
              onReset={() => {
                playConfirmTone(settings.navSounds);
                setSettings(DEFAULT_SETTINGS);
                setPersonalization(DEFAULT_PERSONALIZATION);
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
                <div className="h-14 w-14 rounded-2xl overflow-hidden shadow-lg ring-1 ring-white/15 shrink-0">
                  <AppIcon appId={launchedApp.id} iconKey={launchedApp.iconKey} className="h-14 w-14" />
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
              <span className="text-slate-200">Tanix TX6 (Android 9)</span>, IMRAN SMART TV memanggil{" "}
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

      {/* Full-screen Offline TV Screensaver */}
      {screensaverOpen && <ScreensaverOverlay onDismiss={() => setScreensaverOpen(false)} />}

      {/* Toggleable on-screen D-pad tester */}
      <RemotePad onKey={handleRemoteKey} />
    </div>
  );
}
