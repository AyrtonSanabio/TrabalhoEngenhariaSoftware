# Sistema de Controle de Vendas para Concessionária

Projeto acadêmico da equipe F2A para integrar os trabalhos de Engenharia de Software e Banco de Dados.

## Painel do vendedor

Para abrir somente o painel compartilhado dos vendedores:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main" "-Dexec.args=--vendedor"
```

O painel tem Carros, Clientes, Vendas e Comissão. Carros e clientes permitem
consulta, clientes também podem ser cadastrados e vendas podem ser registradas
com o código do responsável. As listagens do painel não oferecem edição ou
exclusão administrativa. Sem `--vendedor`, o menu de gestão continua disponível
como antes. O modo vendedor não instancia esse menu e não tem botão para abri-lo.

A consulta de comissão exige código e senha a cada consulta. A integração real
de credenciais e consulta protegida depende das tarefas #88, #89 e #92: até lá,
o serviço padrão recusa a consulta e não mostra valores. O contrato
`ConsultaComissaoVendedor` é o ponto de integração para validar as credenciais
no controller e devolver apenas o resumo do vendedor autenticado.
Ao trocar de área, os dados da consulta e do formulário de venda são limpos.

## Equipe

- André Nogueira Oliveira
- Ayrton Sanabio
- Felipe Dias

## O que o sistema faz

A aplicação Swing controla clientes, veículos, vendedores e vendas de uma concessionária. Ela permite cadastrar, pesquisar, editar e excluir clientes, veículos e vendedores; registrar uma venda; retirar automaticamente o veículo vendido da disponibilidade; consultar histórico, resumo por período, comissões e doze relatórios SQL.

O banco SQLite é a fonte principal. Os arquivos da pasta `dados` com extensão `.txt` foram preservados como legado e não são carregados automaticamente.

## Tecnologias

- Java 21;
- Maven;
- Swing;
- SQLite com JDBC;
- JUnit 5;
- organização em Model, View, Controller e Repository.

SQLite foi escolhido porque nenhum SGBD obrigatório foi encontrado nos materiais disponíveis, funciona sem servidor e sem internet e é simples para uma apresentação acadêmica. Essa escolha é uma decisão desta implementação, não uma afirmação sobre exigência do professor.

## Regras principais

- toda venda referencia um cliente, um veículo e um vendedor existentes;
- somente veículo disponível pode ser vendido;
- o registro da venda e a mudança do veículo para `VENDIDO` ocorrem na mesma transação;
- chassi é único e placa preenchida também é única;
- cada veículo pode aparecer em apenas uma venda;
- valor de venda deve ser positivo e data futura é recusada;
- vendedor inativo não registra nova venda;
- registros usados em vendas não podem ser apagados;
- comissão percentual e valor da comissão ficam registrados na venda, preservando o histórico;
- valores monetários são `BigDecimal` no Java e centavos inteiros no banco.

## Execução rápida

Pré-requisitos: JDK 21 e Maven 3.9 ou superior.

```powershell
cd C:\Users\admin\Documents\QuartoPeriodo\eng-software
mvn test
```

Criar novamente a base fictícia de apresentação:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.PrepararBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

Abrir a aplicação usando a base de demonstração:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main" "-Dconcessionaria.db=dados/demo/concessionaria_demo.db"
```

Abrir com a base local normal, criada automaticamente se ainda não existir:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main"
```

O caminho do banco pode ser configurado pela propriedade `concessionaria.db` ou pela variável `CONCESSIONARIA_DB`. O padrão é `dados/concessionaria.db`.

## Banco de demonstração

A base [concessionaria_demo.db](dados/demo/concessionaria_demo.db) é exclusivamente fictícia. Ela contém:

| Tabela | Registros |
| --- | ---: |
| clientes | 12 |
| vendedores | 10 |
| veiculos | 18 |
| vendas | 12 |

Os scripts reproduzíveis são:

- [estrutura.sql](src/main/resources/banco/estrutura.sql);
- [dados_demonstracao.sql](src/main/resources/banco/dados_demonstracao.sql).

Conferência automática de contagens e relatórios:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.VerificarBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

## Relatórios SQL

A tela **Relatórios SQL** oferece doze consultas independentes:

- junções: J01, J02 e J03;
- agrupamentos/agregações: G01, G02 e G03;
- funções de datas: D01, D02 e D03;
- consultas aninhadas: S01, S02 e S03.

O catálogo completo está em [docs/04_catalogo_de_consultas.md](docs/04_catalogo_de_consultas.md).

## Documentação

- [Requisitos e casos de uso](docs/01_requisitos_e_casos_de_uso.md)
- [Modelagem e normalização](docs/02_modelagem_e_normalizacao.md)
- [Dicionário de dados](docs/03_dicionario_de_dados.md)
- [Catálogo das consultas](docs/04_catalogo_de_consultas.md)
- [Configuração e execução](docs/05_configuracao_execucao.md)
- [Testes e verificações](docs/06_testes_e_verificacoes.md)
- [Checklist e rastreabilidade](docs/07_checklist_e_rastreabilidade.md)
- [Roteiro de apresentação](docs/08_roteiro_de_apresentacao.md)

## Limites conhecidos

Não foi localizado um enunciado completo adicional das disciplinas no checkout nem na pasta acadêmica pesquisada. A implementação segue os requisitos fornecidos nesta atividade e os requisitos já registrados no projeto. Integração bancária, emissão fiscal, DETRAN, aplicativo móvel, múltiplas filiais, precificação por IA e contabilidade completa permanecem fora do escopo.

Nenhum commit, push, publicação ou envio ao Classroom faz parte desta entrega local.
