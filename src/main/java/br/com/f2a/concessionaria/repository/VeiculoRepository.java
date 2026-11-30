package br.com.f2a.concessionaria.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.util.NormalizadorTexto;

/**
 * Guarda e consulta os veiculos enquanto nao existe banco de dados.
 */
public class VeiculoRepository {

    /*
     * Map      → estrutura de chave e valor
     * String   → tipo da chave: chassi do veiculo
     * Veiculo  → tipo do valor: objeto Veiculo
     *
     * LinkedHashMap guarda a ordem de cadastro, entao a listagem sai na ordem
     * em que os veiculos foram inseridos.
     */
    private final Map<String, Veiculo> veiculosPorChassi = new LinkedHashMap<>();

    // O que fazer depois de cada salvar(). Por padrao nada (os dados ficam so
    // na memoria e nao ha o que falhar); o Main liga a gravacao em .txt aqui.
    private Supplier<ResultadoGravacao> aoSalvar = () -> ResultadoGravacao.SUCESSO;

    public void aoSalvar(Supplier<ResultadoGravacao> acao) {
        this.aoSalvar = acao;
    }

    /** Padroniza o chassi antes de usar como chave. */
    private String chave(String chassi) {
        return NormalizadorTexto.normalizar(chassi);
    }

    public ResultadoGravacao salvar(Veiculo veiculo) {
        if (veiculo == null) {
            throw new IllegalArgumentException("Veiculo nao informado.");
        }

        veiculosPorChassi.put(chave(veiculo.getChassi()), veiculo);
        return aoSalvar.get();
    }

    public boolean existePorChassi(String chassi) {
        if (chassi == null) {
            return false;
        }

        return veiculosPorChassi.containsKey(chave(chassi));
    }

    public Veiculo buscarPorChassi(String chassi) {
        if (chassi == null) {
            return null;
        }

        return veiculosPorChassi.get(chave(chassi));
    }

    /**
     * Placa nao e a chave do mapa, entao a busca percorre os valores.
     *
     * Veiculos sem placa nunca casam aqui, porque o saoIguais() recusa nulo.
     * E a protecao para o caso dos zero km, que nao tem placa.
     */
    public boolean existePorPlaca(String placa) {
        for (Veiculo veiculo : veiculosPorChassi.values()) {
            if (NormalizadorTexto.saoIguais(veiculo.getPlaca(), placa)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devolve uma lista nova, e nao a colecao interna, para ninguem de fora
     * conseguir adicionar ou remover veiculos passando por cima das regras.
     */
    public List<Veiculo> listarTodos() {
        return new ArrayList<>(veiculosPorChassi.values());
    }

    public int total() {
        return veiculosPorChassi.size();
    }

    public ResultadoGravacao atualizar(Veiculo veiculo) {
        if (veiculo == null || !existePorChassi(veiculo.getChassi())) {
            throw new IllegalArgumentException("Veículo não encontrado.");
        }
        for (Veiculo atual : veiculosPorChassi.values()) {
            if (!chave(atual.getChassi()).equals(chave(veiculo.getChassi()))
                    && NormalizadorTexto.saoIguais(atual.getPlaca(), veiculo.getPlaca())) {
                throw new IllegalArgumentException("Placa duplicada!");
            }
        }
        veiculosPorChassi.put(chave(veiculo.getChassi()), veiculo);
        return aoSalvar.get();
    }

    public ResultadoGravacao excluir(String chassi) {
        if (veiculosPorChassi.remove(chave(chassi)) == null) {
            throw new IllegalArgumentException("Veículo não encontrado.");
        }
        return aoSalvar.get();
    }
}
