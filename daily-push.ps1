<#
.SYNOPSIS
    Daily Git commit & push helper with automatic .gitignore safety checks.

.DESCRIPTION
    Scans untracked files before staging to catch:
      - Large files (default: > 50 MB, GitHub warns at 50 MB and blocks at 100 MB)
      - Nested .git repositories (prevents accidental gitlinks/submodules)
      - Archives / installers (*.zip, *.7z, *.rar, *.exe, *.msi)
      - Potential config/secret files (*.env, *.pem, *.key, passwords in properties/json)

    When run interactively, it can append newly found items to .gitignore.
    Supports -DryRun to preview without committing or pushing, and -AutoIgnore
    for unattended / scheduled runs.

.EXAMPLE
    .\daily-push.ps1 -DryRun
    Preview what would be flagged, staged, committed, and pushed.

.EXAMPLE
    .\daily-push.ps1
    Interactive end-of-day push with .gitignore prompts.

.EXAMPLE
    .\daily-push.ps1 -Message "Completed Spring Boot JPA lab"
    Push with a custom commit message.

.EXAMPLE
    .\daily-push.ps1 -AutoIgnore -NonInteractive
    Safe unattended run (e.g., for Windows Task Scheduler). Auto-ignores
    oversized files (> MaxFileSizeMB) and nested .git directories, skips pushing
    only if no changes remain.
#>

[CmdletBinding()]
param(
    [string]$Message = "",
    [int]$MaxFileSizeMB = 50,
    [string]$Remote = "origin",
    [switch]$DryRun,
    [switch]$AutoIgnore,
    [switch]$NonInteractive,
    [switch]$SkipPush
)

$ErrorActionPreference = "Stop"

function Write-Section([string]$Title) {
    Write-Host ""
    Write-Host "=== $Title ===" -ForegroundColor Cyan
}

