package br.com.f2a.concessionaria.repository.jdbc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Centraliza o caminho e a abertura das conexões SQLite. */
public class ConexaoBanco {

    private final Path arquivo;

    public ConexaoBanco(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath().normalize();
    }

    public static ConexaoBanco padrao() {
        String configurado = System.getProperty("concessionaria.db");
        if (configurado == null || configurado.isBlank()) {
            configurado = System.getenv("CONCESSIONARIA_DB");
        }
        if (configurado == null || configurado.isBlank()) {
            configurado = "dados/concessionaria.db";
        }
        return new ConexaoBanco(Path.of(configurado));
    }

    public Connection abrir() throws SQLException {
        try {
            Path pasta = arquivo.getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
        } catch (Exception erro) {
            throw new SQLException("Não foi possível preparar a pasta do banco.", erro);
        }

        Connection conexao = DriverManager.getConnection("jdbc:sqlite:" + arquivo);
        try (Statement comando = conexao.createStatement()) {
            comando.execute("PRAGMA foreign_keys = ON");
            comando.execute("PRAGMA busy_timeout = 5000");
        }
        return conexao;
    }

    public Path getArquivo() {
        return arquivo;
    }
}
