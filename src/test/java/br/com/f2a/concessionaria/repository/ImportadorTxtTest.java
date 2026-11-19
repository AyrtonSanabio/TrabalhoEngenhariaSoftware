package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;

class ImportadorTxtTest {

    @Test
    void deveCarregarOQueFoiGravadoSemPerderNada() throws IOException {
        Path original = Files.createTempDirectory("f2a-original");
        VeiculoRepository veiculos = new VeiculoRepository();
        ClienteRepository clientes = new ClienteRepository();
        VendedorRepository vendedores = new VendedorRepository();
        VendaRepositorio vendas = new VendaRepositorio();

        Veiculo vendido = veiculo("ABC123", CategoriaVeiculo.SEDA, Combustivel.FLEX);
        vendido.setPlaca("FGH1A23");
        vendido.setQuilometragem(18500);
        vendido.corrigirDataEntrada(LocalDate.of(2026, 2, 10));
        Veiculo reservado = veiculo("DEF456", CategoriaVeiculo.UTILITARIO, Combustivel.ELETRICO);
        reservado.setObservacao("Zero km");
        reservado.reservar();
        veiculos.salvar(vendido);
        veiculos.salvar(reservado);

        Cliente cliente = new Cliente("Ana Silva", "12345678900");
        cliente.setEmail("ana@email.com");
        clientes.salvar(cliente);

        Vendedor vendedor = new Vendedor("V001", "Carlos Souza", "98765432100");
        vendedor.setSalarioFixo(new BigDecimal("1500.00"));
        vendedor.setComissaoPercentual(new BigDecimal("2.5"));
        vendedor.inativar();
        vendedores.salvar(vendedor);

        vendas.salvar(new Venda(cliente, vendido, vendedor,
                new BigDecimal("132000.00"), LocalDate.of(2026, 5, 8)));
        new ExportadorTxt(original, veiculos, clientes, vendedores, vendas).exportarTudo();

        // Carrega em repositorios novos e grava de novo em outra pasta.
        VeiculoRepository veiculosLidos = new VeiculoRepository();
        ClienteRepository clientesLidos = new ClienteRepository();
        VendedorRepository vendedoresLidos = new VendedorRepository();
        VendaRepositorio vendasLidas = new VendaRepositorio();
        new ImportadorTxt(original, veiculosLidos, clientesLidos, vendedoresLidos, vendasLidas)
                .carregarTudo();

        assertEquals(StatusVeiculo.VENDIDO, veiculosLidos.buscarPorChassi("ABC123").getStatus());
        assertEquals(StatusVeiculo.RESERVADO, veiculosLidos.buscarPorChassi("DEF456").getStatus());
        assertFalse(vendedoresLidos.buscarPorCodigo("V001").isAtivo());
        assertEquals(1, vendasLidas.listarTodos().size());

        Path copia = Files.createTempDirectory("f2a-copia");
        new ExportadorTxt(copia, veiculosLidos, clientesLidos, vendedoresLidos, vendasLidas)
                .exportarTudo();
        for (String arquivo : List.of("veiculos.txt", "clientes.txt", "vendedores.txt", "vendas.txt")) {
            assertEquals(ler(original, arquivo), ler(copia, arquivo), arquivo);
        }
    }

    @Test
    void pastaSemArquivosNaoCarregaNada() throws IOException {
        Path vazia = Files.createTempDirectory("f2a-vazia");
        VeiculoRepository veiculos = new VeiculoRepository();
        new ImportadorTxt(vazia, veiculos, new ClienteRepository(), new VendedorRepository(),
                new VendaRepositorio()).carregarTudo();

        assertEquals(0, veiculos.total());
    }

    @Test
    void linhaComProblemaEIgnoradaSemDerrubarAsOutras() throws IOException {
        Path pasta = Files.createTempDirectory("f2a-dados");
        Files.write(pasta.resolve("clientes.txt"), List.of(
                "Nome;CPF;Telefone;E-mail",
                ";11111111111;;",
                "Ana Silva;12345678900;;"), StandardCharsets.UTF_8);
        ClienteRepository clientes = new ClienteRepository();

        new ImportadorTxt(pasta, new VeiculoRepository(), clientes, new VendedorRepository(),
                new VendaRepositorio()).carregarTudo();

        assertEquals(1, clientes.listarTodos().size());
    }

