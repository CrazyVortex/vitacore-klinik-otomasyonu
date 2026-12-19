param([string]$JavaHome = $env:JAVA_HOME, [string]$SQLiteJar)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
if ($JavaHome -and (Test-Path (Join-Path $JavaHome "bin/javac.exe"))) {
    $javac = Join-Path $JavaHome "bin/javac.exe"
    $java = Join-Path $JavaHome "bin/java.exe"
} else {
    $javac = (Get-Command javac -ErrorAction Stop).Source
    $java = (Get-Command java -ErrorAction Stop).Source
}
$tempRoot = Join-Path $env:TEMP ("vitacore-check-" + [guid]::NewGuid().ToString("N"))
$version = "3.54.1.0"
if (-not $SQLiteJar) {
    $candidate = Join-Path $env:USERPROFILE ".m2/repository/org/xerial/sqlite-jdbc/$version/sqlite-jdbc-$version.jar"
    if (Test-Path $candidate) { $SQLiteJar = $candidate }
}
if (-not $SQLiteJar) { throw "SQLite JDBC bulunamadı. IntelliJ'de Maven bağımlılıklarını yenileyin veya -SQLiteJar parametresi verin." }
if (-not (Test-Path $SQLiteJar)) { throw "SQLite JDBC dosyası bulunamadı: $SQLiteJar" }
$classes = Join-Path $tempRoot "classes"
$testHome = Join-Path $tempRoot "profile"
New-Item -ItemType Directory -Force -Path $classes, $testHome | Out-Null
$sources = @(
    Get-ChildItem (Join-Path $root "src") -Recurse -Filter *.java | ForEach-Object FullName
    Get-ChildItem $PSScriptRoot -Filter VitaCoreSelfTest.java | ForEach-Object FullName
    Get-ChildItem $PSScriptRoot -Filter AkilliAsistanSelfTest.java | ForEach-Object FullName
)
& $javac -encoding UTF-8 -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw "Java derlemesi başarısız." }
& $java "--enable-native-access=ALL-UNNAMED" "-Dfile.encoding=UTF-8" -cp "$classes;$SQLiteJar" AkilliAsistanSelfTest
if ($LASTEXITCODE -ne 0) { throw "Akıllı Asistan kontrolleri başarısız." }
foreach ($scenario in @("write", "read", "corrupt", "recover")) {
    & $java "--enable-native-access=ALL-UNNAMED" "-Duser.home=$testHome" -cp "$classes;$SQLiteJar" VitaCoreSelfTest $scenario
    if ($LASTEXITCODE -ne 0) { throw "VitaCore $scenario senaryosu başarısız." }
}
Write-Host "Tüm VitaCore kontrolleri başarılı. Geçici test verisi: $tempRoot"
