package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Venda concluida de um veiculo para um cliente por um vendedor.
 */
public class Venda {

    private final Cliente cliente;
    private final Veiculo veiculo;
    private final Vendedor vendedor;
    private final BigDecimal valor;
    private final LocalDate data;

    /**
     * Registra uma venda e retira o veiculo do estoque.
     */
    public Venda(Cliente cliente, Veiculo veiculo, Vendedor vendedor,
                 BigDecimal valor, LocalDate data) {
        this.cliente = Objects.requireNonNull(cliente, "Cliente é obrigatório.");
        this.veiculo = Objects.requireNonNull(veiculo, "Veículo é obrigatório.");
        this.vendedor = Objects.requireNonNull(vendedor, "Vendedor é obrigatório.");

        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor da venda deve ser maior que zero.");
        }
        this.valor = valor;

        this.data = Objects.requireNonNull(data, "Data da venda é obrigatória.");
        veiculo.marcarComoVendido();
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