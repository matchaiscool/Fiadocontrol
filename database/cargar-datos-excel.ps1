# Carga en la aplicacion los dos casos del Excel validador y compara los resultados.
# Entradas: se leen del Excel. Calculos: los hace el backend. Esperados: se leen del Excel.
# Se puede ejecutar varias veces: reutiliza los clientes y compras ya creados.
param(
    [string]$Excel,
    [string]$Url = 'http://localhost',
    [Parameter(Mandatory = $true)][string]$Correo,
    [Parameter(Mandatory = $true)][string]$Clave
)
$ErrorActionPreference = 'Stop'
if (-not $Excel) { $Excel = Join-Path $PSScriptRoot '..\contexto\Validador de los 2 juegos de datos de prueba.xlsx' }
$inv = [Globalization.CultureInfo]::InvariantCulture
Add-Type -AssemblyName System.IO.Compression

# --- Lectura del Excel -------------------------------------------------------
function Read-Hojas([string]$ruta) {
    # ReadWrite permite leerlo aunque este abierto en Excel
    $fs = New-Object IO.FileStream((Resolve-Path $ruta).Path, 'Open', 'Read', 'ReadWrite')
    $zip = New-Object IO.Compression.ZipArchive($fs)
    try {
        $leer = { param($n) $r = New-Object IO.StreamReader($zip.GetEntry($n).Open()); [xml]$r.ReadToEnd(); $r.Close() }
        $libro = & $leer 'xl/workbook.xml'
        $rels = & $leer 'xl/_rels/workbook.xml.rels'
        $hojas = @{}
        foreach ($h in $libro.workbook.sheets.sheet) {
            $id = $h.GetAttribute('id', 'http://schemas.openxmlformats.org/officeDocument/2006/relationships')
            $destino = ($rels.Relationships.Relationship | Where-Object { $_.Id -eq $id }).Target
            $xml = & $leer ('xl/' + ($destino -replace '^/?xl/', ''))
            $celdas = @{}
            foreach ($c in $xml.GetElementsByTagName('c')) {
                $v = $c.SelectSingleNode("*[local-name()='v']")
                if ($v -and $c.GetAttribute('t') -notin 's', 'str', 'e') {
                    $celdas[$c.GetAttribute('r')] = [decimal]::Parse($v.InnerText, 'Float', $inv)
                }
            }
            $hojas[$h.name] = $celdas
        }
        return $hojas
    } finally { $zip.Dispose(); $fs.Dispose() }
}
function Get-Fecha($n) { [DateTime]::FromOADate([double]$n).ToString('yyyy-MM-dd') }
function Get-Dia($n) { [DateTime]::FromOADate([double]$n).Day }

# --- API ---------------------------------------------------------------------
$script:token = $null
function Invoke-Api([string]$metodo, [string]$ruta, $cuerpo) {
    $p = @{ Method = $metodo; Uri = "$Url/api/$ruta"; Headers = @{} }
    if ($script:token) { $p.Headers.Authorization = "Bearer $script:token" }
    if ($cuerpo) {
        $p.ContentType = 'application/json; charset=utf-8'
        $p.Body = [Text.Encoding]::UTF8.GetBytes(($cuerpo | ConvertTo-Json -Depth 5))
    }
    try { Invoke-RestMethod @p }
    catch { throw "$metodo $ruta : $($_.Exception.Message) $($_.ErrorDetails.Message)" }
}
function Get-Cliente($datos) {
    $lista = Invoke-Api GET "clientes?q=$($datos.dni)"
    $c = $lista | Where-Object { $_.dni -eq $datos.dni } | Select-Object -First 1
    if ($c) { return $c }
    Invoke-Api POST 'clientes' ($datos + @{
        direccion = 'Cliente ficticio de demostracion'; telefono = '900000000'; moneda = 'PEN'
        password = [guid]::NewGuid().ToString()
    })
}
function Get-Compra($cliente, $datos) {
    $lista = Invoke-Api GET 'fiados'
    $f = $lista | Where-Object { $_.idCliente -eq $cliente.idCliente } | Select-Object -First 1
    if ($f) { return $f }
    Invoke-Api POST 'fiados' ($datos + @{ idCliente = $cliente.idCliente })
}

# --- Comparacion -------------------------------------------------------------
$script:filas = @()
function Add-Fila($prueba, $dato, $esperado, $obtenido, [int]$decimales = 2) {
    if ($esperado -is [string]) { $e = $esperado; $o = [string]$obtenido; $ok = $e -eq $o }
    else {
        if ($null -eq $esperado -or $null -eq $obtenido) { throw "Falta el dato '$dato' en la prueba $prueba" }
        $e = [Math]::Round([decimal]$esperado, $decimales, 'AwayFromZero')
        $o = [Math]::Round([decimal]$obtenido, $decimales, 'AwayFromZero')
        $ok = $e -eq $o
        $e = $e.ToString("F$decimales", $inv); $o = $o.ToString("F$decimales", $inv)
    }
    $script:filas += [pscustomobject]@{ Prueba = $prueba; Dato = $dato; Excel = $e; Sistema = $o; Coincide = $(if ($ok) { 'SI' } else { 'NO' }) }
}

$hojas = Read-Hojas $Excel
$a = $hojas['Prueba1_Pago_Unico']
$b = $hojas['Prueba_2_Cuotas_Gracia_MFrances']
$script:token = (Invoke-Api POST 'auth/login' @{ email = $Correo; password = $Clave }).token

