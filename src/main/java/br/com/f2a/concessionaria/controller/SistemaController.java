package br.com.f2a.concessionaria.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SistemaController {



    /**
     * Direciona cada opção do menu para a funcionalidade correspondente.
     */
    private void executarOpcaoPrincipal(int opcao) {
        switch (opcao) {
            case 1:
                // cadastrarVeiculo();
                break;
            case 2:
                // listarVeiculosDisponiveis();
                break;
            case 3:
                // abrirMenuBusca();
                break;
            case 4:
                // cadastrarCliente();
                break;
            case 5:
                // listarClientes();
                break;
            case 6:
                // buscarClientePorCpf();
                break;
            case 7:
                // cadastrarVendedor();
                break;
            case 8:
                // listarVendedores();
                break;
            case 9:
                // buscarVendedorPorCodigo();
                break;
            case 10:
                // registrarVenda();
                break;
            case 11:
                // listarVendas();
                break;
            case 0:
                break;
            default:
                //view.exibirMensagem("Opção inválida.");
        }
    }

     

}
