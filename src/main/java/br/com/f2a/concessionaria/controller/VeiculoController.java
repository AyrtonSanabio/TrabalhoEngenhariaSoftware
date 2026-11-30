package br.com.f2a.concessionaria.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VeiculoRepository;
import br.com.f2a.concessionaria.util.ConversorMonetario;
import br.com.f2a.concessionaria.util.NormalizadorTexto;

/**
 * Controller do veiculo: aplica as regras de cadastro e consulta.
 *
 */
public class VeiculoController {

    private final VeiculoRepository repository;

    public VeiculoController(VeiculoRepository repository) {
        this.repository = repository;
    }

    /**
     * Construtor de conveniencia: cria o proprio repositorio.
     */
    public VeiculoController() {
        this(new VeiculoRepository());
    }

    /**
     * Cadastra o veiculo depois de conferir que chassi e placa nao se repetem.
     *
     * As REGRAS continuam aqui; o armazenamento foi para o repositorio.
     *
     * @return se o veiculo tambem foi gravado no arquivo, alem da memoria
     */
    public ResultadoGravacao cadastrarFormulario(String chassi, String marca, String modelo,
            CategoriaVeiculo categoria, Combustivel combustivel, String cor,
            String anoFabricacao, String anoModelo, String valorCompra,
            String valorVenda, String placa, String quilometragem) {
        Veiculo veiculo = new Veiculo(chassi, marca, modelo, categoria, combustivel, cor,
                lerInteiro(anoFabricacao, "Ano de fabricacao"),
                lerInteiro(anoModelo, "Ano do modelo"),
                lerValor(valorCompra, "Valor de compra"),
                lerValor(valorVenda, "Valor de venda"));
        if (!NormalizadorTexto.estaVazio(placa)) {
            veiculo.setPlaca(placa.trim());
        }
        if (!NormalizadorTexto.estaVazio(quilometragem)) {
            veiculo.setQuilometragem(lerInteiro(quilometragem, "Quilometragem"));
        }
        return cadastrar(veiculo);
    }

    private int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(campo + ": digite apenas numeros.");
        }
    }

    private BigDecimal lerValor(String texto, String campo) {
        try {
            return ConversorMonetario.converter(texto == null ? "" : texto.trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(
                    campo + ": valor invalido. Exemplos: 45000 ou 45.000,00");
        }
    }

    public ResultadoGravacao cadastrar(Veiculo veiculo) {
        if (veiculo == null) {
            throw new IllegalArgumentException("Veiculo nao informado.");
        }

        if (repository.existePorChassi(veiculo.getChassi())) {
            throw new IllegalArgumentException("Chassi duplicado!");
        }

        // A placa so e conferida quando existe.
        // Se dois carros sao 0 km e nao possuem placa nao sao iguais.
        if (!NormalizadorTexto.estaVazio(veiculo.getPlaca())
                && repository.existePorPlaca(veiculo.getPlaca())) {
            throw new IllegalArgumentException("Placa duplicada!");
        }

        return repository.salvar(veiculo);
    }

    /**
     * Quantidade de veiculos cadastrados. Serve para conferir os testes.
     */
    public int total() {
        return repository.total();
    }

    /**
     * Quantidade de veiculos com status Disponivel, ou seja, que podem ser vendidos.
     */
    public int totalDisponiveis() {
        int quantidade = 0;
        for (Veiculo veiculo : repository.listarTodos()) {
            if (veiculo.estaDisponivel()) {
                quantidade++;
            }
        }
        return quantidade;
    }

    /**
     * Retorna os veiculos cadastrados sem expor a colecao interna do estoque.
     */
    public List<Veiculo> listar() {
        return Collections.unmodifiableList(repository.listarTodos());
    }

    public Veiculo buscarPorChassi(String chassi) {
        if (chassi == null || chassi.isBlank()) {
            throw new IllegalArgumentException("Informe o chassi.");
        }

        return repository.buscarPorChassi(chassi);
    }

    /**
     * Filtra o estoque pelos criterios informados. Criterios nulos e texto
     * vazio significam "todos"; os criterios preenchidos sao combinados.
     *
     * Continua no controller porque filtrar e regra de consulta, nao
     * armazenamento. O repositorio so entrega os dados.
     */
    public List<Veiculo> filtrar(String texto, CategoriaVeiculo categoria,
            Combustivel combustivel, StatusVeiculo status) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();

        List<Veiculo> resultado = new ArrayList<>();
        for (Veiculo veiculo : repository.listarTodos()) {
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

    public ResultadoGravacao atualizarFormulario(String chassi, String marca, String modelo,
            CategoriaVeiculo categoria, Combustivel combustivel, String cor,
            String anoFabricacao, String anoModelo, String valorCompra,
            String valorVenda, String placa, String quilometragem, String observacao) {
        Veiculo atual = buscarPorChassi(chassi);
        if (atual == null) {
            throw new IllegalArgumentException("Veículo não encontrado.");
        }

        Veiculo alterado = new Veiculo(atual.getChassi(), marca, modelo, categoria, combustivel, cor,
                lerInteiro(anoFabricacao, "Ano de fabricação"),
                lerInteiro(anoModelo, "Ano do modelo"),
                lerValor(valorCompra, "Valor de compra"),
                lerValor(valorVenda, "Preço anunciado"));
        if (!NormalizadorTexto.estaVazio(placa)) {
            alterado.setPlaca(placa.trim());
        }
        alterado.setQuilometragem(lerInteiro(quilometragem, "Quilometragem"));
        alterado.corrigirDataEntrada(atual.getDataEntradaEstoque());
        alterado.setObservacao(observacao);
        if (atual.getStatus() == StatusVeiculo.RESERVADO) alterado.reservar();
        if (atual.getStatus() == StatusVeiculo.EM_MANUTENCAO) alterado.enviarParaManutencao();
        if (atual.getStatus() == StatusVeiculo.VENDIDO) alterado.marcarComoVendido();
        return repository.atualizar(alterado);
    }

    public ResultadoGravacao excluirVeiculo(String chassi) {
        if (NormalizadorTexto.estaVazio(chassi)) {
            throw new IllegalArgumentException("Informe o chassi.");
        }
        return repository.excluir(chassi.trim());
    }
}
