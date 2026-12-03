package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.JOptionPane;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;

/** Tela de consulta e filtragem do estoque de veiculos. */
public class ListaVeiculosView extends JPanel {

    private static final String TODOS = "Todos";

    private final VeiculoController controller;
    private final JTextField campoBusca = TemaVisual.comFontePadrao(new JTextField());
    private final JComboBox<Object> comboCategoria = criarCombo(CategoriaVeiculo.values());
    private final JComboBox<Object> comboCombustivel = criarCombo(Combustivel.values());
    private final JComboBox<Object> comboStatus = criarCombo(StatusVeiculo.values());
    private final ModeloTabela modeloTabela = new ModeloTabela();
    private final JLabel rotuloResultado = new JLabel();
    private final JTable tabela = new JTable(modeloTabela);
    private final boolean permitirAlteracoes;

    public ListaVeiculosView(VeiculoController controller) {
        this(controller, true);
    }

    public ListaVeiculosView(VeiculoController controller, boolean permitirAlteracoes) {
        this.controller = controller;
        this.permitirAlteracoes = permitirAlteracoes;

        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        add(montarTitulo(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        add(montarFiltros(), BorderLayout.SOUTH);

        campoBusca.setToolTipText("Buscar por chassi, placa, marca ou modelo");
        campoBusca.getDocument().addDocumentListener(new DocumentoListenerSimples(this::atualizarTabela));
        comboCategoria.addActionListener(e -> atualizarTabela());
        comboCombustivel.addActionListener(e -> atualizarTabela());
        // A lista abre mostrando so os veiculos disponiveis; "Todos" continua no combo
        comboStatus.setSelectedItem(StatusVeiculo.DISPONIVEL);
        comboStatus.addActionListener(e -> atualizarTabela());
        atualizarTabela();
    }

    public void prepararParaUso() {
        atualizarTabela();
        campoBusca.requestFocusInWindow();
    }

    private JPanel montarTitulo() {
        JLabel titulo = new JLabel("Lista de Veiculos");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.add(titulo, BorderLayout.WEST);
        painel.add(rotuloResultado, BorderLayout.EAST);
        rotuloResultado.setFont(TemaVisual.fonteNormal(12f));
        rotuloResultado.setForeground(TemaVisual.CINZA_TEXTO);
        return painel;
    }

    private JScrollPane montarTabela() {
        tabela.setFont(TemaVisual.fonteNormal(12f));
        tabela.setRowHeight(30);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setDefaultRenderer(criarRendererCabecalho());
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setDefaultRenderer(Object.class, new AlinhamentoTabelaRenderer());

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA));
        return rolagem;
    }

