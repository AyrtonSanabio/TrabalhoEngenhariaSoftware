package br.com.f2a.concessionaria.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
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

    public Venda registrarVenda(String chassi, String cpfCliente, String codigoVendedor,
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

        Venda venda = new Venda(cliente, veiculo, vendedor, valor, data);
        repositorio.salvar(venda);
        return venda;
    }

    public List<Venda> listarVendas() {
        return repositorio.listarTodos();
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
}