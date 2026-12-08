package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * Barra de navegacao lateral, a mesma no menu do administrador e na area de
 * vendedores: logo, secoes, links e o botao Sair fixo no rodape.
 *
 * Existe para as duas paginas terem exatamente a mesma aparencia: mudando
 * aqui, mudam as duas.
 */
final class BarraLateral extends JPanel {

    private static final Color TEXTO_SECUNDARIO = new Color(150, 174, 197);

    private final JPanel links = new JPanel();
    private final JPanel rodape = new JPanel(new BorderLayout(0, 14));
    private final Map<String, JButton> navegacao = new LinkedHashMap<>();

    BarraLateral(String subtitulo) {
        super(new BorderLayout());
        setBackground(TemaVisual.AZUL_MARCA);
        setPreferredSize(new Dimension(222, 0));
        setBorder(BorderFactory.createEmptyBorder(30, 18, 24, 18));

        JPanel marca = new JPanel(new BorderLayout(0, 14));
        marca.setOpaque(false);
        marca.add(new LogoF2A(48, TemaVisual.BRANCO, TEXTO_SECUNDARIO), BorderLayout.NORTH);
        marca.add(texto(subtitulo, 10), BorderLayout.SOUTH);
        add(marca, BorderLayout.NORTH);

        links.setOpaque(false);
        links.setLayout(new BoxLayout(links, BoxLayout.Y_AXIS));
        links.setBorder(BorderFactory.createEmptyBorder(36, 0, 0, 0));
        JScrollPane rolagem = new JScrollPane(links, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getViewport().setBackground(TemaVisual.AZUL_MARCA);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        rolagem.getVerticalScrollBar().setUI(new BarraRolagemEscura());
        rolagem.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        rolagem.getVerticalScrollBar().setOpaque(false);
        add(rolagem, BorderLayout.CENTER);

        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        rodape.add(texto("F2A  /  Tecnologia que conecta", 11), BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);
    }

    /** Titulo de grupo, em maiusculas e cinza-azulado. Espaco maior antes, exceto no primeiro. */
    void secao(String titulo) {
        if (links.getComponentCount() > 0) {
            links.add(Box.createVerticalStrut(22));
        }
        JLabel rotulo = texto(titulo, 10);
        rotulo.setAlignmentX(LEFT_ALIGNMENT);
        links.add(rotulo);
        links.add(Box.createVerticalStrut(10));
    }

    /**
     * Link de navegacao. A chave identifica o link em selecionar(); o nome do
     * componente (opcional) serve aos testes.
     */
    JButton link(String titulo, String chave, String nomeComponente, Runnable acao) {
        JButton botao = TemaVisual.botaoSecundario(titulo);
        botao.setName(nomeComponente);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.addActionListener(e -> acao.run());
        navegacao.put(chave, botao);
        links.add(botao);
        links.add(Box.createVerticalStrut(4));
        selecionar(null);
        return botao;
    }

    /** Destaca o link escolhido (negrito e faixa verde a esquerda) e apaga os outros. */
    void selecionar(String chave) {
        navegacao.forEach((id, botao) -> {
            boolean selecionado = id.equals(chave);
            botao.setBackground(TemaVisual.BRANCO);
            botao.setForeground(TemaVisual.AZUL_MARCA);
            botao.setFont(selecionado ? TemaVisual.fonteNegrito(13) : TemaVisual.fonteNormal(13));
            botao.setBorder(selecionado
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 4, 0, 0, TemaVisual.AZUL_CLARO),
                            BorderFactory.createEmptyBorder(10, 8, 10, 8))
                    : BorderFactory.createEmptyBorder(10, 12, 10, 8));
            botao.getAccessibleContext().setAccessibleDescription(
                    selecionado ? "Área selecionada" : "Abrir " + botao.getText());
        });
    }

    /** Botao Sair, fixo no rodape: sempre visivel, sem depender da rolagem dos links. */
    JButton sair(String nomeComponente, Runnable acao) {
        JButton botao = TemaVisual.botaoSecundario("Sair");
        botao.setName(nomeComponente);
        botao.setBackground(TemaVisual.AZUL_MARCA);
        botao.setForeground(TemaVisual.BRANCO);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TEXTO_SECUNDARIO),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        botao.setPreferredSize(new Dimension(186, 38));
        botao.addActionListener(e -> acao.run());
        rodape.add(botao, BorderLayout.CENTER);
        return botao;
    }

    private static JLabel texto(String valor, int tamanho) {
        JLabel label = new JLabel(valor);
        label.setFont(TemaVisual.fonteNormal(tamanho));
        label.setForeground(TEXTO_SECUNDARIO);
        return label;
    }

    /** Rolagem discreta: trilho da cor da barra, alca fina e clara, sem setas. */
    private static final class BarraRolagemEscura extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(70, 96, 122);
            trackColor = TemaVisual.AZUL_MARCA;
        }

        @Override
        protected JButton createDecreaseButton(int orientacao) {
            return semSeta();
        }

        @Override
        protected JButton createIncreaseButton(int orientacao) {
            return semSeta();
        }

        @Override
        protected void paintThumb(java.awt.Graphics g, javax.swing.JComponent c, java.awt.Rectangle area) {
            if (area.isEmpty()) return;
            g.setColor(thumbColor);
            g.fillRect(area.x + 1, area.y, area.width - 2, area.height);
        }

        private static JButton semSeta() {
            JButton botao = new JButton();
            botao.setPreferredSize(new Dimension(0, 0));
            return botao;
        }
    }
}
