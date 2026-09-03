package br.com.f2a.concessionaria.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class CpfNormalizadoTest {
    @ParameterizedTest
    @ValueSource(strings = {"12345678900", "123.456.789-00", " 123.456.789-00 ", "123 456 789 00"})
    void deveRemoverFormatacao(String cpf) {
        assertEquals("12345678900", CpfNormalizado.normalizar(cpf));
    }

    @Test
    void deveRetornarVazioQuandoHouverSomenteFormatacao() {
        assertEquals("", CpfNormalizado.normalizar(" . - "));
    }
}
