import { useMemo, useState } from "react";
import { ArrowLeft, Film, FolderOpen, Image as ImageIcon, Music, Play, X } from "lucide-react";
import { MEDIA_ASSETS, MEDIA_LIBRARY_ITEMS } from "../data/tvApps";
import type { MediaCategory, MediaLibraryItem } from "../types/tvos";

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
  const [selected, setSelected] = useState<MediaLibraryItem | null>(null);

  const items = useMemo(() => {
    if (category === "semua") return MEDIA_LIBRARY_ITEMS;
    return MEDIA_LIBRARY_ITEMS.filter((item) => item.category === category);
  }, [category]);

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            IMRAN Media
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Pusat video, muzik dan galeri tempatan untuk storan 55.26 GB dan pemacu USB Tanix TX6.
          </p>
        </div>
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onOpenLibrary}
            className="tv-card px-4 py-2.5 rounded-xl tv-glass text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 whitespace-nowrap"
          >
            <FolderOpen className="h-4 w-4 text-indigo-300" />
            Buka VLC / Kodi
          </button>
          <button
            type="button"
            onClick={onBack}
            className="tv-card px-4 py-2.5 rounded-xl tv-glass text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 whitespace-nowrap"
          >
            <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
            Kembali
          </button>
        </div>
      </div>

      {/* Featured Media Banner */}
      <div className="relative overflow-hidden rounded-3xl tv-glass min-h-[210px] flex flex-col justify-end p-7">
        <img
          src={MEDIA_ASSETS.mediaShowcase}
          alt="Showcase IMRAN MEDIA"
          referrerPolicy="no-referrer"
          className="absolute inset-0 h-full w-full object-cover"
        />
        <div className="absolute inset-0 bg-gradient-to-r from-[#03060D]/92 via-[#070E1C]/72 to-transparent" />
        <div className="relative z-10 max-w-xl">
          <div className="text-xs font-medium mb-1.5" style={{ color: "var(--tv-accent)" }}>
            Storan Tempatan & USB · 1920 × 1080
          </div>
          <h2 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            Nikmati kandungan keluarga terus pada skrin 16:9
          </h2>
          <p className="text-sm text-slate-300 mt-2">
            Dalam APK Android TV natif, item media boleh dimainkan terus melalui pemain pilihan anda seperti VLC for TV atau Kodi tanpa mengubah fail asal.
          </p>
        </div>
      </div>

      {/* Category Filter */}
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

      {/* Media Grid */}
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
              <div className="relative h-44 w-full overflow-hidden">
                {item.image && (
                  <img
                    src={item.image}
                    alt={item.title}
                    referrerPolicy="no-referrer"
                    className="h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
                  />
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
                    <span style={{ fontFamily: "var(--font-mono)" }}>{item.resolutionOrFormat}</span>
                  </div>
                  <h3 className="text-lg font-semibold text-white">{item.title}</h3>
                  <p className="text-xs text-slate-400 mt-1 leading-relaxed">{item.subtitle}</p>
                </div>
                <div className="mt-4 pt-3 border-t border-white/[0.06] flex items-center justify-between text-[11px] text-slate-500 tabular-nums">
                  <span>{item.source}</span>
                  <span style={{ fontFamily: "var(--font-mono)" }}>{item.durationOrSize}</span>
                </div>
              </div>
            </button>
          );
        })}
      </div>

      {/* Preview Dialog */}
      {selected && (
        <div
          className="fixed inset-0 z-40 flex items-center justify-center bg-black/75 backdrop-blur-sm p-6"
          role="dialog"
          aria-modal="true"
          onClick={() => setSelected(null)}
        >
          <div
            className="w-full max-w-lg rounded-3xl tv-glass border border-white/15 overflow-hidden shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            {selected.image && (
              <div className="relative h-52 w-full">
                <img src={selected.image} alt={selected.title} className="h-full w-full object-cover" />
                <div className="absolute inset-0 bg-gradient-to-t from-[#091020] via-transparent to-transparent" />
                <button
                  type="button"
                  onClick={() => setSelected(null)}
                  aria-label="Tutup pratonton media"
                  className="absolute top-4 right-4 h-9 w-9 rounded-xl bg-black/60 text-white flex items-center justify-center cursor-pointer"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>
            )}
            <div className="p-6">
              <div className="text-xs text-slate-400 mb-1">
                {selected.source} · {selected.resolutionOrFormat}
              </div>
              <h3 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                {selected.title}
              </h3>
              <p className="text-sm text-slate-300 mt-2 leading-relaxed">{selected.subtitle}</p>
              <p className="mt-4 text-xs text-slate-400 bg-black/35 rounded-xl p-3 border border-white/[0.08]">
                Ini ialah pratonton katalog tempatan IMRAN MEDIA. Pada peranti Tanix TX6 sebenar, pilih aplikasi pemain (seperti VLC atau Kodi) untuk membuka fail dari storan USB atau folder media.
              </p>
              <div className="mt-5 flex justify-end gap-3">
                <button
                  type="button"
                  onClick={() => {
                    setSelected(null);
                    onOpenLibrary();
                  }}
                  className="px-4 py-2.5 rounded-xl bg-white/[0.08] text-xs font-medium text-white cursor-pointer"
                >
                  Pilih Pemain Media
                </button>
                <button
                  type="button"
                  onClick={() => setSelected(null)}
                  className="px-5 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] cursor-pointer"
                  style={{ background: "var(--tv-accent-gradient)" }}
                >
                  Tutup
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
