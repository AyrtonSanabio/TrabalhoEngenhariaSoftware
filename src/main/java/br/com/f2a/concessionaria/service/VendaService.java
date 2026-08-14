package br.com.f2a.concessionaria.service;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.VendaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class VendaService {

    private final VendaRepository repository;
    private final VeiculoService veiculoService;
    private final ClienteService clienteService;
    private final VendedorService vendedorService;

    public VendaService(
            VendaRepository repository,
            VeiculoService veiculoService,
            ClienteService clienteService,
            VendedorService vendedorService) {
        this.repository = repository;
        this.veiculoService = veiculoService;
        this.clienteService = clienteService;
        this.vendedorService = vendedorService;
    }

    /**
     * Relaciona as entidades cadastradas e conclui a venda do veículo.
     */
    public Venda registrar(
            String cpfCliente,
            String placaVeiculo,
            String codigoVendedor,
            BigDecimal valor,
            LocalDate data) {
        Cliente cliente = clienteService.obterPorCpf(cpfCliente);
        Veiculo veiculo = veiculoService.obterPorPlaca(placaVeiculo);
        Vendedor vendedor = vendedorService.obterPorCodigo(codigoVendedor);

        if (!veiculo.isDisponivel()) {
            throw new IllegalArgumentException(
                    "O veículo de placa " + veiculo.getPlaca() + " não está disponível.");
        }

        Venda venda = new Venda(cliente, veiculo, vendedor, valor, data);
        veiculo.marcarComoVendido();
        repository.salvar(venda);
        return venda;
    }

    public List<Venda> listarTodas() {
        return repository.listarTodas();
    }
}
