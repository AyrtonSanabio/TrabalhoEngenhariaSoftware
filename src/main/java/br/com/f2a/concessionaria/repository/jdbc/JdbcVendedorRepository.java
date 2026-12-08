package br.com.f2a.concessionaria.repository.jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.CredencialVendedor;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VendedorRepository;

public class JdbcVendedorRepository extends VendedorRepository {

    private static final String COLUNAS = "codigo, nome, cpf, telefone, email, salario_fixo_centavos, comissao_percentual, ativo, credencial";
    private final ConexaoBanco banco;

    public JdbcVendedorRepository(ConexaoBanco banco) {
        this.banco = banco;
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return buscarPorCodigo(codigo) != null;
    }

    @Override
    public ResultadoGravacao salvar(Vendedor vendedor) {
        String sql = "INSERT INTO vendedores (" + COLUNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencher(comando, vendedor);
            comando.executeUpdate();
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "cadastrar o vendedor");
        }
    }

    @Override
    public Vendedor buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        String sql = "SELECT " + COLUNAS + " FROM vendedores WHERE upper(codigo) = upper(?)";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, codigo.trim());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? ler(resultado) : null;
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "buscar o vendedor");
        }
    }

    @Override
    public List<Vendedor> listarTodos() {
        List<Vendedor> vendedores = new ArrayList<>();
        String sql = "SELECT " + COLUNAS + " FROM vendedores ORDER BY nome";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                vendedores.add(ler(resultado));
            }
            return vendedores;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "listar os vendedores");
        }
    }

    @Override
    public ResultadoGravacao atualizar(Vendedor vendedor) {
        String sql = "UPDATE vendedores SET nome=?, cpf=?, telefone=?, email=?, salario_fixo_centavos=?, "
                + "comissao_percentual=?, ativo=?, credencial=? WHERE codigo=?";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, vendedor.getNome());
            comando.setString(2, vendedor.getCpf());
            comando.setString(3, vendedor.getTelefone());
            comando.setString(4, vendedor.getEmail());
            comando.setLong(5, DinheiroBanco.paraCentavos(vendedor.getSalarioFixo()));
            comando.setBigDecimal(6, vendedor.getComissaoPercentual());
            comando.setInt(7, vendedor.isAtivo() ? 1 : 0);
            comando.setString(8, credencialEmTexto(vendedor));
            comando.setString(9, vendedor.getCodigo());
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Vendedor não encontrado.");
            }
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "atualizar o vendedor");
        }
    }

    @Override
    public ResultadoGravacao excluir(String codigo) {
        try (Connection conexao = banco.abrir();
             PreparedStatement comando = conexao.prepareStatement("DELETE FROM vendedores WHERE codigo = ?")) {
            comando.setString(1, codigo);
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Vendedor não encontrado.");
            }
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "excluir o vendedor");
        }
    }

    private static void preencher(PreparedStatement comando, Vendedor vendedor) throws SQLException {
        comando.setString(1, vendedor.getCodigo());
        comando.setString(2, vendedor.getNome());
        comando.setString(3, vendedor.getCpf());
        comando.setString(4, vendedor.getTelefone());
        comando.setString(5, vendedor.getEmail());
        comando.setLong(6, DinheiroBanco.paraCentavos(vendedor.getSalarioFixo()));
        comando.setBigDecimal(7, vendedor.getComissaoPercentual());
        comando.setInt(8, vendedor.isAtivo() ? 1 : 0);
        comando.setString(9, credencialEmTexto(vendedor));
    }

    private static String credencialEmTexto(Vendedor vendedor) {
        return vendedor.getCredencial() == null ? null : vendedor.getCredencial().emTexto();
    }

    static Vendedor ler(ResultSet resultado) throws SQLException {
        Vendedor vendedor = new Vendedor(resultado.getString("codigo"), resultado.getString("nome"),
                resultado.getString("cpf"));
        vendedor.setTelefone(resultado.getString("telefone"));
        vendedor.setEmail(resultado.getString("email"));
        vendedor.setSalarioFixo(DinheiroBanco.deCentavos(resultado.getLong("salario_fixo_centavos")));
        vendedor.setComissaoPercentual(decimal(resultado, "comissao_percentual"));
        if (resultado.getInt("ativo") == 0) {
            vendedor.inativar();
        }
        String credencial = resultado.getString("credencial");
        if (credencial != null && !credencial.isBlank()) {
            try {
                vendedor.restaurarCredencial(CredencialVendedor.deTexto(credencial));
            } catch (IllegalArgumentException erro) {
                // Falha fechada: credencial corrompida vira "sem senha" (sem acesso),
                // e o vendedor continua aparecendo nas listagens e vendas.
                System.err.println("Credencial inválida para o vendedor " + vendedor.getCodigo()
                        + ": acesso à comissão bloqueado até definir nova senha.");
            }
        }
        return vendedor;
    }

    private static BigDecimal decimal(ResultSet resultado, String coluna) throws SQLException {
        return new BigDecimal(resultado.getString(coluna));
    }
}
