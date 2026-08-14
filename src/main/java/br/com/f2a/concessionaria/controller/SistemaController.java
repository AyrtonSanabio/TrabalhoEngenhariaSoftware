package br.com.f2a.concessionaria.controller;

import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.service.VeiculoService;
import br.com.f2a.concessionaria.view.ConsoleView;

import java.math.BigDecimal;

public class SistemaController {

    private final ConsoleView view;
    private final VeiculoService veiculoService;

    public SistemaController(ConsoleView view, VeiculoService veiculoService) {
        this.view = view;
        this.veiculoService = veiculoService;
    }

    /**
     * Mantém o programa em execução enquanto o usuário quiser cadastrar veículos.
     * Erros de validação são mostrados sem encerrar a aplicação.
     */
    public void iniciar() {
        view.exibirCabecalho();

        boolean cadastrarOutro;
        do {
            try {
                cadastrarVeiculo();
            } catch (IllegalArgumentException erro) {
                view.exibirMensagem("Erro no cadastro: " + erro.getMessage());
            }

            cadastrarOutro = view.confirmarNovoCadastro();
        } while (cadastrarOutro);

        view.exibirMensagem("Sistema encerrado.");
    }

    /**
     * Solicita os dados na view e encaminha o cadastro para a camada de serviço.
     */
    private void cadastrarVeiculo() {
        view.exibirMensagem("\n--- Cadastro de veículo ---");

        String placa = view.lerTexto("Placa: ");
        String marca = view.lerTexto("Marca: ");
        String modelo = view.lerTexto("Modelo: ");
        int ano = view.lerInteiro("Ano: ");
        BigDecimal preco = view.lerDecimal("Preço: R$ ");

        Veiculo veiculo = veiculoService.cadastrar(placa, marca, modelo, ano, preco);
        view.exibirMensagem("Veículo de placa " + veiculo.getPlaca() + " cadastrado com sucesso.");
    }
}
