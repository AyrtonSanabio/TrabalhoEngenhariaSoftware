package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.util.Arrays;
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
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JCheckBox;
import javax.swing.table.AbstractTableModel;

import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CredencialVendedor;
import br.com.f2a.concessionaria.model.Vendedor;

/** Tela de listagem e busca de vendedores por codigo. */
public class ListaVendedoresView extends JPanel {

    private final VendedorController controller;
    private final JTextField campoCodigo = TemaVisual.comFontePadrao(new JTextField());
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel();
    private final JTable tabela = new JTable(modeloTabela);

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

        JButton editar = TemaVisual.botaoSecundario("Editar selecionado");
        editar.addActionListener(e -> editarSelecionado());
        painel.add(editar);

        JButton excluir = TemaVisual.botaoSecundario("Excluir selecionado");
        excluir.addActionListener(e -> excluirSelecionado());
        painel.add(excluir);

        JButton senha = TemaVisual.botaoSecundario("Definir senha");
        senha.addActionListener(e -> definirSenhaSelecionado());
        painel.add(senha);
        return painel;
    }

    /**
     * Gerente define ou troca a senha de acesso a comissao do vendedor.
     * A senha nunca aparece na tela nem nas mensagens, e os campos e arrays
     * sao apagados assim que o dialogo fecha.
     */
    private void definirSenhaSelecionado() {
        JPasswordField senha = new JPasswordField(16);
        JPasswordField confirmacao = new JPasswordField(16);
        senha.setName("novaSenha");
        confirmacao.setName("confirmacaoSenha");
        char[] digitada = null;
        char[] repetida = null;
        try {
            Vendedor v = selecionado();
            JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
            formulario.add(new JLabel("Vendedor:")); formulario.add(new JLabel(v.getCodigo() + " - " + v.getNome()));
            formulario.add(new JLabel("Nova senha:")); formulario.add(senha);
            formulario.add(new JLabel("Confirmar senha:")); formulario.add(confirmacao);
            formulario.add(new JLabel("Regras:"));
            formulario.add(new JLabel("<html>Mínimo de " + CredencialVendedor.TAMANHO_MINIMO
                    + " caracteres, diferente do código<br>e sem senhas óbvias.</html>"));
            if (JOptionPane.showConfirmDialog(this, formulario, "Definir senha do vendedor",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                digitada = senha.getPassword();
                repetida = confirmacao.getPassword();
                controller.definirSenha(v.getCodigo(), digitada, repetida);
                atualizarListagem();
                JOptionPane.showMessageDialog(this, "Senha definida para o vendedor " + v.getCodigo() + ".");
            }
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível definir a senha",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            if (digitada != null) Arrays.fill(digitada, '\0');
            if (repetida != null) Arrays.fill(repetida, '\0');
            senha.setText("");
            confirmacao.setText("");
        }
    }

    private Vendedor selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) throw new IllegalArgumentException("Selecione um vendedor na tabela.");
        return modeloTabela.getVendedor(tabela.convertRowIndexToModel(linha));
    }

    private void editarSelecionado() {
        try {
            Vendedor v = selecionado();
            JTextField nome = new JTextField(v.getNome());
            JTextField cpf = new JTextField(v.getCpf());
            JTextField telefone = new JTextField(v.getTelefone() == null ? "" : v.getTelefone());
            JTextField email = new JTextField(v.getEmail() == null ? "" : v.getEmail());
            JTextField salario = new JTextField(v.getSalarioFixo().toPlainString());
            JTextField comissao = new JTextField(v.getComissaoPercentual().toPlainString());
            JCheckBox ativo = new JCheckBox("Vendedor ativo", v.isAtivo());
            JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
            formulario.add(new JLabel("Código (não editável):")); formulario.add(new JLabel(v.getCodigo()));
            formulario.add(new JLabel("Nome:")); formulario.add(nome);
            formulario.add(new JLabel("CPF:")); formulario.add(cpf);
            formulario.add(new JLabel("Telefone:")); formulario.add(telefone);
            formulario.add(new JLabel("E-mail:")); formulario.add(email);
            formulario.add(new JLabel("Salário fixo:")); formulario.add(salario);
            formulario.add(new JLabel("Comissão %:")); formulario.add(comissao);
            formulario.add(new JLabel("Situação:")); formulario.add(ativo);
            if (JOptionPane.showConfirmDialog(this, formulario, "Editar vendedor",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                controller.atualizarVendedor(v.getCodigo(), nome.getText(), cpf.getText(), telefone.getText(),
                        email.getText(), salario.getText(), comissao.getText(), ativo.isSelected());
                atualizarListagem();
                JOptionPane.showMessageDialog(this, "Vendedor atualizado com sucesso.");
            }
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível editar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirSelecionado() {
        try {
            Vendedor v = selecionado();
            if (JOptionPane.showConfirmDialog(this, "Excluir o vendedor " + v.getNome() + "?",
                    "Confirmar exclusão", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                controller.excluirVendedor(v.getCodigo());
                atualizarListagem();
                JOptionPane.showMessageDialog(this, "Vendedor excluído com sucesso.");
            }
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível excluir",
                    JOptionPane.ERROR_MESSAGE);
        }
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
                "E-mail", "Salário fixo", "Comissão", "Situação", "Senha"};

        // Locale.of em vez de new Locale: o construtor esta depreciado.
        private final NumberFormat moeda =
                NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

        private List<Vendedor> vendedores = List.of();

        void setVendedores(List<Vendedor> vendedores) {
            this.vendedores = vendedores;
            fireTableDataChanged();
        }

        Vendedor getVendedor(int linha) {
            return vendedores.get(linha);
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
                // So o estado: a senha e o hash nunca aparecem na listagem.
                case 8 -> vendedor.possuiSenha() ? "Definida" : "Pendente";
                default -> throw new IndexOutOfBoundsException("Coluna invalida: " + coluna);
            };
        }

        private static String textoOpcional(String valor) {
            return valor == null ? "Nao informado" : valor;
        }
    }
}
