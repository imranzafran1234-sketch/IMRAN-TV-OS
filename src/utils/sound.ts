export type NavDirection = "left" | "right" | "up" | "down" | "neutral";

let audioCtx: AudioContext | null = null;
let lastMoveTime = 0;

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

  // Nada utama yang jelas & lembut seperti Smart TV moden
  const freqMap: Record<NavDirection, [number, number]> = {
    up: [560, 740],
    down: [460, 310],
    left: [470, 360],
    right: [510, 650],
    neutral: [520, 410],
  };
  const [startFreq, endFreq] = freqMap[direction];

  const mainOsc = ctx.createOscillator();
  const mainGain = ctx.createGain();
  mainOsc.type = "triangle";
  mainOsc.frequency.setValueAtTime(startFreq, now);
  mainOsc.frequency.exponentialRampToValueAtTime(endFreq, now + 0.068);
  mainGain.gain.setValueAtTime(0.001, now);
  mainGain.gain.linearRampToValueAtTime(0.22, now + 0.008);
  mainGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.088);
  mainOsc.connect(mainGain);
  mainGain.connect(ctx.destination);
  mainOsc.start(now);
  mainOsc.stop(now + 0.095);

  // Lapisan klik halus di awal supaya pergerakan terasa pantas & responsif
  const clickOsc = ctx.createOscillator();
  const clickGain = ctx.createGain();
  clickOsc.type = "sine";
  clickOsc.frequency.setValueAtTime(startFreq * 2, now);
  clickGain.gain.setValueAtTime(0.08, now);
  clickGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.025);
  clickOsc.connect(clickGain);
  clickGain.connect(ctx.destination);
  clickOsc.start(now);
  clickOsc.stop(now + 0.03);
}

export function playNavMove(enabled: boolean, direction: NavDirection = "neutral"): void {
  if (!enabled) return;
  const nowMs = typeof performance !== "undefined" ? performance.now() : Date.now();
  if (nowMs - lastMoveTime < 38) return;
  lastMoveTime = nowMs;

  try {
    const ctx = getContext();
    if (!ctx) return;
    if (ctx.state === "suspended") {
      void ctx
        .resume()
        .then(() => {
          triggerMoveTone(ctx, direction);
        })
        .catch(() => undefined);
      return;
    }
    triggerMoveTone(ctx, direction);
  } catch {
    // Abaikan jika pelayar menyekat autoplay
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
  osc.frequency.setValueAtTime(440, now);
  osc.frequency.exponentialRampToValueAtTime(720, now + 0.085);
  gain.gain.setValueAtTime(0.001, now);
  gain.gain.linearRampToValueAtTime(0.2, now + 0.01);
  gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.12);
  osc.connect(gain);
  gain.connect(ctx.destination);
  osc.start(now);
  osc.stop(now + 0.125);
}

export function playConfirmTone(enabled: boolean): void {
  if (!enabled) return;
  try {
    const ctx = getContext();
    if (!ctx) return;
    if (ctx.state === "suspended") {
      void ctx
        .resume()
        .then(() => {
          triggerConfirmTone(ctx);
        })
        .catch(() => undefined);
      return;
    }
    triggerConfirmTone(ctx);
  } catch {
    // Abaikan ralat audio
  }
}
