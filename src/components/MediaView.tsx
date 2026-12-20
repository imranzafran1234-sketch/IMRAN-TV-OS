import { useEffect, useMemo, useRef, useState } from "react";
import { Film, FolderOpen, Image as ImageIcon, Maximize2, Music, Play, Search, Upload, X } from "lucide-react";
import { MEDIA_ASSETS } from "../data/tvApps";
import type { MediaCategory, MediaLibraryItem } from "../types/tvos";
import { ImranPageHeader } from "./ImranPageHeader";

interface MediaViewProps {
  onBack: () => void;
  onOpenLibrary: () => void;
}

const MEDIA_TABS: Array<{ id: MediaCategory; label: string }> = [
  { id: "semua", label: "Semua Media" },
  { id: "video", label: "Video" },
  { id: "muzik", label: "Muzik" },
  { id: "gambar", label: "Gambar" },
];

export function MediaView({ onBack, onOpenLibrary }: MediaViewProps) {
  const [category, setCategory] = useState<MediaCategory>("semua");
  const [query, setQuery] = useState("");
  const [localItems, setLocalItems] = useState<MediaLibraryItem[]>([]);
  const [selected, setSelected] = useState<MediaLibraryItem | null>(null);
  const [videoMeta, setVideoMeta] = useState<{ width: number; height: number } | null>(null);
  const [playbackRate, setPlaybackRate] = useState(1);
  const fileInputRef = useRef<HTMLInputElement>(null);
  const videoRef = useRef<HTMLVideoElement>(null);

  const resolutionBadge = (w: number, h: number) => {
    const longSide = Math.max(w, h);
    if (longSide >= 3800) return "4K UHD";
    if (longSide >= 2500) return "2K QHD";
    if (longSide >= 1900) return "Full HD";
    if (longSide >= 1200) return "HD";
    return "SD";
  };

  useEffect(() => {
    setVideoMeta(null);
    setPlaybackRate(1);
  }, [selected?.id]);

  useEffect(() => {
    if (!selected || selected.category !== "video") return;
    const onKeyDown = (e: KeyboardEvent) => {
      const v = videoRef.current;
      if (!v) return;
      if (e.key === "ArrowRight") {
        v.currentTime = Math.min(v.duration || Infinity, v.currentTime + 10);
      } else if (e.key === "ArrowLeft") {
        v.currentTime = Math.max(0, v.currentTime - 10);
      } else if (e.key.toLowerCase() === "f") {
        if (document.fullscreenElement) {
          void document.exitFullscreen();
        } else {
          void v.requestFullscreen?.();
        }
      }
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [selected]);

  const handleLoadLocalFiles = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files ?? []);
    if (files.length === 0) return;

    const added: MediaLibraryItem[] = files.map((file) => {
      const url = URL.createObjectURL(file);
      const mime = file.type;
      const cat: Exclude<MediaCategory, "semua"> = mime.startsWith("video/")
        ? "video"
        : mime.startsWith("audio/")
          ? "muzik"
          : "gambar";
      const sizeMb = (file.size / (1024 * 1024)).toFixed(2);
      return {
        id: `local-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
        title: file.name,
        subtitle: "Fail tempatan daripada peranti anda",
        category: cat,
        source: "Fail Peranti / USB",
        durationOrSize: `${sizeMb} MB`,
        resolutionOrFormat: mime || "Fail Media",
        image: cat === "gambar" ? url : undefined,
        localUrl: url,
        isUserLocal: true,
      };
    });

    setLocalItems((prev) => [...added, ...prev]);
    e.target.value = "";
  };

  const items = useMemo(() => {
    const q = query.trim().toLowerCase();
    return localItems.filter((item) => {
      if (category !== "semua" && item.category !== category) return false;
      if (!q) return true;
      return item.title.toLowerCase().includes(q) || item.resolutionOrFormat.toLowerCase().includes(q);
    });
  }, [localItems, category, query]);

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <ImranPageHeader
        sectionLabel="IMRAN MEDIA"
        subtitle="Pusat video, muzik dan gambar sebenar daripada storan tempatan / USB (tiada media palsu dipaparkan)."
        onBack={onBack}
        rightSlot={
          <button
            type="button"
            onClick={onOpenLibrary}
            className="tv-card px-3.5 py-2 rounded-xl tv-glass text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center gap-1.5 whitespace-nowrap"
          >
            <FolderOpen className="h-3.5 w-3.5 text-indigo-300" />
            VLC / Kodi
          </button>
        }
      />

      {/* Featured Media Banner */}
      <div className="relative overflow-hidden rounded-3xl tv-glass min-h-[196px] flex flex-col justify-end p-7 border border-white/15">
        <img
          src={MEDIA_ASSETS.mediaShowcase}
          alt="Showcase IMRAN MEDIA"
          referrerPolicy="no-referrer"
          className="absolute inset-0 h-full w-full object-cover opacity-70"
        />
        <div className="absolute inset-0 bg-gradient-to-r from-[#03060D]/95 via-[#070E1C]/75 to-transparent" />
        <div className="relative z-10 max-w-2xl flex flex-col gap-3">
          <div className="text-xs font-medium" style={{ color: "var(--tv-accent)" }}>
            Storan Tempatan & USB · 1920 × 1080
          </div>
          <h2 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            Mainkan fail media sebenar terus pada skrin 16:9
          </h2>
          <div className="flex flex-wrap gap-3">
            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              className="px-4 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer inline-flex items-center gap-2"
              style={{ background: "var(--tv-accent-gradient)" }}
            >
              <Upload className="h-4 w-4" />
              Pilih Fail Video / Muzik / Gambar
            </button>
            <input
              ref={fileInputRef}
              type="file"
              accept="video/*,audio/*,image/*"
              multiple
              className="hidden"
              onChange={handleLoadLocalFiles}
            />
          </div>
        </div>
      </div>

      {/* Search + Category Filter */}
      <div className="flex flex-col md:flex-row gap-4 md:items-center justify-between">
        <div className="relative flex-1 max-w-md">
          <Search className="h-4 w-4 text-slate-400 absolute left-4 top-1/2 -translate-y-1/2 pointer-events-none" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Cari fail media..."
            className="w-full pl-11 pr-4 py-2.5 rounded-xl bg-[#070E1C]/90 border border-white/10 text-xs text-white placeholder:text-slate-500 focus:outline-none focus:border-[var(--tv-accent)]"
          />
        </div>

        <div className="flex items-center gap-1 p-1 rounded-2xl tv-glass w-fit overflow-x-auto">
          {MEDIA_TABS.map((tab) => {
            const active = category === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setCategory(tab.id)}
                className="px-4 py-2 rounded-xl text-xs font-medium whitespace-nowrap cursor-pointer transition-colors"
                style={{
                  backgroundColor: active ? "var(--tv-accent-soft)" : "transparent",
                  color: active ? "var(--tv-accent)" : "rgba(226, 232, 240, 0.78)",
                }}
              >
                {tab.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Real Media Grid / Honest Empty State */}
      {items.length === 0 ? (
        <div className="rounded-3xl tv-glass border border-white/10 p-12 text-center space-y-3">
          <Film className="h-9 w-9 mx-auto text-slate-500" />
          <div className="text-base font-semibold text-white">
            Tiada fail media dimuatkan lagi
          </div>
          <p className="text-xs text-slate-400 max-w-lg mx-auto leading-relaxed">
            IMRAN MEDIA tidak memaparkan fail media palsu. Pilih fail video, muzik atau gambar daripada peranti anda untuk memainkan terus di sini. Dalam APK Android 9 (Tanix TX6), aplikasi mengimbas fail sebenar daripada storan dalaman dan USB melalui MediaStore.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
          {items.map((item) => {
            const CategoryIcon =
              item.category === "video" ? Film : item.category === "muzik" ? Music : ImageIcon;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setSelected(item)}
                className="tv-card group relative overflow-hidden rounded-2xl bg-[#070E1C] text-left cursor-pointer flex flex-col"
              >
                <div className="relative h-44 w-full overflow-hidden bg-[#050A16] flex items-center justify-center">
                  {item.image ? (
                    <img src={item.image} alt={item.title} className="h-full w-full object-cover" />
                  ) : (
                    <CategoryIcon className="h-12 w-12" style={{ color: "var(--tv-accent)" }} />
                  )}
                  <div className="absolute inset-0 bg-gradient-to-t from-[#070E1C] via-transparent to-transparent" />
                  <div className="absolute top-3 right-3 h-9 w-9 rounded-xl bg-black/55 backdrop-blur-md border border-white/15 flex items-center justify-center text-white">
                    <Play className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
                  </div>
                </div>
                <div className="p-5 flex-1 flex flex-col justify-between">
                  <div>
                    <div className="flex items-center gap-2 text-[11px] text-slate-400 mb-1">
                      <CategoryIcon className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} />
                      <span className="capitalize">{item.category}</span>
                      <span aria-hidden="true">·</span>
                      <span className="truncate font-mono">{item.resolutionOrFormat}</span>
                    </div>
                    <h3 className="text-base font-semibold text-white truncate">{item.title}</h3>
                  </div>
                  <div className="mt-3 pt-3 border-t border-white/[0.06] flex items-center justify-between text-[11px] text-slate-500">
                    <span>{item.source}</span>
                    <span className="font-mono">{item.durationOrSize}</span>
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      )}

      {/* Real HTML5 Media Player Modal */}
      {selected && (
        <div
          className="fixed inset-0 z-40 flex items-center justify-center bg-black/85 backdrop-blur-sm p-6"
          role="dialog"
          aria-modal="true"
          onClick={() => setSelected(null)}
        >
          <div
            className="w-full max-w-3xl rounded-3xl tv-glass border border-white/15 overflow-hidden shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between px-6 py-4 border-b border-white/10">
              <div className="min-w-0">
                <div className="flex items-center gap-2 min-w-0">
                  <div className="text-sm font-bold text-white truncate">{selected.title}</div>
                  {selected.category === "video" && videoMeta && (
                    <span
                      className="text-[11px] font-bold px-2 py-0.5 rounded-md bg-white/10 shrink-0"
                      style={{ color: "var(--tv-accent)" }}
                    >
                      {resolutionBadge(videoMeta.width, videoMeta.height)}
                    </span>
                  )}
                </div>
                <div className="text-[11px] text-slate-400">
                  {selected.durationOrSize} · {selected.resolutionOrFormat}
                  {selected.category === "video" && videoMeta
                    ? ` · ${videoMeta.width}×${videoMeta.height}`
                    : ""}
                </div>
              </div>
              <div className="flex items-center gap-2 shrink-0">
                {selected.category === "video" && (
                  <>
                    <select
                      aria-label="Kelajuan main balik video"
                      value={playbackRate}
                      onChange={(e) => {
                        const rate = Number(e.target.value);
                        setPlaybackRate(rate);
                        if (videoRef.current) videoRef.current.playbackRate = rate;
                      }}
                      className="h-9 rounded-xl bg-white/10 px-2.5 text-xs text-white focus:outline-none cursor-pointer"
                    >
                      <option value={0.75} className="bg-[#0C1017]">0.75×</option>
                      <option value={1} className="bg-[#0C1017]">1× Normal</option>
                      <option value={1.25} className="bg-[#0C1017]">1.25×</option>
                      <option value={1.5} className="bg-[#0C1017]">1.5×</option>
                      <option value={2} className="bg-[#0C1017]">2×</option>
                    </select>
                    <button
                      type="button"
                      onClick={() => void videoRef.current?.requestFullscreen?.()}
                      aria-label="Skrin penuh"
                      className="h-9 w-9 rounded-xl bg-white/10 text-white flex items-center justify-center cursor-pointer"
                    >
                      <Maximize2 className="h-4 w-4" />
                    </button>
                  </>
                )}
                <button
                  type="button"
                  onClick={() => setSelected(null)}
                  aria-label="Tutup pemain media"
                  className="h-9 w-9 rounded-xl bg-white/10 text-white flex items-center justify-center cursor-pointer"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>
            </div>
            <div className="p-6 bg-black/50 flex flex-col items-center justify-center gap-3">
              {selected.category === "video" && selected.localUrl && (
                <>
                  <video
                    ref={videoRef}
                    src={selected.localUrl}
                    controls
                    autoPlay
                    playsInline
                    preload="auto"
                    onLoadedMetadata={(e) => {
                      const el = e.currentTarget;
                      if (el.videoWidth > 0 && el.videoHeight > 0) {
                        setVideoMeta({ width: el.videoWidth, height: el.videoHeight });
                      }
                      el.playbackRate = playbackRate;
                    }}
                    className="w-full max-h-[62vh] rounded-xl bg-black"
                  />
                  <div className="text-[11px] text-slate-400">
                    Pintasan: ←/→ undur atau maju 10 saat · F skrin penuh · Sokong video 4K UHD &amp; Full HD dengan penyahkod perkakasan peranti.
                  </div>
                </>
              )}
              {selected.category === "muzik" && selected.localUrl && (
                <audio src={selected.localUrl} controls autoPlay className="w-full" />
              )}
              {selected.category === "gambar" && selected.localUrl && (
                <img src={selected.localUrl} alt={selected.title} className="max-h-[60vh] rounded-xl object-contain" />
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
