import { useEffect } from "react";
import { ImranLogo } from "./ImranLogo";

interface BootScreenProps {
  onComplete: () => void;
}

export function BootScreen({ onComplete }: BootScreenProps) {
  useEffect(() => {
    const timer = window.setTimeout(() => {
      onComplete();
    }, 2600);

    const handleKey = (e: KeyboardEvent) => {
      if (e.key === "Enter" || e.key === "Escape" || e.key === " ") {
        window.clearTimeout(timer);
        onComplete();
      }
    };

    window.addEventListener("keydown", handleKey);
    return () => {
      window.clearTimeout(timer);
      window.removeEventListener("keydown", handleKey);
    };
  }, [onComplete]);

  return (
    <div
      className="fixed inset-0 z-50 flex flex-col items-center justify-center bg-[#05070A] select-none"
      role="dialog"
      aria-label="Animasi permulaan IMRAN TV OS"
    >
      <div
        className="pointer-events-none absolute inset-0 opacity-45"
        style={{
          background:
            "radial-gradient(ellipse 55% 45% at 50% 48%, var(--tv-accent-soft), transparent 72%)",
        }}
      />

      <div className="relative flex flex-col items-center text-center px-6">
        <div className="relative flex items-center justify-center mb-8">
          <div
            className="boot-pulse-ring absolute h-28 w-28 rounded-3xl border"
            style={{ borderColor: "var(--tv-accent-ring)" }}
          />
          <div className="boot-fade-up relative">
            <ImranLogo size={84} />
          </div>
        </div>

        <h1
          className="boot-fade-up text-4xl sm:text-5xl md:text-6xl font-bold tracking-[0.18em] text-white"
          style={{ fontFamily: "var(--font-display)", animationDelay: "120ms" }}
        >
          IMRAN TV OS
        </h1>

        <p
          className="boot-fade-up mt-3 text-sm sm:text-base text-slate-400"
          style={{ animationDelay: "260ms" }}
        >
          IMRAN HOME V1 · Tanix TX6 Android 9
        </p>

        <div className="mt-10 h-[2px] w-56 sm:w-72 overflow-hidden rounded-full bg-white/10">
          <div
            className="boot-progress h-full w-full rounded-full"
            style={{ backgroundColor: "var(--tv-accent)" }}
          />
        </div>

        <p className="mt-6 text-xs text-slate-500 max-w-md">
          Animasi permulaan dalam aplikasi sahaja — tidak menggantikan boot firmware sistem Android.
        </p>

        <button
          type="button"
          onClick={onComplete}
          className="mt-6 px-5 py-2 rounded-lg text-xs font-medium text-slate-300 border border-white/15 hover:border-white/35 hover:text-white transition-colors cursor-pointer"
        >
          Langkau
        </button>
      </div>
    </div>
  );
}
