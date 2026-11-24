package br.com.f2a.concessionaria.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NormalizadorTextoTest {

    @Test
    void deveTirarEspacosEPassarParaMaiusculas() {
        assertEquals("ABC123", NormalizadorTexto.normalizar("  abc 123 "));
        assertEquals("9BWZZZ377VT004251", NormalizadorTexto.normalizar("9bw zzz377 vt004251"));
    }

    @Test
    void nuloContinuaNulo() {
        assertNull(NormalizadorTexto.normalizar(null));
    }

    @Test
    void deveCompararIgnorandoMaiusculasEEspacos() {
        assertTrue(NormalizadorTexto.saoIguais("abc 1234", "ABC1234"));
        assertTrue(NormalizadorTexto.saoIguais(" v001", "V001 "));
        assertFalse(NormalizadorTexto.saoIguais("ABC1234", "ABC1235"));
    }

    /** Dois carros 0 km sem placa nao podem contar como placa duplicada. */
    @Test
    void doisNulosSaoDiferentes() {
        assertFalse(NormalizadorTexto.saoIguais(null, null));
        assertFalse(NormalizadorTexto.saoIguais("ABC1234", null));
        assertFalse(NormalizadorTexto.saoIguais(null, "ABC1234"));
    }

    @Test
    void deveDetectarCampoVazio() {
        assertTrue(NormalizadorTexto.estaVazio(null));
        assertTrue(NormalizadorTexto.estaVazio(""));
        assertTrue(NormalizadorTexto.estaVazio("   "));
        assertFalse(NormalizadorTexto.estaVazio("a"));
        assertFalse(NormalizadorTexto.estaVazio(" a "));
    }
}
