package br.com.f2a.concessionaria.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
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

        validarCamposObrigatorios(codigo, nome, cpf);

        String cpfNormalizado = normalizarCpfObrigatorio(cpf);
        garantirCodigoDisponivel(codigo);

        Vendedor novoVendedor = new Vendedor(codigo, nome, cpfNormalizado);
        aplicarDadosOpcionais(novoVendedor, telefone, email, salarioFixo, comissao);

        return repository.salvar(novoVendedor);
    }

    /** Dados opcionais: contatos e valores, convertidos do texto da tela. */
    private void aplicarDadosOpcionais(Vendedor vendedor, String telefone, String email,
                                       String salarioFixo, String comissao) {
        vendedor.setTelefone(telefone);
        vendedor.setEmail(email);
        vendedor.setSalarioFixo(converterValor(salarioFixo, "Salário"));
        vendedor.setComissaoPercentual(converterValor(comissao, "Comissão"));
    }

    /** Campos obrigatorios, conferidos na ordem codigo, nome e CPF. */
    private void validarCamposObrigatorios(String codigo, String nome, String cpf) {
        if (NormalizadorTexto.estaVazio(codigo)) {
            throw new IllegalArgumentException("Informe o código.");
        }

        if (NormalizadorTexto.estaVazio(nome)) {
            throw new IllegalArgumentException("Informe o nome.");
        }

        if (NormalizadorTexto.estaVazio(cpf)) {
            throw new IllegalArgumentException("Informe o CPF.");
        }
    }

    /** CPF sem pontuacao; recusa o que ficar vazio depois de normalizar. */
    private String normalizarCpfObrigatorio(String cpf) {
        // Sem "new": normalizar() e um metodo static.
        String cpfNormalizado = CpfNormalizado.normalizar(cpf);

        if (cpfNormalizado.isBlank()) {
            throw new IllegalArgumentException("Informe o CPF.");
        }
        return cpfNormalizado;
    }

    /**
     * Conferencia antes de salvar, para a mensagem sair mais clara do que
     * a do repositorio.
     */
    private void garantirCodigoDisponivel(String codigo) {
        if (repository.existePorCodigo(codigo)) {
            throw new IllegalArgumentException("Código já cadastrado.");
        }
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
        // Editar os dados cadastrais nao pode apagar a senha ja definida.
        atualizado.restaurarCredencial(existente.getCredencial());
        return repository.atualizar(atualizado);
    }

    // -----------------------------------------------------------------
    // Senha de acesso a comissao
    // -----------------------------------------------------------------

    /**
     * Define ou troca a senha do vendedor. Guarda so o hash com salt.
     *
     * Os arrays recebidos nao sao alterados: a tela que os criou e quem
     * deve limpa-los depois. Nenhuma mensagem repete a senha.
     */
    public ResultadoGravacao definirSenha(String codigo, char[] senha, char[] confirmacao) {
        Vendedor vendedor = buscarVendedorPorCodigo(codigo);
        if (vendedor == null) {
            throw new IllegalArgumentException("Vendedor não encontrado.");
        }
        if (senha == null || confirmacao == null || !Arrays.equals(senha, confirmacao)) {
            throw new IllegalArgumentException("A confirmação não confere com a senha.");
        }
        vendedor.definirSenha(senha);
        return repository.atualizar(vendedor);
    }

    /**
     * Confere codigo e senha e devolve o vendedor autenticado.
     *
     * Codigo inexistente e senha errada recebem a mesma mensagem, para a tela
     * nao revelar quais codigos existem. Cadastro antigo sem senha fica
     * bloqueado ate o gerente definir uma.
     */
    public Vendedor autenticar(String codigo, char[] senha) {
        if (NormalizadorTexto.estaVazio(codigo) || senha == null || senha.length == 0) {
            throw new IllegalArgumentException("Informe o código e a senha.");
        }
        Vendedor vendedor = repository.buscarPorCodigo(codigo.trim());
        if (vendedor == null) {
            throw new IllegalArgumentException("Código ou senha inválidos.");
        }
        if (!vendedor.possuiSenha()) {
            throw new IllegalArgumentException(
                    "Vendedor sem senha definida. Peça ao gerente para cadastrar a senha.");
        }
        if (!vendedor.confereSenha(senha)) {
            throw new IllegalArgumentException("Código ou senha inválidos.");
        }
        return vendedor;
    }

    public ResultadoGravacao excluirVendedor(String codigo) {
        if (NormalizadorTexto.estaVazio(codigo)) {
            throw new IllegalArgumentException("Informe o código.");
        }
        return repository.excluir(codigo.trim());
    }
}
