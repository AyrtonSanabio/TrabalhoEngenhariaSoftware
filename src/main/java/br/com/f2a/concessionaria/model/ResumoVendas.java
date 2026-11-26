package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.util.List;

/** Resultado consolidado de uma consulta de vendas. */
public final class ResumoVendas {

    public ResumoVendas(List<Venda> vendas) {
    }

    public int getQuantidadeVendas() {
        return 0;
    }

    public BigDecimal getTotalVendido() {
        return BigDecimal.ZERO;
    }
}
