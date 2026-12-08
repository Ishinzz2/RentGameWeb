# =============================================================================
#  jalankan.ps1 - setup + jalankan Neon Booth secara PORTABEL di Windows.
# -----------------------------------------------------------------------------
#  Dipanggil oleh jalankan.bat di root proyek:
#      powershell -NoProfile -ExecutionPolicy Bypass -File scripts\portable\jalankan.ps1 %*
#
#  Prinsip portabilitas:
#    * TIDAK memasang apa pun ke Program Files / registry / PATH global.
#    * JDK 25 + Maven 3.10.2 + repositori Maven semuanya di <root>\.tools\.
#    * Satu-satunya prasyarat: MySQL (Laragon/XAMPP) yang bisa dinyalakan.
#    * Aset CSS/JS sudah di-commit, jadi Node.js tidak dibutuhkan.
#
#  Opsi (kanonik):
#      -ResetDb    impor ulang database/01-schema.sql + 02-seed.sql (MENGHAPUS data)
#      -Rebuild    paksa build ulang jar backend
#      -NoBrowser  jangan buka browser
#      -Stop       hentikan aplikasi yang memakai port 8080 lalu keluar
#      -Help       tampilkan bantuan
#    Alias: --reset-db, --build, --no-browser, --stop, --help
# =============================================================================

$ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch { }
try { $OutputEncoding = [System.Text.Encoding]::UTF8 } catch { }

# ---------------------------------------------------------------- argumen
$ResetDb = $false; $Rebuild = $false; $NoBrowser = $false; $StopOnly = $false; $ShowHelp = $false
foreach ($a in $args) {
    switch -Regex ($a.ToLowerInvariant()) {
        '^(-resetdb|--reset-db|--resetdb)$' { $ResetDb = $true }
        '^(-rebuild|--build)$'              { $Rebuild = $true }
        '^(-nobrowser|--no-browser)$'       { $NoBrowser = $true }
        '^(-stop|--stop)$'                  { $StopOnly = $true }
        '^(-help|--help|-h|-\?)$'           { $ShowHelp = $true }
        default { Write-Host "[PERINGATAN] Opsi tidak dikenal: $a (lihat -Help)" -ForegroundColor Yellow }
    }
}

# ---------------------------------------------------------------- jalur
$ScriptDir = $PSScriptRoot
$Root = (Resolve-Path (Join-Path $ScriptDir '..\..')).Path
$Tools = Join-Path $Root '.tools'
$M2 = Join-Path $Tools 'm2'
$BuildLog = Join-Path $Root '.build-log'
$Jar = Join-Path $Root 'backend\app\target\rentgame-app-0.0.1-SNAPSHOT.jar'

$MavenVersion = '3.10.2'
$MavenHomeName = "apache-maven-$MavenVersion"
$JdkDirName = 'jdk-25'

# ---------------------------------------------------------------- util
function Write-Step([string]$teks) {
    Write-Host ''
    Write-Host "==> $teks" -ForegroundColor Cyan
}
function Write-Ok([string]$teks)   { Write-Host "    [OK] $teks"   -ForegroundColor Green }
function Write-Info([string]$teks) { Write-Host "    $teks"        -ForegroundColor Gray }
function Write-Warn([string]$teks) { Write-Host "    [!] $teks"    -ForegroundColor Yellow }
function Fail([string]$teks, [string]$saran) {
    Write-Host ''
    Write-Host "[GAGAL] $teks" -ForegroundColor Red
    if ($saran) { Write-Host "        $saran" -ForegroundColor Yellow }
    exit 1
}

