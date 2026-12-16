# Sistema de Controle de Vendas para Concessionária

Projeto acadêmico da equipe F2A para integrar os trabalhos de Engenharia de Software e Banco de Dados.

## Login e páginas

O sistema sempre abre na tela de login, que tem só usuário e senha. A
credencial decide a página:

| Usuário | Senha inicial | Página |
| --- | --- | --- |
| `admin` | `Admin@2026` | Administração: tudo (cadastros, estoque, vendas, histórico, comissões de todos, relatórios SQL, vendedores e senhas de acesso) |
| `vendedor` | `Vendas@2026` | Área de vendedores: Veículos, Clientes, Vendas e Comissão |

O usuário `vendedor` é uma credencial única, compartilhada pela equipe de vendas.
As senhas iniciais servem para o primeiro uso e para a apresentação: troque as
duas em **Senhas de acesso**, no menu do administrador. As senhas ficam no banco
apenas como hash PBKDF2, na tabela `acessos`. As duas páginas têm o botão **Sair**,
que volta ao login.

Na área de vendedores:

- **Veículos e Clientes:** consulta, e clientes também podem ser cadastrados, sem edição ou exclusão;
- **Vendas:** a venda é registrada informando apenas o código do vendedor;
- **Comissão:** só aparece com o código e a senha pessoal do vendedor, definida pelo administrador
  em **Vendedores → Definir senha**. Vendedor sem senha definida não acessa a comissão.

Ao trocar de área, os dados da consulta e do formulário de venda são limpos.

## Equipe

- André Nogueira Oliveira
- Ayrton Sanabio
- Felipe Dias Lacerda

## O que o sistema faz

A aplicação Swing controla clientes, veículos, vendedores e vendas de uma concessionária. Ela permite cadastrar, pesquisar, editar e excluir clientes, veículos e vendedores; registrar uma venda; retirar automaticamente o veículo vendido da disponibilidade; consultar histórico, resumo por período, comissões e doze relatórios SQL.

O banco SQLite é a fonte principal. Os arquivos da pasta `dados` com extensão `.txt` foram preservados como legado e não são carregados automaticamente.

## Tecnologias

- Java 21;
- Maven;
- Swing;
- SQLite com JDBC;
- JUnit 5;
- organização em Model, View, Controller e Repository.

SQLite foi escolhido porque nenhum SGBD obrigatório foi encontrado nos materiais disponíveis, funciona sem servidor e sem internet e é simples para uma apresentação acadêmica. Essa escolha é uma decisão desta implementação, não uma afirmação sobre exigência do professor.

## Regras principais

- toda venda referencia um cliente, um veículo e um vendedor existentes;
- somente veículo disponível pode ser vendido;
- o registro da venda e a mudança do veículo para `VENDIDO` ocorrem na mesma transação;
- chassi é único e placa preenchida também é única;
- cada veículo pode aparecer em apenas uma venda;
- valor de venda deve ser positivo e data futura é recusada;
- vendedor inativo não registra nova venda;
- registros usados em vendas não podem ser apagados;
- comissão percentual e valor da comissão ficam registrados na venda, preservando o histórico;
- valores monetários são `BigDecimal` no Java e centavos inteiros no banco.

## Execução rápida

Pré-requisitos: Git, **JDK 21** (não apenas JRE) e **Maven 3.9 ou superior**, disponíveis no PATH. Confira com `java -version`, `javac -version` e `mvn -version`. A primeira instalação precisa de internet para baixar as dependências; depois o produto funciona localmente. Os testes Swing exigem uma sessão gráfica aberta. Em Linux sem interface, use uma sessão gráfica ou `xvfb-run -a mvn test` com Xvfb instalado.

Baixar o projeto:

```powershell
git clone https://github.com/AyrtonSanabio/TrabalhoEngenhariaSoftware.git
cd TrabalhoEngenhariaSoftware
```

Instalar as dependências e compilar:

```powershell
mvn -B -DskipTests package
```

