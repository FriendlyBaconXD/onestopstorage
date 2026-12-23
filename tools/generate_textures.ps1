# Generates the placeholder 16x16 block textures for One-Stop Storage.
# Run from anywhere: powershell -File tools\generate_textures.ps1
Add-Type -AssemblyName System.Drawing

$repoRoot = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path $repoRoot "src\main\resources\assets\onestopstorage\textures\block"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$palette = @{
    '.' = $null
    'K' = '#141519'
    'M' = '#3C3F47'
    'R' = '#B23A3A'
    'W' = '#E8B3A9'
    'D' = '#1A1C20'
    'S' = '#565A63'
    'H' = '#6A6F7A'
    'P' = '#4E525C'
}

$textures = @{
    'controller' = @(
        'KKKKKKKKKKKKKKKK',
        'KMMMMMMMMMMMMMMK',
        'KMRRRRRRRRRRRRMK',
        'KMRWWWWWWWWWWRMK',
        'KMRRRRRRRRRRRRMK',
        'KMRWWWWWWWWWWRMK',
        'KMRRRRRRRRRRRRMK',
        'KMRWWWWWWWWWWRMK',
        'KMRRRRRRRRRRRRMK',
        'KMRWWWWWWWWWWRMK',
        'KMRRRRRRRRRRRRMK',
        'KMRWWWWWWWWWWRMK',
        'KMRRRRRRRRRRRRMK',
        'KMMMMMMMMMMMMMMK',
        'KKKKKKKKKKKKKKKK',
        '................'
    )
    'cable' = @(
        '................',
        '................',
        '................',
        '................',
        '................',
        '................',
        '.......HH.......',
        '.......PP.......',
        'HHHHHHHPPHHHHHHH',
        'HHHHHHHPPHHHHHHH',
        '.......PP.......',
        '.......HH.......',
        '................',
        '................',
        '................',
        '................'
    )
    'pipe' = @(
        'MMMMMMMMMMMMMMMM',
        'MSSSSSSSSSSSSSSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSHHHHHHHHHHHHSM',
        'MSSSSSSSSSSSSSSM',
        'MMMMMMMMMMMMMMMM'
    )
    'storage_unit' = @(
        'KKKKKKKKKKKKKKKK',
        'KMMMMMMMMMMMMMMK',
        'KMSKKKKKKKKKKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKKKKKKKKKKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKKKKKKKKKKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKKKKKKKKKKSMK',
        'KMRRRRRRRRRRRRMK',
        'KMMMMMMMMMMMMMMK',
        'KKKKKKKKKKKKKKKK',
        '................'
    )
    'terminal' = @(
        'KKKKKKKKKKKKKKKK',
        'KMMMMMMMMMMMMMMK',
        'KMSDDDDDDDDDDSMK',
        'KMSDDDDDDDDDDSMK',
        'KMSDRRDRRDRRDSMK',
        'KMSDDDDDDDDDDSMK',
        'KMSDRRDRRDRRDSMK',
        'KMSDDDDDDDDDDSMK',
        'KMSDRRDRRDRRDSMK',
        'KMSDDDDDDDDDDSMK',
        'KMSDDDDDDDDDDSMK',
        'KMSRRRRRRRRRRSMK',
        'KMMMMMMMMMMMMMMK',
        'KKKKKKKKKKKKKKKK',
        '................',
        '................'
    )
}

foreach ($name in $textures.Keys) {
    $rows = $textures[$name]
    if ($rows.Count -ne 16) { throw "$name has $($rows.Count) rows, expected 16" }
    $bitmap = New-Object System.Drawing.Bitmap 16, 16
    for ($y = 0; $y -lt 16; $y++) {
        $row = $rows[$y]
        if ($row.Length -ne 16) { throw "$name row $y has length $($row.Length), expected 16" }
        for ($x = 0; $x -lt 16; $x++) {
            $key = $row.Substring($x, 1)
            if (-not $palette.ContainsKey($key)) { throw "$name uses unknown palette key '$key'" }
            $hex = $palette[$key]
            if ($null -eq $hex) {
                $bitmap.SetPixel($x, $y, [System.Drawing.Color]::Transparent)
            } else {
                $bitmap.SetPixel($x, $y, [System.Drawing.ColorTranslator]::FromHtml($hex))
            }
        }
    }
    $path = Join-Path $outDir "$name.png"
    $bitmap.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bitmap.Dispose()
    Write-Host "wrote $path"
}
