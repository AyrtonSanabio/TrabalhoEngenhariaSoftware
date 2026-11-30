param(
    [Parameter(Mandatory = $true)][string]$Html,
    [Parameter(Mandatory = $true)][string]$PastaSaida
)

$htmlResolvido = (Resolve-Path -LiteralPath $Html).Path
New-Item -ItemType Directory -Path $PastaSaida -Force | Out-Null
$saidaResolvida = (Resolve-Path -LiteralPath $PastaSaida).Path
$docx = Join-Path $saidaResolvida 'Guia_de_Implementacao_Estudo_e_Apresentacao.docx'
$pdf = Join-Path $saidaResolvida 'Guia_de_Implementacao_Estudo_e_Apresentacao.pdf'

$texto = Get-Content -Raw -LiteralPath $htmlResolvido -Encoding UTF8
$texto = $texto -replace '(?is)<style.*?</style>', ''
$texto = $texto -replace '(?is)<head.*?</head>', ''
$texto = $texto -replace '(?i)<div class="pagebreak"></div>', "`n[[PAGE]]`n"
$texto = $texto -replace '(?i)<h1[^>]*>', "`n[[H1]]" -replace '(?i)</h1>', "`n"
$texto = $texto -replace '(?i)<h2[^>]*>', "`n[[H2]]" -replace '(?i)</h2>', "`n"
$texto = $texto -replace '(?i)<h3[^>]*>', "`n[[H3]]" -replace '(?i)</h3>', "`n"
$texto = $texto -replace '(?i)<pre[^>]*>', "`n[[PRE]]`n" -replace '(?i)</pre>', "`n[[ENDPRE]]`n"
$texto = $texto -replace '(?i)<li[^>]*>', "`n[[LI]]" -replace '(?i)</li>', "`n"
$texto = $texto -replace '(?i)<tr[^>]*>', "`n[[ROW]]" -replace '(?i)</tr>', "`n"
$texto = $texto -replace '(?i)<t[hd][^>]*>', '' -replace '(?i)</t[hd]>', "`t"
$texto = $texto -replace '(?i)<br\s*/?>', "`n"
$texto = $texto -replace '(?i)<p[^>]*>', "`n[[P]]" -replace '(?i)</p>', "`n"
$texto = $texto -replace '(?i)</?(ol|ul|table|tbody|thead|div|span|strong|em|code|body|html)[^>]*>', ''
$texto = [System.Net.WebUtility]::HtmlDecode($texto)

function Escape-Xml([string]$valor) {
    return [System.Security.SecurityElement]::Escape($valor)
}

$corpo = New-Object System.Text.StringBuilder
$emCodigo = $false
foreach ($linhaOriginal in ($texto -split "`r?`n")) {
    $linha = $linhaOriginal.TrimEnd()
    if ($linha -eq '[[PAGE]]') {
        [void]$corpo.Append('<w:p><w:r><w:br w:type="page"/></w:r></w:p>')
        continue
    }
    if ($linha -eq '[[PRE]]') { $emCodigo = $true; continue }
    if ($linha -eq '[[ENDPRE]]') { $emCodigo = $false; continue }
    if ([string]::IsNullOrWhiteSpace($linha)) { continue }

    $estilo = 'Normal'
    $conteudo = $linha.Trim()
    if ($conteudo.StartsWith('[[H1]]')) { $estilo = 'Heading1'; $conteudo = $conteudo.Substring(6) }
    elseif ($conteudo.StartsWith('[[H2]]')) { $estilo = 'Heading2'; $conteudo = $conteudo.Substring(6) }
    elseif ($conteudo.StartsWith('[[H3]]')) { $estilo = 'Heading3'; $conteudo = $conteudo.Substring(6) }
    elseif ($conteudo.StartsWith('[[LI]]')) { $conteudo = '• ' + $conteudo.Substring(6) }
    elseif ($conteudo.StartsWith('[[ROW]]')) { $conteudo = $conteudo.Substring(7).TrimEnd("`t") }
    elseif ($conteudo.StartsWith('[[P]]')) { $conteudo = $conteudo.Substring(5) }
    if ($emCodigo) { $estilo = 'Code' }

    $seguro = Escape-Xml $conteudo
    [void]$corpo.Append('<w:p><w:pPr><w:pStyle w:val="' + $estilo + '"/></w:pPr><w:r><w:t xml:space="preserve">' + $seguro + '</w:t></w:r></w:p>')
}

