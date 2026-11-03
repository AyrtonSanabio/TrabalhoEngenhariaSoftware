package br.com.f2a.concessionaria.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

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

    private static Veiculo veiculo(String chassi, CategoriaVeiculo categoria, Combustivel combustivel) {
        return new Veiculo(chassi, "Toyota", "Corolla", categoria, combustivel, "Prata", 2025, 2026,
                new BigDecimal("100000.00"), new BigDecimal("120000.00"));
    }

    private static List<String> ler(Path pasta, String arquivo) throws IOException {
        return Files.readAllLines(pasta.resolve(arquivo), StandardCharsets.UTF_8);
    }
}
