> Registro histórico de14/12. A situação após os commits dos colegas e a publicação do repositório está em [fechamento.md](fechamento.md).

# Revisão final antes das fichas dos colegas — 14/12/2026

Código validado: `fcd29ec`. Última rodada iniciada em `584785e`. Sem branches, merges, force push ou alteração de autoria. Relatórios de entrega e logs ficam fora do repositório.

## Correções e testes

| Commit | Resultado |
| --- | --- |
|1a69b44|CPF ausente na exclusão retorna validação legível, em vez de NullPointerException;7 casos de manutenção de cliente|
|0b685d6|Credencial corrompida já existente não é sobrescrita por senha inicial ao reiniciar;2 regressões com reabertura da base|
|2a2367d|Valor com fração de centavo ou fora do limite do inteiro do banco recebe IllegalArgumentException tratável pela tela;8 casos de limites|
|bf71103|8 casos de edição inválida, normalização e transições de estoque|
|aacf3e1|25 casos de falhas reais de persistência, caminho inválido, rollback de venda e recuperação após falha|
|cefb872|5 casos da pesquisa Swing modal, filtros literais, ordenação, Enter, duplo clique e cancelamento|
|dcdc0d5|Driver SQLite JDBC atualizado de3.50.3.0 para3.55.0.0, com suíte inteira verde|
|9dbba0a|2 casos com aspas e texto SQL como dado, sem executar injeção|
|fcd29ec|Bancos locais personalizados e configurações locais ignorados; exceção para demo fictícia|

São57 casos novos em sete classes. Nenhuma asserção antiga foi alterada. Bugs foram reproduzidos com testes vermelhos antes das correções. Suíte final: **311 testes,0 falhas,0 erros,0 ignorados**. JaCoCo0.8.14: **3336/3889 linhas,85,78%**, sem excluir classes. A medição inicial desta rodada era254 testes e79,86%. Ramos:687/963,71,34%; cobertura de linhas não é garantia de todos os caminhos.

Foram revisados login e senhas, clientes, veículos, vendedores, vendas e comissões, consultas SQL, filtros, exceções e transações por leitura dos fluxos e testes automatizados. Em uma nova cópia remota foram executados exatamente os comandos do README: instalação `mvn -B -DskipTests package`, testes `mvn test`, cobertura `mvn -P cobertura clean verify` e abertura do produto com a base demo. Login admin, visão geral, estoque com4 disponíveis, histórico com12 vendas e SQL J01 com12 resultados foram conferidos na interface. A janela encerrou normalmente. A clonagem foi autenticada: acesso público continua pendente.

## Segurança e qualidade

Todas as referências locais após fetch foram examinadas:409 blobs Git únicos. A busca de padrões de tokens GitHub/AWS/Google/Slack e chaves privadas não identificou segredo real. Nove ocorrências de literais de senha, incluindo versões históricas, correspondem ao bootstrap demonstrativo e a fixtures de testes. Não são nove senhas reais. Não foram encontrados arquivos sensíveis pelos padrões de nome examinados. Isso é uma inspeção com escopo limitado, não prova absoluta da ausência de dados sensíveis. Nenhum histórico foi reescrito. Dados TXT locais preexistentes não foram publicados; identidades legítimas de autoria continuam no histórico conforme o M04.

As senhas públicas do README são somente de demonstração. A autenticação usa PBKDF2; não usar dados nem senhas reais na demo. A corrupção do registro de acesso agora mantém o login bloqueado, sem redefinição automática. Novos testes confirmam parâmetros SQL literais e rollback real de transações. SQLite é local e não usa credencial de servidor.

As nove dependências resolvidas do projeto, incluindo testes, foram consultadas no OSV em14/12/2026: nenhum aviso retornado para essas versões. O driver foi atualizado para3.55.0.0 após consultar [avisos oficiais do SQLite](https://www.sqlite.org/cves.html) e [releases do Xerial](https://github.com/xerial/sqlite-jdbc/releases). Dependências: sqlite-jdbc3.55.0.0; JUnit Jupiter agregado/API/params/engine5.14.2; JUnit Platform commons/engine1.14.2; opentest4j1.3.0; apiguardian1.1.2. AssertJ não faz parte da árvore deste projeto; avisos de dependências de desenvolvimento do próprio driver não foram atribuídos indevidamente à aplicação. OSV sem avisos não garante ausência de vulnerabilidades.

A separação MVC/Repository, interfaces de persistência e transações existentes foi mantida. A implementação ainda concentra coordenação em telas/controladores e possui repositórios TXT legados; essas limitações não justificam mudança arquitetural na véspera da entrega. Não foram encontrados imports, código morto ou dependências removíveis com benefício suficiente e seguro para esta rodada. Os dois smells reservados aos colegas permanecem deliberadamente pendentes. Não se declara conformidade completa com SOLID nem segurança para uso comercial.

## M04, oito critérios e continuidade

As cinco páginas do M04 foram relidas. Situação individual dos oito critérios e seus riscos em [checklist.md](checklist.md). As duas fichas de André têm evidências exatas na referência c98e28c, commits exclusivos04925c2/b846ab6, mensagens no formato do professor e nenhum teste alterado. Os nove commits escolhidos para contribuição existem na main e têm autores reais; cada colega ainda deve confirmar seus três. O percurso contém cinco etapas e a retrospectiva seis episódios verificáveis.

O slide E12 foi localizado e lido: a atividade previa desenho em papel. O desenho original da equipe não foi localizado no histórico completo, arquivos ZIP disponíveis ou buscas E12/UML no Drive. O modelo atual é reconstruído do código e está identificado assim. Confirmar com a equipe ou anexar foto do original; não inventar comparação histórica.

Os arquivos `repository/jdbc/JdbcVeiculoRepository.java` (ficha3,linha109) e `controller/VendedorController.java` (ficha4,linha50) continuam byte a byte iguais à referência c98e28c no Git. Evidências e instruções permanecem válidas. [Ayrton](ayrton.md) deve publicar primeiro, [Felipe](felipe.md) depois, com identidade própria e testes antes/depois/após cada commit. Fazer `git pull --ff-only origin main` antes de iniciar.

Ayrton ainda precisa tornar o repositório público: André possui push, sem administração; a alteração de visibilidade não foi possível. Depois das fichas3/4: conferir hashes/diffs/autores/mensagens, repetir teste e cobertura, auditar clone do hash final e acesso sem login, completar documento/PDF e revisar limite de8 páginas. Os três enviam individualmente o mesmo PDF no Classroom até17/12 às15h. A preparação de André está encerrada nesta rodada; a entrega da equipe ainda depende dessas etapas.
