package br.com.f2a.concessionaria.repository.jdbc;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;
import br.com.f2a.concessionaria.model.*;

class FalhasPersistenciaTest {
    @TempDir Path pasta;

    @TestFactory
    Stream<DynamicTest> bancoCorrompidoProduzMensagensDeErroNosFluxosDePersistencia() throws Exception {
        Path arquivo=pasta.resolve("corrompido.db");Files.writeString(arquivo,"Isto nao e um banco SQLite");
        ConexaoBanco banco=new ConexaoBanco(arquivo);
        var clientes=new JdbcClienteRepository(banco);var vendedores=new JdbcVendedorRepository(banco);
        var veiculos=new JdbcVeiculoRepository(banco);var vendas=new JdbcVendaRepositorio(banco);
        var acessos=new JdbcAcessoRepository(banco);var relatorios=new RelatorioRepository(banco);
        Cliente cliente=new Cliente("Ana","11111111111");Vendedor vendedor=new Vendedor("V1","Joao","22222222222");
        Veiculo veiculo=veiculo();
        Map<String,Executable> casos=new LinkedHashMap<>();
        casos.put("cliente: cadastrar",()->clientes.salvar(cliente));
        casos.put("cliente: buscar",()->clientes.buscarPorCpf(cliente.getCpf()));
        casos.put("cliente: listar",clientes::listarTodos);
        casos.put("cliente: editar",()->clientes.atualizar(cliente));
        casos.put("cliente: excluir",()->clientes.excluir(cliente.getCpf()));
        casos.put("vendedor: cadastrar",()->vendedores.salvar(vendedor));
        casos.put("vendedor: buscar",()->vendedores.buscarPorCodigo(vendedor.getCodigo()));
        casos.put("vendedor: listar",vendedores::listarTodos);
        casos.put("vendedor: editar",()->vendedores.atualizar(vendedor));
        casos.put("vendedor: excluir",()->vendedores.excluir(vendedor.getCodigo()));
        casos.put("veiculo: cadastrar",()->veiculos.salvar(veiculo));
        casos.put("veiculo: buscar",()->veiculos.buscarPorChassi(veiculo.getChassi()));
        casos.put("veiculo: listar",veiculos::listarTodos);
        casos.put("veiculo: contar",veiculos::total);
        casos.put("veiculo: consultar placa",()->veiculos.existePorPlaca("ABC1D23"));
        casos.put("veiculo: editar",()->veiculos.atualizar(veiculo));
        casos.put("veiculo: excluir",()->veiculos.excluir(veiculo.getChassi()));
        casos.put("venda: listar",vendas::listarTodos);
        casos.put("venda: registrar",()->{
            Venda venda=new Venda(cliente,veiculo,vendedor,new BigDecimal("100.00"),LocalDate.now());
            try {vendas.salvar(venda);}finally {assertTrue(veiculo.estaDisponivel());}
        });
        casos.put("acesso: buscar",()->acessos.buscar(Perfil.GESTOR));
        casos.put("acesso: verificar cadastro",()->acessos.existe(Perfil.GESTOR));
        casos.put("acesso: salvar",()->acessos.salvarTodas(Map.of(Perfil.GESTOR,
                CredencialVendedor.criar("admin","Segura#Teste2026".toCharArray()))));
        casos.put("relatorio: consultar",()->relatorios.executar("J01",null,null));
        return casos.entrySet().stream().map(c -> DynamicTest.dynamicTest(c.getKey(),()->{
            var erro=assertThrows(IllegalArgumentException.class,c.getValue());
            assertInstanceOf(SQLException.class,erro.getCause());
            assertTrue(erro.getMessage().startsWith("Não foi possível"),erro.getMessage());
        }));
    }

    @Test
    void pastaDoBancoImpossivelMantemACausaDaFalha() throws Exception {
        Path bloqueio=pasta.resolve("arquivo");Files.writeString(bloqueio,"nao e pasta");
        var erro=assertThrows(SQLException.class,()->new ConexaoBanco(bloqueio.resolve("banco.db")).abrir());
        assertEquals("Não foi possível preparar a pasta do banco.",erro.getMessage());
        assertNotNull(erro.getCause());
    }

    @Test
    void falhaDeChaveEstrangeiraDesfazVendaEBaixaDoEstoque() {
        ConexaoBanco banco=new ConexaoBanco(pasta.resolve("transacao.db"));BancoDados.criarEstrutura(banco);
        var veiculos=new JdbcVeiculoRepository(banco);Veiculo v=veiculo();veiculos.salvar(v);
        Vendedor vendedor=new Vendedor("V1","Joao","22222222222");new JdbcVendedorRepository(banco).salvar(vendedor);
        Cliente cliente=new Cliente("Ana","11111111111");
        var vendas=new JdbcVendaRepositorio(banco);
        Venda tentativa=new Venda(cliente,v,vendedor,new BigDecimal("100.00"),LocalDate.now());
        assertThrows(IllegalArgumentException.class,()->vendas.salvar(tentativa));
        assertTrue(v.estaDisponivel());assertTrue(veiculos.buscarPorChassi(v.getChassi()).estaDisponivel());
        assertTrue(vendas.listarTodos().isEmpty());
        new JdbcClienteRepository(banco).salvar(cliente);
        vendas.salvar(new Venda(cliente,v,vendedor,new BigDecimal("100.00"),LocalDate.now()));
        assertEquals(1,vendas.listarTodos().size());assertFalse(veiculos.buscarPorChassi(v.getChassi()).estaDisponivel());
    }

    private static Veiculo veiculo() {
        return new Veiculo("CH1","Toyota","Corolla",CategoriaVeiculo.SEDA,Combustivel.FLEX,"Prata",2025,2026,
                BigDecimal.ZERO,new BigDecimal("100.00"));
    }
}
