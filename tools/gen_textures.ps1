# Generates the lore pictures (moon, sun, Trian) and the mod icon for Trian-Time!
# Run: powershell -ExecutionPolicy Bypass -File tools\gen_textures.ps1
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$loreDir = Join-Path $root "src\main\resources\assets\triantime\textures\gui\lore"
$iconPath = Join-Path $root "src\main\resources\assets\triantime\icon.png"
New-Item -ItemType Directory -Force -Path $loreDir | Out-Null

function C([string]$hex) { return [System.Drawing.ColorTranslator]::FromHtml($hex) }

# ---------------- moon.png (48x48) ----------------
$moon = New-Object System.Drawing.Bitmap 48, 48
$g = [System.Drawing.Graphics]::FromImage($moon)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.Clear((C "#0C1A3A"))
# frame
$g.DrawRectangle((New-Object System.Drawing.Pen (C "#3A5AA8"), 2), 1, 1, 45, 45)
# stars
$star = New-Object System.Drawing.SolidBrush (C "#E8F0FF")
foreach ($p in @(@(7,8), @(38,10), @(41,30), @(9,36), @(15,44), @(30,42), @(5,22), @(44,20))) {
    $g.FillRectangle($star, $p[0], $p[1], 2, 2)
}
# moon body
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#F4F1DA")), 12, 11, 25, 25)
# craters
$crater = New-Object System.Drawing.SolidBrush (C "#D2CBA8")
$g.FillEllipse($crater, 17, 17, 5, 5)
$g.FillEllipse($crater, 26, 22, 6, 6)
$g.FillEllipse($crater, 19, 27, 4, 4)
$g.Dispose()
$moon.Save((Join-Path $loreDir "moon.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$moon.Dispose()

# ---------------- sun.png (48x48) ----------------
$sun = New-Object System.Drawing.Bitmap 48, 48
$g = [System.Drawing.Graphics]::FromImage($sun)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.Clear((C "#7FC4FF"))
$g.DrawRectangle((New-Object System.Drawing.Pen (C "#3F7FBF"), 2), 1, 1, 45, 45)
$ray = New-Object System.Drawing.SolidBrush (C "#FFB300")
for ($i = 0; $i -lt 8; $i++) {
    $a = $i * [Math]::PI / 4.0
    $x1 = 24 + [Math]::Cos($a) * 12
    $y1 = 24 + [Math]::Sin($a) * 12
    $x2 = 24 + [Math]::Cos($a) * 19
    $y2 = 24 + [Math]::Sin($a) * 19
    $pen = New-Object System.Drawing.Pen (C "#FFB300"), 3
    $g.DrawLine($pen, [float]$x1, [float]$y1, [float]$x2, [float]$y2)
}
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#FF9800")), 13, 13, 22, 22)
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#FFE14D")), 15, 15, 18, 18)
$g.Dispose()
$sun.Save((Join-Path $loreDir "sun.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$sun.Dispose()

# ---------------- trian.png (64x64, transparent) ----------------
$trian = New-Object System.Drawing.Bitmap 64, 64
$g = [System.Drawing.Graphics]::FromImage($trian)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.Clear([System.Drawing.Color]::FromArgb(0, 0, 0, 0))
$outer = @([System.Drawing.Point]::new(32, 4), [System.Drawing.Point]::new(60, 57), [System.Drawing.Point]::new(4, 57))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#0E4A1C")), $outer)
$mid = @([System.Drawing.Point]::new(32, 9), [System.Drawing.Point]::new(56, 55), [System.Drawing.Point]::new(8, 55))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#35C552")), $mid)
$inner = @([System.Drawing.Point]::new(32, 18), [System.Drawing.Point]::new(48, 50), [System.Drawing.Point]::new(16, 50))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#7DFF8F")), $inner)
$core = @([System.Drawing.Point]::new(32, 27), [System.Drawing.Point]::new(41, 46), [System.Drawing.Point]::new(23, 46))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#C8FFD0")), $core)
$g.Dispose()
$trian.Save((Join-Path $loreDir "trian.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$trian.Dispose()

# ---------------- icon.png (128x128) ----------------
$icon = New-Object System.Drawing.Bitmap 128, 128
$g = [System.Drawing.Graphics]::FromImage($icon)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.Clear((C "#07160D"))
$tri1 = @([System.Drawing.Point]::new(64, 10), [System.Drawing.Point]::new(118, 112), [System.Drawing.Point]::new(10, 112))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#0E4A1C")), $tri1)
$tri2 = @([System.Drawing.Point]::new(64, 20), [System.Drawing.Point]::new(110, 108), [System.Drawing.Point]::new(18, 108))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#35C552")), $tri2)
$tri3 = @([System.Drawing.Point]::new(64, 38), [System.Drawing.Point]::new(94, 98), [System.Drawing.Point]::new(34, 98))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#7DFF8F")), $tri3)
$tri4 = @([System.Drawing.Point]::new(64, 56), [System.Drawing.Point]::new(80, 90), [System.Drawing.Point]::new(48, 90))
$g.FillPolygon((New-Object System.Drawing.SolidBrush (C "#C8FFD0")), $tri4)
$g.Dispose()
$icon.Save($iconPath, [System.Drawing.Imaging.ImageFormat]::Png)
$icon.Dispose()

# ---------------- watch.png (16x16 item texture: triantime:watch) ----------------
$itemDir = Join-Path $root "src\main\resources\assets\triantime\textures\item"
New-Item -ItemType Directory -Force -Path $itemDir | Out-Null
$watch = New-Object System.Drawing.Bitmap 16, 16, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($watch)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::None
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::None
$g.Clear([System.Drawing.Color]::FromArgb(0, 0, 0, 0))
# top knob
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#13261a")), 5, 0, 6, 3)
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#ffd34d")), 6, 0, 4, 2)
# body: dark outline, gold rim, dark inner ring, green glowing face
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#13261a")), 1, 2, 13, 13)
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#c9952a")), 2, 3, 11, 11)
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#ffd34d")), 2, 3, 10, 10)
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#0f5a20")), 3, 4, 9, 9)
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#35c552")), 4, 5, 7, 7)
$g.FillEllipse((New-Object System.Drawing.SolidBrush (C "#8dffa0")), 5, 6, 3, 2)
# hands
$hand = New-Object System.Drawing.SolidBrush (C "#0d1f14")
$g.FillRectangle($hand, 7, 6, 1, 3)
$g.FillRectangle($hand, 7, 8, 3, 1)
$g.Dispose()
$watch.Save((Join-Path $itemDir "watch.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$watch.Dispose()

Write-Host "Trian-Time! textures generated."
