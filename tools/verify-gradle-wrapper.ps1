$ErrorActionPreference = "Stop"
$expected = "3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98"
$jar = Join-Path $PSScriptRoot "..\mod\gradle\wrapper\gradle-wrapper.jar"
$jar = [System.IO.Path]::GetFullPath($jar)
if (-not (Test-Path -LiteralPath $jar -PathType Leaf)) { throw "Wrapper JAR not found: $jar" }
$actual = (Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash.ToLowerInvariant()
Write-Output "file=$jar"
Write-Output "expected=$expected"
Write-Output "actual=$actual"
if ($actual -ne $expected) { throw "BLOCKED: Gradle Wrapper JAR SHA-256 mismatch." }
Write-Output "PASS: official Gradle 9.8.2 Wrapper JAR checksum matches."
