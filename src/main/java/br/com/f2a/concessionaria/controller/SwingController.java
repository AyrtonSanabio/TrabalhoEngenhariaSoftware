package br.com.f2a.concessionaria.controller;

import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.service.ClienteService;
import br.com.f2a.concessionaria.service.VendaService;
import br.com.f2a.concessionaria.service.VendedorService;
import br.com.f2a.concessionaria.service.VeiculoService;
import br.com.f2a.concessionaria.util.ConversorMonetario;
import br.com.f2a.concessionaria.view.swing.SwingView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

public class SwingController {

    private final SwingView view;
    private final VeiculoService veiculoService;
    private final ClienteService clienteService;
    private final VendedorService vendedorService;
    private final VendaService vendaService;
    private final DateTimeFormatter formatoData = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public SwingController(
            SwingView view,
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

    public void iniciar() {
        vincularAcoes();
        atualizarTudo();
        view.abrir();
    }

    private void vincularAcoes() {
        view.aoCadastrarVeiculo(evento -> executarComTratamento(this::cadastrarVeiculo));
        view.aoBuscarVeiculo(evento -> executarComTratamento(this::buscarVeiculo));
        view.aoCadastrarCliente(evento -> executarComTratamento(this::cadastrarCliente));
        view.aoBuscarCliente(evento -> executarComTratamento(this::buscarCliente));
        view.aoCadastrarVendedor(evento -> executarComTratamento(this::cadastrarVendedor));
        view.aoBuscarVendedor(evento -> executarComTratamento(this::buscarVendedor));
        view.aoRegistrarVenda(evento -> executarComTratamento(this::registrarVenda));
    }

    private void cadastrarVeiculo() {
        veiculoService.cadastrar(
                view.getPlaca(),
                view.getMarca(),
                view.getModelo(),
                lerInteiro(view.getAno(), "O ano deve ser um número inteiro."),
                lerDecimal(view.getPreco(), "Informe um preço válido."));

        view.limparFormularioVeiculo();
        atualizarTudo();
        view.exibirSucesso("Veículo cadastrado com sucesso.");
    }

    private void buscarVeiculo() {
        String termo = view.getBuscaVeiculo().trim();
        if (termo.isEmpty()) {
            view.exibirVeiculos(veiculoService.listarDisponiveis());
            return;
        }

        String tipo = view.getTipoBuscaVeiculo();
        if ("Placa".equals(tipo)) {
            view.exibirVeiculos(veiculoService.buscarPorPlaca(termo));
        } else if ("Marca".equals(tipo)) {
            view.exibirVeiculos(veiculoService.buscarPorMarca(termo));
        } else {
            view.exibirVeiculos(veiculoService.buscarPorModelo(termo));
        }
    }

    private void cadastrarCliente() {
        clienteService.cadastrar(
                view.getNomeCliente(),
                view.getCpfCliente(),
                view.getTelefoneCliente());

        view.limparFormularioCliente();
        atualizarTudo();
        view.exibirSucesso("Cliente cadastrado com sucesso.");
    }

    private void buscarCliente() {
        String cpf = view.getBuscaCliente().trim();
        if (cpf.isEmpty()) {
            view.exibirClientes(clienteService.listarTodos());
            return;
        }

        view.exibirClientes(clienteService.buscarPorCpf(cpf));
    }

    private void cadastrarVendedor() {
        vendedorService.cadastrar(view.getCodigoVendedor(), view.getNomeVendedor());

        view.limparFormularioVendedor();
        atualizarTudo();
        view.exibirSucesso("Vendedor cadastrado com sucesso.");
    }

    private void buscarVendedor() {
        String codigo = view.getBuscaVendedor().trim();
        if (codigo.isEmpty()) {
            view.exibirVendedores(vendedorService.listarTodos());
            return;
        }

        view.exibirVendedores(vendedorService.buscarPorCodigo(codigo));
    }

    private void registrarVenda() {
        vendaService.registrar(
                view.getCpfVenda(),
                view.getPlacaVenda(),
                view.getVendedorVenda(),
                lerDecimal(view.getValorVenda(), "Informe um valor de venda válido."),
                lerData(view.getDataVenda()));

        view.limparFormularioVenda();
        atualizarTudo();
        view.exibirSucesso("Venda registrada com sucesso.");
    }

    private void atualizarTudo() {
        view.exibirVeiculos(veiculoService.listarDisponiveis());
        view.exibirClientes(clienteService.listarTodos());
        view.exibirVendedores(vendedorService.listarTodos());

        List<Venda> vendas = vendaService.listarTodas();
        view.exibirVendas(vendas);

        BigDecimal totalVendido = BigDecimal.ZERO;
        for (Venda venda : vendas) {
            totalVendido = totalVendido.add(venda.getValor());
        }

        view.atualizarResumo(
                veiculoService.listarDisponiveis().size(),
                clienteService.listarTodos().size(),
                vendedorService.listarTodos().size(),
                vendas.size(),
                totalVendido);
    }

    private int lerInteiro(String valor, String mensagemErro) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(mensagemErro);
        }
    }

    private BigDecimal lerDecimal(String valor, String mensagemErro) {
        try {
            return ConversorMonetario.converter(valor);
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(mensagemErro);
        }
    }

    private LocalDate lerData(String valor) {
        try {
            return LocalDate.parse(valor.trim(), formatoData);
        } catch (DateTimeParseException erro) {
            throw new IllegalArgumentException("Informe a data no formato dd/MM/aaaa.");
        }
    }

    private void executarComTratamento(Acao acao) {
        try {
            acao.executar();
        } catch (IllegalArgumentException erro) {
            view.exibirErro(erro.getMessage());
        }
    }

    private interface Acao {
        void executar();
    }
}
