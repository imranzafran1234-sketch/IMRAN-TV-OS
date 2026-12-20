import { useEffect, useRef, useState } from "react";
import { ArrowLeft, Loader2, Mic, MicOff, Send, Sparkles, Trash2 } from "lucide-react";
import { QUICK_AI_PROMPTS } from "../data/tvApps";
import type { ChatEntry } from "../types/tvos";

interface ImranAiViewProps {
  messages: ChatEntry[];
  voiceEnabled: boolean;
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
  const recognitionRef = useRef<SpeechRecognitionInstance | null>(null);
  const bottomRef = useRef<HTMLDivElement | null>(null);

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
            <span>{providerLabel}</span>
          </div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            IMRAN AI
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Tiada API Key disimpan dalam kod aplikasi · Semua permintaan dihantar melalui pelayan proksi selamat.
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
    </div>
  );
}
