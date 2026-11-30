package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado da consulta de comissao de um vendedor.
 *
 * Junta as vendas consideradas e os totais calculados a partir delas. Os
 * calculos usam os metodos do proprio Vendedor, entao a regra de comissao
 * continua num lugar so.
 */
public final class ResumoComissao {

    private final Vendedor vendedor;
    private final List<Venda> vendas;
    private final BigDecimal totalVendido;
    private final BigDecimal totalComissao;
    private final BigDecimal salarioFinal;

    public ResumoComissao(Vendedor vendedor, List<Venda> vendas) {
        if (vendedor == null) {
            throw new IllegalArgumentException("Vendedor não informado.");
        }

        this.vendedor = vendedor;
        this.vendas = List.copyOf(vendas);

        BigDecimal soma = BigDecimal.ZERO;
        BigDecimal somaComissoes = BigDecimal.ZERO;
        for (Venda venda : this.vendas) {
            soma = soma.add(venda.getValor());
            somaComissoes = somaComissoes.add(venda.getValorComissao());
        }
        this.totalVendido = soma;
        this.totalComissao = somaComissoes;
        this.salarioFinal = vendedor.getSalarioFixo().add(somaComissoes);
    }

    /** Comissao de uma venda especifica, para mostrar linha a linha. */
    public BigDecimal comissaoDa(Venda venda) {
        return venda.getValorComissao();
    }

    public Vendedor getVendedor() {
        return vendedor;
    }

    public List<Venda> getVendas() {
        return vendas;
    }

    public int getQuantidadeVendas() {
        return vendas.size();
    }

    public BigDecimal getTotalVendido() {
        return totalVendido;
    }

    public BigDecimal getTotalComissao() {
        return totalComissao;
    }

    public BigDecimal getSalarioFinal() {
        return salarioFinal;
    }
}
