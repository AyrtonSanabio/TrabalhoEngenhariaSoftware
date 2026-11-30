# Catálogo das doze consultas SQL

## Como acessar

Na aplicação, abra **Relatórios SQL**, selecione o código e clique em **Executar consulta**. Somente D01 solicita mês e ano. Os valores monetários são somados em centavos e divididos por `100.0` apenas na apresentação do relatório.

## J01 — Vendas, clientes e veículos

- Categoria: junção.
- Pergunta: quem comprou qual veículo, em que data e por qual valor?
- Parâmetros: nenhum.
- Colunas: Venda, Data, Cliente, Veículo, Valor vendido.

```sql
SELECT ve.id AS "Venda", ve.data_venda AS "Data", c.nome AS "Cliente",
       v.marca || ' ' || v.modelo AS "Veículo",
       ve.valor_venda_centavos / 100.0 AS "Valor vendido"
FROM vendas ve
JOIN clientes c ON c.cpf = ve.cliente_cpf
JOIN veiculos v ON v.chassi = ve.veiculo_chassi
ORDER BY ve.data_venda DESC;
```

Exemplo: a base demo retorna 12 linhas; a mais recente relaciona Isabela Rocha ao BYD Dolphin por R$ 147.000,00. Conferência: buscar a mesma `venda.id` e comparar suas FKs com as PKs de clientes e veículos.

## J02 — Vendas por responsável

- Categoria: junção.
- Pergunta: qual vendedor respondeu por cada operação e qual comissão ficou registrada?
- Parâmetros: nenhum.
- Colunas: Venda, Data, Código, Vendedor, Valor vendido, Comissão.

```sql
SELECT ve.id AS "Venda", ve.data_venda AS "Data", d.codigo AS "Código",
       d.nome AS "Vendedor", ve.valor_venda_centavos / 100.0 AS "Valor vendido",
       ve.valor_comissao_centavos / 100.0 AS "Comissão"
FROM vendas ve
JOIN vendedores d ON d.codigo = ve.vendedor_codigo
ORDER BY ve.data_venda DESC;
```

Exemplo: 12 linhas; a venda do Dolphin mostra Rafael Dias e comissão de R$ 4.410,00. Conferência: `147000 * 3 / 100 = 4410`.

## J03 — Veículos vendidos e compradores

- Categoria: junção.
- Pergunta: quais veículos vendidos pertencem a cada comprador e qual o contato dele?
- Parâmetros: nenhum.
- Colunas: Chassi, Marca, Modelo, Comprador, Telefone.

```sql
SELECT v.chassi AS "Chassi", v.marca AS "Marca", v.modelo AS "Modelo",
       c.nome AS "Comprador", c.telefone AS "Telefone"
FROM veiculos v
JOIN vendas ve ON ve.veiculo_chassi = v.chassi
JOIN clientes c ON c.cpf = ve.cliente_cpf
WHERE v.situacao = 'VENDIDO'
ORDER BY v.marca, v.modelo;
```

Exemplo: 12 linhas, exatamente o número de veículos vendidos. Conferência: comparar `COUNT(*)` desse resultado com `SELECT COUNT(*) FROM veiculos WHERE situacao='VENDIDO'`.

## G01 — Desempenho por vendedor

- Categoria: `GROUP BY`, `COUNT`, `SUM` e `LEFT JOIN`.
- Pergunta: quantas vendas e quais totais cada vendedor alcançou?
- Parâmetros: nenhum.
- Colunas: Código, Vendedor, Quantidade, Total vendido, Total comissão.

```sql
SELECT d.codigo AS "Código", d.nome AS "Vendedor", COUNT(ve.id) AS "Quantidade",
       COALESCE(SUM(ve.valor_venda_centavos), 0) / 100.0 AS "Total vendido",
       COALESCE(SUM(ve.valor_comissao_centavos), 0) / 100.0 AS "Total comissão"
FROM vendedores d
LEFT JOIN vendas ve ON ve.vendedor_codigo = d.codigo
GROUP BY d.codigo, d.nome
ORDER BY "Total vendido" DESC;
```

