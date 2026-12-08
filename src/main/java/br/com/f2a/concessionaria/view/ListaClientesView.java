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
import javax.swing.JOptionPane;
import javax.swing.table.AbstractTableModel;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.model.Cliente;

/** Tela de listagem e busca de clientes por CPF. */
public class ListaClientesView extends JPanel {

    private final ClienteController controller;
    private final JTextField campoCpf = TemaVisual.comFontePadrao(new JTextField());
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel();
    private final JTable tabela = new JTable(modeloTabela);
    private final boolean permitirAlteracoes;

    public ListaClientesView(ClienteController controller) {
        this(controller, true);
    }

    public ListaClientesView(ClienteController controller, boolean permitirAlteracoes) {
        this.controller = controller;
        this.permitirAlteracoes = permitirAlteracoes;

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

        JButton editar = TemaVisual.botaoSecundario("Editar selecionado");
        editar.addActionListener(e -> editarSelecionado());
        if (permitirAlteracoes) painel.add(editar);

        JButton excluir = TemaVisual.botaoSecundario("Excluir selecionado");
        excluir.addActionListener(e -> excluirSelecionado());
        if (permitirAlteracoes) painel.add(excluir);
        return painel;
    }

    private Cliente selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            throw new IllegalArgumentException("Selecione um cliente na tabela.");
        }
        return modeloTabela.getCliente(tabela.convertRowIndexToModel(linha));
    }

    private void editarSelecionado() {
        try {
            Cliente cliente = selecionado();
            JTextField nome = new JTextField(cliente.getNome(), 22);
            JTextField telefone = new JTextField(cliente.getTelefone() == null ? "" : cliente.getTelefone(), 22);
            JTextField email = new JTextField(cliente.getEmail() == null ? "" : cliente.getEmail(), 22);
            JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
            formulario.add(new JLabel("CPF (não editável):"));
            formulario.add(new JLabel(cliente.getCpf()));
            formulario.add(new JLabel("Nome:")); formulario.add(nome);
            formulario.add(new JLabel("Telefone:")); formulario.add(telefone);
            formulario.add(new JLabel("E-mail:")); formulario.add(email);
            if (JOptionPane.showConfirmDialog(this, formulario, "Editar cliente",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                controller.atualizarCliente(cliente.getCpf(), nome.getText(), telefone.getText(), email.getText());
                atualizarListagem();
                JOptionPane.showMessageDialog(this, "Cliente atualizado com sucesso.");
            }
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível editar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirSelecionado() {
        try {
            Cliente cliente = selecionado();
            int resposta = JOptionPane.showConfirmDialog(this,
                    "Excluir o cliente " + cliente.getNome() + "?", "Confirmar exclusão",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (resposta == JOptionPane.YES_OPTION) {
                controller.excluirCliente(cliente.getCpf());
                atualizarListagem();
                JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso.");
            }
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível excluir",
                    JOptionPane.ERROR_MESSAGE);
        }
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

        Cliente getCliente(int linha) {
            return clientes.get(linha);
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
