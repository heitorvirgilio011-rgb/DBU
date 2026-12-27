# Uso: testar-jar.ps1 <nome>   Abre o JAR de entrega no Forge 47.4.32 da instancia descartavel, entra no mundo de laboratorio, fotografa e fecha.
# Modo local (sem conta nem servidor), como o runClient do Forge. Nao toca no .minecraft real.
param([string]$Nome='jar',[int]$Limite=150)
$ErrorActionPreference='Stop'; $tx=$PSScriptRoot; $dev=Split-Path (Split-Path $tx); $inst="$tx\instancia"; $jogo="$inst\jogo"
$id='1.20.1-forge-47.4.32'; $java="$dev\jdk17\jdk-17.0.21.1+2\bin\java.exe"
$jar=@(Get-ChildItem "$tx\entrega" -Filter '*.jar'); if($jar.Count -ne 1){throw "esperava 1 JAR em entrega, achei $($jar.Count)"}
New-Item -ItemType Directory -Force "$jogo\mods","$jogo\saves" | Out-Null
Get-ChildItem "$jogo\mods" -Filter 'dbuexperimental-*.jar' | Remove-Item -Confirm:$false; Copy-Item $jar[0].FullName "$jogo\mods"
if(-not (Test-Path "$jogo\saves\tx84")){ Copy-Item "$dev\lab\TX103-OLHOS\projeto\run\saves\tx84" "$jogo\saves\tx84" -Recurse }
if(-not (Test-Path "$jogo\options.txt")){ Copy-Item "$dev\lab\TX103-OLHOS\projeto\run\options.txt" $jogo }
if(-not (Test-Path "$inst\versions\$id\$id.jar")){ Copy-Item "$inst\versions\1.20.1\1.20.1.jar" "$inst\versions\$id\$id.jar" }
$f=[IO.File]::ReadAllText("$inst\versions\$id\$id.json") | ConvertFrom-Json; $m=[IO.File]::ReadAllText("$inst\versions\1.20.1\1.20.1.json") | ConvertFrom-Json
$vistos=@{}; $cp=@()
foreach($l in @($f.libraries)+@($m.libraries)){
  $ok=$true; if($l.rules){ $ok=$false; foreach($r in $l.rules){ if(-not $r.os -or $r.os.name -eq 'windows'){ $ok=$r.action -eq 'allow' } } }
  $p=$l.name -split ':'; $k="$($p[0]):$($p[1]):$($p[3])"
  if($ok -and $l.downloads.artifact -and $l.name -notmatch 'natives-windows-(arm64|x86)$' -and -not $vistos[$k]){ $vistos[$k]=1; $cp+="$inst\libraries\$($l.downloads.artifact.path)" } }
$cp+="$inst\versions\$id\$id.jar"
function Expand-Arg([string]$a){ $a.Replace('${library_directory}',"$inst\libraries").Replace('${classpath_separator}',';').Replace('${version_name}',$id) }
$a=@('-Xmx2G',"-Djava.library.path=$inst\natives","-Dminecraft.launcher.brand=dbu-lab","-Dminecraft.launcher.version=1")
$a+=$f.arguments.jvm | ForEach-Object { Expand-Arg $_ }
$a+=@('-cp',($cp -join ';'),$f.mainClass)
$a+=$f.arguments.game
$a+=@('--username','DbuLab','--uuid','00000000-0000-0000-0000-000000000000','--accessToken','0','--version',$id,'--gameDir',$jogo,'--assetsDir',"$inst\assets",'--assetIndex',$m.assetIndex.id,'--userType','legacy','--versionType','lab','--width','1280','--height','720','--quickPlaySingleplayer','tx84')
$arq="$tx\logs\$Nome-args.txt"; [IO.File]::WriteAllLines($arq,[string[]]($a | ForEach-Object { '"'+$_.Replace('\','/')+'"' }))
$log="$jogo\logs\latest.log"; if(Test-Path $log){ Remove-Item $log -Confirm:$false }
Add-Type -ReferencedAssemblies System.Drawing -TypeDefinition 'using System;using System.Drawing;using System.Runtime.InteropServices;public class Janela{[DllImport("user32.dll")]static extern bool GetClientRect(IntPtr h,out R r);[DllImport("user32.dll")]static extern bool PrintWindow(IntPtr h,IntPtr d,uint f);struct R{public int l,t,r,b;}public static void Foto(IntPtr h,string a){R r;GetClientRect(h,out r);using(var b=new Bitmap(Math.Max(1,r.r),Math.Max(1,r.b)))using(var g=Graphics.FromImage(b)){var d=g.GetHdc();PrintWindow(h,d,3);g.ReleaseHdc(d);b.Save(a);}}}'
$t=Get-Date; $p=Start-Process $java -ArgumentList "@$($arq.Replace('\','/'))" -WorkingDirectory $jogo -PassThru -RedirectStandardOutput "$tx\logs\$Nome-saida.log" -RedirectStandardError "$tx\logs\$Nome-erro.log"; $null=$p.Handle
$dentro=$false
while(-not $p.HasExited -and ((Get-Date)-$t).TotalSeconds -lt $Limite){ Start-Sleep -Milliseconds 500; if((Test-Path $log) -and (Select-String $log -Pattern 'joined the game|logged in with entity id' -Quiet)){ $dentro=$true; break } }
"entrou no mundo: $dentro em $([int]((Get-Date)-$t).TotalSeconds)s"
if($dentro){ Start-Sleep 8; $p.Refresh(); [Janela]::Foto($p.MainWindowHandle,"$tx\entrega\jogo-com-o-jar.png"); $null=$p.CloseMainWindow(); $null=$p.WaitForExit(30000) }
if(-not $p.HasExited){ 'nao fechou sozinho: encerrando so este processo'; $p.Kill(); $p.WaitForExit() }
"saida $($p.ExitCode)"
if(Test-Path $log){ Copy-Item $log "$tx\logs\$Nome-latest.log"; Copy-Item "$jogo\logs\debug.log" "$tx\logs\$Nome-debug.log" -ErrorAction SilentlyContinue }
Select-String "$tx\logs\$Nome-latest.log" -Pattern 'ModLauncher running|Forge mod loading|dbuexperimental|DBU|joined the game|Stopping|/ERROR\]|/FATAL\]' | Select-Object -First 30 | ForEach-Object Line
"crash-reports: $(Test-Path "$jogo\crash-reports")"
if(-not $dentro -or $p.ExitCode){ Get-Content "$tx\logs\$Nome-erro.log" -TotalCount 25; exit 1 }
