package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.ResumoVendas;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.repository.jdbc.BancoDados;
import br.com.f2a.concessionaria.repository.jdbc.ConexaoBanco;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVendaRepositorio;

class ResumoVendasDubleTest {

    @TempDir
    Path pastaTemporaria;

    @Test
    void resumeVendasDeFevereiroComSqlite() {
        ConexaoBanco banco = new ConexaoBanco(pastaTemporaria.resolve("vendas.db"));
        BancoDados.criarEstrutura(banco);
        BancoDados.popularDemonstracao(banco);

        conferirResumoDeFevereiro(new JdbcVendaRepositorio(banco));
    }

    @Test
    void resumeVendasDeFevereiroComDuble() {
        VendaRepositorio repositorio = new VendaRepositorio() {
            @Override
            public List<Venda> listarTodos() {
                return List.of(venda("DEMO-MARCO", LocalDate.of(2025, 3, 23), "73000.00"),
                        venda("DEMO-FEVEREIRO", LocalDate.of(2025, 2, 10), "130000.00"));
            }
        };

        conferirResumoDeFevereiro(repositorio);
    }

    private static void conferirResumoDeFevereiro(VendaRepositorio repositorio) {
        VendaController controller = new VendaController(new VeiculoController(),
                new ClienteController(new ClienteRepository()),
                new VendedorController(new VendedorRepository()), repositorio);

        ResumoVendas resumo = controller.consultarResumoVendas(
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 28));
        assertEquals(1, resumo.getQuantidadeVendas());
        assertEquals(new BigDecimal("130000.00"), resumo.getTotalVendido());
        assertEquals(new BigDecimal("130000.00"), resumo.getTicketMedio());
    }

    private static Venda venda(String chassi, LocalDate data, String valor) {
        Veiculo veiculo = new Veiculo(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", 2023, 2024, BigDecimal.ZERO, new BigDecimal(valor));
        return new Venda(new Cliente("Cliente teste", "12345678900"), veiculo,
                new Vendedor("V001", "Vendedor teste", "98765432100"), new BigDecimal(valor), data);
    }
}
