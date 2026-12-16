# Auditoria antes da entrega

Roteiro de auditoria. Conferência de16/12 registrada em fechamento.md e verificacao-final.json; as etapas abaixo continuam válidas se houver novo commit. O último commit até17/12/2026 15h é o avaliado; atualizar o cabeçalho depois da última alteração e não versionar o PDF final em novo commit.

1. Conferir o repositório público sem autenticação. André tem permissão de escrita, mas não administração; a visibilidade depende de Ayrton. Não presumir público por conseguir clonar autenticado.
2. `git clone https://github.com/AyrtonSanabio/TrabalhoEngenhariaSoftware.git`; entrar na pasta; `git checkout HASH_DO_PDF`; conferir `git rev-parse HEAD`.
3. Conferir JDK21/Maven e seguir exatamente os comandos da seção1 e do README: instalar com `mvn -B -DskipTests package`, abrir Main com o banco demo, depois `mvn test` e `mvn -P cobertura clean verify`.
4. Usar sessão gráfica. Conferir totais de testes, falhas, erros e ignorados nos XML; medir linhas pelo contador LINE do JaCoCo, sem confundir taxa de aprovação com cobertura.
5. Conferir login, restrições dos perfis, estoque, clientes, registro de venda e comissão; usar exclusivamente banco fictício/temporário. Não alterar banco pessoal.
6. Para cada ficha: `git show HASH --`, conferir autor/mensagem, trecho anterior com `git show HASH^:CAMINHO`, linhas, refactoring e ausência de alteração de asserções. Pelo menos quatro resolvidas e uma própria por aluno.
7. Conferir três commits de cada aluno com `git show --format=fuller HASH` e `git merge-base --is-ancestor HASH origin/main`. Os hashes devem existir e o texto descrever o diff.
8. Revisar cinco etapas do percurso, seis episódios da retrospectiva, nove contribuições para os três alunos, nomes alfabéticos e todas as identidades verificadas. O usuário esclareceu que Arthur era Felipe usando o computador do irmão; não há quarto aluno nem autoria artificial.
9. Conferir os dois quadros no topo, ordem e nomes dos campos, quatro seções CP7, máximo8p e nome Fechamento-Controle-de-Vendas-para-Concessionaria.pdf. Inspecionar visualmente todas as páginas.
10. PDF único e idêntico entregue por André, Ayrton e Felipe no Classroom. Envio e confirmações individuais não são automatizados nesta rodada. Se houver novo commit, atualizar hash, métricas e verificações afetadas.

Não usar force push, squash, novas branches, merges ou alteração de autoria. Se main divergir durante publicação dos colegas, interromper e combinar a ordem antes de prosseguir.