Exemplo: 10 linhas, inclusive vendedor sem venda; Rafael Dias aparece com R$ 332.000,00. Conferência: somar manualmente suas vendas de R$ 185.000,00 e R$ 147.000,00.

## G02 — Vendas por marca

- Categoria: `GROUP BY`, `COUNT` e `SUM`.
- Pergunta: quais marcas geraram mais operações e receita?
- Parâmetros: nenhum.
- Colunas: Marca, Quantidade, Total vendido.

```sql
SELECT v.marca AS "Marca", COUNT(ve.id) AS "Quantidade",
       SUM(ve.valor_venda_centavos) / 100.0 AS "Total vendido"
FROM vendas ve
JOIN veiculos v ON v.chassi = ve.veiculo_chassi
GROUP BY v.marca
ORDER BY "Total vendido" DESC;
```

Exemplo: 9 marcas; Toyota soma Corolla e Hilux, totalizando R$ 355.000,00. Conferência: filtrar J01 por Toyota e somar as duas linhas.

## G03 — Clientes recorrentes

- Categoria: `GROUP BY`, `COUNT`, `SUM` e `HAVING`.
- Pergunta: quais clientes compraram mais de uma vez?
- Parâmetros: nenhum.
- Colunas: CPF, Cliente, Compras, Total comprado.

```sql
SELECT c.cpf AS "CPF", c.nome AS "Cliente", COUNT(ve.id) AS "Compras",
       SUM(ve.valor_venda_centavos) / 100.0 AS "Total comprado"
FROM clientes c
JOIN vendas ve ON ve.cliente_cpf = c.cpf
GROUP BY c.cpf, c.nome
HAVING COUNT(ve.id) > 1
ORDER BY "Compras" DESC, c.nome;
```

Exemplo: Ana Martins, Bruno Almeida e Carla Souza aparecem com duas compras. Conferência: contar suas linhas em J01.

## D01 — Vendas de um mês

- Categoria: funções de data `strftime`.
- Pergunta: quais vendas ocorreram em um mês e ano escolhidos?
- Parâmetros: mês inteiro de 1 a 12 e ano com quatro dígitos; ambos são enviados por `PreparedStatement`.
- Colunas: Venda, Data, Cliente, Valor vendido.

```sql
SELECT ve.id AS "Venda", ve.data_venda AS "Data", c.nome AS "Cliente",
       ve.valor_venda_centavos / 100.0 AS "Valor vendido"
FROM vendas ve
JOIN clientes c ON c.cpf = ve.cliente_cpf
WHERE CAST(strftime('%m', ve.data_venda) AS INTEGER) = ?
  AND CAST(strftime('%Y', ve.data_venda) AS INTEGER) = ?
ORDER BY ve.data_venda;
```

Exemplo: mês 2 e ano 2025 retornam uma venda, em 10/02/2025, de R$ 130.000,00. Conferência: executar `SELECT data_venda FROM vendas ORDER BY data_venda` e localizar o mês.

## D02 — Permanência no estoque

- Categoria: funções `date`, `julianday` e `COALESCE`.
- Pergunta: por quantos dias cada veículo permaneceu ou permanece no estoque?
- Parâmetros: nenhum.
- Colunas: Chassi, Veículo, Entrada, Saída/referência, Dias no estoque.

```sql
SELECT v.chassi AS "Chassi", v.marca || ' ' || v.modelo AS "Veículo",
       v.data_entrada AS "Entrada", COALESCE(ve.data_venda, date('now')) AS "Saída/referência",
       CAST(julianday(COALESCE(ve.data_venda, date('now'))) - julianday(v.data_entrada) AS INTEGER)
           AS "Dias no estoque"
FROM veiculos v
LEFT JOIN vendas ve ON ve.veiculo_chassi = v.chassi
ORDER BY "Dias no estoque" DESC;
```