function Invoke-Native([string]$exe, [string[]]$argList, [string]$workDir, [string]$stdinFile) {
    # PowerShell 5.1 mengubah stderr proses native menjadi terminating error saat
    # $ErrorActionPreference = 'Stop' (mis. 'java -version' menulis ke stderr).
    # Karena itu proses dijalankan lewat System.Diagnostics.Process dengan kedua
    # stream dialihkan ke berkas sementara -- tidak ada NativeCommandError palsu,
    # dan keluaran tetap terbaca utuh untuk diagnosis.
    $outFile = Join-Path $env:TEMP ("nb-out-" + [guid]::NewGuid().ToString('N') + ".txt")
    $errFile = Join-Path $env:TEMP ("nb-err-" + [guid]::NewGuid().ToString('N') + ".txt")
    $keluaran = ''
    $kode = 1
    try {
        $psi = New-Object System.Diagnostics.ProcessStartInfo
        $psi.FileName = $exe
        if ($argList) { $psi.Arguments = (($argList | ForEach-Object {
                    if ($_ -match '\s') { '"' + $_ + '"' } else { $_ }
                }) -join ' ') }
        if ($workDir) { $psi.WorkingDirectory = $workDir }
        $psi.UseShellExecute = $false
        $psi.CreateNoWindow = $true
        $psi.RedirectStandardOutput = $true
        $psi.RedirectStandardError = $true
        if ($stdinFile) { $psi.RedirectStandardInput = $true }
        $proses = [System.Diagnostics.Process]::Start($psi)
        if ($stdinFile) {
            # Kirim BYTE apa adanya: skema/seed memakai utf8mb4, jangan lewat
            # konversi string PowerShell yang bisa merusak karakter non-ASCII.
            $bytes = [System.IO.File]::ReadAllBytes($stdinFile)
            $proses.StandardInput.BaseStream.Write($bytes, 0, $bytes.Length)
            $proses.StandardInput.BaseStream.Flush()
            $proses.StandardInput.Close()
        }
        $stdout = $proses.StandardOutput.ReadToEnd()
        $stderr = $proses.StandardError.ReadToEnd()
        $proses.WaitForExit()
        $kode = $proses.ExitCode
        $keluaran = (($stdout, $stderr) | Where-Object { $_ }) -join ''
    } catch {
        $keluaran = $_.Exception.Message
        $kode = 1
    } finally {
        Remove-Item $outFile, $errFile -Force -ErrorAction SilentlyContinue
    }
    return [pscustomobject]@{ Output = $keluaran; ExitCode = $kode }
}

function Show-Help {
    Write-Host ''
    Write-Host 'Neon Booth - menjalankan aplikasi secara portabel' -ForegroundColor Cyan
    Write-Host ''
    Write-Host '  jalankan.bat                siapkan (bila perlu), build bila perlu, jalankan'
    Write-Host '  jalankan.bat -ResetDb       buat ulang database dari database\*.sql (MENGHAPUS data lama)'
    Write-Host '  jalankan.bat -Rebuild       paksa build ulang backend'
    Write-Host '  jalankan.bat -NoBrowser     jalankan tanpa membuka browser'
    Write-Host '  jalankan.bat -Stop          hentikan aplikasi yang memakai port 8080'
    Write-Host '  jalankan.bat -Help          tampilkan bantuan ini'
    Write-Host ''
    Write-Host '  Prasyarat: MySQL menyala (Laragon -> Start All).'
    Write-Host '  JDK 25 + Maven diunduh otomatis ke folder .tools\ (sekali, butuh internet).'
    Write-Host '  Dokumentasi: docs\PORTABLE-SETUP.md'
    Write-Host ''
}

function Test-PortListen([int]$port) {
    try {
        $c = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
        if ($c) { return $true }
    } catch { }
    $out = & netstat -ano 2>$null | Select-String -Pattern (":$port\s") -SimpleMatch:$false
    return [bool]$out
}

