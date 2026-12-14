package br.com.f2a.concessionaria.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import br.com.f2a.concessionaria.model.CredencialVendedor;
import br.com.f2a.concessionaria.model.Perfil;
import br.com.f2a.concessionaria.repository.AcessoRepository;

/** Senhas de acesso por perfil na tabela acessos, sempre como hash PBKDF2. */
public class JdbcAcessoRepository extends AcessoRepository {

    private final ConexaoBanco banco;

    public JdbcAcessoRepository(ConexaoBanco banco) {
        this.banco = banco;
    }

    @Override
    public boolean existe(Perfil perfil) {
        try (Connection conexao = banco.abrir();
             PreparedStatement comando = conexao.prepareStatement("SELECT 1 FROM acessos WHERE perfil = ?")) {
            comando.setString(1, perfil.name());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "consultar o cadastro de acesso");
        }
    }

    @Override
    public CredencialVendedor buscar(Perfil perfil) {
        try (Connection conexao = banco.abrir();
             PreparedStatement comando = conexao.prepareStatement(
                     "SELECT credencial FROM acessos WHERE perfil = ?")) {
            comando.setString(1, perfil.name());
            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }
                try {
                    return CredencialVendedor.deTexto(resultado.getString("credencial"));
                } catch (IllegalArgumentException erro) {
                    // Falha fechada: credencial corrompida nao abre o sistema.
                    System.err.println("Credencial de acesso inválida para o perfil " + perfil.name() + ".");
                    return null;
                }
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "consultar o acesso");
        }
    }

    @Override
    public void salvarTodas(Map<Perfil, CredencialVendedor> novas) {
        String sql = "INSERT INTO acessos (perfil, credencial) VALUES (?, ?) "
                + "ON CONFLICT(perfil) DO UPDATE SET credencial = excluded.credencial";
        try (Connection conexao = banco.abrir()) {
            conexao.setAutoCommit(false);
            try (PreparedStatement comando = conexao.prepareStatement(sql)) {
                for (Map.Entry<Perfil, CredencialVendedor> item : novas.entrySet()) {
                    comando.setString(1, item.getKey().name());
                    comando.setString(2, item.getValue().emTexto());
                    comando.executeUpdate();
                }
                conexao.commit();
            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "gravar o acesso");
        }
    }
}
