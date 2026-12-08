package br.com.f2a.concessionaria.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.Vendedor;

/** A senha do vendedor no SQLite: so hash, e banco antigo e migrado sem perder dados. */
class CredencialVendedorJdbcTest {

    private static final String SENHA = "Carro#Azul2026";

    @TempDir
    Path temporario;

    @Test
    void gravaSoOHashESenhaContinuaConferindoAoReabrir() throws SQLException {
        ConexaoBanco banco = new ConexaoBanco(temporario.resolve("teste.db"));
        BancoDados.criarEstrutura(banco);
        BancoDados.popularDemonstracao(banco);
        VendedorController controller = new VendedorController(new JdbcVendedorRepository(banco));

        controller.definirSenha("V001", SENHA.toCharArray(), SENHA.toCharArray());

        String gravado = consultarTexto(banco, "SELECT credencial FROM vendedores WHERE codigo = 'V001'");
        assertTrue(gravado.startsWith("pbkdf2-sha256$"), gravado);
        assertFalse(gravado.contains(SENHA));

        // Repositorio novo = sistema reaberto.
        VendedorController reaberto = new VendedorController(new JdbcVendedorRepository(banco));
        assertEquals("V001", reaberto.autenticar("V001", SENHA.toCharArray()).getCodigo());
        assertFalse(reaberto.buscarVendedorPorCodigo("V002").possuiSenha());
    }

    @Test
    void editarVendedorNoBancoNaoApagaASenha() {
        ConexaoBanco banco = new ConexaoBanco(temporario.resolve("teste.db"));
        BancoDados.criarEstrutura(banco);
        BancoDados.popularDemonstracao(banco);
        VendedorController controller = new VendedorController(new JdbcVendedorRepository(banco));
        controller.definirSenha("V001", SENHA.toCharArray(), SENHA.toCharArray());
        Vendedor atual = controller.buscarVendedorPorCodigo("V001");

        controller.atualizarVendedor("V001", "Novo Nome", atual.getCpf(), null, null, "1000", "1", true);

        assertTrue(controller.buscarVendedorPorCodigo("V001").confereSenha(SENHA.toCharArray()));
    }

    @Test
    void bancoNaoAceitaSenhaEmTextoPuroNaColuna() {
        ConexaoBanco banco = new ConexaoBanco(temporario.resolve("teste.db"));
        BancoDados.criarEstrutura(banco);
        BancoDados.popularDemonstracao(banco);

        assertThrows(SQLException.class, () -> executar(banco,
                "UPDATE vendedores SET credencial = '" + SENHA + "' WHERE codigo = 'V001'"));
    }

    @Test
    void bancoAntigoSemColunaEMigradoEVendedoresFicamSemSenha() throws SQLException {
        ConexaoBanco banco = new ConexaoBanco(temporario.resolve("antigo.db"));
        // Estrutura da tabela como era antes da senha existir.
        executar(banco, """
                CREATE TABLE vendedores (
                    codigo TEXT PRIMARY KEY,
                    nome TEXT NOT NULL CHECK (trim(nome) <> ''),
                    cpf TEXT NOT NULL UNIQUE,
                    telefone TEXT,
                    email TEXT,
                    salario_fixo_centavos INTEGER NOT NULL DEFAULT 0 CHECK (salario_fixo_centavos >= 0),
                    comissao_percentual NUMERIC NOT NULL DEFAULT 0 CHECK (comissao_percentual >= 0),
                    ativo INTEGER NOT NULL DEFAULT 1 CHECK (ativo IN (0, 1)),
                    CHECK (length(cpf) = 11 AND cpf NOT GLOB '*[^0-9]*')
                )""");
        executar(banco, "INSERT INTO vendedores (codigo, nome, cpf, salario_fixo_centavos, comissao_percentual, ativo) "
                + "VALUES ('V900', 'Vendedor Antigo', '90909090909', 150000, 2.5, 1)");

        BancoDados.criarEstrutura(banco);
        BancoDados.criarEstrutura(banco); // abrir de novo nao tenta migrar outra vez

        JdbcVendedorRepository repositorio = new JdbcVendedorRepository(banco);
        Vendedor antigo = repositorio.buscarPorCodigo("V900");
        assertEquals("Vendedor Antigo", antigo.getNome());
        assertFalse(antigo.possuiSenha());
        assertNull(consultarTexto(banco, "SELECT credencial FROM vendedores WHERE codigo = 'V900'"));

        VendedorController controller = new VendedorController(repositorio);
        IllegalArgumentException bloqueado = assertThrows(IllegalArgumentException.class,
                () -> controller.autenticar("V900", "V900".toCharArray()));
        assertTrue(bloqueado.getMessage().contains("sem senha definida"));

        controller.definirSenha("V900", SENHA.toCharArray(), SENHA.toCharArray());
        assertEquals("V900", controller.autenticar("V900", SENHA.toCharArray()).getCodigo());
    }

    private static void executar(ConexaoBanco banco, String sql) throws SQLException {
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement()) {
            comando.execute(sql);
        }
    }

    private static String consultarTexto(ConexaoBanco banco, String sql) throws SQLException {
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {
            return resultado.next() ? resultado.getString(1) : null;
        }
    }
}
