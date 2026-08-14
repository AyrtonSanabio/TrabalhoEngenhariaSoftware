package br.com.f2a.concessionaria.view;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.util.ConversorMonetario;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleView {

    private final Scanner scanner = new Scanner(System.in);
    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter formatoData = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    /**
     * Exibe a identificação do sistema ao iniciar o programa.
     */
    public void exibirCabecalho() {
        System.out.println("======================================================================");
        System.out.println("              F2A | CONTROLE DE VENDAS DE VEÍCULOS");
        System.out.println("======================================================================");
    }

    /**
     * Exibe uma mensagem informativa ou de erro para o usuário.
     */
    public void exibirMensagem(String mensagem) {
        System.out.println(mensagem);
    }

    public void exibirTitulo(String titulo) {
        System.out.println("\n----------------------------------------------------------------------");
        System.out.println(" " + titulo.toUpperCase(Locale.ROOT));
        System.out.println("----------------------------------------------------------------------");
    }

    /**
     * Exibe as funcionalidades disponíveis no momento.
     */
    public void exibirMenuPrincipal() {
        System.out.println("\n+--------------------------- MENU PRINCIPAL ---------------------------+");
        System.out.println("  VEÍCULOS");
        System.out.println("    1  Cadastrar       2  Listar disponíveis       3  Buscar");
        System.out.println("  CLIENTES");
        System.out.println("    4  Cadastrar       5  Listar                   6  Buscar por CPF");
        System.out.println("  VENDEDORES");
        System.out.println("    7  Cadastrar       8  Listar                   9  Buscar por código");
        System.out.println("  VENDAS");
        System.out.println("   10  Registrar      11  Consultar histórico");
        System.out.println("----------------------------------------------------------------------");
        System.out.println("    0  Sair");
    }

    /**
     * Exibe os critérios disponíveis para localizar um veículo.
     */
    public void exibirMenuBusca() {
        exibirTitulo("Buscar veículo");
        System.out.println("1 - Buscar por placa");
        System.out.println("2 - Buscar por marca");
        System.out.println("3 - Buscar por modelo");
        System.out.println("0 - Voltar");
    }

    /**
     * Exibe os veículos em tabela ou informa que a consulta não teve resultados.
     */
    public void exibirVeiculos(List<Veiculo> veiculos) {
        if (veiculos.isEmpty()) {
            exibirMensagem("Nenhum veículo encontrado.");
            return;
        }

        System.out.printf("%-9s %-15s %-20s %-6s %-18s %-12s%n",
                "PLACA", "MARCA", "MODELO", "ANO", "PREÇO", "STATUS");
        System.out.println("------------------------------------------------------------------------------------");

        for (Veiculo veiculo : veiculos) {
            String status = veiculo.isDisponivel() ? "Disponível" : "Vendido";
            String precoFormatado = formatoMoeda.format(veiculo.getPreco());

            System.out.printf("%-9s %-15s %-20s %-6d %-18s %-12s%n",
                    veiculo.getPlaca(),
                    veiculo.getMarca(),
                    veiculo.getModelo(),
                    veiculo.getAno(),
                    precoFormatado,
                    status);
        }
    }

    /**
     * Exibe os clientes cadastrados sem mostrar o CPF sem formatação.
     */
    public void exibirClientes(List<Cliente> clientes) {
        if (clientes.isEmpty()) {
            exibirMensagem("Nenhum cliente encontrado.");
            return;
        }

        System.out.printf("%-30s %-14s %-18s%n", "NOME", "CPF", "TELEFONE");
        System.out.println("----------------------------------------------------------------");

        for (Cliente cliente : clientes) {
            System.out.printf("%-30s %-14s %-18s%n",
                    cliente.getNome(),
                    formatarCpf(cliente.getCpf()),
                    cliente.getTelefone());
        }
    }

    private String formatarCpf(String cpf) {
        return cpf.substring(0, 3) + "."
                + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-"
                + cpf.substring(9, 11);
    }

    public void exibirVendedores(List<Vendedor> vendedores) {
        if (vendedores.isEmpty()) {
            exibirMensagem("Nenhum vendedor encontrado.");
            return;
        }

        System.out.printf("%-12s %-30s%n", "CÓDIGO", "NOME");
        System.out.println("-------------------------------------------");

        for (Vendedor vendedor : vendedores) {
            System.out.printf("%-12s %-30s%n",
                    vendedor.getCodigo(),
                    vendedor.getNome());
        }
    }

    public void exibirVendaRegistrada(Venda venda) {
        exibirMensagem("Venda registrada com sucesso.");
        System.out.println("Cliente: " + venda.getCliente().getNome());
        System.out.println("Veículo: " + venda.getVeiculo().getPlaca()
                + " - " + venda.getVeiculo().getMarca()
                + " " + venda.getVeiculo().getModelo());
        System.out.println("Vendedor: " + venda.getVendedor().getNome());
        System.out.println("Valor: " + formatoMoeda.format(venda.getValor()));
        System.out.println("Data: " + venda.getData().format(formatoData));
    }

    /**
     * Exibe o histórico na ordem em que as vendas foram registradas.
     */
    public void exibirVendas(List<Venda> vendas) {
        if (vendas.isEmpty()) {
            exibirMensagem("Nenhuma venda registrada.");
            return;
        }

        System.out.printf("%-10s | %-22s | %-25s | %-20s | %16s%n",
                "DATA", "CLIENTE", "VEÍCULO", "VENDEDOR", "VALOR");
        System.out.println("-------------------------------------------------------------------------------------------------------");

        for (Venda venda : vendas) {
            String veiculo = venda.getVeiculo().getPlaca()
                    + " " + venda.getVeiculo().getModelo();

            System.out.printf("%-10s | %-22s | %-25s | %-20s | %16s%n",
                    venda.getData().format(formatoData),
                    limitar(venda.getCliente().getNome(), 22),
                    limitar(veiculo, 25),
                    limitar(venda.getVendedor().getNome(), 20),
                    formatoMoeda.format(venda.getValor()));
        }
    }

    private String limitar(String texto, int tamanhoMaximo) {
        if (texto.length() <= tamanhoMaximo) {
            return texto;
        }

        return texto.substring(0, tamanhoMaximo - 3) + "...";
    }

    /**
     * Mostra uma pergunta e devolve o texto digitado pelo usuário.
     */
    public String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    /**
     * Repete a leitura até que o usuário informe um número inteiro válido.
     */
    public int lerInteiro(String mensagem) {
        while (true) {
            String valorDigitado = lerTexto(mensagem);

            try {
                return Integer.parseInt(valorDigitado.trim());
            } catch (NumberFormatException erro) {
                exibirMensagem("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    /**
     * Lê um valor monetário e aceita tanto ponto quanto vírgula como separador decimal.
     */
    public BigDecimal lerDecimal(String mensagem) {
        while (true) {
            String valorDigitado = lerTexto(mensagem);

            try {
                return ConversorMonetario.converter(valorDigitado);
            } catch (NumberFormatException erro) {
                exibirMensagem("Valor inválido. Exemplos: 45000,00 ou 45.000,00");
            }
        }
    }

    public LocalDate lerData(String mensagem) {
        while (true) {
            String valorDigitado = lerTexto(mensagem).trim();

            try {
                return LocalDate.parse(valorDigitado, formatoData);
            } catch (DateTimeParseException erro) {
                exibirMensagem("Data inválida. Use o formato dd/MM/aaaa.");
            }
        }
    }

}
