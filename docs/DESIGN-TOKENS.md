# Design Tokens — Neon Booth

Seluruh nilai di bawah **diektrak dari file desain**, bukan dikarang. Dua sumber:

| Sumber | Tema | Cara ekstraksi |
|---|---|---|
| `figma.figcraft` | **Terang** (default aplikasi) | FigCraft MCP: `variable.list`, `style.list`, `get_node` |
| `hasil warna-warni figma.fig` | **Gelap** (mode alternatif) | FigCraft MCP: `get_node`, `open_file` |

Pemetaan ke kode: `frontend/src/styles/tokens.css` (variabel CSS `--nb-*`).
Tema gelap aktif lewat atribut `data-theme="dark"` pada `<html>`.

---

## 1. Warna

### Latar

| Token | Terang | Gelap | Sumber |
|---|---|---|---|
| `--nb-bg-deep` | `#EEF2FA` | `#0E1030` | variable `bg/deep` / frame `Admin/Dashboard/Desktop` |
| `--nb-bg-canvas` | `#F4F7FC` | `#090B22` | variable `bg/canvas` / background page |

### Aksen

| Token | Terang | Gelap | Sumber |
|---|---|---|---|
| `--nb-glow-violet` | `#6C4BFF` | `#6C4BFF` | style `glow/violet` |
| `--nb-glow-cyan` | `#0EA5E9` | `#27D3E6` | style `glow/cyan` (terang diambil dari blob `#7DD3FC` + teks `#0284C7`) |
| `--nb-glow-coral` | `#F97316` | `#FF7A59` | style `glow/coral` (terang dari blob `#FDBA74`) |

### Teks

| Token | Terang | Gelap |
|---|---|---|
| `--nb-text-hi` | `#0F172A` | `#FFFFFF` |
| `--nb-text-mid` | `#475569` | `#C9CDF2` |
| `--nb-text-inverse` | `#FFFFFF` | `#0E1030` |

### Status (terikat ENUM database)

| Token | Terang | Gelap | Nilai ENUM |
|---|---|---|---|
| `--nb-status-success` | `#059669` | `#3DDC97` | `Tersedia`, `Selesai`, `Dikembalikan` |
| `--nb-status-info` | `#2563EB` | `#5AA9FF` | `Menunggu` |
| `--nb-status-warning` | `#D97706` | `#FFB547` | `Dipakai`, `Berjalan`, `Ditahan` |
| `--nb-status-danger` | `#E11D48` | `#FF5C6C` | `Maintenance`, `Batal`, `Disita/Hangus` |

Aturan desain: badge = **pill kaca + titik warna + teks**; bukan teks berwarna di atas kaca.

---

## 2. Material kaca

| Token | Terang (alpha) | Gelap (alpha) | Blur | Radius |
|---|---|---|---|---|
| `--nb-glass-card` | putih 72% | putih 14% | 20px | 24px |
| `--nb-glass-panel` | putih 80% | putih 18% | 22px | 28px |
| `--nb-glass-sidebar` | putih 78% | `#0E1030` 45% | 24px | 36px |
| `--nb-glass-modal` | putih 92% | `#141740` 50% | 24px | 28px |
| `--nb-glass-input` | putih 60% | putih 10% | 16px | 14px |
| `--nb-glass-solid` | putih 96% | `#0E1030` 92% | — | — |

Border: `rgba(148,163,184,0.20)` (terang) / `rgba(255,255,255,0.20)` (gelap).
Scrim modal: `rgba(15,23,42,0.30)` (terang) / `rgba(0,0,0,0.40)` (gelap).

---

## 3. Jarak dan radius

Jarak: `4 · 8 · 12 · 16 · 24 · 32 · 48` (px).
Radius: `sm 12 · input 14 · button 16 · nested 18 · card 24 · panel 28 · sidebar 36 · pill 999`.
Sidebar: margin `24`, collapsed `72`, expanded `248`.

---

## 4. Tipografi

| Peran | Font | Ukuran | Tracking | Line-height |
|---|---|---|---|---|
| Display | Outfit SemiBold | 32 / 24 / 20 | −2% / −2% / −1.5% | 38 / 30 / 26 |
| Title / Body | Instrument Sans | 16 SemiBold / 16 / 14 / 14 Medium / 12 Medium | 0 / 0 / 0 / +1% | 22 / 24 / 20 / 20 / 16 |
| Data | JetBrains Mono | 32 / 24 / 14 / 12 | −2% / −1% / 0 / +2% | 38 / 30 / 20 / 16 |

Font **self-hosted** di `frontend/assets/fonts/` (`.woff2` variable, subset latin) →
disalin ke `backend/app/src/main/resources/static/assets/fonts/` oleh `npm run build`.
Tidak ada CDN: workdir tetap portabel.

---

## 5. Motion

| Token | Nilai | Padanan CSS |
|---|---|---|
| press | 100 ms | `transform: scale(0.97)` |
| hover | 150 ms | background/color transition |
| fade | 200 ms | opacity |
| page | 320 ms | transisi sidebar/panel, `cubic-bezier(.22,1,.36,1)` |
| toast in/out | 300 / 200 ms | geser 24px + opacity |
| skeleton | 1200 ms | shimmer loop |
| spring default | mass 1, stiffness 300, damping 35 | tanpa pantulan |
| spring momentum | damping 28 | hanya drawer/bottom sheet |

Semua transisi dimatikan oleh `prefers-reduced-motion: reduce`
(`components.css`), dan transparansi dimatikan oleh
`prefers-reduced-transparency: reduce` (`glass.css`).

---

## 6. Urutan cascade CSS (kontrak, jangan diubah tanpa uji)

```
@layer theme, base, bootstrap, components, utilities;
```

- `bootstrap` — hasil kompilasi Sass (`$enable-important-utilities: false`,
  `!important` turun dari 1.716 → 66 sehingga tidak menimpa utilitas Tailwind)
- `components` — token Neon Booth, material kaca, komponen `.nb-*`
- `utilities` — Tailwind, menang atas keduanya

Bukti pengukuran urutan ini ada di `docs/ARCHITECTURE.md` §4.
