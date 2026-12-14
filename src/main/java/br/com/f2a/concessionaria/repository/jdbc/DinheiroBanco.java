package br.com.f2a.concessionaria.repository.jdbc;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class DinheiroBanco {

    private DinheiroBanco() {
    }

    static long paraCentavos(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Valor monetário não informado.");
        }
        try {
            return valor.setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).longValueExact();
        } catch (ArithmeticException erro) {
            throw new IllegalArgumentException(
                    "Valor monetário deve ter até duas casas decimais e caber no limite do banco.", erro);
        }
    }

    static BigDecimal deCentavos(long centavos) {
        return BigDecimal.valueOf(centavos, 2);
    }
}
