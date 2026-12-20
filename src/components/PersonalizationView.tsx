import { useMemo, useRef, useState } from "react";
import {
  Activity,
  Check,
  Clock,
  Download,
  Eye,
  Image as ImageIcon,
  Layers,
  LayoutGrid,
  MonitorPlay,
  Palette,
  RotateCcw,
  Save,
  Sliders,
  Sparkles,
  SunMoon,
  Upload,
  UserCheck,
  Users,
  Wand2,
  X,
} from "lucide-react";
import { BUILTIN_WALLPAPERS, DEFAULT_PERSONALIZATION, MEDIA_ASSETS, THEME_OPTIONS } from "../data/tvApps";
import type {
  ImranSettings,
  InterfaceStyle,
  LayoutMode,
  PanelSize,
  PersonalizationConfig,
  ScreensaverMode,
  ThemePreset,
  UserThemeProfile,
} from "../types/tvos";
import { ImranPageHeader } from "./ImranPageHeader";

interface PersonalizationViewProps {
  settings: ImranSettings;
  personalization: PersonalizationConfig;
  profiles: UserThemeProfile[];
  onApply: (nextTheme: ThemePreset, nextConfig: PersonalizationConfig) => void;
  onSaveProfile: (name: string, theme: ThemePreset, config: PersonalizationConfig) => void;
  onDeleteProfile: (id: string) => void;
  onResetAll: () => void;
  onReplayBoot: () => void;
  onBack: () => void;
}

type StudioId =
  | "theme"
  | "wallpaper"
  | "color"
  | "style"
  | "animation"
  | "layout"
  | "profiles"
  | "preview"
  | "reset"
  | "ambient"
  | "screensaver"
  | "widgets"
  | "startup"
  | "visualizer"
  | "users"
  | "ai-wallpaper"
  | "scheduler"
  | "backup";

const STUDIOS: Array<{ id: StudioId; label: string; icon: React.ComponentType<{ className?: string }> }> = [
  { id: "theme", label: "Theme Studio", icon: Palette },
  { id: "wallpaper", label: "Wallpaper Studio", icon: ImageIcon },
  { id: "color", label: "Color Customizer", icon: Sliders },
  { id: "style", label: "Interface Style", icon: Layers },
  { id: "animation", label: "Animation Studio", icon: Activity },
  { id: "layout", label: "Layout Customizer", icon: LayoutGrid },
  { id: "profiles", label: "Profile Themes", icon: Save },
  { id: "preview", label: "Live Preview", icon: Eye },
  { id: "reset", label: "Reset Appearance", icon: RotateCcw },
  { id: "ambient", label: "Ambient Lighting", icon: Sparkles },
  { id: "screensaver", label: "Screensaver Studio", icon: MonitorPlay },
  { id: "widgets", label: "Widget Customizer", icon: LayoutGrid },
  { id: "startup", label: "Startup Appearance", icon: MonitorPlay },
  { id: "visualizer", label: "Visualizer Effects", icon: Activity },
  { id: "users", label: "Multiple User Profiles", icon: Users },
  { id: "ai-wallpaper", label: "AI Wallpaper Generator", icon: Wand2 },
  { id: "scheduler", label: "Auto Theme Scheduler", icon: SunMoon },
  { id: "backup", label: "Backup & Restore", icon: Download },
];

const CORE_THEMES = THEME_OPTIONS.filter((t) =>
  ["cyber", "neon-purple", "midnight", "aurora", "cyber-blue"].includes(t.id),
);

const INTERFACE_STYLES: Array<{ id: InterfaceStyle; label: string; desc: string }> = [
  { id: "glassmorphism", label: "Glassmorphism", desc: "Panel kaca lutsinar gelap dengan sempadan lembut." },
  { id: "cyberpunk", label: "Cyberpunk", desc: "Garisan neon biru-ungu tegas dan kontras tinggi." },
  { id: "minimalist", label: "Minimalist", desc: "Ringkas, bersih dan paling ringan untuk Mali-T720." },
  { id: "luxury", label: "Luxury Premium", desc: "Nuansa ruang tamu mewah dengan aksen perak lembut." },
];

const SCREENSAVER_MODES: Array<{ id: ScreensaverMode; label: string; desc: string }> = [
  { id: "clock", label: "Jam Digital", desc: "Jam OLED besar dengan cahaya biru neon lembut." },
  { id: "galaxy", label: "Galaksi", desc: "Pemandangan angkasa biru gelap dan ungu." },
  { id: "nature", label: "Pemandangan Alam", desc: "Visual tenang dengan kabut malam." },
  { id: "idle", label: "Skrin Rehat", desc: "Latar malap jimat tenaga untuk TV OLED." },
];

