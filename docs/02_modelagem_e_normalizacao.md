# Modelagem conceitual, lógica e normalização

## Modelo conceitual

```mermaid
erDiagram
    CLIENTE ||--o{ VENDA : realiza
    VENDEDOR ||--o{ VENDA : registra
    VEICULO ||--o| VENDA : e_negociado_em

    CLIENTE {
        string cpf identificador
        string nome
        string telefone
        string email
    }
    VENDEDOR {
        string codigo identificador
        string nome
        string cpf
        decimal salario_fixo
        decimal comissao_percentual
        boolean ativo
    }
    VEICULO {
        string chassi identificador
        string placa
        string marca
        string modelo
        decimal preco_anunciado
        string situacao
    }
    VENDA {
        integer id identificador
        date data_venda
        decimal valor_venda
        decimal comissao_percentual_historica
        decimal valor_comissao_historico
    }
```

Cardinalidades e participação:

- um cliente pode não ter compras ou ter várias; toda venda possui exatamente um cliente;
- um vendedor pode não ter vendas ou registrar várias; toda venda possui exatamente um vendedor;
- um veículo pode ainda não ter sido vendido ou participar de exatamente uma venda; toda venda possui exatamente um veículo;
- a participação de cliente, veículo e vendedor é obrigatória em `vendas` porque as três chaves estrangeiras são `NOT NULL`.

## Modelo lógico

```mermaid
erDiagram
    CLIENTES {
        TEXT cpf PK
        TEXT nome
        TEXT telefone
        TEXT email
    }
    VENDEDORES {
        TEXT codigo PK
        TEXT nome
        TEXT cpf UK
        TEXT telefone
        TEXT email
        INTEGER salario_fixo_centavos
        NUMERIC comissao_percentual
        INTEGER ativo
    }
    VEICULOS {
        TEXT chassi PK
        TEXT placa UK
        TEXT marca
        TEXT modelo
        TEXT categoria
        TEXT combustivel
        TEXT cor
        INTEGER ano_fabricacao
        INTEGER ano_modelo
        INTEGER quilometragem
        INTEGER valor_compra_centavos
        INTEGER preco_anunciado_centavos
        TEXT situacao
        DATE data_entrada
        TEXT observacao
    }
    VENDAS {
        INTEGER id PK
        TEXT cliente_cpf FK
        TEXT veiculo_chassi FK,UK
        TEXT vendedor_codigo FK
        INTEGER valor_venda_centavos
        DATE data_venda
        NUMERIC comissao_percentual
        INTEGER valor_comissao_centavos
    }

    CLIENTES ||--o{ VENDAS : cliente_cpf
    VENDEDORES ||--o{ VENDAS : vendedor_codigo
    VEICULOS ||--o| VENDAS : veiculo_chassi
```

## Regras estruturais

- `clientes.cpf`, `vendedores.codigo` e `veiculos.chassi` são chaves naturais estáveis no escopo do sistema.
- `vendas.id` é chave substituta autoincrementada, pois uma venda não possui um código natural simples.
- `vendedores.cpf`, `veiculos.placa` preenchida e `vendas.veiculo_chassi` são únicos.
- as chaves estrangeiras usam `ON DELETE RESTRICT`; não existe cascata que apague histórico comercial.
- atualizações de chave usam `ON UPDATE CASCADE`, embora a interface trate CPF, código e chassi como não editáveis.
- `situacao` aceita apenas `DISPONIVEL`, `RESERVADO`, `VENDIDO` ou `EM_MANUTENCAO`.
- `ativo` aceita apenas 0 ou 1.
- valores monetários são inteiros em centavos. Exemplo: R$ 1.299,90 é armazenado como `129990`.
- cada venda guarda percentual e valor de comissão da data da operação. Isso evita recalcular uma venda antiga com o percentual atual.

## Índices

| Índice | Finalidade |
| --- | --- |
| `sqlite_autoindex_clientes_1` | busca pelo CPF, criada pela PK. |
| `sqlite_autoindex_vendedores_1` | busca pelo código, criada pela PK. |
| índice único de `vendedores.cpf` | impedir CPF duplicado. |
| `sqlite_autoindex_veiculos_1` | busca pelo chassi, criada pela PK. |
| índice único de `veiculos.placa` | impedir placa preenchida duplicada. |
| índice único de `vendas.veiculo_chassi` | impedir duas vendas do mesmo veículo. |
| `idx_veiculos_situacao` | consulta de veículos disponíveis. |
| `idx_veiculos_marca` | agrupamentos e filtros por marca. |
| `idx_vendas_data` | histórico e relatórios por período. |
| `idx_vendas_cliente` | histórico por cliente e junções. |
| `idx_vendas_vendedor` | comissão e desempenho por vendedor. |

## Normalização

### Primeira Forma Normal — 1FN

Cada coluna guarda um valor atômico. Cliente, vendedor e veículo não são gravados como um texto composto dentro da venda. Uma venda guarda apenas as chaves `cliente_cpf`, `vendedor_codigo` e `veiculo_chassi`. Não há listas de telefones, veículos ou vendas em uma mesma célula.

### Segunda Forma Normal — 2FN

As tabelas usam chaves primárias de uma coluna. Portanto, não existe atributo dependendo somente de parte de uma chave composta. Em `vendas`, data, valor e comissão dependem da venda identificada por `id`; em cada cadastro, os atributos dependem de CPF, código ou chassi completo.

### Terceira Forma Normal — 3FN

Dados descritivos de cliente, vendedor e veículo permanecem em suas próprias tabelas. Por exemplo, `cliente_cpf -> clientes.nome`, mas o nome do cliente não é repetido em `vendas`. Assim, uma alteração de telefone não exige atualizar todas as vendas.

Os campos `comissao_percentual` e `valor_comissao_centavos` em `vendas` são fatos históricos da operação, não uma repetição acidental do cadastro atual. O valor da comissão depende da venda ocorrida e precisa permanecer imutável caso a política de comissão do vendedor seja alterada. Essa desnormalização controlada é necessária para preservar o histórico financeiro; sua finalidade está documentada e testada.

## Exemplo conectado

1. `clientes.cpf = 11111111111` identifica Ana Martins.
2. `vendedores.codigo = V001` identifica Marcos Silva.
3. `veiculos.chassi = CHASSI-DEMO-00001` identifica um Toyota Corolla.
4. A linha de `vendas.id = 1` guarda as três chaves, data `2025-02-10`, valor `13000000` centavos e comissão `325000` centavos.
5. Uma junção transforma essas chaves em nomes compreensíveis sem duplicar os dados cadastrais na tabela de vendas.

## Arquivo que implementa o modelo

A estrutura executável está em [estrutura.sql](../src/main/resources/banco/estrutura.sql). O modelo acima foi escrito a partir desse script, não de uma proposta diferente do banco real.
