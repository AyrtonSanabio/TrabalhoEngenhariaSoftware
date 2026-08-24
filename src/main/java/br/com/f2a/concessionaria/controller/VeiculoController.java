package br.com.f2a.concessionaria.controller;

import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.Veiculo; // Importa a classe veículo
import br.com.f2a.concessionaria.util.NormalizadorTexto; // Importa a classe para padronizar textos antes da comparação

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
