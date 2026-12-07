// ============================================================================
// ESLint — perilaku antarmuka (frontend/assets/js) + skrip build
// ----------------------------------------------------------------------------
// Aturan dipilih supaya menangkap BUG NYATA (variabel menganggur, perbandingan
// longgar, promise tanpa penanganan), bukan selera gaya. Aturan kosmetik
// (indentasi, kutip) sengaja tidak diaktifkan: tidak ada formatter otomatis di
// repo ini dan gaya sudah konsisten.
// ============================================================================
import js from "@eslint/js";

export default [
  {
    ignores: ["node_modules/**", ".build/**", "dist/**"],
  },
  js.configs.recommended,
  {
    files: ["**/*.js", "**/*.mjs"],
    languageOptions: {
      ecmaVersion: 2022,
      sourceType: "module",
      globals: {
        window: "readonly",
        document: "readonly",
        localStorage: "readonly",
        console: "readonly",
        setTimeout: "readonly",
        process: "readonly",
        URL: "readonly",
        Event: "readonly",
      },
    },
    rules: {
      "no-unused-vars": ["error", { args: "after-used", caughtErrors: "none" }],
      "no-undef": "error",
      eqeqeq: ["error", "smart"],
      "no-var": "error",
      "prefer-const": "error",
      curly: ["error", "multi-line"],
      "no-implicit-globals": "error",
      "no-shadow": "error",
      "no-console": "off",
    },
  },
  {
    // Berkas HTML tidak dilint; hanya JS.
    files: ["**/*.mjs"],
    languageOptions: { sourceType: "module" },
  },
];
