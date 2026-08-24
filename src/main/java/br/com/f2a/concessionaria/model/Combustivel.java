package br.com.f2a.concessionaria.model;

/**
 * Tipos de combustivel aceitos no cadastro de veiculos.
 * Mesma ideia do StatusVeiculo usei enum pois so vai existir esses tipos
 */
public enum Combustivel {

    // Cada valor recebe entre parênteses o texto que sera exibido ao usuario.
    FLEX("Flex"),
    GASOLINA("Gasolina"),
    ETANOL("Etanol"),
    DIESEL("Diesel"),
    ELETRICO("Elétrico"),
    HIBRIDO("Híbrido");

    // Campo privado e imutavel, preenchido uma unica vez pelo construtor.
    private final String descricao;

    // Construtor executado na criaçao de cada valor listado acima.
    Combustivel(String descricao) {
        this.descricao = descricao;
    }

    // Permite ler a descriçao de fora da classe, ja que o campo e private.
    public String getDescricao() {
        return descricao;
    }
}
