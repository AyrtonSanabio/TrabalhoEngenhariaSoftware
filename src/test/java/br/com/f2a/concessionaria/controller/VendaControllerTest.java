package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.ResumoComissao;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class VendaControllerTest {

    @Test
    void deveRegistrarVendaComValorEDataDoFormulario() {
        controller.registrarVendaFormulario("ABC123", "12345678900", "V001",
                "R$ 120.000,00", "01/11/2026");
        var venda = controller.listarVendas().get(0);

        assertEquals(new BigDecimal("120000.00"), venda.getValor());
        assertEquals(LocalDate.of(2026, 11, 1), venda.getData());
        assertEquals(1, controller.listarVendas().size());
        assertEquals(StatusVeiculo.VENDIDO,
                veiculoController.buscarPorChassi("ABC123").getStatus());
    }

    @Test
    void naoDeveAlterarEstoqueQuandoFormularioTemValorOuDataInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarVendaFormulario("ABC123", "12345678900", "V001",
                        "abc", "01/11/2026"));
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarVendaFormulario("ABC123", "12345678900", "V001",
                        "120000", "31/02/2026"));

        assertEquals(0, controller.listarVendas().size());
        assertEquals(StatusVeiculo.DISPONIVEL,
                veiculoController.buscarPorChassi("ABC123").getStatus());
    }

    private VeiculoController veiculoController;
    private ClienteController clienteController;
    private VendedorController vendedorController;
    private VendaRepositorio vendaRepositorio;
    private VendaController controller;

    @BeforeEach
    void prepararDados() {
        veiculoController = new VeiculoController();
        clienteController = new ClienteController(new ClienteRepository());
        vendedorController = new VendedorController(new VendedorRepository());
        vendaRepositorio = new VendaRepositorio();
        controller = new VendaController(veiculoController, clienteController,
                vendedorController, vendaRepositorio);

        veiculoController.cadastrar(novoVeiculo());
        clienteController.cadastrarCliente("Ana Silva", "12345678900", null, null);
        vendedorController.cadastrarVendedor("V001", "Carlos Souza", "98765432100",
                null, null, null, null);
    }

    @Test
    void deveLocalizarSalvarVendaEAtualizarVeiculo() {
        controller.registrarVenda("ABC123", "123.456.789-00", "V001",
                new BigDecimal("120000.00"), LocalDate.now());

        assertEquals(1, controller.listarVendas().size());
        assertEquals(StatusVeiculo.VENDIDO, veiculoController.buscarPorChassi("ABC123").getStatus());
    }

    /**
     * Fluxo sincrono da venda: o callback de gravacao roda uma vez, dentro da
     * mesma chamada, e ja enxerga a venda salva e o veiculo vendido.
     */
    @Test
    void vendaValidaDisparaAGravacaoUmaVezComEstadoJaAtualizado() {
        List<String> chamadas = new ArrayList<>();
        vendaRepositorio.aoSalvar(() -> {
            chamadas.add(vendaRepositorio.listarTodos().size() + " venda, veiculo "
                    + veiculoController.buscarPorChassi("ABC123").getStatus());
            return ResultadoGravacao.SUCESSO;
        });

        controller.registrarVenda("ABC123", "12345678900", "V001",
                new BigDecimal("120000.00"), LocalDate.now());

        assertEquals(List.of("1 venda, veiculo VENDIDO"), chamadas);
    }

    @Test
    void naoDeveVenderVeiculoIndisponivelNemDispararGravacao() {
        clienteController.cadastrarCliente("Bruno Lima", "11122233344", null, null);
        controller.registrarVenda("ABC123", "12345678900", "V001",
                new BigDecimal("120000.00"), LocalDate.now());
        Veiculo reservado = novoVeiculo();
        reservado.corrigirChassi("DEF456");
        reservado.reservar();
        veiculoController.cadastrar(reservado);

        List<String> chamadas = new ArrayList<>();
        vendaRepositorio.aoSalvar(() -> {
            chamadas.add("gravou");
            return ResultadoGravacao.SUCESSO;
        });

        assertThrows(IllegalStateException.class,
                () -> controller.registrarVenda("ABC123", "11122233344", "V001",
                        new BigDecimal("125000.00"), LocalDate.now()), "ja vendido");
        assertThrows(IllegalStateException.class,
                () -> controller.registrarVenda("DEF456", "11122233344", "V001",
                        new BigDecimal("125000.00"), LocalDate.now()), "reservado");

        assertEquals(1, controller.listarVendas().size());
        assertEquals("Ana Silva", controller.listarVendas().get(0).getCliente().getNome());
        assertEquals(StatusVeiculo.RESERVADO,
                veiculoController.buscarPorChassi("DEF456").getStatus());
        assertEquals(List.of(), chamadas);
    }

    @Test
    void naoDeveSalvarNemAlterarEstoqueQuandoClienteNaoExiste() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarVenda("ABC123", "00000000000", "V001",
                        new BigDecimal("120000.00"), LocalDate.now()));

        assertEquals(0, controller.listarVendas().size());
        assertEquals(StatusVeiculo.DISPONIVEL,
                veiculoController.buscarPorChassi("ABC123").getStatus());
    }

    @Test
    void deveCalcularComissaoSomenteDasVendasDoVendedor() {
        vendedorController.cadastrarVendedor("V002", "Beatriz Lima", "11122233344",
                null, null, "1500", "2");
        veiculoController.cadastrar(novoVeiculo("DEF456"));
        veiculoController.cadastrar(novoVeiculo("GHI789"));

        controller.registrarVenda("ABC123", "12345678900", "V002",
                new BigDecimal("100000.00"), LocalDate.now().minusDays(5));
        controller.registrarVenda("DEF456", "12345678900", "V002",
                new BigDecimal("50000.00"), LocalDate.now());
        controller.registrarVenda("GHI789", "12345678900", "V001",
                new BigDecimal("80000.00"), LocalDate.now());

        ResumoComissao resumo = controller.consultarComissao("v002", null, null);

        assertEquals(2, resumo.getQuantidadeVendas());
        assertEquals(new BigDecimal("150000.00"), resumo.getTotalVendido());
        assertEquals(new BigDecimal("3000.00"), resumo.getTotalComissao());
        assertEquals(new BigDecimal("4500.00"), resumo.getSalarioFinal());
    }

    @Test
    void deveConsiderarApenasVendasDoPeriodoNaComissao() {
        vendedorController.cadastrarVendedor("V002", "Beatriz Lima", "11122233344",
                null, null, null, "2");
        veiculoController.cadastrar(novoVeiculo("DEF456"));

        controller.registrarVenda("ABC123", "12345678900", "V002",
                new BigDecimal("100000.00"), LocalDate.now().minusDays(40));
        controller.registrarVenda("DEF456", "12345678900", "V002",
                new BigDecimal("50000.00"), LocalDate.now());

        ResumoComissao resumo = controller.consultarComissao("V002",
                LocalDate.now().minusDays(7), LocalDate.now());

        assertEquals(1, resumo.getQuantidadeVendas());
        assertEquals(new BigDecimal("1000.00"), resumo.getTotalComissao());
    }

    @Test
    void vendedorSemVendasRecebeSoOSalarioFixo() {
        vendedorController.cadastrarVendedor("V002", "Beatriz Lima", "11122233344",
                null, null, "1500", "2");

        ResumoComissao resumo = controller.consultarComissao("V002", null, null);

        assertEquals(0, resumo.getQuantidadeVendas());
        assertEquals(0, BigDecimal.ZERO.compareTo(resumo.getTotalComissao()));
        assertEquals(0, new BigDecimal("1500").compareTo(resumo.getSalarioFinal()));
    }

    @Test
    void pesquisaDeVeiculoNaoOfereceVeiculoJaVendido() {
        veiculoController.cadastrar(novoVeiculo("DEF456"));
        controller.registrarVenda("ABC123", "12345678900", "V001",
                new BigDecimal("120000.00"), LocalDate.now());

        assertEquals(List.of("DEF456"), controller.listarVeiculosParaVenda().stream()
                .map(Veiculo::getChassi).toList());
    }

    @Test
    void pesquisaDeVendedorNaoOfereceVendedorInativo() {
        vendedorController.cadastrarVendedor("V002", "Beatriz Lima", "11122233344",
                null, null, null, null);
        vendedorController.buscarVendedorPorCodigo("V001").inativar();

        assertEquals(List.of("V002"), controller.listarVendedoresParaVenda().stream()
                .map(Vendedor::getCodigo).toList());
        assertEquals(1, controller.listarClientesParaVenda().size());
    }

    @Test
    void naoDeveRegistrarVendaComVendedorInativo() {
        vendedorController.buscarVendedorPorCodigo("V001").inativar();

        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarVenda("ABC123", "12345678900", "V001",
                        new BigDecimal("120000.00"), LocalDate.now()));

        assertEquals(0, controller.listarVendas().size());
        assertEquals(StatusVeiculo.DISPONIVEL,
                veiculoController.buscarPorChassi("ABC123").getStatus());
    }

    @Test
    void naoDeveConsultarComissaoDeVendedorInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.consultarComissao("V999", null, null));
    }

    private static Veiculo novoVeiculo() {
        return novoVeiculo("ABC123");
    }

    private static Veiculo novoVeiculo(String chassi) {
        return new Veiculo(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }
}
