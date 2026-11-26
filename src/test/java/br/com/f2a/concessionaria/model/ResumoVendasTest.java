package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class ResumoVendasTest {

    @Test
    void resumoSemVendasTemQuantidadeETotalZerados() {
        ResumoVendas resumo = new ResumoVendas(List.of());

        assertEquals(0, resumo.getQuantidadeVendas());
        assertEquals(BigDecimal.ZERO, resumo.getTotalVendido());
    }
}
