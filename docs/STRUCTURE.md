# STRUKTUR — Folder & Kepemilikan

Bagian ini dipindahkan dari `CONTRIBUTING.md` §2 agar panduan kontribusi tetap ringkas.
Struktur teknis per berkas ada di [`CODEBASE-MAP.md`](CODEBASE-MAP.md).

---

## 2. Struktur Folder

```
RentGameWeb/
├─ backend/                     ← Maven multi-module (parent + 2 modul)
│  ├─ pom.xml                   POM induk (packaging: pom, modules: core, app)
│  ├─ mvnw / mvnw.cmd           Maven Wrapper — RUSAK di repo ini, jangan dipakai
│  │                            (gagal mengunduh distribusi; pakai Maven lokal/CI)
│  ├─ core/                     MODUL DOMAIN — tidak tahu HTTP/Thymeleaf
│  │  └─ src/main/java/id/ac/rentgame/core/
│  │     ├─ domain/             6 entity JPA = 6 tabel kanonik
│  │     ├─ repository/         Spring Data JPA (JOIN FETCH untuk relasi)
│  │     ├─ service/            baca (read-only) + tulis (transaksi CRUD)
│  │     ├─ dto/                Form* (binding + validasi Bean Validation)
│  │     └─ support/            Konstanta, Format, Perhitungan, AturanBisnisException
│  └─ app/                      MODUL PRESENTASI — aplikasi yang dijalankan
│     └─ src/main/
│        ├─ java/id/ac/rentgame/app/
│        │  ├─ RentGameApplication.java
│        │  └─ web/             controller per modul halaman
│        └─ resources/
│           ├─ application.yml
│           ├─ templates/       Thymeleaf (satu file per halaman + fragments/)
│           └─ static/assets/   HASIL BUILD — jangan disunting manual
├─ frontend/                    ← sumber gaya (single source of truth)
│  ├─ package.json              skrip build + devDependency
│  ├─ src/styles/
│  │  ├─ bootstrap.scss         Bootstrap dari Sass ($enable-important-utilities: false)
│  │  ├─ main.css               entry: urutan @layer + @theme + @source
│  │  ├─ tokens.css             token Neon Booth (terang + [data-theme="dark"])
│  │  ├─ glass.css              material kaca + fallback aksesibilitas
│  │  ├─ components.css         sidebar, badge, tabel, KPI, gauge, cetak
│  │  └─ fonts.css              @font-face font lokal
│  ├─ assets/fonts/             .woff2 (Outfit, Instrument Sans, JetBrains Mono)
│  ├─ assets/js/app.js          interaksi: tema, sidebar, hitung mundur
│  └─ scripts/sync.mjs          salin hasil build → backend static
├─ database/
│  ├─ 01-schema.sql             DDL kanonik + 3 trigger (SUMBER KEBENARAN SKEMA)
│  └─ 02-seed.sql               seed Dataset v2 + catatan kelengkapan
├─ docs/                        INDEX (peta baca agent), STATE-OF-BUILD, ROUTES-AND-UI,
│                              CODEBASE-MAP, ARCHITECTURE, DESIGN-TOKENS, RUNBOOK,
│                              SCHEMA-NOTES, SEED-NOTES
├─ figma JAVA/                  spesifikasi asli (READ-ONLY, jangan diubah)
├─ figma.figcraft               file desain tema terang (tidak di-commit)
└─ hasil warna-warni figma.fig  file desain tema gelap (tidak di-commit)
```

### Aturan kepemilikan folder (siapa boleh mengubah apa)

| Folder | Boleh diubah | Catatan |
|---|---|---|
| `frontend/src/**`, `frontend/assets/**` | Ya | Satu-satunya tempat menulis CSS/JS |
| `backend/app/src/main/resources/static/**` | **Tidak** | Hasil `npm run build`; akan tertimpa |
| `backend/core/**` | Ya | Domain/repository/service |
| `backend/app/**/web/**`, `templates/**` | Ya | Controller + view |
| `database/01-schema.sql` | Hati-hati | Perubahan skema wajib memperbarui `SCHEMA-NOTES.md` |
| `figma JAVA/**` | **Tidak** | Sumber spesifikasi read-only |
| `*.fig`, `*.figcraft` | **Tidak** | Di-ignore git; dibaca via FigCraft MCP |

---
