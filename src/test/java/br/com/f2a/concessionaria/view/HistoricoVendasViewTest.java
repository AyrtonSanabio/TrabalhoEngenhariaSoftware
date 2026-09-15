package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class HistoricoVendasViewTest {

    @Test
    void deveExibirAsCincoColunasEAtualizarAsVendas() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VeiculoController veiculoController = new VeiculoController();
            ClienteController clienteController =
                    new ClienteController(new ClienteRepository());
            VendedorController vendedorController =
                    new VendedorController(new VendedorRepository());
            VendaController vendaController = new VendaController(
                    veiculoController,
                    clienteController,
                    vendedorController,
                    new VendaRepositorio());

            veiculoController.cadastrar(novoVeiculo());
            clienteController.cadastrarCliente("Ana Silva", "12345678900", null, null);
            vendedorController.cadastrarVendedor(
                    "V001", "Carlos Souza", "98765432100",
                    null, null, null, null);

            HistoricoVendasView view = new HistoricoVendasView(vendaController);
            JTable tabela = tabela(view);

            assertEquals(0, tabela.getRowCount());
            assertEquals(List.of("Data", "Cliente", "Veículo", "Vendedor", "Valor"),
                    nomesDasColunas(tabela));

            vendaController.registrarVenda(
                    "ABC123", "12345678900", "V001",
                    new BigDecimal("120000.00"), LocalDate.of(2020, 1, 2));
            view.prepararParaUso();

            assertEquals(1, tabela.getRowCount());
            assertEquals("02/01/2020", tabela.getValueAt(0, 0));
            assertEquals("Ana Silva", tabela.getValueAt(0, 1));
            assertEquals("Toyota Corolla (ABC123)", tabela.getValueAt(0, 2));
            assertEquals("Carlos Souza", tabela.getValueAt(0, 3));
            assertTrue(tabela.getValueAt(0, 4).toString().contains("120.000,00"));
            assertEquals("1 venda registrada", resultado(view).getText());
        });
    }

    @Test
    void deveInformarQuandoNaoExistemVendas() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            HistoricoVendasView view = new HistoricoVendasView(novoControllerVazio());

            assertEquals("Nenhuma venda registrada.", resultado(view).getText());
        });
    }

    @Test
    void deveExibirFiltroVisualComPeriodoInicialEFinal() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            HistoricoVendasView view = new HistoricoVendasView(novoControllerVazio());

            JTextField dataInicial = campo(view, "dataInicialHistorico");
            JTextField dataFinal = campo(view, "dataFinalHistorico");
            JButton filtrar = botao(view, "aplicarFiltroHistorico");

            assertEquals("Formato: dd/mm/aaaa", dataInicial.getToolTipText());
            assertEquals("Formato: dd/mm/aaaa", dataFinal.getToolTipText());
            assertEquals("Filtrar", filtrar.getText());
        });
    }

    private static VendaController novoControllerVazio() {
        return new VendaController(
                new VeiculoController(),
                new ClienteController(new ClienteRepository()),
                new VendedorController(new VendedorRepository()),
                new VendaRepositorio());
    }

    private static Veiculo novoVeiculo() {
        return new Veiculo(
                "ABC123", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2020, 2021,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }

    private static JTable tabela(Container raiz) {
        return componentes(raiz).stream()
                .filter(c -> "tabelaHistoricoVendas".equals(c.getName()))
                .map(JTable.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private static JLabel resultado(Container raiz) {
        return componentes(raiz).stream()
                .filter(c -> "resultadoHistoricoVendas".equals(c.getName()))
                .map(JLabel.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private static JTextField campo(Container raiz, String nome) {
        return componentes(raiz).stream()
                .filter(c -> nome.equals(c.getName()))
                .map(JTextField.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private static JButton botao(Container raiz, String nome) {
        return componentes(raiz).stream()
                .filter(c -> nome.equals(c.getName()))
                .map(JButton.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private static List<String> nomesDasColunas(JTable tabela) {
        List<String> nomes = new ArrayList<>();
        for (int coluna = 0; coluna < tabela.getColumnCount(); coluna++) {
            nomes.add(tabela.getColumnName(coluna));
        }
        return nomes;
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
