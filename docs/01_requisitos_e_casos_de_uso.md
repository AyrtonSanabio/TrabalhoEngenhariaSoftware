# Requisitos e casos de uso

## Origem dos requisitos

| Origem | Identificação | Observação |
| --- | --- | --- |
| Engenharia de Software | ES01 a ES12 | Requisitos do projeto existente e do contexto fornecido para esta entrega. |
| Banco de Dados | BD01 a BD15 | Exigências fornecidas para integração relacional, CRUD, consultas e documentação. |
| Decisão desta implementação | DEC01 a DEC06 | Soluções adotadas onde não foi encontrada uma exigência específica do professor. |

Não foi encontrado um enunciado completo adicional no repositório nem na pasta `C:\Users\admin\Documents\QuartoPeriodo`. Portanto, este documento não afirma atendimento a requisitos desconhecidos.

## Requisitos funcionais identificados

| Código | Requisito | Origem |
| --- | --- | --- |
| ES01 | Cadastrar e consultar veículos. | Projeto existente |
| ES02 | Cadastrar e consultar clientes. | Projeto existente |
| ES03 | Cadastrar e consultar vendedores. | Projeto existente |
| ES04 | Registrar venda associada a cliente, veículo e vendedor. | MVP |
| ES05 | Mostrar apenas veículos disponíveis para uma nova venda. | MVP |
| ES06 | Marcar o veículo como vendido ao concluir a venda. | MVP |
| ES07 | Consultar histórico e filtrar vendas por período. | Projeto existente |
| ES08 | Consultar comissão por vendedor. | Projeto existente |
| ES09 | Informar quantidade e valor total vendido no período. | Backlog conhecido |
| ES10 | Impedir venda com valor não positivo ou data futura. | Regra existente |
| ES11 | Impedir nova venda por vendedor inativo. | Regra existente |
| ES12 | Impedir duplicidade de chassi e de placa preenchida. | Regra existente |
| BD01 | Usar banco relacional como fonte principal. | Banco de Dados |
| BD02 | Fornecer inserção, listagem, atualização e exclusão de clientes. | Banco de Dados |
| BD03 | Fornecer inserção, listagem, atualização e exclusão de veículos. | Banco de Dados |
| BD04 | Fornecer inserção, listagem, atualização e exclusão de vendedores. | Banco de Dados |
| BD05 | Manter o fluxo de venda integrado ao banco. | Banco de Dados |
| BD06 | Executar venda e atualização do estoque em uma transação. | Banco de Dados |
| BD07 | Impedir exclusão de cadastros vinculados a vendas. | Banco de Dados |
| BD08 | Implementar três relatórios com junções. | Banco de Dados |
| BD09 | Implementar três relatórios com agrupamento/agregação/HAVING. | Banco de Dados |
| BD10 | Implementar três relatórios com funções de datas. | Banco de Dados |
| BD11 | Implementar três relatórios com consultas aninhadas. | Banco de Dados |
| BD12 | Disponibilizar os doze relatórios na aplicação. | Banco de Dados |
| BD13 | Entregar scripts de estrutura e povoamento. | Banco de Dados |
| BD14 | Popular cada tabela criada com pelo menos dez registros fictícios. | Banco de Dados |
| BD15 | Documentar modelo, dicionário, consultas, testes e rastreabilidade. | Banco de Dados |

## Requisitos não funcionais

- RNF01: executar localmente com Java 21 e Maven;
- RNF02: manter interface Swing e separação simples em Model, View, Controller e Repository;
- RNF03: usar comandos SQL parametrizados para dados recebidos da aplicação;
- RNF04: fechar `Connection`, `PreparedStatement` e `ResultSet` com `try-with-resources`;
- RNF05: não exigir internet nem serviço pago durante a apresentação, depois que as dependências Maven já estiverem baixadas;
- RNF06: preservar os arquivos TXT antigos;
- RNF07: usar base isolada nos testes automatizados;
- RNF08: armazenar dinheiro sem perda de centavos;
- RNF09: apresentar mensagens compreensíveis quando ocorrer duplicidade ou vínculo impeditivo.

## Decisões explícitas

