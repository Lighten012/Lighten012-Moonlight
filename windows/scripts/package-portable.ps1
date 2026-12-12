# Build an isolated x64 portable folder from a Release build. Never copy a live profile.
param(
    [string]$BuildDir = (Join-Path $PSScriptRoot '..\build'),
    [string]$Destination = (Join-Path $BuildDir 'Lighten012-Moonlight-Windows-x64')
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$build = (Resolve-Path -LiteralPath $BuildDir).Path
if (Test-Path -LiteralPath $Destination) {
    throw "Choose a new destination to avoid mixing in an existing profile."
}
$target = (New-Item -ItemType Directory -Path $Destination).FullName
$exe = Join-Path $build 'app\release\Moonlight.exe'
Copy-Item -LiteralPath $exe -Destination (Join-Path $target 'Lighten012-Moonlight.exe')
Copy-Item -Path (Join-Path $root 'libs\windows\lib\x64\*.dll') -Destination $target
Copy-Item -LiteralPath (Join-Path $build 'AntiHooking\release\AntiHooking.dll') -Destination $target
Copy-Item -LiteralPath (Join-Path $root 'app\SDL_GameControllerDB\gamecontrollerdb.txt') -Destination $target
Copy-Item -LiteralPath (Join-Path $root 'LICENSE'), (Join-Path $root 'Lighten012.md') -Destination $target
$licenses = @{
    'Moonlight-common-c' = 'moonlight-common-c\moonlight-common-c\LICENSE.txt'
    'ENet' = 'moonlight-common-c\moonlight-common-c\enet\LICENSE'
    'NanoRS' = 'moonlight-common-c\moonlight-common-c\nanors\LICENSE'
    'SDL_GameControllerDB' = 'app\SDL_GameControllerDB\LICENSE'
    'qmdnsengine' = 'qmdnsengine\qmdnsengine\LICENSE.txt'
    'h264bitstream' = 'h264bitstream\LICENSE'
}
$notices = (New-Item -ItemType Directory -Path (Join-Path $target 'licenses')).FullName
foreach ($entry in $licenses.GetEnumerator()) {
    Copy-Item -LiteralPath (Join-Path $root $entry.Value) -Destination (Join-Path $notices ($entry.Key + '.txt'))
}
& windeployqt.exe --dir $target --release --qmldir (Join-Path $root 'app\gui') --no-opengl-sw --no-compiler-runtime --no-sql --no-system-d3d-compiler --no-system-dxc-compiler --no-ffmpeg --skip-plugin-types qmltooling $exe
if ($LASTEXITCODE -ne 0) { throw 'windeployqt failed' }
New-Item -Path (Join-Path $target 'portable.dat') -ItemType File | Out-Null
Write-Host "Portable preview ready in $target"

