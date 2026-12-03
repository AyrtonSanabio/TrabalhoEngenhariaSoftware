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

/**
 * Cobre ComissaoVendedorView.consultar, um dos trechos sem teste apontados
 * no estudo dirigido (E27-28): a tela mostra a comissao e os erros.
 */
class ComissaoVendedorViewTest {

    @Test
    void consultaSemPeriodoMostraVendasComissaoESalarioFinal() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComissaoVendedorView view = new ComissaoVendedorView(controllerComDuasVendas());

            campo(view, "codigoComissao").setText("V001");
            botao(view, "consultarComissao").doClick();

            JTable tabela = tabela(view);
            assertEquals(2, tabela.getRowCount());
            assertEquals("Carlos Souza", rotulo(view, "resultadoComissao").getText());
            assertEquals("2", rotulo(view, "resumoVendas").getText());
            assertEquals("R$ 200.000,00", texto(rotulo(view, "resumoTotalVendido")));
            assertEquals("R$ 5.000,00", texto(rotulo(view, "resumoComissao")));
            assertEquals("R$ 2.000,00", texto(rotulo(view, "resumoSalarioFixo")));
            assertEquals("R$ 7.000,00", texto(rotulo(view, "resumoSalarioFinal")));
            assertEquals(true, temRotulo(view, "Comissão (2,5%)"));

