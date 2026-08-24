# Sistema de Controle de Vendas para Concessionária

Projeto acadêmico da software house **F2A**, desenvolvido na disciplina de Engenharia de Software.

## Equipe

- André Nogueira Oliveira
- Ayrton Sanabio
- Felipe Dias

## Visão do produto

Para vendedores e gestores de concessionárias que precisam acompanhar veículos, clientes e negociações, o Sistema de Controle de Vendas é uma aplicação que centraliza o estoque e o histórico das vendas. Diferentemente de controles feitos em papéis ou planilhas isoladas, o sistema relaciona cada venda ao veículo e ao cliente, reduzindo erros e facilitando consultas.

## Problema

Uma concessionária precisa saber com clareza:

- quais veículos estão disponíveis;
- quais veículos já foram vendidos;
- quem comprou cada veículo;
- quem realizou a venda;
- quanto e quando foi vendido;
- como consultar o histórico das negociações.

## Usuários

- **Vendedor:** consulta o estoque e registra clientes e vendas.
- **Gestor:** acompanha o estoque, as vendas e o histórico das operações.

## Objetivo do MVP

O MVP deverá permitir o fluxo completo mais importante:

1. cadastrar um veículo;
2. cadastrar um cliente;
3. consultar os veículos disponíveis;
4. registrar uma venda, informando veículo, cliente, vendedor, valor e data;
5. marcar automaticamente o veículo vendido como indisponível;
6. consultar o histórico de vendas.

### Fora do MVP

Para manter o projeto viável, os itens abaixo não fazem parte da primeira versão:

- integração bancária ou aprovação real de financiamento;
- emissão fiscal;
- integração com DETRAN;
- aplicativo para celular;
- múltiplas filiais;
- inteligência artificial para precificação;
- controle contábil completo.

## Regras de negócio iniciais

- Uma venda deve estar associada a um cliente, um veículo e um vendedor.
- Somente um veículo disponível pode ser vendido.
- Ao concluir uma venda, o veículo deve deixar de aparecer como disponível.
- Placa ou chassi não podem identificar mais de um veículo.
- O valor da venda deve ser maior que zero.
- Uma venda deve registrar a data em que ocorreu.


## Backlog inicial

| Prioridade | História de usuário | Critério de aceite resumido |
| --- | --- | --- |
| 1 | Como vendedor, quero cadastrar um veículo para incluí-lo no estoque. | O sistema salva os dados obrigatórios e impede placa duplicada. |
| 2 | Como vendedor, quero listar veículos disponíveis para saber o que posso oferecer. | A consulta não mostra veículos já vendidos. |
| 3 | Como vendedor, quero cadastrar um cliente para vinculá-lo a uma negociação. | O sistema salva os dados obrigatórios do cliente. |
| 4 | Como vendedor, quero registrar uma venda para manter o histórico da concessionária. | A venda relaciona cliente, veículo, vendedor, valor e data. |
| 5 | Como gestor, quero consultar as vendas para acompanhar as operações realizadas. | A consulta apresenta os dados principais de cada venda. |
| 6 | Como gestor, quero ver um resumo de vendas para acompanhar os resultados. | O sistema informa quantidade e valor total vendido no período. |

## Tecnologia e arquitetura

- **Linguagem:** Java 21
- **Organização do projeto:** Maven
- **Arquitetura:** MVC (Model-View-Controller), com Repository no cadastro de clientes
- **Interface:** Swing
- **Persistência atual:** em memória (`ClienteRepository` para clientes e `VeiculoController` para veículos); os dados são perdidos ao encerrar a aplicação


### Estrutura de pastas

```text
TrabalhoEngenhariaSoftware/
|-- Ideias/                         # propostas iniciais dos integrantes
|-- src/
|   |-- main/java/br/com/f2a/concessionaria/
|   |   |-- controller/            # recebe ações da interface e coordena o fluxo
|   |   |-- model/                 # entidades e regras do domínio
|   |   |-- repository/            # armazenamento e consulta de dados
|   |   |-- util/                  # funções utilitárias compartilhadas
|   |   |-- view/                  # interação com o usuário
|   |   `-- Main.java              # ponto de entrada da aplicação
|   `-- test/java/br/com/f2a/concessionaria/
|                                     # testes automatizados
|-- .gitignore
|-- pom.xml
`-- README.md
```

No MVC adotado pelo projeto:

- o **Model** representa os dados e as regras de negócio;
- a **View** apresenta informações e recebe a entrada do usuário;
- o **Controller** coordena as ações entre View e Model;
- o **Repository** centraliza o armazenamento e a recuperação dos dados.
