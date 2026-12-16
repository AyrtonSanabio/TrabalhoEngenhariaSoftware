# Modelo atual do domínio

Classe central do E12 confirmada pela equipe em16/12/2026: **Venda**, implementada em `src/main/java/br/com/f2a/concessionaria/model/Venda.java` (criação77a6f79). O diagrama abaixo é uma reconstrução de14/12/2026 a partir de `src/main/java/br/com/f2a/concessionaria/model/`, não cópia de um artefato original E12 que não foi localizado. A classe central é Venda, criada em77a6f79; Veiculo foi criado em40b0833. O comportamento atual e as cardinalidades são conferíveis em Venda.java e no esquema SQL.

```mermaid
classDiagram
    Cliente "1" <-- "0..*" Venda : comprador
    Vendedor "1" <-- "0..*" Venda : responsável
    Veiculo "1" <-- "0..1" Venda : negociado
    class Venda {
        -BigDecimal valor
        -LocalDate data
        -BigDecimal comissaoPercentual
        -BigDecimal valorComissao
        +reconstituir()
    }
    class Veiculo {
        -String chassi
        -StatusVeiculo status
        +estaDisponivel()
        +marcarComoVendido()
    }
```

Repository separa persistência do controller: `VendaController` depende de `VendaRepositorio`; `JdbcVendaRepositorio` implementa a persistência SQLite. A versão em memória/TXT permanece para compatibilidade e testes. O padrão é verificável em54232da e71839e6; não se declara que tenha sido apresentado em sala sem evidência.
