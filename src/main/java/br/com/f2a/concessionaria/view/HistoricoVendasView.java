package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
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

import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;

/** Tela com o histórico das vendas registradas. */
public class HistoricoVendasView extends JPanel {

    private final VendaController controller;
    private final JTextField campoDataInicial = criarCampoData("dataInicialHistorico");
    private final JTextField campoDataFinal = criarCampoData("dataFinalHistorico");
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel();

    public HistoricoVendasView(VendaController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        add(montarCabecalho(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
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
        return painel;
    }

    private JPanel montarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout(0, 12));
        cabecalho.setOpaque(false);
        cabecalho.add(montarTitulo(), BorderLayout.NORTH);
        cabecalho.add(montarFiltroPeriodo(), BorderLayout.CENTER);
        return cabecalho;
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
        filtrar.setPreferredSize(new java.awt.Dimension(90, 30));
        painel.add(filtrar);
        return painel;
    }

    private static JTextField criarCampoData(String nome) {
        JTextField campo = TemaVisual.comFontePadrao(new JTextField(10));
        campo.setName(nome);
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

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA));
        return rolagem;
    }

    private void atualizarHistorico() {
        List<Venda> vendas = controller.listarVendas();
        modeloTabela.setVendas(vendas);

        if (vendas.isEmpty()) {
            rotuloResultado.setText("Nenhuma venda registrada.");
        } else {
            rotuloResultado.setText(vendas.size()
                    + (vendas.size() == 1 ? " venda registrada" : " vendas registradas"));
        }
    }

    private static final class ModeloTabela extends AbstractTableModel {
        private static final String[] COLUNAS = {
                "Data", "Cliente", "Veículo", "Vendedor", "Valor"
        };
        private static final DateTimeFormatter FORMATO_DATA =
                DateTimeFormatter.ofPattern("dd/MM/uuuu");

        private final NumberFormat formatoMoeda =
                NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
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
                case 0 -> venda.getData().format(FORMATO_DATA);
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
