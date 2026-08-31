package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.model.Cliente;

/** Tela de listagem e busca de clientes por CPF. */
public class ListaClientesView extends JPanel {

    private final ClienteController controller;
    private final JTextField campoCpf = TemaVisual.comFontePadrao(new JTextField());
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel();

    public ListaClientesView(ClienteController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        add(montarTitulo(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        add(montarBusca(), BorderLayout.SOUTH);

        campoCpf.addActionListener(e -> buscarCliente());
        atualizarListagem();
    }

    public void prepararParaUso() {
        campoCpf.setText("");
        atualizarListagem();
        campoCpf.requestFocusInWindow();
    }

    private JPanel montarTitulo() {
        JLabel titulo = new JLabel("Lista de Clientes");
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

        campoCpf.setPreferredSize(new java.awt.Dimension(190, 30));
        campoCpf.setToolTipText("Digite o CPF do cliente");

        JButton buscar = TemaVisual.botaoPrimario("Buscar por CPF");
        buscar.addActionListener(e -> buscarCliente());

        JButton listarTodos = TemaVisual.botaoSecundario("Listar todos");
        listarTodos.addActionListener(e -> {
            campoCpf.setText("");
            atualizarListagem();
        });

        painel.add(new JLabel("CPF:"));
        painel.add(campoCpf);
        painel.add(buscar);
        painel.add(listarTodos);
        return painel;
    }

    private void buscarCliente() {
        try {
            Cliente cliente = controller.buscarClientePorCpf(campoCpf.getText());

            if (cliente == null) {
                modeloTabela.setClientes(List.of());
                rotuloResultado.setText("Nenhum cliente encontrado.");
                return;
            }

            modeloTabela.setClientes(List.of(cliente));
            rotuloResultado.setText("1 cliente encontrado");
        } catch (IllegalArgumentException erro) {
            modeloTabela.setClientes(List.of());
            rotuloResultado.setText(erro.getMessage());
        }
    }

    private void atualizarListagem() {
        List<Cliente> clientes = controller.listarClientes();
        modeloTabela.setClientes(clientes);

        if (clientes.isEmpty()) {
            rotuloResultado.setText("Nenhum cliente encontrado.");
        } else {
            rotuloResultado.setText(clientes.size()
                    + (clientes.size() == 1 ? " cliente" : " clientes"));
        }
    }

    private static final class ModeloTabela extends AbstractTableModel {
        private static final String[] COLUNAS = {"Nome", "CPF", "Telefone", "E-mail"};
        private List<Cliente> clientes = List.of();

        void setClientes(List<Cliente> clientes) {
            this.clientes = clientes;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return clientes.size();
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
            Cliente cliente = clientes.get(linha);
            return switch (coluna) {
                case 0 -> cliente.getNome();
                case 1 -> cliente.getCpf();
                case 2 -> textoOpcional(cliente.getTelefone());
                case 3 -> textoOpcional(cliente.getEmail());
                default -> throw new IndexOutOfBoundsException("Coluna invalida: " + coluna);
            };
        }

        private static String textoOpcional(String valor) {
            return valor == null ? "Nao informado" : valor;
        }
    }
}
