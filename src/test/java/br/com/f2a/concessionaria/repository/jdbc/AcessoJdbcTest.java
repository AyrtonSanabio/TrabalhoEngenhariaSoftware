package br.com.f2a.concessionaria.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.controller.AcessoController;
import br.com.f2a.concessionaria.model.Perfil;

/** Senhas de entrada no SQLite: so hash, persistem ao reabrir e chegam a bancos antigos. */
class AcessoJdbcTest {

    private static final String ADMIN = AcessoController.SENHA_INICIAL_ADMIN;
    private static final String VENDAS = AcessoController.SENHA_INICIAL_VENDEDOR;

    @TempDir
    Path temporario;

    @Test
    void senhasIniciaisSaoGravadasSoComoHash() throws SQLException {
        ConexaoBanco banco = novoBanco();
        new AcessoController(new JdbcAcessoRepository(banco)).garantirSenhasIniciais();

        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement();
             ResultSet linhas = comando.executeQuery("SELECT credencial FROM acessos")) {
            int total = 0;
            while (linhas.next()) {
                total++;
                String credencial = linhas.getString("credencial");
                assertTrue(credencial.startsWith("pbkdf2-sha256$"), credencial);
                assertFalse(credencial.contains(ADMIN) || credencial.contains(VENDAS));
            }
            assertEquals(2, total);
        }

        AcessoController reaberto = new AcessoController(new JdbcAcessoRepository(banco));
        assertEquals(Perfil.GESTOR, reaberto.entrar("admin", ADMIN.toCharArray()));
        assertEquals(Perfil.VENDEDOR, reaberto.entrar("vendedor", VENDAS.toCharArray()));
    }

    @Test
    void senhaTrocadaPersisteENaoVoltaParaAInicial() {
        ConexaoBanco banco = novoBanco();
        AcessoController acessos = new AcessoController(new JdbcAcessoRepository(banco));
        acessos.garantirSenhasIniciais();

        acessos.trocarSenha(Perfil.VENDEDOR, "Outra#Equipe2027".toCharArray(), "Outra#Equipe2027".toCharArray());

        AcessoController reaberto = new AcessoController(new JdbcAcessoRepository(banco));
        reaberto.garantirSenhasIniciais();
        assertEquals(Perfil.VENDEDOR, reaberto.entrar("vendedor", "Outra#Equipe2027".toCharArray()));
        assertThrows(IllegalArgumentException.class, () -> reaberto.entrar("vendedor", VENDAS.toCharArray()));
    }

    @Test
    void bancoAntigoGanhaATabelaEAsSenhasIniciais() throws SQLException {
        ConexaoBanco banco = novoBanco();
        BancoDados.popularDemonstracao(banco);
        executar(banco, "DROP TABLE acessos"); // como era antes do login existir

        BancoDados.criarEstrutura(banco);
        AcessoController acessos = new AcessoController(new JdbcAcessoRepository(banco));
        acessos.garantirSenhasIniciais();

        assertEquals(Perfil.GESTOR, acessos.entrar("admin", ADMIN.toCharArray()));
        assertEquals(10, contar(banco, "vendedores"), "dados antigos continuam la");
    }

    @Test
    void bancoRecusaSenhaEmTextoPuroEPerfilDesconhecido() {
        ConexaoBanco banco = novoBanco();

        assertThrows(SQLException.class, () -> executar(banco,
                "INSERT INTO acessos (perfil, credencial) VALUES ('GESTOR', '" + ADMIN + "')"));
        assertThrows(SQLException.class, () -> executar(banco,
                "INSERT INTO acessos (perfil, credencial) VALUES ('ROOT', 'pbkdf2-sha256$x')"));
    }

    private ConexaoBanco novoBanco() {
        ConexaoBanco banco = new ConexaoBanco(temporario.resolve("teste.db"));
        BancoDados.criarEstrutura(banco);
        return banco;
    }

    private static void executar(ConexaoBanco banco, String sql) throws SQLException {
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement()) {
            comando.execute(sql);
        }
    }

    private static int contar(ConexaoBanco banco, String tabela) throws SQLException {
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery("SELECT COUNT(*) FROM " + tabela)) {
            return resultado.getInt(1);
        }
    }
}
