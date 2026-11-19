package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;

class VeiculoControllerTest {

    private VeiculoController controller;

    @BeforeEach
    void prepararEstoque() {
        controller = new VeiculoController();
        controller.cadastrar(veiculo("ABC123", "F2A", "City", CategoriaVeiculo.SEDA,
                Combustivel.FLEX));
        controller.cadastrar(veiculo("XYZ789", "F2A", "Tracker", CategoriaVeiculo.SUV,
                Combustivel.GASOLINA));
    }

    @Test
    void deveCombinarFiltrosDeCategoriaCombustivelEStatus() {
        List<Veiculo> resultado = controller.filtrar(null, CategoriaVeiculo.SUV,
                Combustivel.GASOLINA, StatusVeiculo.DISPONIVEL);

        assertEquals(1, resultado.size());
        assertEquals("Tracker", resultado.get(0).getModelo());
    }

    @Test
    void deveBuscarTextoEmMarcaModeloChassiOuPlaca() {
        assertEquals(1, controller.filtrar("tracker").size());
        assertEquals(1, controller.filtrar("abc123").size());
    }

    @Test
    void naoDevePermitirAlterarEstoquePelaListaRetornada() {
        List<Veiculo> resultado = controller.listar();

        assertThrows(UnsupportedOperationException.class, () -> resultado.clear());
        assertEquals(2, controller.total());
    }

    private Veiculo veiculo(String chassi, String marca, String modelo,
            CategoriaVeiculo categoria, Combustivel combustivel) {
        return new Veiculo(chassi, marca, modelo, categoria, combustivel, "Preto",
                2025, 2025, BigDecimal.ZERO, new BigDecimal("100000"));
    }

    @Test
    void deveCadastrarFormularioComValoresBrasileirosEOpcionaisVazios() {
        cadastrarFormulario("NOVO1", "2025", "45.000,00", "", "");

        Veiculo salvo = controller.buscarPorChassi("NOVO1");
        assertEquals(new BigDecimal("45000.00"), salvo.getValorCompra());
        assertEquals(0, salvo.getQuilometragem());
        assertEquals(3, controller.total());
    }

    @Test
    void devePreencherPlacaEQuilometragemPeloFormulario() {
        cadastrarFormulario("NOVO1", "2025", "45000", " ABC1D23 ", "1500");

        Veiculo salvo = controller.buscarPorChassi("NOVO1");
        assertEquals("ABC1D23", salvo.getPlaca());
        assertEquals(1500, salvo.getQuilometragem());
    }

    @Test
    void naoDeveSalvarFormularioComAnoOuValorInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> cadastrarFormulario("NOVO1", "abc", "45000", "", ""));
        assertThrows(IllegalArgumentException.class,
                () -> cadastrarFormulario("NOVO1", "2025", "abc", "", ""));
        assertEquals(2, controller.total());
    }

    @Test
    void deveManterValidacaoDeChassiEPlacaNoFormulario() {
        cadastrarFormulario("NOVO1", "2025", "45000", "ABC1D23", "");
        assertThrows(IllegalArgumentException.class,
                () -> cadastrarFormulario("NOVO1", "2025", "45000", "", ""));
        assertThrows(IllegalArgumentException.class,
                () -> cadastrarFormulario("NOVO2", "2025", "45000", "ABC1D23", ""));
        assertEquals(3, controller.total());
    }

    private void cadastrarFormulario(String chassi, String ano, String compra,
            String placa, String quilometragem) {
        controller.cadastrarFormulario(chassi, "F2A", "City", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Preto", ano, "2025", compra, "60000", placa, quilometragem);
    }
}
