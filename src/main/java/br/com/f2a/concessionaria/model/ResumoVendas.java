package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.util.List;

/** Resultado consolidado de uma consulta de vendas. */
public final class ResumoVendas {

    private final Venda venda;

    public ResumoVendas(List<Venda> vendas) {
        this.venda = vendas.isEmpty() ? null : vendas.get(0);
    }

    public int getQuantidadeVendas() {
        return venda == null ? 0 : 1;
    }

    public BigDecimal getTotalVendido() {
        return venda == null ? BigDecimal.ZERO : venda.getValor();
    }
}
