# Testes e cobertura — rodada de 14/12/2026

Comandos reproduzíveis, na raiz: `mvn test` e `mvn -P cobertura clean verify`. Ambiente medido: JDK21.0.13, Maven3.9.11, Windows com sessão gráfica. JaCoCo0.8.14, sem exclusões de classes.

| Momento | Testes | Falhas | Erros | Ignorados |
| --- | ---: | ---: | ---: | ---: |
| Antes da faxina, c98e28c |239|0|0|0|
| Ficha1 antes/depois/após04925c2 |239|0|0|0|
| Ficha2 antes/depois/apósb846ab6 |239|0|0|0|
| Novos testes de relatórios,68646a3 |254|0|0|0|

Linha de base:3076/3866linhas,79,57%. Medição depois das duas fichas e dos15novos testes: **79.86%** (3096/3877linhas). Valores detalhados em `medicao.json`. A cobertura pode mudar após as fichas dos colegas; repetir no hash avaliado.

Os novos testes cobrem seleção de relatório, mês/ano ausentes, não numéricos ou fora do intervalo, espaços, consultas sem filtro, cópias defensivas, listas não modificáveis e NULL SQL. Não modificam testes antigos nem asserções das fichas.

Suíte em `src/test/java/`. JUnit5 e Surefire geram `target/surefire-reports`; JaCoCo gera `target/site/jacoco/index.html` e `.xml`. Alguns testes de JFrame usam uma precondição de ambiente gráfico legítima: nesta máquina nenhum foi ignorado. Em servidor sem tela é preciso ambiente gráfico/Xvfb, como documentado no README.

Os logs completos foram preservados fora do código na pasta da entrega. As alterações preexistentes em dados TXT e os espaços finais locais de Main.java não foram incluídos nos commits desta rodada. Clone limpo e abertura do produto serão registrados após a publicação.

Não foi confirmado bug de produção nesta inspeção. Foram corrigidas instruções de instalação que dependiam de caminho pessoal e texto antigo que dizia não haver publicação. Não foi inventada correção de bug para gerar commit.
