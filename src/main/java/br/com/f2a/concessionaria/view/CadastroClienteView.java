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

import br.com.f2a.concessionaria.controller.ClienteController;

/** Coleta os dados e apresenta o resultado; as validacoes ficam no controller. */
public class CadastroClienteView extends JPanel {
    private final ClienteController controller;
    private final JTextField campoNome = criarCampo("nome");
    private final JTextField campoCpf = criarCampo("cpf");
    private final JTextField campoTelefone = criarCampo("telefone");
    private final JTextField campoEmail = criarCampo("email");
    private final JLabel mensagem = new JLabel(" ");

    public CadastroClienteView(ClienteController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        JLabel titulo = new JLabel("Cadastro de Cliente");
        titulo.setFont(TemaVisual.fonteTitulo(18f));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(TemaVisual.BRANCO);
        formulario.setBorder(TemaVisual.bordaCartao());
        adicionarCampo(formulario, 0, "Nome *", campoNome);
        adicionarCampo(formulario, 1, "CPF *", campoCpf);
        adicionarCampo(formulario, 2, "Telefone (opcional)", campoTelefone);
        adicionarCampo(formulario, 3, "E-mail (opcional)", campoEmail);
        campoCpf.setToolTipText("CPF com ou sem pontos e traco");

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
        campoNome.requestFocusInWindow();
    }

    private void cadastrar() {
        try {
            var resultado = controller.cadastrarCliente(campoNome.getText(), campoCpf.getText(),
                    campoTelefone.getText(), campoEmail.getText());
            limparCampos();
            TemaVisual.mostrarResultado(mensagem, resultado,
                    "Cliente cadastrado com sucesso!", "Cliente cadastrado");
        } catch (IllegalArgumentException erro) {
            // Preserva os campos para o usuario corrigir os dados.
            mensagem.setForeground(TemaVisual.VERMELHO_ERRO);
            mensagem.setText(erro.getMessage());
        }
    }

    private void limparCampos() {
        for (JTextField campo : new JTextField[] {campoNome, campoCpf, campoTelefone, campoEmail}) {
            campo.setText("");
        }
        campoNome.requestFocusInWindow();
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
