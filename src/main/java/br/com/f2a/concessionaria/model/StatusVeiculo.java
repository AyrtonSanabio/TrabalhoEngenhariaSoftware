
package br.com.f2a.concessionaria.model;

/**
 * Situação do veículo dentro do estoque da concessionária.
 * Usei enum pois aqui os carros so podem estar em uma das quatro condiçoes
 **/

public enum StatusVeiculo {

    
    DISPONIVEL("Disponível"),
    RESERVADO("Reservado"),
    VENDIDO("Vendido"),
    EM_MANUTENCAO("Em manutenção");

    private final String descricao;

    StatusVeiculo(String descricao) {
        this.descricao = descricao;
    }

    // Permite ler a descrição de fora da classe, já que o campo e private.
    public String getDescricao() {
        return descricao;
    }
}
