package br.com.f2a.concessionaria.repository.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import br.com.f2a.concessionaria.controller.AcessoController;
import br.com.f2a.concessionaria.model.Perfil;

class AcessoCorrompidoTest {
    @TempDir Path pasta;

    @ParameterizedTest
    @EnumSource(Perfil.class)
    void reiniciarNaoSubstituiCredencialCorrompidaPorSenhaPublica(Perfil perfil) throws Exception {
        ConexaoBanco banco = new ConexaoBanco(pasta.resolve("acessos.db"));
        BancoDados.criarEstrutura(banco);
        new AcessoController(new JdbcAcessoRepository(banco)).garantirSenhasIniciais();
        String corrompida = "pbkdf2-sha256$invalida";
        try (var conexao = banco.abrir(); var comando = conexao.prepareStatement(
                "UPDATE acessos SET credencial=? WHERE perfil=?")) {
            comando.setString(1, corrompida);
            comando.setString(2, perfil.name());
            comando.executeUpdate();
        }

        AcessoController reaberto = new AcessoController(new JdbcAcessoRepository(banco));
        reaberto.garantirSenhasIniciais();
        String inicial = perfil == Perfil.GESTOR
                ? AcessoController.SENHA_INICIAL_ADMIN : AcessoController.SENHA_INICIAL_VENDEDOR;
        assertThrows(IllegalArgumentException.class, () -> reaberto.entrar(perfil.getUsuario(), inicial.toCharArray()));
        try (var conexao = banco.abrir(); var comando = conexao.prepareStatement(
                "SELECT credencial FROM acessos WHERE perfil=?")) {
            comando.setString(1, perfil.name());
            try (var r = comando.executeQuery()) {
                assertTrue(r.next());
                assertEquals(corrompida, r.getString(1));
            }
        }
    }
}
