package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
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

import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.Vendedor;

/** Tela de listagem e busca de vendedores por codigo. */
public class ListaVendedoresView extends JPanel {

    private final VendedorController controller;
    private final JTextField campoCodigo = TemaVisual.comFontePadrao(new JTextField());
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel();

    public ListaVendedoresView(VendedorController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        add(montarTitulo(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        add(montarBusca(), BorderLayout.SOUTH);

        // Enter no campo tambem dispara a busca.
        campoCodigo.addActionListener(e -> buscarVendedor());
        atualizarListagem();
    }

    public void prepararParaUso() {
        campoCodigo.setText("");
        atualizarListagem();
        campoCodigo.requestFocusInWindow();
    }

    private JPanel montarTitulo() {
        JLabel titulo = new JLabel("Lista de Vendedores");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);

        rotuloResultado.setFont(TemaVisual.fonteNormal(12f));
        rotuloResultado.setForeground(TemaVisual.CINZA_TEXTO);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.add(titulo, BorderLayout.WEST);
        painel.add(rotuloResultado, BorderLayout.EAST);
        return painel;
    }

    private JScrollPane montarTabela() {
        JTable tabela = new JTable(modeloTabela);
        tabela.setFont(TemaVisual.fonteNormal(12f));
        tabela.setRowHeight(30);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA));
        return rolagem;
    }

    private JPanel montarBusca() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        campoCodigo.setPreferredSize(new java.awt.Dimension(190, 30));
        campoCodigo.setToolTipText("Digite o código do vendedor");

        JButton buscar = TemaVisual.botaoPrimario("Buscar por código");
        buscar.addActionListener(e -> buscarVendedor());

        JButton listarTodos = TemaVisual.botaoSecundario("Listar todos");
        listarTodos.addActionListener(e -> {
            campoCodigo.setText("");
            atualizarListagem();
        });

        painel.add(new JLabel("Código:"));
        painel.add(campoCodigo);
        painel.add(buscar);
        painel.add(listarTodos);
        return painel;
    }

    private void buscarVendedor() {
        try {
            Vendedor vendedor = controller.buscarVendedorPorCodigo(campoCodigo.getText());

            if (vendedor == null) {
                modeloTabela.setVendedores(List.of());
                rotuloResultado.setText("Nenhum vendedor encontrado.");
                return;
            }

            modeloTabela.setVendedores(List.of(vendedor));
            rotuloResultado.setText("1 vendedor encontrado");
        } catch (IllegalArgumentException erro) {
            modeloTabela.setVendedores(List.of());
            rotuloResultado.setText(erro.getMessage());
        }
    }

    private void atualizarListagem() {
        List<Vendedor> vendedores = controller.listarVendedores();
        modeloTabela.setVendedores(vendedores);

        if (vendedores.isEmpty()) {
            rotuloResultado.setText("Nenhum vendedor encontrado.");
        } else {
            rotuloResultado.setText(vendedores.size()
                    + (vendedores.size() == 1 ? " vendedor" : " vendedores"));
        }
    }

    private static final class ModeloTabela extends AbstractTableModel {
        private static final String[] COLUNAS = {"Código", "Nome", "CPF", "Telefone",
                "E-mail", "Salário fixo", "Comissão", "Situação"};

        // Locale.of em vez de new Locale: o construtor esta depreciado.
        private final NumberFormat moeda =
                NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

        private List<Vendedor> vendedores = List.of();

        void setVendedores(List<Vendedor> vendedores) {
            this.vendedores = vendedores;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return vendedores.size();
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
            Vendedor vendedor = vendedores.get(linha);
            return switch (coluna) {
                case 0 -> vendedor.getCodigo();
                case 1 -> vendedor.getNome();
                case 2 -> vendedor.getCpf();
                case 3 -> textoOpcional(vendedor.getTelefone());
                case 4 -> textoOpcional(vendedor.getEmail());
                case 5 -> moeda.format(vendedor.getSalarioFixo());
                case 6 -> vendedor.getComissaoPercentual().toPlainString() + "%";
                case 7 -> vendedor.isAtivo() ? "Ativo" : "Inativo";
                default -> throw new IndexOutOfBoundsException("Coluna invalida: " + coluna);
            };
        }

        private static String textoOpcional(String valor) {
            return valor == null ? "Nao informado" : valor;
        }
    }
}
