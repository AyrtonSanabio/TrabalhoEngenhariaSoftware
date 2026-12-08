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
        areaCentral.add(comRolagem(montarConteudo(), TemaVisual.FUNDO), CARTAO_INICIO);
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

    private final java.util.Map<String, javax.swing.JButton> navegacao = new java.util.LinkedHashMap<>();
    private final java.util.List<Runnable> atualizarIndicadores = new java.util.ArrayList<>();

    private JPanel montarNavegacao() {
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(TemaVisual.AZUL_MARCA);
        lateral.setPreferredSize(new Dimension(222, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(30, 18, 24, 18));
        JPanel marca = new JPanel(new BorderLayout(0, 14));
        marca.setOpaque(false);
        marca.add(new LogoF2A(48, TemaVisual.BRANCO, new java.awt.Color(150, 174, 197)), BorderLayout.NORTH);
        marca.add(texto("GESTÃO DE CONCESSIONÁRIA", 10, new java.awt.Color(150, 174, 197)), BorderLayout.SOUTH);
        lateral.add(marca, BorderLayout.NORTH);
        JPanel links = new JPanel();
        links.setOpaque(false);
        links.setLayout(new javax.swing.BoxLayout(links, javax.swing.BoxLayout.Y_AXIS));
        links.setBorder(BorderFactory.createEmptyBorder(36, 0, 0, 0));
        adicionarLink(links, "Visão geral", CARTAO_INICIO, this::abrirInicio);
        links.add(Box.createVerticalStrut(22));
        JLabel operacoes = texto("OPERAÇÕES", 10, new java.awt.Color(150, 174, 197));
        operacoes.setAlignmentX(LEFT_ALIGNMENT);
        links.add(operacoes);
        links.add(Box.createVerticalStrut(10));
        adicionarLink(links, "Estoque de veículos", CARTAO_LISTAGEM, this::abrirListagemVeiculos);
        adicionarLink(links, "Cadastrar veículo", CARTAO_CADASTRO, this::abrirCadastroVeiculo);
        adicionarLink(links, "Clientes", CARTAO_CLIENTES, this::abrirListagemClientes);
        adicionarLink(links, "Cadastrar cliente", CARTAO_CADASTRO_CLIENTE, this::abrirCadastroCliente);
        adicionarLink(links, "Registrar venda", CARTAO_VENDA, this::abrirVenda);
        adicionarLink(links, "Histórico de vendas", CARTAO_HISTORICO_VENDAS, this::abrirHistoricoVendas);
        adicionarLink(links, "Relatórios SQL", CARTAO_RELATORIOS, this::abrirRelatorios);
        links.add(Box.createVerticalStrut(22));
        JLabel equipe = texto("EQUIPE COMERCIAL", 10, new java.awt.Color(150, 174, 197));
        equipe.setAlignmentX(LEFT_ALIGNMENT);
        links.add(equipe);
        links.add(Box.createVerticalStrut(10));
        adicionarLink(links, "Vendedores", CARTAO_VENDEDORES, this::abrirListagemVendedores);
        adicionarLink(links, "Cadastrar vendedor", CARTAO_CADASTRO_VENDEDOR, this::abrirCadastroVendedor);
        adicionarLink(links, "Comissões", CARTAO_COMISSAO, this::abrirComissao);
        if (acessos != null || aoSair != null) {
            links.add(Box.createVerticalStrut(22));
            JLabel administracao = texto("ADMINISTRAÇÃO", 10, new java.awt.Color(150, 174, 197));
            administracao.setAlignmentX(LEFT_ALIGNMENT);
            links.add(administracao);
            links.add(Box.createVerticalStrut(10));
        }
        if (acessos != null) {
            adicionarLink(links, "Senhas de acesso", "acao-senhas",
                    () -> SenhasAcessoDialog.abrir(this, acessos));
        }
        if (aoSair != null) {
            adicionarLink(links, "Sair", "acao-sair", () -> {
                dispose();
                aoSair.run();
            });
        }
        javax.swing.JScrollPane rolagemLinks = comRolagem(links, TemaVisual.AZUL_MARCA);
        rolagemLinks.setOpaque(false);
        lateral.add(rolagemLinks, BorderLayout.CENTER);
        lateral.add(texto("F2A  /  Tecnologia que conecta", 11, new java.awt.Color(150, 174, 197)), BorderLayout.SOUTH);
        selecionarNavegacao(CARTAO_INICIO);
        return lateral;
    }

    private void adicionarLink(JPanel painel, String titulo, String chave, Runnable acao) {
        javax.swing.JButton botao = TemaVisual.botaoSecundario(titulo);
        botao.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 8));
        botao.addActionListener(e -> acao.run());
        navegacao.put(chave, botao);
        painel.add(botao);
        painel.add(Box.createVerticalStrut(4));
    }

    private void selecionarNavegacao(String chave) {
        navegacao.forEach((id, botao) -> {
            boolean selecionado = id.equals(chave);
            // O botao aparece com fundo branco, entao o texto usa o azul escuro da marca
            botao.setBackground(TemaVisual.BRANCO);
            botao.setForeground(TemaVisual.AZUL_MARCA);
            botao.setFont(selecionado ? TemaVisual.fonteNegrito(13) : TemaVisual.fonteNormal(13));
            // O item selecionado ganha uma faixa verde-azulada a esquerda para se destacar
            botao.setBorder(selecionado
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 4, 0, 0, TemaVisual.AZUL_CLARO),
                            BorderFactory.createEmptyBorder(10, 8, 10, 8))
                    : BorderFactory.createEmptyBorder(10, 12, 10, 8));
        });
    }

    private void abrirInicio() {
        atualizarIndicadores.forEach(Runnable::run);
        ((CardLayout) areaCentral.getLayout()).show(areaCentral, CARTAO_INICIO);
        selecionarNavegacao(CARTAO_INICIO);
    }

    /**
     * Coloca o painel dentro de uma barra de rolagem vertical, para que o
     * conteudo continue acessivel quando a janela for menor que ele.
     */
    private javax.swing.JScrollPane comRolagem(JPanel painel, java.awt.Color fundo) {
        javax.swing.JScrollPane rolagem = new javax.swing.JScrollPane(painel,
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(fundo);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        return rolagem;
    }

    private JLabel texto(String valor, int tamanho, java.awt.Color cor) {
        JLabel label = new JLabel(valor);
        label.setFont(TemaVisual.fonteNormal(tamanho));
        label.setForeground(cor);
        return label;
    }

    private JPanel montarConteudo() {
        JPanel conteudo = new JPanel(new BorderLayout(0, 26));
        conteudo.setBackground(TemaVisual.FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(30, 32, 30, 32));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 8));
        titulos.setOpaque(false);
        JLabel titulo = texto("Visão geral", 28, TemaVisual.AZUL_MARCA);
        titulo.setFont(TemaVisual.fonteTitulo(28));
        titulos.add(titulo);
        titulos.add(texto("Tudo o que você precisa para conduzir bons negócios.", 14, TemaVisual.CINZA_TEXTO));
        topo.add(titulos, BorderLayout.WEST);
        topo.add(texto(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy", java.util.Locale.forLanguageTag("pt-BR"))), 13, TemaVisual.CINZA_TEXTO), BorderLayout.EAST);
        conteudo.add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new javax.swing.BoxLayout(centro, javax.swing.BoxLayout.Y_AXIS));
        JPanel hero = new PainelDestaque();
        hero.setLayout(new BorderLayout());
        hero.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        hero.setPreferredSize(new Dimension(700, 205));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        JPanel mensagem = new JPanel();
        mensagem.setOpaque(false);
        mensagem.setLayout(new javax.swing.BoxLayout(mensagem, javax.swing.BoxLayout.Y_AXIS));
        mensagem.add(texto("SEU PRÓXIMO NEGÓCIO COMEÇA AQUI", 10, new java.awt.Color(139, 221, 211)));
        mensagem.add(Box.createVerticalStrut(14));
        JLabel chamada = texto("Mais controle. Novas conquistas.", 25, java.awt.Color.WHITE);
        chamada.setFont(TemaVisual.fonteTitulo(25));
        mensagem.add(chamada);
        mensagem.add(Box.createVerticalStrut(9));
        mensagem.add(texto("Do estoque à venda, acompanhe cada etapa.", 13, new java.awt.Color(199, 215, 228)));
        mensagem.add(Box.createVerticalStrut(22));
        javax.swing.JButton novaVenda = TemaVisual.botaoPrimario("Registrar uma venda  →");
        novaVenda.setBackground(new java.awt.Color(21, 133, 119));
        novaVenda.addActionListener(e -> abrirVenda());
        mensagem.add(novaVenda);
        hero.add(mensagem, BorderLayout.WEST);
        centro.add(hero);
        centro.add(Box.createVerticalStrut(22));
        JPanel indicadores = new JPanel(new GridLayout(1, 3, 16, 0));
        indicadores.setOpaque(false);
        indicadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        indicadores.add(indicador("VEÍCULOS DISPONÍVEIS", () -> String.valueOf(veiculoController.totalDisponiveis()), "Prontos para venda"));
        indicadores.add(indicador("CLIENTES", () -> String.valueOf(clienteResumo.listarClientes().size()), "Relacionamentos que geram negócios"));
        indicadores.add(indicador("VENDAS REALIZADAS", () -> String.valueOf(vendaResumo.listarVendas().size()), "Negociações concluídas"));
        centro.add(indicadores);
        centro.add(Box.createVerticalStrut(28));
        JPanel secao = new JPanel(new BorderLayout());
        secao.setOpaque(false);
        secao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel atalhos = texto("Acesso rápido", 18, TemaVisual.AZUL_MARCA);
        atalhos.setFont(TemaVisual.fonteNegrito(18));
        secao.add(atalhos, BorderLayout.WEST);
        secao.add(texto("Sua rotina, a um clique", 12, TemaVisual.CINZA_TEXTO), BorderLayout.EAST);
        centro.add(secao);
        centro.add(Box.createVerticalStrut(14));
        JPanel acoes = new JPanel(new GridLayout(1, 3, 16, 0));
        acoes.setOpaque(false);
        acoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 158));
        acoes.add(atalho("01 / ESTOQUE", "Encontre o veículo certo", "Consulte veículos e filtre o estoque.", "Explorar estoque  →", this::abrirListagemVeiculos));
        acoes.add(atalho("02 / CLIENTES", "Conecte oportunidades", "Cadastre e consulte seus clientes.", "Ver clientes  →", this::abrirListagemClientes));
        acoes.add(atalho("03 / RESULTADOS", "Acompanhe suas vendas", "Consulte o histórico de negociações.", "Ver histórico  →", this::abrirHistoricoVendas));
        centro.add(acoes);
        centro.add(Box.createVerticalGlue());
        conteudo.add(centro, BorderLayout.CENTER);
        return conteudo;
    }

    private final ClienteController clienteResumo;
    private final VendaController vendaResumo;

    private JPanel indicador(String titulo, java.util.function.Supplier<String> valor, String legenda) {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(TemaVisual.bordaCartao());
        painel.add(texto(titulo, 10, TemaVisual.CINZA_TEXTO), BorderLayout.NORTH);
        JLabel numero = texto(valor.get(), 30, TemaVisual.AZUL_MARCA);
        numero.setFont(TemaVisual.fonteTitulo(30));
        atualizarIndicadores.add(() -> numero.setText(valor.get()));
        painel.add(numero, BorderLayout.CENTER);
        painel.add(texto(legenda, 11, TemaVisual.CINZA_TEXTO), BorderLayout.SOUTH);
        return painel;
    }

    private JPanel atalho(String categoria, String titulo, String descricao, String acao, Runnable destino) {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(TemaVisual.bordaCartao());
        painel.add(texto(categoria, 10, new java.awt.Color(21, 133, 119)), BorderLayout.NORTH);
        JPanel corpo = new JPanel(new GridLayout(2, 1, 0, 7));
        corpo.setOpaque(false);
        JLabel nome = texto(titulo, 14, TemaVisual.AZUL_MARCA);
        nome.setFont(TemaVisual.fonteNegrito(14));
        corpo.add(nome);
        corpo.add(texto(descricao, 11, TemaVisual.CINZA_TEXTO));
        painel.add(corpo, BorderLayout.CENTER);
        javax.swing.JButton botao = TemaVisual.botaoSecundario(acao);
        botao.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        botao.setForeground(new java.awt.Color(21, 133, 119));
        botao.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        botao.addActionListener(e -> destino.run());
        painel.add(botao, BorderLayout.SOUTH);
        return painel;
    }

    /** Arte vetorial decorativa, desenhada pelo Swing sem arquivos externos. */
    private static class PainelDestaque extends JPanel {
        @Override protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D arte = (java.awt.Graphics2D) g.create();
            arte.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            arte.setPaint(new java.awt.GradientPaint(0, 0, TemaVisual.AZUL_MARCA, getWidth(), getHeight(), new java.awt.Color(34, 79, 103)));
            arte.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            arte.setColor(new java.awt.Color(255, 255, 255, 12));
            arte.setStroke(new java.awt.BasicStroke(1.5f));
            for (int i = 0; i < 5; i++) arte.drawOval(getWidth() - 260 + i * 28, -100 + i * 20, 360, 360);
            arte.translate(getWidth() - 310, 95);
            arte.setColor(new java.awt.Color(146, 201, 210, 100));
            java.awt.geom.Path2D carro = new java.awt.geom.Path2D.Double();
            carro.moveTo(10, 42); carro.lineTo(42, 32); carro.lineTo(85, 0); carro.lineTo(174, 0);
            carro.lineTo(214, 30); carro.lineTo(260, 40); carro.quadTo(274, 44, 274, 66);
            carro.lineTo(6, 66); carro.closePath();
            arte.draw(carro);
            arte.drawLine(91, 7, 68, 29); arte.drawLine(68, 29, 196, 29); arte.drawLine(196, 29, 171, 7);
            arte.drawLine(129, 7, 129, 29);
            for (int x : new int[]{60, 224}) {
                arte.setColor(new java.awt.Color(25, 56, 77)); arte.fillOval(x - 20, 49, 40, 40);
                arte.setColor(new java.awt.Color(146, 201, 210, 140)); arte.drawOval(x - 20, 49, 40, 40); arte.drawOval(x - 10, 59, 20, 20);
            }
            arte.dispose();
        }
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
