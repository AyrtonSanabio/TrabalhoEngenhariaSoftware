# Configuração e execução

O procedimento de instalação e os comandos oficiais estão no [README](../README.md#execução-rápida). Use uma pasta com permissão de escrita, JDK 21 e Maven 3.9 ou superior. Não há caminho pessoal obrigatório.

```powershell
git clone https://github.com/AyrtonSanabio/TrabalhoEngenhariaSoftware.git
cd TrabalhoEngenhariaSoftware
mvn -B -DskipTests package
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main" "-Dconcessionaria.db=dados/demo/concessionaria_demo.db"
```

O produto usa Swing e SQLite local. Não há porta HTTP nem servidor de banco para instalar. A primeira compilação baixa as bibliotecas Maven. As tabelas e migrações são preparadas ao abrir a aplicação.

## Configuração do banco

A prioridade é: propriedade Java `concessionaria.db`, variável `CONCESSIONARIA_DB`, depois `dados/concessionaria.db`. Nenhuma variável é obrigatória. O banco normal é criado vazio; `dados/demo/concessionaria_demo.db` contém dados fictícios e é usado no comando acima.

Para recriar apenas a demonstração (apaga os dados da base demo):

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.PrepararBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

Para conferir integridade e relatórios:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.VerificarBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

Não execute a recriação sobre dados de uso real. Feche a aplicação antes de copiar o banco como backup. Arquivos TXT antigos não são importados automaticamente.

## Testes e cobertura

```powershell
mvn test
mvn -P cobertura clean verify
```

Os testes usam bancos temporários. Os testes de janelas precisam de ambiente gráfico: execute em uma sessão gráfica; em Linux sem tela, use `xvfb-run -a mvn test`, com Xvfb previamente instalado. Resultados: `target/surefire-reports/`; cobertura JaCoCo: `target/site/jacoco/index.html`. A cobertura medida e os registros do CP6 estão em [entrega-final/validacao.md](entrega-final/validacao.md).

## Perfis e senhas

As senhas iniciais de demonstração e as permissões dos perfis estão no README. Na tela do administrador, **Senhas de acesso** troca as credenciais compartilhadas. Em **Vendedores → Definir senha**, cadastra-se a credencial pessoal de comissão. As senhas são armazenadas como hash PBKDF2, não como texto.

## Fluxo principal

`VendaView` → `VendaController` → `Venda` → `JdbcVendaRepositorio`. A persistência e a baixa do estoque usam a mesma transação. `ConexaoBanco` habilita chaves estrangeiras; `ErroBanco` traduz falhas em mensagens. Evidências: `src/main/java/br/com/f2a/concessionaria/repository/jdbc/` e seus testes em `src/test/java/`.
