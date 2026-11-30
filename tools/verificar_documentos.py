from __future__ import annotations

import sys
import zipfile
from pathlib import Path
from xml.etree import ElementTree

import fitz
from pypdf import PdfReader


def main() -> None:
    docx = Path(sys.argv[1])
    pdf = Path(sys.argv[2])
    saida = Path(sys.argv[3])
    saida.mkdir(parents=True, exist_ok=True)

    with zipfile.ZipFile(docx) as pacote:
        nomes = set(pacote.namelist())
        obrigatorios = {"[Content_Types].xml", "_rels/.rels", "word/document.xml", "word/styles.xml"}
        if not obrigatorios.issubset(nomes):
            raise SystemExit("DOCX incompleto")
        raiz = ElementTree.fromstring(pacote.read("word/document.xml"))
        ns = {"w": "http://schemas.openxmlformats.org/wordprocessingml/2006/main"}
        textos = [no.text or "" for no in raiz.findall(".//w:t", ns)]
        texto_docx = "\n".join(textos)
        if "Etapa 11" not in texto_docx or "Respostas das perguntas" not in texto_docx:
            raise SystemExit("Conteúdo principal ausente no DOCX")
        print(f"DOCX: {len(textos)} blocos de texto; {len(texto_docx)} caracteres")

    leitor = PdfReader(str(pdf))
    paginas = len(leitor.pages)
    texto_pdf = "\n".join((p.extract_text() or "") for p in leitor.pages)
    if paginas < 10 or "Etapa 11" not in texto_pdf or "Checklist final" not in texto_pdf:
        raise SystemExit("PDF incompleto")
    print(f"PDF: {paginas} páginas; {len(texto_pdf)} caracteres extraídos")

    documento = fitz.open(pdf)
    indices = sorted({0, paginas // 2, paginas - 1})
    for indice in indices:
        pagina = documento.load_page(indice)
        imagem = pagina.get_pixmap(matrix=fitz.Matrix(1.3, 1.3), alpha=False)
        destino = saida / f"pagina_{indice + 1:02d}.png"
        imagem.save(destino)
        print(f"Prévia: {destino}")


if __name__ == "__main__":
    main()
