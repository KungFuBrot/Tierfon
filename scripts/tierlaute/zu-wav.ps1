# Wandelt Audiodateien mit dem in Windows eingebauten Media Foundation in WAV um
# (Mono, 22050 Hz, 16 Bit), ohne zusätzliche Programme. Aufruf aus PowerShell 5.1:
#   zu-wav.ps1 -Pairs "quelle.mp3|ziel.wav", ...
# Aufruf: to-mp3.ps1 -Pairs "quelle.wav|ziel.mp3", ...   (Ziele werden überschrieben)
param([string[]]$Pairs, [string]$Quality = "Medium")
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Storage.StorageFile, Windows.Storage, ContentType = WindowsRuntime]
$null = [Windows.Media.Transcoding.MediaTranscoder, Windows.Media, ContentType = WindowsRuntime]
$null = [Windows.Media.MediaProperties.MediaEncodingProfile, Windows.Media, ContentType = WindowsRuntime]
$null = [Windows.Media.MediaProperties.AudioEncodingProperties, Windows.Media, ContentType = WindowsRuntime]

$asTaskOp = [System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and
    $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' } | Select-Object -First 1
$asTaskAction = [System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and
    $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncActionWithProgress`1' } | Select-Object -First 1

function Wait-Op($op, [Type]$type) {
    $t = $asTaskOp.MakeGenericMethod($type).Invoke($null, @($op))
    $t.Wait(-1) | Out-Null
    $t.Result
}

$profile = [Windows.Media.MediaProperties.MediaEncodingProfile]::CreateWav(
    [Windows.Media.MediaProperties.AudioEncodingQuality]::$Quality)
$profile.Audio = [Windows.Media.MediaProperties.AudioEncodingProperties]::CreatePcm(22050, 1, 16)
$transcoder = New-Object Windows.Media.Transcoding.MediaTranscoder
foreach ($pair in $Pairs) {
    $src, $dst = $pair -split '\|'
    $dir = Split-Path $dst
    New-Item -ItemType Directory -Force $dir | Out-Null
    if (-not (Test-Path $dst)) { New-Item -ItemType File $dst | Out-Null }
    $in = Wait-Op ([Windows.Storage.StorageFile]::GetFileFromPathAsync($src)) ([Windows.Storage.StorageFile])
    $out = Wait-Op ([Windows.Storage.StorageFile]::GetFileFromPathAsync($dst)) ([Windows.Storage.StorageFile])
    $prep = Wait-Op ($transcoder.PrepareFileTranscodeAsync($in, $out, $profile)) ([Windows.Media.Transcoding.PrepareTranscodeResult])
    if (-not $prep.CanTranscode) { throw "Kann nicht umwandeln: $src ($($prep.FailureReason))" }
    $task = $asTaskAction.MakeGenericMethod([double]).Invoke($null, @($prep.TranscodeAsync()))
    $task.Wait(-1) | Out-Null
    "{0:N1} MB  {1}" -f ((Get-Item $dst).Length / 1MB), (Split-Path $dst -Leaf)
}