    /**
     * Renderizador proprio para o cabecalho da tabela.
     *
     * Nao bastava chamar getTableHeader().setForeground(...): com o tema
     * nativo do Windows, o Look and Feel usa o renderizador DELE para desenhar
     * o cabecalho e ignora as cores definidas por fora. O resultado era o
     * fundo claro do Windows com o texto branco que estava configurado, ou
     * seja, "Chassi" e "Placa" invisiveis por serem branco no branco.
     *
     * Definindo o renderizador, a gente assume o desenho e as cores passam a
     * valer de verdade.
     */
    private static DefaultTableCellRenderer criarRendererCabecalho() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabela, Object valor,
                    boolean selecionado, boolean focado, int linha, int coluna) {
                JLabel rotulo = (JLabel) super.getTableCellRendererComponent(
                        tabela, valor, selecionado, focado, linha, coluna);

                rotulo.setFont(TemaVisual.fonteNegrito(12f));
                rotulo.setForeground(java.awt.Color.BLACK);
                rotulo.setBackground(new java.awt.Color(232, 234, 237));
                // setOpaque(true) e obrigatorio: sem ele o Swing nao pinta o
                // fundo do rotulo e a cor definida acima nao aparece.
                rotulo.setOpaque(true);
                rotulo.setHorizontalAlignment(LEFT);
                rotulo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, TemaVisual.CINZA_BORDA),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
                return rotulo;
            }
        };
    }

    private JPanel montarFiltros() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBackground(TemaVisual.BRANCO);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JPanel filtros = new JPanel(new java.awt.GridLayout(2, 5, 10, 8));
        filtros.setOpaque(false);

        campoBusca.setPreferredSize(new java.awt.Dimension(220, 30));
        filtros.add(new JLabel("Buscar:"));

        filtros.add(new JLabel("Categoria:"));

        filtros.add(new JLabel("Combustivel:"));

        filtros.add(new JLabel("Status:"));


        JButton limpar = TemaVisual.botaoSecundario("Limpar filtros");
        limpar.addActionListener(e -> limparFiltros());
        filtros.add(new JLabel(" "));
        filtros.add(campoBusca);
        filtros.add(comboCategoria);
        filtros.add(comboCombustivel);
        filtros.add(comboStatus);
        filtros.add(limpar);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        JButton editar = TemaVisual.botaoSecundario("Editar selecionado");
        editar.addActionListener(e -> editarSelecionado());
        JButton excluir = TemaVisual.botaoSecundario("Excluir selecionado");
        excluir.addActionListener(e -> excluirSelecionado());
        acoes.add(editar);
        acoes.add(excluir);
        painel.add(filtros, BorderLayout.CENTER);
        if (permitirAlteracoes) painel.add(acoes, BorderLayout.SOUTH);
        return painel;
    }

    private Veiculo selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) throw new IllegalArgumentException("Selecione um veículo na tabela.");
        return modeloTabela.getVeiculo(tabela.convertRowIndexToModel(linha));
    }

    private void editarSelecionado() {
        try {
            Veiculo v = selecionado();
            JTextField placa = new JTextField(v.getPlaca() == null ? "" : v.getPlaca());
            JTextField marca = new JTextField(v.getMarca());
            JTextField modelo = new JTextField(v.getModelo());
            JComboBox<CategoriaVeiculo> categoria = new JComboBox<>(CategoriaVeiculo.values());
            categoria.setSelectedItem(v.getCategoria());
            JComboBox<Combustivel> combustivel = new JComboBox<>(Combustivel.values());
            combustivel.setSelectedItem(v.getCombustivel());
            JTextField cor = new JTextField(v.getCor());
            JTextField fabricacao = new JTextField(String.valueOf(v.getAnoFabricacao()));
            JTextField anoModelo = new JTextField(String.valueOf(v.getAnoModelo()));
            JTextField km = new JTextField(String.valueOf(v.getQuilometragem()));
            JTextField compra = new JTextField(v.getValorCompra().toPlainString());
            JTextField anunciado = new JTextField(v.getValorVenda().toPlainString());
            JTextField observacao = new JTextField(v.getObservacao() == null ? "" : v.getObservacao());
            JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 6));
            formulario.add(new JLabel("Chassi (não editável):")); formulario.add(new JLabel(v.getChassi()));
            formulario.add(new JLabel("Placa:")); formulario.add(placa);
            formulario.add(new JLabel("Marca:")); formulario.add(marca);
            formulario.add(new JLabel("Modelo:")); formulario.add(modelo);
            formulario.add(new JLabel("Categoria:")); formulario.add(categoria);
            formulario.add(new JLabel("Combustível:")); formulario.add(combustivel);
            formulario.add(new JLabel("Cor:")); formulario.add(cor);
            formulario.add(new JLabel("Ano fabricação:")); formulario.add(fabricacao);
            formulario.add(new JLabel("Ano modelo:")); formulario.add(anoModelo);
            formulario.add(new JLabel("Quilometragem:")); formulario.add(km);
            formulario.add(new JLabel("Valor de compra:")); formulario.add(compra);
            formulario.add(new JLabel("Preço anunciado:")); formulario.add(anunciado);
            formulario.add(new JLabel("Observação:")); formulario.add(observacao);
            if (JOptionPane.showConfirmDialog(this, formulario, "Editar veículo",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                controller.atualizarFormulario(v.getChassi(), marca.getText(), modelo.getText(),
                        (CategoriaVeiculo) categoria.getSelectedItem(),
                        (Combustivel) combustivel.getSelectedItem(), cor.getText(),
                        fabricacao.getText(), anoModelo.getText(), compra.getText(), anunciado.getText(),
                        placa.getText(), km.getText(), observacao.getText());
                atualizarTabela();
                JOptionPane.showMessageDialog(this, "Veículo atualizado com sucesso.");
            }
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível editar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirSelecionado() {
        try {
            Veiculo v = selecionado();
            if (JOptionPane.showConfirmDialog(this,
                    "Excluir " + v.getMarca() + " " + v.getModelo() + "?", "Confirmar exclusão",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                controller.excluirVeiculo(v.getChassi());
                atualizarTabela();
                JOptionPane.showMessageDialog(this, "Veículo excluído com sucesso.");
            }
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(this, erro.getMessage(), "Não foi possível excluir",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabela() {
        CategoriaVeiculo categoria = enumSelecionado(comboCategoria, CategoriaVeiculo.class);
        Combustivel combustivel = enumSelecionado(comboCombustivel, Combustivel.class);
        StatusVeiculo status = enumSelecionado(comboStatus, StatusVeiculo.class);
        List<Veiculo> resultado = controller.filtrar(campoBusca.getText(), categoria, combustivel, status);
        modeloTabela.setVeiculos(resultado);
        rotuloResultado.setText(resultado.size() + (resultado.size() == 1 ? " veiculo" : " veiculos"));
    }

    private void limparFiltros() {
        campoBusca.setText("");
        comboCategoria.setSelectedIndex(0);
        comboCombustivel.setSelectedIndex(0);
        comboStatus.setSelectedItem(StatusVeiculo.DISPONIVEL);
    }

    private static <T> JComboBox<Object> criarCombo(T[] valores) {
        JComboBox<Object> combo = new JComboBox<>();
        combo.addItem(TODOS);
        for (T valor : valores) {
            combo.addItem(valor);
        }
        combo.setRenderer(criarRendererDescricao());
        return combo;
    }

    private static <T> T enumSelecionado(JComboBox<Object> combo, Class<T> tipo) {
        Object selecionado = combo.getSelectedItem();
        return tipo.isInstance(selecionado) ? tipo.cast(selecionado) : null;
    }

    private static ListCellRenderer<Object> criarRendererDescricao() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean selecionado, boolean focado) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, focado);
                setFont(TemaVisual.fonteNormal(12f));
                if (valor instanceof CategoriaVeiculo categoria) {
                    setText(categoria.getDescricao());
                } else if (valor instanceof Combustivel combustivel) {
                    setText(combustivel.getDescricao());
                } else if (valor instanceof StatusVeiculo status) {
                    setText(status.getDescricao());
                }
                return this;
            }
        };
    }

    private static final class AlinhamentoTabelaRenderer extends DefaultTableCellRenderer {
        private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        @Override
        protected void setValue(Object valor) {
            if (valor instanceof java.math.BigDecimal dinheiro) {
                setText(moeda.format(dinheiro));
            } else {
                super.setValue(valor);
            }
        }
    }

    private static final class ModeloTabela extends AbstractTableModel {
        private static final String[] COLUNAS = {
                "Chassi", "Placa", "Marca", "Modelo", "Categoria", "Combustivel", "Ano", "Valor de venda", "Status"
        };
        private List<Veiculo> veiculos = List.of();

        void setVeiculos(List<Veiculo> veiculos) {
            this.veiculos = veiculos;
            fireTableDataChanged();
        }

        Veiculo getVeiculo(int linha) {
            return veiculos.get(linha);
        }

        @Override
        public int getRowCount() {
            return veiculos.size();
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
            Veiculo veiculo = veiculos.get(linha);
            return switch (coluna) {
                case 0 -> veiculo.getChassi();
                case 1 -> veiculo.getPlaca() == null ? "Sem placa" : veiculo.getPlaca();
                case 2 -> veiculo.getMarca();
                case 3 -> veiculo.getModelo();
                case 4 -> veiculo.getCategoria().getDescricao();
                case 5 -> veiculo.getCombustivel().getDescricao();
                case 6 -> veiculo.getAnoFabricacao() + "/" + veiculo.getAnoModelo();
                case 7 -> veiculo.getValorVenda();
                case 8 -> veiculo.getStatus().getDescricao();
                default -> throw new IndexOutOfBoundsException("Coluna invalida: " + coluna);
            };
        }
    }

    @FunctionalInterface
    private interface Atualizador {
        void atualizar();
    }

    private static final class DocumentoListenerSimples implements javax.swing.event.DocumentListener {
        private final Atualizador atualizador;

        DocumentoListenerSimples(Atualizador atualizador) {
            this.atualizador = atualizador;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent evento) {
            atualizador.atualizar();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent evento) {
            atualizador.atualizar();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent evento) {
            atualizador.atualizar();
        }
    }
}
