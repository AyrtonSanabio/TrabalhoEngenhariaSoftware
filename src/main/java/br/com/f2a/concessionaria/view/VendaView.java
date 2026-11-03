package br.com.f2a.concessionaria.view;

import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.util.ConversorData;
import br.com.f2a.concessionaria.util.ConversorMonetario;

public class VendaView extends JPanel {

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
        adicionar("Chassi", campoChassi);
        adicionar("CPF do cliente", campoCpf);
        adicionar("Código do vendedor", campoCodigo);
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

    private void adicionar(String rotulo, JTextField campo) {
        add(new JLabel(rotulo));
        add(campo);
    }

    private static JTextField campo(String nome) {
        JTextField campo = new JTextField();
        campo.setName(nome);
        return campo;
    }
}