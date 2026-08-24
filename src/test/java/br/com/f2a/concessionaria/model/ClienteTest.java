package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ClienteTest {

    @Test
    void deveCriarClienteComDadosObrigatorios() {
        Cliente cliente = new Cliente("  Ana Silva  ", " 12345678900 ");

        assertEquals("Ana Silva", cliente.getNome());
        assertEquals("12345678900", cliente.getCpf());
        assertNull(cliente.getTelefone());
        assertNull(cliente.getEmail());
    }

    @Test
    void deveRejeitarNomeAusente() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("   ", "12345678900"));
    }

    @Test
    void deveRejeitarCpfAusente() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Ana Silva", null));
    }

    @Test
    void deveAceitarDadosOpcionais() {
        Cliente cliente = new Cliente("Ana Silva", "12345678900");

        cliente.setTelefone(" 11999999999 ");
        cliente.setEmail(" ana@example.com ");

        assertEquals("11999999999", cliente.getTelefone());
        assertEquals("ana@example.com", cliente.getEmail());
    }
}
