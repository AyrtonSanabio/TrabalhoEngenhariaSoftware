package br.com.f2a.concessionaria.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * funcionario responsavel por registrar as vendas.
 * segue o mesmo formato do Cliente. os dados obrigatórios entram pelo
 * construtor e os opcionais pelos setters.
 */
public class Vendedor {

    // Dados obrigatórios
    /*
     * codigo do vendedor: e a identidade dele dentro do sistema
     * e por ele que o repositorio guarda e busca.
     *
     * nao tem setter de proposito trocar o codigo de um vendedor ja
     * cadastrado deixaria o repositorio com a chave antiga apontando para ele.
     */
    private String codigo;
    private String nome;
    private String cpf;

    // Dados opcionais
    private String telefone;
    private String email;

    //Percentual da comissão, guardado como BigDecimal e não como double.
    private BigDecimal comissaoPercentual = BigDecimal.ZERO;

    /*
     * Salario fixo mensal tambem BigDecimal por ser dinheiro.
     * Comeca em zero: tem vendedor que recebe so comissao.
     */
    private BigDecimal salarioFixo = BigDecimal.ZERO;

    /*
     * vendedor desligado não pode ser escolhido em novas vendas, mas precisa
     * continuar existindo para as vendas antigas dele nao perderem o autor.
     */
    private boolean ativo = true;

    /*
     * Senha de acesso a comissao, guardada so como hash (ver CredencialVendedor).
     * Fica nula em cadastros antigos: o vendedor continua valido para vendas,
     * mas nao consulta a propria comissao ate o gerente definir a senha.
     * Nao existe senha padrao: sem credencial, nenhuma senha confere.
     */
    private CredencialVendedor credencial;

    /**
     * Cria um vendedor com os dados obrigatórios.
     */
    public Vendedor(String codigo, String nome, String cpf) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código é obrigatório.");
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório.");
        }

        this.codigo = codigo.trim();
        this.nome = nome.trim();
        this.cpf = cpf.trim();
    }

    /**
     * Calcula quanto o vendedor recebe sobre o valor de uma venda.
     * pega apenas duas casas decimais ou seja se tiver dizima pega so as duas primeira
     */
    public BigDecimal calcularComissao(BigDecimal valorVenda) {
        if (valorVenda == null || valorVenda.signum() <= 0) {
            throw new IllegalArgumentException("Valor da venda deve ser maior que zero.");
        }

        return valorVenda
                .multiply(comissaoPercentual)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    /**
     * salario final do periodo o fixo mais a comissao sobre tudo que vendeu.
     * nao criei uma variavel pra salario final pois teria que atualizar sempre
     * mais facil chamar a funçao calcular quando for preciso
     */
    public BigDecimal calcularSalarioFinal(BigDecimal totalVendidoNoPeriodo) {
        if (totalVendidoNoPeriodo == null || totalVendidoNoPeriodo.signum() < 0) {
            throw new IllegalArgumentException("Total vendido não pode ser negativo.");
        }

        // Quem nao vendeu nada no mes recebe so o fixo.
        if (totalVendidoNoPeriodo.signum() == 0) {
            return salarioFixo;
        }

        return salarioFixo.add(calcularComissao(totalVendidoNoPeriodo));
    }

    /** Desliga o vendedor sem apagar o histórico de vendas dele. */
    public void inativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }

    /**
     * Define (ou troca) a senha. Guarda so o hash com salt; a senha recebida
     * nao fica em nenhum campo. Recusa senha curta, igual ao codigo ou padrao.
     */
    public void definirSenha(char[] senha) {
        this.credencial = CredencialVendedor.criar(codigo, senha);
    }

    public boolean possuiSenha() {
        return credencial != null;
    }

    /** Sem senha definida, nenhuma tentativa confere. */
    public boolean confereSenha(char[] senha) {
        return credencial != null && credencial.confere(senha);
    }

    /** Usado pelos repositorios para gravar a credencial ja protegida. */
    public CredencialVendedor getCredencial() {
        return credencial;
    }

    /**
     * Usado pelos repositorios ao ler do banco ou do .txt: recoloca a
     * credencial ja protegida, sem recalcular nada. Nulo = sem senha.
     */
    public void restaurarCredencial(CredencialVendedor credencial) {
        this.credencial = credencial;
    }

    // Funções getters
    public String getCodigo() {
        return this.codigo;
    }

    public String getNome() {
        return this.nome;
    }

    public String getCpf() {
        return this.cpf;
    }

    public String getTelefone() {
        return this.telefone;
    }

    public String getEmail() {
        return this.email;
    }

    public BigDecimal getComissaoPercentual() {
        return this.comissaoPercentual;
    }

    public BigDecimal getSalarioFixo() {
        return this.salarioFixo;
    }

    public boolean isAtivo() {
        return this.ativo;
    }

    // Funções Setters
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }

        this.nome = nome.trim();
    }

    // Como telefone e e-mail são opcionais, entradas em branco permanecem nulas.
    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            this.telefone = null;
            return;
        }

        this.telefone = telefone.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            this.email = null;
            return;
        }

        this.email = email.trim();
    }

    /**
     * a comissao pode ser zero (vendedor só com salario fixo) nunca
     * negativa porque isso significa descontar do vendedor a cada venda.
     */
    public void setComissaoPercentual(BigDecimal comissaoPercentual) {
        if (comissaoPercentual == null || comissaoPercentual.signum() < 0) {
            throw new IllegalArgumentException("Comissão não pode ser negativa.");
        }

        this.comissaoPercentual = comissaoPercentual;
    }

    /**
     * o salario pode ser zero (vendedor que recebe so comissao) nunca
     * negativo porque isso significa o vendedor pagar para trabalhar.
     */
    public void setSalarioFixo(BigDecimal salarioFixo) {
        if (salarioFixo == null || salarioFixo.signum() < 0) {
            throw new IllegalArgumentException("Salário não pode ser negativo.");
        }

        this.salarioFixo = salarioFixo;
    }
}
