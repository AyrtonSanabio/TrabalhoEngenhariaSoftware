package br.com.f2a.concessionaria;

import br.com.f2a.concessionaria.controller.SistemaController;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.repository.VeiculoRepository;
import br.com.f2a.concessionaria.service.ClienteService;
import br.com.f2a.concessionaria.service.VendedorService;
import br.com.f2a.concessionaria.service.VeiculoService;
import br.com.f2a.concessionaria.view.ConsoleView;

public class Main {

    /**
     * Monta as dependências do sistema e inicia a interação pelo terminal.
     */
    public static void main(String[] args) {
        VeiculoRepository veiculoRepository = new VeiculoRepository();
        VeiculoService veiculoService = new VeiculoService(veiculoRepository);
        ClienteRepository clienteRepository = new ClienteRepository();
        ClienteService clienteService = new ClienteService(clienteRepository);
        VendedorRepository vendedorRepository = new VendedorRepository();
        VendedorService vendedorService = new VendedorService(vendedorRepository);
        ConsoleView view = new ConsoleView();
        SistemaController controller = new SistemaController(
                view,
                veiculoService,
                clienteService,
                vendedorService);

        controller.iniciar();
    }
}
