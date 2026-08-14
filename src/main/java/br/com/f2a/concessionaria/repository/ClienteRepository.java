package br.com.f2a.concessionaria.repository;

import br.com.f2a.concessionaria.model.Cliente;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClienteRepository {

    private final Map<String, Cliente> clientesPorCpf = new LinkedHashMap<>();

    /**
     * Salva o cliente usando o CPF como identificador único.
     */
    public void salvar(Cliente cliente) {
        clientesPorCpf.put(cliente.getCpf(), cliente);
    }

    public boolean existePorCpf(String cpf) {
        return clientesPorCpf.containsKey(cpf);
    }

    public Cliente buscarPorCpf(String cpf) {
        return clientesPorCpf.get(cpf);
    }

    /**
     * Retorna uma cópia para proteger o armazenamento interno.
     */
    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientesPorCpf.values());
    }
}
