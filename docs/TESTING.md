# TESTING — Uji Otomatis & CI

Bagian ini dipindahkan dari `CONTRIBUTING.md` §5.7.

---

### 5.7 Pengujian Otomatis dan CI

Dua lapis verifikasi, keduanya wajib lulus sebelum pekerjaan dianggap selesai.

### Uji unit & slice (JUnit 5 + MockMvc)

| Modul | Cakupan | Jumlah |
|---|---|---|
| `core` | `Format`, `Konstanta`, `Perhitungan` (murni, tanpa Spring) | 19 test |
| `app` | 11 controller lewat `MockMvcBuilders.standaloneSetup` + Mockito | 59 test |

Aturan yang mengikat:

- **Test `app` tidak menyentuh database.** Semua service di-mock; tidak ada `@SpringBootTest`
  yang menyalakan DataSource. Test yang butuh DB nyata **harus** memakai service container
  (Testcontainers) dan tidak boleh dijalankan di job CI saat ini.
- **`MockMvcBuilders.standaloneSetup(...)` wajib dipasangi `setViewResolvers()`.** Tanpa
  resolver, view name seperti `revenue` dianggap URL dan Spring melempar
  `Circular view path [revenue]`. Jangan menghapus baris itu saat menulis test baru.
- **Validator dipasang eksplisit** (`LocalValidatorFactoryBean` + `afterPropertiesSet()`)
  pada controller yang memakai `@Valid`, supaya anotasi pada DTO benar-benar dijalankan.
- **Assertion mengikuti perilaku nyata controller.** Contoh: penolakan aturan bisnis memakai
  `hasil.reject("global", pesan)` → periksa `model().attributeHasErrors("form")`, **bukan**
  `attributeHasFieldErrors("form", "idJaminan")`.
- Perintah: `mvn -B -pl app -am test` dari `backend/`. Flag `-am` **wajib** — tanpa itu modul
  `core` tidak ikut dibangun dan kompilasi gagal.

### Pipeline CI (`.github/workflows/ci.yml`)

Dua job paralel, keduanya di `ubuntu-latest`:

| Job | Perintah | Cakupan |
|---|---|---|
| `backend` | `mvn -B --no-transfer-progress verify` | kompilasi + 62 test JUnit |
| `frontend` | `npm ci` → `npm run verify` | ESLint + Stylelint + build aset |

Aturan yang mengikat:

- **CI memakai Maven dari `setup-java`, bukan `./mvnw`.** Wrapper di repo ini rusak (tidak
  bisa mengunduh distribusi 3.10.2); memperbaikinya terpisah dari pipeline.
- **`npm ci` (bukan `npm install`)** supaya `package-lock.json` adalah sumber kebenaran versi.
- **Artefak hasil build tidak di-commit ulang oleh CI** — job hanya membuktikan
  `npm run build` selesai tanpa error.
- Trigger: push ke `main` dan `feat/**`, pull request ke `main`.

---
