package br.com.f2a.concessionaria.model;

public class Cliente {

    private final String nome;
    private final String cpf;
    private final String telefone;

    /**
     * Cria um cliente com os dados mínimos necessários para uma venda.
     */
    public Cliente(String nome, String cpf, String telefone) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        if (telefone == null || telefone.trim().isEmpty()) {
            throw new IllegalArgumentException("O telefone é obrigatório.");
        }

        this.nome = nome.trim();
        this.cpf = normalizarCpf(cpf);
        this.telefone = telefone.trim();
    }

    /**
     * Remove a formatação do CPF e exige exatamente 11 dígitos.
     */
    public static String normalizarCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("O CPF é obrigatório.");
        }

        String cpfNormalizado = cpf.trim()
                .replace(".", "")
                .replace("-", "");

        if (!cpfNormalizado.matches("\\d{11}")) {
            throw new IllegalArgumentException("O CPF deve conter 11 dígitos.");
        }

        return cpfNormalizado;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getTelefone() {
        return telefone;
    }
}
