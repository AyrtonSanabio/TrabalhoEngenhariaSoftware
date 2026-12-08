package br.com.f2a.concessionaria.repository.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Cria a estrutura e, quando solicitado, a base fictícia de demonstração. */
public final class BancoDados {

    private BancoDados() {
    }

    public static void criarEstrutura(ConexaoBanco banco) {
        executarRecurso(banco, "/banco/estrutura.sql");
        migrarCredencialVendedor(banco);
    }

    /**
     * Banco criado antes da senha do vendedor nao tem a coluna credencial
     * (o CREATE TABLE IF NOT EXISTS nao altera tabela existente). Acrescenta a
     * coluna vazia: os vendedores antigos continuam la, apenas sem senha.
     */
    private static void migrarCredencialVendedor(ConexaoBanco banco) {
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement()) {
            boolean temColuna = false;
            try (java.sql.ResultSet colunas = comando.executeQuery("PRAGMA table_info(vendedores)")) {
                while (colunas.next()) {
                    if ("credencial".equalsIgnoreCase(colunas.getString("name"))) {
                        temColuna = true;
                    }
                }
            }
            if (!temColuna) {
                comando.execute("ALTER TABLE vendedores ADD COLUMN credencial TEXT "
                        + "CHECK (credencial IS NULL OR credencial LIKE 'pbkdf2-sha256$%')");
            }
        } catch (SQLException erro) {
            throw new IllegalStateException("Falha ao atualizar o banco: " + erro.getMessage(), erro);
        }
    }

    public static void popularDemonstracao(ConexaoBanco banco) {
        executarRecurso(banco, "/banco/dados_demonstracao.sql");
    }

    private static void executarRecurso(ConexaoBanco banco, String recurso) {
        String sql = lerRecurso(recurso);
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement()) {
            conexao.setAutoCommit(false);
            try {
                for (String instrucao : separarComandos(sql)) {
                    comando.execute(instrucao);
                }
                conexao.commit();
            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        } catch (SQLException erro) {
            throw new IllegalStateException("Falha ao preparar o banco: " + erro.getMessage(), erro);
        }
    }

    private static String lerRecurso(String recurso) {
        try (InputStream entrada = BancoDados.class.getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new IllegalStateException("Script não encontrado: " + recurso);
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException erro) {
            throw new IllegalStateException("Falha ao ler " + recurso, erro);
        }
    }

    private static java.util.List<String> separarComandos(String sql) {
        java.util.List<String> comandos = new java.util.ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean trigger = false;
        for (String linha : sql.split("\\R")) {
            String limpa = linha.trim();
            if (limpa.isEmpty() || limpa.startsWith("--")) {
                continue;
            }
            if (atual.isEmpty() && limpa.toUpperCase().startsWith("CREATE TRIGGER")) {
                trigger = true;
            }
            atual.append(linha).append('\n');
            boolean terminou = trigger ? limpa.equalsIgnoreCase("END;") : limpa.endsWith(";");
            if (terminou) {
                comandos.add(atual.toString().trim());
                atual.setLength(0);
                trigger = false;
            }
        }
        if (!atual.toString().isBlank()) {
            comandos.add(atual.toString().trim());
        }
        return comandos;
    }
}