Exemplo: 18 linhas. Veículo vendido usa a data da venda; não vendido usa a data atual do computador. Conferência: subtrair manualmente entrada e saída de uma linha.

## D03 — Vendas mensais

- Categoria: funções `strftime`, agrupamento e agregação.
- Pergunta: quantas vendas e quanto foi vendido em cada mês?
- Parâmetros: nenhum.
- Colunas: Ano, Mês, Quantidade, Total vendido.

```sql
SELECT strftime('%Y', data_venda) AS "Ano", strftime('%m', data_venda) AS "Mês",
       COUNT(*) AS "Quantidade", SUM(valor_venda_centavos) / 100.0 AS "Total vendido"
FROM vendas
GROUP BY strftime('%Y', data_venda), strftime('%m', data_venda)
ORDER BY "Ano", "Mês";
```

Exemplo: a base demo distribui 12 vendas por meses de 2025 e 2026. Conferência: a soma da coluna Quantidade deve ser 12.

## S01 — Preço anunciado acima da média

- Categoria: subconsulta escalar.
- Pergunta: quais veículos têm preço anunciado superior à média do estoque?
- Parâmetros: nenhum.
- Colunas: Chassi, Marca, Modelo, Preço anunciado.

```sql
SELECT chassi AS "Chassi", marca AS "Marca", modelo AS "Modelo",
       preco_anunciado_centavos / 100.0 AS "Preço anunciado"
FROM veiculos
WHERE preco_anunciado_centavos > (SELECT AVG(preco_anunciado_centavos) FROM veiculos)
ORDER BY preco_anunciado_centavos DESC;
```

Exemplo: 10 veículos aparecem na base demo. Conferência: executar separadamente `SELECT AVG(preco_anunciado_centavos)/100.0 FROM veiculos` e comparar cada preço.

## S02 — Vendedores acima da média

- Categoria: CTE e subconsulta.
- Pergunta: quais vendedores superaram a média dos totais individuais?
- Parâmetros: nenhum.
- Colunas: Código, Vendedor, Total vendido.

```sql
WITH totais AS (
    SELECT vendedor_codigo, SUM(valor_venda_centavos) AS total
    FROM vendas
    GROUP BY vendedor_codigo
)
SELECT d.codigo AS "Código", d.nome AS "Vendedor", t.total / 100.0 AS "Total vendido"
FROM totais t
JOIN vendedores d ON d.codigo = t.vendedor_codigo
WHERE t.total > (SELECT AVG(total) FROM totais)
ORDER BY t.total DESC;
```

Exemplo: Rafael Dias e Juliana Alves ficam acima da média na base demo. Conferência: calcular a média dos totais não nulos de G01 e comparar.

## S03 — Clientes sem compras

- Categoria: subconsulta correlacionada com `NOT EXISTS`.
- Pergunta: quais clientes cadastrados ainda não possuem venda?
- Parâmetros: nenhum.
- Colunas: CPF, Cliente, Telefone.

```sql
SELECT c.cpf AS "CPF", c.nome AS "Cliente", c.telefone AS "Telefone"
FROM clientes c
WHERE NOT EXISTS (
    SELECT 1 FROM vendas ve WHERE ve.cliente_cpf = c.cpf
)
ORDER BY c.nome;
```

Exemplo: três clientes aparecem: João Freitas, Karen Lopes e Lucas Barros. Conferência: procurar seus CPFs em `vendas.cliente_cpf` e confirmar que não existem.

## Evidência automatizada

`PersistenciaJdbcTest.executaAsDozeConsultasComResultadosVerificaveis` executa cada código em uma base temporária. `VerificarBancoDemo` executa a mesma conferência na base física entregue e informa as quantidades de linhas.
