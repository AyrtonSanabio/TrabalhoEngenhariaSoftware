package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.repository.ClienteRepository;

class ClienteControllerTest {

    @Test
    void deveListarClientesCadastrados() {
        ClienteRepository repository = new ClienteRepository();
        ClienteController controller = new ClienteController(repository);
        Cliente cliente = new Cliente("Ana Silva", "12345678900");
        repository.salvar(cliente);

        assertEquals(List.of(cliente), controller.listarClientes());
    }

    @Test
    void deveBuscarClientePeloCpf() {
        ClienteRepository repository = new ClienteRepository();
        ClienteController controller = new ClienteController(repository);
        Cliente cliente = new Cliente("Ana Silva", "12345678900");
        repository.salvar(cliente);

        assertSame(cliente, controller.buscarClientePorCpf(" 12345678900 "));
    }

    @Test
    void deveRetornarNuloQuandoClienteNaoForEncontrado() {
        ClienteController controller = new ClienteController(new ClienteRepository());

        assertNull(controller.buscarClientePorCpf("00000000000"));
    }

    @Test
    void deveRejeitarCpfVazio() {
        ClienteController controller = new ClienteController(new ClienteRepository());

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> controller.buscarClientePorCpf("  "));
        assertEquals("Informe o CPF.", erro.getMessage());
    }
}
