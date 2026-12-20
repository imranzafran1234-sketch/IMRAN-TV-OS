import "dotenv/config";
import express from "express";
import fs from "fs";
import path from "path";
import JSZip from "jszip";
import { GoogleGenAI } from "@google/genai";
import { fileURLToPath } from "url";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT || 3000);
const ANDROID_PROJECT_DIR = path.resolve(__dirname, "android-project", "ImranTVOS");
const DIST_DIR = path.resolve(__dirname, "dist");

const DEFAULT_MODEL = "gemini-helium";

const IMRAN_AI_SYSTEM_INSTRUCTION = [
  "Anda ialah IMRAN AI, pembantu suara dan teks terbina dalam bagi IMRAN HOME (IMRAN TV OS V1) pada Android TV Box Tanix TX6 (Android 9 / API 28, Allwinner H6, 4 teras ARM Cortex-A53, ARM Mali-T720 MP2, 4 GB RAM, 55.26 GB storan, resolusi 1920x1080).",
  "Sentiasa jawab dalam Bahasa Melayu yang jelas, padat, sopan dan mudah dibaca dari jarak jauh pada skrin televisyen (3–6 ayat atau senarai pendek berbullet yang kemas).",
  "Jangan sekali-kali mendakwa anda boleh mengubah partition sistem, bootloader, kernel, atau tetapan sistem Android tanpa kebenaran.",
  "Jangan pernah meminta atau mendedahkan sebarang API key kepada pengguna.",
].join(" ");

function createGeminiClient(): GoogleGenAI | null {
  const apiKey = process.env.GEMINI_API_KEY?.trim();
  if (!apiKey) {
    return null;
  }
  return new GoogleGenAI({
    apiKey,
    httpOptions: { headers: { "User-Agent": "aistudio-build" } },
  });
}

interface ProjectFileEntry {
  path: string;
  language: string;
  size: number;
  content: string;
}

function detectLanguage(filePath: string): string {
  const ext = path.extname(filePath).toLowerCase();
  if (ext === ".kt" || ext === ".kts") return "kotlin";
  if (ext === ".xml") return "xml";
  if (ext === ".md") return "markdown";
  if (ext === ".yml" || ext === ".yaml") return "yaml";
  if (ext === ".pro" || ext === ".properties") return "properties";
  if (ext === ".gradle") return "gradle";
  return "text";
}

function walkProjectFiles(baseDir: string, currentDir = baseDir): ProjectFileEntry[] {
  if (!fs.existsSync(currentDir)) return [];
  const entries = fs.readdirSync(currentDir, { withFileTypes: true });
  const results: ProjectFileEntry[] = [];

  for (const entry of entries) {
    const fullPath = path.join(currentDir, entry.name);
    if (entry.isDirectory()) {
      results.push(...walkProjectFiles(baseDir, fullPath));
    } else if (entry.isFile()) {
      const relativePath = path.relative(baseDir, fullPath).replace(/\\/g, "/");
      const content = fs.readFileSync(fullPath, "utf8");
      results.push({
        path: relativePath,
        language: detectLanguage(relativePath),
        size: Buffer.byteLength(content, "utf8"),
        content,
      });
    }
  }

  return results.sort((a, b) => a.path.localeCompare(b.path));
}

