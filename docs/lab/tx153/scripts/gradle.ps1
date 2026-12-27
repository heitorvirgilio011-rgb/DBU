# Uso: gradle.ps1 <nome-do-log> <tarefas...>   JDK 17 da pasta DBU-dev e cache do Gradle proprio desta rodada.
param([string]$Log,[Parameter(ValueFromRemainingArguments)][string[]]$Tarefas)
$tx=$PSScriptRoot; $dev=Split-Path (Split-Path $tx)
$env:JAVA_HOME="$dev\jdk17\jdk-17.0.21.1+2"; $env:GRADLE_USER_HOME="$tx\gradle-home"
Push-Location "$tx\projeto"
cmd /c ".\gradlew.bat --console=plain $($Tarefas -join ' ') > `"$tx\logs\$Log.log`" 2>&1"
$c=$LASTEXITCODE; Pop-Location; "gradle saida $c"; exit $c