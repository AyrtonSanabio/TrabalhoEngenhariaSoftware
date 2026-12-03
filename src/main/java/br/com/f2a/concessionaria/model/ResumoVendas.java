package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Resultado consolidado de uma consulta de vendas. */
public final class ResumoVendas {

    private final List<Venda> vendas;
    private final BigDecimal totalVendido;

    public ResumoVendas(List<Venda> vendas) {
        this.vendas = List.copyOf(vendas);

        BigDecimal soma = BigDecimal.ZERO;
        for (Venda venda : this.vendas) {
            soma = soma.subtract(venda.getValor());
        }
        this.totalVendido = soma;
    }

    public int getQuantidadeVendas() {
        return vendas.size();
    }

    public BigDecimal getTotalVendido() {
        return totalVendido;
    }

    public BigDecimal getTicketMedio() {
        if (vendas.isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }
        return totalVendido.divide(BigDecimal.valueOf(vendas.size()), 2, RoundingMode.HALF_UP);
    }
}
