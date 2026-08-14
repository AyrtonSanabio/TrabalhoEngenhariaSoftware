package br.com.f2a.concessionaria.service;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CadastroServiceTest {

    @Test
    void deveNormalizarPlacaEImpedirDuplicidade() {
        VeiculoService service = new VeiculoService(new VeiculoRepository());
        Veiculo veiculo = service.cadastrar(
                " abc1d23 ", "Ford", "Ka", Year.now().getValue(), new BigDecimal("50000"));

        assertEquals("ABC1D23", veiculo.getPlaca());
        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(
                        "ABC1D23", "Ford", "Ka", Year.now().getValue(), new BigDecimal("50000")));
    }

    @Test
    void deveImpedirCpfDuplicadoMesmoComFormatacoesDiferentes() {
        ClienteService service = new ClienteService(new ClienteRepository());
        Cliente cliente = service.cadastrar("Ana", "123.456.789-01", "31999999999");

        assertEquals("12345678901", cliente.getCpf());
        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar("Outra pessoa", "12345678901", "31888888888"));
    }

    @Test
    void deveImpedirCodigoDeVendedorDuplicadoIgnorandoMaiusculas() {
        VendedorService service = new VendedorService(new VendedorRepository());
        service.cadastrar("v1", "Vera");

        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(" V1 ", "Outro vendedor"));
    }
}
