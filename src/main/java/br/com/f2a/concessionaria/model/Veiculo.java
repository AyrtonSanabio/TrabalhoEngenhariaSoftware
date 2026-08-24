package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;   // números decimais exatos, usados para dinheiro
import java.time.LocalDate;    // data sem hora (dia/mês/ano)
import java.util.Objects;      // utilitários, aqui usado para validar nulo

/**
 * Veiculos comercializados pela concessonaria
 */
public class Veiculo {

    private String chassi;
    private LocalDate dataEntradaEstoque;
    private String placa;
    private String marca;
    private String modelo;
    private String cor;

    // Enums criados antes para poder complementar a classe veiculo
    private CategoriaVeiculo categoria;
    private Combustivel combustivel;
    private StatusVeiculo status;

    private int anoFabricacao;
    private int anoModelo;
    private int quilometragem;

    //Usei o big decimal pois é o mais adequado para usar quando e dinheiro
    private BigDecimal valorCompra;
    private BigDecimal valorVenda;

    private String observacao;

    /**
     * Só entram aqui os campos obrigatorios placa, quilometragem e observação.
     * um carro zero km ainda não tem placa, então
     * exigi-la impediria o cadastro. Esses campos são preenchidos depois, pelos
     * setters.
     */
    public Veiculo(String chassi, String marca, String modelo, CategoriaVeiculo categoria,
                   Combustivel combustivel, String cor, int anoFabricacao, int anoModelo,
                   BigDecimal valorCompra, BigDecimal valorVenda) {

        // Cada atribuição passa por um método de validação (definidos mais
        // abaixo). Se algo estiver errado, o método lança um erro e o objeto
        // nem chega a ser criado.
        this.chassi = exigirTextoPreenchido(chassi, "Chassi");
        this.marca = exigirTextoPreenchido(marca, "Marca");
        this.modelo = exigirTextoPreenchido(modelo, "Modelo");

        this.categoria = Objects.requireNonNull(categoria, "Categoria é obrigatória.");
        this.combustivel = Objects.requireNonNull(combustivel, "Combustível é obrigatório.");

        this.cor = exigirTextoPreenchido(cor, "Cor");
        this.anoFabricacao = anoFabricacao;
        this.anoModelo = anoModelo;
        this.valorCompra = exigirValorNaoNegativo(valorCompra, "Valor de compra");
        this.valorVenda = exigirValorNaoNegativo(valorVenda, "Valor de venda");

        // Estes três não vêm de fora — o próprio sistema decide:
        this.status = StatusVeiculo.DISPONIVEL;      // todo veículo novo entra disponível
        this.dataEntradaEstoque = LocalDate.now();   // now() = data de hoje
        this.quilometragem = 0;
    }


    /**
     * Indica se o veículo pode ser oferecido a um cliente.
     */
    public boolean estaDisponivel() {
        return status == StatusVeiculo.DISPONIVEL;
    }

    /**
     * Reserva o veiculo antes da confirmaçao da venda.
     * So funciona se ele estiver disponível.
     */
    public void reservar() {
        exigirStatusAtual(StatusVeiculo.DISPONIVEL, "reservado");
        this.status = StatusVeiculo.RESERVADO;
    }

    /**
     * Marca o veículo como vendido.
     */
    public void marcarComoVendido() {
        //Verifica se esta disponivel ou reservado 
        if (status != StatusVeiculo.DISPONIVEL && status != StatusVeiculo.RESERVADO) {
            throw new IllegalStateException(
                    "Veículo de chassi " + chassi + " não pode ser vendido: status atual é "
                            + status.getDescricao() + ".");
        }
        this.status = StatusVeiculo.VENDIDO;
    }

    /**
     * Envia o veículo para manutençao, retirando-o da vitrine.
     */
    public void enviarParaManutencao() {
        exigirStatusAtual(StatusVeiculo.DISPONIVEL, "enviado para manutenção");
        this.status = StatusVeiculo.EM_MANUTENCAO;
    }

    /**
     * Devolve o veículo ao estoque após reserva cancelada, manutenção
     * concluída ou venda cancelada.
     */
    public void retornarParaEstoque() {
        this.status = StatusVeiculo.DISPONIVEL;
    }

    /**
     * Metodo auxiliar privado que evita repetir a mesma checagem em varios
     * lugares.
     */
    private void exigirStatusAtual(StatusVeiculo esperado, String acao) {
        if (status != esperado) {
            throw new IllegalStateException(
                    "Veículo de chassi " + chassi + " não pode ser " + acao
                            + ": status atual é " + status.getDescricao() + ".");
        }
    }

