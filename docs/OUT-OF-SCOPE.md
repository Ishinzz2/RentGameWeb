# OUT-OF-SCOPE — Batasan Cakupan

Bagian ini dipindahkan dari `CONTRIBUTING.md` §7.

---

## 7. Batasan Cakupan (Out of Scope)

Hal berikut **tidak boleh** dibuat walau terasa berguna:

- Login/autentikasi sungguhan, role-based access control, kata sandi/OTP. (Portal Member
  M0 pada §5.6 **bukan** autentikasi: hanya pencocokan `id_member` + `no_hp`, sesuai desain.)
- Payment gateway, notifikasi WhatsApp/email/OTP.
- Pengantaran unit, kurir, GPS/pelacakan.
- Unggah foto KTP / foto kondisi unit, tanda tangan digital.
- Denda kerusakan terpisah atau potongan deposit parsial (kerusakan ditangani lewat
  `status_jaminan = 'Disita/Hangus'`).
- Tarif harian terpisah untuk Bawa Pulang.
- Input manual untuk nilai turunan.

Jika ada kebutuhan yang tidak tercantum di ERD v2 maupun Sub-PRD: **laporkan dulu**,
jangan dibuat.

---
