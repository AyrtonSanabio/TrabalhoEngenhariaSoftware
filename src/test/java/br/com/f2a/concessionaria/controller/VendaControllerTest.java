package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class VendaControllerTest {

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

    @Test
    void naoDeveSalvarNemAlterarEstoqueQuandoClienteNaoExiste() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarVenda("ABC123", "00000000000", "V001",
                        new BigDecimal("120000.00"), LocalDate.now()));

        assertEquals(0, controller.listarVendas().size());
        assertEquals(StatusVeiculo.DISPONIVEL,
                veiculoController.buscarPorChassi("ABC123").getStatus());
    }

    private static Veiculo novoVeiculo() {
        return new Veiculo("ABC123", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }
}