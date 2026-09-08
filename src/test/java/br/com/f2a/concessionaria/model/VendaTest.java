package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class VendaTest {

    @Test
    void deveRegistrarVendaEIndisponibilizarVeiculo() {
        Cliente cliente = new Cliente("Ana Silva", "12345678900");
        Vendedor vendedor = new Vendedor("V001", "Carlos Souza", "98765432100");
        Veiculo veiculo = novoVeiculo();
        LocalDate data = LocalDate.of(2026, 9, 7);

        Venda venda = new Venda(cliente, veiculo, vendedor,
                new BigDecimal("120000.00"), data);

        assertEquals(cliente, venda.getCliente());
        assertEquals(veiculo, venda.getVeiculo());
        assertEquals(vendedor, venda.getVendedor());
        assertEquals(new BigDecimal("120000.00"), venda.getValor());
        assertEquals(data, venda.getData());
        assertEquals(StatusVeiculo.VENDIDO, veiculo.getStatus());
    }

    @Test
    void naoDeveVenderVeiculoIndisponivel() {
        Veiculo veiculo = novoVeiculo();
        veiculo.marcarComoVendido();

        assertThrows(IllegalStateException.class,
                () -> novaVenda(veiculo));
    }

    @Test
    void deveRejeitarValorInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> new Venda(new Cliente("Ana", "12345678900"), novoVeiculo(),
                        new Vendedor("V001", "Carlos", "98765432100"),
                        BigDecimal.ZERO, LocalDate.now()));
    }

    private static Venda novaVenda(Veiculo veiculo) {
        return new Venda(new Cliente("Ana", "12345678900"), veiculo,
                new Vendedor("V001", "Carlos", "98765432100"),
                new BigDecimal("120000.00"), LocalDate.now());
    }

    private static Veiculo novoVeiculo() {
        return new Veiculo("ABC123", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }
}