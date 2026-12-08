$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot/..

$targets = @(
    @{ Name = '1.19.2'; Minecraft = '1.19.2'; Loader = '0.15.11'; FabricApi = '0.76.0+1.19.2'; Vivecraft = '1.19.2-1.3.13-fabric'; Java = '21'; Loom = '1.6.11' },
    @{ Name = '1.20.1'; Minecraft = '1.20.1'; Loader = '0.15.11'; FabricApi = '0.92.2+1.20.1'; Vivecraft = '1.20.1-1.3.13-fabric'; Java = '21'; Loom = '1.6.11' },
    @{ Name = '1.21.1'; Minecraft = '1.21.1'; Loader = '0.19.3'; FabricApi = '0.116.10+1.21.1'; Vivecraft = '1.21.1-1.3.13-fabric'; Java = '21'; Loom = '1.17-SNAPSHOT' }
)

New-Item -ItemType Directory -Path 'releases' -Force | Out-Null

foreach ($target in $targets) {
    Write-Host "Building $($target.Name) ..."
    .\gradlew.bat clean build `
        -Pminecraft_version=$($target.Minecraft) `
        -Ploader_version=$($target.Loader) `
        -Pfabric_api_version=$($target.FabricApi) `
        -Pvivecraft_version=$($target.Vivecraft) `
        -Pjava_version=$($target.Java) `
        -Ploom_version=$($target.Loom)

    $jar = Get-ChildItem -Path 'build/libs' -Filter '*.jar' | Where-Object { $_.Name -notmatch '-sources' -and $_.Name -notmatch '-javadoc' } | Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($jar) {
        Copy-Item $jar.FullName "releases/vronly-$($target.Name).jar" -Force
    }
}

Write-Host 'Built release artifacts:'
Get-ChildItem 'releases' | Select-Object Name, Length
