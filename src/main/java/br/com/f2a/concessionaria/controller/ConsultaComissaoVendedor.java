package br.com.f2a.concessionaria.controller;

import java.time.LocalDate;

import br.com.f2a.concessionaria.model.ResumoComissao;

/** A implementacao deve validar codigo e senha antes de devolver a propria comissao. */
@FunctionalInterface
public interface ConsultaComissaoVendedor {
    ResumoComissao consultar(String codigo, char[] senha, LocalDate inicio, LocalDate fim);

    static ConsultaComissaoVendedor indisponivel() {
        return (codigo, senha, inicio, fim) -> {
            throw new IllegalStateException("Consulta de comissão indisponível. Procure a administração.");
        };
    }
}
