package br.com.f2a.concessionaria.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;

class PersistenciaJdbcTest {

    @TempDir
    Path temporario;

    private ConexaoBanco banco;
    private JdbcClienteRepository clientes;
    private JdbcVeiculoRepository veiculos;
    private JdbcVendedorRepository vendedores;
    private JdbcVendaRepositorio vendas;

    @BeforeEach
    void preparar() {
        banco = new ConexaoBanco(temporario.resolve("teste.db"));
        BancoDados.criarEstrutura(banco);
        BancoDados.popularDemonstracao(banco);
        clientes = new JdbcClienteRepository(banco);
        veiculos = new JdbcVeiculoRepository(banco);
        vendedores = new JdbcVendedorRepository(banco);
        vendas = new JdbcVendaRepositorio(banco);
    }

    @Test
    void baseDemoTemMinimoDezRegistrosEmCadaTabela() throws Exception {
        assertEquals(12, contar("clientes"));
        assertEquals(10, contar("vendedores"));
        assertEquals(18, contar("veiculos"));
        assertEquals(12, contar("vendas"));
    }

    @Test
    void fazCrudCompletoDeClienteEPersisteAoReabrir() {
        Cliente novo = new Cliente("Cliente de Teste", "14141414141");
        novo.setEmail("teste@example.com");
        clientes.salvar(novo);

        Cliente alterado = new Cliente("Cliente Alterado", novo.getCpf());
        alterado.setTelefone("31999990000");
        clientes.atualizar(alterado);
        assertEquals("Cliente Alterado", new JdbcClienteRepository(banco)
                .buscarPorCpf(novo.getCpf()).getNome());

        clientes.excluir(novo.getCpf());
        assertFalse(clientes.existePorCpf(novo.getCpf()));
    }

    @Test
    void impedeExcluirClienteVendedorEVeiculoComVenda() {
        assertThrows(IllegalArgumentException.class, () -> clientes.excluir("11111111111"));
        assertThrows(IllegalArgumentException.class, () -> vendedores.excluir("V001"));
        assertThrows(IllegalArgumentException.class, () -> veiculos.excluir("CHASSI-DEMO-00001"));

        clientes.excluir("12121212121");
        vendedores.excluir("V010");
        veiculos.excluir("CHASSI-DEMO-00018");
        assertEquals(11, clientes.listarTodos().size());
        assertEquals(9, vendedores.listarTodos().size());
        assertEquals(17, veiculos.total());
    }

    @Test
    void atualizaVeiculoEVendedorERecusaDuplicidades() {
        Veiculo veiculo = veiculos.buscarPorChassi("CHASSI-DEMO-00015");
        veiculo.setCor("Verde");
        veiculo.setPlaca("NOVA1A23");
        veiculos.atualizar(veiculo);
        assertEquals("Verde", veiculos.buscarPorChassi(veiculo.getChassi()).getCor());

        Veiculo outro = veiculos.buscarPorChassi("CHASSI-DEMO-00016");
        outro.setPlaca("NOVA1A23");
        assertThrows(IllegalArgumentException.class, () -> veiculos.atualizar(outro));

        Vendedor vendedor = vendedores.buscarPorCodigo("V010");
        vendedor.setNome("Yasmin Atualizada");
        vendedor.reativar();
        vendedores.atualizar(vendedor);
        assertEquals("Yasmin Atualizada", vendedores.buscarPorCodigo("V010").getNome());
        assertTrue(vendedores.buscarPorCodigo("V010").isAtivo());
    }

    @Test
    void registraVendaEAtualizaEstoqueNaMesmaTransacao() throws Exception {
        Veiculo veiculo = veiculos.buscarPorChassi("CHASSI-DEMO-00015");
        Cliente cliente = clientes.buscarPorCpf("10101010101");
        Vendedor vendedor = vendedores.buscarPorCodigo("V004");
        vendas.salvar(new Venda(cliente, veiculo, vendedor, new BigDecimal("150000"), LocalDate.of(2026, 11, 20)));

        assertEquals(13, contar("vendas"));
        assertEquals(StatusVeiculo.VENDIDO, veiculos.buscarPorChassi(veiculo.getChassi()).getStatus());
        assertNotNull(vendas.listarTodos().getFirst().getId());
    }

