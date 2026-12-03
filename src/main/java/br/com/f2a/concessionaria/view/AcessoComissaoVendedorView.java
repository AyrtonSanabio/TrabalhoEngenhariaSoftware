package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
        setLayout(new BorderLayout(0, 20));
        setBackground(TemaVisual.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        JLabel titulo = new JLabel("Minha comissão");
        titulo.setFont(TemaVisual.fonteTitulo(22));
        titulo.setForeground(TemaVisual.AZUL_MARCA);
        add(titulo, BorderLayout.NORTH);
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        formulario.setBackground(TemaVisual.BRANCO);
        senha.setName("senhaComissao");
        senha.getAccessibleContext().setAccessibleName("Senha do vendedor");
        adicionar(formulario, "Código", codigo);
        adicionar(formulario, "Senha", senha);
        adicionar(formulario, "De", inicio);
        adicionar(formulario, "Até", fim);
        FiltroData.aplicar(inicio);
        FiltroData.aplicar(fim);
        inicio.setToolTipText("Opcional. dd/mm/aaaa");
        fim.setToolTipText("Opcional. dd/mm/aaaa");
        JButton consultar = TemaVisual.botaoPrimario("Consultar minha comissão");
        consultar.setName("consultarComissaoVendedor");
        consultar.addActionListener(e -> consultar());
        formulario.add(consultar);
        JButton limpar = TemaVisual.botaoSecundario("Limpar");
        limpar.addActionListener(e -> limpar());
        formulario.add(limpar);
        JPanel centro = new JPanel(new BorderLayout(0, 20));
        centro.setOpaque(false);
        centro.add(formulario, BorderLayout.NORTH);
        resultado.setName("resultadoComissaoVendedor");
        resultado.setFont(TemaVisual.fonteNegrito(18));
        centro.add(resultado, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
        mensagem.setName("mensagemComissaoVendedor");
        add(mensagem, BorderLayout.SOUTH);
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

    private static void adicionar(JPanel formulario, String titulo, JTextField campo) {
        JLabel rotulo = TemaVisual.rotuloCampo(titulo);
        rotulo.setLabelFor(campo);
        formulario.add(rotulo);
        formulario.add(campo);
    }
}
