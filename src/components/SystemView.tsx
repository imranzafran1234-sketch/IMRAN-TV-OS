import { useEffect, useState } from "react";
import { Battery, Code2, Cpu, Download, HardDrive, Loader2, Monitor, ShieldCheck, Thermometer } from "lucide-react";
import { TANIX_TX6_SPECS } from "../data/tvApps";
import type { ScreenId } from "../types/tvos";
import { getBundledAndroidProject } from "../utils/androidProjectBundle";
import { downloadAndroidProjectZip } from "../utils/zipDownload";
import { ImranPageHeader } from "./ImranPageHeader";

interface SystemViewProps {
  installedCount: number;
  onNavigate: (screen: ScreenId) => void;
  onBack: () => void;
}

interface BatteryInfo {
  level: number;
  charging: boolean;
}

export function SystemView({ installedCount, onNavigate, onBack }: SystemViewProps) {
  const [downloading, setDownloading] = useState(false);
  const [battery, setBattery] = useState<BatteryInfo | null>(null);
  const [screenRes, setScreenRes] = useState(() => `${window.screen.width} × ${window.screen.height}`);

  useEffect(() => {
    const onResize = () => setScreenRes(`${window.screen.width} × ${window.screen.height}`);
    window.addEventListener("resize", onResize);

    const nav = navigator as Navigator & {
      getBattery?: () => Promise<{ level: number; charging: boolean }>;
    };
    if (nav.getBattery) {
      nav
        .getBattery()
        .then((b) => setBattery({ level: Math.round(b.level * 100), charging: b.charging }))
        .catch(() => setBattery(null));
    }
    return () => window.removeEventListener("resize", onResize);
  }, []);

  const navWithMem = navigator as Navigator & { deviceMemory?: number };
  const cpuCores = navigator.hardwareConcurrency || null;
  const approxRamGb = navWithMem.deviceMemory ?? null;

  async function handleDownloadZip() {
    if (downloading) return;
    setDownloading(true);
    try {
      const data = getBundledAndroidProject();
      await downloadAndroidProjectZip(data.files);
    } catch {
      onNavigate("source");
    } finally {
      setDownloading(false);
    }
  }

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <ImranPageHeader
        sectionLabel="IMRAN SYSTEM MONITOR"
        subtitle="Bacaan perkakasan sebenar pelayar/peranti serta spesifikasi sasaran Tanix TX6 (Android 9, API 28)."
        onBack={onBack}
      />

      {/* Real Device Metric Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <div className="rounded-2xl tv-glass p-6 space-y-2">
          <Cpu className="h-5 w-5" style={{ color: "var(--tv-accent)" }} />
          <div className="text-xs text-slate-400">Teras CPU (Dikesan)</div>
          <div className="text-xl font-bold text-white font-mono">
            {cpuCores ? `${cpuCores} Teras` : "Tidak tersedia"}
          </div>
          <div className="text-[11px] text-slate-400">Sasaran: Allwinner H6 (4× A53)</div>
        </div>

        <div className="rounded-2xl tv-glass p-6 space-y-2">
          <HardDrive className="h-5 w-5 text-indigo-300" />
          <div className="text-xs text-slate-400">Memori Peranti (Dikesan)</div>
          <div className="text-xl font-bold text-white font-mono">
            {approxRamGb ? `${approxRamGb} GB` : "Tidak tersedia"}
          </div>
          <div className="text-[11px] text-slate-400">APK natif membaca ActivityManager RAM</div>
        </div>

        <div className="rounded-2xl tv-glass p-6 space-y-2">
          <Monitor className="h-5 w-5 text-sky-300" />
          <div className="text-xs text-slate-400">Resolusi Skrin Semasa</div>
          <div className="text-xl font-bold text-white font-mono">{screenRes}</div>
          <div className="text-[11px] text-slate-400">Sasaran TV: 1920 × 1080</div>
        </div>

        <div className="rounded-2xl tv-glass p-6 space-y-2">
          <Battery className="h-5 w-5 text-emerald-300" />
          <div className="text-xs text-slate-400">Status Bateri</div>
          <div className="text-xl font-bold text-white font-mono">
            {battery ? `${battery.level}% ${battery.charging ? "(Cas)" : ""}` : "Tiada / Kuasa AC"}
          </div>
          <div className="text-[11px] text-slate-400">Kotak TV guna bekalan AC terus</div>
        </div>
      </div>

      {/* Thermal & Storage Honest Panel */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        <section className="lg:col-span-7 rounded-3xl tv-glass p-6 space-y-4">
          <h2 className="text-lg font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
            Spesifikasi Sasaran Tanix TX6
          </h2>
          <dl className="divide-y divide-white/[0.06]">
            {TANIX_TX6_SPECS.map((item) => (
              <div key={item.label} className="py-2.5 flex items-center justify-between gap-4 text-sm">
                <dt className="text-slate-400">{item.label}</dt>
                <dd className="text-white font-medium text-right font-mono">{item.value}</dd>
              </div>
            ))}
          </dl>
        </section>

        <section className="lg:col-span-5 space-y-5">
          <div className="rounded-3xl tv-glass p-6 space-y-3">
            <div className="flex items-center gap-2 text-sm font-semibold text-white">
              <Thermometer className="h-4 w-4 text-cyan-300" />
              <span>Sensor Suhu & Storan Dalaman</span>
            </div>
            <p className="text-xs text-slate-400 leading-relaxed">
              Pelayar web tidak memberi akses kepada sensor suhu CPU atau baki storan sebenar sistem. Dalam **APK Android 9 natif**, `IMRAN SYSTEM MONITOR` membaca data sebenar terus daripada `ActivityManager.MemoryInfo`, `StatFs`, `/proc/cpuinfo`, dan `/sys/class/thermal/thermal_zone0/temp` (jika tersedia).
            </p>
            <div className="rounded-xl bg-black/40 border border-white/10 p-3 flex items-center justify-between text-xs">
              <span className="text-slate-400">Aplikasi Dikesan</span>
              <span className="text-white font-mono">{installedCount} Aplikasi</span>
            </div>
            <div className="rounded-xl bg-black/40 border border-white/10 p-3 flex items-center justify-between text-xs">
              <span className="text-slate-400">Akses Root</span>
              <span className="text-emerald-300 inline-flex items-center gap-1">
                <ShieldCheck className="h-3.5 w-3.5" /> Tidak diperlukan
              </span>
            </div>
          </div>

          <div className="rounded-3xl tv-glass p-6 space-y-4">
            <h2 className="text-base font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
              Projek Android Studio & APK V2
            </h2>
            <div className="flex flex-wrap gap-3">
              <button
                type="button"
                onClick={() => onNavigate("apk")}
                className="px-4 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] inline-flex items-center gap-2 cursor-pointer"
                style={{ background: "var(--tv-accent-gradient)" }}
              >
                <Download className="h-4 w-4" />
                Muat Turun APK
              </button>
              <button
                type="button"
                onClick={() => onNavigate("source")}
                className="tv-card px-4 py-2.5 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-white cursor-pointer inline-flex items-center gap-2"
              >
                <Code2 className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
                Lihat Kod Kotlin
              </button>
              <button
                type="button"
                disabled={downloading}
                onClick={() => void handleDownloadZip()}
                className="tv-card px-4 py-2.5 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-slate-200 inline-flex items-center gap-2 cursor-pointer disabled:opacity-50"
              >
                {downloading ? <Loader2 className="h-4 w-4 animate-spin" /> : <Download className="h-4 w-4" />}
                {downloading ? "Menjana ZIP..." : "Muat Turun ZIP"}
              </button>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}
