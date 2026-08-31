package br.com.f2a.concessionaria.controller;

import java.util.List;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.repository.ClienteRepository;


public class ClienteController {

    private final ClienteRepository repository;

    public ClienteController(ClienteRepository repository) {
        this.repository = repository;
    }

    public Cliente buscarClientePorCpf(String cpf) {

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("Informe o CPF.");
    }

        return repository.buscarPorCpf(cpf);
    }

    public List<Cliente> listarClientes() {
        return repository.listarTodos();
    }
}