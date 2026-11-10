package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.util.ConversorData;
import br.com.f2a.concessionaria.util.ConversorMonetario;

public class VendaView extends JPanel {

    private static final Locale BRASIL = Locale.of("pt", "BR");

    private final VendaController controller;
    private final JTextField campoChassi = campo("chassi");
    private final JTextField campoCpf = campo("cpf");
    private final JTextField campoCodigo = campo("codigo");
    private final JTextField campoValor = campo("valor");
    private final JTextField campoData = campo("data");
    private final JPanel formulario = new JPanel(new java.awt.GridBagLayout());
    private int linhaFormulario;
    private final JLabel mensagem = new JLabel(" ");

    public VendaView(VendaController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 22));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 8));
        cabecalho.setOpaque(false);
        JLabel titulo = new JLabel("Registrar venda");
        titulo.setFont(TemaVisual.fonteTitulo(24));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        cabecalho.add(titulo);
        JLabel instrucao = new JLabel("Selecione o veículo, o cliente e o vendedor para concluir a negociação.");
        instrucao.setFont(TemaVisual.fonteNormal(13));
        instrucao.setForeground(TemaVisual.CINZA_TEXTO);
        cabecalho.add(instrucao);
        add(cabecalho, BorderLayout.NORTH);
        formulario.setBackground(TemaVisual.BRANCO);
        formulario.setBorder(TemaVisual.bordaCartao());
        JPanel envelope = new JPanel(new BorderLayout());
        envelope.setOpaque(false);
        envelope.add(formulario, BorderLayout.NORTH);
        javax.swing.JScrollPane rolagem = new javax.swing.JScrollPane(envelope);
        rolagem.setBorder(null);
        add(rolagem, BorderLayout.CENTER);
        adicionar("Chassi", comPesquisa(campoChassi, "pesquisarVeiculo", this::pesquisarVeiculo));
        adicionar("CPF do cliente", comPesquisa(campoCpf, "pesquisarCliente", this::pesquisarCliente));
        adicionar("Código do vendedor",
                comPesquisa(campoCodigo, "pesquisarVendedor", this::pesquisarVendedor));
        adicionar("Valor", campoValor);
        FiltroData.aplicar(campoData);
        campoData.setToolTipText("Formato: dd/mm/aaaa");
        adicionar("Data (dd/mm/aaaa)", campoData);
        JButton registrar = TemaVisual.botaoPrimario("Registrar venda");
        registrar.addActionListener(e -> registrar());
        JPanel botoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        JButton limpar = TemaVisual.botaoSecundario("Limpar");
        limpar.addActionListener(e -> limpar());
        botoes.add(limpar);
        botoes.add(registrar);
        mensagem.setName("mensagem");
        JPanel rodape = new JPanel(new BorderLayout(0, 12));
        rodape.setOpaque(false);
        rodape.add(botoes, BorderLayout.NORTH);
        rodape.add(mensagem, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);
    }

    public void prepararParaUso() {
        campoChassi.requestFocusInWindow();
    }

    private void registrar() {
        try {
            BigDecimal valor = ConversorMonetario.converter(campoValor.getText());
            LocalDate data = ConversorData.converter(campoData.getText(), "Data");
            controller.registrarVenda(campoChassi.getText(), campoCpf.getText(),
                    campoCodigo.getText(), valor, data);
            // Venda concluida: limpa o formulario para a proxima. A mensagem
            // vem depois porque limpar() tambem apaga o texto dela.
            limpar();
            campoChassi.requestFocusInWindow();
            mensagem.setForeground(TemaVisual.VERDE_SUCESSO);
            mensagem.setText("Venda registrada com sucesso!");
        } catch (RuntimeException erro) {
            mensagem.setForeground(TemaVisual.VERMELHO_ERRO);
            mensagem.setText(erro.getMessage());
        }
    }

    private void limpar() {
        campoChassi.setText("");
        campoCpf.setText("");
        campoCodigo.setText("");
        campoValor.setText("");
        campoData.setText("");
        mensagem.setText(" ");
    }

    // -----------------------------------------------------------------
    // Pesquisas: abrem a lista, e o item escolhido preenche o campo
    // -----------------------------------------------------------------

    private void pesquisarVeiculo() {
        NumberFormat moeda = NumberFormat.getCurrencyInstance(BRASIL);
        Veiculo veiculo = DialogoPesquisa.escolher(this, "Pesquisar veículo disponível",
                new String[] {"Chassi", "Placa", "Marca", "Modelo", "Ano", "Cor", "Valor"},
                controller.listarVeiculosParaVenda(),
                v -> new Object[] {v.getChassi(), v.getPlaca() == null ? "Sem placa" : v.getPlaca(),
                        v.getMarca(), v.getModelo(), v.getAnoFabricacao() + "/" + v.getAnoModelo(),
                        v.getCor(), moeda.format(v.getValorVenda())});
        if (veiculo == null) {
            return;
        }

        campoChassi.setText(veiculo.getChassi());
        // Sugere o preco de tabela, mas sem apagar um valor ja negociado.
        if (campoValor.getText().isBlank()) {
            campoValor.setText(valorSemSimbolo(veiculo.getValorVenda()));
        }
        informar("Veículo: " + veiculo.getMarca() + " " + veiculo.getModelo());
    }

    private void pesquisarCliente() {
        Cliente cliente = DialogoPesquisa.escolher(this, "Pesquisar cliente",
                new String[] {"Nome", "CPF", "Telefone", "E-mail"},
                controller.listarClientesParaVenda(),
                c -> new Object[] {c.getNome(), c.getCpf(), textoOpcional(c.getTelefone()),
                        textoOpcional(c.getEmail())});
        if (cliente == null) {
            return;
        }

        campoCpf.setText(cliente.getCpf());
        informar("Cliente: " + cliente.getNome());
    }

    private void pesquisarVendedor() {
        Vendedor vendedor = DialogoPesquisa.escolher(this, "Pesquisar vendedor ativo",
                new String[] {"Código", "Nome", "CPF", "Telefone"},
                controller.listarVendedoresParaVenda(),
                v -> new Object[] {v.getCodigo(), v.getNome(), v.getCpf(),
                        textoOpcional(v.getTelefone())});
        if (vendedor == null) {
            return;
        }

        campoCodigo.setText(vendedor.getCodigo());
        informar("Vendedor: " + vendedor.getNome());
    }

    /** Mostra em cinza o que acabou de ser escolhido. */
    private void informar(String texto) {
        mensagem.setForeground(TemaVisual.CINZA_TEXTO);
        mensagem.setText(texto);
    }

    /** 134900.00 vira "134.900,00", formato que o ConversorMonetario aceita. */
    private static String valorSemSimbolo(BigDecimal valor) {
        NumberFormat numero = NumberFormat.getNumberInstance(BRASIL);
        numero.setMinimumFractionDigits(2);
        numero.setMaximumFractionDigits(2);
        return numero.format(valor);
    }

    private static String textoOpcional(String texto) {
        return texto == null ? "" : texto;
    }

    /** Campo de texto com o botao Pesquisar do lado direito. */
    private static JPanel comPesquisa(JTextField campo, String nomeBotao, Runnable acao) {
        JButton pesquisar = TemaVisual.botaoSecundario("Pesquisar");
        pesquisar.setName(nomeBotao);
        pesquisar.setPreferredSize(new java.awt.Dimension(100, 0));
        pesquisar.addActionListener(e -> acao.run());

        JPanel painel = new JPanel(new BorderLayout(6, 0));
        painel.setOpaque(false);
        painel.add(campo, BorderLayout.CENTER);
        painel.add(pesquisar, BorderLayout.EAST);
        return painel;
    }

    private void adicionar(String rotulo, java.awt.Component campo) {
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.gridy = linhaFormulario++;
        c.gridx = 0;
        c.anchor = java.awt.GridBagConstraints.WEST;
        c.insets = new java.awt.Insets(10, 0, 10, 24);
        formulario.add(TemaVisual.rotuloCampo(rotulo), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        c.insets = new java.awt.Insets(10, 0, 10, 0);
        formulario.add(campo, c);
    }

    private static JTextField campo(String nome) {
        JTextField campo = new JTextField();
        campo.setName(nome);
        return campo;
    }
}