$documentXml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
    '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>' +
    $corpo.ToString() +
    '<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1134" w:right="1134" w:bottom="1134" w:left="1134"/></w:sectPr></w:body></w:document>'

$stylesXml = @'
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:style w:type="paragraph" w:default="1" w:styleId="Normal"><w:name w:val="Normal"/><w:rPr><w:rFonts w:ascii="Calibri" w:hAnsi="Calibri"/><w:sz w:val="22"/></w:rPr><w:pPr><w:spacing w:after="120" w:line="276" w:lineRule="auto"/></w:pPr></w:style>
  <w:style w:type="paragraph" w:styleId="Heading1"><w:name w:val="heading 1"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:pPr><w:spacing w:before="360" w:after="160"/></w:pPr><w:rPr><w:b/><w:color w:val="17365D"/><w:sz w:val="40"/></w:rPr></w:style>
  <w:style w:type="paragraph" w:styleId="Heading2"><w:name w:val="heading 2"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:pPr><w:spacing w:before="280" w:after="120"/></w:pPr><w:rPr><w:b/><w:color w:val="24557A"/><w:sz w:val="30"/></w:rPr></w:style>
  <w:style w:type="paragraph" w:styleId="Heading3"><w:name w:val="heading 3"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:pPr><w:spacing w:before="220" w:after="80"/></w:pPr><w:rPr><w:b/><w:color w:val="2B7A78"/><w:sz w:val="24"/></w:rPr></w:style>
  <w:style w:type="paragraph" w:styleId="Code"><w:name w:val="Code"/><w:basedOn w:val="Normal"/><w:pPr><w:spacing w:after="0" w:line="220" w:lineRule="auto"/><w:shd w:fill="F3F6F8"/></w:pPr><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas"/><w:sz w:val="17"/></w:rPr></w:style>
</w:styles>
'@

$contentTypes = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/><Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/></Types>'
$rels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>'
$docRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/></Relationships>'

Add-Type -AssemblyName System.IO.Compression
if (Test-Path -LiteralPath $docx) { Remove-Item -LiteralPath $docx -Force }
$arquivo = [System.IO.File]::Open($docx, [System.IO.FileMode]::CreateNew)
$zip = New-Object System.IO.Compression.ZipArchive($arquivo, [System.IO.Compression.ZipArchiveMode]::Create)
try {
    $entradas = @{
        '[Content_Types].xml' = $contentTypes
        '_rels/.rels' = $rels
        'word/document.xml' = $documentXml
        'word/styles.xml' = $stylesXml
        'word/_rels/document.xml.rels' = $docRels
    }
    foreach ($nome in $entradas.Keys) {
        $entrada = $zip.CreateEntry($nome)
        $escritor = New-Object System.IO.StreamWriter($entrada.Open(), (New-Object System.Text.UTF8Encoding($false)))
        try { $escritor.Write($entradas[$nome]) } finally { $escritor.Dispose() }
    }
} finally {
    $zip.Dispose()
    $arquivo.Dispose()
}

$word = $null
$documento = $null
try {
    $word = New-Object -ComObject Word.Application
    $word.Visible = $false
    $word.DisplayAlerts = 0
    $documento = $word.Documents.Open($docx, $false, $true)
    $documento.ExportAsFixedFormat($pdf, 17)
} finally {
    if ($null -ne $documento) { $documento.Close($false) }
    if ($null -ne $word) { $word.Quit() }
    if ($null -ne $documento) { [void][Runtime.InteropServices.Marshal]::ReleaseComObject($documento) }
    if ($null -ne $word) { [void][Runtime.InteropServices.Marshal]::ReleaseComObject($word) }
}

Write-Output "DOCX: $docx"
Write-Output "PDF: $pdf"
