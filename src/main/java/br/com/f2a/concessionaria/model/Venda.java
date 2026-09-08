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
        validarDados(cliente, veiculo, vendedor, valor, data);

        this.cliente = cliente;
        this.veiculo = veiculo;
        this.vendedor = vendedor;
        this.valor = valor;
        this.data = data;
        veiculo.marcarComoVendido();
    }

    private static void validarDados(Cliente cliente, Veiculo veiculo,
                                     Vendedor vendedor, BigDecimal valor,
                                     LocalDate data) {
        Objects.requireNonNull(cliente, "Cliente é obrigatório.");
        Objects.requireNonNull(veiculo, "Veículo é obrigatório.");
        Objects.requireNonNull(vendedor, "Vendedor é obrigatório.");

        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor da venda deve ser maior que zero.");
        }

        Objects.requireNonNull(data, "Data da venda é obrigatória.");
        if (data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data da venda não pode ser futura.");
        }

        if (!veiculo.estaDisponivel()) {
            throw new IllegalStateException("Veículo não está disponível para venda.");
        }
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