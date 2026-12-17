# Fechamento CP6 e CP7 — revisão de17/12/2026

A revisão final conferiu a main atual, os quatro commits das fichas e a autoria de cada uma das nove contribuições. O PDF conserva o modelo M04, os nomes dos campos e a ordem: cabeçalho, CP6 e quatro seções CP7. O arquivo fica fora do repositório para receber o hash final após a publicação da documentação.

## Correções da documentação

- Ayrton: o commit df780ed pertence a Felipe e foi retirado da seleção de Ayrton. Seu lugar foi ocupado por b999da7, de Ayrton, que calculou e exibiu o ticket médio com arredondamento. As outras contribuições de Ayrton são71839e6 e b714165.
- Retrospectiva: exatamente três práticas que funcionaram e três que não funcionaram ou não foram seguidas. Positivas: separação de responsabilidades (790e181,28c49fb), testes automatizados (aacf3e1,cefb872), refactoring em passos pequenos (04925c2,b846ab6). Negativas: commits pequenos em toda a evolução (71839e6,51 arquivos), testes de entradas inválidas desde o início (1a69b44, exclusão com CPF ausente) e documentação reproduzível desde o início (35a28a4 e68646a3, README anterior com caminho pessoal).
- A main recebida já apresenta a ficha4 em um único commit de Felipe,9c35271. As referências antigas da documentação foram atualizadas. Nenhum histórico foi reescrito nesta revisão.

## Verificação

Suíte reexecutada em17/12 com `mvn -P cobertura clean verify`:311 testes, zero falhas, erros ou ignorados. JaCoCo0.8.14:85,77% de linhas (3332/3885), sem excluir classes. Os arquivos de produção e o POM não foram alterados pela revisão. Detalhes em verificacao-final.json, medicao.json e fichas.json.

As quatro fichas possuem evidências anteriores exatas, um commit exclusivo e autoria correspondente:04925c2 e b846ab6 (André),b714165 (Ayrton),9c35271 (Felipe). Nenhum desses commits modifica asserções de teste. O código atual das fichas foi confrontado com os diffs e com a suíte.

O percurso possui cinco etapas. A equipe confirmou Venda como classe central do E12; implementação em src/main/java/br/com/f2a/concessionaria/model/Venda.java, criada em77a6f79. Não se afirma recuperação do desenho original.

Cada integrante deve enviar individualmente o mesmo PDF no Classroom até17/12/2026 às15h (Brasília). O M04 pede um PDF de até8 páginas e repositório público atualizado; não exige relatório separado, vistoria, apresentação ou CI. Não foi feito envio ao Classroom nesta revisão. Se houver novo commit na main, atualizar o hash do PDF e conferir as verificações afetadas.
