import { useMemo, useState } from "react";
import {
  ArrowLeft,
  Check,
  Code2,
  Copy,
  Download,
  ExternalLink,
  FolderArchive,
  GitBranch,
  Loader2,
  ShieldCheck,
  Terminal,
  Tv,
} from "lucide-react";
import { getBundledAndroidProject } from "../utils/androidProjectBundle";
import { downloadAndroidProjectZip } from "../utils/zipDownload";
import type { ScreenId } from "../types/tvos";

interface DownloadApkViewProps {
  onNavigate: (screen: ScreenId) => void;
  onBack: () => void;
}

const REPO_STORAGE_KEY = "imran_tvos_github_repo_v1";
const ADB_CMD = "adb install -r IMRAN-HOME-V1-TanixTX6.apk";

function sanitizeRepoSlug(raw: string): string {
  return raw
    .trim()
    .replace(/^https?:\/\/github\.com\//i, "")
    .replace(/\.git$/i, "")
    .replace(/^\/+|\/+$/g, "");
}

export function DownloadApkView({ onNavigate, onBack }: DownloadApkViewProps) {
  const project = useMemo(() => getBundledAndroidProject(), []);
  const workflowFile = useMemo(
    () => project.files.find((f) => f.path.endsWith("build-android-apk.yml")),
    [project.files],
  );

  const [repoInput, setRepoInput] = useState<string>(() => {
    try {
      return window.localStorage.getItem(REPO_STORAGE_KEY) ?? "";
    } catch {
      return "";
    }
  });
  const [downloadingZip, setDownloadingZip] = useState(false);
  const [copiedAdb, setCopiedAdb] = useState(false);
  const [copiedWorkflow, setCopiedWorkflow] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const repoSlug = sanitizeRepoSlug(repoInput);
  const isValidRepo = /^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/.test(repoSlug);
  const githubActionsUrl = isValidRepo
    ? `https://github.com/${repoSlug}/actions/workflows/build-android-apk.yml`
    : "";
  const githubReleasesUrl = isValidRepo ? `https://github.com/${repoSlug}/releases` : "";

  function updateRepo(value: string) {
    setRepoInput(value);
    try {
      window.localStorage.setItem(REPO_STORAGE_KEY, value);
    } catch {
      // Ignore storage errors
    }
  }

  async function handleDownloadZip() {
    if (downloadingZip) return;
    setDownloadingZip(true);
    setError(null);
    try {
      await downloadAndroidProjectZip(project.files, "ImranTVOS-AndroidStudio-V1.zip");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Gagal menjana fail ZIP.");
    } finally {
      setDownloadingZip(false);
    }
  }

  function handleCopyAdb() {
    void navigator.clipboard.writeText(ADB_CMD).then(() => {
      setCopiedAdb(true);
      window.setTimeout(() => setCopiedAdb(false), 1800);
    });
  }

  function handleCopyWorkflow() {
    if (!workflowFile) return;
    void navigator.clipboard.writeText(workflowFile.content).then(() => {
      setCopiedWorkflow(true);
      window.setTimeout(() => setCopiedWorkflow(false), 1800);
    });
  }

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-7">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            Muat Turun APK — IMRAN HOME
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Sasaran: Tanix TX6 · Android 9 (API 28) · Skrin Penuh 1920 × 1080 · Tiada Semakan Kuki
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

      {/* Clear honest status banner */}
      <div className="rounded-3xl tv-glass p-6 flex flex-col lg:flex-row lg:items-center justify-between gap-5">
        <div className="flex items-start gap-4 max-w-3xl">
          <div
            className="h-12 w-12 rounded-2xl flex items-center justify-center shrink-0"
            style={{ backgroundColor: "var(--tv-accent-soft)", color: "var(--tv-accent)" }}
          >
            <Tv className="h-6 w-6" />
          </div>
          <div>
            <h2 className="text-lg font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
              IMRAN-HOME-V1-TanixTX6.apk
            </h2>
            <p className="text-sm text-slate-300 mt-1 leading-relaxed">
              Pelayar web ini tidak mempunyai Android SDK untuk menyusun fail binari <span className="text-white">.apk</span> secara terus. Gunakan <span className="text-white">GitHub Actions</span> di bawah untuk membina APK sebenar secara automatik tanpa pasang Android Studio, atau muat turun <span className="text-white">ZIP projek</span> ({project.fileCount} fail) untuk bina sendiri di komputer.
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3 shrink-0">
          <button
            type="button"
            disabled={downloadingZip}
            onClick={() => void handleDownloadZip()}
            className="px-5 py-3 rounded-xl text-sm font-semibold text-[#03060D] inline-flex items-center gap-2 whitespace-nowrap cursor-pointer disabled:opacity-50"
            style={{ background: "var(--tv-accent-gradient)" }}
          >
            {downloadingZip ? <Loader2 className="h-4 w-4 animate-spin" /> : <Download className="h-4 w-4" />}
            {downloadingZip ? "Menjana ZIP..." : "Muat Turun ZIP Projek"}
          </button>
          <button
            type="button"
            onClick={() => onNavigate("source")}
            className="tv-card px-4 py-3 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-slate-200 inline-flex items-center gap-2 whitespace-nowrap cursor-pointer"
          >
            <Code2 className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
            Lihat Kod Sumber
          </button>
        </div>
      </div>

      {error && (
        <div className="rounded-2xl bg-amber-500/10 border border-amber-400/30 p-4 text-sm text-amber-200">
          {error}
        </div>
      )}

      {/* Main 2-column download methods */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        {/* Method 1: GitHub Actions Auto APK Builder */}
        <section className="lg:col-span-7 rounded-3xl tv-glass p-6 md:p-7 flex flex-col justify-between space-y-6">
          <div className="space-y-4">
            <div className="flex items-center justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <GitBranch className="h-5 w-5" style={{ color: "var(--tv-accent)" }} />
                <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                  Cara 1: Bina & Muat Turun APK Automatik (GitHub)
                </h2>
              </div>
              <span className="text-xs font-medium whitespace-nowrap" style={{ color: "var(--tv-accent)" }}>
                Disyorkan
              </span>
            </div>

            <ol className="space-y-3 text-sm text-slate-300 leading-relaxed">
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">01.</span>
                <span>Sambung & <span className="text-white">push</span> projek ini ke repositori GitHub anda.</span>
              </li>
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">02.</span>
                <span>Buka tab <span className="text-white">Actions</span> → pilih <span className="text-white">Build IMRAN HOME APK (Tanix TX6)</span>.</span>
              </li>
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">03.</span>
                <span>Tekan <span className="text-white">Run workflow</span> dan tunggu 2–3 minit hingga status bertanda hijau.</span>
              </li>
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">04.</span>
                <span>Muat turun <span className="text-white">IMRAN-HOME-V1-TanixTX6.apk</span> di bahagian <span className="text-white">Artifacts</span>.</span>
              </li>
            </ol>

            {/* Optional GitHub Repo Slug for Direct One-Click Link */}
            <div className="pt-2 space-y-2">
              <label htmlFor="github-repo-input" className="block text-xs text-slate-400">
                Masukkan nama repositori GitHub anda untuk pautan terus ke halaman APK (pilihan):
              </label>
              <input
                id="github-repo-input"
                type="text"
                value={repoInput}
                onChange={(e) => updateRepo(e.target.value)}
                placeholder="contoh: username/imran-tv-os"
                className="w-full rounded-xl bg-[#070E1C]/90 border border-white/15 px-4 py-3 text-sm text-white placeholder:text-slate-500 focus:outline-none focus:border-[var(--tv-accent)]"
                style={{ fontFamily: "var(--font-mono)" }}
              />
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-3 pt-2">
            {isValidRepo ? (
              <>
                <a
                  href={githubActionsUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="px-5 py-2.5 rounded-xl text-xs font-semibold text-[#03060D] inline-flex items-center gap-2"
                  style={{ background: "var(--tv-accent-gradient)" }}
                >
                  <ExternalLink className="h-3.5 w-3.5" />
                  Buka GitHub Actions (APK)
                </a>
                <a
                  href={githubReleasesUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="tv-card px-4 py-2.5 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-slate-200 inline-flex items-center gap-2"
                >
                  <ExternalLink className="h-3.5 w-3.5" />
                  Releases
                </a>
              </>
            ) : (
              <span className="text-xs text-slate-500">
                Taip format <span className="font-mono text-slate-400">nama/repo</span> untuk aktifkan butang pautan terus ke GitHub Actions.
              </span>
            )}

            {workflowFile && (
              <button
                type="button"
                onClick={handleCopyWorkflow}
                className="tv-card px-4 py-2.5 rounded-xl bg-[#070E1C]/90 text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2 ml-auto"
              >
                {copiedWorkflow ? <Check className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} /> : <Copy className="h-3.5 w-3.5" />}
                {copiedWorkflow ? "Workflow Disalin" : "Salin build-android-apk.yml"}
              </button>
            )}
          </div>
        </section>

        {/* Method 2: Android Studio ZIP */}
        <section className="lg:col-span-5 rounded-3xl tv-glass p-6 md:p-7 flex flex-col justify-between space-y-6">
          <div className="space-y-4">
            <div className="flex items-center gap-2.5">
              <FolderArchive className="h-5 w-5 text-indigo-300" />
              <h2 className="text-xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                Cara 2: Bina Melalui Android Studio
              </h2>
            </div>

            <ol className="space-y-3 text-sm text-slate-300 leading-relaxed">
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">01.</span>
                <span>Tekan <span className="text-white">Muat Turun ZIP Projek</span> (dijana terus dalam pelayar, sifar ralat JSON).</span>
              </li>
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">02.</span>
                <span>Ekstrak dan buka folder <span className="text-white">ImranTVOS</span> menggunakan Android Studio di komputer.</span>
              </li>
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">03.</span>
                <span>Klik <span className="text-white">Build → Build Bundle(s) / APK(s) → Build APK(s)</span>.</span>
              </li>
              <li className="flex gap-3">
                <span className="text-xs font-mono text-slate-400 pt-0.5 tabular-nums">04.</span>
                <span>Ambil fail <span className="text-white font-mono text-xs">app-debug.apk</span> dan pasang di Tanix TX6.</span>
              </li>
            </ol>
          </div>

          <div className="flex items-center justify-between gap-3 pt-2 border-t border-white/[0.06] text-xs text-slate-400 tabular-nums">
            <span>{project.fileCount} fail Kotlin / Compose / Gradle</span>
            <span style={{ fontFamily: "var(--font-mono)" }}>minSdk 28 · API 28+</span>
          </div>
        </section>
      </div>

      {/* Install on Tanix TX6 & Zero Cookie Verification */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        <section className="lg:col-span-7 rounded-3xl tv-glass p-6 space-y-4">
          <div className="flex items-center gap-2.5">
            <Terminal className="h-5 w-5" style={{ color: "var(--tv-accent)" }} />
            <h2 className="text-lg font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
              Cara Pasang APK pada Tanix TX6 (Android 9)
            </h2>
          </div>

          <p className="text-sm text-slate-400 leading-relaxed">
            Salin fail <span className="text-slate-200">.apk</span> ke pendrive USB dan buka melalui Pengurus Fail pada TV (aktifkan <span className="text-slate-200">Install unknown apps</span>), atau pasang melalui arahan ADB:
          </p>

          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 rounded-2xl bg-[#050914] border border-white/[0.08] px-4 py-3.5">
            <code className="text-xs sm:text-sm text-slate-200 break-all" style={{ fontFamily: "var(--font-mono)" }}>
              {ADB_CMD}
            </code>
            <button
              type="button"
              onClick={handleCopyAdb}
              className="tv-card px-3.5 py-2 rounded-xl bg-white/[0.06] text-xs font-medium text-white cursor-pointer inline-flex items-center gap-1.5 shrink-0"
            >
              {copiedAdb ? <Check className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} /> : <Copy className="h-3.5 w-3.5" />}
              {copiedAdb ? "Disalin" : "Salin"}
            </button>
          </div>
        </section>

        <section className="lg:col-span-5 rounded-3xl tv-glass p-6 space-y-3">
          <div className="flex items-center gap-2.5">
            <ShieldCheck className="h-5 w-5 text-emerald-300" />
            <h2 className="text-lg font-semibold text-white" style={{ fontFamily: "var(--font-display)" }}>
              Jaminan Bebas Kuki & Keselamatan
            </h2>
          </div>
          <ul className="space-y-2 text-xs text-slate-300 leading-relaxed">
            <li>• Tiada <span className="text-white">WebView</span>, tiada semakan kuki (*cookies check*), dan tiada skrin log masuk.</li>
            <li>• Rangkaian Android ditetapkan secara eksplisit kepada <span className="font-mono text-white">CookieJar.NO_COOKIES</span>.</li>
            <li>• Skrin penuh melintang edge-to-edge (<span className="font-mono text-white">landscape</span>, <span className="font-mono text-white">max_aspect 2.4</span>).</li>
            <li>• Tidak memerlukan akses root dan tidak mengubah firmware Android 9 asal.</li>
          </ul>
        </section>
      </div>
    </div>
  );
}
