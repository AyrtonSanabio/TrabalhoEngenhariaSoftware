package br.com.f2a.concessionaria.repository.jdbc;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DinheiroBancoTest {
    @ParameterizedTest
    @ValueSource(strings={"0.001", "92233720368547758.08", "99999999999999999999999999999"})
    void valorIncompativelComBancoViraErroDeValidacao(String valor) {
        var erro = assertThrows(IllegalArgumentException.class,
                () -> DinheiroBanco.paraCentavos(new BigDecimal(valor)));
        assertTrue(erro.getMessage().contains("Valor monetário"));
    }

    @ParameterizedTest
    @ValueSource(strings={"0.00", "0.01", "1234.56", "92233720368547758.07"})
    void preservaCentavosInclusiveNoMaiorValorRepresentavel(String texto) {
        BigDecimal valor = new BigDecimal(texto);
        assertEquals(valor, DinheiroBanco.deCentavos(DinheiroBanco.paraCentavos(valor)));
    }

    @Test
    void recusaNuloComoErroDeValidacao() {
        assertThrows(IllegalArgumentException.class, () -> DinheiroBanco.paraCentavos(null));
    }
}
