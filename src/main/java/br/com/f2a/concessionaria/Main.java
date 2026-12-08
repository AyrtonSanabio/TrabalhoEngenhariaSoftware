package br.com.f2a.concessionaria;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.com.f2a.concessionaria.controller.AcessoController;
import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.RelatorioController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.Perfil;
import br.com.f2a.concessionaria.repository.jdbc.BancoDados;
import br.com.f2a.concessionaria.repository.jdbc.ConexaoBanco;
import br.com.f2a.concessionaria.repository.jdbc.JdbcAcessoRepository;
import br.com.f2a.concessionaria.repository.jdbc.JdbcClienteRepository;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVeiculoRepository;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVendaRepositorio;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVendedorRepository;
import br.com.f2a.concessionaria.repository.jdbc.RelatorioRepository;
import br.com.f2a.concessionaria.view.JanelaVendedorView;
import br.com.f2a.concessionaria.view.LoginView;
import br.com.f2a.concessionaria.view.MenuPrincipalView;
import br.com.f2a.concessionaria.view.PainelVendedorView;

public class Main {

    private final VeiculoController veiculoController;
    private final ClienteController clienteController;
    private final VendedorController vendedorController;
    private final VendaController vendaController;
    private final RelatorioController relatorioController;
    private final AcessoController acessoController;

    private Main(ConexaoBanco banco) {
        veiculoController = new VeiculoController(new JdbcVeiculoRepository(banco));
        clienteController = new ClienteController(new JdbcClienteRepository(banco));
        vendedorController = new VendedorController(new JdbcVendedorRepository(banco));
        vendaController = new VendaController(veiculoController, clienteController,
                vendedorController, new JdbcVendaRepositorio(banco));
        relatorioController = new RelatorioController(new RelatorioRepository(banco));
        acessoController = new AcessoController(new JdbcAcessoRepository(banco));
        // Banco novo (ou antigo, sem a tabela de acessos) recebe as senhas iniciais.
        acessoController.garantirSenhasIniciais();
    }

    public static void main(String[] args) {
        aplicarAparenciaDoSistema();

        ConexaoBanco banco = ConexaoBanco.padrao();
        BancoDados.criarEstrutura(banco);
        Main aplicacao = new Main(banco);

        // invokeLater joga a criacao da janela para a thread grafica do Swing.
        // Essa e a forma recomendada em Java: todo componente visual deve ser
        // criado e alterado nessa thread, nunca direto na main.
        SwingUtilities.invokeLater(aplicacao::abrirEntrada);
    }

    /** O sistema sempre comeca no login, e o "Sair" das duas paginas volta para ca. */
    private void abrirEntrada() {
        new LoginView(acessoController, this::abrirPagina).setVisible(true);
    }

    /** A credencial decide a pagina: administrador ve tudo, vendedor ve so o painel. */
    private void abrirPagina(Perfil perfil) {
        if (perfil == Perfil.GESTOR) {
            new MenuPrincipalView(veiculoController, clienteController, vendedorController,
                    vendaController, relatorioController, acessoController, this::abrirEntrada)
                    .setVisible(true);
        } else {
            // Comissao no painel: so com o codigo e a senha pessoal do vendedor.
            PainelVendedorView painel = new PainelVendedorView(veiculoController, clienteController,
                    vendaController, vendaController::consultarComissao);
            new JanelaVendedorView(painel, this::abrirEntrada).setVisible(true);
        }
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
