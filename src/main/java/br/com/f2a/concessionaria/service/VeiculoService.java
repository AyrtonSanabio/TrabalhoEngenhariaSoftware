package br.com.f2a.concessionaria.service;

import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.VeiculoRepository;

import java.math.BigDecimal;
import java.time.Year;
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
     * Remove espaços das extremidades e rejeita campos obrigatórios vazios.
     */
    private String validarTextoObrigatorio(String valor, String nomeDoCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeDoCampo + " não pode ficar vazio.");
        }

        return valor.trim();
    }
}
