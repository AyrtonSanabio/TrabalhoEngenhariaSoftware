package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class ResumoVendasTest {

    private final Cliente cliente = new Cliente("Ana Silva", "12345678900");
    private final Vendedor vendedor = new Vendedor("V001", "Carlos Souza", "98765432100");

    @Test
    void resumoSemVendasTemQuantidadeETotalZerados() {
        ResumoVendas resumo = new ResumoVendas(List.of());

        assertEquals(0, resumo.getQuantidadeVendas());
        assertEquals(BigDecimal.ZERO, resumo.getTotalVendido());
    }

    @Test
    void ticketMedioSemVendasEhZeroComDuasCasas() {
        ResumoVendas resumo = new ResumoVendas(List.of());

        assertEquals(new BigDecimal("0.00"), resumo.getTicketMedio());
    }

    @Test
    void ticketMedioDeUmaVendaEhOValorDaVenda() {
        ResumoVendas resumo = new ResumoVendas(List.of(venda("ABC123", "120000.17")));

        assertEquals(new BigDecimal("120000.17"), resumo.getTicketMedio());
    }

    @Test
    void resumoDeUmaVendaInformaQuantidadeEValor() {
        ResumoVendas resumo = new ResumoVendas(List.of(venda("ABC123", "120000.00")));

        assertEquals(1, resumo.getQuantidadeVendas());
        assertEquals(new BigDecimal("120000.00"), resumo.getTotalVendido());
    }

    @Test
    void ticketMedioDeVariasVendasDivideOTotalEArredondaParaCentavos() {
        ResumoVendas resumo = new ResumoVendas(List.of(
                venda("ABC123", "100000.00"),
                venda("DEF456", "100000.01")));

        assertEquals(new BigDecimal("100000.01"), resumo.getTicketMedio());
    }

    @Test
    void resumoDeVariasVendasSomaTodosOsValores() {
        ResumoVendas resumo = new ResumoVendas(List.of(
                venda("ABC123", "120000.00"),
                venda("DEF456", "85000.50"),
                venda("GHI789", "69999.50")));

        assertEquals(3, resumo.getQuantidadeVendas());
        assertEquals(new BigDecimal("275000.00"), resumo.getTotalVendido());
    }

    private Venda venda(String chassi, String valor) {
        Veiculo veiculo = new Veiculo(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("90000.00"), new BigDecimal(valor));
        return new Venda(cliente, veiculo, vendedor, new BigDecimal(valor),
                LocalDate.of(2026, 5, 8));
    }
}
