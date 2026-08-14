package br.com.f2a.concessionaria.util;

import java.math.BigDecimal;

public final class ConversorMonetario {

    private ConversorMonetario() {
    }

    /**
     * Converte valores simples ou formatados nos padrões brasileiro e internacional.
     */
    public static BigDecimal converter(String valor) {
        if (valor == null) {
            throw new NumberFormatException("Valor monetário não informado.");
        }

        String normalizado = valor.trim()
                .replace("\u00A0", "")
                .replace(" ", "");

        if (normalizado.startsWith("R$")) {
            normalizado = normalizado.substring(2);
        }

        int ultimaVirgula = normalizado.lastIndexOf(',');
        int ultimoPonto = normalizado.lastIndexOf('.');

        if (ultimaVirgula >= 0 && ultimoPonto >= 0) {
            if (ultimaVirgula > ultimoPonto) {
                normalizado = normalizado.replace(".", "").replace(',', '.');
            } else {
                normalizado = normalizado.replace(",", "");
            }
        } else if (ultimaVirgula >= 0) {
            normalizado = normalizado.replace(',', '.');
        }

        return new BigDecimal(normalizado);
    }
}