function Add-GitIgnoreEntry {
    param(
        [string]$Entry,
        [string]$Reason
    )
    $gitIgnorePath = Join-Path $repoRoot ".gitignore"
    if (-not (Test-Path $gitIgnorePath)) {
        New-Item -Path $gitIgnorePath -ItemType File -Force | Out-Null
    }

    $normalized = $Entry.Replace('\', '/').Trim()
    $existing = Get-Content $gitIgnorePath -ErrorAction SilentlyContinue
    if ($existing -contains $normalized) {
        return $false
    }

    if ($DryRun) {
        Write-Host "  [DryRun] Would add to .gitignore: $normalized ($Reason)" -ForegroundColor Yellow
        return $true
    }

    $today = Get-Date -Format "yyyy-MM-dd"
    $contentToAdd = @()
    $header = "# Auto-added by daily-push.ps1 ($today)"
    if (-not ($existing -contains $header)) {
        $raw = Get-Content $gitIgnorePath -Raw -ErrorAction SilentlyContinue
        if ($raw -and -not $raw.EndsWith("`n")) {
            $contentToAdd += ""
        }
        $contentToAdd += $header
    }
    $contentToAdd += $normalized
    Add-Content -Path $gitIgnorePath -Value $contentToAdd -Encoding UTF8
    Write-Host "  [+] Added to .gitignore: $normalized ($Reason)" -ForegroundColor Green
    return $true
}

# 1. Verify we are inside a git repository
$repoRoot = (git rev-parse --show-toplevel 2>$null)
if ($LASTEXITCODE -ne 0 -or -not $repoRoot) {
    Write-Error "Not inside a Git repository."
    exit 1
}
$repoRoot = $repoRoot.Trim().Replace('/', '\')
Push-Location $repoRoot

try {
    $branch = (git branch --show-current).Trim()
    if (-not $branch) {
        Write-Error "HEAD is detached. Checkout a branch before running daily-push."
        exit 1
    }

    Write-Section "Daily Git Push ($branch -> $Remote)"
    if ($DryRun) {
        Write-Host "Mode: DRY RUN (no files modified, nothing committed or pushed)" -ForegroundColor Yellow
    }

    # 2. Check for nested .git repositories not already ignored
    Write-Section "Checking .gitignore hygiene"
    $nestedGitDirs = Get-ChildItem -Path $repoRoot -Directory -Force -Recurse -Filter ".git" -ErrorAction SilentlyContinue |
        Where-Object { $_.FullName -ne (Join-Path $repoRoot ".git") }

    foreach ($gitDir in $nestedGitDirs) {
        $parent = $gitDir.Parent.FullName
        $rel = $parent.Substring($repoRoot.Length).TrimStart('\').Replace('\', '/')
        $ignoreCheck = git check-ignore -q "$rel" 2>$null
        if ($LASTEXITCODE -ne 0) {
            $entry = "/$rel/"
            Write-Host "  [!] Unignored nested Git repo: $entry" -ForegroundColor Yellow
            if ($AutoIgnore) {
                Add-GitIgnoreEntry -Entry $entry -Reason "nested git repo" | Out-Null
            } elseif (-not $NonInteractive) {
                $ans = Read-Host "      Add '$entry' to .gitignore? (y/N)"
                if ($ans -match '^[Yy]') {
                    Add-GitIgnoreEntry -Entry $entry -Reason "nested git repo" | Out-Null
                }
            }
        }
    }

    # 3. Inspect untracked files for large files, archives, and secrets
    $untrackedRaw = git ls-files --others --exclude-standard
    $largeFiles = @()
    $archiveFiles = @()
    $secretWarnings = @()
    $maxBytes = [int64]$MaxFileSizeMB * 1MB

    foreach ($relPath in $untrackedRaw) {
        if (-not $relPath) { continue }
        $fullPath = Join-Path $repoRoot $relPath.Replace('/', '\')
        if (-not (Test-Path $fullPath -PathType Leaf)) { continue }

        $item = Get-Item -LiteralPath $fullPath -Force -ErrorAction SilentlyContinue
        if (-not $item) { continue }

        # Large file check
        if ($item.Length -gt $maxBytes) {
            $mb = [math]::Round($item.Length / 1MB, 2)
            $largeFiles += [PSCustomObject]@{ Path = $relPath; SizeMB = $mb }
        }

        # Archive / installer check
        if ($relPath -match '\.(zip|7z|rar|tar\.gz|exe|msi|iso)$') {
            $mb = [math]::Round($item.Length / 1MB, 2)
            $archiveFiles += [PSCustomObject]@{ Path = $relPath; SizeMB = $mb }
        }

        # Secret / credential heuristic check
        if ($relPath -match '(^|/)(\.env(\..+)?|.*\.(pem|key|pfx))$') {
            $secretWarnings += $relPath
        } elseif ($relPath -match '(application.*\.properties|appsettings.*\.json)$') {
            $text = Get-Content -LiteralPath $fullPath -Raw -ErrorAction SilentlyContinue
            if ($text -and $text -match '(?i)(password|pwd|secret|apikey|api_key|token)\s*[:=]\s*["'']?[^\s"'',}]+') {
                $secretWarnings += "$relPath (contains credential-like key)"
            }
        }
    }

    if ($largeFiles.Count -gt 0) {
        Write-Host "  [!] Found $($largeFiles.Count) untracked file(s) over $MaxFileSizeMB MB:" -ForegroundColor Red
        foreach ($f in $largeFiles) {
            Write-Host "      $($f.Path) ($($f.SizeMB) MB)" -ForegroundColor Red
            $entry = "/$($f.Path)"
            if ($AutoIgnore) {
                Add-GitIgnoreEntry -Entry $entry -Reason "exceeds ${MaxFileSizeMB}MB" | Out-Null
            } elseif (-not $NonInteractive) {
                $ans = Read-Host "      Add '$entry' to .gitignore? (Y/n)"
                if ($ans -notmatch '^[Nn]') {
                    Add-GitIgnoreEntry -Entry $entry -Reason "exceeds ${MaxFileSizeMB}MB" | Out-Null
                }
            }
        }
    }

    if ($archiveFiles.Count -gt 0) {
        Write-Host "  [!] Found $($archiveFiles.Count) untracked archive/installer file(s):" -ForegroundColor Yellow
        foreach ($f in $archiveFiles) {
            Write-Host "      $($f.Path) ($($f.SizeMB) MB)"
            if (-not $NonInteractive -and -not $AutoIgnore) {
                $ans = Read-Host "      Add '/$($f.Path)' to .gitignore? (y/N)"
                if ($ans -match '^[Yy]') {
                    Add-GitIgnoreEntry -Entry "/$($f.Path)" -Reason "archive/installer" | Out-Null
                }
            }
        }
    }

    if ($secretWarnings.Count -gt 0) {
        Write-Host "  [!] Possible secrets detected in untracked files:" -ForegroundColor Magenta
        foreach ($s in $secretWarnings) {
            Write-Host "      $s" -ForegroundColor Magenta
        }
        if (-not $NonInteractive) {
            $ans = Read-Host "      Continue anyway? (y/N)"
            if ($ans -notmatch '^[Yy]') {
                Write-Host "Aborted before staging so you can review those files." -ForegroundColor Yellow
                exit 0
            }
        }
    }

    if ($largeFiles.Count -eq 0 -and $archiveFiles.Count -eq 0 -and $secretWarnings.Count -eq 0) {
        Write-Host "  No large files, archives, or secret patterns found." -ForegroundColor Green
    }

    # 4. Show summary of changes after any .gitignore updates
    Write-Section "Pending Changes"
    $statusLines = git status --short
    if (-not $statusLines) {
        Write-Host "Working tree is clean. Nothing to commit or push." -ForegroundColor Green
        exit 0
    }

    $maxPreview = 30
    $statusLines | Select-Object -First $maxPreview | ForEach-Object { Write-Host "  $_" }
    if ($statusLines.Count -gt $maxPreview) {
        Write-Host "  ... and $($statusLines.Count - $maxPreview) more" -ForegroundColor DarkGray
    }
    Write-Host "Total entries: $($statusLines.Count)" -ForegroundColor Cyan

    # 5. Stage, commit, and push
    if (-not $Message) {
        $Message = "Daily backup: $(Get-Date -Format 'yyyy-MM-dd HH:mm')"
    }

    if ($DryRun) {
        Write-Section "DryRun Summary"
        Write-Host "Would run: git add -A"
        Write-Host "Would run: git commit -m `"$Message`""
        if (-not $SkipPush) {
            Write-Host "Would run: git push $Remote $branch"
        }
        exit 0
    }

    if (-not $NonInteractive) {
        $confirm = Read-Host "`nStage, commit ('$Message'), and push to $Remote/$branch? (Y/n)"
        if ($confirm -match '^[Nn]') {
            Write-Host "Cancelled. No commit was created." -ForegroundColor Yellow
            exit 0
        }
    }

    Write-Section "Staging & Committing"
    git add -A
    if ($LASTEXITCODE -ne 0) { throw "git add failed." }

    git commit -m $Message
    if ($LASTEXITCODE -ne 0) { throw "git commit failed." }

    if ($SkipPush) {
        Write-Host "Commit created. Skipping push (-SkipPush)." -ForegroundColor Green
        exit 0
    }

    Write-Section "Pushing to $Remote/$branch"
    git push $Remote $branch
    if ($LASTEXITCODE -ne 0) { throw "git push failed. Check your connection or pull remote changes first." }

    Write-Host "`nDone! All changes pushed to $Remote/$branch." -ForegroundColor Green
}
finally {
    Pop-Location
}
