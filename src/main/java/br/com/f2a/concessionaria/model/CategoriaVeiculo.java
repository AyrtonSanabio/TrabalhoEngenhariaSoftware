package br.com.f2a.concessionaria.model;

/**
 * Categoria comercial do veiculo, usada nas consultas de estoque.
 * Vai facilitar a filtragem para mostrar todos SUV da concessonaria por exemplo
 * Usei enum pois as categorias sempre sera uma dessas
 */
public enum CategoriaVeiculo {

    HATCH("Hatch"),
    SEDA("Sedã"),
    SUV("SUV"),
    PICAPE("Picape"),
    UTILITARIO("Utilitário"),
    MOTOCICLETA("Motocicleta");

    // Texto de exibição, separado do nome técnico da constante.
    private final String descricao;

    // Construtor: roda uma vez para cada categoria listada acima.
    CategoriaVeiculo(String descricao) {
        this.descricao = descricao;
    }

    // Permite ler a descrição de fora da classe, já que o campo e private.
    public String getDescricao() {
        return descricao;
    }
}
