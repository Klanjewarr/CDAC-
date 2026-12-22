# Session Lifecycle Initialization Script (Harness Engineering)
Write-Host "=== Spring & Hibernate Learning Harness ===" -ForegroundColor Cyan

# Resolve real JDK 21 home (avoiding Oracle javapath shim)
$jdk21 = Get-ChildItem -Path "C:\Program Files\Java\jdk-21*" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jdk21) {
    $env:JAVA_HOME = $jdk21.FullName
    $env:PATH = "$($jdk21.FullName)\bin;$env:PATH"
    Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
}

java -version
Write-Host "`nRunning verification suite (mvnw test)..." -ForegroundColor Yellow
.\mvnw.cmd test
