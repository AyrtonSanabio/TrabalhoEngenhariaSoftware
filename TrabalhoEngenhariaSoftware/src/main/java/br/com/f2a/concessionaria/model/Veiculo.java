package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;

public class Veiculo {

    private String placa;
    private String marca;
    private String modelo;
    private int ano;
    private BigDecimal preco;
    private boolean disponivel;

    public Veiculo(String placa, String marca, String modelo, int ano, BigDecimal preco) {
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.preco = preco;
        this.disponivel = true;
    }

    public String getPlaca() {
        return placa;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAno() {
        return ano;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public boolean isDisponivel() {
        return disponivel;
    }
}
