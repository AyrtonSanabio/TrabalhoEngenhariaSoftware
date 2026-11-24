package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class CadastroVendedorViewTest {

    @Test
    void deveCadastrarPelaTelaELimparOsCampos() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VendedorController controller = new VendedorController(new VendedorRepository());
            CadastroVendedorView view = new CadastroVendedorView(controller);
            campo(view, "codigo").setText("V001");
            campo(view, "nome").setText("Carlos Souza");
            campo(view, "cpf").setText("987.654.321-00");
            campo(view, "salario").setText("1.500,00");
            campo(view, "comissao").setText("2");

            botao(view, "Cadastrar").doClick();

            assertEquals("Vendedor cadastrado com sucesso!", mensagem(view).getText());
            assertEquals(TemaVisual.VERDE_SUCESSO, mensagem(view).getForeground());
            assertEquals("", campo(view, "codigo").getText());
            Vendedor vendedor = controller.buscarVendedorPorCodigo("V001");
            assertEquals("98765432100", vendedor.getCpf());
            assertEquals(0, new BigDecimal("1500").compareTo(vendedor.getSalarioFixo()));
        });
    }

    @Test
    void deveMostrarErroEPreservarOsCampos() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VendedorController controller = new VendedorController(new VendedorRepository());
            controller.cadastrarVendedor("V001", "Carlos", "98765432100", null, null, null, null);
            CadastroVendedorView view = new CadastroVendedorView(controller);

            botao(view, "Cadastrar").doClick();
            assertEquals("Informe o código.", mensagem(view).getText());

            campo(view, "codigo").setText("v001");
            campo(view, "nome").setText("Maria");
            campo(view, "cpf").setText("11122233344");
            botao(view, "Cadastrar").doClick();

            assertEquals("Código já cadastrado.", mensagem(view).getText());
            assertEquals(TemaVisual.VERMELHO_ERRO, mensagem(view).getForeground());
            assertEquals("Maria", campo(view, "nome").getText());
            assertEquals(1, controller.total());

            botao(view, "Limpar").doClick();
            assertEquals("", campo(view, "nome").getText());
            assertEquals(" ", mensagem(view).getText());
        });
    }

    @Test
    void deveAvisarQuandoVendedorFicaSoNaMemoria() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VendedorRepository repository = new VendedorRepository();
            repository.aoSalvar(() -> ResultadoGravacao.falha("Acesso negado"));
            VendedorController controller = new VendedorController(repository);
            CadastroVendedorView view = new CadastroVendedorView(controller);
            campo(view, "codigo").setText("V001");
            campo(view, "nome").setText("Carlos");
            campo(view, "cpf").setText("98765432100");

            botao(view, "Cadastrar").doClick();

            String texto = mensagem(view).getText();
            assertTrue(texto.contains("Vendedor cadastrado apenas na memória"), texto);
            assertEquals(TemaVisual.VERMELHO_ERRO, mensagem(view).getForeground());
            assertEquals(1, controller.total());
        });
    }

    private static JTextField campo(Container raiz, String nome) {
        return componentes(raiz).stream().filter(c -> nome.equals(c.getName()))
                .map(JTextField.class::cast).findFirst().orElseThrow();
    }

    private static JLabel mensagem(Container raiz) {
        return componentes(raiz).stream().filter(c -> "mensagem".equals(c.getName()))
                .map(JLabel.class::cast).findFirst().orElseThrow();
    }

    private static JButton botao(Container raiz, String texto) {
        return componentes(raiz).stream().filter(JButton.class::isInstance)
                .map(JButton.class::cast).filter(b -> texto.equals(b.getText()))
                .findFirst().orElseThrow();
    }

    private static List<Component> componentes(Container raiz) {
        List<Component> resultado = new ArrayList<>();
        for (Component componente : raiz.getComponents()) {
            resultado.add(componente);
            if (componente instanceof Container filho) {
                resultado.addAll(componentes(filho));
            }
        }
        return resultado;
    }
}
