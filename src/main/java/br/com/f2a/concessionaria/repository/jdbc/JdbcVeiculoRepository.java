package br.com.f2a.concessionaria.repository.jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VeiculoRepository;

public class JdbcVeiculoRepository extends VeiculoRepository {

    static final String COLUNAS = "chassi, placa, marca, modelo, categoria, combustivel, cor, "
            + "ano_fabricacao, ano_modelo, quilometragem, valor_compra_centavos, preco_anunciado_centavos, "
            + "situacao, data_entrada, observacao";
    private final ConexaoBanco banco;

    public JdbcVeiculoRepository(ConexaoBanco banco) {
        this.banco = banco;
    }

    @Override
    public ResultadoGravacao salvar(Veiculo veiculo) {
        String sql = "INSERT INTO veiculos (" + COLUNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencher(comando, veiculo);
            comando.executeUpdate();
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "cadastrar o veículo");
        }
    }

    @Override
    public boolean existePorChassi(String chassi) {
        return buscarPorChassi(chassi) != null;
    }

    @Override
    public boolean existePorPlaca(String placa) {
        if (placa == null || placa.isBlank()) {
            return false;
        }
        try (Connection conexao = banco.abrir();
             PreparedStatement comando = conexao.prepareStatement("SELECT 1 FROM veiculos WHERE upper(placa)=upper(?)")) {
            comando.setString(1, placa.trim());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "consultar a placa");
        }
    }

    @Override
    public Veiculo buscarPorChassi(String chassi) {
        if (chassi == null) {
            return null;
        }
        String sql = "SELECT " + COLUNAS + " FROM veiculos WHERE upper(chassi)=upper(?)";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, chassi.trim());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? ler(resultado) : null;
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "buscar o veículo");
        }
    }

    @Override
    public List<Veiculo> listarTodos() {
        List<Veiculo> veiculos = new ArrayList<>();
        String sql = "SELECT " + COLUNAS + " FROM veiculos ORDER BY data_entrada DESC, marca, modelo";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                veiculos.add(ler(resultado));
            }
            return veiculos;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "listar os veículos");
        }
    }

    @Override
    public int total() {
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement("SELECT count(*) FROM veiculos");
             ResultSet resultado = comando.executeQuery()) {
            return resultado.next() ? resultado.getInt(1) : 0;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "contar os veículos");
        }
    }

    @Override
    public ResultadoGravacao atualizar(Veiculo veiculo) {
        String sql = "UPDATE veiculos SET placa=?, marca=?, modelo=?, categoria=?, combustivel=?, cor=?, "
                + "ano_fabricacao=?, ano_modelo=?, quilometragem=?, valor_compra_centavos=?, preco_anunciado_centavos=?, "
                + "situacao=?, data_entrada=?, observacao=? WHERE chassi=?";
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, veiculo.getPlaca());
            comando.setString(2, veiculo.getMarca());
            comando.setString(3, veiculo.getModelo());
            comando.setString(4, veiculo.getCategoria().name());
            comando.setString(5, veiculo.getCombustivel().name());
            comando.setString(6, veiculo.getCor());
            comando.setInt(7, veiculo.getAnoFabricacao());
            comando.setInt(8, veiculo.getAnoModelo());
            comando.setInt(9, veiculo.getQuilometragem());
            comando.setLong(10, DinheiroBanco.paraCentavos(veiculo.getValorCompra()));
            comando.setLong(11, DinheiroBanco.paraCentavos(veiculo.getValorVenda()));
            comando.setString(12, veiculo.getStatus().name());
            comando.setString(13, veiculo.getDataEntradaEstoque().toString());
            comando.setString(14, veiculo.getObservacao());
            comando.setString(15, veiculo.getChassi());
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Veículo não encontrado.");
            }
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "atualizar o veículo");
        }
    }

    @Override
    public ResultadoGravacao excluir(String chassi) {
        try (Connection conexao = banco.abrir();
             PreparedStatement comando = conexao.prepareStatement("DELETE FROM veiculos WHERE chassi = ?")) {
            comando.setString(1, chassi);
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Veículo não encontrado.");
            }
            return ResultadoGravacao.SUCESSO;
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "excluir o veículo");
        }
    }

    private static void preencher(PreparedStatement comando, Veiculo v) throws SQLException {
        comando.setString(1, v.getChassi());
        comando.setString(2, v.getPlaca());
        comando.setString(3, v.getMarca());
        comando.setString(4, v.getModelo());
        comando.setString(5, v.getCategoria().name());
        comando.setString(6, v.getCombustivel().name());
        comando.setString(7, v.getCor());
        comando.setInt(8, v.getAnoFabricacao());
        comando.setInt(9, v.getAnoModelo());
        comando.setInt(10, v.getQuilometragem());
        comando.setLong(11, DinheiroBanco.paraCentavos(v.getValorCompra()));
        comando.setLong(12, DinheiroBanco.paraCentavos(v.getValorVenda()));
        comando.setString(13, v.getStatus().name());
        comando.setString(14, v.getDataEntradaEstoque().toString());
        comando.setString(15, v.getObservacao());
    }

    static Veiculo ler(ResultSet r) throws SQLException {
        Veiculo v = new Veiculo(r.getString("chassi"), r.getString("marca"), r.getString("modelo"),
                CategoriaVeiculo.valueOf(r.getString("categoria")),
                Combustivel.valueOf(r.getString("combustivel")), r.getString("cor"),
                r.getInt("ano_fabricacao"), r.getInt("ano_modelo"),
                DinheiroBanco.deCentavos(r.getLong("valor_compra_centavos")),
                DinheiroBanco.deCentavos(r.getLong("preco_anunciado_centavos")));
        v.setPlaca(r.getString("placa"));
        v.setQuilometragem(r.getInt("quilometragem"));
        v.corrigirDataEntrada(LocalDate.parse(r.getString("data_entrada")));
        v.setObservacao(r.getString("observacao"));
        StatusVeiculo status = StatusVeiculo.valueOf(r.getString("situacao"));
        if (status == StatusVeiculo.RESERVADO) v.reservar();
        if (status == StatusVeiculo.EM_MANUTENCAO) v.enviarParaManutencao();
        if (status == StatusVeiculo.VENDIDO) v.marcarComoVendido();
        return v;
    }

}
