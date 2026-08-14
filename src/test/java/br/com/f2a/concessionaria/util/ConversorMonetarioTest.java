package br.com.f2a.concessionaria.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConversorMonetarioTest {

    @ParameterizedTest
    @CsvSource({
            "45000, 45000",
            "'45000,00', 45000.00",
            "45000.00, 45000.00",
            "'45.000,00', 45000.00",
            "'R$ 45.000,00', 45000.00",
            "'45,000.00', 45000.00"
    })
    void deveConverterFormatosMonetariosAceitos(String entrada, String esperado) {
        BigDecimal resultado = ConversorMonetario.converter(entrada);

        assertEquals(0, resultado.compareTo(new BigDecimal(esperado)));
    }

    @Test
    void deveRejeitarValorMalformado() {
        assertThrows(NumberFormatException.class,
                () -> ConversorMonetario.converter("45.000.00"));
    }
}
