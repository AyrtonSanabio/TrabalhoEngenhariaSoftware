package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.model.Vendedor;

/** A senha do vendedor no vendedores.txt: so hash, e arquivo antigo continua valido. */
class CredencialVendedorTxtTest {

    private static final String SENHA = "Carro#Azul2026";

    @TempDir
    Path pasta;

    @Test
    void exportaSoOHashEReimportaComASenhaConferindo() throws IOException {
        VendedorRepository vendedores = new VendedorRepository();
        Vendedor comSenha = new Vendedor("V001", "Carlos Souza", "98765432100");
        comSenha.definirSenha(SENHA.toCharArray());
        vendedores.salvar(comSenha);
        vendedores.salvar(new Vendedor("V002", "Beatriz Lima", "11122233344"));

        exportador(vendedores).exportarTudo();
        String conteudo = Files.readString(pasta.resolve("vendedores.txt"), StandardCharsets.UTF_8);

        assertFalse(conteudo.contains(SENHA), "senha nao pode ir para o arquivo");
        assertTrue(conteudo.contains("pbkdf2-sha256$"));
        assertTrue(conteudo.lines().findFirst().orElseThrow().endsWith(";Credencial"));

        VendedorRepository lidos = new VendedorRepository();
        importador(lidos).carregarTudo();

        assertTrue(lidos.buscarPorCodigo("V001").confereSenha(SENHA.toCharArray()));
        assertFalse(lidos.buscarPorCodigo("V002").possuiSenha());
    }

    @Test
    void arquivoAntigoSemColunaDeCredencialContinuaImportavel() throws IOException {
        Files.write(pasta.resolve("vendedores.txt"), List.of(
                "Codigo;Nome;CPF;Telefone;E-mail;Salario fixo;Comissao %;Situacao",
                "V001;Carlos Souza;98765432100;;;1500,00;2,5;Ativo",
                "V002;Beatriz Lima;11122233344;;;0;3;Inativo"), StandardCharsets.UTF_8);
        VendedorRepository lidos = new VendedorRepository();

        importador(lidos).carregarTudo();

        assertEquals(2, lidos.listarTodos().size());
        Vendedor antigo = lidos.buscarPorCodigo("V001");
        assertNotNull(antigo);
        assertEquals(new BigDecimal("2.5"), antigo.getComissaoPercentual());
        assertFalse(antigo.possuiSenha(), "fica sem acesso ate definir senha");
        assertFalse(antigo.confereSenha("V001".toCharArray()));
    }

    @Test
    void senhaEmTextoPuroNoArquivoEDescartadaSemAparecerNoLog() throws IOException {
        Files.write(pasta.resolve("vendedores.txt"), List.of(
                "Codigo;Nome;CPF;Telefone;E-mail;Salario fixo;Comissao %;Situacao;Credencial",
                "V001;Carlos Souza;98765432100;;;1500,00;2,5;Ativo;" + SENHA), StandardCharsets.UTF_8);
        VendedorRepository lidos = new VendedorRepository();

        String log = capturarErros(() -> importador(lidos).carregarTudo());

        Vendedor vendedor = lidos.buscarPorCodigo("V001");
        assertNotNull(vendedor, "o vendedor continua importado");
        assertFalse(vendedor.possuiSenha());
        assertFalse(vendedor.confereSenha(SENHA.toCharArray()));
        assertTrue(log.contains("Credencial inválida"), log);
        assertFalse(log.contains(SENHA), log);
    }

    @Test
    void linhaIgnoradaNaoMostraACredencialNoLog() throws IOException {
        Vendedor modelo = new Vendedor("V001", "Carlos Souza", "98765432100");
        modelo.definirSenha(SENHA.toCharArray());
        String hash = modelo.getCredencial().emTexto();
        // Nome vazio faz a linha ser ignorada e o aviso repetir as colunas.
        Files.write(pasta.resolve("vendedores.txt"), List.of(
                "Codigo;Nome;CPF;Telefone;E-mail;Salario fixo;Comissao %;Situacao;Credencial",
                "V001;;98765432100;;;1500,00;2,5;Ativo;" + hash), StandardCharsets.UTF_8);

        String log = capturarErros(() -> importador(new VendedorRepository()).carregarTudo());

        assertTrue(log.contains("Linha ignorada em vendedores.txt"), log);
        assertTrue(log.contains("(protegida)"), log);
        assertFalse(log.contains(hash.split("\\$")[3]), log);
    }

    private ExportadorTxt exportador(VendedorRepository vendedores) {
        return new ExportadorTxt(pasta, new VeiculoRepository(), new ClienteRepository(), vendedores,
                new VendaRepositorio());
    }

    private ImportadorTxt importador(VendedorRepository vendedores) {
        return new ImportadorTxt(pasta, new VeiculoRepository(), new ClienteRepository(), vendedores,
                new VendaRepositorio());
    }

    private static String capturarErros(Runnable acao) {
        PrintStream original = System.err;
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        System.setErr(new PrintStream(saida, true, StandardCharsets.UTF_8));
        try {
            acao.run();
        } finally {
            System.setErr(original);
        }
        return saida.toString(StandardCharsets.UTF_8);
    }
}
