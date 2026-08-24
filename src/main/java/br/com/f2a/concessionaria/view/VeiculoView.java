package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;

import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.util.ConversorMonetario;

/**
 * Tela de cadastro de veiculo.
 */
public class VeiculoView extends JPanel {

    private final VeiculoController controller;

    // Campos de texto onde o usuario digita.
    private final JTextField campoChassi = criarCampo();
    private final JTextField campoPlaca = criarCampo();
    private final JTextField campoMarca = criarCampo();
    private final JTextField campoModelo = criarCampo();
    private final JTextField campoCor = criarCampo();
    private final JTextField campoAnoFabricacao = criarCampo();
    private final JTextField campoAnoModelo = criarCampo();
    private final JTextField campoQuilometragem = criarCampo();
    private final JTextField campoValorCompra = criarCampo();
    private final JTextField campoValorVenda = criarCampo();

    // Listas de opcoes alimentadas direto pelo enum, entao e impossivel o
    // usuario escolher uma categoria ou combustivel que nao existe.
    private final JComboBox<CategoriaVeiculo> comboCategoria =
            new JComboBox<>(CategoriaVeiculo.values());
    private final JComboBox<Combustivel> comboCombustivel =
            new JComboBox<>(Combustivel.values());

    // Faixa de mensagem e contador do rodape.
    private final JLabel rotuloMensagem = new JLabel(" ");
    private final JLabel rotuloTotal = new JLabel("Cadastrados: 0");

    public VeiculoView(VeiculoController controller) {
        this.controller = controller;

        // Mostra a descricao amigavel do enum ("Seda") em vez do nome tecnico
        // da constante ("SEDA") dentro das listas.
        comboCategoria.setRenderer(criarRendererDescricao());
        comboCombustivel.setRenderer(criarRendererDescricao());

        setLayout(new BorderLayout());
        setBackground(TemaVisual.FUNDO);
        add(montarTitulo(), BorderLayout.NORTH);
        add(montarCorpo(), BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);
    }

    /**
     * Coloca o foco no primeiro campo. A janela principal chama isto na hora
     * de mostrar este painel, para o usuario ja poder digitar direto.
     */
    public void prepararParaUso() {
        campoChassi.requestFocusInWindow();
    }

