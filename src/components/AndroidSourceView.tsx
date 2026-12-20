import { useMemo, useState } from "react";
import { ArrowLeft, Check, Copy, Download, FileCode2, Loader2 } from "lucide-react";
import type { AndroidProjectFile } from "../types/tvos";
import { getBundledAndroidProject } from "../utils/androidProjectBundle";
import { downloadAndroidProjectZip } from "../utils/zipDownload";

interface AndroidSourceViewProps {
  onBack: () => void;
}

export function AndroidSourceView({ onBack }: AndroidSourceViewProps) {
  const payload = useMemo(() => getBundledAndroidProject(), []);
  const [selectedFile, setSelectedFile] = useState<AndroidProjectFile | null>(() => {
    const readme = payload.files.find((f) => f.path === "README.md");
    return readme ?? payload.files[0] ?? null;
  });
  const [error, setError] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);
  const [downloading, setDownloading] = useState(false);

  function copyCurrentFile() {
    if (!selectedFile) return;
    void navigator.clipboard.writeText(selectedFile.content).then(() => {
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    });
  }

  async function handleDownloadZip() {
    if (!payload.files.length || downloading) return;
    setDownloading(true);
    setError(null);
    try {
      await downloadAndroidProjectZip(payload.files);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Gagal menjana fail ZIP.");
    } finally {
      setDownloading(false);
    }
  }

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            Projek Android Studio (Kotlin + Jetpack Compose)
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            {payload.fileCount} fail sebenar · Sasaran {payload.targetDevice} · Dijana terus dalam pelayar tanpa ralat pelayan atau semakan kuki.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <button
            type="button"
            disabled={!payload.files.length || downloading}
            onClick={() => void handleDownloadZip()}
            className="px-5 py-2.5 rounded-xl text-sm font-semibold text-[#03060D] inline-flex items-center gap-2 whitespace-nowrap cursor-pointer disabled:opacity-50"
            style={{ background: "var(--tv-accent-gradient)" }}
          >
            {downloading ? <Loader2 className="h-4 w-4 animate-spin" /> : <Download className="h-4 w-4" />}
            {downloading ? "Menjana ZIP..." : "Muat Turun ZIP"}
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

      {error && (
        <div className="rounded-2xl bg-amber-500/10 border border-amber-400/30 p-4 text-amber-200 text-sm">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
        {/* File list */}
        <aside className="lg:col-span-4 rounded-2xl tv-glass p-3 max-h-[68vh] overflow-y-auto space-y-1">
          {payload.files.map((file) => {
            const active = selectedFile?.path === file.path;
            return (
              <button
                key={file.path}
                type="button"
                onClick={() => setSelectedFile(file)}
                className="w-full text-left px-3 py-2.5 rounded-xl flex items-center gap-2.5 cursor-pointer transition-colors"
                style={{
                  backgroundColor: active ? "var(--tv-accent-soft)" : "transparent",
                  color: active ? "var(--tv-accent)" : "rgba(203,213,225,0.85)",
                }}
              >
                <FileCode2 className="h-4 w-4 shrink-0 opacity-80" />
                <span className="text-xs truncate flex-1" style={{ fontFamily: "var(--font-mono)" }}>
                  {file.path}
                </span>
              </button>
            );
          })}
        </aside>

        {/* Code preview */}
        <section className="lg:col-span-8 rounded-2xl tv-glass overflow-hidden">
          <div className="px-5 py-3.5 border-b border-white/[0.08] flex items-center justify-between gap-4">
            <span className="text-xs text-slate-200 truncate" style={{ fontFamily: "var(--font-mono)" }}>
              {selectedFile?.path}
            </span>
            <button
              type="button"
              onClick={copyCurrentFile}
              className="px-3 py-1.5 rounded-lg text-xs text-slate-200 bg-white/[0.06] hover:bg-white/[0.12] cursor-pointer inline-flex items-center gap-1.5 shrink-0"
            >
              {copied ? <Check className="h-3.5 w-3.5" style={{ color: "var(--tv-accent)" }} /> : <Copy className="h-3.5 w-3.5" />}
              {copied ? "Disalin" : "Salin"}
            </button>
          </div>
          <pre
            className="p-5 text-xs leading-relaxed text-slate-200 overflow-auto max-h-[62vh] whitespace-pre"
            style={{ fontFamily: "var(--font-mono)" }}
          >
            {selectedFile?.content}
          </pre>
        </section>
      </div>
    </div>
  );
}
