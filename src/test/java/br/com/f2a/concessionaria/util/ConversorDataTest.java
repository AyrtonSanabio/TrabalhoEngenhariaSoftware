package br.com.f2a.concessionaria.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ConversorDataTest {

    @Test
    void deveConverterDataNoFormatoBrasileiro() {
        assertEquals(LocalDate.of(2026, 10, 15), ConversorData.converter("15/10/2026", "Data"));
        assertEquals(LocalDate.of(2026, 10, 15), ConversorData.converter("  15/10/2026 ", "Data"));
    }

    @Test
    void campoVazioSignificaNaoInformado() {
        assertNull(ConversorData.converter(null, "Data"));
        assertNull(ConversorData.converter("", "Data"));
        assertNull(ConversorData.converter("   ", "Data"));
    }

    @Test
    void deveRecusarFormatoErradoCitandoOCampo() {
        for (String texto : new String[] {"1/2/2026", "2026-02-01", "15-10-2026", "abc"}) {
            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> ConversorData.converter(texto, "Data inicial"), texto);
            assertEquals("Data inicial: use o formato dd/mm/aaaa.", erro.getMessage());
        }
    }

    @Test
    void deveRecusarDataQueNaoExisteSemCorrigirSozinho() {
        for (String texto : new String[] {"31/02/2026", "29/02/2026", "31/04/2026", "00/01/2026"}) {
            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> ConversorData.converter(texto, "Data"), texto);
            assertTrue(erro.getMessage().contains("data inválida"), erro.getMessage());
        }
        // Ano bissexto: 29 de fevereiro existe.
        assertEquals(LocalDate.of(2024, 2, 29), ConversorData.converter("29/02/2024", "Data"));
    }

    @Test
    void deveFormatarComZerosEAceitarNulo() {
        assertEquals("05/01/2026", ConversorData.formatar(LocalDate.of(2026, 1, 5)));
        assertEquals("", ConversorData.formatar(null));
    }
}