async function startServer() {
  const app = express();
  app.use(express.json({ limit: "1mb" }));

  // AI provider status (never leaks API key)
  app.get("/api/ai/status", (_req, res) => {
    const configured = Boolean(process.env.GEMINI_API_KEY?.trim());
    res.json({
      configured,
      provider: "Gemini API (Server Proxy)",
      model: DEFAULT_MODEL,
      swappableArchitecture: true,
    });
  });

  // IMRAN AI chat endpoint backed by @google/genai Interactions API
  app.post("/api/ai/chat", async (req, res) => {
    try {
      const { message, history } = req.body ?? {};
      const userMessage = typeof message === "string" ? message.trim() : "";

      if (!userMessage) {
        res.status(400).json({ error: "Sila masukkan soalan atau arahan untuk IMRAN AI." });
        return;
      }

      if (userMessage.length > 2000) {
        res.status(400).json({ error: "Mesej terlalu panjang. Had maksimum ialah 2,000 aksara." });
        return;
      }

      const ai = createGeminiClient();
      if (!ai) {
        res.status(503).json({
          error:
            "Perkhidmatan IMRAN AI belum dikonfigurasikan pada pelayan. Sila semak tetapan kunci API di panel Settings > Secrets.",
        });
        return;
      }

      const priorTurns = Array.isArray(history) ? history.slice(-8) : [];
      const inputBlocks: Array<
        | { type: "user_input"; content: Array<{ type: "text"; text: string }> }
        | { type: "model_output"; content: Array<{ type: "text"; text: string }> }
      > = [];

      for (const turn of priorTurns) {
        if (!turn || typeof turn.text !== "string" || !turn.text.trim()) continue;
        if (turn.role === "user") {
          inputBlocks.push({
            type: "user_input",
            content: [{ type: "text", text: turn.text.trim() }],
          });
        } else if (turn.role === "assistant") {
          inputBlocks.push({
            type: "model_output",
            content: [{ type: "text", text: turn.text.trim() }],
          });
        }
      }

      inputBlocks.push({
        type: "user_input",
        content: [{ type: "text", text: userMessage }],
      });

      const interaction = await ai.interactions.create({
        model: DEFAULT_MODEL,
        input: inputBlocks.length === 1 ? userMessage : inputBlocks,
        system_instruction: IMRAN_AI_SYSTEM_INSTRUCTION,
        generation_config: {
          thinking_level: "low",
        },
        store: false,
      });

      const reply = interaction.output_text?.trim();
      if (!reply) {
        res.status(502).json({
          error: "IMRAN AI tidak mengembalikan jawapan teks. Sila cuba semula sebentar lagi.",
        });
        return;
      }

      res.json({
        reply,
        provider: "Gemini API",
        model: DEFAULT_MODEL,
      });
    } catch (error: unknown) {
      const errObj = error as { status?: number; message?: string };
      const status = typeof errObj?.status === "number" ? errObj.status : 500;
      const rawMessage = errObj?.message || "Ralat tidak dijangka ketika menghubungi IMRAN AI.";

      console.error("IMRAN AI error:", status, rawMessage);

      if (status === 400 || status === 403 || /API_KEY_INVALID|PERMISSION_DENIED/i.test(rawMessage)) {
        res.status(status === 403 ? 403 : 400).json({
          error:
            "Kunci API Gemini tidak sah atau belum diberi kebenaran. Sila semak panel Settings > Secrets.",
        });
        return;
      }

      if (status === 429 || /RESOURCE_EXHAUSTED/i.test(rawMessage)) {
        res.status(429).json({
          error:
            "Had kuota API dicapai buat sementara waktu. Sila tunggu sebentar atau semak pelan kuota di panel Settings > Secrets.",
        });
        return;
      }

      res.status(502).json({
        error: "Gagal menghubungi pelayan IMRAN AI buat masa ini. Sila cuba semula.",
      });
    }
  });

  // Return all real native Android Studio Kotlin/Compose project files on disk
  app.get("/api/android-project/files", (_req, res) => {
    try {
      const files = walkProjectFiles(ANDROID_PROJECT_DIR);
      res.json({
        projectName: "ImranTVOS",
        targetDevice: "Tanix TX6 (Android 9 / API 28)",
        fileCount: files.length,
        totalBytes: files.reduce((sum, f) => sum + f.size, 0),
        files,
      });
    } catch (error) {
      console.error("Failed to read android project files:", error);
      res.status(500).json({ error: "Gagal membaca fail projek Android Studio." });
    }
  });

  // Download complete Android Studio project as a ready-to-open .zip archive
  app.get("/api/android-project/download", async (_req, res) => {
    try {
      const files = walkProjectFiles(ANDROID_PROJECT_DIR);
      if (files.length === 0) {
        res.status(404).json({ error: "Fail projek Android Studio tidak ditemui." });
        return;
      }

      const zip = new JSZip();
      const rootFolder = zip.folder("ImranTVOS");
      if (!rootFolder) {
        res.status(500).json({ error: "Gagal menyediakan arkib ZIP." });
        return;
      }

      for (const file of files) {
        rootFolder.file(file.path, file.content);
      }

      const buffer = await zip.generateAsync({
        type: "nodebuffer",
        compression: "DEFLATE",
        compressionOptions: { level: 6 },
      });

      res.setHeader("Content-Type", "application/zip");
      res.setHeader("Content-Disposition", 'attachment; filename="ImranTVOS-AndroidStudio-V1.zip"');
      res.setHeader("Content-Length", String(buffer.length));
      res.setHeader("X-Content-Type-Options", "nosniff");
      res.setHeader("Cache-Control", "no-store");
      res.send(buffer);
    } catch (error) {
      console.error("Failed to generate ZIP:", error);
      res.status(500).json({ error: "Gagal menjana fail ZIP projek Android Studio." });
    }
  });

  const isProd = process.env.NODE_ENV === "production";
  if (!isProd) {
    const { createServer: createViteServer } = await import("vite");
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: "spa",
    });
    app.use(vite.middlewares);
  } else {
    app.use(express.static(DIST_DIR));
    app.get("*", (_req, res) => {
      res.sendFile(path.join(DIST_DIR, "index.html"));
    });
  }

  app.listen(PORT, "0.0.0.0", () => {
    console.log(`IMRAN HOME server listening on http://localhost:${PORT}`);
  });
}

startServer().catch((err) => {
  console.error("Fatal server startup error:", err);
  process.exit(1);
});
