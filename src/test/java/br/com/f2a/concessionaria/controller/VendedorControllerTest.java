package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class VendedorControllerTest {

    private VendedorController controller;

    @BeforeEach
    void prepararController() {
        controller = new VendedorController(new VendedorRepository());
    }

    @Test
    void deveCadastrarConvertendoValoresENormalizandoCpf() {
        assertTrue(controller.cadastrarVendedor("V001", "Carlos Souza", "987.654.321-00",
                " 31999999999 ", "", "R$ 2.400,00", "2,5").isGravado());

        Vendedor vendedor = controller.buscarVendedorPorCodigo("v001");
        assertEquals("98765432100", vendedor.getCpf());
        assertEquals("31999999999", vendedor.getTelefone());
        assertNull(vendedor.getEmail());
        assertEquals(0, new BigDecimal("2400").compareTo(vendedor.getSalarioFixo()));
        assertEquals(0, new BigDecimal("2.5").compareTo(vendedor.getComissaoPercentual()));
    }

    @Test
    void salarioEComissaoEmBrancoValemZero() {
        controller.cadastrarVendedor("V001", "Carlos Souza", "98765432100", null, null, " ", null);

        Vendedor vendedor = controller.buscarVendedorPorCodigo("V001");
        assertEquals(BigDecimal.ZERO, vendedor.getSalarioFixo());
        assertEquals(BigDecimal.ZERO, vendedor.getComissaoPercentual());
    }

    @Test
    void deveExigirCamposObrigatoriosNaOrdemDaTela() {
        assertEquals("Informe o código.", erro(" ", "Carlos", "98765432100", "", ""));
        assertEquals("Informe o nome.", erro("V001", "", "98765432100", "", ""));
        assertEquals("Informe o CPF.", erro("V001", "Carlos", null, "", ""));
        assertEquals("Informe o CPF.", erro("V001", "Carlos", "...-", "", ""));
        assertEquals(0, controller.total());
    }

    @Test
    void deveRecusarValoresInvalidosECodigoRepetido() {
        assertEquals("Salário: valor inválido.", erro("V001", "Carlos", "98765432100", "abc", ""));
        assertEquals("Comissão: valor inválido.", erro("V001", "Carlos", "98765432100", "", "dez"));
        assertEquals("Comissão não pode ser negativa.",
                erro("V001", "Carlos", "98765432100", "", "-1"));

        controller.cadastrarVendedor("V001", "Carlos", "98765432100", null, null, null, null);
        assertEquals("Código já cadastrado.", erro(" v001", "Outro", "11122233344", "", ""));
        assertEquals(1, controller.total());
    }

    @Test
    void listarAtivosDeixaDeForaQuemFoiDesligado() {
        controller.cadastrarVendedor("V001", "Carlos", "98765432100", null, null, null, null);
        controller.cadastrarVendedor("V002", "Beatriz", "11122233344", null, null, null, null);
        controller.buscarVendedorPorCodigo("V001").inativar();

        assertEquals(2, controller.listarVendedores().size());
        assertEquals(List.of("V002"),
                controller.listarAtivos().stream().map(Vendedor::getCodigo).toList());
        assertTrue(controller.existeCodigo("V001"), "inativo continua cadastrado");
    }

    @Test
    void buscaExigeCodigoEDevolveNullQuandoNaoAcha() {
        assertEquals("Informe o código.", assertThrows(IllegalArgumentException.class,
                () -> controller.buscarVendedorPorCodigo("  ")).getMessage());
        assertNull(controller.buscarVendedorPorCodigo("V999"));
    }

    private String erro(String codigo, String nome, String cpf, String salario, String comissao) {
        return assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrarVendedor(codigo, nome, cpf, null, null, salario, comissao))
                .getMessage();
    }
}
