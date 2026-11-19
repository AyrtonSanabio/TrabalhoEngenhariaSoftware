package br.com.f2a.concessionaria.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

import br.com.f2a.concessionaria.repository.ResultadoGravacao;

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
    public static final Color AZUL_MARCA = new Color(22, 43, 64);
    public static final Color AZUL_CLARO = new Color(21, 133, 119);
    public static final Color CINZA_TEXTO = new Color(104, 119, 135);
    public static final Color CINZA_BORDA = new Color(221, 228, 234);
    public static final Color FUNDO = new Color(244, 247, 250);
    public static final Color BRANCO = Color.WHITE;
    public static final Color VERDE_SUCESSO = new Color(30, 122, 50);
    public static final Color VERMELHO_ERRO = new Color(192, 57, 43);

    // Fontes. Se "Segoe UI" nao existir, o Java troca pela padrao sozinho.
    private static final String FAMILIA = "Segoe UI";

    /**
     * Mostra no rotulo o resultado de um salvamento.
     *
     * Gravou no arquivo: mensagem de sucesso em verde. Ficou so na memoria:
     * aviso em vermelho, sem dizer que foi salvo. O aviso e longo, entao vai
     * em HTML com largura fixa para quebrar em linhas em vez de ser cortado
     * com "..." no rodape.
     *
     * @param sucesso       texto quando gravou, ex.: "Cliente cadastrado com sucesso!"
     * @param acaoConcluida o que deu certo na memoria, ex.: "Cliente cadastrado"
     */
    public static void mostrarResultado(JLabel rotulo, ResultadoGravacao resultado,
            String sucesso, String acaoConcluida) {
        if (resultado.isGravado()) {
            rotulo.setForeground(VERDE_SUCESSO);
            rotulo.setText(sucesso);
        } else {
            rotulo.setForeground(VERMELHO_ERRO);
            rotulo.setText("<html><div style='width:420px'>"
                    + resultado.avisoDeFalha(acaoConcluida) + "</div></html>");
        }
    }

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
        // O visual do Windows ignora setBackground e desenha o botao branco,
        // deixando o texto branco invisivel. A UI basica respeita a cor de fundo.
        botao.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        botao.setContentAreaFilled(true);
        botao.setFont(fonteNegrito(13f));
        botao.setBackground(AZUL_MARCA);
        botao.setForeground(BRANCO);
        botao.setFocusPainted(false);
        botao.setBorderPainted(true);
        botao.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        botao.setOpaque(true);
        aplicarTamanhoPadrao(botao);
        botao.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return botao;
    }

    /**
     * Botao secundario: fundo branco com borda, para acoes menos importantes.
     */
    public static JButton botaoSecundario(String texto) {
        JButton botao = new JButton(texto);
        botao.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        botao.setContentAreaFilled(true);
        // Negrito e azul escuro da marca: o cinza claro sumia no fundo branco.
        botao.setFont(fonteNegrito(13f));
        botao.setBackground(BRANCO);
        botao.setForeground(AZUL_MARCA);
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        // Borda um pouco mais escura para o botao branco se destacar do fundo.
        botao.setBorder(BorderFactory.createLineBorder(new Color(176, 190, 204)));
        aplicarTamanhoPadrao(botao);
        botao.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return botao;
    }

    // Tamanho unico dos botoes de acao, para que Buscar, Listar, Cadastrar,
    // Limpar etc. fiquem iguais em todas as telas.
    public static final int LARGURA_BOTAO = 170;
    public static final int ALTURA_BOTAO = 38;

    /**
     * Deixa o botao com o tamanho padrao. Se o texto for maior que a largura
     * padrao, o botao cresce so o necessario para nao cortar o texto.
     */
    private static void aplicarTamanhoPadrao(JButton botao) {
        int larguraTexto = botao.getPreferredSize().width;
        botao.setPreferredSize(new java.awt.Dimension(
                Math.max(LARGURA_BOTAO, larguraTexto), ALTURA_BOTAO));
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
    /** Harmoniza componentes existentes sem alterar seus modelos ou eventos. */
    public static void estilizarArvore(Component componente) {
        if (componente instanceof javax.swing.text.JTextComponent campo) {
            campo.setFont(fonteNormal(13));
            campo.setBackground(BRANCO);
            campo.setForeground(AZUL_MARCA);
            campo.setCaretColor(AZUL_CLARO);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(CINZA_BORDA),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        }
        if (componente instanceof javax.swing.JComboBox<?> combo) {
            combo.setBackground(BRANCO);
            combo.setFont(fonteNormal(13));
        }
        if (componente instanceof javax.swing.JTable tabela) {
            tabela.setRowHeight(38);
            tabela.setShowVerticalLines(false);
            tabela.setGridColor(CINZA_BORDA);
            tabela.setIntercellSpacing(new java.awt.Dimension(0, 1));
            tabela.setSelectionBackground(new Color(221, 241, 237));
            tabela.setSelectionForeground(AZUL_MARCA);
            tabela.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 38));
        }
        if (componente instanceof javax.swing.JScrollPane rolagem) {
            rolagem.getViewport().setBackground(BRANCO);
            rolagem.getVerticalScrollBar().setUnitIncrement(18);
        }
        if (componente instanceof java.awt.Container container) {
            for (Component filho : container.getComponents()) estilizarArvore(filho);
        }
    }
}
