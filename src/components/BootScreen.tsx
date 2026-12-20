import { useCallback, useEffect, useRef, useState } from "react";
import { ImranLogo } from "./ImranLogo";

interface BootScreenProps {
  onComplete: () => void;
}

const PARTICLES = [
  { left: "24%", top: "62%", size: 4, color: "#38bdf8", delay: "300ms", dur: "3200ms", drift: "16px" },
  { left: "32%", top: "40%", size: 3, color: "#a855f7", delay: "600ms", dur: "2900ms", drift: "-18px" },
  { left: "40%", top: "70%", size: 5, color: "#22d3ee", delay: "150ms", dur: "3500ms", drift: "12px" },
  { left: "47%", top: "30%", size: 3, color: "#818cf8", delay: "850ms", dur: "3100ms", drift: "-14px" },
  { left: "56%", top: "68%", size: 4, color: "#c084fc", delay: "400ms", dur: "3400ms", drift: "22px" },
  { left: "64%", top: "38%", size: 5, color: "#38bdf8", delay: "200ms", dur: "3000ms", drift: "-20px" },
  { left: "72%", top: "60%", size: 3, color: "#22d3ee", delay: "750ms", dur: "3300ms", drift: "15px" },
  { left: "77%", top: "44%", size: 4, color: "#a855f7", delay: "520ms", dur: "2800ms", drift: "-12px" },
  { left: "28%", top: "50%", size: 2.5, color: "#93c5fd", delay: "980ms", dur: "3600ms", drift: "20px" },
  { left: "69%", top: "52%", size: 2.5, color: "#c084fc", delay: "1050ms", dur: "3400ms", drift: "-24px" },
  { left: "44%", top: "24%", size: 3.5, color: "#38bdf8", delay: "460ms", dur: "3200ms", drift: "10px" },
  { left: "58%", top: "26%", size: 3.5, color: "#a855f7", delay: "680ms", dur: "3100ms", drift: "-16px" },
];

/**
 * IMRAN SMART TV — Cinematic Startup Animation (~4.1s)
 * Hanya dimainkan apabila aplikasi dilancarkan; menyokong remote TV & butang Skip Animation.
 */
export function BootScreen({ onComplete }: BootScreenProps) {
  const [exiting, setExiting] = useState(false);
  const doneRef = useRef(false);

  const finish = useCallback(() => {
    if (doneRef.current) return;
    doneRef.current = true;
    setExiting(true);
    window.setTimeout(() => {
      onComplete();
    }, 460);
  }, [onComplete]);

  useEffect(() => {
    const timer = window.setTimeout(() => finish(), 3800);

    const handleKey = (e: KeyboardEvent) => {
      if (e.key === "Enter" || e.key === "Escape" || e.key === " ") {
        e.preventDefault();
        window.clearTimeout(timer);
        finish();
      }
    };

    window.addEventListener("keydown", handleKey);
    return () => {
      window.clearTimeout(timer);
      window.removeEventListener("keydown", handleKey);
    };
  }, [finish]);

  return (
    <div
      className={`fixed inset-0 z-50 flex flex-col items-center justify-center bg-[#020308] overflow-hidden select-none ${
        exiting ? "cinema-exit" : ""
      }`}
      role="dialog"
      aria-label="Animasi pembukaan IMRAN SMART TV"
    >
      {/* Ambient pulsing neon blue & purple glow */}
      <div
        className="cinema-glow-pulse pointer-events-none absolute h-[520px] w-[760px] rounded-full blur-3xl"
        style={{
          background:
            "radial-gradient(ellipse at center, rgba(56,189,248,0.28) 0%, rgba(168,85,247,0.22) 45%, transparent 74%)",
        }}
      />

      {/* Lightweight futuristic floating light particles */}
      <div className="pointer-events-none absolute inset-0" aria-hidden="true">
        {PARTICLES.map((p, i) => (
          <span
            key={i}
            className="cinema-particle absolute rounded-full"
            style={
              {
                left: p.left,
                top: p.top,
                width: `${p.size}px`,
                height: `${p.size}px`,
                backgroundColor: p.color,
                boxShadow: `0 0 12px ${p.color}`,
                "--p-delay": p.delay,
                "--p-dur": p.dur,
                "--px-drift": p.drift,
              } as React.CSSProperties
            }
          />
        ))}
      </div>

      {/* Horizontal neon blue & purple light lines expanding from center */}
      <div className="pointer-events-none relative w-full max-w-4xl flex items-center justify-center mb-10 px-8">
        <div
          className="cinema-line-left h-[2px] flex-1 rounded-full"
          style={{ background: "linear-gradient(90deg, transparent 0%, #38bdf8 65%, #22d3ee 100%)" }}
        />
        <div className="mx-6 relative flex items-center justify-center">
          <div
            className="cinema-glow-pulse absolute h-32 w-32 rounded-3xl"
            style={{
              background: "radial-gradient(circle, rgba(56,189,248,0.35), rgba(168,85,247,0.2) 55%, transparent 75%)",
            }}
          />
          <div className="cinema-logo-zoom relative">
            <ImranLogo size={92} />
          </div>
        </div>
        <div
          className="cinema-line-right h-[2px] flex-1 rounded-full"
          style={{ background: "linear-gradient(90deg, #a855f7 0%, #818cf8 40%, transparent 100%)" }}
        />
      </div>

      {/* Center IMRAN SMART TV Title + Powered by IMRAN AI */}
      <div className="relative z-10 text-center px-6">
        <h1
          className="cinema-logo-zoom imran-smart-title text-4xl sm:text-5xl md:text-6xl font-bold tracking-[0.2em] text-white"
          style={{ fontFamily: "var(--font-display)" }}
        >
          IMRAN <span style={{ color: "#38bdf8" }}>SMART TV</span>
        </h1>

        <p
          className="cinema-powered-fade mt-4 text-xs sm:text-sm font-semibold uppercase text-cyan-200/90"
          style={{ fontFamily: "var(--font-display)" }}
        >
          POWERED BY IMRAN AI
        </p>

        <div className="mt-8 h-[2px] w-64 sm:w-80 mx-auto overflow-hidden rounded-full bg-white/10">
          <div
            className="boot-progress h-full w-full rounded-full"
            style={{ background: "linear-gradient(90deg, #38bdf8, #22d3ee, #a855f7)" }}
          />
        </div>
      </div>

      {/* Skip Animation button (TV remote OK / Back / Click) */}
      <button
        type="button"
        onClick={finish}
        autoFocus
        className="absolute bottom-9 right-9 z-20 px-5 py-2.5 rounded-xl text-xs font-medium text-slate-200 bg-white/[0.08] border border-white/20 hover:border-[#38bdf8] hover:text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-[#38bdf8] transition-colors cursor-pointer"
      >
        Skip Animation
      </button>

      <p className="absolute bottom-10 left-9 z-10 text-[11px] text-slate-500 hidden sm:block">
        Animasi pembukaan aplikasi sahaja — tidak mengubah boot firmware Android 9.
      </p>
    </div>
  );
}
