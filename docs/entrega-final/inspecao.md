# Inspeção do próprio código — 14/12/2026

Referência inicial: `c98e28c`. Catálogo: [capítulo 9 de Engenharia de Software Moderna](https://engsoftmoderna.info/cap9.html). M04 foi lido integralmente (cinco páginas); E31 não foi localizado entre os anexos disponíveis, por isso não se atribui a ele evidência inexistente. O exercício E30 foi feito em outro repositório e fornece o procedimento, não fichas deste produto.

| Item do catálogo | Investigação e decisão |
| --- | --- |
| Código Duplicado | Ficha3: sequências de vinculação de14 campos em `JdbcVeiculoRepository.atualizar` e `preencher`; clone Tipo2, com variáveis e índices diferentes. Reservado a Ayrton. |
| Métodos Longos | Fichas1 e2: construtores `LoginView` e `VisaoGeralView` misturavam montagem e configuração de vários componentes; extraídos métodos coesos. Ficha4: `VendedorController.cadastrarVendedor` mistura validações, conversão e opcionais; reservado a Felipe. O tamanho foi analisado junto às responsabilidades, sem limiar automático. |
| Classes Grandes | Telas e `RelatorioRepository` são os maiores arquivos; o catálogo SQL é coeso. Não extraímos classes apenas pelo tamanho. |
| Feature Envy | Mapeadores JDBC usam dados de entidades por sua responsabilidade de persistência. Não foi escolhida movimentação sem benefício demonstrado. |
| Métodos com Muitos Parâmetros | Formulários de veículo/vendedor recebem muitos campos; criar objetos de entrada fica para evolução posterior, evitando alterar contrato junto às fichas. |
| Variáveis Globais | Constantes visuais são imutáveis; não foram classificadas como estado global mutável. |
| Obsessão por Tipos Primitivos | CPF e código são strings, mas há normalização centralizada. Objeto de valor exigiria alteração ampla; não selecionado. |
| Objetos Mutáveis | Entidades de cadastro precisam de edição. `Venda` mantém valores históricos finais e `RelatorioResultado` copia as listas; a proteção foi verificada com novos testes. |
| Classes de Dados | Os records de relatório são DTOs; movimentar consulta SQL para eles misturaria domínio e persistência. Não selecionado. |
| Comentários | Comentários explicativos foram distinguidos dos que mascaram blocos complexos. Nenhuma remoção meramente cosmética foi criada como ficha. |

| Clone | Resultado |
| --- | --- |
| Tipo1 | Blocos de configuração Swing têm linhas parecidas, mas não foi selecionado um clone exato independente que justificasse uma quinta ficha. |
| Tipo2 | Confirmado no mapeamento JDBC da ficha 3: mesma estrutura com identificadores e índices distintos. |
| Tipo3 | Semelhanças entre cadastros têm validações diferentes; generalizar agora arriscaria misturar regras. Não selecionado. |
| Tipo4 | Loops de relatórios/resumos podem ter efeitos parecidos, mas não foi demonstrada equivalência suficiente para unificá-los. |

As quatro fichas contêm instâncias reais, não quatro categorias distintas. Evidências originais, linhas e commit anterior estão em `fichas.json`. Duas resolvidas e duas pendentes nesta rodada.
