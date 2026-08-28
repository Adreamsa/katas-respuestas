<#
    Compila y ejecuta las katas sin necesidad de abrir IntelliJ.

        .\run.ps1              # compila y corre las tres
        .\run.ps1 2            # solo la kata 2
        .\run.ps1 2b           # la version express de la kata 2 (Notificador)
        .\run.ps1 -Detalle     # muestra todas las lineas de prueba, no solo el resumen

    Compila a out\production\katas, que es la misma carpeta que usa IntelliJ,
    para que las dos formas de ejecutar no se estorben.
#>
param(
    [ValidateSet('1', '2', '2b', '3', 'todas')]
    [string] $Kata = 'todas',

    [switch] $Detalle
)

$ErrorActionPreference = 'Stop'

$raiz = $PSScriptRoot
$src  = Join-Path $raiz 'src'
$bin  = Join-Path $raiz 'out\production\katas'

$katas = @(
    [pscustomobject]@{ Num = '1'; Nombre = 'Kata 1 - TarjetaPrepago'; Main = 'kata1_tarjeta.MainTarjeta'   }
    [pscustomobject]@{ Num = '2'; Nombre = 'Kata 2 - Cobrador';       Main = 'kata2_cobrador.MainCobrador' }
    [pscustomobject]@{ Num = '3'; Nombre = 'Kata 3 - AgendaDeSala';   Main = 'kata3_agenda.MainAgenda'     }
)

# La 2b es la version express de la kata 2. No entra en 'todas' a proposito:
# es una alternativa a la kata 2, no una cuarta kata. Se pide por nombre.
$extras = @(
    [pscustomobject]@{ Num = '2b'; Nombre = 'Kata 2B - Notificador'; Main = 'kata2b_notificador.MainNotificador' }
)

# ---------------------------------------------------------------- comprobaciones

if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    Write-Host "No encontre 'javac' en el PATH." -ForegroundColor Red
    Write-Host "Instala un JDK (21 o mas nuevo) o agrega %JAVA_HOME%\bin al PATH."
    exit 1
}

if (-not (Test-Path $src)) {
    Write-Host "No encontre la carpeta 'src' junto a este script." -ForegroundColor Red
    exit 1
}

$seleccionadas = if ($Kata -eq 'todas') { $katas } else { ($katas + $extras) | Where-Object Num -eq $Kata }

# ---------------------------------------------------------------- compilar

Write-Host ''
Write-Host 'Compilando...' -ForegroundColor Cyan

$fuentes = Get-ChildItem -Path $src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
if ($fuentes.Count -eq 0) {
    Write-Host "No hay archivos .java bajo 'src'." -ForegroundColor Red
    exit 1
}

if (-not (Test-Path $bin)) { New-Item -ItemType Directory -Path $bin -Force | Out-Null }

& javac -d $bin @fuentes
if ($LASTEXITCODE -ne 0) {
    Write-Host ''
    Write-Host 'La compilacion fallo. No se ejecuto ninguna kata.' -ForegroundColor Red
    exit 1
}
Write-Host ("  {0} clases compiladas" -f $fuentes.Count) -ForegroundColor DarkGray

# ---------------------------------------------------------------- ejecutar

$resumen = @()

foreach ($k in $seleccionadas) {
    Write-Host ''
    Write-Host ('=' * 62)
    Write-Host $k.Nombre -ForegroundColor Cyan
    Write-Host ('=' * 62)

    $salida = & java -cp $bin $k.Main 2>&1
    $lineas = $salida -split "`r?`n"

    $ok    = @($lineas | Where-Object { $_ -like 'OK*'    }).Count
    $falla = @($lineas | Where-Object { $_ -like 'FALLA*' }).Count

    if ($Detalle) {
        $lineas | ForEach-Object { Write-Host $_ }
    }
    else {
        # sin -Detalle solo se muestran las que fallaron, que son las que importan
        $lineas | Where-Object { $_ -like 'FALLA*' } | ForEach-Object {
            Write-Host $_ -ForegroundColor Red
        }
        if ($falla -eq 0) {
            Write-Host ("  {0} aserciones, ninguna fallo" -f $ok) -ForegroundColor DarkGray
        }
    }

    $veredicto = if ($falla -eq 0) { 'PASARON' } else { 'FALLARON' }
    $color     = if ($falla -eq 0) { 'Green' }   else { 'Red' }
    Write-Host ''
    Write-Host ("  {0}   ({1} OK, {2} FALLA)" -f $veredicto, $ok, $falla) -ForegroundColor $color

    $resumen += [pscustomobject]@{
        Kata       = $k.Nombre
        Aserciones = $ok + $falla
        OK         = $ok
        FALLA      = $falla
    }
}

# ---------------------------------------------------------------- resumen

Write-Host ''
Write-Host ('=' * 62)
Write-Host 'RESUMEN' -ForegroundColor Cyan
Write-Host ('=' * 62)
$resumen | Format-Table -AutoSize

$totalFallas = ($resumen | Measure-Object -Property FALLA -Sum).Sum
$totalOk     = ($resumen | Measure-Object -Property OK    -Sum).Sum

if ($totalFallas -eq 0) {
    Write-Host ("TODO EN VERDE - {0} aserciones" -f $totalOk) -ForegroundColor Green
    exit 0
}
else {
    Write-Host ("HAY FALLAS - {0} aserciones fallidas" -f $totalFallas) -ForegroundColor Red
    Write-Host 'Corre con -Detalle para ver todas las lineas.'
    exit 1
}
