package br.com.f2a.concessionaria.repository.jdbc;

import java.nio.file.Files;
import java.nio.file.Path;

/** Comando explícito para recriar somente uma base de demonstração. */
public class PrepararBancoDemo {

    public static void main(String[] args) throws Exception {
        Path arquivo = args.length == 0
                ? Path.of("dados", "demo", "concessionaria_demo.db")
                : Path.of(args[0]);
        Path absoluto = arquivo.toAbsolutePath().normalize();
        String nome = absoluto.getFileName().toString().toLowerCase();
        if (!nome.contains("demo")) {
            throw new IllegalArgumentException("Por segurança, o arquivo deve conter 'demo' no nome.");
        }

        Files.deleteIfExists(absoluto);
        ConexaoBanco banco = new ConexaoBanco(absoluto);
        BancoDados.criarEstrutura(banco);
        BancoDados.popularDemonstracao(banco);
        System.out.println("Base de demonstração criada em: " + absoluto);
    }
}
