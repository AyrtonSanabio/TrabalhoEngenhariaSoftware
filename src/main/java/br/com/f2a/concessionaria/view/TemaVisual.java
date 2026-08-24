package br.com.f2a.concessionaria.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

/**
 * Paleta de cores e fontes do sistema, tiradas da identidade visual da F2A.
 *
 * Existe para que as telas nao repitam codigo de aparencia. Sem isso, cada
 * tela definiria seu proprio azul e uma acabaria diferente da outra. Mudando
 * aqui, muda no sistema inteiro.
 *
 * Ficou no pacote view, e nao no util, porque e assunto exclusivo de tela.
 */
public final class TemaVisual {

    private TemaVisual() {
    }

    // Cores da marca F2A
    public static final Color AZUL_MARCA = new Color(20, 58, 96);
    public static final Color AZUL_CLARO = new Color(37, 84, 132);
    public static final Color CINZA_TEXTO = new Color(88, 88, 90);
    public static final Color CINZA_BORDA = new Color(214, 214, 210);
    public static final Color FUNDO = new Color(244, 244, 242);
    public static final Color BRANCO = Color.WHITE;
    public static final Color VERDE_SUCESSO = new Color(30, 122, 50);
    public static final Color VERMELHO_ERRO = new Color(192, 57, 43);

    // Fontes. Se "Segoe UI" nao existir, o Java troca pela padrao sozinho.
    private static final String FAMILIA = "Segoe UI";

    public static Font fonteTitulo(float tamanho) {
        return new Font(FAMILIA, Font.BOLD, (int) tamanho);
    }

    public static Font fonteNormal(float tamanho) {
        return new Font(FAMILIA, Font.PLAIN, (int) tamanho);
    }

    public static Font fonteNegrito(float tamanho) {
        return new Font(FAMILIA, Font.BOLD, (int) tamanho);
    }

    /**
     * Rotulo dos campos do formulario: cinza, pequeno e em negrito.
     */
    public static JLabel rotuloCampo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(fonteNegrito(12f));
        rotulo.setForeground(CINZA_TEXTO);
        return rotulo;
    }

    /**
     * Titulo de secao dentro do formulario, com uma linha embaixo separando.
     */
    public static JLabel tituloSecao(String texto) {
        JLabel rotulo = new JLabel(texto.toUpperCase());
        rotulo.setFont(fonteNegrito(11f));
        rotulo.setForeground(AZUL_CLARO);
        rotulo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, CINZA_BORDA),
                BorderFactory.createEmptyBorder(0, 0, 4, 0)));
        return rotulo;
    }

    /**
     * Botao principal da tela: fundo azul da marca, texto branco.
     *
     * setFocusPainted(false) tira aquele retangulo pontilhado feio em volta do
     * texto, e setOpaque/setBorderPainted fazem a cor de fundo realmente
     * aparecer, porque por padrao o Swing desenha o botao do sistema.
     */
    public static JButton botaoPrimario(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(fonteNegrito(13f));
        botao.setBackground(AZUL_MARCA);
        botao.setForeground(BRANCO);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setOpaque(true);
        botao.setPreferredSize(new java.awt.Dimension(130, 36));
        botao.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return botao;
    }

    /**
     * Botao secundario: fundo branco com borda, para acoes menos importantes.
     */
    public static JButton botaoSecundario(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(fonteNormal(13f));
        botao.setBackground(BRANCO);
        botao.setForeground(CINZA_TEXTO);
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setBorder(BorderFactory.createLineBorder(CINZA_BORDA));
        botao.setPreferredSize(new java.awt.Dimension(110, 36));
        botao.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return botao;
    }

    /**
     * Borda de "cartao": linha fina cinza com espaco interno.
     * Usada nos paineis brancos que ficam sobre o fundo cinza claro.
     */
    public static Border bordaCartao() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CINZA_BORDA),
                BorderFactory.createEmptyBorder(20, 24, 20, 24));
    }

    /**
     * Aplica a fonte padrao num componente qualquer, para nao repetir
     * setFont() em todo campo de texto.
     */
    public static <T extends Component> T comFontePadrao(T componente) {
        componente.setFont(fonteNormal(13f));
        return componente;
    }
}
