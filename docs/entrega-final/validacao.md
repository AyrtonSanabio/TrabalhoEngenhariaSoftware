# Registros de testes e cobertura

Situação atual de16/12/2026 em [fechamento.md](fechamento.md) e [verificacao-final.json](verificacao-final.json). Os registros abaixo de14/12 são históricos; a pendência de acesso público neles mencionada foi resolvida.

# Testes e cobertura — rodada de 14/12/2026

Comandos reproduzíveis, na raiz: `mvn test` e `mvn -P cobertura clean verify`. Ambiente medido: JDK21.0.13, Maven3.9.11, Windows com sessão gráfica. JaCoCo0.8.14, sem exclusões de classes.

| Momento | Testes | Falhas | Erros | Ignorados |
| --- | ---: | ---: | ---: | ---: |
| Antes da faxina, c98e28c |239|0|0|0|
| Ficha1 antes/depois/após04925c2 |239|0|0|0|
| Ficha2 antes/depois/apósb846ab6 |239|0|0|0|
| Novos testes de relatórios,68646a3 |254|0|0|0|

Linha de base:3076/3866linhas,79,57%. Medição depois das duas fichas e dos15 novos testes: **79.86%** (3096/3877linhas). Valores detalhados em `medicao.json`. A cobertura pode mudar após as fichas dos colegas; repetir no hash avaliado.

Os novos testes cobrem seleção de relatório, mês/ano ausentes, não numéricos ou fora do intervalo, espaços, consultas sem filtro, cópias defensivas, listas não modificáveis e NULL SQL. Não modificam testes antigos nem asserções das fichas.

Suíte em `src/test/java/`. JUnit5 e Surefire geram `target/surefire-reports`; JaCoCo gera `target/site/jacoco/index.html` e `.xml`. Alguns testes de JFrame usam uma precondição de ambiente gráfico legítima: nesta máquina nenhum foi ignorado. Em servidor sem tela é preciso ambiente gráfico/Xvfb, como documentado no README.

Os logs completos foram preservados fora do código na pasta da entrega. As alterações preexistentes em dados TXT e os espaços finais locais de Main.java não foram incluídos nos commits desta rodada. Clone remoto separado em `ddcadb0`: instalação das dependências e os comandos exatos `mvn test` e `mvn -P cobertura clean verify` passaram, com 254 testes e 79,86% de linhas. O produto abriu pelo comando do README: login demonstrativo de administrador, visão geral e consulta SQL J01 com 12 resultados foram conferidos visualmente. A janela foi encerrada normalmente. A abertura apenas migrou o banco fictício da cópia de auditoria, sem alterar o projeto original.

Não foi confirmado bug de produção nesta inspeção. Foram corrigidas instruções de instalação que dependiam de caminho pessoal e texto antigo que dizia não haver publicação. Não foi inventada correção de bug para gerar commit.

## Última rodada antes dos colegas

Em nova clonagem remota em fcd29ec: `mvn -B -DskipTests package`, `mvn test` e `mvn -P cobertura clean verify` passaram. Resultado: **311 testes, zero falhas/erros/ignorados;85,78% de linhas (3336/3889)**. Foram acrescentados57 casos úteis em sete classes, sem alterar asserções antigas. Os resultados acima de239/254 são históricos. A afirmação de ausência de bug aplica-se à primeira inspeção; esta última rodada reproduziu e corrigiu três bugs. Detalhes e auditoria de segurança em [rodada-final.md](rodada-final.md).

O comando do README abriu a aplicação da nova clonagem, e foram conferidos login admin, visão geral, estoque, histórico e consulta SQL J01; fechamento normal. A base fictícia dessa cópia foi migrada ao iniciar. Os arquivos reservados aos colegas permanecem idênticos à referência c98e28c. Repetir a suíte após os commits deles.

## Acesso público

O clone acima foi autenticado. A API confirma repositório privado; a tentativa autorizada de mudar para público retornou HTTP404, pois André tem escrita mas não administração. Ayrton precisa tornar o mesmo repositório público em Settings → General → Danger Zone → Change visibility. Conferir acesso sem login após a mudança. Esta é uma pendência obrigatória, não uma verificação aprovada.

## Conferência após os colegas — 16/12

Cinco estados consecutivos revalidados,311 testes em cada e nenhuma falha/erro/ignorado. Cobertura final:85,77%, 3332/3885 linhas. Clone sem autenticação confirmado. Nenhum teste dos commits de ficha foi modificado. Ver verificacao-final.json.

## Revalidação final —17/12/2026

Na main recebida em4cb6ab1: `mvn -P cobertura clean verify`,311 testes sem falhas/erros/ignorados;85,77% de linhas (3332/3885). Documentação corrigida para atribuir b999da7 a Ayrton e9c35271 à ficha4 de Felipe. Retrospectiva conferida com3 Sim e3 Não. Os registros anteriores são históricos; referências substituídas pela revisão atual constam em verificacao-final.json.
