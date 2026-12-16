# Fechamento CP6 e CP7 — 16/12/2026

## O que foi integrado

Puxados quatro commits próprios dos colegas: b714165 (Ayrton, preenchimento JDBC compartilhado), f2a3739 (Felipe, campos obrigatórios),2b6fc98 (Felipe, CPF e código duplicado) e f9d96bc (Felipe, dados opcionais). Nenhum desses commits altera testes ou asserções. Seus diffs preservam a ordem de validações, mensagens, SQL, centavos e índices dos parâmetros.

As evidências das quatro fichas foram conferidas na referência anterior c98e28c. A ficha3 ficou em um commit. A ficha4 foi feita em três: registramos todos, sem esconder a divergência da exigência de um commit por ficha. Essa é uma ressalva real para o critério de fichas resolvidas; não foi corrigida com reescrita ou autoria artificial.

## Execução reproduzida

Repositório público clonado sem credenciais em16/12. Instalação com `mvn -B -DskipTests package`. Suíte `mvn clean test` reexecutada em0f84109,b714165,f2a3739,2b6fc98 e f9d96bc:311 testes em cada, zero falhas, erros ou ignorados. Essa é uma revalidação dos estados históricos, não uma afirmação sobre comandos que os colegas executaram em suas máquinas.

Na versão final: `mvn -P cobertura clean verify`, JaCoCo0.8.14, **85,77% de linhas (3332/3885)**, sem exclusões. Resultados estruturados em [verificacao-final.json](verificacao-final.json) e [medicao.json](medicao.json). Logs completos e PDF ficam fora do projeto. Os comandos permanecem os do README. Produto aberto pelo comando exato do README: janela de login conferida visualmente e encerrada. Fluxos funcionais validados na suíte; não se declara nova execução manual exaustiva.

## Documento exigido

Um único relatório PDF reúne: dois quadros do cabeçalho; quatro fichas CP6; CP7 com Como rodar, cinco etapas do produto, nove contribuições e retrospectiva com seis episódios. O modelo/ordem dos campos M04 foi preservado. O mesmo arquivo deve ser anexado individualmente pelos três alunos no Classroom até17/12/2026 às15h. Não há outro relatório obrigatório separado, vistoria, apresentação ou CI exigidos pelo M04.

## Limites e providências finais

A equipe confirmou em16/12 que a classe central do E12 era Venda. O CP7 aponta sua implementação atual em src/main/java/br/com/f2a/concessionaria/model/Venda.java, criada em77a6f79. O M04 pede essa identificação e o arquivo atual; não exige anexar o desenho original. Não foi criado outro diagrama nesta rodada. O histórico real do Felipe mostra três commits na ficha4; eventual aceitação da exceção depende do professor. Não se pode garantir10 pontos.

Conferir nomes completos, seleção das três contribuições de cada aluno e o hash do PDF antes de enviar. Se houver qualquer commit novo na main, atualizar o cabeçalho e repetir as verificações afetadas. Nenhuma nova funcionalidade, refactoring ou correção de produção foi adicionada por André nesta rodada de fechamento.
