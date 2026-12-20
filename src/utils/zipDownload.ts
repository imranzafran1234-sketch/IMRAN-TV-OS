import JSZip from "jszip";
import type { AndroidProjectFile } from "../types/tvos";

/**
 * Bina dan muat turun arkib ZIP projek Android Studio terus dalam pelayar
 * menggunakan JSZip + Blob URL (tanpa mengalih halaman ke URL muat turun pelayan).
 */
export async function downloadAndroidProjectZip(
  files: AndroidProjectFile[],
  filename = "ImranTVOS-AndroidStudio-V1.zip",
): Promise<void> {
  const zip = new JSZip();
  const root = zip.folder("ImranTVOS");
  if (!root) {
    throw new Error("Gagal menyediakan struktur arkib ZIP.");
  }

  for (const file of files) {
    root.file(file.path, file.content);
  }

  const blob = await zip.generateAsync({
    type: "blob",
    compression: "DEFLATE",
    compressionOptions: { level: 6 },
  });

  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = filename;
  anchor.rel = "noopener";
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  window.setTimeout(() => URL.revokeObjectURL(url), 1500);
}
