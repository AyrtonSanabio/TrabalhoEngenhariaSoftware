package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class VeiculoEdicaoTest {
    private Veiculo novo() {
        return new Veiculo("ABC123", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026, BigDecimal.ZERO, new BigDecimal("120000.00"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings={" ", "\t"})
    void edicaoInvalidaPreservaDadosObrigatorios(String vazio) {
        Veiculo v = novo();
        assertThrows(IllegalArgumentException.class, () -> v.corrigirChassi(vazio));
        assertThrows(IllegalArgumentException.class, () -> v.setMarca(vazio));
        assertThrows(IllegalArgumentException.class, () -> v.setModelo(vazio));
        assertThrows(IllegalArgumentException.class, () -> v.setCor(vazio));
        assertEquals("ABC123", v.getChassi());
        assertEquals("Toyota", v.getMarca());
        assertEquals("Corolla", v.getModelo());
        assertEquals("Prata", v.getCor());
    }

    @Test
    void editaDadosPreservandoValoresNormalizados() {
        Veiculo v=novo();
        v.corrigirChassi(" XYZ789 "); v.setMarca(" Honda "); v.setModelo(" Civic "); v.setCor(" Preto ");
        v.setCategoria(CategoriaVeiculo.HATCH); v.setCombustivel(Combustivel.DIESEL);
        v.setAnoFabricacao(2023); v.setAnoModelo(2024);
        v.setValorCompra(new BigDecimal("90000.00")); v.setValorVenda(new BigDecimal("100000.00"));
        v.corrigirDataEntrada(LocalDate.of(2024,1,1)); v.setObservacao("Revisado");
        assertEquals("XYZ789",v.getChassi()); assertEquals("Honda",v.getMarca());
        assertEquals("Civic",v.getModelo()); assertEquals("Preto",v.getCor());
        assertEquals(CategoriaVeiculo.HATCH,v.getCategoria()); assertEquals(Combustivel.DIESEL,v.getCombustivel());
        assertEquals(2023,v.getAnoFabricacao()); assertEquals(2024,v.getAnoModelo());
        assertEquals(new BigDecimal("90000.00"),v.getValorCompra());
        assertEquals(new BigDecimal("100000.00"),v.getValorVenda());
        assertEquals(LocalDate.of(2024,1,1),v.getDataEntradaEstoque()); assertEquals("Revisado",v.getObservacao());
    }

    @Test
    void recusaValoresAusentesOuNegativosSemAlterarPreco() {
        Veiculo v=novo();
        assertThrows(IllegalArgumentException.class, () -> v.setValorCompra(null));
        assertThrows(IllegalArgumentException.class, () -> v.setValorCompra(new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class, () -> v.setValorVenda(null));
        assertThrows(IllegalArgumentException.class, () -> v.setValorVenda(new BigDecimal("-0.01")));
        assertEquals(BigDecimal.ZERO,v.getValorCompra());
        assertEquals(new BigDecimal("120000.00"),v.getValorVenda());
        assertThrows(IllegalArgumentException.class, () -> v.corrigirDataEntrada(null));
        assertThrows(NullPointerException.class, () -> v.setCategoria(null));
        assertThrows(NullPointerException.class, () -> v.setCombustivel(null));
    }

    @Test
    void manutencaoImpedeReservaEVendaAteRetornoAoEstoque() {
        Veiculo v=novo();v.enviarParaManutencao();
        assertEquals(StatusVeiculo.EM_MANUTENCAO,v.getStatus());
        assertFalse(v.estaDisponivel());
        assertThrows(IllegalStateException.class,v::reservar);
        assertThrows(IllegalStateException.class,v::marcarComoVendido);
        assertThrows(IllegalStateException.class,v::enviarParaManutencao);
        v.retornarParaEstoque();assertTrue(v.estaDisponivel());
        v.reservar();v.retornarParaEstoque();assertTrue(v.estaDisponivel());
    }

    @Test
    void identidadeNaoDependeDeCaixaNemDemaisDados() {
        Veiculo a=novo(), b=novo();b.corrigirChassi("abc123");b.setMarca("Honda");
        assertEquals(a,b);assertEquals(a.hashCode(),b.hashCode());
        assertEquals(a,a);assertNotEquals(a,null);assertNotEquals(a,"ABC123");
        b.corrigirChassi("OUTRO");assertNotEquals(a,b);
    }
}
