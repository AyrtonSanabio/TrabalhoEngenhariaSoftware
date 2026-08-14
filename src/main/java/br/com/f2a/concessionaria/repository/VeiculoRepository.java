package br.com.f2a.concessionaria.repository;

import br.com.f2a.concessionaria.model.Veiculo;

import java.util.ArrayList;
import java.util.List;

public class VeiculoRepository {

    // Esta lista representa um armazenamento temporário enquanto o programa está aberto.
    private final List<Veiculo> veiculos = new ArrayList<>();

    /**
     * Adiciona um veículo ao armazenamento em memória.
     */
    public void salvar(Veiculo veiculo) {
        veiculos.add(veiculo);
    }

    /**
     * Verifica se uma placa já foi cadastrada, ignorando maiúsculas e minúsculas.
     */
    public boolean existePorPlaca(String placa) {
        for (Veiculo veiculo : veiculos) {
            if (veiculo.getPlaca().equalsIgnoreCase(placa)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Retorna uma cópia da lista para impedir alterações diretas no armazenamento.
     */
    public List<Veiculo> listarTodos() {
        return new ArrayList<>(veiculos);
    }
}
