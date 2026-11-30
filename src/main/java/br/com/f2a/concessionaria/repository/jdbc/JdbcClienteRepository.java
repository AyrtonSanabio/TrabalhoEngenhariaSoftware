package br.com.f2a.concessionaria.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;

public class JdbcClienteRepository extends ClienteRepository {

    private final ConexaoBanco banco;

    public JdbcClienteRepository(ConexaoBanco banco) {
        this.banco = banco;
    }

    @Override
    public boolean existePorCpf(String cpf) {
        return buscarPorCpf(cpf) != null;
    }

    @Override
    public ResultadoGravacao salvar(Cliente cliente) {
        String sql = "INSERT INTO clientes (cpf, nome, telefone, email) VALUES (?, ?, ?, ?)";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencher(comando, cliente);
            comando.executeUpdate();
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "cadastrar o cliente");
        }
    }

    @Override
    public Cliente buscarPorCpf(String cpf) {
        if (cpf == null) {
            return null;
        }
        String sql = "SELECT cpf, nome, telefone, email FROM clientes WHERE cpf = ?";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, cpf.trim());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? ler(resultado) : null;
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "buscar o cliente");
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT cpf, nome, telefone, email FROM clientes ORDER BY nome";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                clientes.add(ler(resultado));
            }
            return clientes;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "listar os clientes");
        }
    }

    @Override
    public ResultadoGravacao atualizar(Cliente cliente) {
        String sql = "UPDATE clientes SET nome = ?, telefone = ?, email = ? WHERE cpf = ?";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, cliente.getNome());
            comando.setString(2, cliente.getTelefone());
            comando.setString(3, cliente.getEmail());
            comando.setString(4, cliente.getCpf());
            exigirAlteracao(comando.executeUpdate());
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "atualizar o cliente");
        }
    }

    @Override
    public ResultadoGravacao excluir(String cpf) {
        String sql = "DELETE FROM clientes WHERE cpf = ?";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, cpf);
            exigirAlteracao(comando.executeUpdate());
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "excluir o cliente");
        }
    }

    private static void preencher(PreparedStatement comando, Cliente cliente) throws SQLException {
        comando.setString(1, cliente.getCpf());
        comando.setString(2, cliente.getNome());
        comando.setString(3, cliente.getTelefone());
        comando.setString(4, cliente.getEmail());
    }

    static Cliente ler(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente(resultado.getString("nome"), resultado.getString("cpf"));
        cliente.setTelefone(resultado.getString("telefone"));
        cliente.setEmail(resultado.getString("email"));
        return cliente;
    }

    private static void exigirAlteracao(int quantidade) {
        if (quantidade == 0) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
    }
}
