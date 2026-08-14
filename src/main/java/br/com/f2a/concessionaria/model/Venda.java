package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Venda {

    private final Cliente cliente;
    private final Veiculo veiculo;
    private final Vendedor vendedor;
    private final BigDecimal valor;
    private final LocalDate data;

    /**
     * Registra os dados que não podem faltar em uma venda concluída.
     */
    public Venda(
            Cliente cliente,
            Veiculo veiculo,
            Vendedor vendedor,
            BigDecimal valor,
            LocalDate data) {
        if (cliente == null) {
            throw new IllegalArgumentException("O cliente é obrigatório.");
        }

        if (veiculo == null) {
            throw new IllegalArgumentException("O veículo é obrigatório.");
        }

        if (vendedor == null) {
            throw new IllegalArgumentException("O vendedor é obrigatório.");
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da venda deve ser maior que zero.");
        }

        if (data == null) {
            throw new IllegalArgumentException("A data da venda é obrigatória.");
        }

        if (data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da venda não pode estar no futuro.");
        }

        this.cliente = cliente;
        this.veiculo = veiculo;
        this.vendedor = vendedor;
        this.valor = valor;
        this.data = data;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public Vendedor getVendedor() {
        return vendedor;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }
}
