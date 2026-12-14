package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.f2a.concessionaria.model.RelatorioDefinicao;
import br.com.f2a.concessionaria.repository.jdbc.BancoDados;
import br.com.f2a.concessionaria.repository.jdbc.ConexaoBanco;
import br.com.f2a.concessionaria.repository.jdbc.RelatorioRepository;

class RelatorioControllerTest {
    @TempDir Path pasta;
    private RelatorioController controller;

    @BeforeEach
    void preparar() {
        ConexaoBanco banco = new ConexaoBanco(pasta.resolve("relatorios.db"));
        BancoDados.criarEstrutura(banco);
        BancoDados.popularDemonstracao(banco);
        controller = new RelatorioController(new RelatorioRepository(banco));
    }

    @Test
    void listaOsDozeRelatoriosDisponiveis() {
        assertEquals(12, controller.listar().size());
        assertEquals(12, controller.listar().stream().map(RelatorioDefinicao::codigo).distinct().count());
    }

    @Test
    void exigeSelecaoAntesDeConsultar() {
        assertEquals("Selecione um relatório.", assertThrows(IllegalArgumentException.class,
                () -> controller.executar(null, "12", "2026")).getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"dezembro", "0", "13"})
    void recusaMesAusenteNaoNumericoOuForaDoIntervalo(String mes) {
        assertThrows(IllegalArgumentException.class,
                () -> controller.executar(definicao("D01"), mes, "2026"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ano", "1899"})
    void recusaAnoAusenteNaoNumericoOuAnteriorAoLimite(String ano) {
        assertThrows(IllegalArgumentException.class,
                () -> controller.executar(definicao("D01"), "12", ano));
    }

    @Test
    void aceitaEspacosNosCamposDeData() {
        var esperado = controller.executar(definicao("D01"), "12", "2026");
        var obtido = controller.executar(definicao("D01"), " 12 ", " 2026 ");
        assertEquals(esperado, obtido);
    }

    @Test
    void relatorioSemFiltroIgnoraCamposDeData() {
        var resultado = controller.executar(definicao("J01"), "inválido", null);
        assertEquals(12, resultado.linhas().size());
        assertFalse(resultado.colunas().isEmpty());
    }

    private RelatorioDefinicao definicao(String codigo) {
        return controller.listar().stream().filter(d -> d.codigo().equals(codigo)).findFirst().orElseThrow();
    }
}
