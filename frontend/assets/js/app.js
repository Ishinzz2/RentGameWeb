/* ============================================================================
   RentGameWeb — perilaku antarmuka (vanilla ES2015+, tanpa framework)
   ----------------------------------------------------------------------------
   Semua perilaku diikat ke atribut data-* yang dipasang template Thymeleaf,
   sehingga tidak ada selector kelas yang dipakai sebagai kontrak JS.

   Kontrak atribut:
     data-aksi="tema" | "cetak" | "sidebar"
     data-batas="ISO"                 hitung mundur sisa waktu sesi
     data-cari / data-cari-info       saring baris tabel di halaman aktif
     data-bilik-toggle                Grid | Tabel
     data-tab-unit / data-bilik-status, data-filter-tipe
     data-jaminan-jenis, data-jaminan-field="identitas|deposit"
     data-tambah-durasi="12|24"       chip perpanjangan
     data-sheet-buka / data-sheet-tutup
     data-tab-booking                 tab status Booking Saya
     data-toast="ms" / data-toast-tutup
   ========================================================================== */
(function () {
  "use strict";

  /* ------------------------------------------------------------------ util --- */
  const AKAR = document.documentElement;
  const KUNCI_TEMA = "nb-tema";
  const MEDIA_MOBILE = "(max-width: 992px)";

  const diMobile = () => window.matchMedia(MEDIA_MOBILE).matches;

  /** localStorage bisa melempar di mode privat — jangan sampai mematikan skrip. */
  function bacaSimpanan(kunci) {
    try { return window.localStorage.getItem(kunci); } catch (e) { return null; }
  }
  function tulisSimpanan(kunci, nilai) {
    try { window.localStorage.setItem(kunci, nilai); } catch (e) { /* abaikan */ }
  }

  function duaAngka(n) { return (n < 10 ? "0" : "") + n; }

  /* ------------------------------------------------------------------ tema --- */
  /* Portal member punya DUA tombol tema (sidebar desktop + tab mobilebar),
     jadi seluruh pemicu harus disinkronkan, bukan hanya yang pertama. */
  const semuaTombolTema = () => document.querySelectorAll("[data-aksi='tema']");

  function terapkanTema(tema) {
    AKAR.setAttribute("data-theme", tema);
    tulisSimpanan(KUNCI_TEMA, tema);
    semuaTombolTema().forEach((tombol) => {
      tombol.setAttribute("aria-pressed", tema === "dark" ? "true" : "false");
      tombol.setAttribute("title", tema === "dark" ? "Aktifkan tema terang" : "Aktifkan tema gelap");
    });
  }

  function temaAwal() {
    const disimpan = bacaSimpanan(KUNCI_TEMA);
    return disimpan === "dark" || disimpan === "light" ? disimpan : "light";
  }

  terapkanTema(temaAwal());

  function balikTema() {
    terapkanTema(AKAR.getAttribute("data-theme") === "dark" ? "light" : "dark");
  }

  /* --------------------------------------------------------------- sidebar --- */
  /* v3: floating/rail/pin DIBATALKAN. Sidebar desktop selalu tampil 264 px,
     jadi tombol topbar hanya bermakna di mobile (drawer). Tidak ada localStorage
     untuk sidebar lagi. */
  const tombolSidebar = () => document.querySelector("[data-aksi='sidebar']");

  function sinkronTombolSidebar() {
    const tombol = tombolSidebar();
    if (!tombol) return;
    const terbuka = document.body.classList.contains("sidebar-open");
    tombol.setAttribute("aria-expanded", terbuka ? "true" : "false");
    // Di desktop sidebar tidak bisa ditutup -> tombol disembunyikan lewat CSS
    // (controls.css: [data-aksi='sidebar'] hanya tampil di <= 992 px).
    tombol.setAttribute("aria-pressed", terbuka ? "true" : "false");
  }

  function alihkanSidebar() {
    if (!diMobile()) return;              // desktop: tidak ada yang perlu diubah
    document.body.classList.toggle("sidebar-open");
    sinkronTombolSidebar();
  }

  sinkronTombolSidebar();

  /* ----------------------------------------------------------------- toast --- */
  function tutupToast(el) {
    if (!el || el.classList.contains("nb-toast--keluar")) return;
    el.classList.remove("nb-toast--masuk");
    el.classList.add("nb-toast--keluar");
    window.setTimeout(() => el.remove(), 200);
  }

  function pasangToast() {
    document.querySelectorAll("[data-toast]").forEach((el) => {
      const mentah = parseInt(el.getAttribute("data-toast"), 10);
      const jeda = Number.isNaN(mentah) || mentah <= 0 ? 3000 : mentah;
      window.setTimeout(() => tutupToast(el), jeda);
    });
  }

  /* ------------------------------------------------------------ hitung mundur --- */
  function perbaruiHitungMundur() {
    const simpul = document.querySelectorAll("[data-batas]");
    if (!simpul.length) return;
    const sekarang = Date.now();

    simpul.forEach((el) => {
      const mentah = el.getAttribute("data-batas");
      if (!mentah) return;
      const batas = new Date(mentah);
      if (Number.isNaN(batas.getTime())) return;

      const selisihMenit = Math.round((batas.getTime() - sekarang) / 60000);
      const abs = Math.abs(selisihMenit);
      const jam = Math.floor(abs / 60);
      const menit = abs % 60;

      if (selisihMenit < 0) {
        el.textContent = `Terlambat +${jam} j ${menit} m`;
        el.classList.add("text-danger");
      } else {
        el.textContent = `${duaAngka(jam)}:${duaAngka(menit)}:00`;
        el.classList.remove("text-danger");
      }
    });
  }

  /* ------------------------------------------------------------- pencarian --- */
  function pasangPencarian() {
    const kotak = document.querySelector("[data-cari]");
    if (!kotak) return;

    kotak.addEventListener("input", () => {
      const kata = kotak.value.trim().toLowerCase();
      const baris = document.querySelectorAll(".nb-table tbody tr");
      let tampil = 0;

      baris.forEach((tr) => {
        if (tr.querySelector(".nb-empty")) return;
        const cocok = kata === "" || tr.textContent.toLowerCase().includes(kata);
        tr.hidden = !cocok;
        if (cocok) tampil += 1;
      });

      const info = document.querySelector("[data-cari-info]");
      if (info) {
        info.hidden = kata === "";
        info.textContent = `${tampil} baris cocok dengan "${kotak.value.trim()}"`;
      }
    });
  }

  /* -------------------------------------------------------- unit / grid bilik --- */
  function pasangBilik() {
    const tombol = document.querySelectorAll("[data-bilik-toggle]");
    tombol.forEach((btn) => {
      btn.addEventListener("click", () => {
        tombol.forEach((lain) => lain.classList.remove("is-active"));
        btn.classList.add("is-active");
        document.body.setAttribute("data-bilik-view", btn.getAttribute("data-bilik-toggle"));
      });
    });

    const kartu = document.querySelectorAll(".nb-booth[data-status]");
    const baris = document.querySelectorAll(".nb-table tbody tr[data-status]");
    const tabStatus = document.querySelectorAll("[data-tab-unit], [data-bilik-status]");
    const filterTipe = document.querySelector("[data-filter-tipe]");
    if (!kartu.length && !baris.length) return;

    let statusAktif = "Semua";

    const cocok = (el, tipe) => {
      const okStatus = statusAktif === "Semua" || el.getAttribute("data-status") === statusAktif;
      const okTipe = tipe === "" || el.getAttribute("data-tipe") === tipe;
      return okStatus && okTipe;
    };

    const terapkan = () => {
      const tipe = filterTipe ? filterTipe.value : "";
      kartu.forEach((el) => { el.hidden = !cocok(el, tipe); });
      baris.forEach((el) => { el.hidden = !cocok(el, tipe); });
    };

    tabStatus.forEach((tab) => {
      tab.addEventListener("click", () => {
        tabStatus.forEach((lain) => lain.classList.remove("is-active"));
        tab.classList.add("is-active");
        statusAktif = tab.getAttribute("data-tab-unit") || tab.getAttribute("data-bilik-status");
        terapkan();
      });
    });

    if (filterTipe) filterTipe.addEventListener("change", terapkan);
  }

  /* ---------------------------------------------------------------- jaminan --- */
  function pasangJaminan() {
    const pilih = document.querySelector("[data-jaminan-jenis]");
    if (!pilih) return;

    const fieldIdentitas = document.querySelector('[data-jaminan-field="identitas"]');
    const fieldDeposit = document.querySelector('[data-jaminan-field="deposit"]');
    const inputIdentitas = document.querySelector("#nomorIdentitas");
    const inputDeposit = document.querySelector("#nominalDeposit");

    const terapkan = () => {
      const deposit = pilih.value === "Deposit Tunai";

      if (fieldIdentitas) fieldIdentitas.hidden = deposit;
      if (fieldDeposit) fieldDeposit.hidden = !deposit;

      if (inputIdentitas) {
        inputIdentitas.required = !deposit;
        if (deposit) inputIdentitas.value = "";
      }
      if (inputDeposit) {
        inputDeposit.required = deposit;
        if (!deposit) inputDeposit.value = "";
      }
    };

    pilih.addEventListener("change", terapkan);
    terapkan();
  }

  /* ------------------------------------------------------------ perpanjangan --- */
  function pasangTambahDurasi() {
    const tombol = document.querySelectorAll("[data-tambah-durasi]");
    if (!tombol.length) return;

    const input = document.querySelector("#tambahanDurasi");
    if (!input) return;

    tombol.forEach((btn) => {
      btn.addEventListener("click", () => {
        const tambah = parseInt(btn.getAttribute("data-tambah-durasi"), 10);
        if (Number.isNaN(tambah) || tambah <= 0) return;

        const lama = parseInt(input.value, 10);
        input.value = (Number.isNaN(lama) || lama < 0 ? 0 : lama) + tambah;
        input.dispatchEvent(new Event("input", { bubbles: true }));
        input.focus();
      });
    });
  }

  /* ------------------------------------------------------------ bottom sheet --- */
  function pasangSheet() {
    const pemicu = document.querySelectorAll("[data-sheet-buka]");
    const penutup = document.querySelectorAll("[data-sheet-tutup]");
    if (!pemicu.length && !penutup.length) return;

    const buka = () => document.body.classList.add("sheet-terbuka");
    const tutup = () => document.body.classList.remove("sheet-terbuka");

    pemicu.forEach((el) => el.addEventListener("click", (ev) => {
      ev.preventDefault();
      buka();
    }));
    penutup.forEach((el) => el.addEventListener("click", (ev) => {
      ev.preventDefault();
      tutup();
    }));

    document.addEventListener("keydown", (ev) => {
      if (ev.key === "Escape") tutup();
    });
  }

  /* ----------------------------------------------------- tab Booking Saya --- */
  function pasangTabBooking() {
    const tab = document.querySelectorAll("[data-tab-booking]");
    if (!tab.length) return;

    const kartu = document.querySelectorAll("[data-status]");
    const terapkan = (nilai) => {
      kartu.forEach((el) => {
        el.hidden = !(nilai === "Semua" || nilai === el.getAttribute("data-status"));
      });
    };

    tab.forEach((el) => {
      el.addEventListener("click", () => {
        tab.forEach((lain) => lain.classList.remove("is-active"));
        el.classList.add("is-active");
        terapkan(el.getAttribute("data-tab-booking"));
      });
    });
  }

  /* ---------------------------------------------------------------- modal A5 --- */
  /* Modal Check-out per transaksi (Proto/A5 Modal Check-Out).
     Kontrak: pemicu [data-modal-buka="id"], panel .nb-scrim[data-modal="id"],
     penutup [data-modal-tutup], Escape, dan klik di luar dialog. */
  function pasangModal() {
    const pemicu = document.querySelectorAll("[data-modal-buka]");
    if (!pemicu.length) return;

    const semuaScrim = () => Array.prototype.slice.call(
      document.querySelectorAll(".nb-scrim[data-modal]")
    );

    const tutup = (scrim) => {
      if (!scrim) return;
      scrim.classList.remove("is-tampil");
      const dialog = scrim.querySelector(".nb-modal");
      if (dialog) dialog.classList.remove("is-tampil");
      scrim.setAttribute("aria-hidden", "true");
      if (!document.querySelector(".nb-scrim[data-modal].is-tampil")) {
        document.body.classList.remove("modal-terbuka");
      }
    };

    const buka = (id) => {
      const scrim = semuaScrim().filter(
        (el) => el.getAttribute("data-modal") === id
      )[0];
      if (!scrim) return;

      semuaScrim().forEach(tutup);

      scrim.setAttribute("aria-hidden", "false");
      scrim.classList.add("is-tampil");
      document.body.classList.add("modal-terbuka");

      const dialog = scrim.querySelector(".nb-modal");
      if (dialog) {
        window.requestAnimationFrame(() => dialog.classList.add("is-tampil"));
        const fokus = dialog.querySelector("select, input, button");
        if (fokus) fokus.focus({ preventScroll: true });
      }
    };

    pemicu.forEach((el) => {
      el.addEventListener("click", (ev) => {
        ev.preventDefault();
        buka(el.getAttribute("data-modal-buka"));
      });
    });

    document.querySelectorAll("[data-modal-tutup]").forEach((el) => {
      el.addEventListener("click", (ev) => {
        ev.preventDefault();
        tutup(el.closest(".nb-scrim[data-modal]"));
      });
    });

    document.addEventListener("click", (ev) => {
      const scrim = ev.target.classList && ev.target.classList.contains("nb-scrim")
        ? ev.target : null;
      if (scrim && scrim.hasAttribute("data-modal")) tutup(scrim);
    });

    document.addEventListener("keydown", (ev) => {
      if (ev.key !== "Escape") return;
      const terbuka = semuaScrim().filter((el) => el.classList.contains("is-tampil"));
      if (terbuka.length) { ev.preventDefault(); tutup(terbuka[terbuka.length - 1]); }
    });
  }

  /* ------------------------------------------------------- delegasi klik global --- */
  document.addEventListener("click", (ev) => {
    if (ev.target.closest("[data-aksi='tema']")) {
      ev.preventDefault();
      balikTema();
      return;
    }

    if (ev.target.closest("[data-aksi='cetak']")) {
      ev.preventDefault();
      window.print();
      return;
    }

    if (ev.target.closest("[data-aksi='sidebar']")) {
      ev.preventDefault();
      alihkanSidebar();
      return;
    }

    const tutupTombol = ev.target.closest("[data-toast-tutup]");
    if (tutupTombol) {
      ev.preventDefault();
      tutupToast(tutupTombol.closest(".nb-toast"));
      return;
    }

    // Klik di luar drawer mobile menutupnya.
    if (diMobile() && document.body.classList.contains("sidebar-open") &&
        !ev.target.closest(".nb-sidebar")) {
      document.body.classList.remove("sidebar-open");
      sinkronTombolSidebar();
    }
  });

  /* ------------------------------------------------------------- bootstrap --- */
  perbaruiHitungMundur();
  window.setInterval(perbaruiHitungMundur, 30000);

  pasangToast();
  pasangPencarian();
  pasangBilik();
  pasangJaminan();
  pasangTambahDurasi();
  pasangSheet();
  pasangTabBooking();
  pasangModal();
})();