    /**
     * Garante que um texto obrigatorio foi realmente preenchido
     */
    private static String exigirTextoPreenchido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        return valor.trim();
    }

    /**
     * Garante que um valor existe e nao e negativo.
     * Zero é aceito: um veículo pode entrar com valor a definir.
     */
    private static BigDecimal exigirValorNaoNegativo(BigDecimal valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        if (valor.signum() < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo.");
        }
        return valor;
    }


    public String getChassi() {
        return chassi;
    }

    /**
     * corrige o chassi digitado errado no cadastro.
     * nao e "setChassi" porque trocar chassi nao e algo
     * rotineiro, e sim conserto de engano. Reaproveita a mesma validaçao do
     * construtor, entao nao da para "corrigir" deixando em branco.
     */
    public void corrigirChassi(String chassiCorreto) {
        this.chassi = exigirTextoPreenchido(chassiCorreto, "Chassi");
    }

    public LocalDate getDataEntradaEstoque() {
        return dataEntradaEstoque;
    }

    /**
     * ajusta a data de entrada no estoque.
     *
     * O construtor assume a data de hoje. Este metodo serve para o caso do
     * veiculo ter entrado antes de ser cadastrado no sistema, ou para
     * corrigir data digitada errada.
     */
    public void corrigirDataEntrada(LocalDate dataCorreta) {
        if (dataCorreta == null) {
            throw new IllegalArgumentException("Data de entrada é obrigatória.");
        }
        this.dataEntradaEstoque = dataCorreta;
    }

    public StatusVeiculo getStatus() {
        return status;
    }

    public String getPlaca() {
        return placa;
    }

    // Sem validação: placa realmente pode ser nula se for 0km
    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    // O setter reaproveita a mesma validação do construtor. Assim é impossível
    // criar um veículo com marca vazia E impossível apagar a marca depois.
    public void setMarca(String marca) {
        this.marca = exigirTextoPreenchido(marca, "Marca");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = exigirTextoPreenchido(modelo, "Modelo");
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = exigirTextoPreenchido(cor, "Cor");
    }

    public CategoriaVeiculo getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaVeiculo categoria) {
        this.categoria = Objects.requireNonNull(categoria, "Categoria é obrigatória.");
    }

    public Combustivel getCombustivel() {
        return combustivel;
    }

    public void setCombustivel(Combustivel combustivel) {
        this.combustivel = Objects.requireNonNull(combustivel, "Combustível é obrigatório.");
    }

    public int getAnoFabricacao() {
        return anoFabricacao;
    }

    public void setAnoFabricacao(int anoFabricacao) {
        this.anoFabricacao = anoFabricacao;
    }

    public int getAnoModelo() {
        return anoModelo;
    }

    public void setAnoModelo(int anoModelo) {
        this.anoModelo = anoModelo;
    }

    public int getQuilometragem() {
        return quilometragem;
    }

    public void setQuilometragem(int quilometragem) {
        if (quilometragem < 0) {
            throw new IllegalArgumentException("Quilometragem não pode ser negativa.");
        }
        this.quilometragem = quilometragem;
    }

    public BigDecimal getValorCompra() {
        return valorCompra;
    }

    public void setValorCompra(BigDecimal valorCompra) {
        this.valorCompra = exigirValorNaoNegativo(valorCompra, "Valor de compra");
    }

    public BigDecimal getValorVenda() {
        return valorVenda;
    }

    public void setValorVenda(BigDecimal valorVenda) {
        this.valorVenda = exigirValorNaoNegativo(valorVenda, "Valor de venda");
    }

    public String getObservacao() {
        return observacao;
    }

    // Observação é texto livre e opcional, então não valida nada.
    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }


    /**
     * Dois veículos são o mesmo quando possuem o mesmo chassi.
     *
     * Por padrão, o Java compara objetos por endereço de memória — ou seja,
     * dois veículos com o mesmo chassi seriam considerados diferentes.
     * Sobrescrevendo equals(), passamos a comparar pelo que importa.
     *
     * O ganho prático: lista.contains(veiculo) passa a detectar chassi
     * duplicado sozinho, sem escrever um laço.
     */
    @Override
    public boolean equals(Object obj) {
        // Se é literalmente o mesmo objeto na memória, já é igual. Atalho rápido.
        if (this == obj) {
            return true;
        }
        // "instanceof" pergunta se o objeto recebido é um Veiculo.
        if (!(obj instanceof Veiculo)) {
            return false;
        }
        // "(Veiculo) obj": trata obj como Veiculo para acessar .chassi.
        return chassi.equalsIgnoreCase(((Veiculo) obj).chassi);
    }

    
    @Override
    public int hashCode() {
        return chassi.toUpperCase().hashCode();
    }

    /**
     * Define como o veículo aparece quando é impresso na tela.
     */
    @Override
    public String toString() {
        return String.format("%s %s (%d/%d) - %s - %s - R$ %s [%s]",
                marca, modelo, anoFabricacao, anoModelo, cor,
                // É um if/else compacto. Evita imprimir "null" quando não há placa.
                placa == null ? "sem placa" : placa,
                // toPlainString evita notação científica (1.5E+4) em valores grandes.
                valorVenda.toPlainString(),
                // Usa a descrição amigável do enum em vez de EM_MANUTENCAO.
                status.getDescricao());
    }
}