# Prueba 1: pago unico con mora. Limite de credito = monto de la compra.
$c1 = Get-Cliente @{
    nombres = 'Excel'; apellidos = 'Prueba Uno'; dni = '99000001'
    limiteCredito = $a.B2; maxMeses = 1
    tipoTasa = 'NOMINAL'; periodoTasa = 'ANUAL'; tasaCompensatoria = $a.B7; capitalizacionDias = [int](360 / $a.B8)
    tipoTasaMora = 'NOMINAL'; periodoTasaMora = 'ANUAL'; tasaMoratoria = $a.B9; capitalizacionDiasMora = [int](360 / $a.B10)
    diaCorte = (Get-Dia $a.B4); diaPago = (Get-Dia $a.B5)
}
$f1 = Get-Compra $c1 @{ modalidadPago = 'FIN_MES'; plazoMeses = 1; montoDirecto = $a.B2; fechaCompra = (Get-Fecha $a.B3) }
$venc = [DateTime]::FromOADate([double]$a.B5)
$estados = Invoke-Api GET "estados-cuenta?idCliente=$($c1.idCliente)"
$previo = $estados | Where-Object { $_.periodoMes -eq $venc.Month -and $_.periodoAnio -eq $venc.Year } | Select-Object -First 1
if ($previo -and $previo.estado -eq 'PAGADO') {
    throw "El cliente de la prueba 1 (DNI $($c1.dni)) ya pago su estado de cuenta; no se puede volver a evaluar la mora."
}
$e1 = Invoke-Api POST 'estados-cuenta/generar' @{ idCliente = $c1.idCliente; anio = $venc.Year; mes = $venc.Month }
$m1 = Invoke-Api GET "estados-cuenta/$($e1.idEstadoCuenta)/evaluar?fechaEvaluacion=$(Get-Fecha $a.B6)"
$l1 = $e1.lineas[0]
Add-Fila 1 'TED compensatoria' $a.B13 $l1.ted 7
Add-Fila 1 'Dias normales' $a.B14 $l1.diasTranscurridos 0
Add-Fila 1 'Interes compensatorio' $a.B15 $e1.totalInteresCompensatorio
Add-Fila 1 'Monto vencido' $a.B16 $m1.saldoVencido
Add-Fila 1 'TED mora' $a.B17 $m1.tedMora 7
Add-Fila 1 'Dias de mora' $a.B18 $m1.diasMora 0
Add-Fila 1 'Interes por mora' $a.B19 $m1.interesMoratorio
Add-Fila 1 'TOTAL EXIGIBLE' $a.B20 $m1.totalExigible

# Prueba 2: cuotas con gracia. El Excel no tiene mora, por eso va en 0.
$n = [int]$b.B7
$datos2 = @{ modalidadPago = 'CUOTAS_FRANCES'; plazoMeses = $n; montoDirecto = $b.B2; fechaCompra = (Get-Fecha $b.B3) }
$c2 = Get-Cliente @{
    nombres = 'Excel'; apellidos = 'Prueba Dos'; dni = '99000002'
    limiteCredito = $b.B2; maxMeses = $n
    tipoTasa = 'EFECTIVA'; periodoTasa = 'ANUAL'; tasaCompensatoria = $b.B6; capitalizacionDias = 1
    tasaMoratoria = 0; diaCorte = (Get-Dia $b.B4); diaPago = (Get-Dia $b.B5)
}
$s2 = Invoke-Api POST 'fiados/simular' ($datos2 + @{ idCliente = $c2.idCliente })
$f2 = Get-Compra $c2 $datos2
Add-Fila 2 'TED' $b.B10 $s2.ted 7
Add-Fila 2 'TEM' $b.B11 $s2.tem 7
Add-Fila 2 'Dias de gracia' $b.B12 $f2.diasGraciaTotal 0
Add-Fila 2 'Capital capitalizado' $b.B13 $f2.montoCapitalizado
$cuotas = @($f2.cronograma | Sort-Object numeroCuota)
Add-Fila 2 'Cantidad de cuotas' $n $cuotas.Count 0
Add-Fila 2 'Cuota constante' $b.B14 $cuotas[0].cuotaFija
for ($i = 0; $i -lt $n; $i++) {
    $r = 19 + $i; $q = $cuotas[$i]
    Add-Fila 2 "Cuota $($i+1): vencimiento" (Get-Fecha $b["B$r"]) $q.fechaVencimiento
    Add-Fila 2 "Cuota $($i+1): pago" $b["C$r"] $q.cuotaFija
    Add-Fila 2 "Cuota $($i+1): interes" $b["D$r"] $q.interes
    Add-Fila 2 "Cuota $($i+1): amortizacion" $b["E$r"] $q.amortizacion
    Add-Fila 2 "Cuota $($i+1): saldo" $b["F$r"] $q.saldoFinal
}
$t = 19 + $n
Add-Fila 2 'Total pagado' $b["C$t"] ($cuotas | Measure-Object cuotaFija -Sum).Sum
Add-Fila 2 'Total intereses' $b["D$t"] ($cuotas | Measure-Object interes -Sum).Sum

$script:filas | Format-Table -AutoSize | Out-String -Width 120 | Write-Host
$mal = @($script:filas | Where-Object Coincide -eq 'NO').Count
Write-Host "$($script:filas.Count - $mal) de $($script:filas.Count) valores coinciden con el Excel."
if ($mal) { exit 1 }
