package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.controller.AcessoController;
import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.RelatorioController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.Perfil;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.AcessoRepository;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.repository.jdbc.BancoDados;
import br.com.f2a.concessionaria.repository.jdbc.ConexaoBanco;
import br.com.f2a.concessionaria.repository.jdbc.RelatorioRepository;

/** Telas de entrada: login, Sair e comissao protegida no painel. */
class LoginViewTest {

    private static final String SENHA_ADMIN = AcessoController.SENHA_INICIAL_ADMIN;
    private static final String SENHA_VENDAS = AcessoController.SENHA_INICIAL_VENDEDOR;
    private static final String SENHA_V001 = "Carro#Azul2026";

    @TempDir
    Path temporario;

    @Test
    void loginDoAdminAbreAdministracaoEDoVendedorAbrePainel() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        AcessoController acessos = acessosConfigurados();
        AtomicReference<Perfil> aberto = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            LoginView login = new LoginView(acessos, aberto::set);
            entrar(login, "admin", SENHA_ADMIN);
            assertEquals(Perfil.GESTOR, aberto.get());
            assertFalse(login.isDisplayable(), "a tela de login fecha ao entrar");

            LoginView outro = new LoginView(acessos, aberto::set);
            entrar(outro, "vendedor", SENHA_VENDAS);
            assertEquals(Perfil.VENDEDOR, aberto.get());
        });
    }

    @Test
    void senhaErradaMostraMensagemELimpaOCampo() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        AcessoController acessos = acessosConfigurados();
        AtomicReference<Perfil> aberto = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            LoginView login = new LoginView(acessos, aberto::set);
            try {
                entrar(login, "admin", SENHA_VENDAS);

                assertNull(aberto.get());
                assertEquals("Usuário ou senha inválidos.", porNome(login, "mensagemLogin", JLabel.class).getText());
                assertEquals(0, porNome(login, "senhaLogin", JPasswordField.class).getPassword().length);
            } finally {
                login.dispose();
            }
        });
    }

    @Test
    void telaDeLoginTemSoUsuarioESenha() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");

        SwingUtilities.invokeAndWait(() -> {
            LoginView login = new LoginView(acessosConfigurados(), perfil -> { });
            try {
                long campos = componentes(login).stream().filter(JTextField.class::isInstance).count();
                assertEquals(2, campos, "um campo de usuario e um de senha");
            } finally {
                login.dispose();
            }
        });
    }

    @Test
    void sairDoPainelDoVendedorVoltaAoLogin() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        Contexto contexto = new Contexto();
        AtomicBoolean voltou = new AtomicBoolean();

        SwingUtilities.invokeAndWait(() -> {
            JanelaVendedorView janela = new JanelaVendedorView(contexto.painel(), () -> voltou.set(true));
            porNome(janela, "sairVendedor", AbstractButton.class).doClick();
            assertFalse(janela.isDisplayable());
        });

        assertTrue(voltou.get());
    }

    @Test
    void menuDoAdminTemSenhasDeAcessoESair() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        Contexto contexto = new Contexto();
        AtomicBoolean voltou = new AtomicBoolean();
        ConexaoBanco banco = new ConexaoBanco(temporario.resolve("menu.db"));
        BancoDados.criarEstrutura(banco);
        RelatorioController relatorios = new RelatorioController(new RelatorioRepository(banco));

        SwingUtilities.invokeAndWait(() -> {
            MenuPrincipalView menu = new MenuPrincipalView(contexto.veiculos, contexto.clientes,
                    contexto.vendedores, contexto.vendas, relatorios,
                    acessosConfigurados(), () -> voltou.set(true));
            assertTrue(botaoComTexto(menu, "Senhas de acesso") != null);
            botaoComTexto(menu, "Sair").doClick();
            assertFalse(menu.isDisplayable());
        });

        assertTrue(voltou.get());
    }

    @Test
    void comissaoNoPainelSoApareceComCodigoESenhaDoVendedor() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        Contexto contexto = new Contexto();

        SwingUtilities.invokeAndWait(() -> {
            PainelVendedorView painel = contexto.painel();
            porNome(painel, "vendedor-comissao", AbstractButton.class).doClick();
            JLabel resultado = porNome(painel, "resultadoComissaoVendedor", JLabel.class);
            JLabel mensagem = porNome(painel, "mensagemComissaoVendedor", JLabel.class);

            consultarComissao(painel, "V001", "senhaErrada#1");
            assertEquals(" ", resultado.getText());
            assertEquals("Código ou senha inválidos.", mensagem.getText());

            consultarComissao(painel, "V002", "qualquer#Coisa1");
            assertEquals(" ", resultado.getText());
            assertTrue(mensagem.getText().contains("sem senha definida"), mensagem.getText());

            consultarComissao(painel, "V001", SENHA_V001);
            assertTrue(resultado.getText().startsWith("Comissão: R$"), resultado.getText());
            assertTrue(resultado.getText().contains("2.000,00"), resultado.getText());
        });
    }

    // ------------------------------------------------------------------

    private static AcessoController acessosConfigurados() {
        AcessoController acessos = new AcessoController(new AcessoRepository());
        acessos.garantirSenhasIniciais();
        return acessos;
    }

    private static void entrar(LoginView login, String usuario, String senha) {
        porNome(login, "usuarioLogin", JTextField.class).setText(usuario);
        porNome(login, "senhaLogin", JPasswordField.class).setText(senha);
        porNome(login, "entrarLogin", AbstractButton.class).doClick();
    }

    private static void consultarComissao(Container painel, String codigo, String senha) {
        porNome(painel, "codigoComissao", JTextField.class).setText(codigo);
        porNome(painel, "senhaComissao", JPasswordField.class).setText(senha);
        porNome(painel, "consultarComissaoVendedor", AbstractButton.class).doClick();
    }

    /** Dois vendedores (so V001 com senha) e uma venda de R$ 100.000,00 a 2% para V001. */
    private static final class Contexto {
        final VeiculoController veiculos = new VeiculoController();
        final ClienteController clientes = new ClienteController(new ClienteRepository());
        final VendedorController vendedores = new VendedorController(new VendedorRepository());
        final VendaController vendas = new VendaController(veiculos, clientes, vendedores, new VendaRepositorio());

        Contexto() {
            clientes.cadastrarCliente("Ana Silva", "12345678900", null, null);
            vendedores.cadastrarVendedor("V001", "Carlos Souza", "98765432100", null, null, "1500", "2");
            vendedores.cadastrarVendedor("V002", "Beatriz Lima", "11122233344", null, null, null, "3");
            vendedores.definirSenha("V001", SENHA_V001.toCharArray(), SENHA_V001.toCharArray());
            veiculos.cadastrar(new Veiculo("ABC123", "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                    Combustivel.FLEX, "Prata", 2025, 2026,
                    new BigDecimal("100000.00"), new BigDecimal("120000.00")));
            vendas.registrarVenda("ABC123", "12345678900", "V001",
                    new BigDecimal("100000.00"), LocalDate.now());
        }

        PainelVendedorView painel() {
            return new PainelVendedorView(veiculos, clientes, vendas, vendas::consultarComissao);
        }
    }

    private static <T> T porNome(Container raiz, String nome, Class<T> tipo) {
        return componentes(raiz).stream()
                .filter(c -> nome.equals(c.getName()) && tipo.isInstance(c))
                .map(tipo::cast).findFirst()
                .orElseThrow(() -> new AssertionError("Componente não encontrado: " + nome));
    }

    private static AbstractButton botaoComTexto(Container raiz, String texto) {
        return componentes(raiz).stream()
                .filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast)
                .filter(b -> texto.equals(b.getText())).findFirst()
                .orElseThrow(() -> new AssertionError("Botão não encontrado: " + texto));
    }

    private static List<Component> componentes(Container raiz) {
        if (raiz instanceof javax.swing.JFrame janela) {
            return componentes(janela.getContentPane());
        }
        List<Component> todos = new ArrayList<>();
        for (Component componente : raiz.getComponents()) {
            todos.add(componente);
            if (componente instanceof Container filho) {
                todos.addAll(componentes(filho));
            }
        }
        return todos;
    }
}
