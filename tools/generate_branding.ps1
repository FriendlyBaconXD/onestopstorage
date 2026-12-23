# Generates the Modrinth icon and gallery image from the mod's own textures.
# Run from anywhere: powershell -File tools\generate_branding.ps1
Add-Type -AssemblyName System.Drawing

$repoRoot = Split-Path -Parent $PSScriptRoot
$texDir = Join-Path $repoRoot "src\main\resources\assets\onestopstorage\textures\block"
$outDir = Join-Path $repoRoot "art"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$accent = [System.Drawing.ColorTranslator]::FromHtml("#B23A3A")
$panel = [System.Drawing.ColorTranslator]::FromHtml("#1B1C21")
$panel2 = [System.Drawing.ColorTranslator]::FromHtml("#26282E")
$text = [System.Drawing.ColorTranslator]::FromHtml("#E8E6E1")

function Load-Tex([string]$name) {
    [System.Drawing.Image]::FromFile((Join-Path $texDir "$name.png"))
}

function Draw-Scaled($graphics, $image, $x, $y, $scale) {
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
    $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
    $graphics.DrawImage($image, $x, $y, $image.Width * $scale, $image.Height * $scale)
}

# ---- icon 512x512 ----
$icon = New-Object System.Drawing.Bitmap 512, 512
$g = [System.Drawing.Graphics]::FromImage($icon)
$g.Clear($panel)
$g.FillRectangle((New-Object System.Drawing.SolidBrush $panel2), 16, 16, 480, 480)
$g.DrawRectangle((New-Object System.Drawing.Pen $accent, 12), 10, 10, 492, 492)

$controller = Load-Tex "controller"
Draw-Scaled $g $controller 64 64 24
$controller.Dispose()

$terminal = Load-Tex "terminal"
Draw-Scaled $g $terminal 320 320 10
$terminal.Dispose()

$g.Dispose()
$icon.Save((Join-Path $outDir "icon.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$icon.Dispose()

# ---- gallery 1280x720 ----
$gallery = New-Object System.Drawing.Bitmap 1280, 720
$g = [System.Drawing.Graphics]::FromImage($gallery)
$g.Clear($panel)
$g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
$g.FillRectangle((New-Object System.Drawing.SolidBrush $panel2), 24, 24, 1232, 672)
$g.DrawRectangle((New-Object System.Drawing.Pen $accent, 6), 24, 24, 1232, 672)

$titleFont = New-Object System.Drawing.Font "Segoe UI", 56, ([System.Drawing.FontStyle]::Bold)
$subFont = New-Object System.Drawing.Font "Segoe UI", 24
$brushAccent = New-Object System.Drawing.SolidBrush $accent
$brushText = New-Object System.Drawing.SolidBrush $text
$g.DrawString("Bacon's One-Stop Storage", $titleFont, $brushAccent, 72, 120)
$g.DrawString("Digital networks - physical storage - auto-sorting - portable storage", $subFont, $brushText, 78, 220)
$g.DrawString("Minecraft 1.21.1 - NeoForge", $subFont, $brushText, 78, 264)

$x = 72
foreach ($name in @("controller", "cable", "storage_unit", "terminal", "pipe")) {
    $image = Load-Tex $name
    Draw-Scaled $g $image $x 430 10
    $x += $image.Width * 10 + 24
    $image.Dispose()
}

$g.Dispose()
$gallery.Save((Join-Path $outDir "gallery_1.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$gallery.Dispose()

Get-ChildItem $outDir | Select-Object Name, Length
