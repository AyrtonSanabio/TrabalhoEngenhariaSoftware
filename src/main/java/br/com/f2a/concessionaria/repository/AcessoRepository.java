package br.com.f2a.concessionaria.repository;

import java.util.EnumMap;
import java.util.Map;

import br.com.f2a.concessionaria.model.CredencialVendedor;
import br.com.f2a.concessionaria.model.Perfil;

/**
 * Guarda as senhas de acesso ao sistema (uma por perfil), ja protegidas como
 * hash. Esta versao fica so na memoria e serve aos testes; o sistema usa a
 * JdbcAcessoRepository, que grava no SQLite.
 */
public class AcessoRepository {

    private final Map<Perfil, CredencialVendedor> credenciais = new EnumMap<>(Perfil.class);

    /** Credencial do perfil, ou nulo se ainda nao foi definida. */
    public CredencialVendedor buscar(Perfil perfil) {
        return credenciais.get(perfil);
    }

    /** Distingue cadastro ausente de uma credencial que não pode ser lida. */
    public boolean existe(Perfil perfil) {
        return credenciais.containsKey(perfil);
    }

    /** Grava varias de uma vez: ou todas entram, ou nenhuma. */
    public void salvarTodas(Map<Perfil, CredencialVendedor> novas) {
        credenciais.putAll(novas);
    }

    public void salvar(Perfil perfil, CredencialVendedor credencial) {
        salvarTodas(Map.of(perfil, credencial));
    }
}
