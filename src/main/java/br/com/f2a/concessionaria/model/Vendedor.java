package br.com.f2a.concessionaria.model;

import java.util.Locale;

public class Vendedor {

    private final String codigo;
    private final String nome;

    /**
     * Cria um vendedor identificado por um código único.
     */
    public Vendedor(String codigo, String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        this.codigo = normalizarCodigo(codigo);
        this.nome = nome.trim();
    }

    public static String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("O código é obrigatório.");
        }

        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }
}
