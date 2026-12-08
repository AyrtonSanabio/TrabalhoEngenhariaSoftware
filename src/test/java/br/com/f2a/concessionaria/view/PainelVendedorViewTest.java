package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.ConsultaComissaoVendedor;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.ResumoComissao;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;

class PainelVendedorViewTest {
    @Test
    void janelaDoVendedorNaoContemMenuAdministrativoELimpaAoFechar() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Precisa de ambiente grafico");
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel();
            JanelaVendedorView janela = new JanelaVendedorView(painel);
            try {
                janela.pack();
                assertSame(painel, janela.getContentPane());
                assertFalse(componentes(janela).stream().anyMatch(MenuPrincipalView.class::isInstance));
                preencherAcesso(painel, "V001", "teste");
            } finally {
                janela.dispose();
            }
            assertEquals(0, senha(painel).getPassword().length);
            assertEquals("", campo(painel, "codigoComissao").getText());
        });
    }

    @Test
    void mostraSomenteQuatroAreasSemTelasAdministrativas() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel();
            List<String> navegacao = componentes(painel).stream()
                    .filter(JButton.class::isInstance).map(JButton.class::cast)
                    .filter(b -> b.getName() != null && b.getName().startsWith("vendedor-"))
                    .map(JButton::getText).toList();
            assertEquals(List.of("Visão geral", "Estoque de veículos", "Clientes", "Cadastrar cliente",
                    "Registrar venda", "Histórico de vendas", "Minha comissão"), navegacao);
            assertTrue(componentes(painel).stream().noneMatch(c -> c instanceof ListaVendedoresView
                    || c instanceof CadastroVendedorView || c instanceof ComissaoVendedorView
                    || c instanceof RelatoriosView || c instanceof VeiculoView));
            for (String proibido : List.of("Vendedores", "Cadastrar vendedor", "Relatórios SQL",
                    "Senhas de acesso", "Editar selecionado", "Excluir selecionado")) {
                assertTrue(componentes(painel).stream().filter(JButton.class::isInstance)
                        .map(JButton.class::cast).noneMatch(b -> proibido.equals(b.getText())));
            }
        });
    }

    @Test
    void trocaDeAreaSemCriarNovasTelasOuOutroPainel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel();
            List<Component> antes = componentes(painel);
            for (int volta = 0; volta < 2; volta++) {
                for (String area : List.of("clientes", "cadastro-cliente", "vendas", "historico",
                        "comissao", "carros", "inicio")) {
                    clicarNome(painel, "vendedor-" + area);
                    assertTrue(nome(painel, "areaVendedor-" + area, Container.class).isVisible());
                }
            }
            assertEquals(antes, componentes(painel));
        });
    }

    @Test
    void listaEstoqueAtualizadoAoRetornarParaCarros() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Contexto contexto = contexto();
            var painel = contexto.painel();
            clicarNome(painel, "vendedor-clientes");
            contexto.veiculos.cadastrar(veiculo("NOVO"));
            clicarNome(painel, "vendedor-carros");
            assertEquals(2, primeiro(nome(painel, "areaVendedor-carros", Container.class),
                    JTable.class).getRowCount());
        });
    }

    @Test
    void cadastraClienteEAtualizaConsultaNaMesmaArea() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Contexto contexto = contexto();
            var painel = contexto.painel();
            clicarNome(painel, "vendedor-cadastro-cliente");
            CadastroClienteView cadastro = nome(painel, "areaVendedor-cadastro-cliente",
                    CadastroClienteView.class);
            campo(cadastro, "nome").setText("Nova Cliente");
            campo(cadastro, "cpf").setText("11122233344");
            clicar(cadastro, "Cadastrar");
            clicarNome(painel, "vendedor-clientes");
            ListaClientesView lista = nome(painel, "areaVendedor-clientes", ListaClientesView.class);
            assertEquals(2, contexto.clientes.listarClientes().size());
            assertEquals(2, primeiro(lista, JTable.class).getRowCount());
        });
    }

    @Test
    void registraVendaEAtualizaHistoricoSemSairDaArea() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Contexto contexto = contexto();
            var painel = contexto.painel();
            clicarNome(painel, "vendedor-vendas");
            VendaView venda = primeiro(painel, VendaView.class);
            campo(venda, "chassi").setText("ABC123");
            campo(venda, "cpf").setText("12345678900");
            campo(venda, "codigo").setText("V001");
            campo(venda, "valor").setText("120.000,00");
            campo(venda, "data").setText("01/11/2026");
            clicar(venda, "Registrar venda");
            assertEquals("", campo(venda, "codigo").getText());
            clicarNome(painel, "vendedor-historico");
            HistoricoVendasView historico = nome(painel, "areaVendedor-historico", HistoricoVendasView.class);
            assertEquals(1, primeiro(historico, JTable.class).getRowCount());
            assertEquals(StatusVeiculo.VENDIDO, contexto.veiculos.buscarPorChassi("ABC123").getStatus());
        });
    }

    @Test
    void sairDaAreaDeVendaNaoMantemCodigoDoAtendimentoAnterior() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel();
            clicarNome(painel, "vendedor-vendas");
            VendaView venda = primeiro(painel, VendaView.class);
            campo(venda, "codigo").setText("V001");
            clicarNome(painel, "vendedor-carros");
            clicarNome(painel, "vendedor-vendas");
            assertEquals("", campo(venda, "codigo").getText());
        });
    }

    @Test
    void codigoSemSenhaNaoChamaServicoNemMostraComissao() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicInteger chamadas = new AtomicInteger();
            var painel = contexto().painel((codigo, senha, inicio, fim) -> {
                chamadas.incrementAndGet();
                return resumo(codigo);
            });
            clicarNome(painel, "vendedor-comissao");
            campo(painel, "codigoComissao").setText("V001");
            clicarNome(painel, "consultarComissaoVendedor");
            assertEquals(0, chamadas.get());
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
            assertEquals("Informe o código e a senha.", rotulo(painel, "mensagemComissaoVendedor").getText());
        });
    }

    @Test
    void servicoPadraoRecusaConsultaEnquantoCredenciaisNaoEstaoIntegradas() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel();
            preencherAcesso(painel, "V001", "teste");
            clicarNome(painel, "consultarComissaoVendedor");
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
            assertTrue(rotulo(painel, "mensagemComissaoVendedor").getText().contains("indisponível"));
            assertEquals(0, senha(painel).getPassword().length);
        });
    }

    @Test
    void consultaComCredenciaisNaoMantemSenhaEExigeNovaSenha() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<char[]> segredoRecebido = new AtomicReference<>();
            AtomicInteger chamadas = new AtomicInteger();
            var painel = contexto().painel((codigo, senha, inicio, fim) -> {
                assertEquals("V001", codigo);
                assertArrayEquals("teste".toCharArray(), senha);
                assertNull(inicio);
                assertNull(fim);
                segredoRecebido.set(senha);
                chamadas.incrementAndGet();
                return resumo(codigo);
            });
            preencherAcesso(painel, "V001", "teste");
            clicarNome(painel, "consultarComissaoVendedor");
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().contains("R$"));
            assertEquals(0, senha(painel).getPassword().length);
            assertArrayEquals(new char[5], segredoRecebido.get());
            clicarNome(painel, "consultarComissaoVendedor");
            assertEquals(1, chamadas.get());
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
        });
    }

    @Test
    void trocarCodigoOuPeriodoApagaResultadoDaConsulta() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel((codigo, senha, inicio, fim) -> resumo(codigo));
            preencherAcesso(painel, "V001", "teste");
            clicarNome(painel, "consultarComissaoVendedor");
            campo(painel, "codigoComissao").setText("V002");
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
            senha(painel).setText("teste");
            clicarNome(painel, "consultarComissaoVendedor");
            assertFalse(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
            campo(painel, "inicioComissao").setText("01/11/2026");
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
        });
    }

    @Test
    void rejeitaResumoDeOutroVendedorMesmoSeServicoDevolver() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel((codigo, senha, inicio, fim) -> resumo("OUTRO"));
            preencherAcesso(painel, "V001", "teste");
            clicarNome(painel, "consultarComissaoVendedor");
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
            assertEquals("Não foi possível consultar sua comissão.",
                    rotulo(painel, "mensagemComissaoVendedor").getText());
        });
    }

    @Test
    void senhaRecusadaApagaResultadoAnteriorESegredo() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicInteger chamadas = new AtomicInteger();
            AtomicReference<char[]> segredo = new AtomicReference<>();
            var painel = contexto().painel((codigo, senha, inicio, fim) -> {
                segredo.set(senha);
                if (chamadas.incrementAndGet() > 1) throw new IllegalArgumentException("Credenciais inválidas.");
                return resumo(codigo);
            });
            preencherAcesso(painel, "V001", "teste");
            clicarNome(painel, "consultarComissaoVendedor");
            senha(painel).setText("errada");
            clicarNome(painel, "consultarComissaoVendedor");
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
            assertArrayEquals(new char[6], segredo.get());
            assertEquals(0, senha(painel).getPassword().length);
        });
    }

    @Test
    void navegarOuReabrirPainelLimpaCredenciaisEResultado() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel((codigo, senha, inicio, fim) -> resumo(codigo));
            preencherAcesso(painel, "V001", "teste");
            clicarNome(painel, "consultarComissaoVendedor");
            clicarNome(painel, "vendedor-clientes");
            clicarNome(painel, "vendedor-comissao");
            assertEquals("", campo(painel, "codigoComissao").getText());
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
            senha(painel).setText("teste");
            painel.prepararParaUso();
            assertEquals(0, senha(painel).getPassword().length);
            assertTrue(nome(painel, "areaVendedor-inicio", Container.class).isVisible());
        });
    }

    @Test
    void abreNaVisaoGeralEAtalhosLevamAsAreasDoVendedor() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var painel = contexto().painel();
            assertTrue(nome(painel, "areaVendedor-inicio", Container.class).isVisible());
            for (String area : List.of("carros", "cadastro-cliente", "comissao")) {
                clicarNome(painel, "atalhoVendedor-" + area);
                assertTrue(nome(painel, "areaVendedor-" + area, Container.class).isVisible());
                clicarNome(painel, "vendedor-inicio");
            }
            clicarNome(painel, "destaqueVisaoGeral");
            assertTrue(nome(painel, "areaVendedor-vendas", Container.class).isVisible());
        });
    }

    @Test
    void visaoGeralAtualizaVendasDoMesAoVoltar() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Contexto contexto = contexto();
            var painel = contexto.painel();
            JLabel vendasMes = nome(painel, "indicador-VENDAS ESTE MÊS", JLabel.class);
            assertEquals("0", vendasMes.getText());
            contexto.vendas.registrarVenda("ABC123", "12345678900", "V001",
                    new BigDecimal("120000"), LocalDate.now());
            assertEquals("0", vendasMes.getText());
            clicarNome(painel, "vendedor-inicio");
            assertEquals("1", vendasMes.getText());
            assertEquals("0", nome(painel, "indicador-VEÍCULOS DISPONÍVEIS", JLabel.class).getText());
        });
    }

    @Test
    void periodoInvalidoNaoAcionaConsultaProtegida() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicInteger chamadas = new AtomicInteger();
            var painel = contexto().painel((codigo, senha, inicio, fim) -> {
                chamadas.incrementAndGet();
                return resumo(codigo);
            });
            preencherAcesso(painel, "V001", "teste");
            campo(painel, "inicioComissao").setText("31/02/2026");
            clicarNome(painel, "consultarComissaoVendedor");
            assertEquals(0, chamadas.get());
            assertTrue(rotulo(painel, "resultadoComissaoVendedor").getText().isBlank());
        });
    }

    private static Contexto contexto() {
        VeiculoController veiculos = new VeiculoController();
        ClienteController clientes = new ClienteController(new ClienteRepository());
        VendedorController vendedores = new VendedorController(new VendedorRepository());
        VendaController vendas = new VendaController(veiculos, clientes, vendedores, new VendaRepositorio());
        veiculos.cadastrar(veiculo("ABC123"));
        clientes.cadastrarCliente("Ana", "12345678900", null, null);
        vendedores.cadastrarVendedor("V001", "Carlos", "98765432100", null, null, "1500", "2");
        return new Contexto(veiculos, clientes, vendas);
    }

    private record Contexto(VeiculoController veiculos, ClienteController clientes, VendaController vendas) {
        PainelVendedorView painel() { return new PainelVendedorView(veiculos, clientes, vendas); }
        PainelVendedorView painel(ConsultaComissaoVendedor consulta) {
            return new PainelVendedorView(veiculos, clientes, vendas, consulta);
        }
    }

    private static Veiculo veiculo(String chassi) {
        return new Veiculo(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA, Combustivel.FLEX,
                "Prata", 2025, 2026, new BigDecimal("100000"), new BigDecimal("120000"));
    }

    private static ResumoComissao resumo(String codigo) {
        return new ResumoComissao(new Vendedor(codigo, "Carlos", "98765432100"), List.of());
    }

    private static void preencherAcesso(PainelVendedorView painel, String codigo, String segredo) {
        clicarNome(painel, "vendedor-comissao");
        campo(painel, "codigoComissao").setText(codigo);
        senha(painel).setText(segredo);
    }

    private static JPasswordField senha(Container raiz) {
        return nome(raiz, "senhaComissao", JPasswordField.class);
    }

    private static JLabel rotulo(Container raiz, String nome) { return nome(raiz, nome, JLabel.class); }
    private static JTextField campo(Container raiz, String nome) { return nome(raiz, nome, JTextField.class); }
    private static void clicarNome(Container raiz, String nome) { nome(raiz, nome, JButton.class).doClick(); }
    private static void clicar(Container raiz, String titulo) {
        componentes(raiz).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                .filter(b -> titulo.equals(b.getText())).findFirst().orElseThrow().doClick();
    }
    private static <T> T primeiro(Container raiz, Class<T> tipo) {
        return componentes(raiz).stream().filter(tipo::isInstance).map(tipo::cast).findFirst().orElseThrow();
    }
    private static <T> T nome(Container raiz, String nome, Class<T> tipo) {
        return componentes(raiz).stream().filter(c -> nome.equals(c.getName()))
                .filter(tipo::isInstance).map(tipo::cast).findFirst().orElseThrow();
    }
    private static List<Component> componentes(Container raiz) {
        List<Component> lista = new ArrayList<>();
        for (Component c : raiz.getComponents()) {
            lista.add(c);
            if (c instanceof Container filho) lista.addAll(componentes(filho));
        }
        return lista;
    }
}
