from __future__ import annotations

import html
import sys
from pathlib import Path

from bs4 import BeautifulSoup, NavigableString, Tag
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (
    BaseDocTemplate,
    Frame,
    KeepTogether,
    ListFlowable,
    ListItem,
    PageBreak,
    PageTemplate,
    Paragraph,
    Preformatted,
    Spacer,
    Table,
    TableStyle,
)


def texto(tag: Tag) -> str:
    return html.escape(tag.get_text(" ", strip=True))


def rodape(canvas, documento):
    canvas.saveState()
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(colors.HexColor("#607080"))
    canvas.drawString(2 * cm, 1.1 * cm, "Equipe F2A — Guia de estudo")
    canvas.drawRightString(A4[0] - 2 * cm, 1.1 * cm, f"Página {documento.page}")
    canvas.restoreState()


def main() -> None:
    origem = Path(sys.argv[1]).resolve()
    destino = Path(sys.argv[2]).resolve()
    destino.parent.mkdir(parents=True, exist_ok=True)
    soup = BeautifulSoup(origem.read_text(encoding="utf-8"), "html.parser")

    base = getSampleStyleSheet()
    normal = ParagraphStyle("Corpo", parent=base["BodyText"], fontName="Helvetica",
                            fontSize=10, leading=14, spaceAfter=6, textColor=colors.HexColor("#1F2933"))
    h1 = ParagraphStyle("H1", parent=base["Heading1"], fontName="Helvetica-Bold",
                        fontSize=20, leading=24, spaceBefore=10, spaceAfter=10,
                        textColor=colors.HexColor("#17365D"))
    h2 = ParagraphStyle("H2", parent=base["Heading2"], fontName="Helvetica-Bold",
                        fontSize=15, leading=18, spaceBefore=9, spaceAfter=7,
                        textColor=colors.HexColor("#24557A"))
    h3 = ParagraphStyle("H3", parent=base["Heading3"], fontName="Helvetica-Bold",
                        fontSize=11.5, leading=14, spaceBefore=7, spaceAfter=4,
                        textColor=colors.HexColor("#2B7A78"))
    titulo = ParagraphStyle("Titulo", parent=h1, fontSize=26, leading=31, alignment=TA_CENTER,
                            spaceAfter=18)
    centro = ParagraphStyle("Centro", parent=normal, alignment=TA_CENTER, fontSize=12, leading=17)
    codigo = ParagraphStyle("Codigo", parent=normal, fontName="Courier", fontSize=7.4,
                            leading=9, backColor=colors.HexColor("#F3F6F8"),
                            borderColor=colors.HexColor("#C8D1DA"), borderWidth=0.5,
                            borderPadding=6, spaceBefore=4, spaceAfter=8)
    nota = ParagraphStyle("Nota", parent=normal, backColor=colors.HexColor("#EAF4F4"),
                          borderColor=colors.HexColor("#2B7A78"), borderWidth=0.7,
                          borderPadding=7, spaceBefore=6, spaceAfter=8)

    historia = []
    na_capa = True
    for filho in soup.body.children:
        if isinstance(filho, NavigableString) or not isinstance(filho, Tag):
            continue
        if filho.name == "div" and "pagebreak" in filho.get("class", []):
            historia.append(PageBreak())
            na_capa = False
            continue
        if filho.name == "div" and "capa" in filho.get("class", []):
            historia.append(Spacer(1, 4.5 * cm))
            for item in filho.find_all(["h1", "p"], recursive=False):
                historia.append(Paragraph(texto(item), titulo if item.name == "h1" else centro))
            continue
        if filho.name in ("h1", "h2", "h3"):
            historia.append(Paragraph(texto(filho), {"h1": h1, "h2": h2, "h3": h3}[filho.name]))
        elif filho.name == "p":
            historia.append(Paragraph(texto(filho), centro if na_capa else normal))
        elif filho.name == "div" and any(c in filho.get("class", []) for c in ("nota", "alerta")):
            historia.append(Paragraph(texto(filho), nota))
        elif filho.name in ("ul", "ol"):
            itens = [ListItem(Paragraph(texto(li), normal), leftIndent=12)
                     for li in filho.find_all("li", recursive=False)]
            historia.append(ListFlowable(itens, bulletType="1" if filho.name == "ol" else "bullet",
                                         leftIndent=20, bulletFontSize=8, spaceAfter=7))
        elif filho.name == "pre":
            historia.append(Preformatted(filho.get_text().strip(), codigo))
        elif filho.name == "table":
            dados = []
            for linha in filho.find_all("tr"):
                celulas = linha.find_all(["th", "td"], recursive=False)
                dados.append([Paragraph(texto(c), normal) for c in celulas])
            if dados:
                largura = 17 * cm / max(len(dados[0]), 1)
                tabela = Table(dados, colWidths=[largura] * len(dados[0]), repeatRows=1, hAlign="LEFT")
                tabela.setStyle(TableStyle([
                    ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#17365D")),
                    ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
                    ("FONTNAME", (0, 0), (-1, 0), "Helvetica-Bold"),
                    ("VALIGN", (0, 0), (-1, -1), "TOP"),
                    ("GRID", (0, 0), (-1, -1), 0.35, colors.HexColor("#9CA9B5")),
                    ("LEFTPADDING", (0, 0), (-1, -1), 4),
                    ("RIGHTPADDING", (0, 0), (-1, -1), 4),
                    ("TOPPADDING", (0, 0), (-1, -1), 4),
                    ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
                ]))
                historia.append(tabela)
                historia.append(Spacer(1, 7))

    documento = BaseDocTemplate(str(destino), pagesize=A4, leftMargin=2 * cm, rightMargin=2 * cm,
                                topMargin=1.8 * cm, bottomMargin=1.8 * cm,
                                title="Guia de Implementação, Estudo e Apresentação",
                                author="Equipe F2A")
    quadro = Frame(documento.leftMargin, documento.bottomMargin, documento.width, documento.height,
                   id="conteudo")
    documento.addPageTemplates(PageTemplate(id="a4", frames=[quadro], onPage=rodape))
    documento.build(historia)
    print(f"PDF: {destino}")


if __name__ == "__main__":
    main()
