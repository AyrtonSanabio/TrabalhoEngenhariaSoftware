# Checklist e matriz de rastreabilidade

## Checklist do trabalho

| Item | Situação | Evidência |
| --- | --- | --- |
| Requisitos e casos de uso | Atendido para requisitos conhecidos | `docs/01_requisitos_e_casos_de_uso.md` |
| Modelo conceitual | Atendido | diagrama Mermaid em `docs/02_modelagem_e_normalizacao.md` |
| Modelo lógico normalizado | Atendido | modelo lógico e justificativa de 1FN, 2FN e 3FN |
| Dicionário de dados | Atendido | `docs/03_dicionario_de_dados.md` |
| Scripts reproduzíveis | Atendido | `estrutura.sql` e `dados_demonstracao.sql` |
| Banco físico | Atendido | `dados/demo/concessionaria_demo.db` |
| Dez registros por tabela | Atendido | 12, 10, 18 e 12 registros |
| CRUD de clientes | Atendido | tela, controller, JDBC e teste |
| CRUD de veículos | Atendido | tela, controller, JDBC e teste |
| CRUD de vendedores | Atendido | tela, controller, JDBC e teste |
| Venda integrada | Atendido | `JdbcVendaRepositorio` |
| Transação e rollback | Atendido | implementação e teste forçando FK inválida |
| Exclusão física sem vínculo | Atendido | botões e teste para três entidades |
| Bloqueio de exclusão com vínculo | Atendido | FK `RESTRICT`, mensagem e teste |
| Três junções | Atendido | J01–J03 |
| Três agrupamentos | Atendido | G01–G03 |
| Três funções de datas | Atendido | D01–D03 |
| Três subconsultas | Atendido | S01–S03 |
| Relatórios na aplicação | Atendido | `RelatoriosView` |
| Resumo por período | Atendido | histórico mostra quantidade e valor efetivo |
| Testes isolados | Atendido | `@TempDir` |
| README atualizado | Atendido | persistência, execução e arquitetura atuais |
| Guia externo DOCX/PDF | Conferir na pasta externa | gerado ao final da entrega local |
| Envio ao Classroom | Não executado | proibido nesta tarefa |
| Commit/push | Não executado | proibido nesta tarefa |

## Matriz de rastreabilidade

| Requisito | Implementação | Teste ou evidência | Situação |
| --- | --- | --- | --- |
| ES01 / BD03 | `VeiculoView`, `ListaVeiculosView`, `VeiculoController`, `JdbcVeiculoRepository` | testes antigos + `atualizaVeiculoEVendedorERecusaDuplicidades` | Atendido |
| ES02 / BD02 | `CadastroClienteView`, `ListaClientesView`, `ClienteController`, `JdbcClienteRepository` | `fazCrudCompletoDeClienteEPersisteAoReabrir` | Atendido |
| ES03 / BD04 | `CadastroVendedorView`, `ListaVendedoresView`, `VendedorController`, `JdbcVendedorRepository` | atualização/exclusão em `PersistenciaJdbcTest` | Atendido |
| ES04 / BD05 | `VendaView`, `VendaController`, `JdbcVendaRepositorio` | `registraVendaEAtualizaEstoqueNaMesmaTransacao` | Atendido |
| ES05 | `VendaController.listarVeiculosParaVenda` | testes antigos de venda | Atendido |
| ES06 / BD06 | `UPDATE` condicional + `INSERT` + commit | teste de transação | Atendido |
| ES07 | `HistoricoVendasView` e `VendaController.listarVendasPorPeriodo` | `HistoricoVendasViewTest` | Atendido |
| ES08 | `ComissaoVendedorView`, `ResumoComissao` | `ResumoComissaoTest` | Atendido |
| ES09 | `ResumoVendas` e rótulo no histórico | `ResumoVendasTest` + inspeção de componentes | Atendido |
| ES10 | `Venda.validarDados` e trigger de data | `VendaTest`; script físico | Atendido |
| ES11 | `VendaController` e trigger de vendedor inativo | `VendaControllerTest`; script físico | Atendido |
| ES12 | validação do controller + PK/UNIQUE | testes antigos e JDBC de duplicidade | Atendido |
| BD07 | FKs `ON DELETE RESTRICT` | `impedeExcluirClienteVendedorEVeiculoComVenda` | Atendido |
| BD08 | `RelatorioRepository` J01–J03 | execução dos 12 relatórios | Atendido |
| BD09 | `RelatorioRepository` G01–G03 | G03 retorna três clientes recorrentes | Atendido |
| BD10 | `RelatorioRepository` D01–D03 | D01 retorna fevereiro/2025 | Atendido |
| BD11 | `RelatorioRepository` S01–S03 | S03 retorna três clientes sem compras | Atendido |
| BD12 | `RelatoriosView` e menu lateral | instanciação Swing + execução JDBC | Atendido |
| BD13 | recursos SQL | recriação de `concessionaria_demo.db` | Atendido |
| BD14 | povoamento fictício | `SELECT COUNT(*)` por tabela | Atendido |
| BD15 | pasta `docs`, README e guia externo | revisão dos arquivos | Atendido para requisitos conhecidos |

## Limitações e pendências reais

- Não foi fornecido/localizado um enunciado completo das disciplinas; requisitos desconhecidos não podem ser certificados.
- Não existe fluxo de cancelamento ou exclusão de venda, pois nenhuma regra de estorno foi definida.
- Os TXT antigos foram preservados, mas não foi criado importador automático para evitar duplicidade e mistura com a base demo.
- A confirmação visual final depende de abrir a aplicação no ambiente gráfico e percorrer os diálogos; os testes automatizados validam componentes e regras, mas não substituem a apresentação humana.
- Datas futuras são comparadas ao relógio local do computador e do SQLite.

## Regras administrativas lembradas

- apresentar em sala conforme instrução da disciplina;
- enviar somente o link das atividades quando solicitado;
- se compactar, usar ZIP, nunca RAR;
- não enviar diretamente ao Classroom nesta etapa.
