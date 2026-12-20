export type ScreenId =
  | "home"
  | "ai"
  | "library"
  | "media"
  | "control"
  | "system"
  | "apk"
  | "settings"
  | "source";

export type ThemePreset = "cyber" | "cyan" | "emerald" | "amber" | "glacier";
export type AnimationLevel = "smooth" | "minimal" | "none";
export type CardScale = "compact" | "standard" | "large";

export type AppCategory = "semua" | "penstriman" | "media" | "utiliti" | "permainan";

export type MediaCategory = "semua" | "video" | "muzik" | "gambar";

export interface TvAppItem {
  id: string;
  name: string;
  packageName: string;
  category: Exclude<AppCategory, "semua">;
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
}

export interface ImranSettings {
  theme: ThemePreset;
  animationLevel: AnimationLevel;
  cardScale: CardScale;
  navSounds: boolean;
  showSystemInfo: boolean;
  showBootAnimation: boolean;
  aiVoiceEnabled: boolean;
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