Executar o produto com os dados fictícios incluídos:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main" "-Dconcessionaria.db=dados/demo/concessionaria_demo.db"
```

Rodar os testes:

```powershell
mvn test
```

O produto abre uma janela Swing, sem endereço web ou porta HTTP. SQLite não precisa de servidor, usuário externo ou criação manual de tabelas: o sistema prepara a estrutura ao iniciar. Nenhuma variável de ambiente é obrigatória. As credenciais acima são exclusivamente de demonstração, não credenciais pessoais.

Gerar a cobertura sem excluir classes:

```powershell
mvn -P cobertura clean verify
```

O JaCoCo 0.8.14 gera `target/site/jacoco/index.html` e `target/site/jacoco/jacoco.xml`. O Surefire grava os resultados em `target/surefire-reports/`. O número de testes e a cobertura medidos nesta rodada estão em [Validação da entrega](docs/entrega-final/validacao.md); aprovação dos testes e cobertura são medidas diferentes.

### Solução de problemas

- `mvn` não encontrado: instale o Maven e adicione seu diretório `bin` ao PATH; reabra o terminal.
- `release version 21 not supported`: aponte `JAVA_HOME` para o JDK 21 e confira o Java mostrado em `mvn -version`.
- Testes ignorados por ambiente gráfico: execute em uma sessão com interface; não desative os testes.
- Banco bloqueado: feche outras instâncias da aplicação e ferramentas que estejam mantendo uma transação aberta.
- Credencial de acesso corrompida: a inicialização mantém o acesso bloqueado e não restaura a senha inicial. Recupere um backup válido da base; reiniciar o sistema não redefine a senha.
- Sem permissão para gravar: clone em uma pasta do usuário com permissão de escrita.

### Operações opcionais de banco

Criar novamente a base fictícia de apresentação:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.PrepararBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

Abrir a aplicação usando a base de demonstração:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main" "-Dconcessionaria.db=dados/demo/concessionaria_demo.db"
```

Abrir com a base local normal, criada automaticamente se ainda não existir:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.Main"
```

O caminho do banco pode ser configurado pela propriedade `concessionaria.db` ou pela variável `CONCESSIONARIA_DB`. O padrão é `dados/concessionaria.db`.

## Banco de demonstração

A base [concessionaria_demo.db](dados/demo/concessionaria_demo.db) é exclusivamente fictícia. Ela contém:

| Tabela | Registros |
| --- | ---: |
| clientes | 12 |
| vendedores | 10 |
| veiculos | 18 |
| vendas | 12 |

Os scripts reproduzíveis são:

- [estrutura.sql](src/main/resources/banco/estrutura.sql);
- [dados_demonstracao.sql](src/main/resources/banco/dados_demonstracao.sql).

Conferência automática de contagens e relatórios:

```powershell
mvn compile exec:java "-Dexec.mainClass=br.com.f2a.concessionaria.repository.jdbc.VerificarBancoDemo" "-Dexec.args=dados/demo/concessionaria_demo.db"
```

## Relatórios SQL

A tela **Relatórios SQL** oferece doze consultas independentes:

- junções: J01, J02 e J03;
- agrupamentos/agregações: G01, G02 e G03;
- funções de datas: D01, D02 e D03;
- consultas aninhadas: S01, S02 e S03.

O catálogo completo está em [docs/04_catalogo_de_consultas.md](docs/04_catalogo_de_consultas.md).

## Documentação

- [Requisitos e casos de uso](docs/01_requisitos_e_casos_de_uso.md)
- [Modelagem e normalização](docs/02_modelagem_e_normalizacao.md)
- [Dicionário de dados](docs/03_dicionario_de_dados.md)
- [Catálogo das consultas](docs/04_catalogo_de_consultas.md)
- [Configuração e execução](docs/05_configuracao_execucao.md)
- [Testes e verificações](docs/06_testes_e_verificacoes.md)
- [Checklist e rastreabilidade](docs/07_checklist_e_rastreabilidade.md)
- [Roteiro de apresentação](docs/08_roteiro_de_apresentacao.md)

## Entrega final de Engenharia de Software

O acompanhamento de CP6/CP7 está em [docs/entrega-final](docs/entrega-final/README.md). As fichas dos colegas foram integradas e revalidadas; veja o fechamento e suas ressalvas formais. O PDF é entregue separadamente no Classroom, pelo mesmo arquivo para os três integrantes, até 17/12/2026 às 15h (Brasília).

A [conferência final](docs/entrega-final/fechamento.md) registra311 testes e85,77% de cobertura; o escopo da auditoria anterior permanece documentado em docs/entrega-final/rodada-final.md. Bancos locais personalizados e arquivos `.env` são ignorados; a base fictícia de demonstração continua versionada.

## Limites conhecidos

Integração bancária, emissão fiscal, DETRAN, aplicativo móvel, múltiplas filiais e contabilidade completa estão fora do escopo. Os arquivos TXT são legado e não são migrados automaticamente para SQLite. O login de entrada da área de vendas é compartilhado; a comissão individual exige código e senha pessoal. Não use dados ou credenciais reais na base de demonstração.
