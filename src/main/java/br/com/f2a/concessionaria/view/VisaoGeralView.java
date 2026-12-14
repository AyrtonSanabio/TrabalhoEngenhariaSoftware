package br.com.f2a.concessionaria.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * Tela "Visao geral": faixa de destaque, tres indicadores e atalhos.
 *
 * A mesma peca serve o administrador e a area de vendas; cada pagina escolhe
 * os textos, as cores da faixa, os numeros e os atalhos que mostra.
 */
final class VisaoGeralView extends JPanel {

    /** Cores da faixa de destaque. */
    record Cores(Color inicio, Color fim, Color sobretitulo, Color apoio,
                 Color botao, Color textoBotao, Color arte, Color roda) {

        /** Azul-escuro, usado pelo administrador. */
        static final Cores ADMIN = new Cores(TemaVisual.AZUL_MARCA, new Color(34, 79, 103),
                new Color(139, 221, 211), new Color(199, 215, 228),
                new Color(21, 133, 119), TemaVisual.BRANCO,
                new Color(146, 201, 210), new Color(25, 56, 77));

        /** Verde-azulado, usado pela area de vendas. */
        static final Cores VENDAS = new Cores(new Color(12, 74, 76), new Color(21, 128, 114),
                new Color(190, 240, 228), new Color(214, 238, 232),
                TemaVisual.BRANCO, new Color(12, 74, 76),
                new Color(190, 240, 228), new Color(15, 88, 86));
    }

    record Destaque(String sobretitulo, String chamada, String apoio, String botao,
                    Runnable acao, Cores cores) { }

    record Indicador(String titulo, Supplier<String> valor, String legenda) { }

    record Atalho(String categoria, String titulo, String descricao, String acao,
                  String nomeComponente, Runnable destino) { }

    private static final Color VERDE = new Color(21, 133, 119);

    private final List<Runnable> atualizacoes = new ArrayList<>();

    VisaoGeralView(String subtitulo, Destaque destaque, List<Indicador> indicadores,
                   String legendaAtalhos, List<Atalho> atalhos) {
        super(new BorderLayout(0, 26));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(30, 32, 30, 32));
        add(topo(subtitulo), BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(faixa(destaque));
        centro.add(Box.createVerticalStrut(22));

        centro.add(montarIndicadores(indicadores));
        centro.add(Box.createVerticalStrut(28));
        centro.add(montarCabecalhoAtalhos(legendaAtalhos));
        centro.add(Box.createVerticalStrut(14));
        centro.add(montarAtalhos(atalhos));
        centro.add(Box.createVerticalGlue());
        add(centro, BorderLayout.CENTER);
    }

    private JPanel montarIndicadores(List<Indicador> indicadores) {
        JPanel numeros = new JPanel(new GridLayout(1, indicadores.size(), 16, 0));
        numeros.setOpaque(false);
        numeros.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        indicadores.forEach(i -> numeros.add(indicador(i)));
        return numeros;
    }

    private JPanel montarCabecalhoAtalhos(String legendaAtalhos) {
        JPanel secao = new JPanel(new BorderLayout());
        secao.setOpaque(false);
        secao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel tituloAtalhos = texto("Acesso rápido", 18, TemaVisual.AZUL_MARCA);
        tituloAtalhos.setFont(TemaVisual.fonteNegrito(18));
        secao.add(tituloAtalhos, BorderLayout.WEST);
        secao.add(texto(legendaAtalhos, 12, TemaVisual.CINZA_TEXTO), BorderLayout.EAST);
        return secao;
    }

