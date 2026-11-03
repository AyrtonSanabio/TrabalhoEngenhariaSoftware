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
    private final JLabel mensagem = new JLabel(" ");

    public VendaView(VendaController controller) {
        this.controller = controller;
        setLayout(new GridLayout(0, 2, 8, 8));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        adicionar("Chassi", comPesquisa(campoChassi, "pesquisarVeiculo", this::pesquisarVeiculo));
        adicionar("CPF do cliente", comPesquisa(campoCpf, "pesquisarCliente", this::pesquisarCliente));
        adicionar("Código do vendedor",
                comPesquisa(campoCodigo, "pesquisarVendedor", this::pesquisarVendedor));
        adicionar("Valor", campoValor);
        FiltroData.aplicar(campoData);
        campoData.setToolTipText("Formato: dd/mm/aaaa");
        adicionar("Data (dd/mm/aaaa)", campoData);
        JButton registrar = new JButton("Registrar venda");
        registrar.addActionListener(e -> registrar());
        add(registrar);
        JButton limpar = new JButton("Limpar");
        limpar.addActionListener(e -> limpar());
        add(limpar);
        mensagem.setName("mensagem");
        add(mensagem);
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
        add(new JLabel(rotulo));
        add(campo);
    }

    private static JTextField campo(String nome) {
        JTextField campo = new JTextField();
        campo.setName(nome);
        return campo;
    }
}
