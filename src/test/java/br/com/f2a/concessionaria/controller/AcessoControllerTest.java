package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.Perfil;
import br.com.f2a.concessionaria.repository.AcessoRepository;

/** Login: a credencial decide a pagina. */
class AcessoControllerTest {

    private static final String ADMIN = AcessoController.SENHA_INICIAL_ADMIN;
    private static final String VENDAS = AcessoController.SENHA_INICIAL_VENDEDOR;

    private AcessoRepository repositorio;
    private AcessoController acessos;

    @BeforeEach
    void preparar() {
        repositorio = new AcessoRepository();
        acessos = new AcessoController(repositorio);
        acessos.garantirSenhasIniciais();
    }

    @Test
    void credencialDecideAPagina() {
        assertEquals(Perfil.GESTOR, acessos.entrar("admin", ADMIN.toCharArray()));
        assertEquals(Perfil.VENDEDOR, acessos.entrar(" Vendedor ", VENDAS.toCharArray()));
    }

    @Test
    void semSenhasIniciaisNinguemEntra() {
        AcessoController vazio = new AcessoController(new AcessoRepository());

        assertThrows(IllegalArgumentException.class, () -> vazio.entrar("admin", ADMIN.toCharArray()));
    }

    @Test
    void senhaInicialFicaGuardadaSoComoHash() {
        String gravado = repositorio.buscar(Perfil.GESTOR).emTexto();

        assertFalse(gravado.contains(ADMIN));
    }

    @Test
    void senhaDeUmPerfilNaoAbreOOutro() {
        assertThrows(IllegalArgumentException.class, () -> acessos.entrar("admin", VENDAS.toCharArray()));
        assertThrows(IllegalArgumentException.class, () -> acessos.entrar("vendedor", ADMIN.toCharArray()));
    }

    @Test
    void usuarioInexistenteESenhaErradaTemAMesmaMensagem() {
        String senhaErrada = assertThrows(IllegalArgumentException.class,
                () -> acessos.entrar("admin", "errada#123".toCharArray())).getMessage();
        String usuarioErrado = assertThrows(IllegalArgumentException.class,
                () -> acessos.entrar("gerente", ADMIN.toCharArray())).getMessage();

        assertEquals("Usuário ou senha inválidos.", senhaErrada);
        assertEquals(senhaErrada, usuarioErrado);
        assertFalse(senhaErrada.contains("errada#123"));
    }

    @Test
    void camposVaziosPedemUsuarioESenha() {
        assertEquals("Informe o usuário e a senha.", assertThrows(IllegalArgumentException.class,
                () -> acessos.entrar("", ADMIN.toCharArray())).getMessage());
        assertEquals("Informe o usuário e a senha.", assertThrows(IllegalArgumentException.class,
                () -> acessos.entrar("admin", new char[0])).getMessage());
    }

    @Test
    void administradorTrocaASenhaDaAreaDeVendedores() {
        String nova = "Outra#Equipe2027";

        acessos.trocarSenha(Perfil.VENDEDOR, nova.toCharArray(), nova.toCharArray());

        assertEquals(Perfil.VENDEDOR, acessos.entrar("vendedor", nova.toCharArray()));
        assertThrows(IllegalArgumentException.class, () -> acessos.entrar("vendedor", VENDAS.toCharArray()));
    }

    @Test
    void senhaTrocadaNaoVoltaParaAInicialAoReabrir() {
        String nova = "Nova#Gestao2027";
        acessos.trocarSenha(Perfil.GESTOR, nova.toCharArray(), nova.toCharArray());

        // Sistema reaberto: garantirSenhasIniciais roda de novo.
        AcessoController reaberto = new AcessoController(repositorio);
        reaberto.garantirSenhasIniciais();

        assertEquals(Perfil.GESTOR, reaberto.entrar("admin", nova.toCharArray()));
        assertThrows(IllegalArgumentException.class, () -> reaberto.entrar("admin", ADMIN.toCharArray()));
    }

    @Test
    void trocaRecusaSenhaDoOutroPerfilConfirmacaoErradaESenhaFraca() {
        assertThrows(IllegalArgumentException.class,
                () -> acessos.trocarSenha(Perfil.VENDEDOR, ADMIN.toCharArray(), ADMIN.toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> acessos.trocarSenha(Perfil.VENDEDOR, "Outra#Equipe2027".toCharArray(),
                        "Outra#Equipe2028".toCharArray()));
        assertThrows(IllegalArgumentException.class,
                () -> acessos.trocarSenha(Perfil.VENDEDOR, "vendedor".toCharArray(), "vendedor".toCharArray()));

        assertEquals(Perfil.VENDEDOR, acessos.entrar("vendedor", VENDAS.toCharArray()));
    }
}
