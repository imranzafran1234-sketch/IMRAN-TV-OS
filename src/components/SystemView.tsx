import { useState } from "react";
import { ArrowLeft, Code2, Cpu, Download, HardDrive, Loader2, ShieldCheck } from "lucide-react";
import { TANIX_TX6_SPECS } from "../data/tvApps";
import type { ScreenId } from "../types/tvos";
import { getBundledAndroidProject } from "../utils/androidProjectBundle";
import { downloadAndroidProjectZip } from "../utils/zipDownload";

interface SystemViewProps {
  installedCount: number;
  onNavigate: (screen: ScreenId) => void;
  onBack: () => void;
}

export function SystemView({ installedCount, onNavigate, onBack }: SystemViewProps) {
  const [downloading, setDownloading] = useState(false);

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
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-7">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            IMRAN System
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Ringkasan perkakasan sasaran Tanix TX6, keselamatan sistem Android 9 dan akses projek Android Studio.
          </p>
        </div>
        <button
          type="button"
          onClick={onBack}
          className="tv-card px-4 py-2.5 rounded-xl tv-glass text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 whitespace-nowrap"
        >
          <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
          Kembali
        </button>
      </div>

      {/* Top Spec Highlights */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <div className="rounded-2xl tv-glass p-6">
          <Cpu className="h-5 w-5 mb-4" style={{ color: "var(--tv-accent)" }} />
          <div className="text-xs text-slate-400">Pemproses & GPU</div>
          <div className="text-lg font-bold text-white mt-1" style={{ fontFamily: "var(--font-display)" }}>
            Allwinner H6
          </div>
          <div className="text-xs text-slate-400 mt-0.5">4× Cortex-A53 · Mali-T720 MP2</div>
        </div>

        <div className="rounded-2xl tv-glass p-6">
          <HardDrive className="h-5 w-5 mb-4 text-indigo-300" />
          <div className="text-xs text-slate-400">Memori & Storan</div>
          <div className="text-lg font-bold text-white mt-1 tabular-nums" style={{ fontFamily: "var(--font-mono)" }}>
            4 GB · 55.26 GB
          </div>
          <div className="text-xs text-slate-400 mt-0.5">Sasaran 1920 × 1080 Landskap</div>
        </div>

        <div className="rounded-2xl tv-glass p-6">
          <ShieldCheck className="h-5 w-5 mb-4 text-emerald-300" />
          <div className="text-xs text-slate-400">Keselamatan Peranti</div>
          <div className="text-lg font-bold text-white mt-1" style={{ fontFamily: "var(--font-display)" }}>
            Tanpa Akses Root
          </div>
          <div className="text-xs text-slate-400 mt-0.5">Android 9 asal kekal terpelihara</div>
        </div>

        <div className="rounded-2xl tv-glass p-6">
          <Code2 className="h-5 w-5 mb-4 text-sky-300" />
          <div className="text-xs text-slate-400">Aplikasi Dikesan</div>
          <div className="text-lg font-bold text-white mt-1 tabular-nums" style={{ fontFamily: "var(--font-mono)" }}>
            {installedCount} Aplikasi
          </div>
          <div className="text-xs text-slate-400 mt-0.5">Tiada kuki · Tiada log masuk</div>
        </div>
      </div>

      {/* Full Spec Table + Android Studio Project Actions */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
        <section className="lg:col-span-7 rounded-3xl tv-glass p-6">
          <h2 className="text-lg font-semibold text-white mb-4" style={{ fontFamily: "var(--font-display)" }}>
            Spesifikasi Sasaran Tanix TX6
          </h2>
          <dl className="divide-y divide-white/[0.06]">
            {TANIX_TX6_SPECS.map((item) => (
              <div key={item.label} className="py-3 flex items-center justify-between gap-4 text-sm">
                <dt className="text-slate-400">{item.label}</dt>
                <dd className="text-white font-medium text-right tabular-nums" style={{ fontFamily: "var(--font-mono)" }}>
                  {item.value}
                </dd>
              </div>
            ))}
          </dl>
        </section>

        <section className="lg:col-span-5 space-y-5">
          <div className="rounded-3xl tv-glass p-6 space-y-4">
            <h2 className="text-lg font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
              Fail APK & Projek Android Studio (Kotlin + Compose)
            </h2>
            <p className="text-sm text-slate-400 leading-relaxed">
              Persekitaran pratonton web ini tidak mempunyai Android SDK untuk menyusun fail <span className="text-slate-200">.apk</span> secara langsung. Oleh itu, aliran kerja automatik <span className="text-slate-200">GitHub Actions</span> (<span className="text-slate-200" style={{ fontFamily: "var(--font-mono)" }}>build-android-apk.yml</span>) telah ditambah supaya setiap kali anda menyegerakkan ke GitHub, fail <span className="text-slate-200">IMRAN-HOME-V1-TanixTX6.apk</span> dibina secara automatik (tiada semakan kuki, tiada WebView, tiada log masuk).
            </p>
            <div className="flex flex-wrap gap-3">
              <button
                type="button"
                onClick={() => onNavigate("apk")}
                className="px-4 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] inline-flex items-center gap-2 cursor-pointer"
                style={{ background: "var(--tv-accent-gradient)" }}
              >
                <Download className="h-4 w-4" />
                Bahagian Muat Turun APK
              </button>
              <button
                type="button"
                onClick={() => onNavigate("source")}
                className="tv-card px-4 py-2.5 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-white cursor-pointer inline-flex items-center gap-2"
              >
                <Code2 className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
                Lihat Kod Sumber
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

          <div className="rounded-3xl tv-glass p-6">
            <h3 className="text-sm font-semibold text-white mb-2">Integriti Sistem Android Asal</h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              IMRAN HOME berjalan sebagai aplikasi pelancar standard di atas Android 9. Ia tidak mengubah partition sistem, kernel, bootloader, atau animasi boot firmware peranti.
            </p>
          </div>
        </section>
      </div>
    </div>
  );
}
