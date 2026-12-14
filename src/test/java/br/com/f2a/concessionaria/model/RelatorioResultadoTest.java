package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class RelatorioResultadoTest {
    private final RelatorioDefinicao definicao = new RelatorioDefinicao("T", "Teste", "Teste", "Teste", false);

    @Test
    void copiaAsListasParaIsolarResultadoDeAlteracoesExternas() {
        var colunas = new ArrayList<>(List.of("Nome"));
        var linha = new ArrayList<Object>(List.of("Cliente"));
        var linhas = new ArrayList<List<Object>>(List.of(linha));
        var resultado = new RelatorioResultado(definicao, colunas, linhas);
        colunas.clear();
        linha.clear();
        linhas.clear();
        assertEquals(List.of("Nome"), resultado.colunas());
        assertEquals(List.of(List.of("Cliente")), resultado.linhas());
        assertThrows(UnsupportedOperationException.class, () -> resultado.colunas().clear());
        assertThrows(UnsupportedOperationException.class, () -> resultado.linhas().clear());
        assertThrows(UnsupportedOperationException.class, () -> resultado.linhas().getFirst().clear());
    }

    @Test
    void preservaValorNuloQuePodeVirDeConsultaSql() {
        var resultado = new RelatorioResultado(definicao, List.of("Contato"),
                List.of(Arrays.asList((Object) null)));
        assertNull(resultado.linhas().getFirst().getFirst());
    }
}
