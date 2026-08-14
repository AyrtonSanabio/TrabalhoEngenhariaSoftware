package br.com.f2a.concessionaria.service;

import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepository;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VendaServiceTest {

    private VeiculoService veiculoService;
    private VendaService vendaService;

    @BeforeEach
    void prepararServicos() {
        VeiculoRepository veiculoRepository = new VeiculoRepository();
        ClienteService clienteService = new ClienteService(new ClienteRepository());
        VendedorService vendedorService = new VendedorService(new VendedorRepository());

        veiculoService = new VeiculoService(veiculoRepository);
        vendaService = new VendaService(
                new VendaRepository(),
                veiculoService,
                clienteService,
                vendedorService);

        veiculoService.cadastrar("ABC1D23", "Ford", "Ka", 2020, new BigDecimal("50000"));
        clienteService.cadastrar("Ana", "12345678901", "31999999999");
        vendedorService.cadastrar("V1", "Vera");
    }

    @Test
    void deveRegistrarVendaEIndisponibilizarVeiculo() {
        vendaService.registrar(
                "12345678901", "ABC1D23", "V1",
                new BigDecimal("49000"), LocalDate.now());

        assertEquals(1, vendaService.listarTodas().size());
        assertFalse(veiculoService.obterPorPlaca("ABC1D23").isDisponivel());
    }

    @Test
    void deveRejeitarDataFuturaSemAlterarEstoque() {
        Veiculo veiculo = veiculoService.obterPorPlaca("ABC1D23");

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> vendaService.registrar(
                        "12345678901", "ABC1D23", "V1",
                        new BigDecimal("49000"), LocalDate.now().plusDays(1)));

        assertEquals("A data da venda não pode estar no futuro.", erro.getMessage());
        assertTrue(veiculo.isDisponivel());
        assertTrue(vendaService.listarTodas().isEmpty());
    }

    @Test
    void deveImpedirSegundaVendaDoMesmoVeiculo() {
        vendaService.registrar(
                "12345678901", "ABC1D23", "V1",
                new BigDecimal("49000"), LocalDate.now());

        assertThrows(
                IllegalArgumentException.class,
                () -> vendaService.registrar(
                        "12345678901", "ABC1D23", "V1",
                        new BigDecimal("48000"), LocalDate.now()));
        assertEquals(1, vendaService.listarTodas().size());
    }
}
