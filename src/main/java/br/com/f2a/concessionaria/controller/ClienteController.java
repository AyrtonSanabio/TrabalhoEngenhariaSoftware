package br.com.f2a.concessionaria.controller;

import java.util.List;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.util.CpfNormalizado;


public class ClienteController {

    private final ClienteRepository repository;

    public ClienteController(ClienteRepository repository) {
        this.repository = repository;
    }

    public Cliente buscarClientePorCpf(String cpf) {

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("Informe o CPF.");
        }

        String cpfNormalizado = CpfNormalizado.normalizar(cpf);

        if (cpfNormalizado.isBlank()) {
            throw new IllegalArgumentException("Informe o CPF.");
        }

        return repository.buscarPorCpf(cpfNormalizado);

    }

    public List<Cliente> listarClientes() {
        return repository.listarTodos();
    }

    /**
     * Cadastra o cliente na memoria e devolve se ele tambem chegou ao arquivo,
     * para a tela nao anunciar como salvo algo que so esta na memoria.
     */
    public ResultadoGravacao cadastrarCliente(String nome, String cpf, String telefone, String email){
        
        
        // Verificar os campos obrigatórios.
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Informe o nome.");
        }

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("Informe o CPF.");
        }

        // Sem "new": normalizar() é um método static.
        String cpfNormalizado = CpfNormalizado.normalizar(cpf);

        if (cpfNormalizado.isBlank()) {
            throw new IllegalArgumentException("Informe o CPF.");
        }

        Cliente novoCliente = new Cliente(nome, cpfNormalizado);

        // Preencher os dados opcionais.
        novoCliente.setTelefone(telefone);
        novoCliente.setEmail(email);

        //  Salvar no repository
        return repository.salvar(novoCliente);
    }

}



