package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.repository.ClienteRepository;

class ClienteManutencaoTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "...", " - . "})
    void excluirSemCpfInformaValidacaoSemAlterarCadastros(String cpf) {
        ClienteController controller = new ClienteController(new ClienteRepository());
        controller.cadastrarCliente("Ana", "11111111111", null, null);
        var erro = assertThrows(IllegalArgumentException.class, () -> controller.excluirCliente(cpf));
        assertEquals("Informe o CPF.", erro.getMessage());
        assertEquals(1, controller.listarClientes().size());
    }

    @Test
    void editarEExcluirUsamCpfNormalizadoEPreservamIdentificador() {
        ClienteController controller = new ClienteController(new ClienteRepository());
        controller.cadastrarCliente("Ana", "11111111111", null, null);
        controller.atualizarCliente("111.111.111-11", " Ana Souza ", " 31999999999 ", " ana@example.com ");
        Cliente atualizado = controller.buscarClientePorCpf("11111111111");
        assertEquals("11111111111", atualizado.getCpf());
        assertEquals("Ana Souza", atualizado.getNome());
        assertEquals("31999999999", atualizado.getTelefone());
        assertEquals("ana@example.com", atualizado.getEmail());
        controller.excluirCliente("111.111.111-11");
        assertTrue(controller.listarClientes().isEmpty());
    }

    @Test
    void editarClienteInexistenteNaoCriaCadastro() {
        ClienteController controller = new ClienteController(new ClienteRepository());
        var erro = assertThrows(IllegalArgumentException.class,
                () -> controller.atualizarCliente("11111111111", "Ana", null, null));
        assertEquals("Cliente não encontrado.", erro.getMessage());
        assertTrue(controller.listarClientes().isEmpty());
    }
}
