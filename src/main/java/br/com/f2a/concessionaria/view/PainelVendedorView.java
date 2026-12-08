package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import javax.swing.JPanel;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.ConsultaComissaoVendedor;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;

/**
 * Pagina da area de vendedores, sem rotas para a administracao.
 *
 * Usa a mesma barra lateral e o mesmo estilo de telas do menu do
 * administrador. Cada tela e criada uma vez e so trazida para a frente.
 */
public final class PainelVendedorView extends JPanel {

    private final JPanel conteudo = new JPanel(new CardLayout());
    private final BarraLateral barra = new BarraLateral("ÁREA DE VENDAS");
    private final Map<String, Runnable> preparar = new LinkedHashMap<>();
    private final AcessoComissaoVendedorView comissao;
    private final VendaView venda;

    public PainelVendedorView(VeiculoController veiculos, ClienteController clientes,
            VendaController vendas) {
        this(veiculos, clientes, vendas, ConsultaComissaoVendedor.indisponivel());
    }

    public PainelVendedorView(VeiculoController veiculos, ClienteController clientes,
            VendaController vendas, ConsultaComissaoVendedor consultaComissao) {
        ListaVeiculosView estoque = new ListaVeiculosView(veiculos, false);
        ListaClientesView listaClientes = new ListaClientesView(clientes, false);
        CadastroClienteView cadastroCliente = new CadastroClienteView(clientes);
        HistoricoVendasView historico = new HistoricoVendasView(vendas);
        this.venda = new VendaView(vendas);
        this.comissao = new AcessoComissaoVendedorView(Objects.requireNonNull(consultaComissao));

        setName("painelVendedor");
        setLayout(new BorderLayout());
        setBackground(TemaVisual.FUNDO);

        VisaoGeralView visaoGeral = montarVisaoGeral(veiculos, clientes, vendas);
        JPanel inicio = new JPanel(new BorderLayout());
        inicio.add(visaoGeral.comRolagem());
        area("inicio", "Visão geral", inicio, visaoGeral::atualizar);
        barra.secao("OPERAÇÕES");
        area("carros", "Estoque de veículos", estoque, estoque::prepararParaUso);
        area("clientes", "Clientes", listaClientes, listaClientes::prepararParaUso);
        area("cadastro-cliente", "Cadastrar cliente", cadastroCliente, cadastroCliente::prepararParaUso);
        area("vendas", "Registrar venda", venda, venda::prepararParaUso);
        area("historico", "Histórico de vendas", historico, historico::prepararParaUso);
        barra.secao("MINHA ÁREA");
        area("comissao", "Minha comissão", comissao, () -> { });

        add(barra, BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);
        // Mesmo acabamento das telas do administrador (tabelas, campos, rolagem).
        TemaVisual.estilizarArvore(conteudo);
        prepararParaUso();
    }

    /**
     * Visao geral do vendedor: mesma estrutura da do administrador, com faixa
     * verde-azulada, vendas do mes e atalhos so para o que o vendedor usa.
     */
    private VisaoGeralView montarVisaoGeral(VeiculoController veiculos, ClienteController clientes,
            VendaController vendas) {
        String mes = YearMonth.now().getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("pt-BR"));
        return new VisaoGeralView("Seu dia de vendas, num só lugar.",
                new VisaoGeralView.Destaque("ÁREA DE VENDAS",
                        "Hora de fechar negócio.",
                        "Encontre o carro, atenda o cliente e registre a venda.",
                        "Registrar uma venda  →", () -> abrir("vendas"), VisaoGeralView.Cores.VENDAS),
                List.of(
                        new VisaoGeralView.Indicador("VEÍCULOS DISPONÍVEIS",
                                () -> String.valueOf(veiculos.totalDisponiveis()), "Prontos para mostrar ao cliente"),
                        new VisaoGeralView.Indicador("CLIENTES CADASTRADOS",
                                () -> String.valueOf(clientes.listarClientes().size()), "Na carteira da loja"),
                        new VisaoGeralView.Indicador("VENDAS ESTE MÊS",
                                () -> String.valueOf(vendasDoMes(vendas)), "Fechadas em " + mes)),
                "O essencial do atendimento",
                List.of(
                        new VisaoGeralView.Atalho("01 / ESTOQUE", "Encontre o veículo",
                                "Filtre por categoria, combustível e status.", "Ver estoque  →",
                                "atalhoVendedor-carros", () -> abrir("carros")),
                        new VisaoGeralView.Atalho("02 / CLIENTES", "Cadastre um cliente",
                                "Deixe o cliente pronto para a venda.", "Cadastrar cliente  →",
                                "atalhoVendedor-cadastro-cliente", () -> abrir("cadastro-cliente")),
                        new VisaoGeralView.Atalho("03 / MINHA ÁREA", "Minha comissão",
                                "Consulte com seu código e sua senha.", "Ver comissão  →",
                                "atalhoVendedor-comissao", () -> abrir("comissao"))));
    }

    private static long vendasDoMes(VendaController vendas) {
        YearMonth agora = YearMonth.now();
        return vendas.listarVendas().stream()
                .filter(v -> v.getData() != null && YearMonth.from(v.getData()).equals(agora))
                .count();
    }

    private void area(String chave, String titulo, JPanel tela, Runnable aoAbrir) {
        tela.setName("areaVendedor-" + chave);
        conteudo.add(tela, chave);
        preparar.put(chave, aoAbrir);
        barra.link(titulo, chave, "vendedor-" + chave, () -> abrir(chave));
    }

    /**
     * Mostra o botao Sair no rodape da barra lateral. Chamado pela janela, que
     * sabe fechar a si mesma e voltar ao login.
     */
    void mostrarSair(Runnable acao) {
        barra.sair("sairVendedor", acao);
    }

    private void abrir(String area) {
        // Trocar de tela apaga a consulta de comissao e o atendimento em andamento.
        limpar();
        preparar.getOrDefault(area, () -> { }).run();
        ((CardLayout) conteudo.getLayout()).show(conteudo, area);
        barra.selecionar(area);
    }

    private void limpar() {
        comissao.limpar();
        venda.limpar();
    }

    public void prepararParaUso() {
        abrir("inicio");
    }

    @Override
    public void removeNotify() {
        limpar();
        super.removeNotify();
    }
}
