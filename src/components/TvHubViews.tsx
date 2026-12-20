import { useEffect, useMemo, useRef, useState } from "react";
import {
  ArrowLeft,
  Cast,
  Disc3,
  ExternalLink,
  FolderOpen,
  Gamepad2,
  Globe,
  HardDrive,
  HdmiPort,
  Image as ImageIcon,
  MonitorSmartphone,
  Music,
  Pause,
  Play,
  Radio,
  SkipBack,
  SkipForward,
  Sparkles,
  Trash2,
  Tv,
  Video,
  Volume2,
  Wifi,
  WifiOff,
} from "lucide-react";
import { MEDIA_ASSETS } from "../data/tvApps";
import type { ScreenId, TvAppItem } from "../types/tvos";
import { AppIcon } from "./AppIcon";

interface CategoryHubProps {
  mode: "live" | "movies" | "series" | "games" | "input";
  apps: TvAppItem[];
  onLaunchApp: (app: TvAppItem) => void;
  onNavigate: (screen: ScreenId) => void;
  onBack: () => void;
}

const HUB_META: Record<
  CategoryHubProps["mode"],
  { title: string; subtitle: string; categories: string[]; icon: typeof Tv }
> = {
  live: {
    title: "Live TV",
    subtitle: "Saluran langsung & aplikasi siaran TV tempatan/antarabangsa (berfungsi terus pada APK Tanix TX6).",
    categories: ["penstriman"],
    icon: Radio,
  },
  movies: {
    title: "Movies",
    subtitle: "Filem HD/1080p melalui aplikasi penstriman & pemain media USB tempatan (offline).",
    categories: ["penstriman", "media"],
    icon: Video,
  },
  series: {
    title: "Series",
    subtitle: "Siri TV, drama & rancangan keluarga kegemaran anda.",
    categories: ["penstriman"],
    icon: Tv,
  },
  games: {
    title: "Games",
    subtitle: "Permainan Android TV, emulator & sokongan alat kawalan Bluetooth.",
    categories: ["permainan", "utiliti"],
    icon: Gamepad2,
  },
  input: {
    title: "Input / HDMI",
    subtitle: "Pilih sumber paparan TV, HDMI atau cerminan skrin tanpa wayar.",
    categories: ["utiliti"],
    icon: HdmiPort,
  },
};

