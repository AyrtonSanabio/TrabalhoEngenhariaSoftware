package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ResumoComissaoTest {

    private final Cliente cliente = new Cliente("Ana Silva", "12345678900");

    @Test
    void deveSomarVendasEComissaoESalarioFinal() {
        Vendedor vendedor = vendedor("2", "1500.00");
        List<Venda> vendas = List.of(venda(vendedor, "ABC123", "100000.00"),
                venda(vendedor, "DEF456", "50000.00"));

        ResumoComissao resumo = new ResumoComissao(vendedor, vendas);

        assertEquals(2, resumo.getQuantidadeVendas());
        assertEquals(new BigDecimal("150000.00"), resumo.getTotalVendido());
        assertEquals(new BigDecimal("3000.00"), resumo.getTotalComissao());
        assertEquals(new BigDecimal("4500.00"), resumo.getSalarioFinal());
    }

    @Test
    void semVendasRecebeSoOFixo() {
        Vendedor vendedor = vendedor("2", "1500.00");

        ResumoComissao resumo = new ResumoComissao(vendedor, List.of());

        assertEquals(0, resumo.getQuantidadeVendas());
        assertEquals(BigDecimal.ZERO, resumo.getTotalVendido());
        assertEquals(BigDecimal.ZERO, resumo.getTotalComissao());
        assertEquals(new BigDecimal("1500.00"), resumo.getSalarioFinal());
    }

    @Test
    void comissaoDeCadaVendaUsaOPercentualDoVendedor() {
        Vendedor vendedor = vendedor("2.5", "0");
        Venda venda = venda(vendedor, "ABC123", "120000.00");

        assertEquals(new BigDecimal("3000.00"),
                new ResumoComissao(vendedor, List.of(venda)).comissaoDa(venda));
    }

    @Test
    void listaDoResumoNaoMudaSeAOriginalMudar() {
        Vendedor vendedor = vendedor("2", "0");
        List<Venda> vendas = new ArrayList<>(List.of(venda(vendedor, "ABC123", "100000.00")));

        ResumoComissao resumo = new ResumoComissao(vendedor, vendas);
        vendas.add(venda(vendedor, "DEF456", "50000.00"));

        assertEquals(1, resumo.getVendas().size());
        assertThrows(UnsupportedOperationException.class, () -> resumo.getVendas().clear());
    }

    @Test
    void deveExigirVendedor() {
        assertThrows(IllegalArgumentException.class, () -> new ResumoComissao(null, List.of()));
    }

    private static Vendedor vendedor(String comissao, String salario) {
        Vendedor vendedor = new Vendedor("V001", "Carlos Souza", "98765432100");
        vendedor.setComissaoPercentual(new BigDecimal(comissao));
        vendedor.setSalarioFixo(new BigDecimal(salario));
        return vendedor;
    }

    private Venda venda(Vendedor vendedor, String chassi, String valor) {
        Veiculo veiculo = new Veiculo(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("90000.00"), new BigDecimal(valor));
        return new Venda(cliente, veiculo, vendedor, new BigDecimal(valor), LocalDate.of(2026, 5, 8));
    }
}
