package br.com.f2a.concessionaria.service;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.repository.ClienteRepository;

import java.util.Collections;
import java.util.List;

public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    /**
     * Valida os dados e impede que dois clientes usem o mesmo CPF.
     */
    public Cliente cadastrar(String nome, String cpf, String telefone) {
        Cliente cliente = new Cliente(nome, cpf, telefone);

        if (repository.existePorCpf(cliente.getCpf())) {
            throw new IllegalArgumentException(
                    "Já existe um cliente com o CPF " + cliente.getCpf() + ".");
        }

        repository.salvar(cliente);
        return cliente;
    }

    public List<Cliente> listarTodos() {
        return repository.listarTodos();
    }

    /**
     * Busca o CPF exato e devolve uma lista vazia quando ele não existe.
     */
    public List<Cliente> buscarPorCpf(String cpf) {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        Cliente cliente = repository.buscarPorCpf(cpfNormalizado);

        if (cliente == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(cliente);
    }

    /**
     * Obtém um cliente para operações que exigem que ele exista.
     */
    public Cliente obterPorCpf(String cpf) {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        Cliente cliente = repository.buscarPorCpf(cpfNormalizado);

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Nenhum cliente encontrado com o CPF " + cpfNormalizado + ".");
        }

        return cliente;
    }
}