export function TvCategoryHubView({ mode, apps, onLaunchApp, onNavigate, onBack }: CategoryHubProps) {
  const meta = HUB_META[mode];
  const Icon = meta.icon;
  const filteredApps = useMemo(
    () => apps.filter((a) => meta.categories.includes(a.category)),
    [apps, meta.categories],
  );

  const hdmiSources = [
    { id: "hdmi1", label: "HDMI 1 (Tanix TX6 Utama)", status: "Aktif · 1920 × 1080", note: "Input utama Android TV Box" },
    { id: "hdmi2", label: "HDMI 2", status: "Sedia", note: "Konsol / Dekoder TV lain" },
    { id: "av", label: "AV / Komposit", status: "Sedia", note: "Input analog TV lama" },
    { id: "mirror", label: "Screen Mirroring / Cast", status: "Wi-Fi Tempatan", note: "Buka alat Mirroring / Cast" },
  ];

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3.5">
          <div
            className="h-12 w-12 rounded-2xl flex items-center justify-center shrink-0"
            style={{ backgroundColor: "var(--tv-accent-soft)", color: "var(--tv-accent)" }}
          >
            <Icon className="h-6 w-6" />
          </div>
          <div>
            <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
              {meta.title}
            </h1>
            <p className="text-sm text-slate-300 mt-0.5">{meta.subtitle}</p>
          </div>
        </div>
        <button
          type="button"
          onClick={onBack}
          className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2"
        >
          <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
          Kembali
        </button>
      </div>

      {mode === "input" ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {hdmiSources.map((src) => (
            <button
              key={src.id}
              type="button"
              onClick={() => (src.id === "mirror" ? onNavigate("tools") : onNavigate("system"))}
              className="tv-card rounded-2xl bg-[#0C1017]/92 p-6 text-left cursor-pointer flex flex-col justify-between min-h-[160px]"
            >
              <HdmiPort className="h-7 w-7" style={{ color: "var(--tv-accent)" }} />
              <div className="mt-4">
                <div className="text-lg font-bold text-white">{src.label}</div>
                <div className="text-xs font-medium mt-1" style={{ color: "var(--tv-accent)" }}>
                  {src.status}
                </div>
                <p className="text-xs text-slate-400 mt-1">{src.note}</p>
              </div>
            </button>
          ))}
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
          {filteredApps.map((app) => (
            <button
              key={app.id}
              type="button"
              onClick={() => onLaunchApp(app)}
              className="tv-card rounded-2xl bg-[#0C1017]/92 p-5 text-left cursor-pointer flex items-start gap-4"
            >
              <div className="h-14 w-14 rounded-2xl overflow-hidden shrink-0 ring-1 ring-white/10">
                <AppIcon appId={app.id} iconKey={app.iconKey} className="h-14 w-14" />
              </div>
              <div className="min-w-0">
                <div className="text-base font-bold text-white truncate">{app.name}</div>
                <div className="text-xs text-slate-400 line-clamp-2 mt-1">{app.description}</div>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

interface MusicPlayerViewProps {
  onBack: () => void;
}

interface LocalTrack {
  id: string;
  name: string;
  url: string;
  sizeLabel: string;
}

export function MusicPlayerView({ onBack }: MusicPlayerViewProps) {
  const [tracks, setTracks] = useState<LocalTrack[]>([]);
  const [currentIdx, setCurrentIdx] = useState(0);
  const [playing, setPlaying] = useState(false);
  const [progress, setProgress] = useState(0);
  const [volume, setVolume] = useState(0.8);
  const audioRef = useRef<HTMLAudioElement | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const currentTrack = tracks[currentIdx] ?? null;

  useEffect(() => {
    const el = audioRef.current;
    if (!el) return;
    el.volume = volume;
  }, [volume]);

  useEffect(() => {
    return () => {
      tracks.forEach((t) => URL.revokeObjectURL(t.url));
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  function handleAddFiles(fileList: FileList | null) {
    if (!fileList || fileList.length === 0) return;
    const added: LocalTrack[] = Array.from(fileList)
      .filter((f) => f.type.startsWith("audio/") || /\.(mp3|wav|flac|m4a|ogg)$/i.test(f.name))
      .map((f) => ({
        id: `${f.name}-${f.size}-${Date.now()}`,
        name: f.name.replace(/\.[^/.]+$/, ""),
        url: URL.createObjectURL(f),
        sizeLabel: `${(f.size / (1024 * 1024)).toFixed(1)} MB`,
      }));
    if (added.length > 0) {
      setTracks((prev) => [...prev, ...added]);
    }
  }

  function togglePlay() {
    const el = audioRef.current;
    if (!el || !currentTrack) return;
    if (playing) {
      el.pause();
      setPlaying(false);
    } else {
      void el.play().then(() => setPlaying(true)).catch(() => setPlaying(false));
    }
  }

  function selectTrack(idx: number) {
    setCurrentIdx(idx);
    setProgress(0);
    window.setTimeout(() => {
      const el = audioRef.current;
      if (el) {
        void el.play().then(() => setPlaying(true)).catch(() => setPlaying(false));
      }
    }, 50);
  }

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3.5">
          <div
            className="h-12 w-12 rounded-2xl flex items-center justify-center shrink-0"
            style={{ backgroundColor: "var(--tv-accent-soft)", color: "var(--tv-accent)" }}
          >
            <Music className="h-6 w-6" />
          </div>
          <div>
            <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
              Pemain Muzik (Offline)
            </h1>
            <p className="text-sm text-slate-300 mt-0.5">
              Mainkan fail MP3, WAV, FLAC atau M4A terus daripada storan peranti atau pemacu USB tanpa internet.
            </p>
          </div>
        </div>
        <div className="flex items-center gap-3">
          <input
            ref={fileInputRef}
            type="file"
            accept="audio/*"
            multiple
            className="hidden"
            onChange={(e) => handleAddFiles(e.target.files)}
          />
          <button
            type="button"
            onClick={() => fileInputRef.current?.click()}
            className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-sm font-semibold cursor-pointer"
            style={{ color: "var(--tv-accent)" }}
          >
            + Pilih Lagu Tempatan
          </button>
          <button
            type="button"
            onClick={onBack}
            className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2"
          >
            <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
            Kembali
          </button>
        </div>
      </div>

      <audio
        ref={audioRef}
        src={currentTrack?.url}
        onTimeUpdate={(e) => {
          const el = e.currentTarget;
          if (el.duration > 0) setProgress((el.currentTime / el.duration) * 100);
        }}
        onEnded={() => {
          if (tracks.length > 0) selectTrack((currentIdx + 1) % tracks.length);
        }}
      />

      <div className="rounded-3xl bg-[#0C1017]/92 border border-white/10 p-6 md:p-8 flex flex-col md:flex-row items-center gap-8">
        <div className="h-28 w-28 rounded-3xl bg-white/[0.06] flex items-center justify-center shrink-0">
          <Disc3 className={`h-14 w-14 ${playing ? "animate-spin" : ""}`} style={{ color: "var(--tv-accent)" }} />
        </div>
        <div className="flex-1 w-full space-y-4">
          <div>
            <div className="text-xl font-bold text-white truncate">
              {currentTrack ? currentTrack.name : "Tiada lagu dipilih"}
            </div>
            <div className="text-xs text-slate-400 mt-1">
              {currentTrack
                ? `${currentTrack.sizeLabel} · Audio Tempatan`
                : "Tekan '+ Pilih Lagu Tempatan' untuk memainkan muzik secara luar talian."}
            </div>
          </div>

          <input
            type="range"
            min={0}
            max={100}
            value={progress}
            onChange={(e) => {
              const el = audioRef.current;
              const val = Number(e.target.value);
              setProgress(val);
              if (el && el.duration > 0) el.currentTime = (val / 100) * el.duration;
            }}
            aria-label="Kemajuan lagu"
            className="w-full accent-sky-400"
          />

          <div className="flex flex-wrap items-center justify-between gap-4">
            <div className="flex items-center gap-3">
              <button
                type="button"
                disabled={tracks.length === 0}
                onClick={() => selectTrack((currentIdx - 1 + tracks.length) % tracks.length)}
                className="tv-card h-11 w-11 rounded-xl bg-[#111827] flex items-center justify-center text-white cursor-pointer disabled:opacity-40"
                aria-label="Lagu sebelumnya"
              >
                <SkipBack className="h-5 w-5" />
              </button>
              <button
                type="button"
                disabled={!currentTrack}
                onClick={togglePlay}
                className="h-12 px-6 rounded-xl font-semibold text-[#03060D] inline-flex items-center gap-2 cursor-pointer disabled:opacity-40"
                style={{ backgroundColor: "var(--tv-accent)" }}
              >
                {playing ? <Pause className="h-5 w-5" /> : <Play className="h-5 w-5" />}
                {playing ? "Jeda" : "Main"}
              </button>
              <button
                type="button"
                disabled={tracks.length === 0}
                onClick={() => selectTrack((currentIdx + 1) % tracks.length)}
                className="tv-card h-11 w-11 rounded-xl bg-[#111827] flex items-center justify-center text-white cursor-pointer disabled:opacity-40"
                aria-label="Lagu seterusnya"
              >
                <SkipForward className="h-5 w-5" />
              </button>
            </div>

            <div className="flex items-center gap-2.5 text-slate-300">
              <Volume2 className="h-4 w-4" />
              <input
                type="range"
                min={0}
                max={1}
                step={0.05}
                value={volume}
                onChange={(e) => setVolume(Number(e.target.value))}
                aria-label="Kelantangan"
                className="w-28 accent-sky-400"
              />
            </div>
          </div>
        </div>
      </div>

      {tracks.length > 0 && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
          {tracks.map((t, i) => (
            <button
              key={t.id}
              type="button"
              onClick={() => selectTrack(i)}
              className={`tv-card rounded-2xl bg-[#0C1017]/92 p-4 text-left cursor-pointer flex items-center justify-between gap-3 ${
                i === currentIdx ? "tv-card-focused" : ""
              }`}
            >
              <div className="min-w-0">
                <div className="text-sm font-semibold text-white truncate">{t.name}</div>
                <div className="text-xs text-slate-400">{t.sizeLabel}</div>
              </div>
              <Play className="h-4 w-4 shrink-0" style={{ color: "var(--tv-accent)" }} />
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

type ToolTab = "browser" | "files" | "mirror" | "record" | "storage";

interface TvToolsViewProps {
  online: boolean;
  onNavigate: (screen: ScreenId) => void;
  onOpenScreensaver: () => void;
  onClearChatCache: () => void;
  onBack: () => void;
}

export function TvToolsView({
  online,
  onNavigate,
  onOpenScreensaver,
  onClearChatCache,
  onBack,
}: TvToolsViewProps) {
  const [tab, setTab] = useState<ToolTab>("browser");
  const [urlDraft, setUrlDraft] = useState("https://www.google.com");
  const [localFiles, setLocalFiles] = useState<Array<{ name: string; size: string; type: string; url: string }>>([]);
  const [storageInfo, setStorageInfo] = useState<{ usedMb: string; quotaMb: string }>({ usedMb: "-", quotaMb: "-" });
  const [recording, setRecording] = useState(false);
  const [recordNote, setRecordNote] = useState<string | null>(null);
  const [cacheNotice, setCacheNotice] = useState<string | null>(null);
  const recorderRef = useRef<MediaRecorder | null>(null);
  const filePickerRef = useRef<HTMLInputElement | null>(null);

  useEffect(() => {
    if (typeof navigator.storage?.estimate === "function") {
      void navigator.storage
        .estimate()
        .then((res) => {
          const used = ((res.usage ?? 0) / (1024 * 1024)).toFixed(2);
          const quota = ((res.quota ?? 0) / (1024 * 1024)).toFixed(0);
          setStorageInfo({ usedMb: `${used} MB`, quotaMb: `${quota} MB` });
        })
        .catch(() => undefined);
    }
  }, []);

  async function toggleScreenRecord() {
    if (recording && recorderRef.current) {
      recorderRef.current.stop();
      setRecording(false);
      return;
    }
    const getDisplay = navigator.mediaDevices?.getDisplayMedia;
    if (!getDisplay) {
      setRecordNote("Rakaman skrin tidak disokong oleh pelayar/peranti ini.");
      return;
    }
    try {
      const stream = await navigator.mediaDevices.getDisplayMedia({ video: true, audio: false });
      const chunks: BlobPart[] = [];
      const rec = new MediaRecorder(stream);
      rec.ondataavailable = (ev) => {
        if (ev.data.size > 0) chunks.push(ev.data);
      };
      rec.onstop = () => {
        stream.getTracks().forEach((t) => t.stop());
        const blob = new Blob(chunks, { type: "video/webm" });
        const link = document.createElement("a");
        link.href = URL.createObjectURL(blob);
        link.download = `imran-smart-tv-${Date.now()}.webm`;
        link.click();
        setRecordNote("Rakaman selesai dan disimpan sebagai fail .webm.");
        setRecording(false);
      };
      recorderRef.current = rec;
      rec.start();
      setRecording(true);
      setRecordNote("Rakaman skrin sedang berjalan...");
    } catch {
      setRecordNote("Rakaman skrin dibatalkan atau tidak disokong.");
      setRecording(false);
    }
  }

  const tabs: Array<{ id: ToolTab; label: string; icon: typeof Globe }> = [
    { id: "browser", label: "Pelayar Web", icon: Globe },
    { id: "files", label: "File Manager", icon: FolderOpen },
    { id: "mirror", label: "Mirroring & Cast", icon: Cast },
    { id: "record", label: "Rakaman Skrin", icon: MonitorSmartphone },
    { id: "storage", label: "Pengurusan Storan", icon: HardDrive },
  ];

  const bookmarks = [
    { label: "Google", url: "https://www.google.com" },
    { label: "YouTube", url: "https://www.youtube.com/tv" },
    { label: "Wikipedia", url: "https://ms.wikipedia.org" },
    { label: "Berita RTM", url: "https://berita.rtm.gov.my" },
  ];

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            Pusat Utiliti TV
          </h1>
          <p className="text-sm text-slate-300 mt-1">
            Pelayar web, File Manager, Screen Mirroring/Cast, Galeri, Pemain Muzik, Rakaman Skrin, Penjimat Skrin &amp; Storan.
          </p>
        </div>
        <button
          type="button"
          onClick={onBack}
          className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2"
        >
          <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
          Kembali
        </button>
      </div>

      {/* Quick jump shortcuts for Gallery, Music, Screensaver */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <button
          type="button"
          onClick={() => onNavigate("media")}
          className="tv-card rounded-2xl bg-[#0C1017]/92 p-4 flex items-center gap-3 text-left cursor-pointer"
        >
          <ImageIcon className="h-6 w-6 shrink-0" style={{ color: "var(--tv-accent)" }} />
          <div>
            <div className="text-sm font-bold text-white">Galeri Gambar &amp; Video</div>
            <div className="text-xs text-slate-400">Buka media tempatan &amp; USB</div>
          </div>
        </button>
        <button
          type="button"
          onClick={() => onNavigate("music")}
          className="tv-card rounded-2xl bg-[#0C1017]/92 p-4 flex items-center gap-3 text-left cursor-pointer"
        >
          <Music className="h-6 w-6 shrink-0" style={{ color: "var(--tv-accent)" }} />
          <div>
            <div className="text-sm font-bold text-white">Pemain Muzik</div>
            <div className="text-xs text-slate-400">Main MP3/FLAC/WAV luar talian</div>
          </div>
        </button>
        <button
          type="button"
          onClick={onOpenScreensaver}
          className="tv-card rounded-2xl bg-[#0C1017]/92 p-4 flex items-center gap-3 text-left cursor-pointer"
        >
          <Sparkles className="h-6 w-6 shrink-0" style={{ color: "var(--tv-accent)" }} />
          <div>
            <div className="text-sm font-bold text-white">Penjimat Skrin</div>
            <div className="text-xs text-slate-400">Mod jam &amp; gunung bintang OLED</div>
          </div>
        </button>
      </div>

      {/* Tool Tabs */}
      <div className="flex flex-wrap gap-2">
        {tabs.map((item) => {
          const Icon = item.icon;
          const active = tab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setTab(item.id)}
              className={`tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-xs font-semibold cursor-pointer inline-flex items-center gap-2 ${
                active ? "tv-card-focused" : "text-slate-300"
              }`}
              style={active ? { color: "var(--tv-accent)" } : undefined}
            >
              <Icon className="h-4 w-4" />
              {item.label}
            </button>
          );
        })}
      </div>

      {/* Tool Panels */}
      <div className="rounded-3xl bg-[#0C1017]/92 border border-white/10 p-6 space-y-5">
        {tab === "browser" && (
          <div className="space-y-4">
            <h2 className="text-lg font-bold text-white">Pelayar Web TV</h2>
            <div className="flex flex-col sm:flex-row gap-3">
              <input
                type="url"
                value={urlDraft}
                onChange={(e) => setUrlDraft(e.target.value)}
                placeholder="https://..."
                aria-label="Alamat web"
                className="flex-1 rounded-xl bg-[#111827] border border-white/15 px-4 py-3 text-sm text-white focus:outline-none focus:border-[var(--tv-accent)]"
              />
              <a
                href={urlDraft.startsWith("http") ? urlDraft : `https://${urlDraft}`}
                target="_blank"
                rel="noopener noreferrer"
                className="px-5 py-3 rounded-xl text-sm font-semibold text-[#03060D] inline-flex items-center justify-center gap-2"
                style={{ backgroundColor: "var(--tv-accent)" }}
              >
                <ExternalLink className="h-4 w-4" />
                Buka Laman
              </a>
            </div>
            <div className="flex flex-wrap gap-2.5">
              {bookmarks.map((bm) => (
                <a
                  key={bm.url}
                  href={bm.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="tv-card px-4 py-2 rounded-xl bg-[#111827] text-xs font-medium text-slate-200 inline-flex items-center gap-1.5"
                >
                  <Globe className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} />
                  {bm.label}
                </a>
              ))}
            </div>
          </div>
        )}

        {tab === "files" && (
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 className="text-lg font-bold text-white">File Manager (Fail Tempatan)</h2>
              <input
                ref={filePickerRef}
                type="file"
                multiple
                className="hidden"
                onChange={(e) => {
                  const list = Array.from(e.target.files ?? []).map((f) => ({
                    name: f.name,
                    size: `${(f.size / 1024).toFixed(1)} KB`,
                    type: f.type || "fail",
                    url: URL.createObjectURL(f),
                  }));
                  setLocalFiles(list);
                }}
              />
              <button
                type="button"
                onClick={() => filePickerRef.current?.click()}
                className="tv-card px-4 py-2.5 rounded-xl bg-[#111827] text-xs font-semibold cursor-pointer"
                style={{ color: "var(--tv-accent)" }}
              >
                + Semak Fail Peranti
              </button>
            </div>
            {localFiles.length === 0 ? (
              <p className="text-sm text-slate-400">
                Pada Tanix TX6 Android 9, File Manager membuka Pengurus Fail / USB secara terus. Di web, klik &ldquo;+ Semak Fail Peranti&rdquo; untuk melihat fail tempatan.
              </p>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
                {localFiles.map((f) => (
                  <div key={`${f.name}-${f.size}`} className="rounded-xl bg-[#111827] border border-white/10 p-3.5">
                    <div className="text-sm font-semibold text-white truncate">{f.name}</div>
                    <div className="text-xs text-slate-400 mt-0.5">{f.type} · {f.size}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {tab === "mirror" && (
          <div className="space-y-4">
            <div className="flex items-center gap-2 text-sm font-semibold">
              {online ? (
                <Wifi className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
              ) : (
                <WifiOff className="h-4 w-4 text-slate-400" />
              )}
              <span className="text-white">
                {online ? "Rangkaian Wi-Fi Aktif — Sedia untuk Mirroring / Cast" : "Luar Talian — Sambungkan telefon & TV Box pada Wi-Fi yang sama"}
              </span>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm text-slate-300">
              <div className="rounded-2xl bg-[#111827] border border-white/10 p-4 space-y-1.5">
                <div className="font-bold text-white">Screen Mirroring (Miracast)</div>
                <p className="text-xs text-slate-400">
                  Pada APK Tanix TX6, butang ini membuka aplikasi Miracast Receiver terbina dalam atau Tetapan Cast Android supaya anda boleh cerminkan skrin telefon tanpa kabel.
                </p>
              </div>
              <div className="rounded-2xl bg-[#111827] border border-white/10 p-4 space-y-1.5">
                <div className="font-bold text-white">Cast Telefon ke TV</div>
                <p className="text-xs text-slate-400">
                  Pastikan telefon &amp; Tanix TX6 berada pada rangkaian Wi-Fi yang sama, kemudian tekan ikon Cast pada YouTube/aplikasi video telefon anda.
                </p>
              </div>
            </div>
          </div>
        )}

        {tab === "record" && (
          <div className="space-y-4">
            <h2 className="text-lg font-bold text-white">Rakaman Skrin (Jika Disokong)</h2>
            <p className="text-sm text-slate-400">
              Menggunakan API rakaman skrin peranti jika disokong oleh pelayar/perkakasan. Pada Tanix TX6 Android 9, projek Android memanggil MediaProjection rasmi.
            </p>
            <button
              type="button"
              onClick={() => void toggleScreenRecord()}
              className="tv-card px-5 py-3 rounded-xl bg-[#111827] text-sm font-semibold cursor-pointer"
              style={{ color: recording ? "#f87171" : "var(--tv-accent)" }}
            >
              {recording ? "Hentikan Rakaman & Simpan" : "Mula Rakaman Skrin"}
            </button>
            {recordNote && <p className="text-xs text-slate-300">{recordNote}</p>}
          </div>
        )}

        {tab === "storage" && (
          <div className="space-y-4">
            <h2 className="text-lg font-bold text-white">Pengurusan Storan</h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="rounded-2xl bg-[#111827] border border-white/10 p-4">
                <div className="text-xs text-slate-400">Storan Web Digunakan</div>
                <div className="text-2xl font-bold text-white mt-1 tabular-nums">{storageInfo.usedMb}</div>
              </div>
              <div className="rounded-2xl bg-[#111827] border border-white/10 p-4">
                <div className="text-xs text-slate-400">Kuota Pelayar Anggaran</div>
                <div className="text-2xl font-bold text-white mt-1 tabular-nums">{storageInfo.quotaMb}</div>
              </div>
            </div>
            <button
              type="button"
              onClick={() => {
                onClearChatCache();
                setCacheNotice("Sejarah perbualan/cache ringan telah dikosongkan.");
              }}
              className="tv-card px-4 py-2.5 rounded-xl bg-[#111827] text-xs font-semibold text-slate-200 cursor-pointer inline-flex items-center gap-2"
            >
              <Trash2 className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
              Kosongkan Cache Perbualan AI
            </button>
            {cacheNotice && <p className="text-xs text-sky-300">{cacheNotice}</p>}
          </div>
        )}
      </div>
    </div>
  );
}

interface ScreensaverOverlayProps {
  onDismiss: () => void;
}

export function ScreensaverOverlay({ onDismiss }: ScreensaverOverlayProps) {
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    const id = window.setInterval(() => setNow(new Date()), 1000);
    const onKey = () => onDismiss();
    window.addEventListener("keydown", onKey);
    return () => {
      window.clearInterval(id);
      window.removeEventListener("keydown", onKey);
    };
  }, [onDismiss]);

  return (
    <button
      type="button"
      onClick={onDismiss}
      className="fixed inset-0 z-50 w-full h-full flex flex-col items-center justify-center cursor-pointer bg-[#02040D]"
      aria-label="Tutup penjimat skrin"
    >
      <img
        src={MEDIA_ASSETS.wallpaper}
        alt=""
        aria-hidden="true"
        className="absolute inset-0 w-full h-full object-cover opacity-80"
      />
      <div className="absolute inset-0 bg-gradient-to-t from-black/60 via-transparent to-black/30" />
      <div className="relative z-10 text-center space-y-2">
        <div
          className="text-6xl md:text-8xl font-bold text-white tracking-wider tabular-nums drop-shadow-2xl"
          style={{ fontFamily: "var(--font-mono)" }}
        >
          {now.toLocaleTimeString("ms-MY", { hour: "2-digit", minute: "2-digit", second: "2-digit", hour12: false })}
        </div>
        <div className="text-base md:text-xl text-slate-200">
          {now.toLocaleDateString("ms-MY", { weekday: "long", day: "numeric", month: "long", year: "numeric" })}
        </div>
        <div className="text-xs text-slate-300 pt-4">
          IMRAN SMART TV · Tekan mana-mana butang untuk kembali
        </div>
      </div>
    </button>
  );
}
