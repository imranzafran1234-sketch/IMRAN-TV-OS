import { ArrowLeft } from "lucide-react";

interface ImranPageHeaderProps {
  sectionLabel: string;
  subtitle?: string;
  onBack: () => void;
  rightSlot?: React.ReactNode;
}

/**
 * Header rasmi halaman baharu IMRAN SMART TV V2:
 * Teks IMRAN SMART TV di bahagian atas tengah dengan saiz sederhana & cahaya biru neon lembut.
 */
export function ImranPageHeader({ sectionLabel, subtitle, onBack, rightSlot }: ImranPageHeaderProps) {
  return (
    <div className="w-full flex flex-col gap-3">
      <div className="grid grid-cols-[auto_1fr_auto] items-center gap-4">
        <button
          type="button"
          onClick={onBack}
          className="tv-card px-4 py-2 rounded-xl tv-glass text-xs md:text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 whitespace-nowrap"
        >
          <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
          <span>Kembali</span>
        </button>

        <div className="text-center min-w-0">
          <div
            className="imran-smart-title text-base sm:text-lg md:text-xl font-bold tracking-[0.22em] text-white whitespace-nowrap"
            style={{ fontFamily: "var(--font-display)" }}
          >
            IMRAN <span style={{ color: "var(--tv-accent)" }}>SMART TV</span>
          </div>
          <div className="text-[11px] uppercase tracking-[0.18em] text-slate-400 mt-0.5 truncate">
            {sectionLabel}
          </div>
        </div>

        <div className="flex items-center justify-end gap-2 min-w-[84px]">
          {rightSlot ?? <div className="w-2" aria-hidden="true" />}
        </div>
      </div>

      {subtitle && (
        <p className="text-center text-xs md:text-sm text-slate-400 max-w-3xl mx-auto">
          {subtitle}
        </p>
      )}
    </div>
  );
}
