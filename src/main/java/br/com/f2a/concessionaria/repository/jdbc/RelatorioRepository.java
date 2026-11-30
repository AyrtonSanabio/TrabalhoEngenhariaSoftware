package br.com.f2a.concessionaria.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.com.f2a.concessionaria.model.RelatorioDefinicao;
import br.com.f2a.concessionaria.model.RelatorioResultado;

public class RelatorioRepository {

    private record Consulta(RelatorioDefinicao definicao, String sql) {
    }

    private final ConexaoBanco banco;
    private final Map<String, Consulta> consultas = new LinkedHashMap<>();

    public RelatorioRepository(ConexaoBanco banco) {
        this.banco = banco;
        adicionarConsultas();
    }

    public List<RelatorioDefinicao> listar() {
        return consultas.values().stream().map(Consulta::definicao).toList();
    }

    public RelatorioResultado executar(String codigo, Integer mes, Integer ano) {
        Consulta consulta = consultas.get(codigo);
        if (consulta == null) {
            throw new IllegalArgumentException("Relatório desconhecido: " + codigo);
        }
        if (consulta.definicao().pedeMesAno()
                && (mes == null || mes < 1 || mes > 12 || ano == null || ano < 1900)) {
            throw new IllegalArgumentException("Informe mês de 1 a 12 e um ano válido.");
        }

        try (Connection conexao = banco.abrir();
             PreparedStatement comando = conexao.prepareStatement(consulta.sql())) {
            if (consulta.definicao().pedeMesAno()) {
                comando.setInt(1, mes);
                comando.setInt(2, ano);
            }
            try (ResultSet resultado = comando.executeQuery()) {
                ResultSetMetaData meta = resultado.getMetaData();
                List<String> colunas = new ArrayList<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    colunas.add(meta.getColumnLabel(i));
                }
                List<List<Object>> linhas = new ArrayList<>();
                while (resultado.next()) {
                    List<Object> linha = new ArrayList<>();
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        linha.add(resultado.getObject(i));
                    }
                    linhas.add(linha);
                }
                return new RelatorioResultado(consulta.definicao(), colunas, linhas);
            }
        } catch (SQLException erro) {
            throw ErroBanco.converter(erro, "executar o relatório " + codigo);
        }
    }

    private void adicionar(String codigo, String titulo, String categoria, String explicacao,
                           boolean pedeMesAno, String sql) {
        RelatorioDefinicao definicao = new RelatorioDefinicao(
                codigo, titulo, categoria, explicacao, pedeMesAno);
        consultas.put(codigo, new Consulta(definicao, sql));
    }

    private void adicionarConsultas() {
        adicionar("J01", "Vendas, clientes e veículos", "Junção",
                "Mostra cada venda com o comprador e o veículo negociado.", false, """
                SELECT ve.id AS "Venda", ve.data_venda AS "Data", c.nome AS "Cliente",
                       v.marca || ' ' || v.modelo AS "Veículo", ve.valor_venda_centavos / 100.0 AS "Valor vendido"
                  FROM vendas ve
                  JOIN clientes c ON c.cpf = ve.cliente_cpf
                  JOIN veiculos v ON v.chassi = ve.veiculo_chassi
                 ORDER BY ve.data_venda DESC
                """);
        adicionar("J02", "Vendas por responsável", "Junção",
                "Identifica o vendedor responsável e a comissão registrada em cada venda.", false, """
                SELECT ve.id AS "Venda", ve.data_venda AS "Data", d.codigo AS "Código",
                       d.nome AS "Vendedor", ve.valor_venda_centavos / 100.0 AS "Valor vendido",
                       ve.valor_comissao_centavos / 100.0 AS "Comissão"
                  FROM vendas ve
                  JOIN vendedores d ON d.codigo = ve.vendedor_codigo
                 ORDER BY ve.data_venda DESC
                """);
        adicionar("J03", "Veículos vendidos e compradores", "Junção",
                "Relaciona chassi, veículo, comprador e contato das unidades vendidas.", false, """
                SELECT v.chassi AS "Chassi", v.marca AS "Marca", v.modelo AS "Modelo",
                       c.nome AS "Comprador", c.telefone AS "Telefone"
                  FROM veiculos v
                  JOIN vendas ve ON ve.veiculo_chassi = v.chassi
                  JOIN clientes c ON c.cpf = ve.cliente_cpf
                 WHERE v.situacao = 'VENDIDO'
                 ORDER BY v.marca, v.modelo
                """);

        adicionar("G01", "Desempenho por vendedor", "Agrupamento",
                "Soma quantidade, valor vendido e comissão por vendedor.", false, """
                SELECT d.codigo AS "Código", d.nome AS "Vendedor", COUNT(ve.id) AS "Quantidade",
                       COALESCE(SUM(ve.valor_venda_centavos), 0) / 100.0 AS "Total vendido",
                       COALESCE(SUM(ve.valor_comissao_centavos), 0) / 100.0 AS "Total comissão"
                  FROM vendedores d
                  LEFT JOIN vendas ve ON ve.vendedor_codigo = d.codigo
                 GROUP BY d.codigo, d.nome
                 ORDER BY "Total vendido" DESC
                """);
        adicionar("G02", "Vendas por marca", "Agrupamento",
                "Agrupa as vendas por marca e calcula quantidade e valor total.", false, """
                SELECT v.marca AS "Marca", COUNT(ve.id) AS "Quantidade",
                       SUM(ve.valor_venda_centavos) / 100.0 AS "Total vendido"
                  FROM vendas ve
                  JOIN veiculos v ON v.chassi = ve.veiculo_chassi
                 GROUP BY v.marca
                 ORDER BY "Total vendido" DESC
                """);
        adicionar("G03", "Clientes recorrentes", "Agrupamento com HAVING",
                "Lista somente clientes com mais de uma compra.", false, """
                SELECT c.cpf AS "CPF", c.nome AS "Cliente", COUNT(ve.id) AS "Compras",
                       SUM(ve.valor_venda_centavos) / 100.0 AS "Total comprado"
                  FROM clientes c
                  JOIN vendas ve ON ve.cliente_cpf = c.cpf
                 GROUP BY c.cpf, c.nome
                HAVING COUNT(ve.id) > 1
                 ORDER BY "Compras" DESC, c.nome
                """);

        adicionar("D01", "Vendas de um mês", "Função de data",
                "Filtra vendas pelo mês e ano extraídos da data registrada.", true, """
                SELECT ve.id AS "Venda", ve.data_venda AS "Data", c.nome AS "Cliente",
                       ve.valor_venda_centavos / 100.0 AS "Valor vendido"
                  FROM vendas ve
                  JOIN clientes c ON c.cpf = ve.cliente_cpf
                 WHERE CAST(strftime('%m', ve.data_venda) AS INTEGER) = ?
                   AND CAST(strftime('%Y', ve.data_venda) AS INTEGER) = ?
                 ORDER BY ve.data_venda
                """);
        adicionar("D02", "Permanência no estoque", "Função de data",
                "Calcula quantos dias cada veículo permaneceu ou permanece no estoque.", false, """
                SELECT v.chassi AS "Chassi", v.marca || ' ' || v.modelo AS "Veículo",
                       v.data_entrada AS "Entrada", COALESCE(ve.data_venda, date('now')) AS "Saída/referência",
                       CAST(julianday(COALESCE(ve.data_venda, date('now'))) - julianday(v.data_entrada) AS INTEGER)
                           AS "Dias no estoque"
                  FROM veiculos v
                  LEFT JOIN vendas ve ON ve.veiculo_chassi = v.chassi
                 ORDER BY "Dias no estoque" DESC
                """);
        adicionar("D03", "Vendas mensais", "Função de data",
                "Agrupa quantidade e valor por mês e ano usando strftime.", false, """
                SELECT strftime('%Y', data_venda) AS "Ano", strftime('%m', data_venda) AS "Mês",
                       COUNT(*) AS "Quantidade", SUM(valor_venda_centavos) / 100.0 AS "Total vendido"
                  FROM vendas
                 GROUP BY strftime('%Y', data_venda), strftime('%m', data_venda)
                 ORDER BY "Ano", "Mês"
                """);

        adicionar("S01", "Preço acima da média", "Subconsulta",
                "Lista veículos cujo preço anunciado está acima da média do estoque.", false, """
                SELECT chassi AS "Chassi", marca AS "Marca", modelo AS "Modelo",
                       preco_anunciado_centavos / 100.0 AS "Preço anunciado"
                  FROM veiculos
                 WHERE preco_anunciado_centavos > (SELECT AVG(preco_anunciado_centavos) FROM veiculos)
                 ORDER BY preco_anunciado_centavos DESC
                """);
        adicionar("S02", "Vendedores acima da média", "Subconsulta",
                "Compara o total de cada vendedor com a média dos totais vendidos.", false, """
                WITH totais AS (
                    SELECT vendedor_codigo, SUM(valor_venda_centavos) AS total
                      FROM vendas GROUP BY vendedor_codigo
                )
                SELECT d.codigo AS "Código", d.nome AS "Vendedor", t.total / 100.0 AS "Total vendido"
                  FROM totais t
                  JOIN vendedores d ON d.codigo = t.vendedor_codigo
                 WHERE t.total > (SELECT AVG(total) FROM totais)
                 ORDER BY t.total DESC
                """);
        adicionar("S03", "Clientes sem compras", "Subconsulta",
                "Encontra clientes para os quais não existe venda registrada.", false, """
                SELECT c.cpf AS "CPF", c.nome AS "Cliente", c.telefone AS "Telefone"
                  FROM clientes c
                 WHERE NOT EXISTS (SELECT 1 FROM vendas ve WHERE ve.cliente_cpf = c.cpf)
                 ORDER BY c.nome
                """);
    }
}
