package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import br.com.f2a.concessionaria.util.ConversorData;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.ResumoVendas;

/** Tela com o histórico das vendas registradas. */
public class HistoricoVendasView extends JPanel {

    private final VendaController controller;
    private final JTextField campoDataInicial = criarCampoData("dataInicialHistorico");
    private final JTextField campoDataFinal = criarCampoData("dataFinalHistorico");
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel();
    private final JLabel rotuloResumo = new JLabel(" ");

    public HistoricoVendasView(VendaController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        // Mesmo padrao das outras telas: titulo em cima, filtro embaixo.
        add(montarTitulo(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        add(montarFiltroPeriodo(), BorderLayout.SOUTH);
        atualizarHistorico();
    }

    /** Recarrega o histórico sempre que a tela volta a ser exibida. */
    public void prepararParaUso() {
        atualizarHistorico();
    }

    private JPanel montarTitulo() {
        JLabel titulo = new JLabel("Histórico de Vendas");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);

        rotuloResultado.setName("resultadoHistoricoVendas");
        rotuloResultado.setFont(TemaVisual.fonteNormal(12f));
        rotuloResultado.setForeground(TemaVisual.CINZA_TEXTO);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.add(titulo, BorderLayout.WEST);
        painel.add(rotuloResultado, BorderLayout.EAST);
        rotuloResumo.setFont(TemaVisual.fonteNegrito(12f));
        rotuloResumo.setName("resumoHistoricoVendas");
        rotuloResumo.setForeground(TemaVisual.AZUL_MARCA);
        painel.add(rotuloResumo, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarFiltroPeriodo() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        painel.add(TemaVisual.rotuloCampo("Data inicial:"));
        painel.add(campoDataInicial);
        painel.add(TemaVisual.rotuloCampo("Data final:"));
        painel.add(campoDataFinal);

        JButton filtrar = TemaVisual.botaoPrimario("Filtrar");
        filtrar.setName("aplicarFiltroHistorico");
        filtrar.addActionListener(e -> filtrarPorPeriodo());
        painel.add(filtrar);

        JButton limpar = TemaVisual.botaoSecundario("Limpar");
        limpar.setName("limparFiltroHistorico");
        limpar.addActionListener(e -> {
            campoDataInicial.setText("");
            campoDataFinal.setText("");
            atualizarHistorico();
        });
        painel.add(limpar);

        // Enter em qualquer um dos campos tambem aplica o filtro.
        campoDataInicial.addActionListener(e -> filtrarPorPeriodo());
        campoDataFinal.addActionListener(e -> filtrarPorPeriodo());
        return painel;
    }

    /**
     * Aplica o filtro de periodo sobre o historico.
     *
     * A tela so converte o texto em data e mostra o resultado. Quem confere se
     * o intervalo faz sentido e o VendaController, que por sua vez usa o
     * ValidadorPeriodo do pacote util. Assim a mesma regra vale para o resumo
     * de vendas e para os relatorios, sem codigo repetido.
     */
    private void filtrarPorPeriodo() {
        try {
            LocalDate inicio = ConversorData.converter(campoDataInicial.getText(), "Data inicial");
            LocalDate fim = ConversorData.converter(campoDataFinal.getText(), "Data final");

            // Os dois campos em branco significam "quero ver tudo".
            if (inicio == null && fim == null) {
                atualizarHistorico();
                return;
            }

            List<Venda> vendas = controller.listarVendasPorPeriodo(inicio, fim);
            modeloTabela.setVendas(vendas);
            atualizarResumo(vendas);
            rotuloResultado.setForeground(TemaVisual.CINZA_TEXTO);

            if (vendas.isEmpty()) {
                rotuloResultado.setText("Nenhuma venda no período.");
            } else {
                rotuloResultado.setText(vendas.size()
                        + (vendas.size() == 1 ? " venda no período" : " vendas no período"));
            }

        } catch (IllegalArgumentException erro) {
            // Mensagens vindas do ConversorData e do ValidadorPeriodo.
            modeloTabela.setVendas(List.of());
            rotuloResumo.setText(" ");
            rotuloResultado.setForeground(TemaVisual.VERMELHO_ERRO);
            rotuloResultado.setText(erro.getMessage());
        }
    }

    private static JTextField criarCampoData(String nome) {
        JTextField campo = TemaVisual.comFontePadrao(new JTextField(10));
        campo.setName(nome);
        FiltroData.aplicar(campo);
        campo.setToolTipText("Formato: dd/mm/aaaa");
        campo.setPreferredSize(new java.awt.Dimension(110, 30));
        return campo;
    }

    private JScrollPane montarTabela() {
        JTable tabela = new JTable(modeloTabela);
        tabela.setName("tabelaHistoricoVendas");
        tabela.setFont(TemaVisual.fonteNormal(12f));
        tabela.setRowHeight(30);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        configurarColunas(tabela);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA));
        return rolagem;
    }

    private static void configurarColunas(JTable tabela) {
        TableColumnModel colunas = tabela.getColumnModel();
        colunas.getColumn(0).setPreferredWidth(90);
        colunas.getColumn(1).setPreferredWidth(170);
        colunas.getColumn(2).setPreferredWidth(230);
        colunas.getColumn(3).setPreferredWidth(170);
        colunas.getColumn(4).setPreferredWidth(110);

        DefaultTableCellRenderer moedaRenderer = new DefaultTableCellRenderer();
        moedaRenderer.setHorizontalAlignment(JLabel.RIGHT);
        colunas.getColumn(4).setCellRenderer(moedaRenderer);
    }

    private void atualizarHistorico() {
        rotuloResultado.setForeground(TemaVisual.CINZA_TEXTO);
        List<Venda> vendas = controller.listarVendas();
        modeloTabela.setVendas(vendas);
        atualizarResumo(vendas);

        if (vendas.isEmpty()) {
            rotuloResultado.setText("Nenhuma venda registrada.");
        } else {
            rotuloResultado.setText(vendas.size()
                    + (vendas.size() == 1 ? " venda registrada" : " vendas registradas"));
        }
    }

    private void atualizarResumo(List<Venda> vendas) {
        ResumoVendas resumo = new ResumoVendas(vendas);
        NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
        rotuloResumo.setText("Resumo: " + resumo.getQuantidadeVendas()
                + " venda(s) | total vendido: " + moeda.format(resumo.getTotalVendido())
                + " | ticket médio: " + moeda.format(resumo.getTicketMedio()));
    }

    private static final class ModeloTabela extends AbstractTableModel {
        private static final String[] COLUNAS = {
                "Data", "Cliente", "Veículo", "Vendedor", "Valor"
        };
        private static final Locale LOCALIDADE_BRASILEIRA = Locale.of("pt", "BR");

        private final NumberFormat formatoMoeda =
                NumberFormat.getCurrencyInstance(LOCALIDADE_BRASILEIRA);
        private List<Venda> vendas = List.of();

        void setVendas(List<Venda> vendas) {
            this.vendas = vendas;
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
                case 3 -> venda.getVendedor().getNome();
                case 4 -> formatoMoeda.format(venda.getValor());
                default -> throw new IndexOutOfBoundsException("Coluna inválida: " + coluna);
            };
        }

        private static String descreverVeiculo(Veiculo veiculo) {
            return veiculo.getMarca() + " " + veiculo.getModelo()
                    + " (" + veiculo.getChassi() + ")";
        }
    }
}
