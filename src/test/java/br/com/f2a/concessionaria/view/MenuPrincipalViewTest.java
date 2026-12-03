package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.RelatorioController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.repository.jdbc.BancoDados;
import br.com.f2a.concessionaria.repository.jdbc.ConexaoBanco;
import br.com.f2a.concessionaria.repository.jdbc.RelatorioRepository;

/**
 * Cobre MenuPrincipalView.montarNavegacao, um dos trechos sem teste
 * apontados no estudo dirigido (E27-28): se a navegacao falhar, o usuario
 * nao chega as telas.
 */
class MenuPrincipalViewTest {

    private static final List<String> LINKS = List.of(
            "Visão geral", "Estoque de veículos", "Cadastrar veículo", "Clientes",
            "Cadastrar cliente", "Registrar venda", "Histórico de vendas", "Relatórios SQL",
            "Vendedores", "Cadastrar vendedor", "Comissões");

    @TempDir
    Path temporario;

    @Test
    void cadaLinkDaNavegacaoMostraASuaTela() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        RelatorioController relatorios = relatorios();

        SwingUtilities.invokeAndWait(() -> {
            MenuPrincipalView menu = novoMenu(new VeiculoController(), relatorios);
            try {
                for (String link : LINKS) {
                    assertTrue(temBotao(menu, link), "Link ausente: " + link);
                }

                clicar(menu, "Estoque de veículos");
                assertTrue(telaVisivel(menu, ListaVeiculosView.class));
                assertEquals(TemaVisual.fonteNegrito(13), botao(menu, "Estoque de veículos").getFont());
                assertEquals(TemaVisual.fonteNormal(13), botao(menu, "Visão geral").getFont());

                clicar(menu, "Cadastrar veículo");
                assertTrue(telaVisivel(menu, VeiculoView.class));
                clicar(menu, "Clientes");
                assertTrue(telaVisivel(menu, ListaClientesView.class));
                clicar(menu, "Cadastrar cliente");
                assertTrue(telaVisivel(menu, CadastroClienteView.class));
                clicar(menu, "Registrar venda");
                assertTrue(telaVisivel(menu, VendaView.class));
                clicar(menu, "Histórico de vendas");
                assertTrue(telaVisivel(menu, HistoricoVendasView.class));
                clicar(menu, "Relatórios SQL");
                assertTrue(telaVisivel(menu, RelatoriosView.class));
                clicar(menu, "Vendedores");
                assertTrue(telaVisivel(menu, ListaVendedoresView.class));
                clicar(menu, "Cadastrar vendedor");
                assertTrue(telaVisivel(menu, CadastroVendedorView.class));
                clicar(menu, "Comissões");
                assertTrue(telaVisivel(menu, ComissaoVendedorView.class));

                clicar(menu, "Visão geral");
                assertTrue(telaVisivel(menu, null));
                assertEquals(TemaVisual.fonteNegrito(13), botao(menu, "Visão geral").getFont());
            } finally {
                menu.dispose();
            }
        });
    }

    @Test
    void atalhosDaVisaoGeralLevamAsTelasCertas() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        RelatorioController relatorios = relatorios();

        SwingUtilities.invokeAndWait(() -> {
            MenuPrincipalView menu = novoMenu(new VeiculoController(), relatorios);
            try {
                clicar(menu, "Registrar uma venda  →");
                assertTrue(telaVisivel(menu, VendaView.class));
                clicar(menu, "Explorar estoque  →");
                assertTrue(telaVisivel(menu, ListaVeiculosView.class));
                clicar(menu, "Ver clientes  →");
                assertTrue(telaVisivel(menu, ListaClientesView.class));
                clicar(menu, "Ver histórico  →");
                assertTrue(telaVisivel(menu, HistoricoVendasView.class));
            } finally {
                menu.dispose();
            }
        });
    }

    @Test
    void voltarParaVisaoGeralAtualizaOsIndicadores() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        RelatorioController relatorios = relatorios();

        SwingUtilities.invokeAndWait(() -> {
            VeiculoController veiculos = new VeiculoController();
            MenuPrincipalView menu = novoMenu(veiculos, relatorios);
            try {
                assertEquals("0", indicadorVeiculos(menu).getText());

                veiculos.cadastrar(new Veiculo("CHA001", "Toyota", "Corolla",
                        CategoriaVeiculo.SEDA, Combustivel.FLEX, "Prata", 2020, 2021,
                        new BigDecimal("90000.00"), new BigDecimal("120000.00")));
                clicar(menu, "Estoque de veículos");
                clicar(menu, "Visão geral");

                assertEquals("1", indicadorVeiculos(menu).getText());
            } finally {
                menu.dispose();
            }
        });
    }

    private RelatorioController relatorios() {
        ConexaoBanco banco = new ConexaoBanco(temporario.resolve("menu.db"));
        BancoDados.criarEstrutura(banco);
        return new RelatorioController(new RelatorioRepository(banco));
    }

    private static MenuPrincipalView novoMenu(VeiculoController veiculos,
            RelatorioController relatorios) {
        ClienteController clientes = new ClienteController(new ClienteRepository());
        VendedorController vendedores = new VendedorController(new VendedorRepository());
        VendaController vendas = new VendaController(veiculos, clientes, vendedores,
                new VendaRepositorio());
        return new MenuPrincipalView(veiculos, clientes, vendedores, vendas, relatorios);
    }

    /** O indicador e o numero logo abaixo do titulo "VEICULOS DISPONIVEIS". */
    private static JLabel indicadorVeiculos(Container raiz) {
        Container cartao = componentes(raiz).stream()
                .filter(JLabel.class::isInstance)
                .filter(c -> "VEÍCULOS DISPONÍVEIS".equals(((JLabel) c).getText()))
                .map(Component::getParent).findFirst().orElseThrow();
        return (JLabel) cartao.getComponent(1);
    }

    /**
     * Confere qual cartao do CardLayout esta visivel. Com tipo null, espera
     * que nenhuma das telas de trabalho esteja visivel (visao geral).
     */
    private static boolean telaVisivel(Container raiz, Class<?> tipo) {
        List<Class<?>> telas = List.of(ListaVeiculosView.class, VeiculoView.class,
                ListaClientesView.class, CadastroClienteView.class, VendaView.class,
                HistoricoVendasView.class, RelatoriosView.class, ListaVendedoresView.class,
                CadastroVendedorView.class, ComissaoVendedorView.class);
        for (Component componente : componentes(raiz)) {
            if (telas.contains(componente.getClass())) {
                boolean deveriaAparecer = componente.getClass() == tipo;
                if (componente.isVisible() != deveriaAparecer) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void clicar(Container raiz, String texto) {
        botao(raiz, texto).doClick();
    }

    private static boolean temBotao(Container raiz, String texto) {
        return componentes(raiz).stream().filter(JButton.class::isInstance)
                .anyMatch(b -> texto.equals(((JButton) b).getText()));
    }

    private static JButton botao(Container raiz, String texto) {
        return componentes(raiz).stream().filter(JButton.class::isInstance)
                .map(JButton.class::cast).filter(b -> texto.equals(b.getText()))
                .findFirst().orElseThrow(() -> new AssertionError("Botao " + texto));
    }

    private static List<Component> componentes(Container raiz) {
        List<Component> resultado = new ArrayList<>();
        for (Component componente : raiz.getComponents()) {
            resultado.add(componente);
            if (componente instanceof Container filho) {
                resultado.addAll(componentes(filho));
            }
        }
        return resultado;
    }
}