function Stop-Port([int]$port) {
    $pids = @()
    try {
        $pids = @(Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue |
                  Select-Object -ExpandProperty OwningProcess -Unique)
    } catch { }
    if (-not $pids -or $pids.Count -eq 0) {
        $lines = & netstat -ano 2>$null | Select-String -Pattern (":$port\s+.*LISTENING")
        foreach ($l in $lines) {
            $bagian = ($l.ToString() -split '\s+') | Where-Object { $_ -ne '' }
            if ($bagian.Count -ge 5) { $pids += [int]$bagian[$bagian.Count - 1] }
        }
        $pids = @($pids | Select-Object -Unique)
    }
    foreach ($p in $pids) {
        if ($p -and $p -gt 0) {
            try { Stop-Process -Id $p -Force -ErrorAction Stop } catch { }
        }
    }
    if ($pids.Count -gt 0) { Start-Sleep -Seconds 1 }
    return ($pids.Count -gt 0)
}

function Get-UrlToFile([string]$url, [string]$tujuan) {
    Write-Info "mengunduh $url"
    $curl = Get-Command curl.exe -ErrorAction SilentlyContinue
    if ($curl) {
        $unduh = Invoke-Native $curl.Source @('-L', '--fail', '--silent', '--show-error',
                                             '--retry', '3', '--retry-delay', '2', '-o', $tujuan, $url)
        if ($unduh.ExitCode -eq 0 -and (Test-Path $tujuan)) { return }
        if ($unduh.Output) { Write-Warn ($unduh.Output -split "`r?`n")[0] }
    }
    try {
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    } catch { }
    Invoke-WebRequest -Uri $url -OutFile $tujuan -UseBasicParsing
}

function Expand-Zip([string]$zip, [string]$tujuan) {
    if (Test-Path $tujuan) { Remove-Item $tujuan -Recurse -Force }
    New-Item -ItemType Directory -Path $tujuan -Force | Out-Null

    # Urutan sengaja: tar.exe NATIVE Windows lebih cepat & hemat memori untuk zip besar
    # (JDK ~190 MB), tetapi WAJIB memakai jalur absolut. Memanggil 'tar' dari PATH bisa
    # menunjuk tar MSYS/Git-Bash yang menganggap "D:" sebagai nama host -> gagal
    # ("Cannot connect to D: resolve failed"). Expand-Archive jadi cadangan.
    $tarNative = Join-Path $env:SystemRoot 'System32\tar.exe'
    if (Test-Path $tarNative) {
        & $tarNative -xf $zip -C $tujuan
        if ($LASTEXITCODE -eq 0 -and (Get-ChildItem -Path $tujuan -Force | Select-Object -First 1)) { return }
        Write-Warn "tar.exe native gagal; mencoba Expand-Archive"
        if (Test-Path $tujuan) { Remove-Item $tujuan -Recurse -Force }
        New-Item -ItemType Directory -Path $tujuan -Force | Out-Null
    }

    try {
        Add-Type -AssemblyName System.IO.Compression.FileSystem -ErrorAction Stop
        [System.IO.Compression.ZipFile]::ExtractToDirectory($zip, $tujuan)
        return
    } catch {
        Write-Warn "ZipFile gagal ($($_.Exception.Message)); mencoba Expand-Archive"
    }
    try {
        Expand-Archive -LiteralPath $zip -DestinationPath $tujuan -Force -ErrorAction Stop
    } catch {
        Fail "Gagal mengekstrak $zip" "Hapus .tools\jdk.zip / .tools\maven.zip lalu jalankan ulang, atau ekstrak manual ke .tools\."
    }
}

# ---------------------------------------------------------------- 1. MySQL
function Add-Kandidat {
    param([System.Collections.ArrayList]$Daftar, [string]$exe, [string]$versi)
    if (-not $exe) { return }
    if (-not (Test-Path $exe)) { return }
    foreach ($x in $Daftar) { if ($x.Exe -eq $exe) { return } }
    [void]$Daftar.Add([pscustomobject]@{ Exe = $exe; Versi = $versi })
}

