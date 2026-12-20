import { useState } from "react";
import { ChevronDown, ChevronLeft, ChevronRight, ChevronUp, CornerDownLeft, Gamepad2, X } from "lucide-react";

interface RemotePadProps {
  onKey: (key: "ArrowUp" | "ArrowDown" | "ArrowLeft" | "ArrowRight" | "Enter" | "Escape") => void;
}

export function RemotePad({ onKey }: RemotePadProps) {
  const [open, setOpen] = useState(false);

  if (!open) {
    return (
      <button
        type="button"
        onClick={() => setOpen(true)}
        className="fixed bottom-5 right-5 z-40 px-3.5 py-2 rounded-xl bg-[#0C1017]/90 border border-white/15 text-xs font-medium text-slate-200 hover:border-[var(--tv-accent)] transition-colors cursor-pointer inline-flex items-center gap-2 backdrop-blur-md"
      >
        <Gamepad2 className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
        Alat Kawalan Jauh
      </button>
    );
  }

  return (
    <div
      className="fixed bottom-5 right-5 z-40 w-[204px] rounded-2xl bg-[#0C1017]/95 border border-white/15 p-4 backdrop-blur-md shadow-2xl"
      aria-label="Alat kawalan jauh maya"
    >
      <div className="flex items-center justify-between mb-3">
        <span className="text-xs font-semibold text-white">D-Pad Maya</span>
        <button
          type="button"
          onClick={() => setOpen(false)}
          aria-label="Tutup alat kawalan jauh"
          className="text-slate-400 hover:text-white cursor-pointer"
        >
          <X className="h-4 w-4" />
        </button>
      </div>

      <div className="grid grid-cols-3 gap-1.5 place-items-center">
        <div />
        <button
          type="button"
          onClick={() => onKey("ArrowUp")}
          aria-label="Atas"
          className="h-11 w-11 rounded-xl bg-white/[0.06] hover:bg-white/[0.14] text-white flex items-center justify-center cursor-pointer"
        >
          <ChevronUp className="h-5 w-5" />
        </button>
        <div />

        <button
          type="button"
          onClick={() => onKey("ArrowLeft")}
          aria-label="Kiri"
          className="h-11 w-11 rounded-xl bg-white/[0.06] hover:bg-white/[0.14] text-white flex items-center justify-center cursor-pointer"
        >
          <ChevronLeft className="h-5 w-5" />
        </button>
        <button
          type="button"
          onClick={() => onKey("Enter")}
          aria-label="OK"
          className="h-11 w-11 rounded-xl text-[#05070A] font-bold text-xs flex items-center justify-center cursor-pointer"
          style={{ backgroundColor: "var(--tv-accent)" }}
        >
          OK
        </button>
        <button
          type="button"
          onClick={() => onKey("ArrowRight")}
          aria-label="Kanan"
          className="h-11 w-11 rounded-xl bg-white/[0.06] hover:bg-white/[0.14] text-white flex items-center justify-center cursor-pointer"
        >
          <ChevronRight className="h-5 w-5" />
        </button>

        <div />
        <button
          type="button"
          onClick={() => onKey("ArrowDown")}
          aria-label="Bawah"
          className="h-11 w-11 rounded-xl bg-white/[0.06] hover:bg-white/[0.14] text-white flex items-center justify-center cursor-pointer"
        >
          <ChevronDown className="h-5 w-5" />
        </button>
        <div />
      </div>

      <button
        type="button"
        onClick={() => onKey("Escape")}
        className="mt-3 w-full py-2 rounded-xl bg-white/[0.06] hover:bg-white/[0.14] text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center justify-center gap-1.5"
      >
        <CornerDownLeft className="h-3.5 w-3.5" />
        Back (Esc)
      </button>
      <p className="mt-2 text-[10px] text-center text-slate-500">
        Guna kekunci anak panah, Enter & Esc
      </p>
    </div>
  );
}
