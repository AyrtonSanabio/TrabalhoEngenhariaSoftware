package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Janela de pesquisa reaproveitavel: mostra uma lista em tabela, filtra
 * enquanto o usuario digita e devolve o item escolhido.
 *
 * Serve para qualquer tipo (veiculo, cliente, vendedor). Quem chama informa
 * as colunas e como transformar cada item numa linha.
 *
 * Atalhos: Enter escolhe a linha selecionada, duplo clique tambem, Esc fecha
 * sem escolher.
 */
final class DialogoPesquisa<T> extends JDialog {

    private final List<T> itens;
    private final JTextField campoBusca = TemaVisual.comFontePadrao(new JTextField());
    private final JTable tabela;
    private final TableRowSorter<DefaultTableModel> ordenador;
    private final JLabel rotuloTotal = new JLabel();
    private T escolhido;

    private DialogoPesquisa(Window dono, String titulo, String[] colunas, List<T> itens,
                            Function<T, Object[]> linha) {
        super(dono, titulo, ModalityType.APPLICATION_MODAL);
        this.itens = itens;

        // Tabela so de leitura: o usuario escolhe, nao edita.
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linhaTabela, int coluna) {
                return false;
            }
        };
        for (T item : itens) {
            modelo.addRow(linha.apply(item));
        }

        tabela = new JTable(modelo);
        tabela.setName("tabelaPesquisa");
        tabela.setFont(TemaVisual.fonteNormal(12f));
        tabela.setRowHeight(28);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        ordenador = new TableRowSorter<>(modelo);
        tabela.setRowSorter(ordenador);

        montarTela();
        configurarAtalhos();
        filtrar();

        setSize(new Dimension(720, 420));
        setLocationRelativeTo(dono);
    }

    /**
     * Abre a pesquisa e espera o usuario escolher.
     *
     * @return o item escolhido, ou null se a janela foi fechada sem escolha
     */
    static <T> T escolher(Component origem, String titulo, String[] colunas, List<T> itens,
                          Function<T, Object[]> linha) {
        Window dono = SwingUtilities.getWindowAncestor(origem);
        DialogoPesquisa<T> dialogo = new DialogoPesquisa<>(dono, titulo, colunas, itens, linha);
        dialogo.setVisible(true);   // modal: so continua depois de fechar
        return dialogo.escolhido;
    }

    private void montarTela() {
        campoBusca.setName("campoPesquisa");
        campoBusca.setToolTipText("Digite qualquer parte do texto para filtrar");
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });

        rotuloTotal.setFont(TemaVisual.fonteNormal(12f));
        rotuloTotal.setForeground(TemaVisual.CINZA_TEXTO);

        JPanel busca = new JPanel(new BorderLayout(8, 0));
        busca.setOpaque(false);
        busca.add(TemaVisual.rotuloCampo("Pesquisar:"), BorderLayout.WEST);
        busca.add(campoBusca, BorderLayout.CENTER);
        busca.add(rotuloTotal, BorderLayout.EAST);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA));

        JButton selecionar = TemaVisual.botaoPrimario("Selecionar");
        selecionar.setName("selecionarPesquisa");
        selecionar.addActionListener(e -> confirmar());
        JButton cancelar = TemaVisual.botaoSecundario("Cancelar");
        cancelar.addActionListener(e -> dispose());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(selecionar);

        JPanel conteudo = new JPanel(new BorderLayout(0, 10));
        conteudo.setBackground(TemaVisual.FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        conteudo.add(busca, BorderLayout.NORTH);
        conteudo.add(rolagem, BorderLayout.CENTER);
        conteudo.add(botoes, BorderLayout.SOUTH);
        setContentPane(conteudo);
        getRootPane().setDefaultButton(selecionar);
    }

    private void configurarAtalhos() {
        // Duplo clique numa linha ja escolhe.
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    confirmar();
                }
            }
        });

        // Por padrao o Enter na tabela so desce uma linha. Aqui ele escolhe.
        tabela.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "escolher");
        tabela.getActionMap().put("escolher", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                confirmar();
            }
        });

        // Seta para baixo no campo de busca leva para a tabela.
        campoBusca.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "irParaTabela");
        campoBusca.getActionMap().put("irParaTabela", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                tabela.requestFocusInWindow();
            }
        });

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fechar");
        getRootPane().getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });
    }

    /**
     * Mostra so as linhas que contem o texto digitado em qualquer coluna,
     * sem diferenciar maiuscula de minuscula. Pattern.quote faz um "." ou
     * "(" digitado valer como texto comum, e nao como regex.
     */
    private void filtrar() {
        String texto = campoBusca.getText().trim();
        ordenador.setRowFilter(texto.isEmpty()
                ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));

        int visiveis = tabela.getRowCount();
        rotuloTotal.setText(visiveis + " de " + itens.size());

        // Ja deixa a primeira linha marcada: digitar e apertar Enter escolhe.
        if (visiveis > 0) {
            tabela.setRowSelectionInterval(0, 0);
        }
    }

    private void confirmar() {
        int linhaVisivel = tabela.getSelectedRow();
        if (linhaVisivel < 0) {
            return;
        }
        // A linha visivel muda com o filtro; convertRowIndexToModel acha o
        // item original na lista.
        escolhido = itens.get(tabela.convertRowIndexToModel(linhaVisivel));
        dispose();
    }
}
