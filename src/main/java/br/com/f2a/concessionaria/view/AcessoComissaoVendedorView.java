package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import br.com.f2a.concessionaria.controller.ConsultaComissaoVendedor;
import br.com.f2a.concessionaria.model.ResumoComissao;
import br.com.f2a.concessionaria.util.ConversorData;
import br.com.f2a.concessionaria.util.NormalizadorTexto;

/** Cada consulta exige credenciais novamente; nao mantem sessao ou resumo em memoria. */
final class AcessoComissaoVendedorView extends JPanel {
    private final ConsultaComissaoVendedor consulta;
    private final JTextField codigo = campo("codigoComissao", 12);
    private final JPasswordField senha = new JPasswordField(14);
    private final JTextField inicio = campo("inicioComissao", 10);
    private final JTextField fim = campo("fimComissao", 10);
    private final JLabel mensagem = new JLabel("Informe seu código e senha para consultar a comissão.");
    private final JLabel resultado = new JLabel(" ");

    AcessoComissaoVendedorView(ConsultaComissaoVendedor consulta) {
        this.consulta = Objects.requireNonNull(consulta);
        // Mesmo esqueleto das telas do administrador: titulo, instrucao e um
        // cartao branco com um campo por linha.
        setLayout(new BorderLayout(0, 22));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 8));
        cabecalho.setOpaque(false);
        JLabel titulo = new JLabel("Minha comissão");
        titulo.setFont(TemaVisual.fonteTitulo(24));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        cabecalho.add(titulo);
        JLabel instrucao = new JLabel("Informe seu código e sua senha. A senha é pedida a cada consulta.");
        instrucao.setFont(TemaVisual.fonteNormal(13));
        instrucao.setForeground(TemaVisual.CINZA_TEXTO);
        cabecalho.add(instrucao);
        add(cabecalho, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(TemaVisual.BRANCO);
        formulario.setBorder(TemaVisual.bordaCartao());
        senha.setName("senhaComissao");
        senha.getAccessibleContext().setAccessibleName("Senha do vendedor");
        FiltroData.aplicar(inicio);
        FiltroData.aplicar(fim);
        inicio.setToolTipText("Opcional. dd/mm/aaaa");
        fim.setToolTipText("Opcional. dd/mm/aaaa");
        int linha = 0;
        linha = adicionar(formulario, "Código do vendedor", codigo, linha);
        linha = adicionar(formulario, "Senha", senha, linha);
        linha = adicionar(formulario, "De (opcional)", inicio, linha);
        adicionar(formulario, "Até (opcional)", fim, linha);

        resultado.setName("resultadoComissaoVendedor");
        resultado.setFont(TemaVisual.fonteTitulo(26));
        resultado.setForeground(TemaVisual.AZUL_MARCA);
        resultado.setBorder(BorderFactory.createEmptyBorder(18, 2, 0, 0));

        JPanel envelope = new JPanel(new BorderLayout());
        envelope.setOpaque(false);
        envelope.add(formulario, BorderLayout.NORTH);
        envelope.add(resultado, BorderLayout.CENTER);
        add(envelope, BorderLayout.CENTER);

        JButton consultar = TemaVisual.botaoPrimario("Consultar comissão");
        consultar.setName("consultarComissaoVendedor");
        consultar.addActionListener(e -> consultar());
        JButton limpar = TemaVisual.botaoSecundario("Limpar");
        limpar.addActionListener(e -> limpar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(limpar);
        botoes.add(consultar);
        mensagem.setName("mensagemComissaoVendedor");
        mensagem.setFont(TemaVisual.fonteNormal(13));
        JPanel rodape = new JPanel(new BorderLayout(0, 12));
        rodape.setOpaque(false);
        rodape.add(botoes, BorderLayout.NORTH);
        rodape.add(mensagem, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);
        DocumentListener apagarResultado = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { ocultarResultado(); }
            public void removeUpdate(DocumentEvent e) { ocultarResultado(); }
            public void changedUpdate(DocumentEvent e) { ocultarResultado(); }
        };
        for (JTextField campo : new JTextField[]{codigo, senha, inicio, fim}) {
            campo.getDocument().addDocumentListener(apagarResultado);
            campo.addActionListener(e -> consultar());
        }
    }

    private void consultar() {
        ocultarResultado();
        char[] segredo = senha.getPassword();
        try {
            if (codigo.getText().isBlank() || segredo.length == 0) {
                throw new IllegalArgumentException("Informe o código e a senha.");
            }
            LocalDate dataInicial = ConversorData.converter(inicio.getText(), "Data inicial");
            LocalDate dataFinal = ConversorData.converter(fim.getText(), "Data final");
            ResumoComissao resumo = consulta.consultar(codigo.getText().trim(), segredo,
                    dataInicial, dataFinal);
            if (resumo == null || !NormalizadorTexto.saoIguais(
                    codigo.getText().trim(), resumo.getVendedor().getCodigo())) {
                throw new IllegalStateException("Não foi possível consultar sua comissão.");
            }
            // Limpar antes de mostrar: a alteracao da senha tambem oculta o resultado anterior.
            senha.setText("");
            String moeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"))
                    .format(resumo.getTotalComissao());
            resultado.setText("Comissão: " + moeda);
            mensagem.setForeground(TemaVisual.CINZA_TEXTO);
            mensagem.setText("Consulta concluída para " + resumo.getVendedor().getNome() + ".");
        } catch (RuntimeException erro) {
            senha.setText("");
            mensagem.setForeground(TemaVisual.VERMELHO_ERRO);
            mensagem.setText(erro.getMessage());
        } finally {
            Arrays.fill(segredo, '\0');
        }
    }

    private void ocultarResultado() {
        resultado.setText(" ");
        mensagem.setForeground(TemaVisual.CINZA_TEXTO);
        mensagem.setText("Informe seu código e senha para consultar a comissão.");
    }

    void limpar() {
        codigo.setText("");
        senha.setText("");
        inicio.setText("");
        fim.setText("");
        ocultarResultado();
    }

    private static JTextField campo(String nome, int colunas) {
        JTextField campo = TemaVisual.comFontePadrao(new JTextField(colunas));
        campo.setName(nome);
        return campo;
    }

    /** Uma linha do cartao: rotulo a esquerda, campo ocupando o resto. Devolve a proxima linha. */
    private static int adicionar(JPanel formulario, String titulo, JTextField campo, int linha) {
        JLabel rotulo = TemaVisual.rotuloCampo(titulo);
        rotulo.setLabelFor(campo);
        GridBagConstraints regra = new GridBagConstraints();
        regra.gridy = linha;
        regra.insets = new Insets(0, 0, 14, 18);
        regra.anchor = GridBagConstraints.WEST;
        regra.gridx = 0;
        formulario.add(rotulo, regra);
        regra.gridx = 1;
        regra.weightx = 1;
        regra.fill = GridBagConstraints.HORIZONTAL;
        regra.insets = new Insets(0, 0, 14, 0);
        formulario.add(campo, regra);
        return linha + 1;
    }
}
