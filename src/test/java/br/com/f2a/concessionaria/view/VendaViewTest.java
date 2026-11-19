package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class VendaViewTest {

    @Test
    void deveRegistrarVendaValidaPelaTelaELimparCampos() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Contexto contexto = contexto();
            VendaView view = new VendaView(contexto.vendaController());

            preencher(view, "01/11/2026");
            botao(view, "Registrar venda").doClick();

            assertEquals(1, contexto.vendaController().listarVendas().size());
            assertEquals(StatusVeiculo.VENDIDO,
                    contexto.veiculoController().buscarPorChassi("ABC123").getStatus());
            assertEquals("Venda registrada com sucesso!", mensagem(view).getText());
            assertEquals("", campo(view, "chassi").getText());
        });
    }

    @Test
    void deveManterCamposEEstoqueQuandoDataEInvalida() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Contexto contexto = contexto();
            VendaView view = new VendaView(contexto.vendaController());

            preencher(view, "31/02/2026");
            botao(view, "Registrar venda").doClick();

            assertEquals(0, contexto.vendaController().listarVendas().size());
            assertEquals(StatusVeiculo.DISPONIVEL,
                    contexto.veiculoController().buscarPorChassi("ABC123").getStatus());
            assertEquals("ABC123", campo(view, "chassi").getText());
            assertEquals("Data: data inválida. Use o formato dd/mm/aaaa.",
                    mensagem(view).getText());
        });
    }

    private static Contexto contexto() {
        VeiculoController veiculoController = new VeiculoController();
        ClienteController clienteController = new ClienteController(new ClienteRepository());
        VendedorController vendedorController = new VendedorController(new VendedorRepository());
        VendaController vendaController = new VendaController(veiculoController,
                clienteController, vendedorController, new VendaRepositorio());

        veiculoController.cadastrar(new Veiculo("ABC123", "Toyota", "Corolla",
                CategoriaVeiculo.SEDA, Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00")));
        clienteController.cadastrarCliente("Ana Silva", "12345678900", null, null);
        vendedorController.cadastrarVendedor("V001", "Carlos Souza", "98765432100",
                null, null, null, null);
        return new Contexto(veiculoController, vendaController);
    }

    private static void preencher(VendaView view, String data) {
        campo(view, "chassi").setText("ABC123");
        campo(view, "cpf").setText("12345678900");
        campo(view, "codigo").setText("V001");
        campo(view, "valor").setText("R$ 120.000,00");
        campo(view, "data").setText(data);
    }

    private static JTextField campo(Container raiz, String nome) {
        return componentes(raiz).stream()
                .filter(c -> nome.equals(c.getName()))
                .map(JTextField.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private static JLabel mensagem(Container raiz) {
        return componentes(raiz).stream()
                .filter(c -> "mensagem".equals(c.getName()))
                .map(JLabel.class::cast)
                .findFirst()
                .orElseThrow();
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

    private record Contexto(VeiculoController veiculoController,
            VendaController vendaController) { }
}