export function PersonalizationView({
  settings,
  personalization,
  profiles,
  onApply,
  onSaveProfile,
  onDeleteProfile,
  onResetAll,
  onReplayBoot,
  onBack,
}: PersonalizationViewProps) {
  const [activeStudio, setActiveStudio] = useState<StudioId>("theme");
  const [draftTheme, setDraftTheme] = useState<ThemePreset>(settings.theme);
  const [draft, setDraft] = useState<PersonalizationConfig>(personalization);
  const [statusMsg, setStatusMsg] = useState<string | null>(null);
  const [profileName, setProfileName] = useState("");
  const [backupText, setBackupText] = useState("");
  const [showPreviewModal, setShowPreviewModal] = useState(false);
  const [showScreensaver, setShowScreensaver] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const activeThemeMeta = useMemo(
    () => THEME_OPTIONS.find((t) => t.id === draftTheme) ?? CORE_THEMES[0],
    [draftTheme],
  );

  const activeWallpaperSrc = useMemo(() => {
    if (draft.customWallpaperUrl) return draft.customWallpaperUrl;
    return BUILTIN_WALLPAPERS.find((w) => w.id === draft.wallpaperId)?.src ?? MEDIA_ASSETS.wallpaper;
  }, [draft.customWallpaperUrl, draft.wallpaperId]);

  const showNotice = (msg: string) => {
    setStatusMsg(msg);
    window.setTimeout(() => setStatusMsg((prev) => (prev === msg ? null : prev)), 3200);
  };

  const handlePickTheme = (themeId: ThemePreset) => {
    const meta = THEME_OPTIONS.find((t) => t.id === themeId);
    setDraftTheme(themeId);
    if (meta) {
      setDraft((prev) => ({
        ...prev,
        primaryColor: meta.primary,
        accentColor: meta.accent,
        glowColor: meta.glow,
      }));
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.size > 2.5 * 1024 * 1024) {
      showNotice("Fail gambar terlalu besar (had maksimum 2.5 MB untuk simpanan pelayar).");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      const result = typeof reader.result === "string" ? reader.result : null;
      if (result) {
        setDraft((prev) => ({ ...prev, customWallpaperUrl: result }));
        showNotice("Wallpaper galeri dimuatkan ke pratonton. Tekan Apply Theme untuk simpan.");
      }
    };
    reader.readAsDataURL(file);
  };

  const handleApply = () => {
    onApply(draftTheme, draft);
    showNotice(`Tema "${activeThemeMeta.label}" dan tetapan Personalization disimpan.`);
  };

  const handleReset = () => {
    setDraftTheme("cyber");
    setDraft(DEFAULT_PERSONALIZATION);
    onResetAll();
    showNotice("Tetapan Personalization dikembalikan kepada asal.");
  };

  const handleExportBackup = () => {
    const payload = JSON.stringify({ theme: draftTheme, personalization: draft, profiles }, null, 2);
    setBackupText(payload);
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(payload).catch(() => {});
    }
    showNotice("Sandaran JSON dijana dan disalin (jika papan keratan disokong).");
  };

  const handleImportBackup = () => {
    try {
      const parsed = JSON.parse(backupText) as {
        theme?: ThemePreset;
        personalization?: Partial<PersonalizationConfig>;
      };
      if (parsed.theme) setDraftTheme(parsed.theme);
      if (parsed.personalization) {
        setDraft((prev) => ({ ...prev, ...parsed.personalization }));
      }
      showNotice("Sandaran JSON dimuatkan. Tekan Apply Theme untuk mengaktifkan.");
    } catch {
      showNotice("Format JSON sandaran tidak sah.");
    }
  };

  return (
    <div className="screen-enter relative w-full min-h-[calc(100vh-88px)] overflow-hidden">
      {/* Permanent Identity Backdrop: Luxury Living Room with Neon Smart TV */}
      <div className="pointer-events-none fixed inset-0 z-0">
        <img
          src={MEDIA_ASSETS.personalizationRoom}
          alt=""
          aria-hidden="true"
          referrerPolicy="no-referrer"
          className="h-full w-full object-cover"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              "linear-gradient(180deg, rgba(2,5,14,0.84) 0%, rgba(4,9,24,0.68) 45%, rgba(2,4,12,0.92) 100%)",
          }}
        />
        {draft.ambientLighting && (
          <div
            className="absolute inset-0 transition-opacity duration-500"
            style={{
              opacity: draft.ambientIntensity / 220,
              background: `radial-gradient(ellipse 55% 42% at 50% 44%, ${draft.glowColor}, transparent 74%)`,
            }}
          />
        )}
      </div>

      {/* Foreground Glassmorphism Layout */}
      <div className="relative z-10 w-full px-5 md:px-8 lg:px-10 2xl:px-14 pt-3 pb-28 flex flex-col gap-5">
        <ImranPageHeader
          sectionLabel="IMRAN PERSONALIZATION · 18 STUDIO"
          subtitle="Ubah tema, wallpaper, gaya kaca, pencahayaan ambien, profil dan skrin rehat untuk IMRAN SMART TV."
          onBack={onBack}
          rightSlot={
            <span
              className="hidden sm:inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-black/50 border border-white/15 text-[11px] font-medium text-slate-200 whitespace-nowrap"
            >
              <span className="h-2 w-2 rounded-full" style={{ backgroundColor: draft.accentColor }} />
              {activeThemeMeta.label}
            </span>
          }
        />

        {statusMsg && (
          <div className="mx-auto px-4 py-2 rounded-xl bg-black/75 border border-cyan-400/35 text-xs text-cyan-200 backdrop-blur-md">
            {statusMsg}
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
          {/* Left Navigation Menu (All 18 Studios) */}
          <aside
            aria-label="Menu Personalization"
            className="lg:col-span-3 rounded-3xl tv-glass p-3.5 max-h-[64vh] overflow-y-auto space-y-1 border border-white/15"
          >
            {STUDIOS.map((s) => {
              const Icon = s.icon;
              const active = activeStudio === s.id;
              return (
                <button
                  key={s.id}
                  type="button"
                  onClick={() => setActiveStudio(s.id)}
                  className="w-full px-3.5 py-2.5 rounded-xl text-left text-xs font-medium flex items-center gap-2.5 transition-colors cursor-pointer"
                  style={{
                    backgroundColor: active ? `${draft.accentColor}26` : "transparent",
                    color: active ? "#FFFFFF" : "rgba(203,213,225,0.8)",
                    border: active ? `1px solid ${draft.accentColor}88` : "1px solid transparent",
                  }}
                >
                  <Icon className="h-4 w-4 shrink-0" />
                  <span className="truncate">{s.label}</span>
                </button>
              );
            })}
          </aside>

          {/* Right Options Panel */}
          <section className="lg:col-span-9 rounded-3xl tv-glass p-6 md:p-7 border border-white/15 min-h-[460px] flex flex-col justify-between gap-6">
            <div>
              {activeStudio === "theme" && (
                <div className="space-y-5">
                  <div>
                    <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                      Theme Studio
                    </h2>
                    <p className="text-xs text-slate-400 mt-1">
                      Pilih palet tema rasmi IMRAN SMART TV V2 dengan pencahayaan biru neon dan ungu gelap.
                    </p>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
                    {CORE_THEMES.map((t) => {
                      const active = draftTheme === t.id;
                      return (
                        <button
                          key={t.id}
                          type="button"
                          onClick={() => handlePickTheme(t.id)}
                          className={`tv-card rounded-2xl bg-[#050A18]/85 p-5 text-left cursor-pointer flex flex-col justify-between min-h-[132px] ${
                            active ? "tv-card-focused" : ""
                          }`}
                        >
                          <div className="flex items-center justify-between gap-2">
                            <div className="h-4 w-16 rounded-full" style={{ background: t.swatch }} />
                            {active && <Check className="h-4 w-4" style={{ color: t.accent }} />}
                          </div>
                          <div className="mt-4">
                            <div className="text-base font-bold text-white">{t.label}</div>
                            <div className="text-xs text-slate-400 mt-0.5">{t.note}</div>
                          </div>
                        </button>
                      );
                    })}
                  </div>
                </div>
              )}

              {activeStudio === "wallpaper" && (
                <div className="space-y-5">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div>
                      <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                        Wallpaper Studio
                      </h2>
                      <p className="text-xs text-slate-400 mt-1">
                        Pilih wallpaper terbina dalam atau muat naik gambar daripada galeri peranti anda.
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => fileInputRef.current?.click()}
                      className="px-4 py-2 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer inline-flex items-center gap-2"
                      style={{ background: "var(--tv-accent-gradient)" }}
                    >
                      <Upload className="h-3.5 w-3.5" />
                      Pilih dari Galeri
                    </button>
                    <input ref={fileInputRef} type="file" accept="image/*" className="hidden" onChange={handleFileChange} />
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    {BUILTIN_WALLPAPERS.map((wp) => {
                      const active = !draft.customWallpaperUrl && draft.wallpaperId === wp.id;
                      return (
                        <button
                          key={wp.id}
                          type="button"
                          onClick={() => setDraft((prev) => ({ ...prev, wallpaperId: wp.id, customWallpaperUrl: null }))}
                          className={`tv-card relative h-36 rounded-2xl overflow-hidden text-left cursor-pointer ${
                            active ? "tv-card-focused" : ""
                          }`}
                        >
                          <img src={wp.src} alt={wp.label} className="h-full w-full object-cover" />
                          <div className="absolute inset-0 bg-gradient-to-t from-[#03060D] via-transparent to-transparent" />
                          <div className="absolute bottom-3 left-4 right-4 flex items-center justify-between">
                            <div>
                              <div className="text-sm font-semibold text-white">{wp.label}</div>
                              <div className="text-[11px] text-slate-300">{wp.note}</div>
                            </div>
                            {active && <Check className="h-4 w-4" style={{ color: draft.accentColor }} />}
                          </div>
                        </button>
                      );
                    })}
                  </div>

                  <ToggleRow
                    label="Sokongan Wallpaper Animasi (Ringan)"
                    description="Aktifkan pergerakan halus jika perkakasan TV mampu."
                    checked={draft.animatedWallpaper}
                    onToggle={() => setDraft((p) => ({ ...p, animatedWallpaper: !p.animatedWallpaper }))}
                  />
                </div>
              )}

              {activeStudio === "color" && (
                <div className="space-y-5">
                  <div>
                    <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                      Color Customizer
                    </h2>
                    <p className="text-xs text-slate-400 mt-1">
                      Sesuaikan warna utama, warna aksen dan warna glow neon secara bebas.
                    </p>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                    <ColorField
                      label="Warna Utama"
                      value={draft.primaryColor}
                      onChange={(v) => setDraft((p) => ({ ...p, primaryColor: v }))}
                    />
                    <ColorField
                      label="Warna Aksen"
                      value={draft.accentColor}
                      onChange={(v) => setDraft((p) => ({ ...p, accentColor: v }))}
                    />
                    <ColorField
                      label="Warna Glow Neon"
                      value={draft.glowColor}
                      onChange={(v) => setDraft((p) => ({ ...p, glowColor: v }))}
                    />
                  </div>
                </div>
              )}

              {activeStudio === "style" && (
                <div className="space-y-5">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Interface Style
                  </h2>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    {INTERFACE_STYLES.map((st) => {
                      const active = draft.interfaceStyle === st.id;
                      return (
                        <button
                          key={st.id}
                          type="button"
                          onClick={() => setDraft((p) => ({ ...p, interfaceStyle: st.id }))}
                          className={`tv-card rounded-2xl bg-[#050A18]/85 p-5 text-left cursor-pointer ${
                            active ? "tv-card-focused" : ""
                          }`}
                        >
                          <div className="flex items-center justify-between">
                            <span className="text-base font-semibold text-white">{st.label}</span>
                            {active && <Check className="h-4 w-4" style={{ color: draft.accentColor }} />}
                          </div>
                          <p className="text-xs text-slate-400 mt-1.5">{st.desc}</p>
                        </button>
                      );
                    })}
                  </div>
                </div>
              )}

              {activeStudio === "animation" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Animation Studio
                  </h2>
                  <div className="grid grid-cols-3 gap-3">
                    {(["perlahan", "sederhana", "pantas"] as const).map((sp) => (
                      <button
                        key={sp}
                        type="button"
                        onClick={() => setDraft((p) => ({ ...p, animationSpeed: sp }))}
                        className={`tv-card rounded-xl bg-[#050A18]/85 py-3 text-sm font-medium capitalize cursor-pointer ${
                          draft.animationSpeed === sp ? "tv-card-focused text-white" : "text-slate-300"
                        }`}
                      >
                        {sp}
                      </button>
                    ))}
                  </div>
                  <ToggleRow
                    label="Animasi Transisi Halaman"
                    description="Peralihan lembut ketika berpindah menu."
                    checked={draft.pageTransitions}
                    onToggle={() => setDraft((p) => ({ ...p, pageTransitions: !p.pageTransitions }))}
                  />
                  <ToggleRow
                    label="Efek Cahaya Neon (Glow)"
                    description="Lampu neon halus di sekeliling kad fokus."
                    checked={draft.glowEffects}
                    onToggle={() => setDraft((p) => ({ ...p, glowEffects: !p.glowEffects }))}
                  />
                </div>
              )}

              {activeStudio === "layout" && (
                <div className="space-y-5">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Layout Customizer
                  </h2>
                  <div>
                    <div className="text-xs text-slate-400 mb-2">Susunan Kad</div>
                    <div className="grid grid-cols-3 gap-3">
                      {(["grid", "wide", "cinema"] as LayoutMode[]).map((lm) => (
                        <button
                          key={lm}
                          type="button"
                          onClick={() => setDraft((p) => ({ ...p, layoutMode: lm }))}
                          className={`tv-card rounded-xl bg-[#050A18]/85 py-3 text-xs font-medium capitalize cursor-pointer ${
                            draft.layoutMode === lm ? "tv-card-focused text-white" : "text-slate-300"
                          }`}
                        >
                          {lm}
                        </button>
                      ))}
                    </div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-400 mb-2">Saiz Panel</div>
                    <div className="grid grid-cols-3 gap-3">
                      {(["compact", "balanced", "spacious"] as PanelSize[]).map((ps) => (
                        <button
                          key={ps}
                          type="button"
                          onClick={() => setDraft((p) => ({ ...p, panelSize: ps }))}
                          className={`tv-card rounded-xl bg-[#050A18]/85 py-3 text-xs font-medium capitalize cursor-pointer ${
                            draft.panelSize === ps ? "tv-card-focused text-white" : "text-slate-300"
                          }`}
                        >
                          {ps}
                        </button>
                      ))}
                    </div>
                  </div>
                </div>
              )}

              {(activeStudio === "profiles" || activeStudio === "users") && (
                <div className="space-y-5">
                  <div>
                    <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                      {activeStudio === "users" ? "Multiple User Profiles" : "Profile Themes"}
                    </h2>
                    <p className="text-xs text-slate-400 mt-1">
                      Simpan beberapa profil tema berasingan dan tukar dengan satu tekan remote TV.
                    </p>
                  </div>
                  <div className="flex flex-wrap gap-3">
                    <input
                      type="text"
                      value={profileName}
                      onChange={(e) => setProfileName(e.target.value)}
                      placeholder="Nama profil (cth: Malam Keluarga, Imran OLED)"
                      className="flex-1 min-w-[220px] px-4 py-2.5 rounded-xl bg-black/50 border border-white/15 text-xs text-white focus:outline-none focus:border-[var(--tv-accent)]"
                    />
                    <button
                      type="button"
                      onClick={() => {
                        const clean = profileName.trim();
                        if (!clean) return;
                        onSaveProfile(clean, draftTheme, draft);
                        setProfileName("");
                        showNotice(`Profil "${clean}" disimpan.`);
                      }}
                      className="px-4 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer inline-flex items-center gap-1.5"
                      style={{ background: "var(--tv-accent-gradient)" }}
                    >
                      <UserCheck className="h-4 w-4" />
                      Simpan Profil
                    </button>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    {profiles.length === 0 ? (
                      <div className="sm:col-span-2 rounded-2xl bg-black/35 border border-white/10 p-6 text-xs text-slate-400">
                        Belum ada profil tersimpan. Masukkan nama di atas untuk mencipta profil pertama anda.
                      </div>
                    ) : (
                      profiles.map((pf) => (
                        <div key={pf.id} className="rounded-2xl bg-[#050A18]/85 border border-white/15 p-4 flex items-center justify-between gap-3">
                          <div className="min-w-0">
                            <div className="text-sm font-semibold text-white truncate">{pf.name}</div>
                            <div className="text-[11px] text-slate-400 mt-0.5 capitalize">{pf.theme} · {pf.updatedAt}</div>
                          </div>
                          <div className="flex items-center gap-2 shrink-0">
                            <button
                              type="button"
                              onClick={() => {
                                setDraftTheme(pf.theme);
                                setDraft(pf.personalization);
                                showNotice(`Profil "${pf.name}" dimuatkan ke pratonton.`);
                              }}
                              className="px-3 py-1.5 rounded-lg bg-white/10 text-[11px] text-white cursor-pointer"
                            >
                              Guna
                            </button>
                            <button
                              type="button"
                              onClick={() => onDeleteProfile(pf.id)}
                              className="px-2.5 py-1.5 rounded-lg bg-rose-500/15 text-[11px] text-rose-300 cursor-pointer"
                            >
                              Padam
                            </button>
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}

              {activeStudio === "preview" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Live Preview
                  </h2>
                  <div className="relative overflow-hidden rounded-2xl h-64 border border-white/20 p-6 flex flex-col justify-between">
                    <img src={activeWallpaperSrc} alt="Pratonton wallpaper" className="absolute inset-0 h-full w-full object-cover" />
                    <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/35 to-black/45" />
                    <div className="relative z-10 flex items-center justify-between">
                      <span className="text-sm font-bold tracking-[0.2em] text-white">
                        IMRAN <span style={{ color: draft.accentColor }}>SMART TV</span>
                      </span>
                      {draft.showWidgetClock && <span className="text-sm font-mono text-white">21:30</span>}
                    </div>
                    <div className="relative z-10 grid grid-cols-3 gap-3">
                      {["IMRAN AI", "Media", "Aplikasi"].map((label) => (
                        <div
                          key={label}
                          className="rounded-xl p-3 backdrop-blur-md border text-xs font-semibold text-white"
                          style={{
                            backgroundColor: "rgba(5,10,24,0.7)",
                            borderColor: `${draft.accentColor}88`,
                            boxShadow: draft.glowEffects ? `0 0 18px -6px ${draft.glowColor}` : "none",
                          }}
                        >
                          {label}
                        </div>
                      ))}
                    </div>
                  </div>
                </div>
              )}

              {activeStudio === "reset" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Reset Appearance
                  </h2>
                  <p className="text-sm text-slate-300 leading-relaxed max-w-xl">
                    Kembalikan semua warna, tema, wallpaper, susun atur dan gaya antara muka kepada tetapan asal Cyber Navy IMRAN SMART TV.
                  </p>
                  <button
                    type="button"
                    onClick={handleReset}
                    className="px-5 py-2.5 rounded-xl bg-rose-500/20 border border-rose-400/40 text-sm font-medium text-rose-200 cursor-pointer inline-flex items-center gap-2"
                  >
                    <RotateCcw className="h-4 w-4" />
                    Reset Kepada Asal
                  </button>
                </div>
              )}

              {activeStudio === "ambient" && (
                <div className="space-y-5">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Ambient Lighting
                  </h2>
                  <ToggleRow
                    label="Pencahayaan Ambien Mengikut Tema"
                    description="Pancaran cahaya neon lembut di belakang panel ruang tamu."
                    checked={draft.ambientLighting}
                    onToggle={() => setDraft((p) => ({ ...p, ambientLighting: !p.ambientLighting }))}
                  />
                  <div className="rounded-2xl bg-[#050A18]/80 border border-white/10 p-5 space-y-3">
                    <div className="flex items-center justify-between text-xs">
                      <span className="text-slate-300">Keamatan Cahaya Ambien</span>
                      <span className="text-white font-mono">{draft.ambientIntensity}%</span>
                    </div>
                    <input
                      type="range"
                      min={0}
                      max={100}
                      value={draft.ambientIntensity}
                      onChange={(e) => setDraft((p) => ({ ...p, ambientIntensity: Number(e.target.value) }))}
                      className="w-full accent-cyan-400 cursor-pointer"
                    />
                  </div>
                </div>
              )}

              {activeStudio === "screensaver" && (
                <div className="space-y-5">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                      Screensaver Studio
                    </h2>
                    <button
                      type="button"
                      onClick={() => setShowScreensaver(true)}
                      className="px-4 py-2 rounded-xl bg-white/10 text-xs font-medium text-white cursor-pointer"
                    >
                      Pratonton Skrin Rehat
                    </button>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    {SCREENSAVER_MODES.map((m) => (
                      <button
                        key={m.id}
                        type="button"
                        onClick={() => setDraft((p) => ({ ...p, screensaverMode: m.id }))}
                        className={`tv-card rounded-2xl bg-[#050A18]/85 p-5 text-left cursor-pointer ${
                          draft.screensaverMode === m.id ? "tv-card-focused" : ""
                        }`}
                      >
                        <div className="text-base font-semibold text-white">{m.label}</div>
                        <p className="text-xs text-slate-400 mt-1">{m.desc}</p>
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {activeStudio === "widgets" && (
                <div className="space-y-3">
                  <h2 className="text-xl font-bold text-white mb-2" style={{ fontFamily: "var(--font-display)" }}>
                    Widget Customizer
                  </h2>
                  <ToggleRow label="Jam Digital" description="Papar waktu semasa di bahagian atas." checked={draft.showWidgetClock} onToggle={() => setDraft((p) => ({ ...p, showWidgetClock: !p.showWidgetClock }))} />
                  <ToggleRow label="Tarikh" description="Papar hari dan tarikh penuh." checked={draft.showWidgetDate} onToggle={() => setDraft((p) => ({ ...p, showWidgetDate: !p.showWidgetDate }))} />
                  <ToggleRow label="Maklumat Sistem" description="Papar ringkasan Tanix TX6 & Android 9." checked={draft.showWidgetSystem} onToggle={() => setDraft((p) => ({ ...p, showWidgetSystem: !p.showWidgetSystem }))} />
                  <ToggleRow label="Cuaca (Jika API Tersedia)" description="Tiada data palsu dipaparkan jika sumber cuaca belum disambungkan." checked={draft.showWidgetWeather} onToggle={() => setDraft((p) => ({ ...p, showWidgetWeather: !p.showWidgetWeather }))} />
                </div>
              )}

              {activeStudio === "startup" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Startup Appearance & Full Boot Experience
                  </h2>
                  <ToggleRow
                    label="Animasi Pembukaan Sinematik IMRAN SMART TV"
                    description="Dimainkan hanya ketika aplikasi dibuka (~4 saat) dengan butang Skip Animation."
                    checked={draft.startupCinematic}
                    onToggle={() => setDraft((p) => ({ ...p, startupCinematic: !p.startupCinematic }))}
                  />

                  <div className="rounded-2xl bg-black/45 border border-white/10 p-4 space-y-3">
                    <div className="text-xs font-semibold uppercase tracking-wider" style={{ color: "var(--tv-accent)" }}>
                      Urutan Full Boot Experience — Tanix TX6 (Android 9)
                    </div>
                    <ol className="space-y-2 text-xs text-slate-300">
                      <li className="flex items-start justify-between gap-3">
                        <span>1. Tekan butang kuasa Tanix TX6 → Boot Logo</span>
                        <span className="text-slate-400 shrink-0">Logo asal (dilindungi firmware)</span>
                      </li>
                      <li className="flex items-start justify-between gap-3">
                        <span>2. Android Boot Animation sistem</span>
                        <span className="text-slate-400 shrink-0">Dikekalkan selamat (tiada auto-flash)</span>
                      </li>
                      <li className="flex items-start justify-between gap-3">
                        <span>3. Android 9 selesai boot → Lancar automatik</span>
                        <span className="font-medium shrink-0" style={{ color: "var(--tv-accent)" }}>Home Launcher (CATEGORY_HOME)</span>
                      </li>
                      <li className="flex items-start justify-between gap-3">
                        <span>4. Cinematic Startup Animation</span>
                        <span className="text-white shrink-0">IMRAN SMART TV</span>
                      </li>
                      <li className="flex items-start justify-between gap-3">
                        <span>5. Paparan utama ruang tamu</span>
                        <span className="text-white shrink-0">Home Screen IMRAN SMART TV</span>
                      </li>
                    </ol>
                  </div>

                  <div className="flex flex-wrap gap-3">
                    <button
                      type="button"
                      onClick={onReplayBoot}
                      className="tv-card px-4 py-2.5 rounded-xl bg-white/10 text-xs font-medium text-white cursor-pointer"
                    >
                      Mainkan Semula Animasi Pembukaan
                    </button>
                  </div>

                  <p className="text-xs text-slate-400 leading-relaxed">
                    Pemeriksaan keselamatan: Aplikasi Android biasa tidak boleh menggantikan boot logo bootloader Allwinner H6 atau boot animation `/system/media/bootanimation.zip` tanpa pengubahsuaian firmware. IMRAN SMART TV tidak pernah mem-flash firmware secara automatik bagi mengelakkan risiko bootloop — apabila APK dipasang dan ditetapkan sebagai <span className="text-slate-200">Home Launcher</span> utama pada Android 9, ia dilancarkan secara automatik selepas boot.
                  </p>
                </div>
              )}

              {activeStudio === "visualizer" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Visualizer Effects
                  </h2>
                  <ToggleRow
                    label="Efek Visual Muzik"
                    description="Aktif hanya apabila akses audio dibenarkan oleh Android 9."
                    checked={draft.visualizerEnabled}
                    onToggle={() => setDraft((p) => ({ ...p, visualizerEnabled: !p.visualizerEnabled }))}
                  />
                  <p className="text-xs text-slate-400 rounded-xl bg-black/40 border border-white/10 p-4">
                    Pada peranti tanpa kebenaran audio `RECORD_AUDIO`, efek visual muzik tidak akan membaca audio sistem atau memaparkan graf palsu.
                  </p>
                </div>
              )}

              {activeStudio === "ai-wallpaper" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    AI Wallpaper Generator
                  </h2>
                  <div className="rounded-2xl bg-black/45 border border-white/10 p-5 space-y-2">
                    <div className="text-sm font-semibold text-white">Integrasi API Belum Dikonfigurasikan</div>
                    <p className="text-xs text-slate-400 leading-relaxed">
                      Tiada API penjana wallpaper disambungkan pada aplikasi ini. Selaras dengan polisi keselamatan, tiada imej palsu dijana — anda boleh memuat naik gambar sendiri melalui **Wallpaper Studio** atau menambah endpoint proksi pelayan yang sah kemudian.
                    </p>
                  </div>
                </div>
              )}

              {activeStudio === "scheduler" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Auto Theme Scheduler
                  </h2>
                  <ToggleRow
                    label="Tukar Tema Automatik Mengikut Waktu"
                    description="Guna tema siang dan tema malam berdasarkan jam peranti."
                    checked={draft.autoScheduleEnabled}
                    onToggle={() => setDraft((p) => ({ ...p, autoScheduleEnabled: !p.autoScheduleEnabled }))}
                  />
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <div className="rounded-2xl bg-[#050A18]/80 border border-white/10 p-4 space-y-2">
                      <div className="text-xs text-slate-300 flex items-center gap-1.5">
                        <Clock className="h-3.5 w-3.5" /> Waktu Siang (Jam)
                      </div>
                      <input
                        type="number"
                        min={0}
                        max={23}
                        value={draft.dayStartHour}
                        onChange={(e) => setDraft((p) => ({ ...p, dayStartHour: Number(e.target.value) }))}
                        className="w-full px-3 py-2 rounded-lg bg-black/50 border border-white/15 text-sm text-white"
                      />
                    </div>
                    <div className="rounded-2xl bg-[#050A18]/80 border border-white/10 p-4 space-y-2">
                      <div className="text-xs text-slate-300 flex items-center gap-1.5">
                        <Clock className="h-3.5 w-3.5" /> Waktu Malam (Jam)
                      </div>
                      <input
                        type="number"
                        min={0}
                        max={23}
                        value={draft.nightStartHour}
                        onChange={(e) => setDraft((p) => ({ ...p, nightStartHour: Number(e.target.value) }))}
                        className="w-full px-3 py-2 rounded-lg bg-black/50 border border-white/15 text-sm text-white"
                      />
                    </div>
                  </div>
                </div>
              )}

              {activeStudio === "backup" && (
                <div className="space-y-4">
                  <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                    Backup & Restore Themes
                  </h2>
                  <div className="flex flex-wrap gap-3">
                    <button
                      type="button"
                      onClick={handleExportBackup}
                      className="px-4 py-2 rounded-xl bg-white/10 text-xs font-medium text-white cursor-pointer"
                    >
                      Eksport JSON Sandaran
                    </button>
                    <button
                      type="button"
                      onClick={handleImportBackup}
                      className="px-4 py-2 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer"
                      style={{ background: "var(--tv-accent-gradient)" }}
                    >
                      Pulihkan dari JSON
                    </button>
                  </div>
                  <textarea
                    rows={7}
                    value={backupText}
                    onChange={(e) => setBackupText(e.target.value)}
                    placeholder="Tampal sandaran JSON tema di sini atau tekan Eksport JSON Sandaran..."
                    className="w-full rounded-xl bg-black/55 border border-white/15 p-3 text-xs font-mono text-slate-200 focus:outline-none focus:border-[var(--tv-accent)]"
                  />
                </div>
              )}
            </div>

            {/* Bottom Sticky Action Bar: Preview, Apply Theme, Reset */}
            <div className="pt-4 border-t border-white/10 flex flex-wrap items-center justify-end gap-3">
              <button
                type="button"
                onClick={handleReset}
                className="tv-card px-5 py-2.5 rounded-xl bg-white/[0.06] text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2"
              >
                <RotateCcw className="h-3.5 w-3.5" />
                Reset
              </button>
              <button
                type="button"
                onClick={() => setShowPreviewModal(true)}
                className="tv-card px-5 py-2.5 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-white cursor-pointer inline-flex items-center gap-2"
              >
                <Eye className="h-3.5 w-3.5" style={{ color: draft.accentColor }} />
                Preview
              </button>
              <button
                type="button"
                onClick={handleApply}
                className="px-6 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer inline-flex items-center gap-2 shadow-lg"
                style={{
                  background: `linear-gradient(135deg, ${draft.primaryColor}, ${draft.accentColor}, ${draft.glowColor})`,
                }}
              >
                <Check className="h-4 w-4" />
                Apply Theme
              </button>
            </div>
          </section>
        </div>
      </div>

      {/* Live Preview Modal */}
      {showPreviewModal && (
        <div
          className="fixed inset-0 z-40 bg-black/80 backdrop-blur-sm flex items-center justify-center p-6"
          onClick={() => setShowPreviewModal(false)}
        >
          <div
            className="relative w-full max-w-4xl aspect-video rounded-3xl overflow-hidden border border-white/20 shadow-2xl p-8 flex flex-col justify-between"
            onClick={(e) => e.stopPropagation()}
          >
            <img src={activeWallpaperSrc} alt="" className="absolute inset-0 h-full w-full object-cover" />
            <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/35 to-black/45" />
            <div className="relative z-10 flex items-center justify-between">
              <div className="text-lg font-bold tracking-[0.2em] text-white">
                IMRAN <span style={{ color: draft.accentColor }}>SMART TV</span>
              </div>
              <button
                type="button"
                onClick={() => setShowPreviewModal(false)}
                className="h-9 w-9 rounded-xl bg-black/55 text-white flex items-center justify-center cursor-pointer"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="relative z-10 space-y-3">
              <div className="text-2xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                {activeThemeMeta.label} · {draft.interfaceStyle}
              </div>
              <div className="grid grid-cols-4 gap-3">
                {["IMRAN AI", "Aplikasi 2.0", "Media", "Kawalan"].map((name) => (
                  <div
                    key={name}
                    className="rounded-xl p-4 border text-sm font-semibold text-white backdrop-blur-md"
                    style={{
                      backgroundColor: "rgba(5,10,24,0.72)",
                      borderColor: `${draft.accentColor}88`,
                    }}
                  >
                    {name}
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Screensaver Preview Overlay */}
      {showScreensaver && (
        <div
          className="fixed inset-0 z-50 bg-[#02040A] flex flex-col items-center justify-center cursor-pointer"
          onClick={() => setShowScreensaver(false)}
        >
          <img
            src={
              draft.screensaverMode === "galaxy"
                ? MEDIA_ASSETS.aiOrb
                : draft.screensaverMode === "nature"
                  ? MEDIA_ASSETS.mediaShowcase
                  : MEDIA_ASSETS.wallpaper
            }
            alt=""
            className="absolute inset-0 h-full w-full object-cover opacity-50"
          />
          <div className="relative z-10 text-center">
            <div className="imran-smart-title text-6xl md:text-8xl font-bold font-mono text-white">
              {new Date().toLocaleTimeString("ms-MY", { hour: "2-digit", minute: "2-digit", hour12: false })}
            </div>
            <div className="mt-3 text-sm tracking-[0.26em] uppercase text-cyan-200/80">
              IMRAN SMART TV · {draft.screensaverMode}
            </div>
            <div className="mt-8 text-xs text-slate-400">Tekan mana-mana kawasan untuk keluar</div>
          </div>
        </div>
      )}
    </div>
  );
}

function ToggleRow({
  label,
  description,
  checked,
  onToggle,
}: {
  label: string;
  description: string;
  checked: boolean;
  onToggle: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onToggle}
      className="w-full rounded-2xl bg-[#050A18]/80 border border-white/10 p-4 flex items-center justify-between gap-4 text-left cursor-pointer"
    >
      <div>
        <div className="text-sm font-medium text-white">{label}</div>
        <div className="text-xs text-slate-400 mt-0.5">{description}</div>
      </div>
      <span
        className="px-3 py-1 rounded-full text-[11px] font-semibold shrink-0"
        style={{
          backgroundColor: checked ? "var(--tv-accent-soft)" : "rgba(148,163,184,0.12)",
          color: checked ? "var(--tv-accent)" : "#94a3b8",
        }}
      >
        {checked ? "Aktif" : "Mati"}
      </span>
    </button>
  );
}

function ColorField({ label, value, onChange }: { label: string; value: string; onChange: (val: string) => void }) {
  return (
    <div className="rounded-2xl bg-[#050A18]/80 border border-white/10 p-4 space-y-3">
      <div className="text-xs font-medium text-slate-300">{label}</div>
      <div className="flex items-center gap-3">
        <input
          type="color"
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="h-10 w-12 rounded-lg border border-white/15 bg-transparent cursor-pointer"
        />
        <span className="text-xs font-mono text-white">{value.toUpperCase()}</span>
      </div>
    </div>
  );
}