# Menambal satu akar instalasi (Laragon/XAMPP/mandiri) -> cari mysql.exe di dalamnya.
function Add-Akar {
    param([System.Collections.ArrayList]$Daftar, [string]$akar)
    if (-not $akar -or -not (Test-Path $akar)) { return }

    # Laragon: <akar>\bin\mysql\mysql-<versi>-winx64\bin\mysql.exe
    $induk = Join-Path $akar 'bin\mysql'
    if (Test-Path $induk) {
        Get-ChildItem -Path $induk -Directory -ErrorAction SilentlyContinue | ForEach-Object {
            Add-Kandidat $Daftar (Join-Path $_.FullName 'bin\mysql.exe') $_.Name
        }
    }

    # XAMPP / instalasi biasa: <akar>\bin\mysql.exe atau <akar>\mysql\bin\mysql.exe
    Add-Kandidat $Daftar (Join-Path $akar 'bin\mysql.exe') 'mandiri'
    Add-Kandidat $Daftar (Join-Path $akar 'mysql\bin\mysql.exe') 'xampp'
}

function Find-MySql {
    $kandidat = New-Object System.Collections.ArrayList

    # --- 1) Proses mysql yang SEDANG BERJALAN: paling akurat, menang atas tebakan path.
    #     mysqld.exe di Laragon berada di <laragon>\bin\mysql\mysql-<versi>\bin\mysqld.exe
    try {
        Get-Process -Name 'mysqld', 'mariadbd' -ErrorAction SilentlyContinue | ForEach-Object {
            try {
                $exe = $_.Path
                if ($exe) {
                    $dirBin = Split-Path $exe -Parent                       # ...\mysql-9.4\bin
                    $client = Join-Path $dirBin 'mysql.exe'
                    if (Test-Path $client) {
                        Add-Kandidat $kandidat $client (Split-Path $dirBin -Parent | Split-Path -Leaf)
                    }
                }
            } catch { }
        }
    } catch { }

    # --- 2) Proses Laragon yang berjalan: akar instalasi dibaca dari path laragon.exe
    try {
        Get-Process -Name 'laragon' -ErrorAction SilentlyContinue | ForEach-Object {
            try { if ($_.Path) { Add-Akar $kandidat (Split-Path $_.Path -Parent) } } catch { }
        }
    } catch { }

    # --- 3) Registry: Laragon menulis lokasi pemasangannya (bila ada)
    foreach ($kunci in @(
            'HKLM:\SOFTWARE\Laragon',
            'HKLM:\SOFTWARE\WOW6432Node\Laragon',
            'HKCU:\SOFTWARE\Laragon')) {
        try {
            if (Test-Path $kunci) {
                $item = Get-ItemProperty -Path $kunci -ErrorAction SilentlyContinue
                foreach ($nama in @('InstallDir', 'InstallPath', 'Root', 'Path', '(default)')) {
                    $nilai = $item.$nama
                    if ($nilai -is [string] -and $nilai) { Add-Akar $kandidat $nilai }
                }
            }
        } catch { }
    }

    # --- 4) Lokasi umum, termasuk folder aplikasi portabel seperti D:\Apps\laragon
    $akarUmum = @(
        'C:\laragon', 'D:\laragon', 'E:\laragon', 'F:\laragon',
        'C:\Apps\laragon', 'D:\Apps\laragon', 'E:\Apps\laragon',
        'D:\Apps\Laragon', 'C:\Program Files\Laragon', 'C:\Program Files (x86)\Laragon'
    )
    if ($env:ProgramFiles)      { $akarUmum += (Join-Path $env:ProgramFiles 'Laragon') }
    if (${env:ProgramFiles(x86)}) { $akarUmum += (Join-Path ${env:ProgramFiles(x86)} 'Laragon') }
    if ($env:LOCALAPPDATA)      { $akarUmum += (Join-Path $env:LOCALAPPDATA 'Laragon') }
    if ($env:USERPROFILE)       { $akarUmum += (Join-Path $env:USERPROFILE 'laragon') }
    $akarUmum += @('C:\xampp', 'D:\xampp', 'E:\xampp', 'D:\Apps\xampp')

    foreach ($r in $akarUmum) { Add-Akar $kandidat $r }

    # --- 5) Penelusuran terbatas: <drive>:\Apps\<...>\laragon dan <drive>:\laragon.
    #     Dibatasi 2 tingkat supaya tidak menjelajah seluruh disk.
    try {
        foreach ($d in (Get-PSDrive -PSProvider FileSystem -ErrorAction SilentlyContinue)) {
            $akarDrive = $d.Root
            if (-not $akarDrive) { continue }
            Add-Akar $kandidat (Join-Path $akarDrive 'laragon')
            Add-Akar $kandidat (Join-Path $akarDrive 'Apps\laragon')
            Get-ChildItem -Path $akarDrive -Directory -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -match '^(Apps|Program Files|tools|dev)$' } |
                ForEach-Object {
                    Add-Akar $kandidat (Join-Path $_.FullName 'laragon')
                    Add-Akar $kandidat (Join-Path $_.FullName 'Laragon')
                }
        }
    } catch { }

    # --- 6) PATH
    $diPath = Get-Command mysql.exe -ErrorAction SilentlyContinue
    if ($diPath) { Add-Kandidat $kandidat $diPath.Source 'path' }

    if ($kandidat.Count -eq 0) { return $null }

    # Versi numerik terbesar menang; entri 'path' jadi cadangan terakhir.
    $urut = $kandidat | Sort-Object -Property @{ Expression = {
            $n = [regex]::Matches($_.Versi, '\d+') | ForEach-Object { [int]$_.Value }
            if ($n.Count -ge 2) { ($n[0] * 1000) + $n[1] } else { 0 }
        }; Descending = $true }
    return ($urut | Select-Object -First 1)
}

