package br.com.f2a.concessionaria.repository;

import br.com.f2a.concessionaria.model.Veiculo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VeiculoRepository {

    /*
     * A placa é a chave do mapa. LinkedHashMap usa busca por hash e também
     * preserva a ordem de cadastro, facilitando a exibição dos veículos.
     */
    private final Map<String, Veiculo> veiculosPorPlaca = new LinkedHashMap<>();

    /**
     * Adiciona um veículo ao armazenamento em memória.
     */
    public void salvar(Veiculo veiculo) {
        veiculosPorPlaca.put(normalizarPlaca(veiculo.getPlaca()), veiculo);
    }

    /**
     * Verifica diretamente pela chave do mapa se uma placa já foi cadastrada.
     * Em média, essa operação possui complexidade O(1).
     */
    public boolean existePorPlaca(String placa) {
        return veiculosPorPlaca.containsKey(normalizarPlaca(placa));
    }

    /**
     * Busca uma placa exata usando o acesso por hash do mapa.
     */
    public Veiculo buscarPorPlaca(String placa) {
        return veiculosPorPlaca.get(normalizarPlaca(placa));
    }

    /**
     * Retorna uma cópia da lista para impedir alterações diretas no armazenamento.
     */
    public List<Veiculo> listarTodos() {
        return new ArrayList<>(veiculosPorPlaca.values());
    }

    /**
     * Percorre os veículos e retorna somente os que ainda estão disponíveis.
     */
    public List<Veiculo> listarDisponiveis() {
        List<Veiculo> disponiveis = new ArrayList<>();

        for (Veiculo veiculo : veiculosPorPlaca.values()) {
            if (veiculo.isDisponivel()) {
                disponiveis.add(veiculo);
            }
        }

        return disponiveis;
    }

    /**
     * Realiza busca parcial por marca, ignorando maiúsculas e minúsculas.
     */
    public List<Veiculo> buscarPorMarca(String marca) {
        List<Veiculo> encontrados = new ArrayList<>();
        String termoNormalizado = marca.toLowerCase(Locale.ROOT);

        for (Veiculo veiculo : veiculosPorPlaca.values()) {
            if (veiculo.getMarca().toLowerCase(Locale.ROOT).contains(termoNormalizado)) {
                encontrados.add(veiculo);
            }
        }

        return encontrados;
    }

    /**
     * Realiza busca parcial por modelo, ignorando maiúsculas e minúsculas.
     */
    public List<Veiculo> buscarPorModelo(String modelo) {
        List<Veiculo> encontrados = new ArrayList<>();
        String termoNormalizado = modelo.toLowerCase(Locale.ROOT);

        for (Veiculo veiculo : veiculosPorPlaca.values()) {
            if (veiculo.getModelo().toLowerCase(Locale.ROOT).contains(termoNormalizado)) {
                encontrados.add(veiculo);
            }
        }

        return encontrados;
    }

    /**
     * Padroniza a placa para que a chave tenha sempre o mesmo formato.
     */
    private String normalizarPlaca(String placa) {
        return placa.trim().toUpperCase(Locale.ROOT);
    }
}
