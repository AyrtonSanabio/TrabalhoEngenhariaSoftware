package br.com.f2a.concessionaria.service;

import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.VeiculoRepository;

import java.math.BigDecimal;
import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class VeiculoService {

    private static final int ANO_MINIMO = 1886;

    private final VeiculoRepository repository;

    public VeiculoService(VeiculoRepository repository) {
        this.repository = repository;
    }

    /**
     * Valida os dados, cria o veículo e o salva em memória.
     * O veículo criado é retornado para que o controller possa confirmar o cadastro.
     */
    public Veiculo cadastrar(String placa, String marca, String modelo, int ano, BigDecimal preco) {
        String placaNormalizada = validarTextoObrigatorio(placa, "Placa").toUpperCase(Locale.ROOT);
        String marcaNormalizada = validarTextoObrigatorio(marca, "Marca");
        String modeloNormalizado = validarTextoObrigatorio(modelo, "Modelo");

        if (repository.existePorPlaca(placaNormalizada)) {
            throw new IllegalArgumentException("Já existe um veículo com a placa " + placaNormalizada + ".");
        }

        // Permite veículos do próximo ano, algo comum no mercado automobilístico.
        int anoMaximo = Year.now().getValue() + 1;
        if (ano < ANO_MINIMO || ano > anoMaximo) {
            throw new IllegalArgumentException(
                    "O ano deve estar entre " + ANO_MINIMO + " e " + anoMaximo + ".");
        }

        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }

        Veiculo veiculo = new Veiculo(
                placaNormalizada,
                marcaNormalizada,
                modeloNormalizado,
                ano,
                preco);

        repository.salvar(veiculo);
        return veiculo;
    }

    /**
     * Retorna apenas os veículos que ainda podem ser vendidos.
     */
    public List<Veiculo> listarDisponiveis() {
        return repository.listarDisponiveis();
    }

    /**
     * Busca uma placa exata e devolve uma lista vazia quando ela não existe.
     * A lista mantém a exibição das três formas de busca com a mesma interface.
     */
    public List<Veiculo> buscarPorPlaca(String placa) {
        String placaNormalizada = validarTextoObrigatorio(placa, "Placa").toUpperCase(Locale.ROOT);
        Veiculo veiculo = repository.buscarPorPlaca(placaNormalizada);

        if (veiculo == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(veiculo);
    }

    /**
     * Busca todas as marcas que contenham o texto informado.
     */
    public List<Veiculo> buscarPorMarca(String marca) {
        String termo = validarTextoObrigatorio(marca, "Marca");
        return repository.buscarPorMarca(termo);
    }

    /**
     * Busca todos os modelos que contenham o texto informado.
     */
    public List<Veiculo> buscarPorModelo(String modelo) {
        String termo = validarTextoObrigatorio(modelo, "Modelo");
        return repository.buscarPorModelo(termo);
    }

    /**
     * Obtém um veículo para operações que exigem que ele exista.
     */
    public Veiculo obterPorPlaca(String placa) {
        String placaNormalizada = validarTextoObrigatorio(placa, "Placa").toUpperCase(Locale.ROOT);
        Veiculo veiculo = repository.buscarPorPlaca(placaNormalizada);

        if (veiculo == null) {
            throw new IllegalArgumentException(
                    "Nenhum veículo encontrado com a placa " + placaNormalizada + ".");
        }

        return veiculo;
    }

    /**
     * Remove espaços das extremidades e rejeita campos obrigatórios vazios.
     */
    private String validarTextoObrigatorio(String valor, String nomeDoCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeDoCampo + " não pode ficar vazio.");
        }

        return valor.trim();
    }
}
