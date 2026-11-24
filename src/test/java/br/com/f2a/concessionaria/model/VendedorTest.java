package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class VendedorTest {

    @Test
    void deveCriarComDadosObrigatoriosSemEspacosEValoresPadrao() {
        Vendedor vendedor = new Vendedor(" V001 ", " Carlos Souza ", " 98765432100 ");

        assertEquals("V001", vendedor.getCodigo());
        assertEquals("Carlos Souza", vendedor.getNome());
        assertEquals("98765432100", vendedor.getCpf());
        assertEquals(BigDecimal.ZERO, vendedor.getSalarioFixo());
        assertEquals(BigDecimal.ZERO, vendedor.getComissaoPercentual());
        assertTrue(vendedor.isAtivo());
    }

    @Test
    void deveExigirCodigoNomeECpf() {
        assertEquals("Código é obrigatório.", assertThrows(IllegalArgumentException.class,
                () -> new Vendedor(" ", "Carlos", "98765432100")).getMessage());
        assertEquals("Nome é obrigatório.", assertThrows(IllegalArgumentException.class,
                () -> new Vendedor("V001", null, "98765432100")).getMessage());
        assertEquals("CPF é obrigatório.", assertThrows(IllegalArgumentException.class,
                () -> new Vendedor("V001", "Carlos", "")).getMessage());
    }

    @Test
    void deveCalcularComissaoComDuasCasasArredondando() {
        Vendedor vendedor = vendedor("2.5", "0");

        assertEquals(new BigDecimal("3000.00"), vendedor.calcularComissao(new BigDecimal("120000")));
        // 33,33 x 2,5% = 0,83325 -> 0,83
        assertEquals(new BigDecimal("0.83"), vendedor.calcularComissao(new BigDecimal("33.33")));
        assertThrows(IllegalArgumentException.class,
                () -> vendedor.calcularComissao(BigDecimal.ZERO));
    }

    @Test
    void salarioFinalSomaFixoEComissao() {
        Vendedor vendedor = vendedor("2", "1500.00");

        assertEquals(new BigDecimal("3900.00"), vendedor.calcularSalarioFinal(new BigDecimal("120000")));
        // Quem nao vendeu recebe so o fixo.
        assertEquals(new BigDecimal("1500.00"), vendedor.calcularSalarioFinal(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> vendedor.calcularSalarioFinal(new BigDecimal("-1")));
    }

    @Test
    void naoAceitaSalarioOuComissaoNegativos() {
        Vendedor vendedor = new Vendedor("V001", "Carlos", "98765432100");

        assertThrows(IllegalArgumentException.class,
                () -> vendedor.setSalarioFixo(new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class,
                () -> vendedor.setComissaoPercentual(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> vendedor.setSalarioFixo(null));
    }

    @Test
    void opcionaisEmBrancoFicamNulosEAtivacaoPodeSerDesfeita() {
        Vendedor vendedor = new Vendedor("V001", "Carlos", "98765432100");
        vendedor.setTelefone("   ");
        vendedor.setEmail(" carlos@f2a.com ");

        assertNull(vendedor.getTelefone());
        assertEquals("carlos@f2a.com", vendedor.getEmail());

        vendedor.inativar();
        assertFalse(vendedor.isAtivo());
        vendedor.reativar();
        assertTrue(vendedor.isAtivo());
    }

    private static Vendedor vendedor(String comissao, String salario) {
        Vendedor vendedor = new Vendedor("V001", "Carlos Souza", "98765432100");
        vendedor.setComissaoPercentual(new BigDecimal(comissao));
        vendedor.setSalarioFixo(new BigDecimal(salario));
        return vendedor;
    }
}