    /**
     * Fluxo real do sistema: grava pelos controllers com o exportador ligado,
     * "fecha" e reabre em repositorios novos, como o Main faz ao iniciar.
     */
    @Test
    void reabreComTudoQueFoiGravadoNormalmente(@TempDir Path pasta) {
        Sistema antes = Sistema.abrir(pasta);
        assertTrue(antes.veiculos.cadastrar(veiculo("ABC123", CategoriaVeiculo.SEDA,
                Combustivel.FLEX)).isGravado());
        assertTrue(antes.clientes.cadastrarCliente("Ana Silva", "123.456.789-00", null,
                "ana@email.com").isGravado());
        assertTrue(antes.vendedores.cadastrarVendedor("V001", "Carlos Souza", "98765432100",
                null, null, "1500", "2").isGravado());
        assertTrue(antes.vendas.registrarVenda("ABC123", "12345678900", "V001",
                new BigDecimal("120000.00"), LocalDate.of(2026, 10, 15)).isGravado());

        Sistema depois = Sistema.abrir(pasta);

        assertEquals(StatusVeiculo.VENDIDO,
                depois.veiculos.buscarPorChassi("ABC123").getStatus());
        assertEquals("ana@email.com",
                depois.clientes.buscarClientePorCpf("12345678900").getEmail());
        assertEquals(new BigDecimal("2"),
                depois.vendedores.buscarVendedorPorCodigo("V001").getComissaoPercentual()
                        .stripTrailingZeros());
        List<Venda> vendas = depois.vendas.listarVendas();
        assertEquals(1, vendas.size());
        assertEquals(new BigDecimal("120000.00"), vendas.get(0).getValor());
        assertEquals("Ana Silva", vendas.get(0).getCliente().getNome());
    }

    /**
     * Depois de uma gravacao normal, uma gravacao seguinte falha. Ao reabrir,
     * volta o que estava gravado e some so o que ficou apenas na memoria,
     * exatamente o que o aviso da tela promete.
     */
    @Test
    void reabreComOsDadosValidosQuandoUmaGravacaoPosteriorFalha(@TempDir Path pasta)
            throws IOException {
        Sistema antes = Sistema.abrir(pasta);
        assertTrue(antes.clientes.cadastrarCliente("Ana Silva", "12345678900", null, null)
                .isGravado());

        // veiculos.txt e o primeiro arquivo gravado e ainda nao tem registros.
        // Troca-lo por uma pasta faz a proxima gravacao falhar antes de
        // reescrever qualquer arquivo, sem perder dado nenhum.
        Path veiculos = pasta.resolve("veiculos.txt");
        Files.delete(veiculos);
        Files.createDirectories(veiculos);
        ResultadoGravacao falha = antes.clientes.cadastrarCliente("Bruno Lima", "11122233344",
                null, null);
        assertFalse(falha.isGravado());
        assertEquals(2, antes.clientes.listarClientes().size(), "Bruno segue na memoria");

        Sistema depois = Sistema.abrir(pasta);

        assertEquals(1, depois.clientes.listarClientes().size());
        assertNotNull(depois.clientes.buscarClientePorCpf("12345678900"));
        assertNull(depois.clientes.buscarClientePorCpf("11122233344"));
    }

    /** Monta o sistema como o Main: carrega a pasta e so depois liga a gravacao. */
    private static final class Sistema {
        final VeiculoController veiculos;
        final ClienteController clientes;
        final VendedorController vendedores;
        final VendaController vendas;

        private Sistema(VeiculoController veiculos, ClienteController clientes,
                        VendedorController vendedores, VendaController vendas) {
            this.veiculos = veiculos;
            this.clientes = clientes;
            this.vendedores = vendedores;
            this.vendas = vendas;
        }

        static Sistema abrir(Path pasta) {
            VeiculoRepository veiculoRepository = new VeiculoRepository();
            ClienteRepository clienteRepository = new ClienteRepository();
            VendedorRepository vendedorRepository = new VendedorRepository();
            VendaRepositorio vendaRepositorio = new VendaRepositorio();
            new ImportadorTxt(pasta, veiculoRepository, clienteRepository, vendedorRepository,
                    vendaRepositorio).carregarTudo();
            new ExportadorTxt(pasta, veiculoRepository, clienteRepository, vendedorRepository,
                    vendaRepositorio).ativar();

            VeiculoController veiculos = new VeiculoController(veiculoRepository);
            ClienteController clientes = new ClienteController(clienteRepository);
            VendedorController vendedores = new VendedorController(vendedorRepository);
            return new Sistema(veiculos, clientes, vendedores,
                    new VendaController(veiculos, clientes, vendedores, vendaRepositorio));
        }
    }

    private static Veiculo veiculo(String chassi, CategoriaVeiculo categoria, Combustivel combustivel) {
        return new Veiculo(chassi, "Toyota", "Corolla", categoria, combustivel, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }

    private static List<String> ler(Path pasta, String arquivo) throws IOException {
        return Files.readAllLines(pasta.resolve(arquivo), StandardCharsets.UTF_8);
    }
}
