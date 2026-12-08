package br.com.f2a.concessionaria.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.ResumoComissao;
import br.com.f2a.concessionaria.model.ResumoVendas;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.util.ConversorData;
import br.com.f2a.concessionaria.util.ConversorMonetario;
import br.com.f2a.concessionaria.util.NormalizadorTexto;
import br.com.f2a.concessionaria.util.ValidadorPeriodo;

public class VendaController {

    private final VeiculoController veiculoController;
    private final ClienteController clienteController;
    private final VendedorController vendedorController;
    private final VendaRepositorio repositorio;

    public VendaController(VeiculoController veiculoController, ClienteController clienteController,
                           VendedorController vendedorController, VendaRepositorio repositorio) {
        this.veiculoController = veiculoController;
        this.clienteController = clienteController;
        this.vendedorController = vendedorController;
        this.repositorio = repositorio;
    }

    public ResultadoGravacao registrarVendaFormulario(String chassi, String cpfCliente,
            String codigoVendedor, String valor, String data) {
        BigDecimal valorConvertido = ConversorMonetario.converter(valor);
        LocalDate dataConvertida = ConversorData.converter(data, "Data");
        return registrarVenda(chassi, cpfCliente, codigoVendedor, valorConvertido, dataConvertida);
    }

    /**
     * Registra a venda na memoria e devolve se ela tambem chegou ao arquivo.
     * A venda consultada depois fica disponivel em listarVendas().
     */
    public ResultadoGravacao registrarVenda(String chassi, String cpfCliente, String codigoVendedor,
                                BigDecimal valor, LocalDate data) {
        Veiculo veiculo = veiculoController.buscarPorChassi(chassi);
        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não encontrado.");
        }

        Cliente cliente = clienteController.buscarClientePorCpf(cpfCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }

        Vendedor vendedor = vendedorController.buscarVendedorPorCodigo(codigoVendedor);
        if (vendedor == null) {
            throw new IllegalArgumentException("Vendedor não encontrado.");
        }
        // Mesma regra da pesquisa: vendedor desligado nao entra em venda nova,
        // nem quando o codigo e digitado direto no campo.
        if (!vendedor.isAtivo()) {
            throw new IllegalArgumentException("Vendedor inativo não pode registrar vendas.");
        }

        Venda venda = new Venda(cliente, veiculo, vendedor, valor, data);
        return repositorio.salvar(venda);
    }

    public List<Venda> listarVendas() {
        return repositorio.listarTodos();
    }

    // -----------------------------------------------------------------
    // Opcoes para a pesquisa da tela de venda
    // -----------------------------------------------------------------

    /** So os veiculos que podem ser vendidos agora. */
    public List<Veiculo> listarVeiculosParaVenda() {
        return veiculoController.filtrar(null, null, null, StatusVeiculo.DISPONIVEL);
    }

    public List<Cliente> listarClientesParaVenda() {
        return clienteController.listarClientes();
    }

    /** Vendedor desligado continua no sistema, mas nao entra em venda nova. */
    public List<Vendedor> listarVendedoresParaVenda() {
        return vendedorController.listarAtivos();
    }

    /**
     * Lista as vendas ocorridas dentro do periodo informado.
     *
     * A validacao do intervalo fica aqui, e nao na tela, para que o resumo de
     * vendas e qualquer relatorio futuro herdem a mesma regra sem repetir
     * codigo. A tela so precisa capturar a mensagem e exibir.
     *
     * As duas pontas sao inclusivas: uma venda feita exatamente na data
     * inicial ou na final entra no resultado.
     */
    public List<Venda> listarVendasPorPeriodo(LocalDate inicio, LocalDate fim) {
        ValidadorPeriodo.validar(inicio, fim);

        List<Venda> resultado = new ArrayList<>();
        for (Venda venda : repositorio.listarTodos()) {
            LocalDate data = venda.getData();
            // !isBefore e !isAfter incluem as datas das pontas. Usar
            // isAfter/isBefore puros deixaria a venda da data inicial de fora.
            if (!data.isBefore(inicio) && !data.isAfter(fim)) {
                resultado.add(venda);
            }
        }
        return resultado;
    }

    /** Consolida quantidade e valor total das vendas dentro do período. */
    public ResumoVendas consultarResumoVendas(LocalDate inicio, LocalDate fim) {
        return new ResumoVendas(listarVendasPorPeriodo(inicio, fim));
    }

    /**
     * Consulta a comissao de um vendedor.
     *
     * Com as duas datas em branco considera todas as vendas do vendedor. Com
     * alguma data informada, o periodo passa pela mesma validacao do
     * historico de vendas. Vendedor inativo tambem pode ser consultado, para
     * fechar a comissao de quem foi desligado.
     */
    public ResumoComissao consultarComissao(String codigoVendedor, LocalDate inicio, LocalDate fim) {
        Vendedor vendedor = vendedorController.buscarVendedorPorCodigo(codigoVendedor);
        if (vendedor == null) {
            throw new IllegalArgumentException("Vendedor não encontrado.");
        }

        List<Venda> vendasConsideradas = (inicio == null && fim == null)
                ? listarVendas()
                : listarVendasPorPeriodo(inicio, fim);

        List<Venda> doVendedor = new ArrayList<>();
        for (Venda venda : vendasConsideradas) {
            if (NormalizadorTexto.saoIguais(venda.getVendedor().getCodigo(), vendedor.getCodigo())) {
                doVendedor.add(venda);
            }
        }
        return new ResumoComissao(vendedor, doVendedor);
    }

    /**
     * Consulta feita pelo proprio vendedor: so devolve a comissao depois de
     * conferir codigo e senha. Cadastro sem senha definida fica bloqueado.
     */
    public ResumoComissao consultarComissao(String codigoVendedor, char[] senha,
                                            LocalDate inicio, LocalDate fim) {
        Vendedor autenticado = vendedorController.autenticar(codigoVendedor, senha);
        return consultarComissao(autenticado.getCodigo(), inicio, fim);
    }
}
