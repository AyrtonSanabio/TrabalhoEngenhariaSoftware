package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;

class VendaRepositorioTest {

    @Test
    void deveListarVendasDaMaisRecenteParaAMaisAntiga() {
        VendaRepositorio repository = new VendaRepositorio();
        Venda primeira = novaVenda("ABC123", LocalDate.of(2026, 9, 1));
        Venda segunda = novaVenda("DEF456", LocalDate.of(2026, 9, 2));

        repository.salvar(primeira);
        repository.salvar(segunda);

        assertEquals(2, repository.listarTodos().size());
        assertEquals(segunda, repository.listarTodos().get(0));
        assertEquals(primeira, repository.listarTodos().get(1));
    }

    @Test
    void naoDevePermitirAlteracaoDaColecaoRetornada() {
        VendaRepositorio repository = new VendaRepositorio();
        repository.salvar(novaVenda("ABC123", LocalDate.now()));

        assertThrows(UnsupportedOperationException.class,
                () -> repository.listarTodos().clear());
        assertEquals(1, repository.listarTodos().size());
    }

    @Test
    void deveRejeitarVendaNula() {
        VendaRepositorio repository = new VendaRepositorio();

        assertThrows(IllegalArgumentException.class, () -> repository.salvar(null));
    }

    private static Venda novaVenda(String chassi, LocalDate data) {
        Cliente cliente = new Cliente("Ana Silva", "12345678900" + chassi.charAt(0));
        Vendedor vendedor = new Vendedor("V" + chassi.substring(0, 3),
                "Carlos Souza", "98765432100" + chassi.charAt(0));
        Veiculo veiculo = new Veiculo(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));

        return new Venda(cliente, veiculo, vendedor,
                new BigDecimal("120000.00"), data);
    }
}