    @Test
    void desfazMudancaDoEstoqueQuandoInsercaoDaVendaFalha() {
        Veiculo veiculo = veiculos.buscarPorChassi("CHASSI-DEMO-00016");
        Cliente cliente = clientes.buscarPorCpf("10101010101");
        Vendedor inexistente = new Vendedor("NAO-EXISTE", "Vendedor Falso", "30303030303");
        inexistente.setComissaoPercentual(new BigDecimal("2"));
        Venda venda = new Venda(cliente, veiculo, inexistente, new BigDecimal("130000"),
                LocalDate.of(2026, 11, 20));

        assertThrows(IllegalArgumentException.class, () -> vendas.salvar(venda));
        assertEquals(StatusVeiculo.DISPONIVEL,
                veiculos.buscarPorChassi("CHASSI-DEMO-00016").getStatus());
        assertEquals(StatusVeiculo.DISPONIVEL, venda.getVeiculo().getStatus());
    }

    @Test
    void executaAsDozeConsultasComResultadosVerificaveis() {
        RelatorioRepository relatorios = new RelatorioRepository(banco);
        assertEquals(12, relatorios.listar().size());
        for (var definicao : relatorios.listar()) {
            var resultado = relatorios.executar(definicao.codigo(),
                    definicao.pedeMesAno() ? 2 : null,
                    definicao.pedeMesAno() ? 2025 : null);
            assertFalse(resultado.colunas().isEmpty(), definicao.codigo());
            assertFalse(resultado.linhas().isEmpty(), definicao.codigo());
        }
        assertEquals(1, relatorios.executar("D01", 2, 2025).linhas().size());
        assertTrue(relatorios.executar("G03", null, null).linhas().size() >= 2);
        assertEquals(3, relatorios.executar("S03", null, null).linhas().size());
    }

    @Test
    void bancoReforcaDataFuturaEVendedorInativo() throws Exception {
        String sql = "INSERT INTO vendas (cliente_cpf, veiculo_chassi, vendedor_codigo, "
                + "valor_venda_centavos, data_venda, comissao_percentual, valor_comissao_centavos) "
                + "VALUES (?, ?, ?, ?, date('now', ?), ?, ?)";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherVendaDireta(comando, "V001", "+1 day");
            SQLException dataFutura = assertThrows(SQLException.class, comando::executeUpdate);
            assertTrue(dataFutura.getMessage().contains("data da venda nao pode ser futura"));

            preencherVendaDireta(comando, "V010", "+0 days");
            SQLException vendedorInativo = assertThrows(SQLException.class, comando::executeUpdate);
            assertTrue(vendedorInativo.getMessage().contains("vendedor inativo nao pode registrar venda"));
        }
        assertEquals(StatusVeiculo.DISPONIVEL,
                veiculos.buscarPorChassi("CHASSI-DEMO-00015").getStatus());
    }

    @Test
    void valoresMonetariosMantemOsCentavosExatos() {
        assertEquals(new BigDecimal("151900.00"),
                veiculos.buscarPorChassi("CHASSI-DEMO-00015").getValorVenda());
        assertEquals(new BigDecimal("1800.00"), vendedores.buscarPorCodigo("V001").getSalarioFixo());
        assertEquals(new BigDecimal("4410.00"), vendas.listarTodos().getFirst().getValorComissao());
    }

    private static void preencherVendaDireta(PreparedStatement comando, String vendedor,
                                               String deslocamentoData) throws SQLException {
        comando.clearParameters();
        comando.setString(1, "10101010101");
        comando.setString(2, "CHASSI-DEMO-00015");
        comando.setString(3, vendedor);
        comando.setLong(4, 15000000);
        comando.setString(5, deslocamentoData);
        comando.setBigDecimal(6, new BigDecimal("2.00"));
        comando.setLong(7, 300000);
    }

    private int contar(String tabela) throws Exception {
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery("SELECT count(*) FROM " + tabela)) {
            resultado.next();
            return resultado.getInt(1);
        }
    }
}