    // Titulo da secao
    private JPanel montarTitulo() {
        JLabel titulo = new JLabel("Cadastro de Veiculo");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);

        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        painel.setBackground(TemaVisual.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(16, 20, 4, 20));
        painel.add(titulo);
        return painel;
    }

    // Formulario
    /**
     * O formulario usa GridBagLayout, que permite dizer quanto espaco cada
     * componente ocupa. E mais verboso que o GridLayout, mas e o que faz os
     * campos crescerem junto com a janela e os rotulos ficarem alinhados.
     */
    private JScrollPane montarCorpo() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(TemaVisual.BRANCO);
        formulario.setBorder(TemaVisual.bordaCartao());

        int linha = 0;
        linha = adicionarSecao(formulario, linha, "Identificacao");
        linha = adicionarLinha(formulario, linha, "Chassi", campoChassi);
        linha = adicionarLinha(formulario, linha, "Placa (deixe vazio se for 0 km)", campoPlaca);

        linha = adicionarSecao(formulario, linha, "Caracteristicas");
        linha = adicionarLinha(formulario, linha, "Marca", campoMarca);
        linha = adicionarLinha(formulario, linha, "Modelo", campoModelo);
        linha = adicionarLinha(formulario, linha, "Categoria", comboCategoria);
        linha = adicionarLinha(formulario, linha, "Combustivel", comboCombustivel);
        linha = adicionarLinha(formulario, linha, "Cor", campoCor);
        linha = adicionarLinha(formulario, linha, "Ano de fabricacao", campoAnoFabricacao);
        linha = adicionarLinha(formulario, linha, "Ano do modelo", campoAnoModelo);
        linha = adicionarLinha(formulario, linha, "Quilometragem", campoQuilometragem);

        linha = adicionarSecao(formulario, linha, "Valores");
        linha = adicionarLinha(formulario, linha, "Valor de compra", campoValorCompra);
        adicionarLinha(formulario, linha, "Valor de venda", campoValorVenda);

        // BorderLayout.NORTH, e nao CENTER, de proposito.
        //
        // No CENTER o formulario e comprimido para caber no espaco disponivel.
        // Quando nao cabe, o GridBagLayout centraliza as linhas e corta metade
        // em cima e metade embaixo, fazendo os primeiros campos (Chassi, Placa)
        // desaparecerem. No NORTH ele fica grudado no topo.
        JPanel envelope = new JPanel(new BorderLayout());
        envelope.setBackground(TemaVisual.FUNDO);
        envelope.setBorder(BorderFactory.createEmptyBorder(10, 20, 12, 20));
        envelope.add(formulario, BorderLayout.NORTH);

        // A rolagem garante que nenhum campo se perca, mesmo com a janela
        // pequena ou com campos novos adicionados depois.
        JScrollPane rolagem = new JScrollPane(envelope);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(TemaVisual.FUNDO);
        rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        return rolagem;
    }

    /**
     * Adiciona um titulo de secao que ocupa as duas colunas.
     */
    private int adicionarSecao(JPanel painel, int linha, String texto) {
        GridBagConstraints regras = new GridBagConstraints();
        regras.gridx = 0;
        regras.gridy = linha;
        regras.gridwidth = 2;
        regras.fill = GridBagConstraints.HORIZONTAL;
        regras.insets = new Insets(linha == 0 ? 0 : 16, 0, 8, 0);
        painel.add(TemaVisual.tituloSecao(texto), regras);
        return linha + 1;
    }

    /**
     * Adiciona uma linha "rotulo | campo".
     *
     * weightx = 1 no campo significa "fique com todo o espaco extra na
     * horizontal", e e isso que faz o campo esticar quando a janela cresce.
     */
    private int adicionarLinha(JPanel painel, int linha, String rotulo, Component campo) {
        GridBagConstraints regrasRotulo = new GridBagConstraints();
        regrasRotulo.gridx = 0;
        regrasRotulo.gridy = linha;
        regrasRotulo.anchor = GridBagConstraints.WEST;
        regrasRotulo.insets = new Insets(4, 0, 4, 14);
        painel.add(TemaVisual.rotuloCampo(rotulo), regrasRotulo);

        GridBagConstraints regrasCampo = new GridBagConstraints();
        regrasCampo.gridx = 1;
        regrasCampo.gridy = linha;
        regrasCampo.weightx = 1;
        regrasCampo.fill = GridBagConstraints.HORIZONTAL;
        regrasCampo.insets = new Insets(4, 0, 4, 0);
        painel.add(campo, regrasCampo);

        return linha + 1;
    }

    // Rodape com botoes e mensagens
    private JPanel montarRodape() {
        JButton botaoCadastrar = TemaVisual.botaoPrimario("Cadastrar");
        JButton botaoLimpar = TemaVisual.botaoSecundario("Limpar");

        botaoCadastrar.addActionListener(e -> cadastrar());
        botaoLimpar.addActionListener(e -> limparFormulario());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(botaoLimpar);
        botoes.add(botaoCadastrar);

        rotuloMensagem.setFont(TemaVisual.fonteNegrito(13f));
        rotuloTotal.setFont(TemaVisual.fonteNormal(12f));
        rotuloTotal.setForeground(TemaVisual.CINZA_TEXTO);

        JPanel linhaStatus = new JPanel(new BorderLayout());
        linhaStatus.setOpaque(false);
        linhaStatus.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        // CENTER, e nao WEST: no WEST o rotulo recebe apenas a largura
        // preferida dele, que para o espaco em branco inicial era 4 pixels, e
        // a mensagem ficava invisivel.
        linhaStatus.add(rotuloMensagem, BorderLayout.CENTER);
        linhaStatus.add(rotuloTotal, BorderLayout.EAST);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(TemaVisual.FUNDO);
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 20, 18, 20));
        rodape.add(botoes, BorderLayout.NORTH);
        rodape.add(linhaStatus, BorderLayout.SOUTH);
        return rodape;
    }


    // Acao do botao Cadastrar
    // Monta o veiculo com o que foi digitado e manda o controller cadastrar.
    private void cadastrar() {
        try {
            Veiculo veiculo = new Veiculo(
                    campoChassi.getText(),
                    campoMarca.getText(),
                    campoModelo.getText(),
                    (CategoriaVeiculo) comboCategoria.getSelectedItem(),
                    (Combustivel) comboCombustivel.getSelectedItem(),
                    campoCor.getText(),
                    lerInteiro(campoAnoFabricacao, "Ano de fabricacao"),
                    lerInteiro(campoAnoModelo, "Ano do modelo"),
                    lerValor(campoValorCompra, "Valor de compra"),
                    lerValor(campoValorVenda, "Valor de venda"));

            // Placa em branco significa veiculo zero km: fica nula de
            // proposito, e o controller sabe que nulo nao conta como duplicado.
            String placa = campoPlaca.getText().trim();
            if (!placa.isEmpty()) {
                veiculo.setPlaca(placa);
            }

            // Quilometragem em branco vale zero, sem obrigar a digitar. O
            // construtor do Veiculo ja inicia em zero, entao so mexe se veio
            // algum numero.
            String quilometragem = campoQuilometragem.getText().trim();
            if (!quilometragem.isEmpty()) {
                veiculo.setQuilometragem(lerInteiro(campoQuilometragem, "Quilometragem"));
            }

            controller.cadastrar(veiculo);

            exibirSucesso("Veiculo cadastrado!");
            limparFormulario();

        } catch (IllegalArgumentException erro) {
            exibirErro(erro.getMessage());
            avisarErro(erro.getMessage());
        }
    }


    // Alerta de erro
    private void avisarErro(String mensagem) {
        Color cor = TemaVisual.VERMELHO_ERRO;

        String html = "<html><div style='width:360px; font-family:Segoe UI;'>"
                + "<div style='font-size:17pt; color:rgb(" + cor.getRed() + ","
                + cor.getGreen() + "," + cor.getBlue() + ");'><b>" + mensagem + "</b></div>"
                + "<div style='font-size:12pt; margin-top:14px; color:rgb(88,88,90);'>"
                + "Corrija o campo indicado e clique em Cadastrar novamente."
                + "</div></div></html>";

        JLabel corpo = new JLabel(html);
        corpo.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JOptionPane.showMessageDialog(this, corpo, "Nao foi possivel cadastrar",
                JOptionPane.ERROR_MESSAGE);
    }

    // Leitura e conversao dos campos
        /**
     * Converte o texto em inteiro, trocando a mensagem tecnica do Java por
     * uma que faca sentido para quem esta usando o sistema.
     */
    private int lerInteiro(JTextField campo, String nomeDoCampo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nomeDoCampo + ": digite apenas numeros.");
        }
    }

    /**
     * Converte o texto em valor monetario reaproveitando o ConversorMonetario
     * do pacote util, entao aceita "45000", "45.000,00" e "R$ 45.000,00".
     */
    private BigDecimal lerValor(JTextField campo, String nomeDoCampo) {
        try {
            return ConversorMonetario.converter(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    nomeDoCampo + ": valor invalido. Exemplos: 45000 ou 45.000,00");
        }
    }

    // Mensagens do rodape e limpeza
    private void exibirSucesso(String mensagem) {
        rotuloMensagem.setForeground(TemaVisual.VERDE_SUCESSO);
        rotuloMensagem.setText(mensagem);
        rotuloTotal.setText("Cadastrados: " + controller.total());
        atualizarRodape();
    }

    private void exibirErro(String mensagem) {
        rotuloMensagem.setForeground(TemaVisual.VERMELHO_ERRO);
        rotuloMensagem.setText(mensagem);
        atualizarRodape();
    }

    /**
     * Manda o Swing recalcular o tamanho dos rotulos e redesenhar. Trocar o
     * texto de um JLabel muda o tamanho que ele precisa, mas o Swing nao
     * refaz o layout sozinho.
     */
    private void atualizarRodape() {
        rotuloMensagem.revalidate();
        rotuloMensagem.repaint();
    }

    private void limparFormulario() {
        for (JTextField campo : new JTextField[] {
                campoChassi, campoPlaca, campoMarca, campoModelo, campoCor,
                campoAnoFabricacao, campoAnoModelo, campoQuilometragem,
                campoValorCompra, campoValorVenda }) {
            campo.setText("");
        }
        comboCategoria.setSelectedIndex(0);
        comboCombustivel.setSelectedIndex(0);
        campoChassi.requestFocusInWindow();
    }

    
    // Auxiliares de aparencia
    /**
     * Campo de texto com altura confortavel e borda discreta, em vez do
     * padrao apertado do Swing.
     */
    private static JTextField criarCampo() {
        JTextField campo = new JTextField();
        campo.setFont(TemaVisual.fonteNormal(13f));
        campo.setPreferredSize(new Dimension(220, 30));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return campo;
    }

    /**
     * Faz as listas mostrarem getDescricao() em vez do nome da constante do
     * enum. Sem isto apareceria "EM_MANUTENCAO" na tela.
     */
    private static ListCellRenderer<Object> criarRendererDescricao() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean selecionado, boolean focado) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, focado);
                setFont(TemaVisual.fonteNormal(13f));
                if (valor instanceof CategoriaVeiculo categoria) {
                    setText(categoria.getDescricao());
                } else if (valor instanceof Combustivel combustivel) {
                    setText(combustivel.getDescricao());
                }
                return this;
            }
        };
    }
}
