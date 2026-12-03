package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;

/**
 * Cobre ListaVeiculosView.atualizarTabela, um dos trechos sem teste
 * apontados no estudo dirigido (E27-28): se o filtro falhar, a tela mostra
 * veiculos errados.
 */
class ListaVeiculosViewTest {

    @Test
    void abreMostrandoSoOsDisponiveisComValoresFormatados() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVeiculosView view = new ListaVeiculosView(controllerComTresVeiculos());
            JTable tabela = tabela(view);

            assertEquals(2, tabela.getRowCount());
            assertTrue(temRotulo(view, "2 veiculos"));
            assertEquals("Chassi", tabela.getColumnName(0));
            assertEquals("Status", tabela.getColumnName(8));
            assertEquals("SUV001", tabela.getModel().getValueAt(0, 0));
            assertEquals("ABC1D23", tabela.getModel().getValueAt(0, 1));
            assertEquals("Sem placa", tabela.getModel().getValueAt(1, 1));
            assertEquals("SUV", tabela.getModel().getValueAt(0, 4));
            assertEquals("Diesel", tabela.getModel().getValueAt(0, 5));
            assertEquals("2022/2023", tabela.getModel().getValueAt(0, 6));
            assertEquals(new BigDecimal("150000.00"), tabela.getModel().getValueAt(0, 7));
            assertEquals("Disponível", tabela.getModel().getValueAt(0, 8));
        });
    }

    @Test
    void buscaPorTextoFiltraPelaMarcaOuModelo() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVeiculosView view = new ListaVeiculosView(controllerComTresVeiculos());

            campoBusca(view).setText("onix");

            assertEquals(1, tabela(view).getRowCount());
            assertEquals("HAT002", tabela(view).getModel().getValueAt(0, 0));
            assertTrue(temRotulo(view, "1 veiculo"));
        });
    }

    @Test
    void filtrosDeCategoriaECombustivelRestringemOResultado() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVeiculosView view = new ListaVeiculosView(controllerComTresVeiculos());

            combo(view, 0).setSelectedItem(CategoriaVeiculo.HATCH);
            assertEquals(1, tabela(view).getRowCount());
            assertEquals("HAT002", tabela(view).getModel().getValueAt(0, 0));

            combo(view, 1).setSelectedItem(Combustivel.DIESEL);
            assertEquals(0, tabela(view).getRowCount());
            assertTrue(temRotulo(view, "0 veiculos"));
        });
    }

    @Test
    void statusTodosMostraTambemOVendido() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVeiculosView view = new ListaVeiculosView(controllerComTresVeiculos());

            combo(view, 2).setSelectedIndex(0);
            assertEquals(3, tabela(view).getRowCount());

            combo(view, 2).setSelectedItem(StatusVeiculo.VENDIDO);
            assertEquals(1, tabela(view).getRowCount());
            assertEquals("Vendido", tabela(view).getModel().getValueAt(0, 8));
        });
    }

    @Test
    void limparFiltrosVoltaParaOsDisponiveis() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ListaVeiculosView view = new ListaVeiculosView(controllerComTresVeiculos());
            campoBusca(view).setText("zzz");
            combo(view, 0).setSelectedItem(CategoriaVeiculo.PICAPE);
            combo(view, 2).setSelectedIndex(0);
            assertEquals(0, tabela(view).getRowCount());

            botao(view, "Limpar filtros").doClick();

            assertEquals("", campoBusca(view).getText());
            assertEquals("Todos", combo(view, 0).getSelectedItem());
            assertEquals(StatusVeiculo.DISPONIVEL, combo(view, 2).getSelectedItem());
            assertEquals(2, tabela(view).getRowCount());
        });
    }

    @Test
    void prepararParaUsoRecarregaVeiculosCadastradosDepois() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VeiculoController controller = controllerComTresVeiculos();
            ListaVeiculosView view = new ListaVeiculosView(controller);
            controller.cadastrar(veiculo("NOV004", "Fiat", "Toro", CategoriaVeiculo.PICAPE,
                    Combustivel.FLEX, "130000"));

            view.prepararParaUso();

            assertEquals(3, tabela(view).getRowCount());
        });
    }

    private static VeiculoController controllerComTresVeiculos() {
        VeiculoController controller = new VeiculoController();
        Veiculo suv = veiculo("SUV001", "Jeep", "Compass", CategoriaVeiculo.SUV,
                Combustivel.DIESEL, "150000");
        suv.setPlaca("ABC1D23");
        controller.cadastrar(suv);
        controller.cadastrar(veiculo("HAT002", "Chevrolet", "Onix", CategoriaVeiculo.HATCH,
                Combustivel.FLEX, "80000"));
        Veiculo vendido = veiculo("SED003", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "120000");
        vendido.marcarComoVendido();
        controller.cadastrar(vendido);
        return controller;
    }

    private static Veiculo veiculo(String chassi, String marca, String modelo,
            CategoriaVeiculo categoria, Combustivel combustivel, String valorVenda) {
        return new Veiculo(chassi, marca, modelo, categoria, combustivel, "Preto", 2022, 2023,
                new BigDecimal("50000.00"), new BigDecimal(valorVenda + ".00"));
    }

    private static JTable tabela(Container raiz) {
        return componentes(raiz).stream().filter(JTable.class::isInstance)
                .map(JTable.class::cast).findFirst().orElseThrow();
    }

    private static JTextField campoBusca(Container raiz) {
        return componentes(raiz).stream().filter(JTextField.class::isInstance)
                .map(JTextField.class::cast).findFirst().orElseThrow();
    }

    /** 0 = categoria, 1 = combustivel, 2 = status, na ordem da tela. */
    @SuppressWarnings("unchecked")
    private static JComboBox<Object> combo(Container raiz, int indice) {
        return componentes(raiz).stream().filter(JComboBox.class::isInstance)
                .map(c -> (JComboBox<Object>) c).toList().get(indice);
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