function Start-Laragon([string]$mysqlExe) {
    $dir = Split-Path $mysqlExe -Parent
    for ($i = 0; $i -lt 6; $i++) {
        $dir = Split-Path $dir -Parent
        if (-not $dir) { break }
        foreach ($nama in @('laragon.exe')) {
            $calon = Join-Path $dir $nama
            if (Test-Path $calon) {
                Write-Info "menyalakan Laragon: $calon"
                Start-Process -FilePath $calon | Out-Null
                return $true
            }
        }
    }
    return $false
}

# ---------------------------------------------------------------- 2. JDK
function Ensure-Jdk {
    $dir = Join-Path $Tools $JdkDirName
    if (Test-Path (Join-Path $dir 'bin\java.exe')) {
        Write-Ok "JDK 25 portabel sudah ada ($dir)"
        return $dir
    }
    Write-Step "Menyiapkan JDK 25 (unduh sekali, ~ 190 MB) ke .tools\$JdkDirName"
    New-Item -ItemType Directory -Path $Tools -Force | Out-Null
    $zip = Join-Path $Tools 'jdk.zip'
    $url = 'https://api.adoptium.net/v3/binary/latest/25/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk'
    if (-not (Test-Path $zip)) {
        Get-UrlToFile $url $zip
    } else {
        Write-Info "memakai unduhan lama: $zip"
    }
    if (-not (Test-Path $zip)) { Fail 'JDK 25 gagal diunduh.' 'Unduh manual dari https://adoptium.net lalu simpan sebagai .tools\jdk.zip' }

    $tmp = Join-Path $Tools '_tmp_jdk'
    Expand-Zip $zip $tmp
    $javaExe = Get-ChildItem -Path $tmp -Filter 'java.exe' -Recurse -ErrorAction SilentlyContinue |
               Where-Object { $_.DirectoryName -like '*\bin' } | Select-Object -First 1
    if (-not $javaExe) { Fail 'Isi arsip JDK tidak dikenali (bin\java.exe tidak ditemukan).' 'Hapus .tools\jdk.zip lalu jalankan ulang.' }
    $akarJdk = Split-Path $javaExe.DirectoryName -Parent
    if (Test-Path $dir) { Remove-Item $dir -Recurse -Force }
    Move-Item -LiteralPath $akarJdk -Destination $dir
    Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
    Remove-Item $zip -Force -ErrorAction SilentlyContinue
    Write-Ok "JDK 25 siap di $dir"
    return $dir
}

