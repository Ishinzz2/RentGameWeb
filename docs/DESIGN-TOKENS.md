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

---

## 7. Token permukaan & border v2 (`layout-v2.css`)

Lapisan v2 mengganti permukaan kaca transparan dengan permukaan solid supaya teks
memiliki latar yang pasti. Nilai di bawah diambil langsung dari `tokens.css`.

| Token | Terang | Gelap |
|---|---|---|
| `--nb-surface-0` (latar halaman) | `#f4f6fb` | `#0b0e21` |
| `--nb-surface-1` (panel/kartu) | `#ffffff` | `#11142c` |
| `--nb-surface-2` (isi tenang) | `#f7f9fc` | `#171b38` |
| `--nb-border` | `#e4e9f2` | `#262b4a` |
| `--nb-border-strong` | `#cfd7e6` | `#333a63` |
| `--nb-text-muted` | `#5b6b82` | `#a8b3d0` |
| `--nb-id` (teks ID monospace) | `#0369a1` | `#7dd3fc` |

### Aksen

| Token | Terang | Gelap |
|---|---|---|
| `--nb-accent` | `#6c4bff` | `#7c5cff` |
| `--nb-accent-hover` | `#5b3aef` | `#8d71ff` |
| `--nb-accent-soft` | `#eeebff` | `rgba(124,92,255,0.18)` |
| `--nb-accent-ink` | `#4a2fd0` | `#cbc2ff` |

Catatan kontras (diukur, bukan diasumsikan):

- Tombol primary tema gelap memakai `#6d4df0` (**5.29:1** dengan teks putih), bukan
  `--nb-accent` `#7c5cff` yang hanya **4.35:1**.
- Monogram "NB" memakai gradien `--nb-accent` → `--nb-accent-ink`
  (**5.14:1** dan **8.05:1**), bukan violet→cyan mockup yang jatuh ke **2.77:1**.
- `.text-danger` dipetakan ke `#be123c` di tema terang (**6.29:1**); `#e11d48` bawaan
  Bootstrap hanya **4.34:1**.

### Badge status (pasangan tinta/latar solid)

Latar transparan membuat kontras bergantung pada isi di belakangnya (pernah jatuh ke
**3.1:1**). Karena itu badge memakai pasangan eksplisit:

| Status | `-ink` | `-bg` | `-bd` | Kontras |
|---|---|---|---|---|
| success | `#065f46` | `#d1fae5` | `#a7f3d0` | **6.78:1** |
| info | `#1e40af` | `#dbeafe` | `#bfdbfe` | **7.15:1** |
| warning | `#92400e` | `#fef3c7` | `#fde68a` | **6.37:1** |
| danger | `#9f1239` | `#ffe4e6` | `#fecdd3` | **6.68:1** |

---

## 8. Skala kontrol kanonik (`controls.css`)

`controls.css` adalah **pemilik tunggal** geometri tombol, chip, segmented, view toggle,
dan ikon. Semua nilai lewat token `--nb-ctl-*`; jangan menulis px langsung.

| Token | Nilai | Dipakai |
|---|---|---|
| `--nb-ctl-h-sm` / `-md` / `-lg` | `32px` / `40px` / `44px` | tinggi kontrol |
| `--nb-ctl-r-sm` / `-md` / `-lg` | `8px` / `10px` / `12px` | radius kontrol |
| `--nb-ctl-px-sm` / `-md` / `-lg` | `12px` / `16px` / `20px` | padding horizontal |
| `--nb-ctl-fs-sm` / `-md` / `-lg` | `0.78rem` / `0.85rem` / `0.9rem` | ukuran font |
| `--nb-ctl-gap` | `8px` | jarak ikon→label tombol & kartu peran |
| `--nb-ctl-gap-nav` | `12px` | jarak ikon→label nav sidebar |
| `--nb-ctl-gap-chip` | `8px` | chip/segmented/toggle |
| `--nb-ctl-stroke` | `1.7` | `stroke-width` seluruh ikon (viewBox 24) |
| `--nb-ctl-h-group` | `36px` | tinggi grup kontrol |

Tangga ukuran ikon: **14** tombol `sm`/chip · **16** tombol `md` ·
**18** nav + `.nb-icon-btn` + kartu peran · **20** tab mobile/KPI ·
**30** ilustrasi state error.

### Baris aksi

`flex-direction: row-reverse` + `justify-content: flex-start`. DOM tetap "aksi utama
dulu" (urutan baca/fokus alami), tetapi aksi utama tampil **paling kanan**. Memakai
`row` + `flex-end` menaruh aksi utama di kiri — cacat ini pernah lolos dan terukur.

### Shadow

| Token | Nilai (terang) |
|---|---|
| `--nb-shadow-xs` | `0 1px 2px rgba(15,23,42,0.06)` |
| `--nb-shadow-sm` | `0 1px 3px rgba(15,23,42,0.08), 0 1px 2px rgba(15,23,42,0.04)` |
| `--nb-shadow-md` | `0 4px 16px rgba(15,23,42,0.10)` |

---

## 9. Lapisan CSS dan kepemilikannya

| Berkas | Baris | Peran | Boleh menambah komponen baru? |
|---|---|---|---|
| `main.css` | 51 | Entry `@layer` + `@theme` + `@source` | tidak |
| `tokens.css` | 267 | Semua token `--nb-*` | ya (token saja) |
| `glass.css` | 114 | Material kaca + fallback `@supports` | tidak |
| `components.css` | 1.962 | Badge, tabel, panel, kartu, drawer, cetak A4 | ya |
| `layout-v2.css` | 1.074 | Permukaan v2, KPI, tabel, kerangka, panel detail | tidak (hanya menimpa) |
| `sidebar-floating.css` | 317 | **Pemilik tunggal** `.nb-sidebar`/`.nb-nav`/`.nb-main` (statis 248 px) | tidak |
| `controls.css` | 484 | **Pemilik tunggal** geometri kontrol, ikon, varian chip (`--vip`) | tidak |
| `animasi.css` | 316 | Keyframes + `prefers-reduced-motion` | tidak |

Urutan `@import` di `main.css` adalah kontrak: `theme → base → bootstrap →
components → utilities`. `sidebar-floating.css` dan `controls.css` dimuat **setelah**
`layout-v2.css` agar menang tanpa `!important`.