- DEC01: SQLite foi adotado porque não foi encontrada exigência de outro SGBD. O arquivo local simplifica instalação e apresentação.
- DEC02: cada veículo pode ser vendido uma única vez. A coluna `vendas.veiculo_chassi` é `UNIQUE`.
- DEC03: a venda preserva data, valor efetivo, percentual e valor da comissão. Alterações posteriores no cadastro não alteram esses fatos históricos.
- DEC04: nomes e contatos continuam centralizados nos cadastros. O histórico mantém a identidade pelas chaves estrangeiras e bloqueia a exclusão física de registros usados.
- DEC05: cadastros sem venda podem ser excluídos fisicamente; cadastros usados em vendas são protegidos por `ON DELETE RESTRICT`.
- DEC06: dinheiro é `BigDecimal` no domínio e `INTEGER` em centavos no SQLite. A conversão exige duas casas exatas, sem arredondamento silencioso.

## Atores

- **Vendedor:** cadastra clientes e veículos, consulta o estoque e registra vendas.
- **Gestor:** mantém vendedores, consulta histórico, resumo, comissões e relatórios.

## Casos de uso

### UC01 — Manter cliente

- Ator: vendedor ou gestor.
- Pré-condição: aplicação aberta e banco acessível.
- Fluxo principal: abrir **Clientes**; para inclusão, abrir **Cadastrar cliente**, preencher nome e CPF e salvar; para edição ou exclusão, selecionar uma linha e escolher a ação.
- Alternativas: CPF repetido é recusado; dados obrigatórios vazios são recusados; exclusão de cliente com venda é impedida.
- Pós-condição: inclusão, edição ou exclusão permitida fica persistida no banco e a lista é atualizada.

### UC02 — Manter veículo

- Ator: vendedor ou gestor.
- Pré-condição: aplicação aberta e banco acessível.
- Fluxo principal: cadastrar veículo; consultar **Estoque de veículos**; selecionar para editar ou excluir.
- Alternativas: chassi ou placa repetida é recusado; valores negativos são recusados; veículo ligado a venda não pode ser excluído.
- Pós-condição: estoque persistido e lista atualizada.

### UC03 — Manter vendedor

- Ator: gestor.
- Pré-condição: aplicação aberta e banco acessível.
- Fluxo principal: cadastrar; listar; selecionar; editar dados, comissão e situação; ou excluir.
- Alternativas: código/CPF duplicado é recusado; vendedor com venda não pode ser excluído; pode ser inativado para preservar histórico.
- Pós-condição: cadastro persistido. Vendedor inativo deixa de aparecer na seleção de nova venda.

### UC04 — Registrar venda

- Ator: vendedor.
- Pré-condições: cliente e vendedor existentes; vendedor ativo; veículo disponível.
- Fluxo principal: abrir **Registrar venda**; selecionar veículo, cliente e vendedor; informar valor efetivo e data; confirmar; o sistema valida, inicia transação, atualiza o veículo para vendido, insere a venda e confirma a transação.
- Alternativas: valor não positivo, data futura, vendedor inativo ou veículo indisponível interrompem o fluxo; falha ao inserir causa `rollback` e o veículo continua disponível.
- Pós-condições: venda registrada, veículo indisponível e fatos da comissão preservados.

### UC05 — Consultar histórico e resumo

- Ator: gestor.
- Pré-condição: aplicação aberta.
- Fluxo principal: abrir **Histórico de vendas**; opcionalmente informar data inicial e final; consultar linhas, quantidade e valor total efetivamente vendido.
- Alternativas: período incompleto ou invertido exibe mensagem de validação; período sem vendas retorna lista vazia e total zero.
- Pós-condição: nenhuma alteração de dados.

### UC06 — Consultar comissão

- Ator: gestor.
- Pré-condição: vendedor existente.
- Fluxo principal: abrir **Comissões**; selecionar vendedor; opcionalmente informar período; consultar vendas, total vendido, comissão histórica e salário final.
- Alternativas: código inexistente ou período inválido exibe erro.
- Pós-condição: nenhuma alteração de dados.

### UC07 — Executar relatório SQL

- Ator: gestor.
- Pré-condição: banco acessível.
- Fluxo principal: abrir **Relatórios SQL**; escolher um código; para D01 informar mês e ano; executar; ordenar ou examinar o resultado na tabela.
- Alternativas: mês/ano inválido é recusado; consulta sem linhas mostra quantidade zero.
- Pós-condição: nenhuma alteração de dados.

## Fora do escopo

Integração bancária, financiamento real, emissão fiscal, integração com DETRAN, aplicativo móvel, múltiplas filiais, IA para precificação e controle contábil completo não foram implementados.
