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
        LocalDate data = LocalDate.now();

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

    @Test
    void rejeitaValorZeroAntesDeValidarDisponibilidade() {
        Veiculo veiculo = novoVeiculo();
        veiculo.marcarComoVendido();
        Cliente cliente = new Cliente("Ana", "12345678900");
        Vendedor vendedor = new Vendedor("V001", "Carlos", "98765432100");

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> new Venda(cliente, veiculo, vendedor, BigDecimal.ZERO, LocalDate.now()));
        assertEquals("Valor da venda deve ser maior que zero.", erro.getMessage());
        assertEquals(StatusVeiculo.VENDIDO, veiculo.getStatus());
    }

    @Test
    void mantemPercentualOriginalQuandoComissaoDoVendedorMuda() {
        Cliente cliente = new Cliente("Ana", "12345678900");
        Vendedor vendedor = new Vendedor("V001", "Carlos", "98765432100");
        vendedor.setComissaoPercentual(new BigDecimal("2.50"));
        Venda venda = new Venda(cliente, novoVeiculo(), vendedor,
                new BigDecimal("120000.00"), LocalDate.now());

        vendedor.setComissaoPercentual(new BigDecimal("5.00"));

        assertEquals(new BigDecimal("2.50"), venda.getComissaoPercentual());
        assertEquals(new BigDecimal("3000.00"), venda.getValorComissao());
    }

    @Test
    void deveRejeitarDataFuturaSemAlterarEstoque() {
        Veiculo veiculo = novoVeiculo();

        assertThrows(IllegalArgumentException.class,
                () -> novaVenda(veiculo, LocalDate.now().plusDays(1)));
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    private static Venda novaVenda(Veiculo veiculo) {
        return novaVenda(veiculo, LocalDate.now());
    }

    private static Venda novaVenda(Veiculo veiculo, LocalDate data) {
        return new Venda(new Cliente("Ana", "12345678900"), veiculo,
                new Vendedor("V001", "Carlos", "98765432100"),
                new BigDecimal("120000.00"), data);
    }

    private static Veiculo novoVeiculo() {
        return new Veiculo("ABC123", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }
}
