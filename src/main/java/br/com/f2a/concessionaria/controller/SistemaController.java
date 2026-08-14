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
     * Mantém o menu principal em execução até que o usuário escolha sair.
     * Erros de validação são tratados sem encerrar a aplicação.
     */
    public void iniciar() {
        view.exibirCabecalho();

        int opcao;
        do {
            view.exibirMenuPrincipal();
            opcao = view.lerInteiro("Escolha uma opção: ");

            try {
                executarOpcaoPrincipal(opcao);
            } catch (IllegalArgumentException erro) {
                view.exibirMensagem("Erro: " + erro.getMessage());
            }
        } while (opcao != 0);

        view.exibirMensagem("Sistema encerrado.");
    }

    /**
     * Direciona cada opção do menu para a funcionalidade correspondente.
     */
    private void executarOpcaoPrincipal(int opcao) {
        switch (opcao) {
            case 1:
                cadastrarVeiculo();
                break;
            case 2:
                listarVeiculosDisponiveis();
                break;
            case 3:
                abrirMenuBusca();
                break;
            case 0:
                break;
            default:
                view.exibirMensagem("Opção inválida.");
        }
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

    /**
     * Exibe somente os veículos disponíveis para venda.
     */
    private void listarVeiculosDisponiveis() {
        view.exibirMensagem("\n--- Veículos disponíveis ---");
        view.exibirVeiculos(veiculoService.listarDisponiveis());
    }

    /**
     * Mantém o submenu aberto para permitir diferentes tipos de busca.
     */
    private void abrirMenuBusca() {
        int opcaoBusca;

        do {
            view.exibirMenuBusca();
            opcaoBusca = view.lerInteiro("Escolha uma opção de busca: ");
            executarOpcaoBusca(opcaoBusca);
        } while (opcaoBusca != 0);
    }

    /**
     * Executa a busca escolhida e envia os resultados para a view.
     */
    private void executarOpcaoBusca(int opcaoBusca) {
        switch (opcaoBusca) {
            case 1:
                String placa = view.lerTexto("Placa exata: ");
                view.exibirVeiculos(veiculoService.buscarPorPlaca(placa));
                break;
            case 2:
                String marca = view.lerTexto("Marca ou parte dela: ");
                view.exibirVeiculos(veiculoService.buscarPorMarca(marca));
                break;
            case 3:
                String modelo = view.lerTexto("Modelo ou parte dele: ");
                view.exibirVeiculos(veiculoService.buscarPorModelo(modelo));
                break;
            case 0:
                break;
            default:
                view.exibirMensagem("Opção de busca inválida.");
        }
    }
}
