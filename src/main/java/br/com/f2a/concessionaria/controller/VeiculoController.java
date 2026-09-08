package br.com.f2a.concessionaria.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.util.NormalizadorTexto;

/**
 * Controller do veiculo. 
 *
 * Enquanto nao existe banco de dados, o estoque vive numa List em memoria.
 * Os dados somem quando o programa fecha, o que serve bem para testar o fluxo.
 * Quando o banco entrar, so esta classe muda: view e model continuam iguais.
 */
public class VeiculoController {

    // lista para poder fazer testes ja que ainda esta sem banco de dados
    private final List<Veiculo> veiculos = new ArrayList<>(); //List<veiculo> significa que essa lista aceita objetos do tipo veículo

    // Cadastra o veiculo depois de conferir que chassi e placa nao se repetem.
    // Verifica se realmente foi enviado um objeto veiculo
    public void cadastrar(Veiculo veiculo) {
        if (veiculo == null) {
            throw new IllegalArgumentException("Veiculo nao informado.");
        }

        if (existeChassi(veiculo.getChassi())) {
            throw new IllegalArgumentException("Chassi duplicado!");
        }

        // A placa so e conferida quando existe.
        // Se dois carros sao 0 km e nao possuem placa nao sao iguais
        if (!NormalizadorTexto.estaVazio(veiculo.getPlaca())
                && existePlaca(veiculo.getPlaca())) {
            throw new IllegalArgumentException("Placa duplicada!");
        }

        veiculos.add(veiculo);
    }

    /**
     * Quantidade de veiculos cadastrados. Serve para conferir os testes.
     */
    public int total() {
        return veiculos.size();
    }

    /**
     * Retorna os veiculos cadastrados sem expor a lista interna do estoque.
     */
    public List<Veiculo> listar() {
        return Collections.unmodifiableList(new ArrayList<>(veiculos));
    }

    public Veiculo buscarPorChassi(String chassi) {
        if (chassi == null || chassi.isBlank()) {
            throw new IllegalArgumentException("Informe o chassi.");
        }

        for (Veiculo veiculo : veiculos) {
            if (NormalizadorTexto.saoIguais(veiculo.getChassi(), chassi)) {
                return veiculo;
            }
        }
        return null;
    }

    /**
     * Filtra o estoque pelos criterios informados. Criterios nulos e texto
     * vazio significam "todos"; os criterios preenchidos sao combinados.
      */
     public List<Veiculo> filtrar(String texto, CategoriaVeiculo categoria,
            Combustivel combustivel, StatusVeiculo status) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();

        List<Veiculo> resultado = new ArrayList<>();
        for (Veiculo veiculo : veiculos) {
            boolean correspondeTexto = busca.isEmpty()
                    || contem(veiculo.getChassi(), busca)
                    || contem(veiculo.getPlaca(), busca)
                    || contem(veiculo.getMarca(), busca)
                    || contem(veiculo.getModelo(), busca);
            boolean correspondeCategoria = categoria == null || veiculo.getCategoria() == categoria;
            boolean correspondeCombustivel = combustivel == null || veiculo.getCombustivel() == combustivel;
            boolean correspondeStatus = status == null || veiculo.getStatus() == status;

            if (correspondeTexto && correspondeCategoria && correspondeCombustivel && correspondeStatus) {
                resultado.add(veiculo);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public List<Veiculo> filtrar(String texto) {
        return filtrar(texto, null, null, null);
    }

    private boolean contem(String valor, String busca) {
        return valor != null && valor.toLowerCase().contains(busca);
    }

    
    // Conferencia de duplicidade
    /**
     * A comparacao passa pelo NormalizadorTexto, entao "9bw..." e "9BW..."
     * sao reconhecidos como o mesmo chassi, e " abc 1d23 " como a mesma placa.
     */
    private boolean existeChassi(String chassi) {
        for (Veiculo veiculo : veiculos) {
            if (NormalizadorTexto.saoIguais(veiculo.getChassi(), chassi)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Veiculos sem placa nunca casam aqui, porque o saoIguais() recusa nulo.
     * E a segunda protecao para o caso dos zero km.
     */
    private boolean existePlaca(String placa) {
        for (Veiculo veiculo : veiculos) {
            if (NormalizadorTexto.saoIguais(veiculo.getPlaca(), placa)) {
                return true;
            }
        }
        return false;
    }
}
