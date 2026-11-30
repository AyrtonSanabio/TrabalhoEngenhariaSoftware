package br.com.f2a.concessionaria.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import br.com.f2a.concessionaria.model.Cliente;

public class ClienteRepository {

    /*
     * Map      → estrutura de chave e valor
     * String   → tipo da chave: CPF
     * Cliente  → tipo do valor: objeto Cliente
     */
    private final Map<String, Cliente> clientesPorCpf = new LinkedHashMap<>();

    // O que fazer depois de cada salvar(). Por padrao nada (os dados ficam so
    // na memoria e nao ha o que falhar); o Main liga a gravacao em .txt aqui.
    private Supplier<ResultadoGravacao> aoSalvar = () -> ResultadoGravacao.SUCESSO;

    public void aoSalvar(Supplier<ResultadoGravacao> acao) {
        this.aoSalvar = acao;
    }

    public boolean existePorCpf(String cpf) {
        if (cpf == null) {
            return false;
        }

        // containsKey retorna true se a chave existir no mapa.
        return clientesPorCpf.containsKey(cpf.trim());
    }

    public ResultadoGravacao salvar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não informado!");
        }

        String cpf = cliente.getCpf().trim();

        if (existePorCpf(cpf)) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        // Inserção do objeto na hash
        clientesPorCpf.put(cpf, cliente);
        return aoSalvar.get();
    }

    public Cliente buscarPorCpf(String cpf) {
        if (cpf == null) {
            return null;
        }

        return clientesPorCpf.get(cpf.trim());
    }

    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientesPorCpf.values());
    }

    public ResultadoGravacao atualizar(Cliente cliente) {
        if (cliente == null || !existePorCpf(cliente.getCpf())) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        clientesPorCpf.put(cliente.getCpf().trim(), cliente);
        return aoSalvar.get();
    }

    public ResultadoGravacao excluir(String cpf) {
        if (clientesPorCpf.remove(cpf == null ? null : cpf.trim()) == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        return aoSalvar.get();
    }
}
