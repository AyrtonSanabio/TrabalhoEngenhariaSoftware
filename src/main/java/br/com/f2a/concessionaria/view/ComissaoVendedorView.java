package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;

import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.model.ResumoComissao;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.util.ConversorData;

/**
 * Tela de consulta da comissao de um vendedor.
 *
 * A tela so le os campos e mostra o resultado. Quem filtra as vendas e
 * calcula os valores e o VendaController, com a regra do Vendedor.
 */
public class ComissaoVendedorView extends JPanel {

    private static final NumberFormat MOEDA =
            NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private final VendaController controller;
    private final JTextField campoCodigo = TemaVisual.comFontePadrao(new JTextField());
    private final JTextField campoDataInicial = criarCampoData("dataInicialComissao");
    private final JTextField campoDataFinal = criarCampoData("dataFinalComissao");
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel(" ");

    // Valores do resumo que ficam embaixo da tabela.
    private final JLabel valorVendas = valorResumo("resumoVendas");
    private final JLabel valorTotalVendido = valorResumo("resumoTotalVendido");
    private final JLabel valorComissao = valorResumo("resumoComissao");
    private final JLabel valorSalarioFixo = valorResumo("resumoSalarioFixo");
    private final JLabel valorSalarioFinal = valorResumo("resumoSalarioFinal");
    private final JLabel rotuloComissao = TemaVisual.rotuloCampo("Comissão");

    public ComissaoVendedorView(VendaController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        add(montarCabecalho(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        // Mesmo padrao das outras telas: a consulta fica embaixo, abaixo do resumo.
        JPanel rodape = new JPanel(new BorderLayout(0, 12));
        rodape.setOpaque(false);
        rodape.add(montarResumo(), BorderLayout.NORTH);
        rodape.add(montarFiltro(), BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);

        // Enter em qualquer campo tambem faz a consulta.
        campoCodigo.addActionListener(e -> consultar());
        campoDataInicial.addActionListener(e -> consultar());
        campoDataFinal.addActionListener(e -> consultar());
        limparResultado();
    }

    public void prepararParaUso() {
        campoCodigo.setText("");
        campoDataInicial.setText("");
        campoDataFinal.setText("");
        limparResultado();
        campoCodigo.requestFocusInWindow();
    }

    private JPanel montarCabecalho() {
        JLabel titulo = new JLabel("Comissão do Vendedor");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);

        rotuloResultado.setName("resultadoComissao");
        rotuloResultado.setFont(TemaVisual.fonteNormal(12f));

        JPanel linhaTitulo = new JPanel(new BorderLayout());
        linhaTitulo.setOpaque(false);
        linhaTitulo.add(titulo, BorderLayout.WEST);
        linhaTitulo.add(rotuloResultado, BorderLayout.EAST);

        return linhaTitulo;
    }

    private JPanel montarFiltro() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        campoCodigo.setName("codigoComissao");
        campoCodigo.setToolTipText("Digite o código do vendedor");
        campoCodigo.setPreferredSize(new java.awt.Dimension(90, 30));

        JButton consultar = TemaVisual.botaoPrimario("Consultar");
        consultar.setName("consultarComissao");
        consultar.setPreferredSize(new java.awt.Dimension(100, 30));
        consultar.addActionListener(e -> consultar());

        JButton limpar = TemaVisual.botaoSecundario("Limpar");
        limpar.setName("limparComissao");
        limpar.setPreferredSize(new java.awt.Dimension(80, 30));
        limpar.addActionListener(e -> prepararParaUso());

        painel.add(TemaVisual.rotuloCampo("Código:"));
        painel.add(campoCodigo);
        // O periodo e opcional: em branco, entram todas as vendas.
        painel.add(TemaVisual.rotuloCampo("De:"));
        painel.add(campoDataInicial);
        painel.add(TemaVisual.rotuloCampo("Até:"));
        painel.add(campoDataFinal);
        painel.add(consultar);
        painel.add(limpar);
        return painel;
    }

    private JScrollPane montarTabela() {
        JTable tabela = new JTable(modeloTabela);
        tabela.setName("tabelaComissao");
        tabela.setFont(TemaVisual.fonteNormal(12f));
        tabela.setRowHeight(30);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);

        TableColumnModel colunas = tabela.getColumnModel();
        colunas.getColumn(0).setPreferredWidth(90);
        colunas.getColumn(1).setPreferredWidth(170);
        colunas.getColumn(2).setPreferredWidth(230);
        colunas.getColumn(3).setPreferredWidth(120);
        colunas.getColumn(4).setPreferredWidth(110);

