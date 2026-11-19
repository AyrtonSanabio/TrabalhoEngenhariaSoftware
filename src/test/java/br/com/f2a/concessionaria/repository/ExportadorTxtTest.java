package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.Veiculo;

class ExportadorTxtTest {

    @Test
    void naoDeveApagarArquivosAnterioresSoPorAtivar() throws IOException {
        Path pasta = Files.createTempDirectory("f2a-dados");
        Files.write(pasta.resolve("clientes.txt"), List.of("Nome;CPF;Telefone;E-mail", "Antigo;1;;"));

        new ExportadorTxt(pasta, new VeiculoRepository(), new ClienteRepository(),
                new VendedorRepository(), new VendaRepositorio()).ativar();

        assertEquals(2, ler(pasta, "clientes.txt").size());
    }

    @Test
    void deveCriarTodosOsArquivosNoPrimeiroSalvamento() throws IOException {
        Path pasta = Files.createTempDirectory("f2a-dados");
        ClienteRepository clientes = new ClienteRepository();
        new ExportadorTxt(pasta, new VeiculoRepository(), clientes,
                new VendedorRepository(), new VendaRepositorio()).ativar();

        new ClienteController(clientes).cadastrarCliente("Ana Silva", "12345678900", null, null);

        assertEquals(2, ler(pasta, "clientes.txt").size());
        for (String arquivo : List.of("veiculos.txt", "vendedores.txt", "vendas.txt")) {
            assertEquals(1, ler(pasta, arquivo).size(), arquivo);
        }
    }

    @Test
    void deveGravarCadastrosEVendaComVeiculoJaVendido() throws IOException {
        Path pasta = Files.createTempDirectory("f2a-dados");
        VeiculoRepository veiculos = new VeiculoRepository();
        ClienteRepository clientes = new ClienteRepository();
        VendedorRepository vendedores = new VendedorRepository();
        VendaRepositorio vendas = new VendaRepositorio();
        new ExportadorTxt(pasta, veiculos, clientes, vendedores, vendas).ativar();

        VeiculoController veiculoController = new VeiculoController(veiculos);
        ClienteController clienteController = new ClienteController(clientes);
        VendedorController vendedorController = new VendedorController(vendedores);
        VendaController vendaController = new VendaController(veiculoController,
                clienteController, vendedorController, vendas);

        veiculoController.cadastrar(new Veiculo("ABC123", "Toyota", "Corolla",
                CategoriaVeiculo.SEDA, Combustivel.FLEX, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00")));
        clienteController.cadastrarCliente("Ana Silva", "12345678900", null, null);
        vendedorController.cadastrarVendedor("V001", "Carlos Souza", "98765432100",
                null, null, "1500", "2");
        vendaController.registrarVenda("ABC123", "12345678900", "V001",
                new BigDecimal("120000.00"), LocalDate.of(2026, 10, 15));

        List<String> linhasVendas = ler(pasta, "vendas.txt");
        assertEquals(2, linhasVendas.size());
        assertTrue(linhasVendas.get(1).startsWith("15/10/2026;ABC123;Toyota Corolla;"),
                linhasVendas.get(1));
        assertTrue(linhasVendas.get(1).endsWith(";120000,00;2400,00"), linhasVendas.get(1));

        assertEquals(2, ler(pasta, "clientes.txt").size());
        assertEquals(2, ler(pasta, "vendedores.txt").size());
        // A venda regrava todos os arquivos, entao o status ja sai atualizado.
        assertTrue(ler(pasta, "veiculos.txt").get(1).contains(";Vendido;"),
                ler(pasta, "veiculos.txt").get(1));
    }

    @Test
    void deveAvisarQuandoNaoConsegueGravarEManterCadastroNaMemoria() throws IOException {
        // Um arquivo comum no lugar da pasta faz a criacao da pasta falhar,
        // simulando disco sem permissao.
        Path naoEPasta = Files.createTempFile("f2a-dados", ".txt");
        ClienteRepository clientes = new ClienteRepository();
        new ExportadorTxt(naoEPasta, new VeiculoRepository(), clientes,
                new VendedorRepository(), new VendaRepositorio()).ativar();
        ClienteController controller = new ClienteController(clientes);

        ResultadoGravacao resultado = controller.cadastrarCliente("Ana Silva", "12345678900",
                null, null);

        assertFalse(resultado.isGravado());
        assertNotNull(resultado.getMotivo());
        assertTrue(resultado.avisoDeFalha("Cliente cadastrado").contains("apenas na memória"));
        assertEquals(1, controller.listarClientes().size(), "cadastro continua na memoria");
    }

    @Test
    void deveInformarSucessoQuandoGrava() throws IOException {
        Path pasta = Files.createTempDirectory("f2a-dados");
        ClienteRepository clientes = new ClienteRepository();
        new ExportadorTxt(pasta, new VeiculoRepository(), clientes,
                new VendedorRepository(), new VendaRepositorio()).ativar();

        assertTrue(new ClienteController(clientes)
                .cadastrarCliente("Ana Silva", "12345678900", null, null).isGravado());
    }

    private static List<String> ler(Path pasta, String arquivo) throws IOException {
        return Files.readAllLines(pasta.resolve(arquivo), StandardCharsets.UTF_8);
    }
}