# ---------------------------------------------------------------- 3. Maven
function Ensure-Maven {
    $dir = Join-Path $Tools $MavenHomeName
    if (Test-Path (Join-Path $dir 'bin\mvn.cmd')) {
        Write-Ok "Maven $MavenVersion portabel sudah ada ($dir)"
        return $dir
    }
    Write-Step "Menyiapkan Apache Maven $MavenVersion (~ 9 MB) ke .tools\$MavenHomeName"
    New-Item -ItemType Directory -Path $Tools -Force | Out-Null
    $zip = Join-Path $Tools 'maven.zip'
    $url = "https://archive.apache.org/dist/maven/maven-3/$MavenVersion/binaries/apache-maven-$MavenVersion-bin.zip"
    if (-not (Test-Path $zip)) {
        Get-UrlToFile $url $zip
    } else {
        Write-Info "memakai unduhan lama: $zip"
    }
    if (-not (Test-Path $zip)) { Fail 'Maven gagal diunduh.' "Unduh manual $url lalu simpan sebagai .tools\maven.zip" }

    $tmp = Join-Path $Tools '_tmp_mvn'
    Expand-Zip $zip $tmp
    $akarMvn = Join-Path $tmp $MavenHomeName
    if (-not (Test-Path $akarMvn)) {
        $akarMvn = (Get-ChildItem -Path $tmp -Directory | Select-Object -First 1).FullName
    }
    if (-not $akarMvn -or -not (Test-Path (Join-Path $akarMvn 'bin\mvn.cmd'))) {
        Fail 'Isi arsip Maven tidak dikenali (bin\mvn.cmd tidak ditemukan).' 'Hapus .tools\maven.zip lalu jalankan ulang.'
    }
    if (Test-Path $dir) { Remove-Item $dir -Recurse -Force }
    Move-Item -LiteralPath $akarMvn -Destination $dir
    Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
    Remove-Item $zip -Force -ErrorAction SilentlyContinue
    Write-Ok "Maven siap di $dir"
    return $dir
}

# =============================================================================
#  MULAI
# =============================================================================
if ($ShowHelp) { Show-Help; exit 0 }

Write-Host ''
Write-Host '  Neon Booth - Rental Konsol Game' -ForegroundColor White
Write-Host "  folder proyek: $Root" -ForegroundColor DarkGray

if ($StopOnly) {
    Write-Step 'Menghentikan aplikasi pada port 8080'
    if (Stop-Port 8080) { Write-Ok 'Proses di port 8080 dihentikan.' }
    else { Write-Info 'Tidak ada proses yang memakai port 8080.' }
    exit 0
}

# --- 1. MySQL tersedia?
Write-Step 'Memeriksa MySQL'
$mysql = Find-MySql
if (-not $mysql) {
    Fail 'Klien MySQL (mysql.exe) tidak ditemukan.' 'Pasang Laragon (default C:\laragon) atau XAMPP, lalu jalankan ulang.'
}
Write-Ok "klien: $($mysql.Exe)"

