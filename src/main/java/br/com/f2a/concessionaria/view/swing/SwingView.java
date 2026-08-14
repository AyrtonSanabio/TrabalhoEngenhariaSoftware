package br.com.f2a.concessionaria.view.swing;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.model.Veiculo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SwingView extends JFrame {

    private static final String TELA_RESUMO = "resumo";
    private static final String TELA_VEICULOS = "veiculos";
    private static final String TELA_CLIENTES = "clientes";
    private static final String TELA_VENDEDORES = "vendedores";
    private static final String TELA_VENDAS = "vendas";

    private final CardLayout layoutTelas = new CardLayout();
    private final JPanel painelTelas = new JPanel(layoutTelas);
    private final Map<String, JButton> botoesNavegacao = new LinkedHashMap<>();

    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JLabel resumoVeiculos = criarValorResumo();
    private final JLabel resumoClientes = criarValorResumo();
    private final JLabel resumoVendedores = criarValorResumo();
    private final JLabel resumoVendas = criarValorResumo();
    private final JLabel resumoTotal = criarValorResumo();

    private final JTextField campoPlaca = novoCampo();
    private final JTextField campoMarca = novoCampo();
    private final JTextField campoModelo = novoCampo();
    private final JTextField campoAno = novoCampo();
    private final JTextField campoPreco = novoCampo();
    private final JButton botaoCadastrarVeiculo = TemaSwing.criarBotaoPrimario("Cadastrar veículo");
    private final JTextField campoBuscaVeiculo = novoCampo();
    private final JComboBox<String> tipoBuscaVeiculo = new JComboBox<>(
            new String[]{"Placa", "Marca", "Modelo"});
    private final JButton botaoBuscarVeiculo = TemaSwing.criarBotaoSecundario("Buscar");
    private final DefaultTableModel modeloVeiculos = criarModeloTabela(
            "Placa", "Marca", "Modelo", "Ano", "Preço", "Status");

    private final JTextField campoNomeCliente = novoCampo();
    private final JTextField campoCpfCliente = novoCampo();
    private final JTextField campoTelefoneCliente = novoCampo();
    private final JButton botaoCadastrarCliente = TemaSwing.criarBotaoPrimario("Cadastrar cliente");
    private final JTextField campoBuscaCliente = novoCampo();
    private final JButton botaoBuscarCliente = TemaSwing.criarBotaoSecundario("Buscar CPF");
    private final DefaultTableModel modeloClientes = criarModeloTabela("Nome", "CPF", "Telefone");

    private final JTextField campoCodigoVendedor = novoCampo();
    private final JTextField campoNomeVendedor = novoCampo();
    private final JButton botaoCadastrarVendedor = TemaSwing.criarBotaoPrimario("Cadastrar vendedor");
    private final JTextField campoBuscaVendedor = novoCampo();
    private final JButton botaoBuscarVendedor = TemaSwing.criarBotaoSecundario("Buscar código");
    private final DefaultTableModel modeloVendedores = criarModeloTabela("Código", "Nome");

    private final JTextField campoCpfVenda = novoCampo();
    private final JTextField campoPlacaVenda = novoCampo();
    private final JTextField campoVendedorVenda = novoCampo();
    private final JTextField campoValorVenda = novoCampo();
    private final JTextField campoDataVenda = novoCampo();
    private final JButton botaoRegistrarVenda = TemaSwing.criarBotaoPrimario("Concluir venda");
    private final DefaultTableModel modeloVendas = criarModeloTabela(
            "Data", "Cliente", "Veículo", "Vendedor", "Valor");

    public SwingView() {
        super("F2A | Controle de Vendas");
        configurarJanela();
        montarInterface();
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 680));
        setSize(1280, 780);
        setLocationRelativeTo(null);
    }

    private void montarInterface() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(TemaSwing.FUNDO);
        raiz.add(criarBarraLateral(), BorderLayout.WEST);

        painelTelas.setBackground(TemaSwing.FUNDO);
        painelTelas.add(criarTelaResumo(), TELA_RESUMO);
        painelTelas.add(criarTelaVeiculos(), TELA_VEICULOS);
        painelTelas.add(criarTelaClientes(), TELA_CLIENTES);
        painelTelas.add(criarTelaVendedores(), TELA_VENDEDORES);
        painelTelas.add(criarTelaVendas(), TELA_VENDAS);
        raiz.add(painelTelas, BorderLayout.CENTER);

        setContentPane(raiz);
        mostrarTela(TELA_RESUMO);
    }

    private JPanel criarBarraLateral() {
        JPanel lateral = new JPanel();
        lateral.setBackground(TemaSwing.AZUL_ESCURO);
        lateral.setPreferredSize(new Dimension(230, 0));
        lateral.setBorder(new EmptyBorder(28, 18, 22, 18));
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));

        JLabel marca = new JLabel("F2A");
        marca.setFont(new Font("Georgia", Font.BOLD, 36));
        marca.setForeground(Color.WHITE);
        marca.setAlignmentX(LEFT_ALIGNMENT);

        JLabel descricao = new JLabel("CONCESSIONÁRIA");
        descricao.setFont(new Font("Segoe UI Semibold", Font.BOLD, 11));
        descricao.setForeground(new Color(191, 207, 216));
        descricao.setAlignmentX(LEFT_ALIGNMENT);

        lateral.add(marca);
        lateral.add(descricao);
        lateral.add(Box.createVerticalStrut(38));
        lateral.add(criarBotaoNavegacao("Visão geral", TELA_RESUMO));
        lateral.add(Box.createVerticalStrut(7));
        lateral.add(criarBotaoNavegacao("Veículos", TELA_VEICULOS));
        lateral.add(Box.createVerticalStrut(7));
        lateral.add(criarBotaoNavegacao("Clientes", TELA_CLIENTES));
        lateral.add(Box.createVerticalStrut(7));
        lateral.add(criarBotaoNavegacao("Vendedores", TELA_VENDEDORES));
        lateral.add(Box.createVerticalStrut(7));
        lateral.add(criarBotaoNavegacao("Vendas", TELA_VENDAS));
        lateral.add(Box.createVerticalGlue());

        JLabel rodape = new JLabel("MVP • dados em memória");
        rodape.setFont(TemaSwing.FONTE_PEQUENA);
        rodape.setForeground(new Color(151, 174, 188));
        rodape.setAlignmentX(LEFT_ALIGNMENT);
        lateral.add(rodape);
        return lateral;
    }

    private JButton criarBotaoNavegacao(String texto, String tela) {
        JButton botao = new JButton(texto);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        botao.setForeground(new Color(220, 230, 235));
        botao.setBackground(TemaSwing.AZUL_ESCURO);
        botao.setFocusPainted(false);
        botao.setBorder(new EmptyBorder(12, 14, 12, 14));
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.addActionListener(evento -> mostrarTela(tela));
        botoesNavegacao.put(tela, botao);
        return botao;
    }

    private void mostrarTela(String tela) {
        layoutTelas.show(painelTelas, tela);
        for (Map.Entry<String, JButton> item : botoesNavegacao.entrySet()) {
            boolean selecionado = item.getKey().equals(tela);
            item.getValue().setBackground(selecionado ? TemaSwing.AZUL_MEDIO : TemaSwing.AZUL_ESCURO);
            item.getValue().setForeground(selecionado ? Color.WHITE : new Color(220, 230, 235));
        }
    }

    private JPanel criarTelaResumo() {
        JPanel tela = criarBaseTela("Visão geral", "Acompanhe a operação da concessionária em um só lugar.");

        JPanel conteudo = new JPanel();
        conteudo.setOpaque(false);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));

        JPanel indicadores = new JPanel(new GridLayout(1, 5, 12, 12));
        indicadores.setOpaque(false);
        indicadores.add(criarCartaoResumo("Disponíveis", resumoVeiculos, TemaSwing.VERDE));
        indicadores.add(criarCartaoResumo("Clientes", resumoClientes, new Color(56, 116, 173)));
        indicadores.add(criarCartaoResumo("Vendedores", resumoVendedores, new Color(116, 91, 143)));
        indicadores.add(criarCartaoResumo("Vendas", resumoVendas, TemaSwing.AMBAR));
        indicadores.add(criarCartaoResumo("Total vendido", resumoTotal, new Color(184, 72, 53)));
        indicadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));

        conteudo.add(indicadores);
        conteudo.add(Box.createVerticalStrut(22));
        conteudo.add(criarPainelDestaque());
        tela.add(conteudo, BorderLayout.CENTER);
        return tela;
    }

    private JPanel criarCartaoResumo(String titulo, JLabel valor, Color destaque) {
        JPanel cartao = criarCartao(new BorderLayout(0, 10));
        JPanel linha = new JPanel(new BorderLayout());
        linha.setBackground(destaque);
        linha.setPreferredSize(new Dimension(0, 5));

        JLabel rotulo = new JLabel(titulo.toUpperCase(Locale.ROOT));
        rotulo.setFont(new Font("Segoe UI Semibold", Font.BOLD, 11));
        rotulo.setForeground(TemaSwing.TEXTO_SUAVE);

        cartao.add(linha, BorderLayout.NORTH);
        cartao.add(rotulo, BorderLayout.CENTER);
        cartao.add(valor, BorderLayout.SOUTH);
        return cartao;
    }

    private JPanel criarPainelDestaque() {
        JPanel painel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new java.awt.GradientPaint(
                        0, 0, TemaSwing.AZUL_ESCURO,
                        getWidth(), getHeight(), TemaSwing.VERDE));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        painel.setOpaque(false);
        painel.setBorder(new EmptyBorder(30, 34, 30, 34));
        painel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        JLabel titulo = new JLabel("Do estoque ao fechamento");
        titulo.setFont(new Font("Georgia", Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);

        JLabel texto = new JLabel(
                "<html>Cadastre veículos, clientes e vendedores. Registre cada venda e acompanhe o histórico sem perder o vínculo entre as informações.</html>");
        texto.setFont(TemaSwing.FONTE_NORMAL);
        texto.setForeground(new Color(226, 237, 237));
        texto.setBorder(new EmptyBorder(10, 0, 0, 80));

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(texto, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarTelaVeiculos() {
        JPanel tela = criarBaseTela("Veículos", "Gerencie o estoque disponível para negociação.");
        tela.add(criarCorpoComFormulario(
                criarFormularioVeiculo(),
                criarPainelTabela(
                        criarBarraBuscaVeiculo(),
                        criarTabela(modeloVeiculos))), BorderLayout.CENTER);
        return tela;
    }

    private JPanel criarFormularioVeiculo() {
        JPanel formulario = criarFormulario("Novo veículo");
        adicionarCampo(formulario, "Placa", campoPlaca);
        adicionarCampo(formulario, "Marca", campoMarca);
        adicionarCampo(formulario, "Modelo", campoModelo);
        adicionarCampo(formulario, "Ano", campoAno);
        adicionarCampo(formulario, "Preço", campoPreco);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(botaoCadastrarVeiculo);
        return formulario;
    }

    private JPanel criarBarraBuscaVeiculo() {
        configurarCombo(tipoBuscaVeiculo);
        campoBuscaVeiculo.setPreferredSize(new Dimension(220, 36));
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.add(tipoBuscaVeiculo);
        barra.add(campoBuscaVeiculo);
        barra.add(botaoBuscarVeiculo);
        return barra;
    }

    private JPanel criarTelaClientes() {
        JPanel tela = criarBaseTela("Clientes", "Mantenha os compradores prontos para uma negociação.");
        tela.add(criarCorpoComFormulario(
                criarFormularioCliente(),
                criarPainelTabela(
                        criarBarraBuscaCliente(),
                        criarTabela(modeloClientes))), BorderLayout.CENTER);
        return tela;
    }

    private JPanel criarFormularioCliente() {
        JPanel formulario = criarFormulario("Novo cliente");
        adicionarCampo(formulario, "Nome", campoNomeCliente);
        adicionarCampo(formulario, "CPF", campoCpfCliente);
        adicionarCampo(formulario, "Telefone", campoTelefoneCliente);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(botaoCadastrarCliente);
        return formulario;
    }

    private JPanel criarBarraBuscaCliente() {
        campoBuscaCliente.setPreferredSize(new Dimension(260, 36));
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.add(new JLabel("CPF:"));
        barra.add(campoBuscaCliente);
        barra.add(botaoBuscarCliente);
        return barra;
    }

    private JPanel criarTelaVendedores() {
        JPanel tela = criarBaseTela("Vendedores", "Identifique quem conduziu cada venda.");
        tela.add(criarCorpoComFormulario(
                criarFormularioVendedor(),
                criarPainelTabela(
                        criarBarraBuscaVendedor(),
                        criarTabela(modeloVendedores))), BorderLayout.CENTER);
        return tela;
    }

    private JPanel criarFormularioVendedor() {
        JPanel formulario = criarFormulario("Novo vendedor");
        adicionarCampo(formulario, "Código", campoCodigoVendedor);
        adicionarCampo(formulario, "Nome", campoNomeVendedor);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(botaoCadastrarVendedor);
        return formulario;
    }

    private JPanel criarBarraBuscaVendedor() {
        campoBuscaVendedor.setPreferredSize(new Dimension(260, 36));
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.add(new JLabel("Código:"));
        barra.add(campoBuscaVendedor);
        barra.add(botaoBuscarVendedor);
        return barra;
    }

    private JPanel criarTelaVendas() {
        campoDataVenda.setText(LocalDate.now().format(formatoData));
        JPanel tela = criarBaseTela("Vendas", "Conclua negociações e consulte o histórico registrado.");
        tela.add(criarCorpoComFormulario(
                criarFormularioVenda(),
                criarPainelTabela(null, criarTabela(modeloVendas))), BorderLayout.CENTER);
        return tela;
    }

    private JPanel criarFormularioVenda() {
        JPanel formulario = criarFormulario("Registrar venda");
        adicionarCampo(formulario, "CPF do cliente", campoCpfVenda);
        adicionarCampo(formulario, "Placa do veículo", campoPlacaVenda);
        adicionarCampo(formulario, "Código do vendedor", campoVendedorVenda);
        adicionarCampo(formulario, "Valor da venda", campoValorVenda);
        adicionarCampo(formulario, "Data (dd/MM/aaaa)", campoDataVenda);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(botaoRegistrarVenda);
        return formulario;
    }

    private JPanel criarBaseTela(String titulo, String subtitulo) {
        JPanel tela = new JPanel(new BorderLayout(0, 20));
        tela.setBackground(TemaSwing.FUNDO);
        tela.setBorder(new EmptyBorder(26, 28, 26, 28));

        JPanel cabecalho = new JPanel();
        cabecalho.setOpaque(false);
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(TemaSwing.FONTE_TITULO);
        tituloLabel.setForeground(TemaSwing.AZUL_ESCURO);

        JLabel subtituloLabel = new JLabel(subtitulo);
        subtituloLabel.setFont(TemaSwing.FONTE_SUBTITULO);
        subtituloLabel.setForeground(TemaSwing.TEXTO_SUAVE);

        cabecalho.add(tituloLabel);
        cabecalho.add(Box.createVerticalStrut(4));
        cabecalho.add(subtituloLabel);
        tela.add(cabecalho, BorderLayout.NORTH);
        return tela;
    }

    private JPanel criarCorpoComFormulario(JPanel formulario, JPanel tabela) {
        JPanel corpo = new JPanel(new BorderLayout(18, 0));
        corpo.setOpaque(false);
        corpo.add(formulario, BorderLayout.WEST);
        corpo.add(tabela, BorderLayout.CENTER);
        return corpo;
    }

    private JPanel criarFormulario(String titulo) {
        JPanel formulario = criarCartao();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setPreferredSize(new Dimension(310, 0));

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(new Font("Georgia", Font.BOLD, 19));
        tituloLabel.setForeground(TemaSwing.AZUL_ESCURO);
        tituloLabel.setAlignmentX(LEFT_ALIGNMENT);
        formulario.add(tituloLabel);
        formulario.add(Box.createVerticalStrut(18));
        return formulario;
    }

    private void adicionarCampo(JPanel formulario, String rotulo, JTextField campo) {
        JLabel label = new JLabel(rotulo);
        label.setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        label.setForeground(TemaSwing.TEXTO);
        label.setAlignmentX(LEFT_ALIGNMENT);
        campo.setAlignmentX(LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        formulario.add(label);
        formulario.add(Box.createVerticalStrut(5));
        formulario.add(campo);
        formulario.add(Box.createVerticalStrut(13));
    }

    private JPanel criarPainelTabela(JPanel barra, JTable tabela) {
        JPanel painel = criarCartao(new BorderLayout(0, 14));
        if (barra != null) {
            painel.add(barra, BorderLayout.NORTH);
        }

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(Color.WHITE);
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JTable criarTabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        TemaSwing.configurarTabela(tabela);
        return tabela;
    }

    private JPanel criarCartao() {
        return criarCartao(new BorderLayout());
    }

    private JPanel criarCartao(java.awt.LayoutManager layout) {
        JPanel cartao = new JPanel(layout);
        cartao.setBackground(TemaSwing.CARTAO);
        TemaSwing.aplicarBordaCartao(cartao);
        return cartao;
    }

    private static JTextField novoCampo() {
        JTextField campo = new JTextField();
        TemaSwing.configurarCampo(campo);
        return campo;
    }

    private static JLabel criarValorResumo() {
        JLabel label = new JLabel("0");
        label.setFont(TemaSwing.FONTE_DESTAQUE);
        label.setForeground(TemaSwing.AZUL_ESCURO);
        return label;
    }

    private static DefaultTableModel criarModeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configurarCombo(JComboBox<String> combo) {
        combo.setFont(TemaSwing.FONTE_NORMAL);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(110, 36));
    }

    public void aoCadastrarVeiculo(ActionListener acao) {
        botaoCadastrarVeiculo.addActionListener(acao);
    }

    public void aoBuscarVeiculo(ActionListener acao) {
        botaoBuscarVeiculo.addActionListener(acao);
        campoBuscaVeiculo.addActionListener(acao);
    }

    public void aoCadastrarCliente(ActionListener acao) {
        botaoCadastrarCliente.addActionListener(acao);
    }

    public void aoBuscarCliente(ActionListener acao) {
        botaoBuscarCliente.addActionListener(acao);
        campoBuscaCliente.addActionListener(acao);
    }

    public void aoCadastrarVendedor(ActionListener acao) {
        botaoCadastrarVendedor.addActionListener(acao);
    }

    public void aoBuscarVendedor(ActionListener acao) {
        botaoBuscarVendedor.addActionListener(acao);
        campoBuscaVendedor.addActionListener(acao);
    }

    public void aoRegistrarVenda(ActionListener acao) {
        botaoRegistrarVenda.addActionListener(acao);
    }

    public String getPlaca() {
        return campoPlaca.getText();
    }

    public String getMarca() {
        return campoMarca.getText();
    }

    public String getModelo() {
        return campoModelo.getText();
    }

    public String getAno() {
        return campoAno.getText();
    }

    public String getPreco() {
        return campoPreco.getText();
    }

    public String getBuscaVeiculo() {
        return campoBuscaVeiculo.getText();
    }

    public String getTipoBuscaVeiculo() {
        return (String) tipoBuscaVeiculo.getSelectedItem();
    }

    public String getNomeCliente() {
        return campoNomeCliente.getText();
    }

    public String getCpfCliente() {
        return campoCpfCliente.getText();
    }

    public String getTelefoneCliente() {
        return campoTelefoneCliente.getText();
    }

    public String getBuscaCliente() {
        return campoBuscaCliente.getText();
    }

    public String getCodigoVendedor() {
        return campoCodigoVendedor.getText();
    }

    public String getNomeVendedor() {
        return campoNomeVendedor.getText();
    }

    public String getBuscaVendedor() {
        return campoBuscaVendedor.getText();
    }

    public String getCpfVenda() {
        return campoCpfVenda.getText();
    }

    public String getPlacaVenda() {
        return campoPlacaVenda.getText();
    }

    public String getVendedorVenda() {
        return campoVendedorVenda.getText();
    }

    public String getValorVenda() {
        return campoValorVenda.getText();
    }

    public String getDataVenda() {
        return campoDataVenda.getText();
    }

    public void exibirVeiculos(List<Veiculo> veiculos) {
        modeloVeiculos.setRowCount(0);
        for (Veiculo veiculo : veiculos) {
            modeloVeiculos.addRow(new Object[]{
                    veiculo.getPlaca(),
                    veiculo.getMarca(),
                    veiculo.getModelo(),
                    veiculo.getAno(),
                    formatoMoeda.format(veiculo.getPreco()),
                    veiculo.isDisponivel() ? "Disponível" : "Vendido"
            });
        }
    }

    public void exibirClientes(List<Cliente> clientes) {
        modeloClientes.setRowCount(0);
        for (Cliente cliente : clientes) {
            modeloClientes.addRow(new Object[]{
                    cliente.getNome(),
                    formatarCpf(cliente.getCpf()),
                    cliente.getTelefone()
            });
        }
    }

    public void exibirVendedores(List<Vendedor> vendedores) {
        modeloVendedores.setRowCount(0);
        for (Vendedor vendedor : vendedores) {
            modeloVendedores.addRow(new Object[]{vendedor.getCodigo(), vendedor.getNome()});
        }
    }

    public void exibirVendas(List<Venda> vendas) {
        modeloVendas.setRowCount(0);
        for (Venda venda : vendas) {
            modeloVendas.addRow(new Object[]{
                    venda.getData().format(formatoData),
                    venda.getCliente().getNome(),
                    venda.getVeiculo().getPlaca() + " " + venda.getVeiculo().getModelo(),
                    venda.getVendedor().getNome(),
                    formatoMoeda.format(venda.getValor())
            });
        }
    }

    public void atualizarResumo(
            int quantidadeVeiculos,
            int quantidadeClientes,
            int quantidadeVendedores,
            int quantidadeVendas,
            BigDecimal totalVendido) {
        resumoVeiculos.setText(String.valueOf(quantidadeVeiculos));
        resumoClientes.setText(String.valueOf(quantidadeClientes));
        resumoVendedores.setText(String.valueOf(quantidadeVendedores));
        resumoVendas.setText(String.valueOf(quantidadeVendas));
        resumoTotal.setText(formatoMoeda.format(totalVendido));
    }

    public void limparFormularioVeiculo() {
        campoPlaca.setText("");
        campoMarca.setText("");
        campoModelo.setText("");
        campoAno.setText("");
        campoPreco.setText("");
        campoPlaca.requestFocusInWindow();
    }

    public void limparFormularioCliente() {
        campoNomeCliente.setText("");
        campoCpfCliente.setText("");
        campoTelefoneCliente.setText("");
        campoNomeCliente.requestFocusInWindow();
    }

    public void limparFormularioVendedor() {
        campoCodigoVendedor.setText("");
        campoNomeVendedor.setText("");
        campoCodigoVendedor.requestFocusInWindow();
    }

    public void limparFormularioVenda() {
        campoCpfVenda.setText("");
        campoPlacaVenda.setText("");
        campoVendedorVenda.setText("");
        campoValorVenda.setText("");
        campoDataVenda.setText(LocalDate.now().format(formatoData));
        campoCpfVenda.requestFocusInWindow();
    }

    public void exibirSucesso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Operação concluída", JOptionPane.INFORMATION_MESSAGE);
    }

    public void exibirErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Não foi possível concluir", JOptionPane.ERROR_MESSAGE);
    }

    public void abrir() {
        setVisible(true);
    }

    private String formatarCpf(String cpf) {
        return cpf.substring(0, 3) + "."
                + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-"
                + cpf.substring(9, 11);
    }
}
