package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.Vendedor;

class ResultadoGravacaoTest {

    @Test
    void sucessoIndicaQueGravouSemMotivo() {
        assertTrue(ResultadoGravacao.SUCESSO.isGravado());
        assertNull(ResultadoGravacao.SUCESSO.getMotivo());
    }

    @Test
    void falhaGuardaOMotivo() {
        ResultadoGravacao falha = ResultadoGravacao.falha("Acesso negado");

        assertFalse(falha.isGravado());
        assertEquals("Acesso negado", falha.getMotivo());
    }

    @Test
    void avisoComecaPeloQueDeuCertoNaMemoria() {
        String aviso = ResultadoGravacao.falha("x").avisoDeFalha("Cliente cadastrado");

        assertTrue(aviso.startsWith("Cliente cadastrado apenas na memória"), aviso);
    }

    /** O aviso nao pode afirmar que o dado foi salvo, e explica a consequencia. */
    @Test
    void avisoNaoFalaEmSucessoEExplicaAPerda() {
        String aviso = ResultadoGravacao.falha("x").avisoDeFalha("Venda registrada");

        assertFalse(aviso.toLowerCase().contains("sucesso"), aviso);
        assertTrue(aviso.contains("não foi possível gravar o arquivo .txt"), aviso);
        assertTrue(aviso.contains("perdido ao fechar o programa"), aviso);
    }

    /** Repositorio sem gravacao em arquivo ligada devolve o mesmo SUCESSO. */
    @Test
    void repositorioSemGravacaoLigadaDevolveSucesso() {
        assertSame(ResultadoGravacao.SUCESSO,
                new VendedorRepository().salvar(new Vendedor("V001", "Carlos", "98765432100")));
    }
}
