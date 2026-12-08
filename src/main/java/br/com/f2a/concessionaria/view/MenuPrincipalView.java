package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import br.com.f2a.concessionaria.controller.AcessoController;
import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.RelatorioController;

/**
 * Janela principal do sistema.
 *
 * A navegação lateral mantém os módulos acessíveis na mesma janela.
 */
public class MenuPrincipalView extends JFrame {

    // Nomes dos "cartoes" da area central. CardLayout empilha varios paineis
    // no mesmo espaco e mostra um por vez, identificado por um nome.
    private static final String CARTAO_INICIO = "inicio";
    private static final String CARTAO_CADASTRO = "cadastro";
    private static final String CARTAO_LISTAGEM = "listagem";
    private static final String CARTAO_CLIENTES = "clientes";
    private static final String CARTAO_CADASTRO_CLIENTE = "cadastro-cliente";
    private static final String CARTAO_VENDEDORES = "vendedores";
    private static final String CARTAO_CADASTRO_VENDEDOR = "cadastro-vendedor";
    private static final String CARTAO_COMISSAO = "comissao";
    private static final String CARTAO_VENDA = "venda";
    private static final String CARTAO_HISTORICO_VENDAS = "historico-vendas";
    private static final String CARTAO_RELATORIOS = "relatorios";

    // Sempre o mesmo objeto, entao a lista de veiculos sobrevive a trocar de
    // tela quantas vezes for.
    private final VeiculoController veiculoController;

    // A area central e o painel de cadastro sao guardados porque a troca de
    // tela precisa acessar os dois depois que a janela ja esta montada.
    private final JPanel areaCentral = new JPanel(new CardLayout());
    private final VeiculoView telaCadastro;
    private final ListaVeiculosView telaListagem;
    private final ListaClientesView telaClientes;
    private final CadastroClienteView telaCadastroCliente;
    private final ListaVendedoresView telaVendedores;
    private final CadastroVendedorView telaCadastroVendedor;
    private final ComissaoVendedorView telaComissao;
    private final VendaView telaVenda;
    private final HistoricoVendasView telaHistoricoVendas;
    private final RelatoriosView telaRelatorios;

    // Presentes quando o menu foi aberto pelo login: mostram "Senhas de acesso" e "Sair".
    private final AcessoController acessos;
    private final Runnable aoSair;

    public MenuPrincipalView(VeiculoController veiculoController, ClienteController clienteController,
                             VendedorController vendedorController, VendaController vendaController,
                             RelatorioController relatorioController) {
        this(veiculoController, clienteController, vendedorController, vendaController,
                relatorioController, null, null);
    }

    /**
     * Menu do administrador aberto pelo login.
     *
     * @param acessos para trocar as senhas de entrada; nulo esconde a opcao
     * @param aoSair  o que fazer ao clicar em Sair (voltar ao login); nulo esconde o botao
     */
    public MenuPrincipalView(VeiculoController veiculoController, ClienteController clienteController,
                             VendedorController vendedorController, VendaController vendaController,
                             RelatorioController relatorioController, AcessoController acessos,
                             Runnable aoSair) {
        this.acessos = acessos;
        this.aoSair = aoSair;
        this.veiculoController = veiculoController;
        this.clienteResumo = clienteController;
        this.vendaResumo = vendaController;
        this.telaCadastro = new VeiculoView(veiculoController);
        this.telaListagem = new ListaVeiculosView(veiculoController);
        this.telaClientes = new ListaClientesView(clienteController);
        this.telaCadastroCliente = new CadastroClienteView(clienteController);
        this.telaVendedores = new ListaVendedoresView(vendedorController);
        this.telaCadastroVendedor = new CadastroVendedorView(vendedorController);
        this.telaComissao = new ComissaoVendedorView(vendaController);
        this.telaVenda = new VendaView(vendaController);
        this.telaHistoricoVendas = new HistoricoVendasView(vendaController);
        this.telaRelatorios = new RelatoriosView(relatorioController);

        setTitle("F2A Tecnologia - Sistema de Concessionaria");
        setSize(1360, 900);
        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);



