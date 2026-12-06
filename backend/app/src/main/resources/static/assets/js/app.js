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

  function temaAwal() {
    var disimpan = null;
    try { disimpan = localStorage.getItem(KUNCI_TEMA); } catch (e) { /* abaikan */ }
    if (disimpan === "dark" || disimpan === "light") return disimpan;
    return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }

  terapkanTema(temaAwal());

  document.addEventListener("click", function (ev) {
    var tema = ev.target.closest("[data-aksi='tema']");
    if (tema) {
      ev.preventDefault();
      terapkanTema(AKAR.getAttribute("data-theme") === "dark" ? "light" : "dark");
      return;
    }

    var ciut = ev.target.closest("[data-aksi='sidebar']");
    if (ciut) {
      ev.preventDefault();
      if (window.matchMedia("(max-width: 992px)").matches) {
        document.body.classList.toggle("sidebar-open");
      } else {
        document.body.classList.toggle("sidebar-collapsed");
        var ciutTersimpan = "1";
        try { localStorage.setItem("nb-sidebar", document.body.classList.contains("sidebar-collapsed") ? "1" : "0"); } catch (e) { /* abaikan */ }
        void ciutTersimpan;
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

  // Ingat keadaan sidebar pada layar besar
  try {
    if (localStorage.getItem("nb-sidebar") === "1" && window.matchMedia("(min-width: 993px)").matches) {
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
})();
