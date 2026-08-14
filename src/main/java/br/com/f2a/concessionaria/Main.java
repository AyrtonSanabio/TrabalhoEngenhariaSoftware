package br.com.f2a.concessionaria;

import br.com.f2a.concessionaria.controller.SistemaController;
import br.com.f2a.concessionaria.controller.SwingController;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepository;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.repository.VeiculoRepository;
import br.com.f2a.concessionaria.service.ClienteService;
import br.com.f2a.concessionaria.service.VendaService;
import br.com.f2a.concessionaria.service.VendedorService;
import br.com.f2a.concessionaria.service.VeiculoService;
import br.com.f2a.concessionaria.view.ConsoleView;
import br.com.f2a.concessionaria.view.swing.SwingView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    /**
     * Monta as dependências e inicia a interface gráfica por padrão.
     * O argumento --console mantém disponível a interface de terminal.
     */
    public static void main(String[] args) {
        VeiculoRepository veiculoRepository = new VeiculoRepository();
        VeiculoService veiculoService = new VeiculoService(veiculoRepository);
        ClienteRepository clienteRepository = new ClienteRepository();
        ClienteService clienteService = new ClienteService(clienteRepository);
        VendedorRepository vendedorRepository = new VendedorRepository();
        VendedorService vendedorService = new VendedorService(vendedorRepository);
        VendaRepository vendaRepository = new VendaRepository();
        VendaService vendaService = new VendaService(
                vendaRepository,
                veiculoService,
                clienteService,
                vendedorService);
        if (args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            iniciarConsole(veiculoService, clienteService, vendedorService, vendaService);
            return;
        }

        SwingUtilities.invokeLater(() -> iniciarSwing(
                veiculoService,
                clienteService,
                vendedorService,
                vendaService));
    }

    private static void iniciarConsole(
            VeiculoService veiculoService,
            ClienteService clienteService,
            VendedorService vendedorService,
            VendaService vendaService) {
        ConsoleView view = new ConsoleView();
        SistemaController controller = new SistemaController(
                view,
                veiculoService,
                clienteService,
                vendedorService,
                vendaService);
        controller.iniciar();
    }

    private static void iniciarSwing(
            VeiculoService veiculoService,
            ClienteService clienteService,
            VendedorService vendedorService,
            VendaService vendaService) {
        aplicarAparenciaNimbus();

        SwingView view = new SwingView();
        SwingController controller = new SwingController(
                view,
                veiculoService,
                clienteService,
                vendedorService,
                vendaService);
        controller.iniciar();
    }

    private static void aplicarAparenciaNimbus() {
        try {
            for (UIManager.LookAndFeelInfo aparencia : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(aparencia.getName())) {
                    UIManager.setLookAndFeel(aparencia.getClassName());
                    return;
                }
            }
        } catch (Exception erro) {
            System.err.println("Não foi possível aplicar o tema Nimbus: " + erro.getMessage());
        }
    }
}
