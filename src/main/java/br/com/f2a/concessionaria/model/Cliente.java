package br.com.f2a.concessionaria.model;

public class Cliente {

    // Dados obrigatórios
    private String nome;
    private String cpf;

    // Dados opcionais
    private String telefone;
    private String email;


    /**
     * Cria um cliente com os dados obrigatórios.
     */
    public Cliente(String nome, String cpf) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório.");
        }

        this.nome = nome.trim();
        this.cpf = cpf.trim();
    }


    // Funções getters
    public String getNome() {
        return this.nome;
    }

    public String getCpf() {
        return this.cpf;
    }

    public String getTelefone() {
        return this.telefone;
    }

    public String getEmail() {
        return this.email;
    }

    // Funções Setters

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        this.nome = nome.trim();
    }

    // Como telefone e e-mail são opcionais, entradas em branco permanecem nulas.
    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            this.telefone = null;
            return;
        }

        this.telefone = telefone.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            this.email = null;
            return;
        }

        this.email = email.trim();
    }
}
