import { ArrowLeft, Info, Play, RotateCcw } from "lucide-react";
import { TANIX_TX6_SPECS, THEME_OPTIONS } from "../data/tvApps";
import type { AnimationLevel, CardScale, ImranSettings } from "../types/tvos";

interface SettingsViewProps {
  settings: ImranSettings;
  onChange: (next: Partial<ImranSettings>) => void;
  onReset: () => void;
  onReplayBoot: () => void;
  onBack: () => void;
}

const ANIMATION_OPTIONS: Array<{ id: AnimationLevel; label: string; desc: string }> = [
  { id: "smooth", label: "Lancar", desc: "Kesan zum & peralihan penuh" },
  { id: "minimal", label: "Minimum", desc: "Disyorkan untuk GPU Mali-T720" },
  { id: "none", label: "Tiada", desc: "Mod respons paling ringan" },
];

const SCALE_OPTIONS: Array<{ id: CardScale; label: string }> = [
  { id: "compact", label: "Padat" },
  { id: "standard", label: "Standard" },
  { id: "large", label: "Besar" },
];

export function SettingsView({ settings, onChange, onReset, onReplayBoot, onBack }: SettingsViewProps) {
  return (
    <div className="screen-enter w-full px-5 md:px-8 lg:px-10 2xl:px-14 pb-16 pt-2 space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold text-white" style={{ fontFamily: "var(--font-display)" }}>
            IMRAN Settings
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Tetapan ini mengawal pengalaman dalaman aplikasi IMRAN SMART TV sahaja dan disimpan secara tempatan.
          </p>
        </div>
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onReset}
            className="tv-card px-4 py-2.5 rounded-xl bg-[#0C1017] text-xs font-medium text-slate-300 cursor-pointer inline-flex items-center gap-2"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            Tetapan Lalai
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

      {/* Honest Android 9 boundary notice */}
      <div className="rounded-2xl bg-[#0C1017] border border-white/10 p-5 flex items-start gap-3.5">
        <Info className="h-5 w-5 shrink-0 mt-0.5" style={{ color: "var(--tv-accent)" }} />
        <p className="text-sm text-slate-300 leading-relaxed">
          <span className="text-white font-semibold">Keselamatan & Full Boot Experience (Android 9):</span> IMRAN SMART TV tidak mengubah partition sistem, bootloader, kernel, atau mem-flash firmware Tanix TX6 secara automatik bagi mengelakkan risiko bootloop. Untuk permulaan automatik selepas boot, pasang APK dan tetapkan IMRAN SMART TV sebagai <span className="text-white">Home Launcher</span> utama dalam Tetapan Android; logo asal TX6 dikekalkan dan animasi sinematik IMRAN SMART TV dimainkan sebaik pelancar dibuka.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Left: Controls */}
        <div className="lg:col-span-7 space-y-8">
          {/* Theme */}
          <section>
            <h2 className="text-lg font-semibold text-white mb-3" style={{ fontFamily: "var(--font-display)" }}>
              Pilihan Tema
            </h2>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
              {THEME_OPTIONS.map((t) => {
                const active = settings.theme === t.id;
                return (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => onChange({ theme: t.id })}
                    className={`tv-card rounded-xl bg-[#0C1017] p-4 text-left cursor-pointer ${
                      active ? "tv-card-focused" : ""
                    }`}
                  >
                    <div
                      className="h-4 w-10 rounded-full mb-3"
                      style={{ background: t.swatch }}
                    />
                    <div className="text-sm font-semibold text-white">{t.label}</div>
                    <div className="text-[11px] text-slate-400 mt-0.5">{t.note}</div>
                  </button>
                );
              })}
            </div>
          </section>

          {/* Animation */}
          <section>
            <h2 className="text-lg font-semibold text-white mb-3" style={{ fontFamily: "var(--font-display)" }}>
              Tetapan Animasi
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
              {ANIMATION_OPTIONS.map((opt) => {
                const active = settings.animationLevel === opt.id;
                return (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => onChange({ animationLevel: opt.id })}
                    className={`tv-card rounded-xl bg-[#0C1017] p-4 text-left cursor-pointer ${
                      active ? "tv-card-focused" : ""
                    }`}
                  >
                    <div className="text-sm font-semibold text-white">{opt.label}</div>
                    <div className="text-xs text-slate-400 mt-1">{opt.desc}</div>
                  </button>
                );
              })}
            </div>
          </section>

          {/* Card Scale */}
          <section>
            <h2 className="text-lg font-semibold text-white mb-3" style={{ fontFamily: "var(--font-display)" }}>
              Saiz Kad Aplikasi
            </h2>
            <div className="flex flex-wrap gap-3">
              {SCALE_OPTIONS.map((opt) => {
                const active = settings.cardScale === opt.id;
                return (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => onChange({ cardScale: opt.id })}
                    className={`tv-card px-5 py-2.5 rounded-xl bg-[#0C1017] text-sm font-medium cursor-pointer ${
                      active ? "tv-card-focused text-white" : "text-slate-300"
                    }`}
                  >
                    {opt.label}
                  </button>
                );
              })}
            </div>
          </section>

          {/* Toggles */}
          <section className="space-y-3">
            <h2 className="text-lg font-semibold text-white mb-3" style={{ fontFamily: "var(--font-display)" }}>
              Bunyi, Paparan & IMRAN AI
            </h2>

            <SettingToggleRow
              title="Bunyi Navigasi Aplikasi"
              desc="Mainkan bunyi klik halus dalam aplikasi semasa bergerak menggunakan D-pad."
              enabled={settings.navSounds}
              onToggle={() => onChange({ navSounds: !settings.navSounds })}
            />
            <SettingToggleRow
              title="Paparkan Bar Maklumat Sistem"
              desc="Papar ringkasan Tanix TX6 · Allwinner H6 · 4 GB RAM di bahagian atas skrin."
              enabled={settings.showSystemInfo}
              onToggle={() => onChange({ showSystemInfo: !settings.showSystemInfo })}
            />
            <SettingToggleRow
              title="Animasi Permulaan IMRAN SMART TV"
              desc="Mainkan animasi sinematik dalam aplikasi apabila IMRAN SMART TV dibuka."
              enabled={settings.showBootAnimation}
              onToggle={() => onChange({ showBootAnimation: !settings.showBootAnimation })}
            />
            <SettingToggleRow
              title="Sokongan Mikrofon IMRAN AI"
              desc="Benarkan butang suara jika perkakasan dan kebenaran pelayar menyokongnya."
              enabled={settings.aiVoiceEnabled}
              onToggle={() => onChange({ aiVoiceEnabled: !settings.aiVoiceEnabled })}
            />

            <button
              type="button"
              onClick={onReplayBoot}
              className="tv-card mt-2 px-5 py-3 rounded-xl bg-[#0C1017] text-sm font-medium text-white cursor-pointer inline-flex items-center gap-2"
            >
              <Play className="h-4 w-4" style={{ color: "var(--tv-accent)" }} />
              Main Semula Animasi IMRAN BOOT
            </button>
          </section>
        </div>

        {/* Right: Device & Version Specs */}
        <aside className="lg:col-span-5 space-y-6">
          <div className="rounded-2xl bg-[#0C1017] border border-white/[0.08] p-6">
            <h2 className="text-lg font-semibold text-white mb-4" style={{ fontFamily: "var(--font-display)" }}>
              Maklumat Peranti & Versi
            </h2>
            <dl className="divide-y divide-white/[0.06]">
              {TANIX_TX6_SPECS.map((item) => (
                <div key={item.label} className="py-3 flex items-center justify-between gap-4 text-sm">
                  <dt className="text-slate-400">{item.label}</dt>
                  <dd
                    className="text-white font-medium text-right tabular-nums"
                    style={{ fontFamily: "var(--font-mono)" }}
                  >
                    {item.value}
                  </dd>
                </div>
              ))}
            </dl>
          </div>

          <div className="rounded-2xl bg-[#0C1017] border border-white/[0.08] p-6">
            <h2 className="text-lg font-semibold text-white mb-2" style={{ fontFamily: "var(--font-display)" }}>
              Tetapan IMRAN AI
            </h2>
            <p className="text-sm text-slate-400 leading-relaxed">
              Seni bina menggunakan antara muka penyedia modular (<span className="text-slate-200">AiProvider.kt</span> pada Android dan proksi <span className="text-slate-200">/api/ai/chat</span> pada pelayan) supaya penyedia AI boleh ditukar bila-bila masa tanpa menyimpan API Key dalam kod aplikasi.
            </p>
          </div>
        </aside>
      </div>
    </div>
  );
}

interface SettingToggleRowProps {
  title: string;
  desc: string;
  enabled: boolean;
  onToggle: () => void;
}

function SettingToggleRow({ title, desc, enabled, onToggle }: SettingToggleRowProps) {
  return (
    <button
      type="button"
      onClick={onToggle}
      className="tv-card w-full rounded-xl bg-[#0C1017] p-4 flex items-center justify-between gap-4 text-left cursor-pointer"
    >
      <div>
        <div className="text-sm font-semibold text-white">{title}</div>
        <div className="text-xs text-slate-400 mt-0.5">{desc}</div>
      </div>
      <div
        className="h-7 w-12 rounded-full p-1 transition-colors shrink-0 flex items-center"
        style={{
          backgroundColor: enabled ? "var(--tv-accent)" : "rgba(148,163,184,0.22)",
          justifyContent: enabled ? "flex-end" : "flex-start",
        }}
      >
        <div className="h-5 w-5 rounded-full bg-[#05070A]" />
      </div>
    </button>
  );
}
