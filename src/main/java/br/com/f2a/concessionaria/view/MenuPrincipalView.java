package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.controller.VendaController;

/**
 * Janela principal do sistema.
 *
 * A barra de menu concentra as operacoes de veiculo e pode receber os demais
 * modulos do sistema sem trocar a janela principal.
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

    public MenuPrincipalView(VeiculoController veiculoController, ClienteController clienteController,
                             VendedorController vendedorController, VendaController vendaController) {
        this.veiculoController = veiculoController;
        this.telaCadastro = new VeiculoView(veiculoController);
        this.telaListagem = new ListaVeiculosView(veiculoController);
        this.telaClientes = new ListaClientesView(clienteController);
        this.telaCadastroCliente = new CadastroClienteView(clienteController);
        this.telaVendedores = new ListaVendedoresView(vendedorController);
        this.telaCadastroVendedor = new CadastroVendedorView(vendedorController);
        this.telaComissao = new ComissaoVendedorView(vendaController);
        this.telaVenda = new VendaView(vendaController);
        this.telaHistoricoVendas = new HistoricoVendasView(vendaController);

        setTitle("F2A Tecnologia - Sistema de Concessionaria");
        setSize(760, 460);
        setMinimumSize(new Dimension(620, 400));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setJMenuBar(montarBarraDeMenu());

        // BorderLayout empilha: cabecalho no topo, conteudo no meio, rodape
        // embaixo. E o layout mais usado para organizar uma janela inteira.
        setLayout(new BorderLayout());
        add(montarCabecalho(), BorderLayout.NORTH);
        add(montarAreaCentral(), BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);
    }

    // Barra de menu
    private JMenuBar montarBarraDeMenu() {
        JMenuItem itemCadastro = new JMenuItem("Cadastro");
        itemCadastro.setFont(TemaVisual.fonteNormal(13f));
        itemCadastro.addActionListener(e -> abrirCadastroVeiculo());

        JMenuItem itemListagem = new JMenuItem("Listar veiculos");
        itemListagem.setFont(TemaVisual.fonteNormal(13f));
        itemListagem.addActionListener(e -> abrirListagemVeiculos());

        JMenu menuVeiculo = new JMenu("Veiculo");
        menuVeiculo.setFont(TemaVisual.fonteNegrito(13f));
        menuVeiculo.setForeground(TemaVisual.AZUL_MARCA);
        menuVeiculo.add(itemCadastro);
        menuVeiculo.add(itemListagem);

        JMenuItem itemClientes = new JMenuItem("Consultar clientes");
        itemClientes.setFont(TemaVisual.fonteNormal(13f));
        itemClientes.addActionListener(e -> abrirListagemClientes());

        JMenu menuCliente = new JMenu("Cliente");
        menuCliente.setFont(TemaVisual.fonteNegrito(13f));
        menuCliente.setForeground(TemaVisual.AZUL_MARCA);
        JMenuItem itemCadastroCliente = new JMenuItem("Cadastrar cliente");
        itemCadastroCliente.setFont(TemaVisual.fonteNormal(13f));
        itemCadastroCliente.addActionListener(e -> abrirCadastroCliente());
        menuCliente.add(itemCadastroCliente);
        menuCliente.add(itemClientes);

        JMenuBar barra = new JMenuBar();
        barra.setBackground(TemaVisual.BRANCO);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TemaVisual.CINZA_BORDA));
        barra.add(menuVeiculo);
        JMenu menuVendedor = new JMenu("Vendedor");
        menuVendedor.setFont(TemaVisual.fonteNegrito(13f));
        menuVendedor.setForeground(TemaVisual.AZUL_MARCA);

        JMenuItem itemCadastroVendedor = new JMenuItem("Cadastrar vendedor");
        itemCadastroVendedor.setFont(TemaVisual.fonteNormal(13f));
        itemCadastroVendedor.addActionListener(e -> abrirCadastroVendedor());

        JMenuItem itemVendedores = new JMenuItem("Consultar vendedores");
        itemVendedores.setFont(TemaVisual.fonteNormal(13f));
        itemVendedores.addActionListener(e -> abrirListagemVendedores());

        JMenuItem itemComissao = new JMenuItem("Consultar comissão");
        itemComissao.setFont(TemaVisual.fonteNormal(13f));
        itemComissao.addActionListener(e -> abrirComissao());

        menuVendedor.add(itemCadastroVendedor);
        menuVendedor.add(itemVendedores);
        menuVendedor.add(itemComissao);

        barra.add(menuCliente);
        barra.add(menuVendedor);
        JMenu menuVenda = new JMenu("Venda");
        menuVenda.setFont(TemaVisual.fonteNegrito(13f));
        menuVenda.setForeground(TemaVisual.AZUL_MARCA);
        JMenuItem itemRegistrarVenda = new JMenuItem("Registrar venda");
        itemRegistrarVenda.setFont(TemaVisual.fonteNormal(13f));
        itemRegistrarVenda.addActionListener(e -> abrirVenda());
        JMenuItem itemHistoricoVendas = new JMenuItem("Histórico de vendas");
        itemHistoricoVendas.setFont(TemaVisual.fonteNormal(13f));
        itemHistoricoVendas.addActionListener(e -> abrirHistoricoVendas());
        menuVenda.add(itemRegistrarVenda);
        menuVenda.add(itemHistoricoVendas);
        barra.add(menuVenda);
        return barra;
    }

    // Cabecalho com a logo
    /**
     * Faixa azul do topo, com a logo no canto esquerdo.
     *
     * A logo vem em branco e cinza claro porque o fundo aqui e escuro.
     */
    private JPanel montarCabecalho() {
        LogoF2A logo = new LogoF2A(46, TemaVisual.BRANCO, new java.awt.Color(170, 190, 210));

        JPanel ladoEsquerdo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ladoEsquerdo.setOpaque(false);
        ladoEsquerdo.add(logo);

        JLabel subtitulo = new JLabel("Controle de Vendas");
        subtitulo.setFont(TemaVisual.fonteNormal(13f));
        subtitulo.setForeground(new java.awt.Color(190, 205, 220));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(TemaVisual.AZUL_MARCA);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        cabecalho.add(ladoEsquerdo, BorderLayout.WEST);
        cabecalho.add(subtitulo, BorderLayout.EAST);
        return cabecalho;
    }

    // Conteudo central
    /**
     * Monta a area central com os dois cartoes: a tela de boas vindas e a de
     * cadastro. Os dois ficam prontos desde o inicio, empilhados no mesmo
     * espaco, e o CardLayout mostra um por vez.
     */
    private JPanel montarAreaCentral() {
        areaCentral.add(montarConteudo(), CARTAO_INICIO);
        areaCentral.add(telaCadastro, CARTAO_CADASTRO);
        areaCentral.add(telaListagem, CARTAO_LISTAGEM);
        areaCentral.add(telaClientes, CARTAO_CLIENTES);
        areaCentral.add(telaCadastroCliente, CARTAO_CADASTRO_CLIENTE);
        areaCentral.add(telaVendedores, CARTAO_VENDEDORES);
        areaCentral.add(telaCadastroVendedor, CARTAO_CADASTRO_VENDEDOR);
        areaCentral.add(telaComissao, CARTAO_COMISSAO);
        areaCentral.add(telaVenda, CARTAO_VENDA);
        areaCentral.add(telaHistoricoVendas, CARTAO_HISTORICO_VENDAS);
        return areaCentral;
    }

    private JPanel montarConteudo() {
        JLabel titulo = new JLabel("Sistema de Controle de Concessionaria");
        titulo.setFont(TemaVisual.fonteTitulo(22f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        titulo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel instrucao = new JLabel("Use os menus Veiculo e Cliente para cadastrar e consultar.");
        instrucao.setFont(TemaVisual.fonteNormal(14f));
        instrucao.setForeground(TemaVisual.CINZA_TEXTO);
        instrucao.setAlignmentX(CENTER_ALIGNMENT);

        // Cartao branco centralizado sobre o fundo cinza claro.
        JPanel cartao = new JPanel();
        cartao.setLayout(new javax.swing.BoxLayout(cartao, javax.swing.BoxLayout.Y_AXIS));
        cartao.setBackground(TemaVisual.BRANCO);
        cartao.setBorder(TemaVisual.bordaCartao());
        cartao.add(titulo);
        cartao.add(Box.createVerticalStrut(10));
        cartao.add(instrucao);

        JPanel conteudo = new JPanel(new GridLayout(1, 1));
        conteudo.setBackground(TemaVisual.FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(45, 60, 45, 60));
        conteudo.add(cartao);
        return conteudo;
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
        telaCadastro.prepararParaUso();
    }

    private void abrirListagemVeiculos() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_LISTAGEM);
        telaListagem.prepararParaUso();
    }

    private void abrirListagemClientes() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_CLIENTES);
        telaClientes.prepararParaUso();
    }

    private void abrirCadastroCliente() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_CADASTRO_CLIENTE);
        telaCadastroCliente.prepararParaUso();
    }

    private void abrirCadastroVendedor() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_CADASTRO_VENDEDOR);
        telaCadastroVendedor.prepararParaUso();
    }

    private void abrirListagemVendedores() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_VENDEDORES);
        telaVendedores.prepararParaUso();
    }

    private void abrirComissao() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_COMISSAO);
        telaComissao.prepararParaUso();
    }

    private void abrirVenda() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_VENDA);
        telaVenda.prepararParaUso();
    }

    private void abrirHistoricoVendas() {
        CardLayout troca = (CardLayout) areaCentral.getLayout();
        troca.show(areaCentral, CARTAO_HISTORICO_VENDAS);
        telaHistoricoVendas.prepararParaUso();
    }
}
