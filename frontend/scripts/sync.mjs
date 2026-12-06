// ============================================================================
// Sinkronisasi aset hasil build ke resource statis Spring Boot
// ----------------------------------------------------------------------------
// Tujuan: aset tetap PORTABEL di dalam workdir (tanpa CDN) dan hanya ada SATU
// sumber kebenaran (frontend/). Jangan menyunting berkas di
// backend/app/src/main/resources/static/assets/ secara manual.
// ============================================================================
import { mkdir, copyFile, readdir } from "node:fs/promises";
import { existsSync } from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const root = path.resolve(here, "..");
const repo = path.resolve(root, "..");
const staticDir = path.join(repo, "backend", "app", "src", "main", "resources", "static");

async function copyDir(from, to) {
  if (!existsSync(from)) return 0;
  await mkdir(to, { recursive: true });
  let n = 0;
  for (const entry of await readdir(from, { withFileTypes: true })) {
    const src = path.join(from, entry.name);
    const dst = path.join(to, entry.name);
    if (entry.isDirectory()) n += await copyDir(src, path.join(dst));
    else { await copyFile(src, dst); n += 1; }
  }
  return n;
}

const cssOut = path.join(staticDir, "assets", "css");
await mkdir(cssOut, { recursive: true });
await copyFile(path.join(root, ".build", "main.css"), path.join(cssOut, "app.css"));

const fonts = await copyDir(path.join(root, "assets", "fonts"), path.join(staticDir, "assets", "fonts"));

// Bootstrap JS bundle ikut di-vendor agar tidak bergantung CDN.
const vendor = path.join(staticDir, "assets", "vendor");
await mkdir(vendor, { recursive: true });
await copyFile(
  path.join(root, "node_modules", "bootstrap", "dist", "js", "bootstrap.bundle.min.js"),
  path.join(vendor, "bootstrap.bundle.min.js")
);

// Skrip interaksi (tema, sidebar, hitung mundur) — sumber ada di frontend/assets/js.
const jsOut = path.join(staticDir, "assets", "js");
await mkdir(jsOut, { recursive: true });
await copyFile(path.join(root, "assets", "js", "app.js"), path.join(jsOut, "app.js"));

console.log(`[sync] app.css + ${fonts} berkas font + app.js + bootstrap.bundle.min.js -> ${staticDir}`);
