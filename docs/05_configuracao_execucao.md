# Configuração, execução e manutenção local

## Pré-requisitos

- Windows, Linux ou macOS;
- JDK 21;
- Maven 3.9 ou superior;
- internet apenas na primeira execução do Maven, caso as dependências ainda não estejam no cache.

Não é necessário instalar servidor SQLite, criar usuário ou configurar senha. O driver JDBC abre o arquivo local.

## Caminhos desta máquina

- projeto: `C:\Users\admin\Documents\QuartoPeriodo\eng-software`;
- base local padrão: `C:\Users\admin\Documents\QuartoPeriodo\eng-software\dados\concessionaria.db`;
- base fictícia: `C:\Users\admin\Documents\QuartoPeriodo\eng-software\dados\demo\concessionaria_demo.db`.

O código não contém caminho absoluto. Esses caminhos aparecem apenas nas instruções de estudo.

## Compilar e testar

```powershell
cd C:\Users\admin\Documents\QuartoPeriodo\eng-software
mvn test
```

## Criar a base de demonstração

O comando abaixo recria somente um arquivo cujo nome contenha `demo`. Essa proteção reduz o risco de apagar uma base comum por engano.

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.PrepararBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

Ordem interna:

1. abre `estrutura.sql` e cria quatro tabelas, restrições, índices e triggers;
2. abre `dados_demonstracao.sql` e inclui os registros fictícios;
3. confirma a transação;
4. deixa o arquivo pronto para uso.

O povoamento não ocorre ao iniciar a aplicação. Portanto, fechar e abrir não duplica os exemplos.

## Executar a aplicação

Com a base fictícia:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main" "-Dconcessionaria.db=dados/demo/concessionaria_demo.db"
```

Com a base local normal:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main"
```

Outro caminho, sem alterar o código:

```powershell
$env:CONCESSIONARIA_DB = 'C:\temp\minha-concessionaria.db'
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main"
```

Prioridade da configuração: propriedade Java `concessionaria.db`, variável `CONCESSIONARIA_DB`, padrão `dados/concessionaria.db`.

## Conferir o banco físico

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.VerificarBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

Saída esperada principal:

```text
clientes: 12
vendedores: 10
veiculos: 18
vendas: 12
integridade: ok
violacoes_fk: 0
J01: 12 linha(s)
...
S03: 3 linha(s)
```

Também é possível abrir o arquivo em uma ferramenta gráfica compatível com SQLite, como DB Browser for SQLite, e executar `SELECT COUNT(*)` manualmente. Essa ferramenta é opcional.

## Fluxo da interface até o banco

Exemplo de cadastro de cliente:

1. `CadastroClienteView.cadastrar()` lê os campos;
2. `ClienteController.cadastrarCliente(...)` normaliza e valida;
3. `JdbcClienteRepository.salvar(...)` prepara o `INSERT` parametrizado;
4. `ConexaoBanco.abrir()` fornece a conexão com FK habilitada;
5. o banco aplica PK, `NOT NULL` e `CHECK`;
6. a View mostra sucesso ou a mensagem convertida pelo repositório.

Exemplo da venda:

1. `VendaView` envia os dados ao `VendaController`;
2. o controller busca as três entidades e cria `Venda`;
3. `JdbcVendaRepositorio.salvar(...)` desliga o autocommit;
4. um `UPDATE` condicional marca o veículo disponível como vendido;
5. o `INSERT` grava a venda e a comissão histórica;
6. `commit` confirma ambos; qualquer erro executa `rollback` e restaura o objeto em memória.

## Arquivos TXT antigos

`dados/clientes.txt`, `dados/veiculos.txt`, `dados/vendedores.txt` e `dados/vendas.txt` foram preservados sem alteração. Eles não são importados automaticamente, porque uma importação repetida poderia duplicar dados e misturar registros anteriores com a base fictícia. Esta entrega não implementa migração automática; o banco é a fonte principal a partir da integração.

## Empacotamento acadêmico

Se a entrega exigir arquivo compactado, feche a aplicação e crie um ZIP do projeto. Não use RAR. O pedido desta tarefa proíbe publicação e envio ao Classroom, portanto nenhum envio foi executado.
