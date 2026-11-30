package br.com.f2a.concessionaria.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.util.ConversorMonetario;
import br.com.f2a.concessionaria.util.CpfNormalizado;
import br.com.f2a.concessionaria.util.NormalizadorTexto;

/**
 * Regras de cadastro, listagem e busca de vendedores.
 *
 * Segue o mesmo formato do ClienteController: recebe texto vindo da tela,
 * valida, monta o objeto e manda o repositorio guardar. A tela nao valida
 * nada e o repositorio nao decide nada.
 */
public class VendedorController {

    private final VendedorRepository repository;

    public VendedorController(VendedorRepository repository) {
        this.repository = repository;
    }

    // -----------------------------------------------------------------
    // Cadastro e validacoes (task #21)
    // -----------------------------------------------------------------

    /**
     * Cadastra um vendedor a partir do que foi digitado na tela.
     *
     * Recebe tudo como texto porque e assim que os dados chegam dos campos.
     * A conversao para numero acontece aqui, e nao na tela, para a regra
     * ficar num lugar so.
     *
     * @param salarioFixo texto do salario; em branco significa zero
     * @param comissao    texto do percentual; em branco significa zero
     * @return se o vendedor tambem foi gravado no arquivo, alem da memoria
     */
    public ResultadoGravacao cadastrarVendedor(String codigo, String nome, String cpf,
                                  String telefone, String email,
                                  String salarioFixo, String comissao) {

        // Campos obrigatorios.
        if (NormalizadorTexto.estaVazio(codigo)) {
            throw new IllegalArgumentException("Informe o código.");
        }

        if (NormalizadorTexto.estaVazio(nome)) {
            throw new IllegalArgumentException("Informe o nome.");
        }

        if (NormalizadorTexto.estaVazio(cpf)) {
            throw new IllegalArgumentException("Informe o CPF.");
        }

        // Sem "new": normalizar() e um metodo static.
        String cpfNormalizado = CpfNormalizado.normalizar(cpf);

        if (cpfNormalizado.isBlank()) {
            throw new IllegalArgumentException("Informe o CPF.");
        }

        // Conferencia antes de salvar, para a mensagem sair mais clara do que
        // a do repositorio.
        if (repository.existePorCodigo(codigo)) {
            throw new IllegalArgumentException("Código já cadastrado.");
        }

        Vendedor novoVendedor = new Vendedor(codigo, nome, cpfNormalizado);

        // Dados opcionais.
        novoVendedor.setTelefone(telefone);
        novoVendedor.setEmail(email);
        novoVendedor.setSalarioFixo(converterValor(salarioFixo, "Salário"));
        novoVendedor.setComissaoPercentual(converterValor(comissao, "Comissão"));

        return repository.salvar(novoVendedor);
    }

    /**
     * Converte texto em numero aceitando os formatos brasileiros.
     *
     * Reaproveita o ConversorMonetario do pacote util, entao "2400",
     * "2.400,00" e "R$ 2.400,00" funcionam igual. Campo em branco vale zero,
     * porque nem todo vendedor tem salario fixo ou comissao.
     */
    private BigDecimal converterValor(String texto, String nomeDoCampo) {
        if (NormalizadorTexto.estaVazio(texto)) {
            return BigDecimal.ZERO;
        }

        try {
            return ConversorMonetario.converter(texto);
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(nomeDoCampo + ": valor inválido.");
        }
    }

    // -----------------------------------------------------------------
    // Listagem e busca por codigo (task #22)
    // -----------------------------------------------------------------

    /**
     * Busca um vendedor pelo codigo. Devolve null quando nao encontra, para
     * a tela decidir a mensagem, igual ao buscarClientePorCpf.
     */
    public Vendedor buscarVendedorPorCodigo(String codigo) {
        if (NormalizadorTexto.estaVazio(codigo)) {
            throw new IllegalArgumentException("Informe o código.");
        }

        return repository.buscarPorCodigo(codigo);
    }

    public List<Vendedor> listarVendedores() {
        return repository.listarTodos();
    }

    /**
     * Lista apenas os vendedores em atividade.
     *
     * Serve para a tela de venda oferecer so quem pode vender, sem apagar do
     * sistema quem foi desligado.
     */
    public List<Vendedor> listarAtivos() {
        List<Vendedor> ativos = new ArrayList<>();
        for (Vendedor vendedor : repository.listarTodos()) {
            if (vendedor.isAtivo()) {
                ativos.add(vendedor);
            }
        }
        return ativos;
    }

    public boolean existeCodigo(String codigo) {
        return repository.existePorCodigo(codigo);
    }

    /** Quantidade de vendedores cadastrados. Serve para conferir os testes. */
    public int total() {
        return repository.listarTodos().size();
    }

    public ResultadoGravacao atualizarVendedor(String codigo, String nome, String cpf,
            String telefone, String email, String salarioFixo, String comissao, boolean ativo) {
        Vendedor existente = buscarVendedorPorCodigo(codigo);
        if (existente == null) {
            throw new IllegalArgumentException("Vendedor não encontrado.");
        }
        Vendedor atualizado = new Vendedor(existente.getCodigo(), nome, CpfNormalizado.normalizar(cpf));
        atualizado.setTelefone(telefone);
        atualizado.setEmail(email);
        atualizado.setSalarioFixo(converterValor(salarioFixo, "Salário"));
        atualizado.setComissaoPercentual(converterValor(comissao, "Comissão"));
        if (!ativo) {
            atualizado.inativar();
        }
        return repository.atualizar(atualizado);
    }

    public ResultadoGravacao excluirVendedor(String codigo) {
        if (NormalizadorTexto.estaVazio(codigo)) {
            throw new IllegalArgumentException("Informe o código.");
        }
        return repository.excluir(codigo.trim());
    }
}