        DefaultTableCellRenderer moedaRenderer = new DefaultTableCellRenderer();
        moedaRenderer.setHorizontalAlignment(JLabel.RIGHT);
        colunas.getColumn(3).setCellRenderer(moedaRenderer);
        colunas.getColumn(4).setCellRenderer(moedaRenderer);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA));
        return rolagem;
    }

    /** Faixa branca com os totais, um ao lado do outro. */
    private JPanel montarResumo() {
        JPanel painel = new JPanel(new GridLayout(2, 5, 16, 2));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        painel.add(TemaVisual.rotuloCampo("Vendas"));
        painel.add(TemaVisual.rotuloCampo("Total vendido"));
        painel.add(rotuloComissao);
        painel.add(TemaVisual.rotuloCampo("Salário fixo"));
        painel.add(TemaVisual.rotuloCampo("Salário final"));
        painel.add(valorVendas);
        painel.add(valorTotalVendido);
        painel.add(valorComissao);
        painel.add(valorSalarioFixo);
        painel.add(valorSalarioFinal);
        return painel;
    }

    private void consultar() {
        try {
            LocalDate inicio = ConversorData.converter(campoDataInicial.getText(), "Data inicial");
            LocalDate fim = ConversorData.converter(campoDataFinal.getText(), "Data final");

            ResumoComissao resumo = controller.consultarComissao(campoCodigo.getText(), inicio, fim);
            mostrar(resumo);

        } catch (IllegalArgumentException erro) {
            // Mensagens vindas do ConversorData, do ValidadorPeriodo e do controller.
            limparResultado();
            rotuloResultado.setForeground(TemaVisual.VERMELHO_ERRO);
            rotuloResultado.setText(erro.getMessage());
        }
    }

    private void mostrar(ResumoComissao resumo) {
        modeloTabela.setResumo(resumo);

        String situacao = resumo.getVendedor().isAtivo() ? "" : " (inativo)";
        rotuloResultado.setForeground(TemaVisual.CINZA_TEXTO);
        rotuloResultado.setText(resumo.getVendedor().getNome() + situacao);

        int quantidade = resumo.getQuantidadeVendas();
        BigDecimal percentual = resumo.getVendedor().getComissaoPercentual();
        valorVendas.setText(String.valueOf(quantidade));
        valorTotalVendido.setText(MOEDA.format(resumo.getTotalVendido()));
        // stripTrailingZeros tira o "2.50" e a troca deixa no padrao brasileiro: 2,5%.
        String textoPercentual = percentual.stripTrailingZeros().toPlainString().replace('.', ',');
        rotuloComissao.setText("Comissão (" + textoPercentual + "%)");
        valorComissao.setText(MOEDA.format(resumo.getTotalComissao()));
        valorSalarioFixo.setText(MOEDA.format(resumo.getVendedor().getSalarioFixo()));
        valorSalarioFinal.setText(MOEDA.format(resumo.getSalarioFinal()));

        if (quantidade == 0) {
            rotuloResultado.setText(rotuloResultado.getText() + " - nenhuma venda no período");
        }
    }

    private void limparResultado() {
        modeloTabela.setResumo(null);
        rotuloResultado.setForeground(TemaVisual.CINZA_TEXTO);
        rotuloResultado.setText("Informe o código do vendedor.");
        valorVendas.setText("-");
        valorTotalVendido.setText("-");
        rotuloComissao.setText("Comissão");
        valorComissao.setText("-");
        valorSalarioFixo.setText("-");
        valorSalarioFinal.setText("-");
    }

    private static JTextField criarCampoData(String nome) {
        JTextField campo = TemaVisual.comFontePadrao(new JTextField(10));
        campo.setName(nome);
        FiltroData.aplicar(campo);
        campo.setToolTipText("Opcional. Formato: dd/mm/aaaa");
        campo.setPreferredSize(new java.awt.Dimension(100, 30));
        return campo;
    }

    private static JLabel valorResumo(String nome) {
        JLabel rotulo = new JLabel("-");
        rotulo.setName(nome);
        rotulo.setFont(TemaVisual.fonteNegrito(15f));
        rotulo.setForeground(TemaVisual.AZUL_MARCA);
        return rotulo;
    }

    private static final class ModeloTabela extends AbstractTableModel {
        private static final String[] COLUNAS = {
                "Data", "Cliente", "Veículo", "Valor", "Comissão"
        };

        private ResumoComissao resumo;
        private List<Venda> vendas = List.of();

        void setResumo(ResumoComissao resumo) {
            this.resumo = resumo;
            this.vendas = resumo == null ? List.of() : resumo.getVendas();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return vendas.size();
        }

        @Override
        public int getColumnCount() {
            return COLUNAS.length;
        }

        @Override
        public String getColumnName(int coluna) {
            return COLUNAS[coluna];
        }

        @Override
        public Object getValueAt(int linha, int coluna) {
            Venda venda = vendas.get(linha);
            return switch (coluna) {
                case 0 -> ConversorData.formatar(venda.getData());
                case 1 -> venda.getCliente().getNome();
                case 2 -> descreverVeiculo(venda.getVeiculo());
                case 3 -> MOEDA.format(venda.getValor());
                case 4 -> MOEDA.format(resumo.comissaoDa(venda));
                default -> throw new IndexOutOfBoundsException("Coluna inválida: " + coluna);
            };
        }

        private static String descreverVeiculo(Veiculo veiculo) {
            return veiculo.getMarca() + " " + veiculo.getModelo()
                    + " (" + veiculo.getChassi() + ")";
        }
    }
}
