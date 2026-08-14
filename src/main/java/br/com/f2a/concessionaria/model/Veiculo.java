package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.time.Year;

public class Veiculo {

    private static final int ANO_MINIMO = 1886;

    private final String placa;
    private final String marca;
    private final String modelo;
    private final int ano;
    private final BigDecimal preco;
    private boolean disponivel;

    /**
     * Cria um veículo novo como disponível para venda.
     */
    public Veiculo(String placa, String marca, String modelo, int ano, BigDecimal preco) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("A placa é obrigatória.");
        }

        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("A marca é obrigatória.");
        }

        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("O modelo é obrigatório.");
        }

        int anoMaximo = Year.now().getValue() + 1;
        if (ano < ANO_MINIMO || ano > anoMaximo) {
            throw new IllegalArgumentException(
                    "O ano deve estar entre " + ANO_MINIMO + " e " + anoMaximo + ".");
        }

        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }

        this.placa = placa.trim();
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.ano = ano;
        this.preco = preco;
        this.disponivel = true;
    }

    /** Retorna a placa que identifica o veículo. */
    public String getPlaca() {
        return placa;
    }

    /** Retorna a marca do veículo. */
    public String getMarca() {
        return marca;
    }

    /** Retorna o modelo do veículo. */
    public String getModelo() {
        return modelo;
    }

    /** Retorna o ano de fabricação ou modelo informado no cadastro. */
    public int getAno() {
        return ano;
    }

    /** Retorna o preço usando BigDecimal para evitar erros com valores monetários. */
    public BigDecimal getPreco() {
        return preco;
    }

    /** Informa se o veículo ainda está disponível para venda. */
    public boolean isDisponivel() {
        return disponivel;
    }

    /**
     * Encerra a disponibilidade do veículo e impede uma segunda venda.
     */
    public void marcarComoVendido() {
        if (!disponivel) {
            throw new IllegalStateException("O veículo já foi vendido.");
        }

        disponivel = false;
    }
}
