package br.com.f2a.concessionaria.repository.jdbc;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** Confere contagens e execução dos relatórios sem alterar a base. */
public class VerificarBancoDemo {

    public static void main(String[] args) throws Exception {
        Path arquivo = args.length == 0
                ? Path.of("dados", "demo", "concessionaria_demo.db")
                : Path.of(args[0]);
        ConexaoBanco banco = new ConexaoBanco(arquivo);
        try (Connection conexao = banco.abrir(); Statement comando = conexao.createStatement()) {
            for (String tabela : new String[] {"clientes", "vendedores", "veiculos", "vendas"}) {
                try (ResultSet resultado = comando.executeQuery("SELECT count(*) FROM " + tabela)) {
                    System.out.println(tabela + ": " + resultado.getInt(1));
                }
            }
            try (ResultSet resultado = comando.executeQuery("PRAGMA integrity_check")) {
                System.out.println("integridade: " + resultado.getString(1));
            }
            int violacoes = 0;
            try (ResultSet resultado = comando.executeQuery("PRAGMA foreign_key_check")) {
                while (resultado.next()) violacoes++;
            }
            System.out.println("violacoes_fk: " + violacoes);
        }

        RelatorioRepository relatorios = new RelatorioRepository(banco);
        for (var definicao : relatorios.listar()) {
            var resultado = relatorios.executar(definicao.codigo(),
                    definicao.pedeMesAno() ? 2 : null,
                    definicao.pedeMesAno() ? 2025 : null);
            System.out.println(definicao.codigo() + ": " + resultado.linhas().size() + " linha(s)");
        }
    }
}