            assertEquals("Data", tabela.getColumnName(0));
            // A venda mais recente aparece primeiro.
            assertEquals("15/02/2024", tabela.getValueAt(0, 0));
            assertEquals("Honda Fit (CHA002)", tabela.getValueAt(0, 2));
            assertEquals("R$ 2.000,00", texto(tabela.getValueAt(0, 4)));
            assertEquals("10/01/2024", tabela.getValueAt(1, 0));
            assertEquals("Ana Silva", tabela.getValueAt(1, 1));
            assertEquals("Toyota Corolla (CHA001)", tabela.getValueAt(1, 2));
            assertEquals("R$ 120.000,00", texto(tabela.getValueAt(1, 3)));
            assertEquals("R$ 3.000,00", texto(tabela.getValueAt(1, 4)));
        });
    }

    @Test
    void periodoFiltraAsVendasConsideradas() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComissaoVendedorView view = new ComissaoVendedorView(controllerComDuasVendas());

            campo(view, "codigoComissao").setText("V001");
            campo(view, "dataInicialComissao").setText("01/02/2024");
            campo(view, "dataFinalComissao").setText("29/02/2024");
            botao(view, "consultarComissao").doClick();

            assertEquals(1, tabela(view).getRowCount());
            assertEquals("R$ 80.000,00", texto(rotulo(view, "resumoTotalVendido")));
            assertEquals("R$ 2.000,00", texto(rotulo(view, "resumoComissao")));
        });
    }

    @Test
    void periodoSemVendasAvisaENaoMostraLinhas() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComissaoVendedorView view = new ComissaoVendedorView(controllerComDuasVendas());

            campo(view, "codigoComissao").setText("V001");
            campo(view, "dataInicialComissao").setText("01/01/2023");
            campo(view, "dataFinalComissao").setText("31/12/2023");
            botao(view, "consultarComissao").doClick();

            assertEquals(0, tabela(view).getRowCount());
            assertEquals("0", rotulo(view, "resumoVendas").getText());
            assertEquals("Carlos Souza - nenhuma venda no período",
                    rotulo(view, "resultadoComissao").getText());
            assertEquals("R$ 2.000,00", texto(rotulo(view, "resumoSalarioFinal")));
        });
    }

    @Test
    void vendedorInexistenteMostraErroELimpaOResumo() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComissaoVendedorView view = new ComissaoVendedorView(controllerComDuasVendas());

            campo(view, "codigoComissao").setText("V999");
            botao(view, "consultarComissao").doClick();

            assertEquals("Vendedor não encontrado.", rotulo(view, "resultadoComissao").getText());
            assertEquals(TemaVisual.VERMELHO_ERRO, rotulo(view, "resultadoComissao").getForeground());
            assertEquals(0, tabela(view).getRowCount());
            assertEquals("-", rotulo(view, "resumoVendas").getText());
            assertEquals("-", rotulo(view, "resumoComissao").getText());
        });
    }

    @Test
    void vendedorInativoAindaPodeSerConsultado() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            VendaController controller = controllerComDuasVendas();
            ComissaoVendedorView view = new ComissaoVendedorView(controller);
            vendedores.buscarVendedorPorCodigo("V001").inativar();

            campo(view, "codigoComissao").setText("V001");
            botao(view, "consultarComissao").doClick();

            assertEquals("Carlos Souza (inativo)", rotulo(view, "resultadoComissao").getText());
            assertEquals("2", rotulo(view, "resumoVendas").getText());
        });
    }

    @Test
    void limparVoltaAoEstadoInicial() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComissaoVendedorView view = new ComissaoVendedorView(controllerComDuasVendas());
            campo(view, "codigoComissao").setText("V001");
            botao(view, "consultarComissao").doClick();

            botao(view, "limparComissao").doClick();

            assertEquals("", campo(view, "codigoComissao").getText());
            assertEquals(0, tabela(view).getRowCount());
            assertEquals("Informe o código do vendedor.", rotulo(view, "resultadoComissao").getText());
            assertEquals("-", rotulo(view, "resumoTotalVendido").getText());
            assertEquals(true, temRotulo(view, "Comissão"));
        });
    }

    private VendedorController vendedores;

    private VendaController controllerComDuasVendas() {
        VeiculoController veiculos = new VeiculoController();
        ClienteController clientes = new ClienteController(new ClienteRepository());
        vendedores = new VendedorController(new VendedorRepository());
        VendaController vendas = new VendaController(veiculos, clientes, vendedores,
                new VendaRepositorio());

        veiculos.cadastrar(veiculo("CHA001", "Toyota", "Corolla"));
        veiculos.cadastrar(veiculo("CHA002", "Honda", "Fit"));
        clientes.cadastrarCliente("Ana Silva", "12345678900", null, null);
        vendedores.cadastrarVendedor("V001", "Carlos Souza", "98765432100", null, null,
                "2000", "2.5");
        vendas.registrarVenda("CHA001", "12345678900", "V001",
                new BigDecimal("120000.00"), LocalDate.of(2024, 1, 10));
        vendas.registrarVenda("CHA002", "12345678900", "V001",
                new BigDecimal("80000.00"), LocalDate.of(2024, 2, 15));
        return vendas;
    }

    private static Veiculo veiculo(String chassi, String marca, String modelo) {
        return new Veiculo(chassi, marca, modelo, CategoriaVeiculo.SEDA, Combustivel.FLEX,
                "Prata", 2020, 2021, new BigDecimal("90000.00"), new BigDecimal("120000.00"));
    }

    private static String texto(Object valor) {
        return valor instanceof JLabel rotulo
                ? rotulo.getText().replace(' ', ' ')
                : valor.toString().replace(' ', ' ');
    }

    private static JTable tabela(Container raiz) {
        return (JTable) porNome(raiz, "tabelaComissao");
    }

    private static JTextField campo(Container raiz, String nome) {
        return (JTextField) porNome(raiz, nome);
    }

    private static JButton botao(Container raiz, String nome) {
        return (JButton) porNome(raiz, nome);
    }

    private static JLabel rotulo(Container raiz, String nome) {
        return (JLabel) porNome(raiz, nome);
    }

    private static boolean temRotulo(Container raiz, String texto) {
        return componentes(raiz).stream().filter(JLabel.class::isInstance)
                .map(JLabel.class::cast).anyMatch(l -> texto.equals(l.getText()));
    }

    private static Component porNome(Container raiz, String nome) {
        return componentes(raiz).stream().filter(c -> nome.equals(c.getName()))
                .findFirst().orElseThrow(() -> new AssertionError("Componente " + nome));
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
