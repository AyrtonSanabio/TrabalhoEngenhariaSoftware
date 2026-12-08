package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.ResumoComissao;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;

/** Senha do vendedor: definicao, autenticacao e acesso a propria comissao. */
class SenhaVendedorControllerTest {

    private static final String SENHA = "Carro#Azul2026";

    private VendedorController vendedores;
    private VeiculoController veiculos;
    private VendaController vendas;

    @BeforeEach
    void preparar() {
        vendedores = new VendedorController(new VendedorRepository());
        veiculos = new VeiculoController();
        ClienteController clientes = new ClienteController(new ClienteRepository());
        vendas = new VendaController(veiculos, clientes, vendedores, new VendaRepositorio());

        clientes.cadastrarCliente("Ana Silva", "12345678900", null, null);
        vendedores.cadastrarVendedor("V001", "Carlos Souza", "98765432100", null, null, "1500", "2");
        veiculos.cadastrar(new Veiculo("ABC123", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00")));
        vendas.registrarVenda("ABC123", "12345678900", "V001",
                new BigDecimal("100000.00"), LocalDate.now());
    }

    @Test
    void cadastroNovoComecaSemSenhaENaoExisteSenhaPadrao() {
        assertFalse(vendedores.buscarVendedorPorCodigo("V001").possuiSenha());

        // Nem o codigo nem senhas "de loja" abrem a comissao.
        for (String tentativa : new String[]{"V001", "12345678", "senha123", "f2a12345"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> vendedores.autenticar("V001", tentativa.toCharArray()));
        }
    }

    @Test
    void definirSenhaPermiteAutenticarComCodigoEmQualquerCaixa() {
        vendedores.definirSenha("V001", SENHA.toCharArray(), SENHA.toCharArray());

        assertEquals("V001", vendedores.autenticar(" v001 ", SENHA.toCharArray()).getCodigo());
    }

    @Test
    void senhaErradaECodigoInexistenteRecebemAMesmaMensagem() {
        vendedores.definirSenha("V001", SENHA.toCharArray(), SENHA.toCharArray());

        String senhaErrada = assertThrows(IllegalArgumentException.class,
                () -> vendedores.autenticar("V001", "outraSenha99".toCharArray())).getMessage();
        String codigoInexistente = assertThrows(IllegalArgumentException.class,
                () -> vendedores.autenticar("V999", SENHA.toCharArray())).getMessage();

        assertEquals("Código ou senha inválidos.", senhaErrada);
        assertEquals(senhaErrada, codigoInexistente);
        assertFalse(senhaErrada.contains("outraSenha99"));
    }

    @Test
    void confirmacaoDiferenteNaoDefineSenha() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> vendedores.definirSenha("V001", SENHA.toCharArray(), "Carro#Azul2027".toCharArray()));

        assertFalse(erro.getMessage().contains(SENHA));
        assertFalse(vendedores.buscarVendedorPorCodigo("V001").possuiSenha());
    }

    @Test
    void naoDefineSenhaIgualAoCodigo() {
        vendedores.cadastrarVendedor("VEND2026", "Beatriz Lima", "11122233344", null, null, null, null);

        assertThrows(IllegalArgumentException.class,
                () -> vendedores.definirSenha("VEND2026", "vend2026".toCharArray(), "vend2026".toCharArray()));
        assertFalse(vendedores.buscarVendedorPorCodigo("VEND2026").possuiSenha());
    }

    @Test
    void editarDadosDoVendedorMantemASenha() {
        vendedores.definirSenha("V001", SENHA.toCharArray(), SENHA.toCharArray());

        vendedores.atualizarVendedor("V001", "Carlos S. Souza", "98765432100", null, null, "1600", "3", true);

        assertTrue(vendedores.buscarVendedorPorCodigo("V001").confereSenha(SENHA.toCharArray()));
    }

    @Test
    void cadastroSemSenhaFicaSemAcessoAComissaoAteDefinirSenha() {
        IllegalArgumentException bloqueado = assertThrows(IllegalArgumentException.class,
                () -> vendas.consultarComissao("V001", "qualquerCoisa1".toCharArray(), null, null));
        assertTrue(bloqueado.getMessage().contains("sem senha definida"), bloqueado.getMessage());

        vendedores.definirSenha("V001", SENHA.toCharArray(), SENHA.toCharArray());
        ResumoComissao resumo = vendas.consultarComissao("V001", SENHA.toCharArray(), null, null);

        assertEquals(1, resumo.getQuantidadeVendas());
        assertEquals(new BigDecimal("2000.00"), resumo.getTotalComissao());
    }

    @Test
    void comissaoComSenhaErradaNaoEDevolvida() {
        vendedores.definirSenha("V001", SENHA.toCharArray(), SENHA.toCharArray());

        assertThrows(IllegalArgumentException.class,
                () -> vendas.consultarComissao("V001", "outraSenha99".toCharArray(), null, null));
        assertThrows(IllegalArgumentException.class,
                () -> vendas.consultarComissao("V001", new char[0], null, null));
    }
}
