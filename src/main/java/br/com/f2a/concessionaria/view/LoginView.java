package br.com.f2a.concessionaria.view;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import br.com.f2a.concessionaria.controller.AcessoController;
import br.com.f2a.concessionaria.model.Perfil;

/**
 * Primeira tela do sistema: so usuario e senha. A pagina que abre depois
 * depende da credencial: admin abre a administracao, vendedor abre o painel.
 */
public final class LoginView extends JFrame {

    private final AcessoController acessos;
    private final Consumer<Perfil> aoEntrar;
    private final JTextField usuario = TemaVisual.comFontePadrao(new JTextField(18));
    private final JPasswordField senha = new JPasswordField(18);
    private final JLabel mensagem = new JLabel(" ");

    public LoginView(AcessoController acessos, Consumer<Perfil> aoEntrar) {
        super("F2A Tecnologia - Entrar");
        this.acessos = Objects.requireNonNull(acessos);
        this.aoEntrar = Objects.requireNonNull(aoEntrar);

        configurarCampos();
        JButton entrar = criarBotaoEntrar();
        JPanel cartao = montarCartao(entrar);
        configurarJanela(cartao, entrar);
    }

    private void configurarCampos() {
        usuario.setName("usuarioLogin");
        senha.setName("senhaLogin");
        senha.setFont(usuario.getFont());
        senha.getAccessibleContext().setAccessibleName("Senha");
        mensagem.setName("mensagemLogin");
        mensagem.setFont(TemaVisual.fonteNormal(12));
        mensagem.setForeground(TemaVisual.VERMELHO_ERRO);
    }

    private JButton criarBotaoEntrar() {
        JButton entrar = TemaVisual.botaoPrimario("Entrar");
        entrar.setName("entrarLogin");
        entrar.addActionListener(e -> entrar());
        usuario.addActionListener(e -> senha.requestFocusInWindow());
        senha.addActionListener(e -> entrar());
        return entrar;
    }

    private JPanel montarCartao(JButton entrar) {
        JLabel titulo = new JLabel("Entrar");
        titulo.setFont(TemaVisual.fonteTitulo(20));
        titulo.setForeground(TemaVisual.AZUL_MARCA);

        JPanel cartao = new JPanel(new GridBagLayout());
        cartao.setBackground(TemaVisual.BRANCO);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaVisual.CINZA_BORDA),
                BorderFactory.createEmptyBorder(24, 32, 20, 32)));
        int linha = 0;
        adicionar(cartao, titulo, linha++, 18);
        adicionar(cartao, rotulo("Usuário", usuario), linha++, 4);
        adicionar(cartao, usuario, linha++, 12);
        adicionar(cartao, rotulo("Senha", senha), linha++, 4);
        adicionar(cartao, senha, linha++, 18);
        adicionar(cartao, entrar, linha++, 8);
        adicionar(cartao, mensagem, linha, 0);
        return cartao;
    }

    private void configurarJanela(JPanel cartao, JButton entrar) {
        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(TemaVisual.FUNDO);
        fundo.add(cartao);
        setContentPane(fundo);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 400);
        setMinimumSize(new Dimension(400, 380));
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(entrar);
    }

    private void entrar() {
        char[] segredo = senha.getPassword();
        try {
            Perfil perfil = acessos.entrar(usuario.getText(), segredo);
            senha.setText("");
            usuario.setText("");
            mensagem.setText(" ");
            dispose();
            aoEntrar.accept(perfil);
        } catch (RuntimeException erro) {
            senha.setText("");
            mensagem.setText(erro.getMessage());
            senha.requestFocusInWindow();
        } finally {
            Arrays.fill(segredo, '\0');
        }
    }

    private static JLabel rotulo(String texto, JComponent campo) {
        JLabel rotulo = TemaVisual.rotuloCampo(texto);
        rotulo.setLabelFor(campo);
        return rotulo;
    }

    private static void adicionar(JPanel painel, JComponent componente, int linha, int espacoAbaixo) {
        GridBagConstraints regra = new GridBagConstraints();
        regra.gridx = 0;
        regra.gridy = linha;
        regra.fill = GridBagConstraints.HORIZONTAL;
        regra.weightx = 1;
        regra.insets = new Insets(0, 0, espacoAbaixo, 0);
        if (componente instanceof JTextField campo) {
            campo.setPreferredSize(new Dimension(260, 32));
        }
        if (componente instanceof JButton botao) {
            botao.setPreferredSize(new Dimension(260, 36));
        }
        painel.add(componente, regra);
    }
}
