export type NavDirection = "left" | "right" | "up" | "down" | "neutral";

let audioCtx: AudioContext | null = null;
let lastMoveTime = 0;
const wavFallbackCache: Partial<Record<NavDirection, string>> = {};

const FREQ_MAP: Record<NavDirection, [number, number]> = {
  up: [590, 790],
  down: [440, 290],
  left: [450, 330],
  right: [520, 690],
  neutral: [510, 410],
};

function getContext(): AudioContext | null {
  if (typeof window === "undefined") return null;
  if (!audioCtx) {
    const AudioCtor =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtor) return null;
    audioCtx = new AudioCtor();
  }
  return audioCtx;
}

/**
 * Penjana WAV kecil dalam memori sebagai sandaran jika Web Audio disekat/tergantung.
 */
function getWavFallback(direction: NavDirection): string | null {
  if (typeof window === "undefined" || typeof btoa === "undefined") return null;
  const cached = wavFallbackCache[direction];
  if (cached) return cached;

  try {
    const sampleRate = 22050;
    const durationSec = 0.082;
    const numSamples = Math.floor(sampleRate * durationSec);
    const buffer = new ArrayBuffer(44 + numSamples * 2);
    const view = new DataView(buffer);

    const writeStr = (offset: number, s: string) => {
      for (let i = 0; i < s.length; i++) view.setUint8(offset + i, s.charCodeAt(i));
    };

    writeStr(0, "RIFF");
    view.setUint32(4, 36 + numSamples * 2, true);
    writeStr(8, "WAVE");
    writeStr(12, "fmt ");
    view.setUint32(16, 16, true);
    view.setUint16(20, 1, true);
    view.setUint16(22, 1, true);
    view.setUint32(24, sampleRate, true);
    view.setUint32(28, sampleRate * 2, true);
    view.setUint16(32, 2, true);
    view.setUint16(34, 16, true);
    writeStr(36, "data");
    view.setUint32(40, numSamples * 2, true);

    const [startFreq, endFreq] = FREQ_MAP[direction];
    let phase = 0;
    for (let i = 0; i < numSamples; i++) {
      const t = i / numSamples;
      const freq = startFreq + (endFreq - startFreq) * t;
      phase += (2 * Math.PI * freq) / sampleRate;
      const attack = Math.min(1, i / (sampleRate * 0.005));
      const decay = (1 - t) * (1 - t);
      const env = attack * decay;
      const wave = Math.sin(phase) * 0.74 + Math.sin(phase * 2) * 0.26;
      const sample = Math.max(-32767, Math.min(32767, Math.round(wave * env * 21000)));
      view.setInt16(44 + i * 2, sample, true);
    }

    const bytes = new Uint8Array(buffer);
    let binary = "";
    for (let i = 0; i < bytes.length; i++) binary += String.fromCharCode(bytes[i]);
    const url = `data:audio/wav;base64,${btoa(binary)}`;
    wavFallbackCache[direction] = url;
    return url;
  } catch {
    return null;
  }
}

function playWavFallback(direction: NavDirection): void {
  const url = getWavFallback(direction);
  if (!url) return;
  try {
    const audio = new Audio(url);
    audio.volume = 0.85;
    void audio.play().catch(() => undefined);
  } catch {
    // Abaikan jika pelayar menyekat autoplay
  }
}

/**
 * Buka kunci Web Audio API pada sentuhan/kekunci pertama supaya
 * bunyi navigasi kiri/kanan/atas/bawah sentiasa berbunyi dengan jelas.
 */
export function unlockNavAudio(): void {
  try {
    const ctx = getContext();
    if (ctx && ctx.state === "suspended") {
      void ctx.resume().catch(() => undefined);
    }
  } catch {
    // Abaikan jika pelayar menyekat audio
  }
}

function triggerMoveTone(ctx: AudioContext, direction: NavDirection): void {
  const now = ctx.currentTime;
  const [startFreq, endFreq] = FREQ_MAP[direction];

  const mainOsc = ctx.createOscillator();
  const mainGain = ctx.createGain();
  mainOsc.type = "triangle";
  mainOsc.frequency.setValueAtTime(startFreq, now);
  mainOsc.frequency.exponentialRampToValueAtTime(endFreq, now + 0.075);
  mainGain.gain.setValueAtTime(0.001, now);
  mainGain.gain.linearRampToValueAtTime(0.3, now + 0.006);
  mainGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.095);
  mainOsc.connect(mainGain);
  mainGain.connect(ctx.destination);
  mainOsc.start(now);
  mainOsc.stop(now + 0.1);

  const clickOsc = ctx.createOscillator();
  const clickGain = ctx.createGain();
  clickOsc.type = "sine";
  clickOsc.frequency.setValueAtTime(startFreq * 2, now);
  clickGain.gain.setValueAtTime(0.11, now);
  clickGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.028);
  clickOsc.connect(clickGain);
  clickGain.connect(ctx.destination);
  clickOsc.start(now);
  clickOsc.stop(now + 0.032);
}

export function playNavMove(enabled: boolean, direction: NavDirection = "neutral"): void {
  if (!enabled) return;
  const nowMs = typeof performance !== "undefined" ? performance.now() : Date.now();
  if (nowMs - lastMoveTime < 35) return;
  lastMoveTime = nowMs;

  try {
    const ctx = getContext();
    if (!ctx) {
      playWavFallback(direction);
      return;
    }
    if (ctx.state === "suspended") {
      void ctx
        .resume()
        .then(() => {
          triggerMoveTone(ctx, direction);
        })
        .catch(() => {
          playWavFallback(direction);
        });
      return;
    }
    triggerMoveTone(ctx, direction);
  } catch {
    playWavFallback(direction);
  }
}

export function playNavClick(enabled: boolean): void {
  playNavMove(enabled, "neutral");
}

function triggerConfirmTone(ctx: AudioContext): void {
  const now = ctx.currentTime;
  const osc = ctx.createOscillator();
  const gain = ctx.createGain();
  osc.type = "triangle";
  osc.frequency.setValueAtTime(460, now);
  osc.frequency.exponentialRampToValueAtTime(760, now + 0.09);
  gain.gain.setValueAtTime(0.001, now);
  gain.gain.linearRampToValueAtTime(0.24, now + 0.008);
  gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.13);
  osc.connect(gain);
  gain.connect(ctx.destination);
  osc.start(now);
  osc.stop(now + 0.135);
}

export function playConfirmTone(enabled: boolean): void {
  if (!enabled) return;
  try {
    const ctx = getContext();
    if (!ctx) {
      playWavFallback("right");
      return;
    }
    if (ctx.state === "suspended") {
      void ctx
        .resume()
        .then(() => {
          triggerConfirmTone(ctx);
        })
        .catch(() => {
          playWavFallback("right");
        });
      return;
    }
    triggerConfirmTone(ctx);
  } catch {
    playWavFallback("right");
  }
}
