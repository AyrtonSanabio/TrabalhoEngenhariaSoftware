# Dicionário de dados

SGBD: SQLite. Datas são gravadas em ISO `AAAA-MM-DD`. Valores monetários usam centavos inteiros e são convertidos para `BigDecimal` com escala 2 no Java.

## Tabela `clientes`

| Campo | Tipo | Nulo | Chave/padrão | Regra e significado |
| --- | --- | --- | --- | --- |
| `cpf` | TEXT | não | PK | Exatamente 11 dígitos; identidade do cliente. |
| `nome` | TEXT | não | — | Nome não pode ser vazio. |
| `telefone` | TEXT | sim | NULL | Contato opcional. |
| `email` | TEXT | sim | NULL | E-mail opcional. |

Exclusão: física somente quando não existir venda. A FK em `vendas` impede quebra do histórico.

## Tabela `vendedores`

| Campo | Tipo | Nulo | Chave/padrão | Regra e significado |
| --- | --- | --- | --- | --- |
| `codigo` | TEXT | não | PK | Código interno estável. |
| `nome` | TEXT | não | — | Nome não vazio. |
| `cpf` | TEXT | não | UNIQUE | Onze dígitos; não pode pertencer a outro vendedor. |
| `telefone` | TEXT | sim | NULL | Contato opcional. |
| `email` | TEXT | sim | NULL | E-mail opcional. |
| `salario_fixo_centavos` | INTEGER | não | 0 | Salário em centavos, maior ou igual a zero. |
| `comissao_percentual` | NUMERIC | não | 0 | Percentual atual, maior ou igual a zero. |
| `ativo` | INTEGER | não | 1 | 1 para ativo e 0 para inativo. |

Exclusão: física quando não há venda. Quando há histórico, a alternativa correta é inativar o vendedor.

## Tabela `veiculos`

| Campo | Tipo | Nulo | Chave/padrão | Regra e significado |
| --- | --- | --- | --- | --- |
| `chassi` | TEXT | não | PK | Identificador principal do veículo. |
| `placa` | TEXT | sim | UNIQUE | Pode ser NULL em veículo zero km; preenchida não se repete. |
| `marca` | TEXT | não | — | Marca não vazia. |
| `modelo` | TEXT | não | — | Modelo não vazio. |
| `categoria` | TEXT | não | — | Nome do enum `CategoriaVeiculo`. |
| `combustivel` | TEXT | não | — | Nome do enum `Combustivel`. |
| `cor` | TEXT | não | — | Cor não vazia. |
| `ano_fabricacao` | INTEGER | não | — | Ano a partir de 1900. |
| `ano_modelo` | INTEGER | não | — | Ano a partir de 1900. |
| `quilometragem` | INTEGER | não | 0 | Não negativa. |
| `valor_compra_centavos` | INTEGER | não | — | Custo de compra exato em centavos, não negativo. |
| `preco_anunciado_centavos` | INTEGER | não | — | Preço anunciado exato em centavos, não negativo. |
| `situacao` | TEXT | não | `DISPONIVEL` | Domínio: disponível, reservado, vendido ou em manutenção. |
| `data_entrada` | DATE | não | — | Data de entrada no estoque em ISO. |
| `observacao` | TEXT | sim | NULL | Texto livre opcional. |

Exclusão: veículo ligado a venda é protegido. O preço anunciado é diferente do valor efetivo guardado em `vendas`.

## Tabela `vendas`

| Campo | Tipo | Nulo | Chave/padrão | Regra e significado |
| --- | --- | --- | --- | --- |
| `id` | INTEGER | não | PK autoincremento | Identificador da operação. |
| `cliente_cpf` | TEXT | não | FK → `clientes.cpf` | Comprador; `ON DELETE RESTRICT`. |
| `veiculo_chassi` | TEXT | não | FK → `veiculos.chassi`, UNIQUE | Veículo vendido; só pode aparecer uma vez. |
| `vendedor_codigo` | TEXT | não | FK → `vendedores.codigo` | Responsável; `ON DELETE RESTRICT`. |
| `valor_venda_centavos` | INTEGER | não | — | Valor efetivamente negociado, maior que zero. |
| `data_venda` | DATE | não | — | Data da venda; trigger recusa data futura. |
| `comissao_percentual` | NUMERIC | não | — | Percentual histórico usado na operação. |
| `valor_comissao_centavos` | INTEGER | não | — | Comissão histórica calculada e arredondada para centavos. |

Não há edição ou exclusão de venda na interface porque isso exigiria uma regra de cancelamento, estorno e auditoria não definida no enunciado. O histórico comercial não usa `ON DELETE CASCADE`.

## Restrições adicionais

- `trg_venda_data_futura`: impede inserção direta de venda futura no banco;
- `trg_venda_vendedor_inativo`: impede inserção direta por vendedor inativo;
- a aplicação ainda valida essas regras antes do SQL para apresentar mensagens mais claras;
- a transação usa `UPDATE ... WHERE situacao = 'DISPONIVEL'` e exige exatamente uma linha alterada antes do `INSERT` da venda.
