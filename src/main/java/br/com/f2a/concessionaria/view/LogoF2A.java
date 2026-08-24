package br.com.f2a.concessionaria.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JComponent;

/**
 * Logo da F2A Tecnologia.
 *
 * Funciona de duas formas, e escolhe sozinha qual usar:
 *
 *   1. Se existir o arquivo "logo-f2a.png" em src/main/resources, desenha a
 *      imagem de verdade, redimensionada para a altura pedida.
 *   2. Se o arquivo nao existir, desenha a logo com fontes, imitando o
 *      layout da marca ("F2A" em azul, "TECNOLOGIA" em cinza espacado).
 *
 * Assim o sistema roda sem depender de nenhum arquivo, mas fica com a logo
 * oficial no momento em que alguem colocar o PNG na pasta.
 */
public class LogoF2A extends JComponent {

    private static final String CAMINHO_IMAGEM = "/logo-f2a.png";

    private final int altura;
    private final Color corPrincipal;
    private final Color corSecundaria;
    private final ImageIcon imagem;

    /**
     * @param altura        altura desejada em pixels
     * @param corPrincipal  cor do "F2A" quando desenhado com fontes
     * @param corSecundaria cor do "TECNOLOGIA" quando desenhado com fontes
     */
    public LogoF2A(int altura, Color corPrincipal, Color corSecundaria) {
        this.altura = altura;
        this.corPrincipal = corPrincipal;
        this.corSecundaria = corSecundaria;
        this.imagem = carregarImagem(altura);

        // Largura aproximada: a logo e mais larga que alta, na proporcao ~2,2.
        int largura = imagem != null ? imagem.getIconWidth() : (int) (altura * 2.2);
        setPreferredSize(new Dimension(largura, altura));
    }

    /**
     * Procura o PNG no classpath. getResource devolve null quando o arquivo
     * nao existe, e por isso o metodo pode devolver null sem dar erro.
     */
    private static ImageIcon carregarImagem(int altura) {
        URL url = LogoF2A.class.getResource(CAMINHO_IMAGEM);
        if (url == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(url);
        if (original.getIconHeight() <= 0) {
            return null;
        }
        // Mantem a proporcao: calcula a largura a partir da altura desejada.
        int largura = original.getIconWidth() * altura / original.getIconHeight();
        return new ImageIcon(original.getImage()
                .getScaledInstance(largura, altura, java.awt.Image.SCALE_SMOOTH));
    }

    /**
     * paintComponent e o metodo que o Swing chama para desenhar o componente.
     * Sobrescrevendo ele, a gente pinta o que quiser em vez de um retangulo.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        // Antialias deixa as bordas das letras suaves em vez de serrilhadas.
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (imagem != null) {
            imagem.paintIcon(this, g2, 0, 0);
        } else {
            desenharComFontes(g2);
        }

        g2.dispose();
    }

    /**
     * Desenha "F2A" grande e "TECNOLOGIA" pequeno embaixo, com as letras
     * espacadas, imitando a marca.
     */
    private void desenharComFontes(Graphics2D g2) {
        int alturaF2A = (int) (altura * 0.68);

        g2.setFont(new Font("Segoe UI", Font.BOLD, alturaF2A));
        g2.setColor(corPrincipal);
        FontMetrics metricaF2A = g2.getFontMetrics();
        g2.drawString("F2A", 0, metricaF2A.getAscent());

        int larguraF2A = metricaF2A.stringWidth("F2A");

        // "TECNOLOGIA" com espaco entre as letras, desenhando uma por uma.
        int alturaTexto = Math.max(8, (int) (altura * 0.17));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, alturaTexto));
        g2.setColor(corSecundaria);

        String texto = "TECNOLOGIA";
        FontMetrics metricaTexto = g2.getFontMetrics();
        int larguraSemEspaco = metricaTexto.stringWidth(texto);
        // Distribui o espaco que falta para alinhar com a largura do "F2A".
        int espacoExtra = Math.max(1, (larguraF2A - larguraSemEspaco) / (texto.length() - 1));

        int x = 0;
        int y = metricaF2A.getAscent() + alturaTexto + 2;
        for (char letra : texto.toCharArray()) {
            g2.drawString(String.valueOf(letra), x, y);
            x += metricaTexto.charWidth(letra) + espacoExtra;
        }
    }
}
