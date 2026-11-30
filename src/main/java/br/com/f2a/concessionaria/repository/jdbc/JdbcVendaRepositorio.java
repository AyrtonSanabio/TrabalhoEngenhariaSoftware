package br.com.f2a.concessionaria.repository.jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VendaRepositorio;

public class JdbcVendaRepositorio extends VendaRepositorio {

    private final ConexaoBanco banco;

    public JdbcVendaRepositorio(ConexaoBanco banco) {
        this.banco = banco;
    }

    /** Grava a venda e muda o estoque na mesma transação. */
    @Override
    public ResultadoGravacao salvar(Venda venda) {
        String atualizarVeiculo = "UPDATE veiculos SET situacao='VENDIDO' "
                + "WHERE chassi=? AND situacao='DISPONIVEL'";
        String inserirVenda = "INSERT INTO vendas (cliente_cpf, veiculo_chassi, vendedor_codigo, "
                + "valor_venda_centavos, data_venda, comissao_percentual, valor_comissao_centavos) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = banco.abrir()) {
            conexao.setAutoCommit(false);
            try (PreparedStatement altera = conexao.prepareStatement(atualizarVeiculo);
                 PreparedStatement insere = conexao.prepareStatement(inserirVenda)) {
                altera.setString(1, venda.getVeiculo().getChassi());
                if (altera.executeUpdate() != 1) {
                    throw new IllegalStateException("Veículo não está disponível para venda.");
                }

                insere.setString(1, venda.getCliente().getCpf());
                insere.setString(2, venda.getVeiculo().getChassi());
                insere.setString(3, venda.getVendedor().getCodigo());
                insere.setLong(4, DinheiroBanco.paraCentavos(venda.getValor()));
                insere.setString(5, venda.getData().toString());
                insere.setBigDecimal(6, venda.getComissaoPercentual());
                insere.setLong(7, DinheiroBanco.paraCentavos(venda.getValorComissao()));
                insere.executeUpdate();
                conexao.commit();
                return ResultadoGravacao.SUCESSO;
            } catch (RuntimeException | SQLException erro) {
                conexao.rollback();
                venda.getVeiculo().retornarParaEstoque();
                if (erro instanceof IllegalStateException estado) {
                    throw estado;
                }
                if (erro instanceof SQLException sql) {
                    throw ErroBanco.converter(sql, "registrar a venda");
                }
                throw erro;
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException erro) {
            venda.getVeiculo().retornarParaEstoque();
            throw ErroBanco.converter(erro, "registrar a venda");
        }
    }

    @Override
    public List<Venda> listarTodos() {
        String sql = """
                SELECT v.id, v.valor_venda_centavos, v.data_venda, v.comissao_percentual, v.valor_comissao_centavos,
                       c.cpf AS c_cpf, c.nome AS c_nome, c.telefone AS c_telefone, c.email AS c_email,
                       d.codigo AS d_codigo, d.nome AS d_nome, d.cpf AS d_cpf,
                       d.telefone AS d_telefone, d.email AS d_email, d.salario_fixo_centavos,
                       d.comissao_percentual AS d_comissao, d.ativo,
                       e.chassi, e.placa, e.marca, e.modelo, e.categoria, e.combustivel, e.cor,
                       e.ano_fabricacao, e.ano_modelo, e.quilometragem, e.valor_compra_centavos,
                       e.preco_anunciado_centavos, e.situacao, e.data_entrada, e.observacao
                  FROM vendas v
                  JOIN clientes c ON c.cpf = v.cliente_cpf
                  JOIN vendedores d ON d.codigo = v.vendedor_codigo
                  JOIN veiculos e ON e.chassi = v.veiculo_chassi
                 ORDER BY v.data_venda DESC, v.id DESC
                """;
        List<Venda> vendas = new ArrayList<>();
        try (Connection conexao = banco.abrir(); PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet r = comando.executeQuery()) {
            while (r.next()) {
                Cliente cliente = new Cliente(r.getString("c_nome"), r.getString("c_cpf"));
                cliente.setTelefone(r.getString("c_telefone"));
                cliente.setEmail(r.getString("c_email"));

                Vendedor vendedor = new Vendedor(r.getString("d_codigo"), r.getString("d_nome"), r.getString("d_cpf"));
                vendedor.setTelefone(r.getString("d_telefone"));
                vendedor.setEmail(r.getString("d_email"));
                vendedor.setSalarioFixo(DinheiroBanco.deCentavos(r.getLong("salario_fixo_centavos")));
                vendedor.setComissaoPercentual(decimal(r, "d_comissao"));
                if (r.getInt("ativo") == 0) vendedor.inativar();

                Veiculo veiculo = JdbcVeiculoRepository.ler(r);
                vendas.add(Venda.reconstituir(r.getLong("id"), cliente, veiculo, vendedor,
                        DinheiroBanco.deCentavos(r.getLong("valor_venda_centavos")),
                        LocalDate.parse(r.getString("data_venda")),
                        decimal(r, "comissao_percentual"),
                        DinheiroBanco.deCentavos(r.getLong("valor_comissao_centavos"))));
            }
            return List.copyOf(vendas);
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "listar as vendas");
        }
    }

    private static BigDecimal decimal(ResultSet r, String coluna) throws SQLException {
        return new BigDecimal(r.getString(coluna));
    }
}
