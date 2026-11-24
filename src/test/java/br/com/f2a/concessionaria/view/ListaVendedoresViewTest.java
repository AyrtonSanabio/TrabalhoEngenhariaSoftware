package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class ListaVendedoresViewTest {

    @Test
    void deveListarTodosComSituacaoEValoresFormatados() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VendedorController controller = controllerComDoisVendedores();
            ListaVendedoresView view = new ListaVendedoresView(controller);
            JTable tabela = tabela(view);

            assertEquals(2, tabela.getRowCount());
            assertTrue(temRotulo(view, "2 vendedores"));
            assertEquals("V001", tabela.getValueAt(0, 0));
            assertEquals("Nao informado", tabela.getValueAt(0, 3));
            assertEquals("2%", tabela.getValueAt(0, 6));
            assertEquals("Inativo", tabela.getValueAt(0, 7));
            assertEquals("Ativo", tabela.getValueAt(1, 7));
        });
    }

    @Test
    void deveBuscarPorCodigoEVoltarParaTodos() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVendedoresView view = new ListaVendedoresView(controllerComDoisVendedores());
            JTable tabela = tabela(view);
            JTextField busca = campoBusca(view);

            busca.setText(" v002 ");
            botao(view, "Buscar por código").doClick();
            assertEquals(1, tabela.getRowCount());
            assertEquals("Beatriz Lima", tabela.getValueAt(0, 1));
            assertTrue(temRotulo(view, "1 vendedor encontrado"));

            busca.setText("V999");
            botao(view, "Buscar por código").doClick();
            assertEquals(0, tabela.getRowCount());
            assertTrue(temRotulo(view, "Nenhum vendedor encontrado."));

            botao(view, "Listar todos").doClick();
            assertEquals(2, tabela.getRowCount());
            assertEquals("", busca.getText());
        });
    }

    @Test
    void buscaSemCodigoMostraAMensagemDoController() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVendedoresView view = new ListaVendedoresView(controllerComDoisVendedores());

            botao(view, "Buscar por código").doClick();

            assertEquals(0, tabela(view).getRowCount());
            assertTrue(temRotulo(view, "Informe o código."));
        });
    }

    @Test
    void listaVaziaInformaQueNaoHaVendedores() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVendedoresView view = new ListaVendedoresView(
                    new VendedorController(new VendedorRepository()));

            assertEquals(0, tabela(view).getRowCount());
            assertTrue(temRotulo(view, "Nenhum vendedor encontrado."));
        });
    }

    private static VendedorController controllerComDoisVendedores() {
        VendedorController controller = new VendedorController(new VendedorRepository());
        controller.cadastrarVendedor("V001", "Carlos Souza", "98765432100", null, null,
                "1500", "2");
        controller.cadastrarVendedor("V002", "Beatriz Lima", "11122233344", "31999999999",
                "bia@f2a.com", "2000", "3");
        controller.buscarVendedorPorCodigo("V001").inativar();
        return controller;
    }

    private static JTable tabela(Container raiz) {
        return componentes(raiz).stream().filter(JTable.class::isInstance)
                .map(JTable.class::cast).findFirst().orElseThrow();
    }

    private static JTextField campoBusca(Container raiz) {
        return componentes(raiz).stream().filter(JTextField.class::isInstance)
                .map(JTextField.class::cast).findFirst().orElseThrow();
    }

    private static JButton botao(Container raiz, String texto) {
        return componentes(raiz).stream().filter(JButton.class::isInstance)
                .map(JButton.class::cast).filter(b -> texto.equals(b.getText()))
                .findFirst().orElseThrow();
    }

    private static boolean temRotulo(Container raiz, String texto) {
        return componentes(raiz).stream().filter(JLabel.class::isInstance)
                .map(JLabel.class::cast).anyMatch(l -> texto.equals(l.getText()));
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
