import { useEffect, useRef, useState } from "react";
import { ArrowLeft, Bot, ExternalLink, Loader2, Mic, MicOff, Send, Settings2, Sparkles, Trash2, X } from "lucide-react";
import { QUICK_AI_PROMPTS } from "../data/tvApps";
import type { ChatEntry, ImranSettings, TvAppItem } from "../types/tvos";
import { AppIcon } from "./AppIcon";

interface ImranAiViewProps {
  messages: ChatEntry[];
  voiceEnabled: boolean;
  apps: TvAppItem[];
  settings: ImranSettings;
  onLaunchApp: (app: TvAppItem) => void;
  onUpdateSettings: (patch: Partial<ImranSettings>) => void;
  onAddMessage: (entry: ChatEntry) => void;
  onClearHistory: () => void;
  onBack: () => void;
}

interface SpeechRecognitionInstance {
  lang: string;
  interimResults: boolean;
  maxAlternatives: number;
  start: () => void;
  stop: () => void;
  onresult: ((event: { results: ArrayLike<ArrayLike<{ transcript: string }>> }) => void) | null;
  onerror: (() => void) | null;
  onend: (() => void) | null;
}

export function ImranAiView({
  messages,
  voiceEnabled,
  apps,
  settings,
  onLaunchApp,
  onUpdateSettings,
  onAddMessage,
  onClearHistory,
  onBack,
}: ImranAiViewProps) {
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [providerLabel, setProviderLabel] = useState("Proksi Pelayan (Boleh Ditukar)");
  const [listening, setListening] = useState(false);
  const [speechSupported, setSpeechSupported] = useState(false);
  const [showPicker, setShowPicker] = useState(false);
  const [assistantNotice, setAssistantNotice] = useState<string | null>(null);
  const recognitionRef = useRef<SpeechRecognitionInstance | null>(null);
  const bottomRef = useRef<HTMLDivElement | null>(null);

  const selectedCustomApp = settings.customAiAppId
    ? apps.find((a) => a.id === settings.customAiAppId) ?? null
    : null;
  const hasCustomAi = Boolean(settings.customAiAppId);
  const customAiLabel = settings.customAiAppLabel || selectedCustomApp?.name || "";

  useEffect(() => {
    const win = window as unknown as {
      SpeechRecognition?: new () => SpeechRecognitionInstance;
      webkitSpeechRecognition?: new () => SpeechRecognitionInstance;
    };
    setSpeechSupported(Boolean(win.SpeechRecognition || win.webkitSpeechRecognition));

    fetch("/api/ai/status")
      .then(async (r) => {
        if (!r.ok) return null;
        const ct = r.headers.get("content-type") || "";
        if (!ct.includes("application/json")) return null;
        return r.json();
      })
      .then((data) => {
        if (data?.provider) {
          setProviderLabel(`${data.provider} · ${data.model ?? ""}`.trim());
        }
      })
      .catch(() => undefined);

    return () => {
      recognitionRef.current?.stop();
    };
  }, []);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, loading]);

  async function sendMessage(rawText: string) {
    const text = rawText.trim();
    if (!text || loading) return;

    const nowLabel = new Date().toLocaleTimeString("ms-MY", { hour: "2-digit", minute: "2-digit" });
    onAddMessage({
      id: `u-${Date.now()}`,
      role: "user",
      text,
      timestamp: nowLabel,
    });
    setInput("");
    setError(null);
    setLoading(true);

    try {
      const response = await fetch("/api/ai/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          message: text,
          history: messages.slice(-8).map((m) => ({ role: m.role, text: m.text })),
        }),
      });

      const contentType = response.headers.get("content-type") || "";
      if (!contentType.includes("application/json")) {
        setError(
          "Pelayan IMRAN AI tidak memulangkan data JSON (mungkin disekat oleh proksi pratonton). Cuba muat semula halaman ini.",
        );
        return;
      }

      const payload = await response.json().catch(() => ({}));
      if (!response.ok) {
        setError(payload?.error || "Gagal menerima jawapan daripada pelayan IMRAN AI.");
        return;
      }

      if (payload?.reply) {
        onAddMessage({
          id: `a-${Date.now()}`,
          role: "assistant",
          text: String(payload.reply),
          timestamp: new Date().toLocaleTimeString("ms-MY", { hour: "2-digit", minute: "2-digit" }),
        });
      }
    } catch {
      setError("Sambungan rangkaian tergendala. Sila semak sambungan Wi-Fi atau pelayan.");
    } finally {
      setLoading(false);
    }
  }

  function toggleVoice() {
    if (!voiceEnabled || !speechSupported) return;
    if (listening) {
      recognitionRef.current?.stop();
      setListening(false);
      return;
    }

    const win = window as unknown as {
      SpeechRecognition?: new () => SpeechRecognitionInstance;
      webkitSpeechRecognition?: new () => SpeechRecognitionInstance;
    };
    const SpeechCtor = win.SpeechRecognition || win.webkitSpeechRecognition;
    if (!SpeechCtor) return;

    try {
      const rec = new SpeechCtor();
      rec.lang = "ms-MY";
      rec.interimResults = false;
      rec.maxAlternatives = 1;
      rec.onresult = (event) => {
        const transcript = event.results?.[0]?.[0]?.transcript?.trim();
        if (transcript) {
          setInput(transcript);
          void sendMessage(transcript);
        }
      };
      rec.onerror = () => {
        setListening(false);
        setError("Tidak dapat mendengar mikrofon. Pastikan kebenaran mikrofon dibenarkan pada pelayar.");
      };
      rec.onend = () => {
        setListening(false);
      };
      recognitionRef.current = rec;
      setListening(true);
      setError(null);
      rec.start();
    } catch {
      setListening(false);
      setError("Ciri mikrofon tidak disokong oleh peranti ini.");
    }
  }

  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-12 pt-2 flex flex-col min-h-[calc(100vh-110px)]">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 mb-5">
        <div>
          <div className="flex items-center gap-2 text-xs font-medium mb-1" style={{ color: "var(--tv-accent)" }}>
            <Sparkles className="h-4 w-4" />
            <span>
              {settings.customAiAppId
                ? `Chat Dalam Apl · Disambung: ${customAiLabel}`
                : settings.useSystemDigitalAssistant
                  ? "Chat Dalam Apl · Disambung: Apl Pembantu Digital Android TV"
                  : providerLabel}
            </span>
          </div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            IMRAN AI
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Ruang chat kekal di dalam IMRAN SMART TV walaupun bersambung dengan Apl Pembantu Digital Android TV atau aplikasi AI pilihan — tekan Hantar ke Apl hanya jika mahu membuka aplikasi luar.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onClearHistory}
            className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-xs font-medium text-slate-300 cursor-pointer inline-flex items-center gap-2"
          >
            <Trash2 className="h-3.5 w-3.5" />
            Kosongkan
          </button>
          <button
            type="button"
            onClick={onBack}
            className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-sm font-medium text-slate-200 cursor-pointer inline-flex items-center gap-2"
          >
            <ArrowLeft className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
            Kembali
          </button>
        </div>
      </div>

      {/* Custom AI App & Android TV Digital Assistant Bars */}
      <div className="space-y-3 mb-5">
        <div className="rounded-2xl bg-[#0C1017]/95 border border-white/10 px-4 py-3.5 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3 min-w-0">
            {selectedCustomApp ? (
              <div className="h-10 w-10 rounded-xl overflow-hidden shrink-0 ring-1 ring-white/10">
                <AppIcon appId={selectedCustomApp.id} iconKey={selectedCustomApp.iconKey} className="h-10 w-10" />
              </div>
            ) : (
              <div className="h-10 w-10 rounded-xl bg-white/[0.06] flex items-center justify-center shrink-0">
                <Bot className="h-5 w-5" style={{ color: "var(--tv-accent)" }} />
              </div>
            )}
            <div className="min-w-0">
              <div className="text-sm font-semibold text-white truncate">
                {hasCustomAi ? `Aplikasi AI Saya: ${customAiLabel}` : "Aplikasi AI Saya: Belum dipilih"}
              </div>
              <div className="text-xs text-slate-400 truncate">
                {selectedCustomApp
                  ? selectedCustomApp.packageName
                  : "Pilih APK AI ciptaan anda yang dipasang pada Tanix TX6"}
              </div>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setShowPicker(true)}
              className="tv-card px-3.5 py-2 rounded-xl bg-[#111827] text-xs font-semibold cursor-pointer"
              style={{ color: "var(--tv-accent)" }}
            >
              {hasCustomAi ? "Tukar Aplikasi" : "Pilih Aplikasi AI"}
            </button>

            {selectedCustomApp && (
              <>
                <button
                  type="button"
                  onClick={() => onLaunchApp(selectedCustomApp)}
                  className="tv-card px-3.5 py-2 rounded-xl bg-[#111827] text-xs font-semibold text-white cursor-pointer inline-flex items-center gap-1.5"
                >
                  <ExternalLink className="h-3.5 w-3.5" />
                  Buka Terus
                </button>
                <button
                  type="button"
                  onClick={() => onUpdateSettings({ autoLaunchCustomAi: !settings.autoLaunchCustomAi })}
                  className="tv-card px-3.5 py-2 rounded-xl bg-[#111827] text-xs font-semibold cursor-pointer"
                  style={{ color: settings.autoLaunchCustomAi ? "var(--tv-accent)" : "#cbd5e1" }}
                >
                  {settings.autoLaunchCustomAi ? "Auto-Buka: ON" : "Auto-Buka: OFF"}
                </button>
                <button
                  type="button"
                  onClick={() =>
                    onUpdateSettings({
                      customAiAppId: null,
                      customAiAppLabel: null,
                      autoLaunchCustomAi: false,
                    })
                  }
                  className="tv-card px-3 py-2 rounded-xl bg-[#111827] text-xs text-slate-300 cursor-pointer"
                >
                  Buang
                </button>
              </>
            )}
          </div>
        </div>

        <div
          className="rounded-2xl bg-[#0C1017]/95 px-4 py-3.5 flex flex-wrap items-center justify-between gap-3 border"
          style={{ borderColor: settings.useSystemDigitalAssistant ? "var(--tv-accent)" : "rgba(255,255,255,0.1)" }}
        >
          <div className="flex items-center gap-3 min-w-0">
            <div className="h-10 w-10 rounded-xl bg-white/[0.06] flex items-center justify-center shrink-0">
              <Settings2 className="h-5 w-5" style={{ color: "var(--tv-accent)" }} />
            </div>
            <div className="min-w-0">
              <div className="text-sm font-semibold text-white truncate">
                Apl Pembantu Digital (Tetapan Android TV)
              </div>
              <div className="text-xs text-slate-400">
                Kekal bersambung ke Apl Pembantu Digital Android TV tanpa keluar dari ruang chat ini (guna Buka Pembantu / Hantar ke Apl jika mahu keluar).
              </div>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() =>
                setAssistantNotice(
                  "Pada Tanix TX6 (Android 9), butang ini membuka skrin Tetapan Android TV → Apl Pembantu Digital supaya anda boleh memilih aplikasi AI ciptaan anda.",
                )
              }
              className="tv-card px-3.5 py-2 rounded-xl bg-[#111827] text-xs font-semibold text-white cursor-pointer"
            >
              Tetapan Android TV
            </button>
            <button
              type="button"
              onClick={() =>
                setAssistantNotice(
                  "Pada APK Android TV, butang ini menghantar Intent ACTION_ASSIST untuk terus membuka Apl Pembantu Digital sistem.",
                )
              }
              className="tv-card px-3.5 py-2 rounded-xl bg-[#111827] text-xs font-semibold cursor-pointer"
              style={{ color: "var(--tv-accent)" }}
            >
              Buka Pembantu
            </button>
            <button
              type="button"
              onClick={() =>
                onUpdateSettings({ useSystemDigitalAssistant: !settings.useSystemDigitalAssistant })
              }
              className="tv-card px-3.5 py-2 rounded-xl bg-[#111827] text-xs font-semibold cursor-pointer"
              style={{ color: settings.useSystemDigitalAssistant ? "var(--tv-accent)" : "#cbd5e1" }}
            >
              {settings.useSystemDigitalAssistant ? "Guna: ON" : "Guna: OFF"}
            </button>
          </div>
        </div>

        {assistantNotice && (
          <div className="rounded-xl border border-sky-400/30 bg-sky-500/10 px-4 py-2.5 text-xs text-sky-100 flex items-center justify-between gap-3">
            <span>{assistantNotice}</span>
            <button
              type="button"
              onClick={() => setAssistantNotice(null)}
              className="text-sky-200 hover:text-white cursor-pointer shrink-0"
              aria-label="Tutup makluman"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        )}
      </div>

      {/* Quick Prompts */}
      <div className="flex flex-wrap gap-2 mb-5">
        {QUICK_AI_PROMPTS.map((prompt) => (
          <button
            key={prompt}
            type="button"
            disabled={loading}
            onClick={() => void sendMessage(prompt)}
            className="tv-card px-3.5 py-2 rounded-xl bg-[#0C1017] text-xs text-slate-300 hover:text-white cursor-pointer disabled:opacity-50"
          >
            {prompt}
          </button>
        ))}
      </div>

      {/* Conversation Feed */}
      <div className="flex-1 rounded-2xl bg-[#0C1017]/90 border border-white/[0.08] p-5 md:p-7 overflow-y-auto space-y-5 min-h-[280px] max-h-[52vh]">
        {messages.map((msg) => (
          <div
            key={msg.id}
            className={`flex flex-col ${msg.role === "user" ? "items-end" : "items-start"}`}
          >
            <div className="text-[11px] text-slate-500 mb-1.5 px-1">
              {msg.role === "user" ? "Anda" : "IMRAN AI"} · {msg.timestamp}
            </div>
            <div
              className={`max-w-3xl rounded-2xl px-5 py-4 text-base md:text-lg leading-relaxed whitespace-pre-wrap ${
                msg.role === "user"
                  ? "bg-[#151D2B] text-white border border-white/10"
                  : "bg-[#080B10] text-slate-100 border border-white/[0.08]"
              }`}
            >
              {msg.text}
            </div>
          </div>
        ))}

        {loading && (
          <div className="flex items-center gap-2.5 text-sm" style={{ color: "var(--tv-accent)" }}>
            <Loader2 className="h-4 w-4 animate-spin" />
            <span>IMRAN AI sedang menyediakan jawapan untuk skrin TV...</span>
          </div>
        )}

        {error && (
          <div className="rounded-xl border border-amber-400/30 bg-amber-500/10 px-4 py-3 text-sm text-amber-200">
            {error}
          </div>
        )}

        <div ref={bottomRef} />
      </div>

      {/* Composer */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          void sendMessage(input);
        }}
        className="mt-4 flex flex-col sm:flex-row gap-3"
      >
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Taip soalan anda untuk IMRAN AI dalam Bahasa Melayu..."
          aria-label="Input soalan IMRAN AI"
          className="flex-1 rounded-xl bg-[#0C1017] border border-white/15 px-5 py-3.5 text-base text-white placeholder:text-slate-500 focus:outline-none focus:border-[var(--tv-accent)]"
        />

        <div className="flex items-center gap-2.5 shrink-0">
          {voiceEnabled && speechSupported && (
            <button
              type="button"
              onClick={toggleVoice}
              className="tv-card px-4 py-3.5 rounded-xl bg-[#0C1017] text-sm font-medium text-white cursor-pointer inline-flex items-center gap-2"
              style={listening ? { borderColor: "var(--tv-accent)", color: "var(--tv-accent)" } : undefined}
            >
              {listening ? <MicOff className="h-4 w-4" /> : <Mic className="h-4 w-4" />}
              {listening ? "Berhenti" : "Suara"}
            </button>
          )}

          {(hasCustomAi || settings.useSystemDigitalAssistant) && (
            <button
              type="button"
              onClick={() => {
                const targetName = hasCustomAi
                  ? customAiLabel || selectedCustomApp?.name || "Aplikasi AI Pilihan"
                  : "Apl Pembantu Digital Android TV";
                const textToSend =
                  input.trim() ||
                  [...messages].reverse().find((m) => m.role === "user")?.text ||
                  "";
                if (selectedCustomApp) {
                  onLaunchApp(selectedCustomApp);
                  return;
                }
                setAssistantNotice(
                  textToSend
                    ? `Pada APK Tanix TX6, butang "Hantar ke Apl" menghantar mesej "${textToSend}" ke ${targetName} tanpa mengganggu chat biasa.`
                    : `Taip mesej dahulu jika anda mahu menghantarnya ke ${targetName} pada APK Tanix TX6.`,
                );
              }}
              className="tv-card px-4 py-3.5 rounded-xl bg-[#0C1017] text-xs font-semibold text-slate-200 cursor-pointer inline-flex items-center gap-1.5"
            >
              <ExternalLink className="h-3.5 w-3.5" />
              Hantar ke Apl
            </button>
          )}

          <button
            type="submit"
            disabled={loading || !input.trim()}
            className="px-6 py-3.5 rounded-xl text-sm font-semibold text-[#05070A] cursor-pointer inline-flex items-center gap-2 disabled:opacity-45 transition-opacity"
            style={{ backgroundColor: "var(--tv-accent)" }}
          >
            <Send className="h-4 w-4" />
            Hantar
          </button>
        </div>
      </form>

      {/* Picker Modal for Custom AI App */}
      {showPicker && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-5"
          role="dialog"
          aria-modal="true"
          aria-label="Pilih Aplikasi AI Saya"
          onClick={() => setShowPicker(false)}
        >
          <div
            className="w-full max-w-3xl max-h-[82vh] rounded-3xl bg-[#0C1017] border border-white/15 p-6 flex flex-col"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between gap-4 mb-4">
              <div>
                <h2 className="text-lg font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
                  Pilih Aplikasi AI Saya
                </h2>
                <p className="text-xs text-slate-400 mt-0.5">
                  Dalam APK Android TV, senarai ini membaca semua aplikasi sebenar yang dipasang pada Tanix TX6.
                </p>
              </div>
              <button
                type="button"
                onClick={() => setShowPicker(false)}
                className="tv-card px-3.5 py-2 rounded-xl bg-[#111827] text-xs font-medium text-slate-200 cursor-pointer inline-flex items-center gap-1.5"
              >
                <X className="h-4 w-4" />
                Tutup
              </button>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3 overflow-y-auto pr-1">
              {apps.map((app) => {
                const active = settings.customAiAppId === app.id;
                return (
                  <button
                    key={app.id}
                    type="button"
                    onClick={() => {
                      onUpdateSettings({
                        customAiAppId: app.id,
                        customAiAppLabel: app.name,
                        useSystemDigitalAssistant: false,
                      });
                      setShowPicker(false);
                    }}
                    className={`tv-card rounded-2xl bg-[#111827] p-3.5 text-left cursor-pointer flex items-center gap-3 ${
                      active ? "tv-card-focused" : ""
                    }`}
                  >
                    <div className="h-10 w-10 rounded-xl overflow-hidden shrink-0 ring-1 ring-white/10">
                      <AppIcon appId={app.id} iconKey={app.iconKey} className="h-10 w-10" />
                    </div>
                    <div className="min-w-0">
                      <div className="text-sm font-semibold text-white truncate">
                        {active ? `✓ ${app.name}` : app.name}
                      </div>
                      <div className="text-[11px] text-slate-400 truncate" style={{ fontFamily: "var(--font-mono)" }}>
                        {app.packageName}
                      </div>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
