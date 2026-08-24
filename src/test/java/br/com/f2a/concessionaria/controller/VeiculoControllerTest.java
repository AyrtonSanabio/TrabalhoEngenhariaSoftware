package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.Veiculo;

class VeiculoControllerTest {

    @Test
    void deveCadastrarVeiculo() {
        VeiculoController controller = new VeiculoController();

        controller.cadastrar(novoVeiculo("ABC123", "BRA2E19"));

        assertEquals(1, controller.total());
    }

    @Test
    void deveRejeitarChassiDuplicadoIgnorandoEspacosECaixa() {
        VeiculoController controller = new VeiculoController();
        controller.cadastrar(novoVeiculo("ABC123", "BRA2E19"));

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(novoVeiculo(" abc 123 ", "XYZ9A99")));
        assertEquals(1, controller.total());
    }

    @Test
    void deveRejeitarPlacaDuplicadaIgnorandoEspacosECaixa() {
        VeiculoController controller = new VeiculoController();
        controller.cadastrar(novoVeiculo("ABC123", "BRA2E19"));

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(novoVeiculo("DEF456", " bra 2e19 ")));
        assertEquals(1, controller.total());
    }

    @Test
    void deveAceitarMaisDeUmVeiculoSemPlaca() {
        VeiculoController controller = new VeiculoController();

        controller.cadastrar(novoVeiculo("ABC123", null));
        controller.cadastrar(novoVeiculo("DEF456", null));

        assertEquals(2, controller.total());
    }

    private static Veiculo novoVeiculo(String chassi, String placa) {
        Veiculo veiculo = new Veiculo(chassi, "Toyota", "Corolla",
                CategoriaVeiculo.SEDA, Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
        veiculo.setPlaca(placa);
        return veiculo;
    }
}
