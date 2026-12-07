// ============================================================================
// Stylelint — CSS sumber (frontend/src/styles)
// ----------------------------------------------------------------------------
// Tujuan: menangkap kesalahan NYATA (properti/unit tak dikenal, at-rule salah,
// selector rusak), bukan selera notasi. Gaya rumah proyek sudah konsisten dan
// tidak ada formatter otomatis, jadi aturan kosmetik dimatikan dengan alasan.
// ============================================================================
export default {
  extends: ["stylelint-config-standard"],
  rules: {
    /* --- kosmetik: dimatikan, bukan bug -------------------------------- */
    "alpha-value-notation": null,                 // rgba(0,0,0,.1) dipakai konsisten
    "color-function-notation": null,              // legacy rgb()/rgba() sah di semua target
    "declaration-block-single-line-max-declarations": null, // deklarasi 1 baris disengaja
    "property-no-vendor-prefix": null,            // -webkit-backdrop-filter masih perlu Safari
    "selector-not-notation": null,                // :not(.a):not(.b) lebih terbaca
    "color-hex-length": null,                     // hex mengikuti token figma
    "selector-class-pattern": null,               // BEM .nb-x__y--z
    "no-descending-specificity": null,            // layer v2 sengaja menimpa layer lama
    "no-duplicate-selectors": null,               // penimpaan lintas blok disengaja
    "comment-empty-line-before": null,
    "declaration-empty-line-before": null,
    "custom-property-empty-line-before": null,
    "rule-empty-line-before": null,
    "at-rule-empty-line-before": null,
    "comment-whitespace-inside": null,
    "media-feature-range-notation": null,
    "value-keyword-case": null,
    "font-family-name-quotes": null,
    "number-max-precision": null,
    "shorthand-property-no-redundant-values": null,
    "declaration-block-no-redundant-longhand-properties": null,
    "no-invalid-position-at-import-rule": null,
    "import-notation": null,

    /* --- penjaga nyata: tetap aktif ------------------------------------ */
    "property-no-unknown": [true, { ignoreProperties: ["scrollbar-width", "text-wrap"] }],
    "unit-no-unknown": [true, { ignoreUnits: ["dvh", "dvw"] }],
    "at-rule-no-unknown": [true, { ignoreAtRules: ["theme", "source", "layer", "tailwind", "apply"] }],
    "block-no-empty": true,
    "declaration-block-no-duplicate-properties": [true, { ignore: ["consecutive-duplicates-with-different-values"] }],
    "no-duplicate-at-import-rules": true,
    "selector-pseudo-class-no-unknown": [true, { ignorePseudoClasses: ["global", "local"] }],
    "function-no-unknown": null,
  },
};
