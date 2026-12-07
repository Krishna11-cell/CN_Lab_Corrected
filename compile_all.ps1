$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaFiles = Get-ChildItem -Path $root -Recurse -Filter "*.java"
if (-not $javaFiles) {
    Write-Error "No Java source files found."
}
foreach ($file in $javaFiles) {
    Push-Location $file.DirectoryName
    try {
        Write-Host "Compiling $($file.Name) ..."
        & javac $file.Name
        if ($LASTEXITCODE -ne 0) {
            throw "Compilation failed: $($file.FullName)"
        }
    }
    finally {
        Pop-Location
    }
}
Write-Host "`nAll $($javaFiles.Count) Java source files compiled successfully." -ForegroundColor Green
