$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    New-Item -ItemType Directory -Force -Path 'server/build','client/build' | Out-Null
    $serverSources = @(Get-ChildItem -LiteralPath 'server/src' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & javac -encoding UTF-8 -d 'server/build' @serverSources
    if ($LASTEXITCODE -ne 0) { throw 'Server compilation failed.' }
    $clientSources = @(Get-ChildItem -LiteralPath 'client/src' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & javac -encoding UTF-8 --module-path 'client/lib/javafx-sdk-21.0.8/lib' --add-modules javafx.controls,javafx.swing,javafx.web -cp 'client/lib/*' -d 'client/build' @clientSources
    if ($LASTEXITCODE -ne 0) { throw 'Client compilation failed.' }
    Write-Host 'Server and client compilation succeeded.'
} finally {
    Pop-Location
}
