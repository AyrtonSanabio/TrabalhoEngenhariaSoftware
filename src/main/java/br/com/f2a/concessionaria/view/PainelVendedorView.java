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
import javax.swing.JTabbedPane;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.ConsultaComissaoVendedor;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;

/** Painel compartilhado pelos vendedores, sem rotas para a administracao. */
public final class PainelVendedorView extends JPanel {

    private final JPanel conteudo = new JPanel(new CardLayout());
    private final Map<String, JButton> navegacao = new LinkedHashMap<>();
    private final Map<String, Runnable> preparar = new LinkedHashMap<>();
    private final Runnable limparComissao;

    public PainelVendedorView(VeiculoController veiculos, ClienteController clientes,
            VendaController vendas) {
        this(veiculos, clientes, vendas, ConsultaComissaoVendedor.indisponivel());
    }

    public PainelVendedorView(VeiculoController veiculos, ClienteController clientes,
            VendaController vendas, ConsultaComissaoVendedor consultaComissao) {
        this(new ListaVeiculosView(veiculos, false), new ListaClientesView(clientes, false),
                new CadastroClienteView(clientes), new VendaView(vendas),
                new HistoricoVendasView(vendas), new AcessoComissaoVendedorView(consultaComissao));
    }

    private PainelVendedorView(ListaVeiculosView carros, ListaClientesView clientes,
            CadastroClienteView cadastroCliente, VendaView venda, HistoricoVendasView historico,
            AcessoComissaoVendedorView comissao) {
        this(carros, abas("Consultar clientes", clientes, "Cadastrar cliente", cadastroCliente,
                        clientes::prepararParaUso),
                abas("Registrar venda", venda, "Histórico", historico,
                        historico::prepararParaUso), comissao, () -> {
                    comissao.limpar();
                    venda.limpar();
                });
        aoAbrir("carros", carros::prepararParaUso);
        aoAbrir("clientes", () -> {
            clientes.prepararParaUso();
            cadastroCliente.prepararParaUso();
        });
        aoAbrir("vendas", () -> {
            venda.prepararParaUso();
            historico.prepararParaUso();
        });
        prepararParaUso();
    }

    private static JPanel abas(String primeiroNome, JPanel primeira, String segundoNome,
            JPanel segunda, Runnable atualizar) {
        JTabbedPane abas = new JTabbedPane();
        abas.addTab(primeiroNome, primeira);
        abas.addTab(segundoNome, segunda);
        abas.addChangeListener(e -> atualizar.run());
        JPanel area = new JPanel(new BorderLayout());
        area.add(abas, BorderLayout.CENTER);
        return area;
    }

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
        adicionarArea(links, "carros", "Veículos", carros);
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
