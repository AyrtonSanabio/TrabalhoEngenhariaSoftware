package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import br.com.f2a.concessionaria.controller.VendedorController;

/** Coleta os dados e apresenta o resultado; as validacoes ficam no controller. */
public class CadastroVendedorView extends JPanel {
    private final VendedorController controller;
    private final JTextField campoCodigo = criarCampo("codigo");
    private final JTextField campoNome = criarCampo("nome");
    private final JTextField campoCpf = criarCampo("cpf");
    private final JTextField campoTelefone = criarCampo("telefone");
    private final JTextField campoEmail = criarCampo("email");
    private final JTextField campoSalario = criarCampo("salario");
    private final JTextField campoComissao = criarCampo("comissao");
    private final JLabel mensagem = new JLabel(" ");

    public CadastroVendedorView(VendedorController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        JLabel titulo = new JLabel("Cadastro de Vendedor");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(TemaVisual.BRANCO);
        formulario.setBorder(TemaVisual.bordaCartao());
        adicionarCampo(formulario, 0, "Código *", campoCodigo);
        adicionarCampo(formulario, 1, "Nome *", campoNome);
        adicionarCampo(formulario, 2, "CPF *", campoCpf);
        adicionarCampo(formulario, 3, "Telefone (opcional)", campoTelefone);
        adicionarCampo(formulario, 4, "E-mail (opcional)", campoEmail);
        adicionarCampo(formulario, 5, "Salário fixo (opcional)", campoSalario);
        adicionarCampo(formulario, 6, "Comissão % (opcional)", campoComissao);
        campoCodigo.setToolTipText("Código único do vendedor, por exemplo V01");
        campoCpf.setToolTipText("CPF com ou sem pontos e traco");
        campoSalario.setToolTipText("Em branco vale zero. Aceita 2400 ou 2.400,00");
        campoComissao.setToolTipText("Em branco vale zero. Aceita 2,5 para 2,5%");

        JPanel envelope = new JPanel(new BorderLayout());
        envelope.setOpaque(false);
        envelope.add(formulario, BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(envelope);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(TemaVisual.FUNDO);
        add(rolagem, BorderLayout.CENTER);

        JButton cadastrar = TemaVisual.botaoPrimario("Cadastrar");
        cadastrar.addActionListener(e -> cadastrar());
        JButton limpar = TemaVisual.botaoSecundario("Limpar");
        limpar.addActionListener(e -> {
            limparCampos();
            mensagem.setText(" ");
        });
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(limpar);
        botoes.add(cadastrar);

        mensagem.setName("mensagem");
        mensagem.setFont(TemaVisual.fonteNegrito(13f));
        JPanel rodape = new JPanel(new BorderLayout(0, 10));
        rodape.setOpaque(false);
        rodape.add(botoes, BorderLayout.NORTH);
        rodape.add(mensagem, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);
    }

    public void prepararParaUso() {
        campoCodigo.requestFocusInWindow();
    }

    private void cadastrar() {
        try {
            var resultado = controller.cadastrarVendedor(campoCodigo.getText(), campoNome.getText(),
                    campoCpf.getText(), campoTelefone.getText(), campoEmail.getText(),
                    campoSalario.getText(), campoComissao.getText());
            limparCampos();
            TemaVisual.mostrarResultado(mensagem, resultado,
                    "Vendedor cadastrado com sucesso!", "Vendedor cadastrado");
        } catch (IllegalArgumentException erro) {
            // Preserva os campos para o usuario corrigir os dados.
            mensagem.setForeground(TemaVisual.VERMELHO_ERRO);
            mensagem.setText(erro.getMessage());
        }
    }

    private void limparCampos() {
        for (JTextField campo : new JTextField[] {campoCodigo, campoNome, campoCpf,
                campoTelefone, campoEmail, campoSalario, campoComissao}) {
            campo.setText("");
        }
        campoCodigo.requestFocusInWindow();
    }

    private static JTextField criarCampo(String nome) {
        JTextField campo = TemaVisual.comFontePadrao(new JTextField(20));
        campo.setName(nome);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return campo;
    }

    private static void adicionarCampo(JPanel painel, int linha, String texto, JTextField campo) {
        GridBagConstraints regras = new GridBagConstraints();
        regras.gridy = linha;
        regras.gridx = 0;
        regras.anchor = GridBagConstraints.WEST;
        regras.insets = new Insets(6, 0, 6, 14);
        JLabel rotulo = TemaVisual.rotuloCampo(texto);
        rotulo.setLabelFor(campo);
        painel.add(rotulo, regras);
        regras.gridx = 1;
        regras.weightx = 1;
        regras.fill = GridBagConstraints.HORIZONTAL;
        regras.insets = new Insets(6, 0, 6, 0);
        painel.add(campo, regras);
    }
}
