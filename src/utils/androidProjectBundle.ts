import type { AndroidProjectFile, AndroidProjectPayload } from "../types/tvos";

const PROJECT_PREFIX = "../../android-project/ImranTVOS/";

// Bundled directly at build time so viewing source and downloading ZIP NEVER
// fails with HTML/JSON errors or proxy redirects on any host.
const MAIN_FILES = import.meta.glob(
  [
    "../../android-project/ImranTVOS/**/*",
    "!**/*.jpg",
    "!**/*.jpeg",
    "!**/*.png",
    "!**/*.webp",
    "!**/*.gif",
    "!**/*.ico",
  ],
  {
    query: "?raw",
    import: "default",
    eager: true,
  },
) as Record<string, string>;

const DOT_WORKFLOW_FILES = import.meta.glob(
  "../../android-project/ImranTVOS/.github/workflows/*",
  {
    query: "?raw",
    import: "default",
    eager: true,
  },
) as Record<string, string>;

function detectLanguage(filePath: string): string {
  const lower = filePath.toLowerCase();
  if (lower.endsWith(".kt") || lower.endsWith(".kts")) return "kotlin";
  if (lower.endsWith(".xml")) return "xml";
  if (lower.endsWith(".md")) return "markdown";
  if (lower.endsWith(".yml") || lower.endsWith(".yaml")) return "yaml";
  if (lower.endsWith(".pro") || lower.endsWith(".properties")) return "properties";
  if (lower.endsWith(".gradle")) return "gradle";
  return "text";
}

export function getBundledAndroidProject(): AndroidProjectPayload {
  const merged: Record<string, string> = {
    ...MAIN_FILES,
    ...DOT_WORKFLOW_FILES,
  };

  const encoder = new TextEncoder();
  const files: AndroidProjectFile[] = Object.entries(merged)
    .map(([rawPath, content]) => {
      const normalized = rawPath.startsWith(PROJECT_PREFIX)
        ? rawPath.slice(PROJECT_PREFIX.length)
        : rawPath.replace(/^.*android-project\/ImranTVOS\//, "");
      const text = typeof content === "string" ? content : String(content ?? "");
      return {
        path: normalized,
        language: detectLanguage(normalized),
        size: encoder.encode(text).length,
        content: text,
      };
    })
    .filter((f) => f.path.length > 0)
    .sort((a, b) => a.path.localeCompare(b.path));

  return {
    projectName: "ImranTVOS",
    targetDevice: "Tanix TX6 (Android 9 / API 28)",
    fileCount: files.length,
    totalBytes: files.reduce((sum, f) => sum + f.size, 0),
    files,
  };
}
