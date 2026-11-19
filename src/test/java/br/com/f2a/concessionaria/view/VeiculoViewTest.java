package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.model.Veiculo;

class VeiculoViewTest {

    @Test
    void deveCadastrarPelaTelaComCamposOpcionaisVazios() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VeiculoController controller = new VeiculoController();
            VeiculoView view = new VeiculoView(controller);

            campo(view, "campoChassi").setText("ABC123");
            campo(view, "campoMarca").setText("Toyota");
            campo(view, "campoModelo").setText("Corolla");
            campo(view, "campoCor").setText("Prata");
            campo(view, "campoAnoFabricacao").setText("2025");
            campo(view, "campoAnoModelo").setText("2026");
            campo(view, "campoValorCompra").setText("100000");
            campo(view, "campoValorVenda").setText("R$ 120.000,00");

            botao(view, "Cadastrar").doClick();

            Veiculo veiculo = controller.buscarPorChassi("ABC123");
            assertNull(veiculo.getPlaca());
            assertEquals(0, veiculo.getQuilometragem());
            assertEquals("Veiculo cadastrado!", rotulo(view, "rotuloMensagem").getText());
            assertEquals("Cadastrados: 1", rotulo(view, "rotuloTotal").getText());
            assertEquals("", campo(view, "campoChassi").getText());
        });
    }

    private static JTextField campo(VeiculoView view, String nome) {
        return (JTextField) valorDoCampo(view, nome);
    }

    private static JLabel rotulo(VeiculoView view, String nome) {
        return (JLabel) valorDoCampo(view, nome);
    }

    private static Object valorDoCampo(VeiculoView view, String nome) {
        try {
            Field campo = VeiculoView.class.getDeclaredField(nome);
            campo.setAccessible(true);
            return campo.get(view);
        } catch (ReflectiveOperationException erro) {
            throw new AssertionError("Campo da tela nao encontrado: " + nome, erro);
        }
    }

    private static JButton botao(Container raiz, String texto) {
        return componentes(raiz).stream()
                .filter(JButton.class::isInstance)
                .map(JButton.class::cast)
                .filter(b -> texto.equals(b.getText()))
                .findFirst()
                .orElseThrow();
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
