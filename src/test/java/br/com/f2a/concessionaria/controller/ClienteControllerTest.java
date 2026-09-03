package br.com.f2a.concessionaria.controller;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.repository.ClienteRepository;

class ClienteControllerTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void deveRejeitarNomeObrigatorio(String nome) {
        ClienteController controller = new ClienteController(new ClienteRepository());
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrarCliente(nome, "12345678900", null, null));
        assertEquals("Informe o nome.", erro.getMessage());
        assertEquals(0, controller.listarClientes().size());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "...", " - . "})
    void deveRejeitarCpfObrigatorioNoCadastroENaBusca(String cpf) {
        ClienteController controller = new ClienteController(new ClienteRepository());
        IllegalArgumentException cadastro = assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrarCliente("Ana", cpf, null, null));
        IllegalArgumentException busca = assertThrows(IllegalArgumentException.class,
                () -> controller.buscarClientePorCpf(cpf));
        assertEquals("Informe o CPF.", cadastro.getMessage());
        assertEquals("Informe o CPF.", busca.getMessage());
        assertEquals(0, controller.listarClientes().size());
    }

    @Test
    void deveAceitarContatosOpcionaisEListarNaOrdemDoCadastro() {
        ClienteController controller = new ClienteController(new ClienteRepository());
        controller.cadastrarCliente(" Ana ", "12345678900", null, null);
        controller.cadastrarCliente("Maria", "98765432100", " ", "");
        List<Cliente> clientes = controller.listarClientes();
        assertEquals(List.of("Ana", "Maria"),
                clientes.stream().map(Cliente::getNome).toList());
        for (Cliente cliente : clientes) {
            assertNull(cliente.getTelefone());
            assertNull(cliente.getEmail());
        }
        clientes.clear();
        assertEquals(2, controller.listarClientes().size());
    }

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

    @Test
    void deveCadastrarEBuscarClienteComCpfNormalizado() {
        ClienteRepository repository = new ClienteRepository();
        ClienteController controller = new ClienteController(repository);

        controller.cadastrarCliente(
            "Ana",
            "123.456.789-00",
            "31999999999",
            "ana@email.com"
        );

        Cliente cliente = controller.buscarClientePorCpf("12345678900");

        assertNotNull(cliente);
        assertEquals("Ana", cliente.getNome());
        assertEquals("12345678900", cliente.getCpf());
        assertEquals("31999999999", cliente.getTelefone());
        assertEquals("ana@email.com", cliente.getEmail());
        Cliente encontrado = controller.buscarClientePorCpf("123.456.789-00");
        assertSame(cliente, encontrado);
    }

    @Test
    void deveRejeitarCpfDuplicadoComFormatosDiferentes() {
        ClienteRepository repository = new ClienteRepository();
        ClienteController controller = new ClienteController(repository);

        controller.cadastrarCliente(
            "Ana", "12345678900", null, null
        );

        assertThrows(IllegalArgumentException.class, () -> {
            controller.cadastrarCliente(
                "Maria", "123.456.789-00", null, null
            );
        });

        assertEquals(1, controller.listarClientes().size());
    }

    @Test
    void deveRejeitarCadastroComNomeVazio() {
        ClienteController controller =
            new ClienteController(new ClienteRepository());

        IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> controller.cadastrarCliente(
                "   ", "12345678900", null, null
            )
        );

        assertEquals("Informe o nome.", erro.getMessage());
        assertEquals(0, controller.listarClientes().size());
    }
}
