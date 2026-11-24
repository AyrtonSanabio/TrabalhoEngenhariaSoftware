package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.Vendedor;

class VendedorRepositoryTest {

    @Test
    void deveSalvarEBuscarPorCodigoIgnorandoMaiusculasEEspacos() {
        VendedorRepository repository = new VendedorRepository();
        Vendedor vendedor = new Vendedor("V001", "Carlos Souza", "98765432100");

        repository.salvar(vendedor);

        assertSame(vendedor, repository.buscarPorCodigo(" v001 "));
        assertTrue(repository.existePorCodigo("v 001"));
        assertFalse(repository.existePorCodigo("V002"));
    }

    @Test
    void deveRecusarCodigoRepetido() {
        VendedorRepository repository = new VendedorRepository();
        repository.salvar(new Vendedor("V001", "Carlos Souza", "98765432100"));

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> repository.salvar(new Vendedor("v001", "Outro", "11122233344")));

        assertEquals("Código já cadastrado.", erro.getMessage());
        assertEquals("Carlos Souza", repository.buscarPorCodigo("V001").getNome());
    }

    @Test
    void deveRecusarVendedorNulo() {
        assertThrows(IllegalArgumentException.class, () -> new VendedorRepository().salvar(null));
    }

    @Test
    void buscaSemResultadoOuNulaDevolveNull() {
        VendedorRepository repository = new VendedorRepository();

        assertNull(repository.buscarPorCodigo("V999"));
        assertNull(repository.buscarPorCodigo(null));
        assertFalse(repository.existePorCodigo(null));
    }

    @Test
    void listaNaOrdemDeCadastroSemExporAColecaoInterna() {
        VendedorRepository repository = new VendedorRepository();
        repository.salvar(new Vendedor("V002", "Beatriz", "11122233344"));
        repository.salvar(new Vendedor("V001", "Carlos", "98765432100"));

        List<Vendedor> lista = repository.listarTodos();
        lista.clear();

        assertEquals(List.of("V002", "V001"),
                repository.listarTodos().stream().map(Vendedor::getCodigo).toList());
    }

    @Test
    void salvarChamaAGravacaoLigadaEDevolveOResultado() {
        VendedorRepository repository = new VendedorRepository();
        ResultadoGravacao falha = ResultadoGravacao.falha("Disco cheio");
        repository.aoSalvar(() -> falha);

        assertSame(falha, repository.salvar(new Vendedor("V001", "Carlos", "98765432100")));
        assertTrue(repository.existePorCodigo("V001"), "fica na memoria mesmo com a falha");
    }
}
