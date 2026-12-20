export type ScreenId =
  | "home"
  | "ai"
  | "library"
  | "live"
  | "movies"
  | "series"
  | "games"
  | "music"
  | "input"
  | "tools"
  | "media"
  | "control"
  | "personalization"
  | "system"
  | "apk"
  | "settings"
  | "source";

export type ThemePreset =
  | "cyber"
  | "neon-purple"
  | "midnight"
  | "aurora"
  | "cyber-blue"
  | "cyan"
  | "emerald"
  | "amber"
  | "glacier";

export type AnimationLevel = "smooth" | "minimal" | "none";
export type CardScale = "compact" | "standard" | "large";
export type InterfaceStyle = "glassmorphism" | "cyberpunk" | "minimalist" | "luxury";
export type ScreensaverMode = "clock" | "galaxy" | "nature" | "idle";
export type PanelSize = "compact" | "balanced" | "spacious";
export type LayoutMode = "grid" | "wide" | "cinema";

export type AppCategory = "semua" | "kegemaran" | "terkini" | "penstriman" | "media" | "utiliti" | "permainan";

export type MediaCategory = "semua" | "video" | "muzik" | "gambar";

export interface TvAppItem {
  id: string;
  name: string;
  packageName: string;
  category: Exclude<AppCategory, "semua" | "kegemaran" | "terkini">;
  description: string;
  accentHex: string;
  iconKey: string;
  isLeanback: boolean;
  recommended?: boolean;
  defaultUsage: number;
}

export interface MediaLibraryItem {
  id: string;
  title: string;
  subtitle: string;
  category: Exclude<MediaCategory, "semua">;
  source: string;
  durationOrSize: string;
  resolutionOrFormat: string;
  image?: string;
  localUrl?: string;
  isUserLocal?: boolean;
}

export interface PersonalizationConfig {
  primaryColor: string;
  accentColor: string;
  glowColor: string;
  interfaceStyle: InterfaceStyle;
  wallpaperId: string;
  customWallpaperUrl: string | null;
  animatedWallpaper: boolean;
  animationSpeed: "perlahan" | "sederhana" | "pantas";
  pageTransitions: boolean;
  glowEffects: boolean;
  ambientLighting: boolean;
  ambientIntensity: number; // 0..100
  layoutMode: LayoutMode;
  panelSize: PanelSize;
  showWidgetClock: boolean;
  showWidgetDate: boolean;
  showWidgetSystem: boolean;
  showWidgetWeather: boolean;
  screensaverMode: ScreensaverMode;
  startupCinematic: boolean;
  visualizerEnabled: boolean;
  autoScheduleEnabled: boolean;
  dayStartHour: number;
  nightStartHour: number;
  dayTheme: ThemePreset;
  nightTheme: ThemePreset;
}

export interface UserThemeProfile {
  id: string;
  name: string;
  theme: ThemePreset;
  personalization: PersonalizationConfig;
  updatedAt: string;
}

export interface ImranSettings {
  theme: ThemePreset;
  animationLevel: AnimationLevel;
  cardScale: CardScale;
  navSounds: boolean;
  showSystemInfo: boolean;
  showBootAnimation: boolean;
  aiVoiceEnabled: boolean;
  customAiAppId?: string | null;
  customAiAppLabel?: string | null;
  autoLaunchCustomAi?: boolean;
  useSystemDigitalAssistant?: boolean;
  forceBootLaunch?: boolean;
  video4kBoostEnabled?: boolean;
  preferExternalVideoPlayer?: boolean;
}

export interface ChatEntry {
  id: string;
  role: "user" | "assistant";
  text: string;
  timestamp: string;
}

export interface AndroidProjectFile {
  path: string;
  language: string;
  size: number;
  content: string;
}

export interface AndroidProjectPayload {
  projectName: string;
  targetDevice: string;
  fileCount: number;
  totalBytes: number;
  files: AndroidProjectFile[];
}
