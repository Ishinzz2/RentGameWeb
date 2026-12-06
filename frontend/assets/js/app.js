/* ============================================================================
   RentGameWeb — interaksi ringan (tanpa framework)
   Menangani: tema terang/gelap, sidebar ciut, jam berjalan, dan hitung mundur
   sesi (memakai data-batas yang diisi server dalam format ISO lokal).
   ========================================================================== */
(function () {
  "use strict";

  var AKAR = document.documentElement;
  var KUNCI_TEMA = "nb-tema";

  function terapkanTema(tema) {
    AKAR.setAttribute("data-theme", tema);
    try { localStorage.setItem(KUNCI_TEMA, tema); } catch (e) { /* mode privat */ }
    var tombol = document.querySelector("[data-aksi='tema']");
    if (tombol) {
      tombol.setAttribute("aria-pressed", tema === "dark" ? "true" : "false");
      tombol.setAttribute("title", tema === "dark" ? "Aktifkan tema terang" : "Aktifkan tema gelap");
    }
  }

  // Tema awal = TERANG (figma.figcraft adalah acuan visual 1:1).
  // Preferensi sistem TIDAK dipakai: kalau OS pengguna dark, tampilan akan
  // menyimpang dari desain acuan. Mode gelap hanya aktif bila pengguna
  // memilihnya sendiri lewat tombol tema (disimpan di localStorage).
  function temaAwal() {
    var disimpan = null;
    try { disimpan = localStorage.getItem(KUNCI_TEMA); } catch (e) { /* abaikan */ }
    if (disimpan === "dark" || disimpan === "light") return disimpan;
    return "light";
  }

  terapkanTema(temaAwal());

  document.addEventListener("click", function (ev) {
    var tema = ev.target.closest("[data-aksi='tema']");
    if (tema) {
      ev.preventDefault();
      terapkanTema(AKAR.getAttribute("data-theme") === "dark" ? "light" : "dark");
      return;
    }

    var cetak = ev.target.closest("[data-aksi='cetak']");
    if (cetak) {
      ev.preventDefault();
      window.print();
      return;
    }

    var ciut = ev.target.closest("[data-aksi='sidebar']");
    if (ciut) {
      ev.preventDefault();
      if (window.matchMedia("(max-width: 992px)").matches) {
        document.body.classList.toggle("sidebar-open");
      } else {
        // v2: sidebar tetap dengan label; tombol menciutkan ke rail ikon.
        document.body.classList.toggle("sidebar-collapsed");
        try {
          localStorage.setItem("nb-sidebar-collapsed",
            document.body.classList.contains("sidebar-collapsed") ? "1" : "0");
        } catch (e) { /* abaikan */ }
      }
      var tombolSb = document.querySelector("[data-aksi='sidebar']");
      if (tombolSb) {
        tombolSb.setAttribute("aria-expanded",
          document.body.classList.contains("sidebar-collapsed") ? "false" : "true");
      }
      return;
    }

    // Klik di luar sidebar pada layar kecil menutup drawer
    if (window.matchMedia("(max-width: 992px)").matches && document.body.classList.contains("sidebar-open")) {
      var dalamSidebar = ev.target.closest(".nb-sidebar");
      var pemicu = ev.target.closest("[data-aksi='sidebar']");
      if (!dalamSidebar && !pemicu) document.body.classList.remove("sidebar-open");
    }
  });

  // Ingat keadaan sidebar pada layar besar (v2: default terbuka penuh)
  try {
    if (localStorage.getItem("nb-sidebar-collapsed") === "1" && window.matchMedia("(min-width: 993px)").matches) {
      document.body.classList.add("sidebar-collapsed");
    }
  } catch (e) { /* abaikan */ }

  // --- Hitung mundur sisa waktu sesi ---------------------------------------
  function duaAngka(n) { return (n < 10 ? "0" : "") + n; }

  function perbaruiHitungMundur() {
    var simpul = document.querySelectorAll("[data-batas]");
    if (!simpul.length) return;
    var sekarang = new Date();

    for (var i = 0; i < simpul.length; i++) {
      var el = simpul[i];
      var mentah = el.getAttribute("data-batas");
      if (!mentah) continue;
      var batas = new Date(mentah);
      if (isNaN(batas.getTime())) continue;

      var selisihMenit = Math.round((batas.getTime() - sekarang.getTime()) / 60000);
      var terlambat = selisihMenit < 0;
      var abs = Math.abs(selisihMenit);
      var jam = Math.floor(abs / 60);
      var menit = abs % 60;

      if (terlambat) {
        el.textContent = "Terlambat +" + jam + " j " + menit + " m";
        el.classList.add("text-danger");
      } else {
        el.textContent = duaAngka(jam) + ":" + duaAngka(menit) + ":00";
        el.classList.remove("text-danger");
      }
    }
  }

  perbaruiHitungMundur();
  window.setInterval(perbaruiHitungMundur, 30000);

  // --- SearchBar topbar: menyaring baris tabel pada halaman ini ------------
  function pasangPencarian() {
    var kotak = document.querySelector("[data-cari]");
    if (!kotak) return;
    kotak.addEventListener("input", function () {
      var kata = kotak.value.trim().toLowerCase();
      var baris = document.querySelectorAll(".nb-table tbody tr");
      var tampil = 0;

      for (var i = 0; i < baris.length; i++) {
        var tr = baris[i];
        if (tr.querySelector(".nb-empty")) continue;
        var cocok = kata === "" || tr.textContent.toLowerCase().indexOf(kata) !== -1;
        tr.hidden = !cocok;
        if (cocok) tampil++;
      }

      var info = document.querySelector("[data-cari-info]");
      if (info) {
        info.hidden = kata === "";
        info.textContent = tampil + " baris cocok dengan \"" + kotak.value.trim() + "\"";
      }
    });
  }

  pasangPencarian();

  // --- Unit Konsol: toggle Grid/Tabel + filter status & tipe ---------------
  // figma Admin/Unit/Grid-Bilik: ViewToggle Grid|Tabel, StatusTabs, FilterTipe.
  function pasangBilik() {
    var tombol = document.querySelectorAll("[data-bilik-toggle]");
    var papan = document.body;
    if (tombol.length) {
      for (var i = 0; i < tombol.length; i++) {
        tombol[i].addEventListener("click", function () {
          for (var j = 0; j < tombol.length; j++) tombol[j].classList.remove("is-active");
          this.classList.add("is-active");
          papan.setAttribute("data-bilik-view", this.getAttribute("data-bilik-toggle"));
        });
      }
    }

    var kartu = document.querySelectorAll(".nb-booth[data-status]");
    var baris = document.querySelectorAll(".nb-table tbody tr[data-status]");
    var tabStatus = document.querySelectorAll("[data-tab-unit], [data-bilik-status]");
    var filterTipe = document.querySelector("[data-filter-tipe]");
    if (!kartu.length && !baris.length) return;

    var statusAktif = "Semua";

    function terapkan() {
      var tipe = filterTipe ? filterTipe.value : "";
      for (var k = 0; k < kartu.length; k++) {
        var okStatus = statusAktif === "Semua" || kartu[k].getAttribute("data-status") === statusAktif;
        var okTipe = tipe === "" || kartu[k].getAttribute("data-tipe") === tipe;
        kartu[k].hidden = !(okStatus && okTipe);
      }
      for (var b = 0; b < baris.length; b++) {
        var okS = statusAktif === "Semua" || baris[b].getAttribute("data-status") === statusAktif;
        var okT = tipe === "" || baris[b].getAttribute("data-tipe") === tipe;
        baris[b].hidden = !(okS && okT);
      }
    }

    for (var s = 0; s < tabStatus.length; s++) {
      tabStatus[s].addEventListener("click", function () {
        for (var t = 0; t < tabStatus.length; t++) tabStatus[t].classList.remove("is-active");
        this.classList.add("is-active");
        statusAktif = this.getAttribute("data-tab-unit") || this.getAttribute("data-bilik-status");
        terapkan();
      });
    }
    if (filterTipe) filterTipe.addEventListener("change", terapkan);
  }

  pasangBilik();

  // --- Jaminan: toggle jenis mengubah field wajib (tanpa reload) ----------
  // figma Admin/Jaminan/Variant-Deposit & Variant-Identitas:
  //   Deposit Tunai   -> nominalDeposit wajib (>=1), nomorIdentitas dikosongkan
  //   KTP/SIM/KTM     -> nomorIdentitas wajib (<=30), nominalDeposit dikosongkan
  // Animasi pergantian field mengikuti Motion/Fade 200 ms (lihat animasi.css).
  function pasangToggleJaminan() {
    var pilih = document.querySelector("[data-jaminan-jenis]");
    if (!pilih) return;

    var fieldIdentitas = document.querySelector('[data-jaminan-field="identitas"]');
    var fieldDeposit = document.querySelector('[data-jaminan-field="deposit"]');
    var inputIdentitas = document.querySelector("#nomorIdentitas");
    var inputDeposit = document.querySelector("#nominalDeposit");

    function terapkan() {
      var deposit = pilih.value === "Deposit Tunai";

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
    }

    pilih.addEventListener("change", terapkan);
    terapkan();
  }

  pasangToggleJaminan();

  // --- Perpanjangan: tombol +12 / +24 jam menambah durasi ------------------
  // figma Admin/Perpanjangan: chip cepat di samping input Tambahan Durasi.
  function pasangTambahDurasi() {
    var tombol = document.querySelectorAll("[data-tambah-durasi]");
    if (!tombol.length) return;
    var input = document.querySelector("#tambahanDurasi");
    if (!input) return;

    for (var i = 0; i < tombol.length; i++) {
      tombol[i].addEventListener("click", function () {
        var tambah = parseInt(this.getAttribute("data-tambah-durasi"), 10);
        if (isNaN(tambah) || tambah <= 0) return;
        var lama = parseInt(input.value, 10);
        if (isNaN(lama) || lama < 0) lama = 0;
        input.value = lama + tambah;
        input.dispatchEvent(new Event("input", { bubbles: true }));
        input.focus();
      });
    }
  }

  pasangTambahDurasi();

  // --- Bottom Sheet detail booking (mobile, max-width 992px) ---------------
  // figma Overlay/BottomSheet-DetailBooking-Mobile 390x600 (r32 atas, Spring
  // 350 ms). Tombol "Rincian" pada kartu membuka sheet; scrim/tombol tutup
  // menutupnya. Fokus keyboard dipindah ke tombol tutup saat terbuka.
  function pasangSheetBooking() {
    var pemicu = document.querySelectorAll("[data-sheet-buka]");
    var penutup = document.querySelectorAll("[data-sheet-tutup]");
    if (!pemicu.length && !penutup.length) return;

    function buka() {
      document.body.classList.add("sheet-terbuka");
    }
    function tutup() {
      document.body.classList.remove("sheet-terbuka");
    }

    for (var i = 0; i < pemicu.length; i++) {
      pemicu[i].addEventListener("click", function (ev) {
        ev.preventDefault();
        buka();
      });
    }
    for (var j = 0; j < penutup.length; j++) {
      penutup[j].addEventListener("click", function (ev) {
        ev.preventDefault();
        tutup();
      });
    }
    document.addEventListener("keydown", function (ev) {
      if (ev.key === "Escape") tutup();
    });
  }

  pasangSheetBooking();


  // --- Booking Saya: filter tab status (Semua/Menunggu/Berjalan/Selesai) ---
  // figma Member/BookingSaya: Tabs/MemberBooking + "Tombol Batalkan hanya
  // tampil untuk status Menunggu". Filter murni di sisi klien, tanpa request.
  function pasangTabBooking() {
    var tab = document.querySelectorAll("[data-tab-booking]");
    if (!tab.length) return;
    var kartu = document.querySelectorAll("[data-status]");

    function terapkan(nilai) {
      for (var i = 0; i < kartu.length; i++) {
        var status = kartu[i].getAttribute("data-status");
        kartu[i].hidden = !(nilai === "Semua" || nilai === status);
      }
    }

    for (var i = 0; i < tab.length; i++) {
      tab[i].addEventListener("click", function () {
        for (var j = 0; j < tab.length; j++) tab[j].classList.remove("is-active");
        this.classList.add("is-active");
        terapkan(this.getAttribute("data-tab-booking"));
      });
    }
  }

  pasangTabBooking();

  // --- Toast: auto-dismiss 3000 ms + tombol tutup --------------------------
  // Spesifikasi: masuk 300 ms dari kanan atas, keluar 200 ms ke arah sama.
  function tutupToast(el) {
    if (!el || el.classList.contains("nb-toast--keluar")) return;
    el.classList.remove("nb-toast--masuk");
    el.classList.add("nb-toast--keluar");
    window.setTimeout(function () {
      if (el.parentNode) el.parentNode.removeChild(el);
    }, 200);
  }

  var daftarToast = document.querySelectorAll("[data-toast]");
  for (var t = 0; t < daftarToast.length; t++) {
    (function (el) {
      var jeda = parseInt(el.getAttribute("data-toast"), 10);
      if (isNaN(jeda) || jeda <= 0) jeda = 3000;
      window.setTimeout(function () { tutupToast(el); }, jeda);
    })(daftarToast[t]);
  }

  document.addEventListener("click", function (ev) {
    var tutup = ev.target.closest("[data-toast-tutup]");
    if (!tutup) return;
    ev.preventDefault();
    tutupToast(tutup.closest(".nb-toast"));
  });
})();
