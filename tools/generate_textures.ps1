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
    'B' = '#3E2C1C'
    'c' = '#5C422A'
    'L' = '#7A5A38'
    'E' = '#2A1D12'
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
    'drawer_front' = @(
        'BBBBBBBBBBBBBBBB',
        'BLccccccccccccLB',
        'BcBBBBBBBBBBBBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBEEEEEEEEEEBcB',
        'BcBBBBBBBBBBBBcB',
        'BLccccccccccccLB',
        'BBBBBBBBBBBBBBBB',
        'BBBBBBBBBBBBBBBB'
    )
    'drawer_side' = @(
        'BBBBBBBBBBBBBBBB',
        'BccccccccccccccB',
        'BcLLLLLLLLLLLLcB',
        'BcLLccccccccLLcB',
        'BcLLccccccccLLcB',
        'BcLLLLLLLLLLLLcB',
        'BcLLLLLLLLLLLLcB',
        'BcLLccccccccLLcB',
        'BcLLccccccccLLcB',
        'BcLLLLLLLLLLLLcB',
        'BcLLLLLLLLLLLLcB',
        'BcLLccccccccLLcB',
        'BcLLccccccccLLcB',
        'BcLLLLLLLLLLLLcB',
        'BccccccccccccccB',
        'BBBBBBBBBBBBBBBB'
    )
    'drawer_top' = @(
        'BBBBBBBBBBBBBBBB',
        'BLLLLLLLLLLLLLLB',
        'BLccccccccccccLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLcLLLLLLLLLLcLB',
        'BLccccccccccccLB',
        'BLLLLLLLLLLLLLLB',
        'BBBBBBBBBBBBBBBB'
    )
    'barrel_side' = @(
        'BBBBBBBBBBBBBBBB',
        'BccLLccLLccLLccB',
        'BccLLccLLccLLccB',
        'BccLLccLLccLLccB',
        'BccLLccLLccLLccB',
        'MMMMMMMMMMMMMMMM',
        'MSSSSSSSSSSSSSSM',
        'MMMMMMMMMMMMMMMM',
        'BccLLccLLccLLccB',
        'BccLLccLLccLLccB',
        'BccLLccLLccLLccB',
        'BccLLccLLccLLccB',
        'MMMMMMMMMMMMMMMM',
        'MSSSSSSSSSSSSSSM',
        'MMMMMMMMMMMMMMMM',
        'BBBBBBBBBBBBBBBB'
    )
    'barrel_top' = @(
        'BBBBBBBBBBBBBBBB',
        'BLLLLLLLLLLLLLLB',
        'BLccccccccccccLB',
        'BLcMMMMMMMMMMcLB',
        'BLcMSSSSSSSSMcLB',
        'BLcMSccccccSMcLB',
        'BLcMSccccccSMcLB',
        'BLcMSccccccSMcLB',
        'BLcMSccccccSMcLB',
        'BLcMSccccccSMcLB',
        'BLcMSccccccSMcLB',
        'BLcMSSSSSSSSMcLB',
        'BLcMMMMMMMMMMcLB',
        'BLccccccccccccLB',
        'BLLLLLLLLLLLLLLB',
        'BBBBBBBBBBBBBBBB'
    )
    'storage_interface' = @(
        'KKKKKKKKKKKKKKKK',
        'KMMMMMMMMMMMMMMK',
        'KMSHHHHHHHHHHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHDDRRRRDDHSMK',
        'KMSHDDRRRRDDHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHDDDDDDDDHSMK',
        'KMSHHHHHHHHHHSMK',
        'KMMMMMMMMMMMMMMK',
        'KKKKKKKKKKKKKKKK'
    )
    'drive' = @(
        'KKKKKKKKKKKKKKKK',
        'KMMMMMMMMMMMMMMK',
        'KMSSSSSSSSSSSSMK',
        'KMSKKKKKKKKKKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKDRRRRRRDKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKKKKKKKKKKSMK',
        'KMSKKKKKKKKKKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKDRRRRRRDKSMK',
        'KMSKDDDDDDDDKSMK',
        'KMSKKKKKKKKKKSMK',
        'KMSSSSSSSSSSSSMK',
        'KMMMMMMMMMMMMMMK',
        'KKKKKKKKKKKKKKKK'
    )
}

$itemTextures = @{
    'backpack' = @(
        '................',
        '.....BBBBBB.....',
        '....BccccccB....',
        '...BcBBBBBcB....',
        '...Bcc...ccB....',
        '...BBBBBBBBBB...',
        '...BLLLLLLLLB...',
        '...BLccccccLB...',
        '...BLcMMMMcLB...',
        '...BLcMRRMcLB...',
        '...BLccccccLB...',
        '...BLLLLLLLLB...',
        '...BBBBBBBBBB...',
        '................',
        '................',
        '................'
    )
    'network_card' = @(
        '................',
        '................',
        '................',
        '..KKKKKKKKKKKK..',
        '..KMMMMMMMMMMK..',
        '..KMSHHHHHHSMK..',
        '..KMSHRRRRHSMK..',
        '..KMSHRWWRHSMK..',
        '..KMSHRRRRHSMK..',
        '..KMSHHHHHHSMK..',
        '..KMMMMMMMMMMK..',
        '..KKKKKKKKKKKK..',
        '................',
        '................',
        '................',
        '................'
    )
    'storage_cell' = @(
        '................',
        '................',
        '..KKKKKKKKKKKK..',
        '..KMMMMMMMMMMK..',
        '..KMSSSSSSSSMK..',
        '..KMSHHHHHHSMK..',
        '..KMSHRRRRHSMK..',
        '..KMSHRWWRHSMK..',
        '..KMSHRRRRHSMK..',
        '..KMSHHHHHHSMK..',
        '..KMSSSSSSSSMK..',
        '..KMMMMMMMMMMK..',
        '..KKKKKKKKKKKK..',
        '................',
        '................',
        '................'
    )
}

function Write-Texture([string]$name, $rows, [string]$targetDir) {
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
    $path = Join-Path $targetDir "$name.png"
    $bitmap.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bitmap.Dispose()
    Write-Host "wrote $path"
}

foreach ($name in $textures.Keys) {
    Write-Texture $name $textures[$name] $outDir
}

$itemOutDir = Join-Path $repoRoot "src\main\resources\assets\onestopstorage\textures\item"
New-Item -ItemType Directory -Force -Path $itemOutDir | Out-Null
foreach ($name in $itemTextures.Keys) {
    Write-Texture $name $itemTextures[$name] $itemOutDir
}
