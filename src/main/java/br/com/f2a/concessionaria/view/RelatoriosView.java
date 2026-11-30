package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import br.com.f2a.concessionaria.controller.RelatorioController;
import br.com.f2a.concessionaria.model.RelatorioDefinicao;
import br.com.f2a.concessionaria.model.RelatorioResultado;

/** Uma única área da interface para executar os doze relatórios SQL. */
public class RelatoriosView extends JPanel {

    private final RelatorioController controller;
    private final JComboBox<RelatorioDefinicao> combo = new JComboBox<>();
    private final JTextField campoMes = new JTextField(3);
    private final JTextField campoAno = new JTextField(5);
    private final JLabel explicacao = new JLabel(" ");
    private final JLabel resultado = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };

    public RelatoriosView(RelatorioController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        for (RelatorioDefinicao definicao : controller.listar()) {
            combo.addItem(definicao);
        }
        campoMes.setText(String.valueOf(LocalDate.now().getMonthValue()));
        campoAno.setText(String.valueOf(LocalDate.now().getYear()));
        combo.addActionListener(e -> atualizarExplicacao());

        add(montarCabecalho(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        add(montarControles(), BorderLayout.SOUTH);
        atualizarExplicacao();
    }

    public void prepararParaUso() {
        atualizarExplicacao();
    }

    private JPanel montarCabecalho() {
        JLabel titulo = new JLabel("Relatórios SQL");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        explicacao.setFont(TemaVisual.fonteNormal(12f));
        explicacao.setForeground(TemaVisual.CINZA_TEXTO);
        JPanel painel = new JPanel(new BorderLayout(0, 6));
        painel.setOpaque(false);
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(explicacao, BorderLayout.SOUTH);
        return painel;
    }

    private JScrollPane montarTabela() {
        JTable tabela = new JTable(modelo);
        tabela.setAutoCreateRowSorter(true);
        tabela.setRowHeight(28);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        return new JScrollPane(tabela);
    }

    private JPanel montarControles() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(TemaVisual.bordaCartao());
        combo.setPreferredSize(new java.awt.Dimension(330, 30));
        painel.add(new JLabel("Relatório:"));
        painel.add(combo);
        painel.add(new JLabel("Mês:"));
        painel.add(campoMes);
        painel.add(new JLabel("Ano:"));
        painel.add(campoAno);
        JButton executar = TemaVisual.botaoPrimario("Executar consulta");
        executar.addActionListener(e -> executar());
        painel.add(executar);
        painel.add(resultado);
        return painel;
    }

    private void atualizarExplicacao() {
        RelatorioDefinicao selecionado = (RelatorioDefinicao) combo.getSelectedItem();
        if (selecionado == null) return;
        explicacao.setText(selecionado.categoria() + ": " + selecionado.explicacao());
        campoMes.setEnabled(selecionado.pedeMesAno());
        campoAno.setEnabled(selecionado.pedeMesAno());
    }

    private void executar() {
        try {
            RelatorioResultado consulta = controller.executar(
                    (RelatorioDefinicao) combo.getSelectedItem(), campoMes.getText(), campoAno.getText());
            modelo.setDataVector(
                    consulta.linhas().stream().map(l -> l.toArray()).toArray(Object[][]::new),
                    consulta.colunas().toArray());
            resultado.setForeground(TemaVisual.CINZA_TEXTO);
            resultado.setText(consulta.linhas().size() + " resultado(s)");
        } catch (IllegalArgumentException erro) {
            modelo.setRowCount(0);
            resultado.setForeground(TemaVisual.VERMELHO_ERRO);
            resultado.setText(erro.getMessage());
        }
    }
}