    private JPanel montarAtalhos(List<Atalho> atalhos) {
        JPanel cartoes = new JPanel(new GridLayout(1, atalhos.size(), 16, 0));
        cartoes.setOpaque(false);
        cartoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 158));
        atalhos.forEach(a -> cartoes.add(atalho(a)));
        return cartoes;
    }

    /** Recalcula os numeros: chamado sempre que a tela volta a aparecer. */
    void atualizar() {
        atualizacoes.forEach(Runnable::run);
    }

    /** A propria tela dentro de uma rolagem, para janelas menores que ela. */
    JScrollPane comRolagem() {
        JScrollPane rolagem = new JScrollPane(this, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(TemaVisual.FUNDO);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        return rolagem;
    }

    private JPanel topo(String subtitulo) {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 8));
        titulos.setOpaque(false);
        JLabel titulo = texto("Visão geral", 28, TemaVisual.AZUL_MARCA);
        titulo.setFont(TemaVisual.fonteTitulo(28));
        titulos.add(titulo);
        titulos.add(texto(subtitulo, 14, TemaVisual.CINZA_TEXTO));
        topo.add(titulos, BorderLayout.WEST);
        String hoje = LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("pt-BR")));
        topo.add(texto(hoje, 13, TemaVisual.CINZA_TEXTO), BorderLayout.EAST);
        return topo;
    }

    private JPanel faixa(Destaque destaque) {
        Cores cores = destaque.cores();
        JPanel faixa = new PainelDestaque(cores);
        faixa.setLayout(new BorderLayout());
        faixa.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        faixa.setPreferredSize(new Dimension(700, 205));
        faixa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        JPanel mensagem = new JPanel();
        mensagem.setOpaque(false);
        mensagem.setLayout(new BoxLayout(mensagem, BoxLayout.Y_AXIS));
        mensagem.add(texto(destaque.sobretitulo(), 10, cores.sobretitulo()));
        mensagem.add(Box.createVerticalStrut(14));
        JLabel chamada = texto(destaque.chamada(), 25, Color.WHITE);
        chamada.setFont(TemaVisual.fonteTitulo(25));
        mensagem.add(chamada);
        mensagem.add(Box.createVerticalStrut(9));
        mensagem.add(texto(destaque.apoio(), 13, cores.apoio()));
        mensagem.add(Box.createVerticalStrut(22));
        JButton botao = TemaVisual.botaoPrimario(destaque.botao());
        botao.setName("destaqueVisaoGeral");
        botao.setBackground(cores.botao());
        botao.setForeground(cores.textoBotao());
        botao.addActionListener(e -> destaque.acao().run());
        mensagem.add(botao);
        faixa.add(mensagem, BorderLayout.WEST);
        return faixa;
    }

    private JPanel indicador(Indicador indicador) {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(TemaVisual.bordaCartao());
        painel.add(texto(indicador.titulo(), 10, TemaVisual.CINZA_TEXTO), BorderLayout.NORTH);
        JLabel numero = texto(indicador.valor().get(), 30, TemaVisual.AZUL_MARCA);
        numero.setFont(TemaVisual.fonteTitulo(30));
        numero.setName("indicador-" + indicador.titulo());
        atualizacoes.add(() -> numero.setText(indicador.valor().get()));
        painel.add(numero, BorderLayout.CENTER);
        painel.add(texto(indicador.legenda(), 11, TemaVisual.CINZA_TEXTO), BorderLayout.SOUTH);
        return painel;
    }

    private JPanel atalho(Atalho atalho) {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(TemaVisual.bordaCartao());
        painel.add(texto(atalho.categoria(), 10, VERDE), BorderLayout.NORTH);
        JPanel corpo = new JPanel(new GridLayout(2, 1, 0, 7));
        corpo.setOpaque(false);
        JLabel nome = texto(atalho.titulo(), 14, TemaVisual.AZUL_MARCA);
        nome.setFont(TemaVisual.fonteNegrito(14));
        corpo.add(nome);
        corpo.add(texto(atalho.descricao(), 11, TemaVisual.CINZA_TEXTO));
        painel.add(corpo, BorderLayout.CENTER);
        JButton botao = TemaVisual.botaoSecundario(atalho.acao());
        botao.setName(atalho.nomeComponente());
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setForeground(VERDE);
        botao.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        botao.addActionListener(e -> atalho.destino().run());
        painel.add(botao, BorderLayout.SOUTH);
        return painel;
    }

    private static JLabel texto(String valor, int tamanho, Color cor) {
        JLabel label = new JLabel(valor);
        label.setFont(TemaVisual.fonteNormal(tamanho));
        label.setForeground(cor);
        return label;
    }

    /** Arte vetorial decorativa, desenhada pelo Swing sem arquivos externos. */
    private static final class PainelDestaque extends JPanel {
        private final Cores cores;

        PainelDestaque(Cores cores) {
            this.cores = cores;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D arte = (Graphics2D) g.create();
            arte.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            arte.setPaint(new GradientPaint(0, 0, cores.inicio(), getWidth(), getHeight(), cores.fim()));
            arte.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            arte.setColor(new Color(255, 255, 255, 12));
            arte.setStroke(new BasicStroke(1.5f));
            for (int i = 0; i < 5; i++) arte.drawOval(getWidth() - 260 + i * 28, -100 + i * 20, 360, 360);
            arte.translate(getWidth() - 310, 95);
            Color linha = new Color(cores.arte().getRed(), cores.arte().getGreen(), cores.arte().getBlue(), 100);
            arte.setColor(linha);
            Path2D carro = new Path2D.Double();
            carro.moveTo(10, 42); carro.lineTo(42, 32); carro.lineTo(85, 0); carro.lineTo(174, 0);
            carro.lineTo(214, 30); carro.lineTo(260, 40); carro.quadTo(274, 44, 274, 66);
            carro.lineTo(6, 66); carro.closePath();
            arte.draw(carro);
            arte.drawLine(91, 7, 68, 29); arte.drawLine(68, 29, 196, 29); arte.drawLine(196, 29, 171, 7);
            arte.drawLine(129, 7, 129, 29);
            Color aro = new Color(linha.getRed(), linha.getGreen(), linha.getBlue(), 140);
            for (int x : new int[]{60, 224}) {
                arte.setColor(cores.roda()); arte.fillOval(x - 20, 49, 40, 40);
                arte.setColor(aro); arte.drawOval(x - 20, 49, 40, 40); arte.drawOval(x - 10, 59, 20, 20);
            }
            arte.dispose();
        }
    }
}
