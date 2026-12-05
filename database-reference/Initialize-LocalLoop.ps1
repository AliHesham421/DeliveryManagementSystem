[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$SchemaFile,
    [Parameter(Mandatory)][string]$SeedFile,
    [string]$Server = 'localhost,1433',
    [ValidatePattern('^LocalDeliveryMarketplace_[A-Za-z0-9_]{1,80}$')]
    [string]$DatabaseName = 'LocalDeliveryMarketplace_Team_125'
)

$ErrorActionPreference = 'Stop'
$sqlcmd = (Get-Command sqlcmd -CommandType Application | Select-Object -First 1).Source
$helpersFile = Join-Path $PSScriptRoot 'Team_125.sql'
$catalogPattern = '(?i)\bLocalDeliveryMarketplace_Team_\d+\b'
$schema = (Get-Content -LiteralPath $SchemaFile -Raw) -replace $catalogPattern, $DatabaseName
$seed = (Get-Content -LiteralPath $SeedFile -Raw) -replace $catalogPattern, $DatabaseName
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
    OR OBJECT_ID(N'dbo.h_CatalogProducts') IS NULL OR OBJECT_ID(N'dbo.h_CustomerAccount') IS NULL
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