        // BorderLayout empilha: cabecalho no topo, conteudo no meio, rodape
        // embaixo. E o layout mais usado para organizar uma janela inteira.
        setLayout(new BorderLayout());
        add(montarNavegacao(), BorderLayout.WEST);
        add(montarAreaCentral(), BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);
        TemaVisual.estilizarArvore(areaCentral);
    }

    // Conteudo central
    /**
     * Monta a area central com os dois cartoes: a tela de boas vindas e a de
     * cadastro. Os dois ficam prontos desde o inicio, empilhados no mesmo
     * espaco, e o CardLayout mostra um por vez.
     */
    private JPanel montarAreaCentral() {
        visaoGeral = montarVisaoGeral();
        areaCentral.add(visaoGeral.comRolagem(), CARTAO_INICIO);
        areaCentral.add(telaCadastro, CARTAO_CADASTRO);
        areaCentral.add(telaListagem, CARTAO_LISTAGEM);
        areaCentral.add(telaClientes, CARTAO_CLIENTES);
        areaCentral.add(telaCadastroCliente, CARTAO_CADASTRO_CLIENTE);
        areaCentral.add(telaVendedores, CARTAO_VENDEDORES);
        areaCentral.add(telaCadastroVendedor, CARTAO_CADASTRO_VENDEDOR);
        areaCentral.add(telaComissao, CARTAO_COMISSAO);
        areaCentral.add(telaVenda, CARTAO_VENDA);
        areaCentral.add(telaHistoricoVendas, CARTAO_HISTORICO_VENDAS);
        areaCentral.add(telaRelatorios, CARTAO_RELATORIOS);
        return areaCentral;
    }

    // Mesma barra lateral da area de vendedores (ver BarraLateral).
    private final BarraLateral barraLateral = new BarraLateral("GESTÃO DE CONCESSIONÁRIA");
    private VisaoGeralView visaoGeral;

    private JPanel montarNavegacao() {
        BarraLateral barra = barraLateral;
        barra.link("Visão geral", CARTAO_INICIO, null, this::abrirInicio);
        barra.secao("OPERAÇÕES");
        barra.link("Estoque de veículos", CARTAO_LISTAGEM, null, this::abrirListagemVeiculos);
        barra.link("Cadastrar veículo", CARTAO_CADASTRO, null, this::abrirCadastroVeiculo);
        barra.link("Clientes", CARTAO_CLIENTES, null, this::abrirListagemClientes);
        barra.link("Cadastrar cliente", CARTAO_CADASTRO_CLIENTE, null, this::abrirCadastroCliente);
        barra.link("Registrar venda", CARTAO_VENDA, null, this::abrirVenda);
        barra.link("Histórico de vendas", CARTAO_HISTORICO_VENDAS, null, this::abrirHistoricoVendas);
        barra.link("Relatórios SQL", CARTAO_RELATORIOS, null, this::abrirRelatorios);
        barra.secao("EQUIPE COMERCIAL");
        barra.link("Vendedores", CARTAO_VENDEDORES, null, this::abrirListagemVendedores);
        barra.link("Cadastrar vendedor", CARTAO_CADASTRO_VENDEDOR, null, this::abrirCadastroVendedor);
        barra.link("Comissões", CARTAO_COMISSAO, null, this::abrirComissao);
        if (acessos != null) {
            barra.secao("ADMINISTRAÇÃO");
            barra.link("Senhas de acesso", "acao-senhas", null,
                    () -> SenhasAcessoDialog.abrir(this, acessos));
        }
        if (aoSair != null) {
            barra.sair("sairAdmin", () -> {
                dispose();
                aoSair.run();
            });
        }
        selecionarNavegacao(CARTAO_INICIO);
        return barra;
    }

    private void selecionarNavegacao(String chave) {
        barraLateral.selecionar(chave);
    }

    private void abrirInicio() {
        visaoGeral.atualizar();
        ((CardLayout) areaCentral.getLayout()).show(areaCentral, CARTAO_INICIO);
        selecionarNavegacao(CARTAO_INICIO);
    }

    private final ClienteController clienteResumo;
    private final VendaController vendaResumo;

    private VisaoGeralView montarVisaoGeral() {
        return new VisaoGeralView("Tudo o que você precisa para conduzir bons negócios.",
                new VisaoGeralView.Destaque("SEU PRÓXIMO NEGÓCIO COMEÇA AQUI",
                        "Mais controle. Novas conquistas.",
                        "Do estoque à venda, acompanhe cada etapa.",
                        "Registrar uma venda  →", this::abrirVenda, VisaoGeralView.Cores.ADMIN),
                java.util.List.of(
                        new VisaoGeralView.Indicador("VEÍCULOS DISPONÍVEIS",
                                () -> String.valueOf(veiculoController.totalDisponiveis()), "Prontos para venda"),
                        new VisaoGeralView.Indicador("CLIENTES",
                                () -> String.valueOf(clienteResumo.listarClientes().size()),
                                "Relacionamentos que geram negócios"),
                        new VisaoGeralView.Indicador("VENDAS REALIZADAS",
                                () -> String.valueOf(vendaResumo.listarVendas().size()), "Negociações concluídas")),
                "Sua rotina, a um clique",
                java.util.List.of(
                        new VisaoGeralView.Atalho("01 / ESTOQUE", "Encontre o veículo certo",
                                "Consulte veículos e filtre o estoque.", "Explorar estoque  →",
                                "atalhoEstoque", this::abrirListagemVeiculos),
                        new VisaoGeralView.Atalho("02 / CLIENTES", "Conecte oportunidades",
                                "Cadastre e consulte seus clientes.", "Ver clientes  →",
                                "atalhoClientes", this::abrirListagemClientes),
                        new VisaoGeralView.Atalho("03 / RESULTADOS", "Acompanhe suas vendas",
                                "Consulte o histórico de negociações.", "Ver histórico  →",
                                "atalhoHistorico", this::abrirHistoricoVendas)));
    }

    // Rodape
    private JPanel montarRodape() {
        JLabel equipe = new JLabel("Equipe F2A: Andre Nogueira, Ayrton Sanabio, Felipe Dias");
        equipe.setFont(TemaVisual.fonteNormal(11f));
        equipe.setForeground(TemaVisual.CINZA_TEXTO);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rodape.setBackground(TemaVisual.BRANCO);
        rodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)));
        rodape.add(equipe);
        return rodape;
    }

    /**
     * Mostra a tela de cadastro DENTRO desta janela.
     *
     * Antes este metodo fazia "new VeiculoView(...).setVisible(true)",
     * que criava uma janela nova a cada clique. Alem de deixar duas janelas na
     * barra de tarefas, clicar duas vezes no menu abria duas copias da mesma
     * tela. Agora o painel e um so, criado no construtor, e o CardLayout
     * apenas o traz para a frente.
     */
    private void abrirCadastroVeiculo() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_CADASTRO);
        selecionarNavegacao(CARTAO_CADASTRO);
        telaCadastro.prepararParaUso();
    }

    private void abrirListagemVeiculos() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_LISTAGEM);
        selecionarNavegacao(CARTAO_LISTAGEM);
        telaListagem.prepararParaUso();
    }

    private void abrirListagemClientes() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_CLIENTES);
        selecionarNavegacao(CARTAO_CLIENTES);
        telaClientes.prepararParaUso();
    }

    private void abrirCadastroCliente() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_CADASTRO_CLIENTE);
        selecionarNavegacao(CARTAO_CADASTRO_CLIENTE);
        telaCadastroCliente.prepararParaUso();
    }

    private void abrirCadastroVendedor() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_CADASTRO_VENDEDOR);
        selecionarNavegacao(CARTAO_CADASTRO_VENDEDOR);
        telaCadastroVendedor.prepararParaUso();
    }

    private void abrirListagemVendedores() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_VENDEDORES);
        selecionarNavegacao(CARTAO_VENDEDORES);
        telaVendedores.prepararParaUso();
    }

    private void abrirComissao() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_COMISSAO);
        selecionarNavegacao(CARTAO_COMISSAO);
        telaComissao.prepararParaUso();
    }

    private void abrirVenda() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_VENDA);
        selecionarNavegacao(CARTAO_VENDA);
        telaVenda.prepararParaUso();
    }

    private void abrirHistoricoVendas() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_HISTORICO_VENDAS);
        selecionarNavegacao(CARTAO_HISTORICO_VENDAS);
        telaHistoricoVendas.prepararParaUso();
    }

    private void abrirRelatorios() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_RELATORIOS);
        selecionarNavegacao(CARTAO_RELATORIOS);
        telaRelatorios.prepararParaUso();
    }
}
