package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class VeiculoTest {

    @Test
    void deveIniciarDisponivelEComQuilometragemZero() {
        Veiculo veiculo = novoVeiculo("ABC123");

        assertTrue(veiculo.estaDisponivel());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
        assertEquals(0, veiculo.getQuilometragem());
    }

    @Test
    void deveControlarMudancasDeStatus() {
        Veiculo veiculo = novoVeiculo("ABC123");

        veiculo.reservar();
        assertEquals(StatusVeiculo.RESERVADO, veiculo.getStatus());

        veiculo.marcarComoVendido();
        assertFalse(veiculo.estaDisponivel());
        assertEquals(StatusVeiculo.VENDIDO, veiculo.getStatus());
        assertThrows(IllegalStateException.class, veiculo::reservar);
    }

    @Test
    void deveRejeitarDadosObrigatoriosAusentes() {
        assertThrows(IllegalArgumentException.class,
                () -> novoVeiculo("   "));
    }

    private static Veiculo novoVeiculo(String chassi) {
        return new Veiculo(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }
}
