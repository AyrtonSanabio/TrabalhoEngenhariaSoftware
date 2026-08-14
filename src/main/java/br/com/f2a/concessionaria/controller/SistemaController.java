package br.com.f2a.concessionaria.controller;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.service.ClienteService;
import br.com.f2a.concessionaria.service.VendaService;
import br.com.f2a.concessionaria.service.VendedorService;
import br.com.f2a.concessionaria.service.VeiculoService;
import br.com.f2a.concessionaria.view.ConsoleView;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SistemaController {

    private final ConsoleView view;
    private final VeiculoService veiculoService;
    private final ClienteService clienteService;
    private final VendedorService vendedorService;
    private final VendaService vendaService;

    public SistemaController(
            ConsoleView view,
            VeiculoService veiculoService,
            ClienteService clienteService,
            VendedorService vendedorService,
            VendaService vendaService) {
        this.view = view;
        this.veiculoService = veiculoService;
        this.clienteService = clienteService;
        this.vendedorService = vendedorService;
        this.vendaService = vendaService;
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
            case 4:
                cadastrarCliente();
                break;
            case 5:
                listarClientes();
                break;
            case 6:
                buscarClientePorCpf();
                break;
            case 7:
                cadastrarVendedor();
                break;
            case 8:
                listarVendedores();
                break;
            case 9:
                buscarVendedorPorCodigo();
                break;
            case 10:
                registrarVenda();
                break;
            case 11:
                listarVendas();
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
        view.exibirTitulo("Cadastro de veículo");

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
        view.exibirTitulo("Veículos disponíveis");
        view.exibirVeiculos(veiculoService.listarDisponiveis());
    }

    /**
     * Solicita os dados e encaminha o cadastro para a camada de serviço.
     */
    private void cadastrarCliente() {
        view.exibirTitulo("Cadastro de cliente");

        String nome = view.lerTexto("Nome: ");
        String cpf = view.lerTexto("CPF: ");
        String telefone = view.lerTexto("Telefone: ");

        Cliente cliente = clienteService.cadastrar(nome, cpf, telefone);
        view.exibirMensagem("Cliente " + cliente.getNome() + " cadastrado com sucesso.");
    }

    private void listarClientes() {
        view.exibirTitulo("Clientes cadastrados");
        view.exibirClientes(clienteService.listarTodos());
    }

    private void buscarClientePorCpf() {
        view.exibirTitulo("Buscar cliente por CPF");
        String cpf = view.lerTexto("CPF: ");
        view.exibirClientes(clienteService.buscarPorCpf(cpf));
    }

    private void cadastrarVendedor() {
        view.exibirTitulo("Cadastro de vendedor");

        String codigo = view.lerTexto("Código: ");
        String nome = view.lerTexto("Nome: ");

        Vendedor vendedor = vendedorService.cadastrar(codigo, nome);
        view.exibirMensagem("Vendedor " + vendedor.getNome() + " cadastrado com sucesso.");
    }

    private void listarVendedores() {
        view.exibirTitulo("Vendedores cadastrados");
        view.exibirVendedores(vendedorService.listarTodos());
    }

    private void buscarVendedorPorCodigo() {
        view.exibirTitulo("Buscar vendedor por código");
        String codigo = view.lerTexto("Código: ");
        view.exibirVendedores(vendedorService.buscarPorCodigo(codigo));
    }

    private void registrarVenda() {
        view.exibirTitulo("Registro de venda");

        String cpfCliente = view.lerTexto("CPF do cliente: ");
        String placaVeiculo = view.lerTexto("Placa do veículo: ");
        String codigoVendedor = view.lerTexto("Código do vendedor: ");
        BigDecimal valor = view.lerDecimal("Valor da venda: R$ ");
        LocalDate data = view.lerData("Data da venda (dd/MM/aaaa): ");

        Venda venda = vendaService.registrar(
                cpfCliente,
                placaVeiculo,
                codigoVendedor,
                valor,
                data);
        view.exibirVendaRegistrada(venda);
    }

    private void listarVendas() {
        view.exibirTitulo("Histórico de vendas");
        view.exibirVendas(vendaService.listarTodas());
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
