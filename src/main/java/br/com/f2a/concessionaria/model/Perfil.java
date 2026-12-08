package br.com.f2a.concessionaria.model;

import java.util.Locale;

/**
 * Quem entra no sistema e qual pagina abre.
 *
 * GESTOR abre o menu completo de administracao. VENDEDOR abre o painel
 * compartilhado pela equipe de vendas (veiculos, clientes, vendas e
 * comissao), com uma unica credencial para toda a equipe.
 */
public enum Perfil {
    GESTOR("admin", "Administrador"),
    VENDEDOR("vendedor", "Área de vendedores");

    private final String usuario;
    private final String descricao;

    Perfil(String usuario, String descricao) {
        this.usuario = usuario;
        this.descricao = descricao;
    }

    /** Nome digitado na tela de login. */
    public String getUsuario() {
        return usuario;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Acha o perfil pelo usuario digitado, sem diferenciar maiusculas. Nulo se nao existir. */
    public static Perfil doUsuario(String usuario) {
        if (usuario == null) {
            return null;
        }
        String digitado = usuario.trim().toLowerCase(Locale.ROOT);
        for (Perfil perfil : values()) {
            if (perfil.usuario.equals(digitado)) {
                return perfil;
            }
        }
        return null;
    }
}
