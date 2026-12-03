package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Painel compartilhado pelos vendedores, sem rotas para a administracao. */
public final class PainelVendedorView extends JPanel {

    private final JPanel conteudo = new JPanel(new CardLayout());
    private final Map<String, JButton> navegacao = new LinkedHashMap<>();
    private final Map<String, Runnable> preparar = new LinkedHashMap<>();
    private final Runnable limparComissao;

    PainelVendedorView(JPanel carros, JPanel clientes, JPanel vendas, JPanel comissao,
            Runnable limparComissao) {
        this.limparComissao = Objects.requireNonNull(limparComissao);
        setName("painelVendedor");
        setLayout(new BorderLayout(0, 16));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel titulo = new JLabel("Painel do vendedor");
        titulo.setFont(TemaVisual.fonteTitulo(24));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        JPanel cabecalho = new JPanel(new BorderLayout(0, 16));
        cabecalho.setOpaque(false);
        cabecalho.add(titulo, BorderLayout.NORTH);
        JPanel links = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        links.setOpaque(false);
        adicionarArea(links, "carros", "Carros", carros);
        adicionarArea(links, "clientes", "Clientes", clientes);
        adicionarArea(links, "vendas", "Vendas", vendas);
        adicionarArea(links, "comissao", "Comissão", comissao);
        cabecalho.add(links, BorderLayout.SOUTH);
        add(cabecalho, BorderLayout.NORTH);
        add(conteudo, BorderLayout.CENTER);
        abrir("carros");
    }

    private void adicionarArea(JPanel links, String chave, String titulo, JPanel tela) {
        Objects.requireNonNull(tela).setName("areaVendedor-" + chave);
        conteudo.add(tela, chave);
        JButton botao = TemaVisual.botaoSecundario(titulo);
        botao.setName("vendedor-" + chave);
        botao.addActionListener(e -> abrir(chave));
        navegacao.put(chave, botao);
        links.add(botao);
    }

    void aoAbrir(String area, Runnable acao) {
        if (!navegacao.containsKey(area)) {
            throw new IllegalArgumentException("Área não disponível no painel do vendedor.");
        }
        preparar.put(area, Objects.requireNonNull(acao));
    }

    private void abrir(String area) {
        limparComissao.run();
        preparar.getOrDefault(area, () -> { }).run();
        ((CardLayout) conteudo.getLayout()).show(conteudo, area);
        navegacao.forEach((chave, botao) -> {
            botao.setFont(chave.equals(area)
                    ? TemaVisual.fonteNegrito(13) : TemaVisual.fonteNormal(13));
            botao.getAccessibleContext().setAccessibleDescription(
                    chave.equals(area) ? "Área selecionada" : "Abrir " + botao.getText());
        });
    }

    public void prepararParaUso() {
        abrir("carros");
    }

    @Override
    public void removeNotify() {
        limparComissao.run();
        super.removeNotify();
    }
}
