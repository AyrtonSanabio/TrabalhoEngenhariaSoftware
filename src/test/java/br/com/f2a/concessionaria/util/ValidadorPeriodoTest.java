package br.com.f2a.concessionaria.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ValidadorPeriodoTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 1, 1);
    private static final LocalDate FIM = LocalDate.of(2026, 1, 31);

    @Test
    void periodoValidoPassa() {
        assertDoesNotThrow(() -> ValidadorPeriodo.validar(INICIO, FIM));
        assertTrue(ValidadorPeriodo.ehValido(INICIO, FIM));
    }

    @Test
    void periodoDeUmDiaEValido() {
        assertDoesNotThrow(() -> ValidadorPeriodo.validar(INICIO, INICIO));
        assertTrue(ValidadorPeriodo.ehValido(LocalDate.now(), LocalDate.now()));
    }

    @Test
    void deveExigirAsDuasDatas() {
        assertEquals("Informe a data inicial.", mensagem(null, FIM));
        assertEquals("Informe a data final.", mensagem(INICIO, null));
        assertFalse(ValidadorPeriodo.ehValido(null, null));
    }

    @Test
    void inicioNaoPodeSerDepoisDoFim() {
        assertEquals("A data inicial não pode ser maior que a final.",
                mensagem(LocalDate.of(2026, 2, 10), LocalDate.of(2026, 2, 1)));
        assertFalse(ValidadorPeriodo.ehValido(FIM, INICIO));
    }

    /** Usa a data de hoje, e nao uma data fixa, para o teste nao vencer. */
    @Test
    void periodoNaoPodeTerminarNoFuturo() {
        LocalDate amanha = LocalDate.now().plusDays(1);

        assertEquals("O período não pode terminar no futuro.", mensagem(INICIO, amanha));
        assertFalse(ValidadorPeriodo.ehValido(INICIO, amanha));
    }

    private static String mensagem(LocalDate inicio, LocalDate fim) {
        return assertThrows(IllegalArgumentException.class,
                () -> ValidadorPeriodo.validar(inicio, fim)).getMessage();
    }
}
