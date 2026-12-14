package br.com.f2a.concessionaria.repository.jdbc;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import br.com.f2a.concessionaria.model.Cliente;

class EntradasJdbcTest {
    @TempDir Path pasta;

    @Test
    void consultasPorIdentificadorNaoInterpretamSqlDigitado() {
        ConexaoBanco banco=new ConexaoBanco(pasta.resolve("consultas.db"));
        BancoDados.criarEstrutura(banco);BancoDados.popularDemonstracao(banco);
        String entrada="' OR 1=1 --";
        assertNull(new JdbcClienteRepository(banco).buscarPorCpf(entrada));
        assertNull(new JdbcVendedorRepository(banco).buscarPorCodigo(entrada));
        assertNull(new JdbcVeiculoRepository(banco).buscarPorChassi(entrada));
        assertFalse(new JdbcVeiculoRepository(banco).existePorPlaca(entrada));
        assertEquals(12,new JdbcVendaRepositorio(banco).listarTodos().size());
    }

    @Test
    void nomeComAspasESqlContinuaSendoApenasDado() {
        ConexaoBanco banco=new ConexaoBanco(pasta.resolve("cadastro.db"));
        BancoDados.criarEstrutura(banco);
        var clientes=new JdbcClienteRepository(banco);
        String nome="Ana D'Ávila'); DROP TABLE clientes; --";
        clientes.salvar(new Cliente(nome,"11111111111"));
        assertEquals(nome,clientes.buscarPorCpf("11111111111").getNome());
        clientes.salvar(new Cliente("Beatriz","22222222222"));
        assertEquals(2,clientes.listarTodos().size());
    }
}
