# Testes e verificações realizadas

## Baseline antes da alteração

Comando executado:

```powershell
mvn test
```

Resultado: 137 testes aprovados, nenhuma falha e nenhum erro. Isso registrou o estado inicial antes da integração JDBC.

## Suíte após a integração

Comando executado:

```powershell
mvn test
```

Resultado observado durante a implementação: 146 testes aprovados, nenhuma falha e nenhum erro. Os 137 testes anteriores continuam na suíte e nove testes JDBC foram acrescentados.

Observação: dois testes antigos imprimem mensagens de erro propositalmente ao simular falha de gravação TXT e linha TXT inválida. Essas mensagens não representam falha da suíte.

## O que os novos testes cobrem

Classe: `src/test/java/br/com/f2a/concessionaria/repository/jdbc/PersistenciaJdbcTest.java`.

| Teste | Evidência |
| --- | --- |
| Base demo mínima | confirma 12 clientes, 10 vendedores, 18 veículos e 12 vendas. |
| CRUD de cliente | inclui, busca, altera, reabre repositório e exclui. |
| Integridade de exclusão | impede cliente, vendedor e veículo com venda; permite exclusão real dos três sem vínculo. |
| Atualização e duplicidade | altera veículo/vendedor e recusa placa duplicada. |
| Transação de venda | grava venda e muda veículo para vendido. |
| Rollback | força FK inválida depois da mudança de estoque e confirma que banco e objeto voltam a disponível. |
| Doze relatórios | executa os 12 códigos e verifica resultados específicos de D01, G03 e S03. |
| Triggers do banco | tenta inserir data futura e venda por vendedor inativo diretamente pelo SQL. |
| Dinheiro exato | relê preço, salário e comissão com os centavos esperados. |

Cada teste usa arquivo SQLite dentro de `@TempDir`. A base entregue e os TXT do usuário não são apagados nem sobrescritos.

## Verificação da base física

Comando executado:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.VerificarBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

Resultado:

```text
clientes: 12
vendedores: 10
veiculos: 18
vendas: 12
integridade: ok
violacoes_fk: 0
J01: 12 linha(s)
J02: 12 linha(s)
J03: 12 linha(s)
G01: 10 linha(s)
G02: 9 linha(s)
G03: 3 linha(s)
D01: 1 linha(s)
D02: 18 linha(s)
D03: 12 linha(s)
S01: 10 linha(s)
S02: 2 linha(s)
S03: 3 linha(s)
```

## Roteiro manual para repetir

Use uma cópia da base demo se quiser preservar o estado inicial.

1. Abra **Cadastrar cliente**, inclua um CPF novo e confirme a mensagem.
2. Abra **Clientes** e localize o registro.
3. Selecione-o, clique **Editar selecionado**, altere telefone e confirme.
4. Exclua esse cliente ainda sem venda e confirme que saiu da lista.
5. Selecione Ana Martins e tente excluir: deve aparecer a mensagem de vínculo.
6. Repita inclusão, edição e exclusão sem vínculo para veículo e vendedor.
7. Abra **Registrar venda**, escolha um veículo disponível, cliente e vendedor ativo, informe valor positivo e data não futura.
8. Abra o estoque: o veículo deve aparecer como vendido quando o filtro permitir todos os status.
9. Feche e reabra com o mesmo arquivo: a venda deve permanecer.
10. Abra **Histórico de vendas**, aplique um período e confira quantidade e total efetivamente vendido.
11. Abra **Relatórios SQL** e execute os doze códigos; em D01 use mês 2 e ano 2025.

## Tipo de evidência

- Testes automatizados: executados e aprovados conforme resultados acima.
- Banco físico: criado e consultado por comando de verificação.
- Inspeção visual: a tela inicial e a área J01 com 12 linhas foram renderizadas em 1360×900 e inspecionadas. Os diálogos de confirmação ainda devem ser percorridos pelo aluno no ensaio da apresentação.
- Comportamentos inferidos: nenhum item marcado como aprovado depende apenas de leitura do código; limitações permanecem descritas.

## Última revisão de14/12/2026

Os resultados anteriores são registros históricos. Na nova clonagem após as melhorias finais:311 testes, zero falhas/erros/ignorados;85,78% de linhas (3336/3889), JaCoCo0.8.14. Veja [medição](entrega-final/medicao.json) e [revisão final](entrega-final/rodada-final.md).
