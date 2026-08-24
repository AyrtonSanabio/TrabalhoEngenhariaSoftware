package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.Cliente;

class ClienteRepositoryTest {

    @Test
    void deveSalvarBuscarEListarCliente() {
        ClienteRepository repository = new ClienteRepository();
        Cliente cliente = new Cliente("Ana Silva", "12345678900");

        repository.salvar(cliente);

        assertSame(cliente, repository.buscarPorCpf(" 12345678900 "));
        assertEquals(List.of(cliente), repository.listarTodos());
    }

    @Test
    void deveRejeitarCpfDuplicadoSemSubstituirClienteOriginal() {
        ClienteRepository repository = new ClienteRepository();
        Cliente original = new Cliente("Ana Silva", "12345678900");
        Cliente duplicado = new Cliente("Outra Pessoa", "12345678900");
        repository.salvar(original);

        assertThrows(IllegalArgumentException.class,
                () -> repository.salvar(duplicado));
        assertSame(original, repository.buscarPorCpf("12345678900"));
        assertEquals(1, repository.listarTodos().size());
    }

    @Test
    void deveRetornarNuloParaCpfInexistente() {
        ClienteRepository repository = new ClienteRepository();

        assertNull(repository.buscarPorCpf("00000000000"));
        assertNull(repository.buscarPorCpf(null));
    }

    @Test
    void deveProtegerFonteDeDadosAoListar() {
        ClienteRepository repository = new ClienteRepository();
        repository.salvar(new Cliente("Ana Silva", "12345678900"));

        List<Cliente> copia = repository.listarTodos();
        copia.clear();

        assertEquals(1, repository.listarTodos().size());
    }
}