if (-not (Test-PortListen 3306)) {
    Write-Warn 'port 3306 belum mendengarkan - mencoba menyalakan Laragon'
    if (-not (Start-Laragon $mysql.Exe)) {
        Fail 'MySQL belum menyala dan Laragon tidak ditemukan untuk dinyalakan otomatis.' 'Buka Laragon -> Start All, lalu jalankan jalankan.bat lagi.'
    }
    $tunggu = 0
    while ($tunggu -lt 60 -and -not (Test-PortListen 3306)) {
        Start-Sleep -Seconds 2; $tunggu += 2
        Write-Info "menunggu MySQL... ${tunggu}s"
    }
    if (-not (Test-PortListen 3306)) {
        Fail 'MySQL belum siap setelah 60 detik.' 'Buka Laragon -> Start All (baik Apache maupun MySQL), lalu jalankan ulang.'
    }
}
Write-Ok 'MySQL menerima koneksi di port 3306'

# --- 2. Database
Write-Step 'Memeriksa database db_rental_konsol_game'
$MyArgs = @('-u', 'root', '--default-character-set=utf8mb4')
$cekDb = Invoke-Native $mysql.Exe ($MyArgs + @('-N', '-B', '-e', "SHOW DATABASES LIKE 'db_rental_konsol_game';"))
$adaDb = ''
if ($cekDb.ExitCode -eq 0 -and $cekDb.Output) { $adaDb = $cekDb.Output.Trim() }
if ($cekDb.ExitCode -ne 0) {
    Fail 'Tidak dapat terhubung ke MySQL sebagai root.' ('Pesan MySQL: ' + ($cekDb.Output -split "`r?`n")[0])
}
$perluImpor = ($adaDb.Trim() -eq '') -or $ResetDb

if ($perluImpor) {
    if ($ResetDb) { Write-Warn 'ResetDb: database akan dibuat ulang dan DATA LAMA HILANG' }
    else { Write-Info 'database belum ada - mengimpor skema + data contoh' }
    $schema = Join-Path $Root 'database\01-schema.sql'
    $seed = Join-Path $Root 'database\02-seed.sql'
    if (-not (Test-Path $schema)) { Fail "Berkas skema tidak ditemukan: $schema" 'Pastikan folder database\ lengkap.' }
    Write-Info "mengimpor 01-schema.sql"
    $imporSkema = Invoke-Native $mysql.Exe $MyArgs '' $schema
    if ($imporSkema.ExitCode -ne 0) {
        Fail 'Impor database/01-schema.sql gagal.' ('Pesan MySQL: ' + ($imporSkema.Output -split "`r?`n")[0])
    }
    Write-Info "mengimpor 02-seed.sql"
    $imporSeed = Invoke-Native $mysql.Exe $MyArgs '' $seed
    if ($imporSeed.ExitCode -ne 0) {
        Fail 'Impor database/02-seed.sql gagal.' ('Pesan MySQL: ' + ($imporSeed.Output -split "`r?`n")[0])
    }
    Write-Ok 'database dibuat + data contoh dimuat'
} else {
    Write-Ok 'database sudah ada (data Anda dipertahankan)'
}

# --- 3. JDK + Maven portabel
$jdk = Ensure-Jdk
$mvnHome = Ensure-Maven
$env:JAVA_HOME = $jdk
$env:PATH = (Join-Path $jdk 'bin') + ';' + (Join-Path $mvnHome 'bin') + ';' + $env:PATH
New-Item -ItemType Directory -Path $M2 -Force | Out-Null

Write-Step 'Memeriksa versi Java'
$vJava = Invoke-Native (Join-Path $jdk 'bin\java.exe') @('-version')
foreach ($baris in ($vJava.Output -split "`r?`n")) {
    if ($baris.Trim()) { Write-Info $baris.Trim() }
}
if ($vJava.ExitCode -ne 0) {
    Fail 'JDK portabel tidak dapat menjalankan java -version.' 'Hapus .tools\jdk-25 lalu jalankan ulang.'
}

# --- 4. Port 8080 harus BEBAS sebelum build (Windows mengunci jar yang sedang dipakai)
Write-Step 'Menyiapkan port 8080'
if (Stop-Port 8080) { Write-Ok 'instans lama dihentikan (jar tidak lagi terkunci)' } else { Write-Info 'port 8080 bebas' }

