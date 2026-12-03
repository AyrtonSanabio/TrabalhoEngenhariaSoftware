package br.com.f2a.concessionaria;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.RelatorioController;
import br.com.f2a.concessionaria.repository.jdbc.BancoDados;
import br.com.f2a.concessionaria.repository.jdbc.ConexaoBanco;
import br.com.f2a.concessionaria.repository.jdbc.JdbcClienteRepository;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVeiculoRepository;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVendaRepositorio;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVendedorRepository;
import br.com.f2a.concessionaria.repository.jdbc.RelatorioRepository;
import br.com.f2a.concessionaria.view.MenuPrincipalView;
import br.com.f2a.concessionaria.view.JanelaVendedorView;
import br.com.f2a.concessionaria.view.PainelVendedorView;

public class Main {

    public static void main(String[] args) {
        aplicarAparenciaDoSistema();

        ConexaoBanco banco = ConexaoBanco.padrao();
        BancoDados.criarEstrutura(banco);

        JdbcVeiculoRepository veiculoRepository = new JdbcVeiculoRepository(banco);
        VeiculoController veiculoController = new VeiculoController(veiculoRepository);
        JdbcClienteRepository clienteRepository = new JdbcClienteRepository(banco);
        ClienteController clienteController = new ClienteController(clienteRepository);
        JdbcVendedorRepository vendedorRepository = new JdbcVendedorRepository(banco);
        VendedorController vendedorController = new VendedorController(vendedorRepository);
        JdbcVendaRepositorio vendaRepositorio = new JdbcVendaRepositorio(banco);
        VendaController vendaController = new VendaController(veiculoController, clienteController,
            vendedorController, vendaRepositorio);
        RelatorioController relatorioController = new RelatorioController(new RelatorioRepository(banco));

        // invokeLater joga a criacao da janela para a thread grafica do Swing.
        // Essa e a forma recomendada em Java: todo componente visual deve ser
        // criado e alterado nessa thread, nunca direto na main.
        boolean modoVendedor = java.util.Arrays.asList(args).contains("--vendedor");
        SwingUtilities.invokeLater(() -> {
            if (modoVendedor) {
                new JanelaVendedorView(new PainelVendedorView(veiculoController,
                        clienteController, vendaController)).setVisible(true);
            } else {
                new MenuPrincipalView(veiculoController, clienteController, vendedorController,
                        vendaController, relatorioController).setVisible(true);
            }
        });
    }

    /**
     * Faz o Swing usar a aparencia nativa do sistema operacional.
     * Sem isto, a janela fica com o tema antigo do proprio Java, que parece
     * software dos anos 90. Com isto, no Windows os botoes e campos ficam com
     * o visual do Windows.
     */
    private static void aplicarAparenciaDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Nao foi possivel aplicar o tema do sistema: " + e.getMessage());
        }
    }
}
