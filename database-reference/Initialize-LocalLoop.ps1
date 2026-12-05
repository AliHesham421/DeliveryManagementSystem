[CmdletBinding(DefaultParameterSetName = 'Course')]
param(
    [Parameter(Mandatory, ParameterSetName = 'Course')][string]$SeedFile,
    [Parameter(Mandatory, ParameterSetName = 'Demo')][switch]$UseDemoSeed,
    [string]$Server = 'localhost,1433',
    [ValidatePattern('^LocalDeliveryMarketplace_[A-Za-z0-9_]{1,80}$')]
    [string]$DatabaseName = 'LocalDeliveryMarketplace_Team_125'
)

$ErrorActionPreference = 'Stop'
$sqlcmd = (Get-Command sqlcmd -CommandType Application | Select-Object -First 1).Source
$schemaFile = Join-Path $PSScriptRoot 'MS3_Database_Solution.sql'
$helpersFile = Join-Path $PSScriptRoot 'Team_125.sql'
if ($UseDemoSeed) {
    $SeedFile = Join-Path $PSScriptRoot 'LocalDeliveryMarketplace_Demo_Seed_Data.sql'
}
$schema = (Get-Content -LiteralPath $schemaFile -Raw).Replace('LocalDeliveryMarketplace_Team_00', $DatabaseName)
$seed = Get-Content -LiteralPath $SeedFile -Raw
$seed = $seed.Replace('LocalDeliveryMarketplace_Team_00', $DatabaseName).Replace('LocalDeliveryMarketplace_Team_125', $DatabaseName)
$helpers = Get-Content -LiteralPath $helpersFile -Raw
$sqlFile = [IO.Path]::GetTempFileName()

try {
    [IO.File]::WriteAllText($sqlFile, @"
IF DB_ID('$DatabaseName') IS NOT NULL
    THROW 50001, 'The target database already exists. Choose a fresh database name.', 1;
GO
$schema
GO
USE [$DatabaseName];
GO
$seed
GO
USE [$DatabaseName];
GO
$helpers
GO
IF OBJECT_ID(N'dbo.h_CheckoutQuote') IS NULL OR OBJECT_ID(N'dbo.h_ZoneComparison') IS NULL
    OR OBJECT_ID(N'dbo.h_MyFavoriteBusinesses') IS NULL OR OBJECT_ID(N'dbo.h_ProductCategories') IS NULL
    THROW 50002, 'Some LocalLoop SQL helpers are missing.', 1;
GO
"@)
    & $sqlcmd -S $Server -E -C -l 5 -d master -b -i $sqlFile
    if ($LASTEXITCODE -ne 0) {
        throw 'SQL Server could not finish setup. Review the SQL errors above before retrying.'
    }
    Write-Output "LocalLoop database initialized: $DatabaseName"
} finally {
    Remove-Item -LiteralPath $sqlFile
}