# --- 5. Build backend
$perluBuild = $Rebuild -or (-not (Test-Path $Jar))
if ($perluBuild) {
    Write-Step 'Membangun backend (mvn -B -DskipTests package)'
    Write-Info "repositori Maven lokal: $M2"
    $dirBackend = Join-Path $Root 'backend'
    $build = Invoke-Native (Join-Path $mvnHome 'bin\mvn.cmd') @('-B', '-ntp', '-DskipTests', "-Dmaven.repo.local=$M2", 'package') $dirBackend
    if ($build.ExitCode -ne 0) {
        Write-Host $build.Output -ForegroundColor DarkGray
        Fail 'Build backend gagal.' 'Baca pesan Maven di atas; jalankan jalankan.bat -Rebuild setelah diperbaiki.'
    }
    if (-not (Test-Path $Jar)) { Fail "Jar hasil build tidak ditemukan: $Jar" 'Jalankan jalankan.bat -Rebuild.' }
    $ukuran = [math]::Round((Get-Item $Jar).Length / 1MB, 1)
    Write-Ok "jar siap: $ukuran MB"
} else {
    $ukuran = [math]::Round((Get-Item $Jar).Length / 1MB, 1)
    Write-Ok "memakai jar yang sudah ada ($ukuran MB) - pakai -Rebuild untuk membangun ulang"
}

# --- 6. Jalankan
New-Item -ItemType Directory -Path $BuildLog -Force | Out-Null
$logApp = Join-Path $BuildLog 'app.log'
if (Test-Path $logApp) { Remove-Item $logApp -Force -ErrorAction SilentlyContinue }

Write-Step 'Menjalankan aplikasi'
Write-Info "log: $logApp"
$proc = Start-Process -FilePath (Join-Path $jdk 'bin\java.exe') `
    -ArgumentList @('-jar', $Jar) `
    -WorkingDirectory $Root `
    -RedirectStandardOutput $logApp `
    -RedirectStandardError (Join-Path $BuildLog 'app-err.log') `
    -NoNewWindow -PassThru

$siap = $false
for ($i = 0; $i -lt 90; $i++) {
    Start-Sleep -Milliseconds 1000
    if ($proc.HasExited) { break }
    try {
        $r = Invoke-WebRequest -Uri 'http://localhost:8080/' -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
        if ($r.StatusCode -eq 200) { $siap = $true; break }
    } catch { }
}

if (-not $siap) {
    Write-Host ''
    Write-Host '[GAGAL] Aplikasi tidak menjawab di http://localhost:8080' -ForegroundColor Red
    if (Test-Path $logApp) {
        Write-Host '--- 40 baris terakhir log ---' -ForegroundColor Yellow
        Get-Content $logApp -Tail 40 | ForEach-Object { Write-Host $_ }
    }
    if (-not $proc.HasExited) { try { Stop-Process -Id $proc.Id -Force } catch { } }
    exit 1
}

Write-Ok 'aplikasi menjawab 200 di http://localhost:8080'
Write-Host ''
Write-Host '  Buka: http://localhost:8080' -ForegroundColor Green
Write-Host '  Masuk staf : admin / admin123   (menu Data Karyawan untuk ganti sandi)' -ForegroundColor Gray
Write-Host '  Portal member: pilih nama dari daftar (tanpa kata sandi)' -ForegroundColor Gray
Write-Host '  Tekan Ctrl+C atau tutup jendela ini untuk menghentikan aplikasi.' -ForegroundColor Gray
Write-Host ''

if (-not $NoBrowser) {
    try { Start-Process 'http://localhost:8080/' | Out-Null } catch { }
}

$proc.WaitForExit()
Write-Host ''
Write-Host 'Aplikasi berhenti.' -ForegroundColor Yellow
