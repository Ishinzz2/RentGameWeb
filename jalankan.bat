@echo off
REM ============================================================================
REM  jalankan.bat - titik masuk PORTABEL untuk Windows.
REM ----------------------------------------------------------------------------
REM  Klik dua kali berkas ini (atau jalankan dari terminal). Semua logika ada di
REM  scripts\portable\jalankan.ps1 supaya mudah dibaca dan dirawat; berkas .bat
REM  hanya menyiapkan konsol lalu memanggil PowerShell dengan ExecutionPolicy
REM  Bypass agar tidak perlu mengubah pengaturan sistem pengguna.
REM
REM  Opsi:
REM    jalankan.bat                siapkan (bila perlu), build bila perlu, jalankan
REM    jalankan.bat -ResetDb       impor ulang database (MENGHAPUS data lama)
REM    jalankan.bat -Rebuild       paksa build ulang jar backend
REM    jalankan.bat -NoBrowser     jalankan tanpa membuka browser
REM    jalankan.bat -Stop          hentikan aplikasi di port 8080
REM    jalankan.bat -Help          tampilkan bantuan
REM ============================================================================

setlocal
chcp 65001 >nul 2>nul
title Neon Booth - Rental Konsol Game

set "PS1=%~dp0scripts\portable\jalankan.ps1"

if not exist "%PS1%" (
    echo.
    echo [GAGAL] Skrip tidak ditemukan:
    echo         %PS1%
    echo.
    echo         Pastikan folder "scripts\portable" ikut tersalin bersama proyek ini.
    echo.
    pause
    exit /b 1
)

where powershell >nul 2>nul
if errorlevel 1 (
    echo.
    echo [GAGAL] PowerShell tidak ditemukan di PATH.
    echo.
    echo         PowerShell sudah terpasang bawaan di Windows 10/11. Bila hilang,
    echo         aktifkan lewat "Turn Windows features on or off" -^> Windows PowerShell.
    echo.
    pause
    exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -File "%PS1%" %*
set "RC=%ERRORLEVEL%"

if not "%RC%"=="0" (
    echo.
    echo  Skrip berhenti dengan kode %RC%.
    echo  Bila perlu bantuan: jalankan.bat -Help
    echo.
    pause
)

endlocal & exit /b %RC%
