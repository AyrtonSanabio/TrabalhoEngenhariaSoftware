# Roteiro de apresentação

## Preparação

1. Execute `mvn test` e guarde a tela do resultado.
2. Recrie a base demo com `PrepararBancoDemo`.
3. Execute `VerificarBancoDemo` e mostre as quatro contagens.
4. Abra a aplicação apontando para `dados/demo/concessionaria_demo.db`.
5. Deixe este roteiro e o diagrama de modelagem abertos.

## Demonstração sugerida — 12 a 15 minutos

### 1. Problema e MVP — 1 minuto

“O sistema centraliza estoque, clientes, vendedores e vendas. O fluxo principal começa no cadastro e termina no histórico. Itens como financiamento, nota fiscal e DETRAN ficaram fora do escopo.”

### 2. Arquitetura — 1 minuto

Mostre `Main.java`: ele cria conexão, estrutura, repositórios JDBC, controllers e a janela. Explique que View recebe entrada, Controller valida e coordena, Model representa as regras e Repository executa SQL.

### 3. Modelo e integridade — 2 minutos

Abra `docs/02_modelagem_e_normalizacao.md`. Mostre as quatro tabelas e as três FKs de venda. Destaque:

- veículo em no máximo uma venda pelo `UNIQUE`;
- exclusão protegida por `RESTRICT`;
- dinheiro em centavos inteiros;
- comissão histórica na venda;
- chassi, placa, CPF e código protegidos.

### 4. CRUD — 3 minutos

Use um registro fictício novo:

1. cadastre um cliente;
2. abra a lista e mostre que ele apareceu;
3. edite telefone ou e-mail;
4. exclua porque ainda não possui venda;
5. tente excluir Ana Martins, que possui venda, e mostre a mensagem de vínculo.

Diga que os mesmos quatro passos existem para veículos e vendedores.

### 5. Venda e transação — 2 minutos

Registre uma venda com veículo disponível e data válida. Depois mostre que:

- a venda está no histórico;
- o valor efetivo pode ser diferente do preço anunciado;
- o veículo não aparece mais entre os disponíveis;
- fechar e reabrir mantém os dados.

Abra `JdbcVendaRepositorio.salvar`: explique autocommit desligado, `UPDATE` condicional, `INSERT`, `commit` e `rollback`.

### 6. Resumo e relatórios — 3 minutos

No histórico, aplique um período e destaque quantidade e total efetivamente vendido. Depois, na tela **Relatórios SQL**, execute:

- J01 para demonstrar junção;
- G03 para demonstrar `GROUP BY` e `HAVING`;
- D01 com mês 2 e ano 2025 para demonstrar `strftime`;
- S03 para demonstrar `NOT EXISTS`.

Explique que a tela contém 12 consultas, três por categoria, documentadas separadamente.

### 7. Testes e conclusão — 1 minuto

Mostre o resultado do Maven. Explique que a base de teste usa arquivo temporário e que há teste forçando falha depois da atualização do estoque; o rollback mantém o veículo disponível.

## Perguntas prováveis e respostas

**Por que SQLite?**
Não foi encontrada exigência de outro SGBD. É relacional, usa JDBC, aplica PK/FK/UNIQUE/CHECK/trigger e funciona offline sem servidor.

**Por que não usar `double` para dinheiro?**
`double` representa números binários aproximados. O Java usa `BigDecimal`; o banco guarda centavos inteiros, então R$ 10,10 vira exatamente 1010.

**Como impede vender duas vezes?**
A aplicação consulta disponibilidade, a transação faz `UPDATE ... WHERE situacao='DISPONIVEL'` e exige uma linha, e a FK de veículo em vendas também é `UNIQUE`.

**O que acontece se o `INSERT` da venda falhar?**
O `rollback` desfaz a mudança de situação. Um teste cria um vendedor inexistente para provocar falha de FK e confirma a reversão.

**Por que a comissão aparece em vendedores e vendas?**
No vendedor está a regra atual. Na venda estão o percentual e valor usados naquele dia, para uma alteração futura não mudar o histórico.

**Por que não excluir uma venda?**
Cancelamento exige regras de estorno e auditoria que não foram fornecidas. Apagar histórico comercial sem justificativa seria perigoso e não foi inventado.

**Como está em 3FN se a venda guarda comissão?**
Dados descritivos não são repetidos. A comissão na venda é um fato histórico da própria operação, uma decisão controlada para preservar o valor efetivo daquele momento.

**DELETE foi realmente implementado?**
Sim. Cadastros sem venda são removidos fisicamente. Cadastros vinculados são bloqueados por FK, e vendedor pode ser inativado quando precisa permanecer no histórico.

**Os TXT ainda são usados?**
Não como fonte principal. Eles foram preservados como legado e não são importados automaticamente para evitar duplicidade.

**Todos os requisitos do professor foram atendidos?**
Foram atendidos os requisitos fornecidos e conhecidos. O enunciado completo não foi localizado, então não é correto garantir requisitos desconhecidos.
