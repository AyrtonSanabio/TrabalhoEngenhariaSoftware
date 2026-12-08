package br.com.f2a.concessionaria.controller;

import java.util.Arrays;

import br.com.f2a.concessionaria.model.CredencialVendedor;
import br.com.f2a.concessionaria.model.Perfil;
import br.com.f2a.concessionaria.repository.AcessoRepository;
import br.com.f2a.concessionaria.util.NormalizadorTexto;

/**
 * Entrada no sistema: decide, pela credencial, se abre a pagina do
 * administrador ou a dos vendedores.
 *
 * O banco novo recebe senhas iniciais conhecidas (uma por perfil), gravadas
 * so como hash. O administrador deve troca-las em "Senhas de acesso".
 * Os arrays de senha recebidos nao sao alterados: quem os criou (a tela)
 * apaga depois. Nenhuma mensagem repete a senha.
 */
public class AcessoController {

    /** Senha inicial do usuario admin, valida ate o administrador trocar. */
    public static final String SENHA_INICIAL_ADMIN = "Admin@2026";
    /** Senha inicial do usuario vendedor, valida ate o administrador trocar. */
    public static final String SENHA_INICIAL_VENDEDOR = "Vendas@2026";

    private final AcessoRepository repository;

    public AcessoController(AcessoRepository repository) {
        this.repository = repository;
    }

    /**
     * Grava a senha inicial de cada perfil que ainda nao tem senha. Perfil
     * que ja tem senha (inclusive trocada) nao e alterado.
     */
    public void garantirSenhasIniciais() {
        for (Perfil perfil : Perfil.values()) {
            if (repository.buscar(perfil) == null) {
                char[] inicial = senhaInicial(perfil).toCharArray();
                try {
                    repository.salvar(perfil, CredencialVendedor.criar(perfil.getUsuario(), inicial));
                } finally {
                    Arrays.fill(inicial, '\0');
                }
            }
        }
    }

    /**
     * Confere usuario e senha e devolve o perfil, que decide a pagina.
     * Usuario inexistente e senha errada recebem a mesma mensagem.
     */
    public Perfil entrar(String usuario, char[] senha) {
        if (NormalizadorTexto.estaVazio(usuario) || senha == null || senha.length == 0) {
            throw new IllegalArgumentException("Informe o usuário e a senha.");
        }
        Perfil perfil = Perfil.doUsuario(usuario);
        CredencialVendedor credencial = perfil == null ? null : repository.buscar(perfil);
        if (credencial == null || !credencial.confere(senha)) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }
        return perfil;
    }

    /**
     * Troca a senha de um perfil. Usado so pelo menu do administrador, que ja
     * entrou com a propria senha. As duas senhas continuam diferentes.
     */
    public void trocarSenha(Perfil perfil, char[] novaSenha, char[] confirmacao) {
        if (perfil == null) {
            throw new IllegalArgumentException("Escolha de qual acesso é a senha.");
        }
        if (novaSenha == null || novaSenha.length == 0) {
            throw new IllegalArgumentException("Informe a nova senha.");
        }
        if (confirmacao == null || !Arrays.equals(novaSenha, confirmacao)) {
            throw new IllegalArgumentException("A confirmação não confere com a senha.");
        }
        for (Perfil outro : Perfil.values()) {
            CredencialVendedor credencialOutro = repository.buscar(outro);
            if (outro != perfil && credencialOutro != null && credencialOutro.confere(novaSenha)) {
                throw new IllegalArgumentException(
                        "A senha do administrador e a da área de vendedores devem ser diferentes.");
            }
        }
        repository.salvar(perfil, CredencialVendedor.criar(perfil.getUsuario(), novaSenha));
    }

    private static String senhaInicial(Perfil perfil) {
        return perfil == Perfil.GESTOR ? SENHA_INICIAL_ADMIN : SENHA_INICIAL_VENDEDOR;
    }
}
