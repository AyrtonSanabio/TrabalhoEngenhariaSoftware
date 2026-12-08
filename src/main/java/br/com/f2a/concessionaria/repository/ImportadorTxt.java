package br.com.f2a.concessionaria.repository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.model.CredencialVendedor;
import br.com.f2a.concessionaria.model.StatusVeiculo;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.util.ConversorData;

/**
 * Le os arquivos .txt gravados pelo ExportadorTxt e coloca os dados de volta
 * nos repositorios. E chamado uma vez, quando o sistema abre.
 *
 * As colunas seguem exatamente a ordem que o ExportadorTxt escreve. Linha com
 * problema e ignorada (com aviso no console) para um arquivo editado a mao
 * nao impedir o sistema de abrir.
 */
public class ImportadorTxt {

    private static final String SEPARADOR = ";";
    // Posicao da credencial em vendedores.txt (ultima coluna, opcional).
    private static final int COLUNA_CREDENCIAL = 8;

    private final Path pasta;
    private final VeiculoRepository veiculos;
    private final ClienteRepository clientes;
    private final VendedorRepository vendedores;
    private final VendaRepositorio vendas;

    public ImportadorTxt(Path pasta, VeiculoRepository veiculos, ClienteRepository clientes,
                         VendedorRepository vendedores, VendaRepositorio vendas) {
        this.pasta = pasta;
        this.veiculos = veiculos;
        this.clientes = clientes;
        this.vendedores = vendedores;
        this.vendas = vendas;
    }

    /**
     * Carrega tudo. A ordem importa: a venda aponta para veiculo, cliente e
     * vendedor, entao eles precisam ja estar nos repositorios.
     */
    public void carregarTudo() {
        List<Veiculo> vendidosNoArquivo = carregarVeiculos();
        carregarClientes();
        carregarVendedores();
        carregarVendas();

        // Veiculo marcado como vendido no arquivo, mas sem venda registrada
        // (por exemplo, a linha da venda foi apagada): continua vendido.
        for (Veiculo veiculo : vendidosNoArquivo) {
            if (veiculo.estaDisponivel()) {
                veiculo.marcarComoVendido();
            }
        }
    }

    /** Devolve os veiculos que estavam como vendidos no arquivo. */
    private List<Veiculo> carregarVeiculos() {
        List<Veiculo> vendidos = new ArrayList<>();
        for (String[] c : ler("veiculos.txt")) {
            try {
                Veiculo veiculo = new Veiculo(c[0], c[2], c[3],
                        porDescricao(CategoriaVeiculo.values(), c[4]),
                        porDescricao(Combustivel.values(), c[5]), c[6],
                        Integer.parseInt(c[7]), Integer.parseInt(c[8]),
                        numero(c[10]), numero(c[11]));
                veiculo.setPlaca(textoOpcional(c[1]));
                veiculo.setQuilometragem(Integer.parseInt(c[9]));
                veiculo.corrigirDataEntrada(ConversorData.converter(c[13], "Data entrada"));
                veiculo.setObservacao(textoOpcional(c[14]));

                // Vendido fica disponivel por enquanto: a propria Venda marca
                // como vendido ao ser carregada, e ela exige veiculo disponivel.
                StatusVeiculo status = porDescricao(StatusVeiculo.values(), c[12]);
                if (status == StatusVeiculo.RESERVADO) {
                    veiculo.reservar();
                } else if (status == StatusVeiculo.EM_MANUTENCAO) {
                    veiculo.enviarParaManutencao();
                } else if (status == StatusVeiculo.VENDIDO) {
                    vendidos.add(veiculo);
                }

                veiculos.salvar(veiculo);
            } catch (RuntimeException erro) {
                avisar("veiculos.txt", c, erro);
            }
        }
        return vendidos;
    }

    private void carregarClientes() {
        for (String[] c : ler("clientes.txt")) {
            try {
                Cliente cliente = new Cliente(c[0], c[1]);
                cliente.setTelefone(c[2]);
                cliente.setEmail(c[3]);
                clientes.salvar(cliente);
            } catch (RuntimeException erro) {
                avisar("clientes.txt", c, erro);
            }
        }
    }

    private void carregarVendedores() {
        for (String[] c : ler("vendedores.txt")) {
            try {
                Vendedor vendedor = new Vendedor(c[0], c[1], c[2]);
                vendedor.setTelefone(c[3]);
                vendedor.setEmail(c[4]);
                vendedor.setSalarioFixo(numero(c[5]));
                vendedor.setComissaoPercentual(numero(c[6]));
                if ("Inativo".equalsIgnoreCase(c[7].trim())) {
                    vendedor.inativar();
                }
                // Arquivo antigo nao tem a coluna 8: o vendedor entra sem senha.
                if (c.length > COLUNA_CREDENCIAL && !c[COLUNA_CREDENCIAL].isBlank()) {
                    try {
                        vendedor.restaurarCredencial(CredencialVendedor.deTexto(c[COLUNA_CREDENCIAL]));
                    } catch (IllegalArgumentException erro) {
                        // Falha fechada: credencial fora do formato (inclusive senha em
                        // texto puro digitada no arquivo) e descartada, sem ser exibida.
                        System.err.println("Credencial inválida para o vendedor " + vendedor.getCodigo()
                                + " em vendedores.txt: acesso à comissão bloqueado até definir nova senha.");
                    }
                }
                vendedores.salvar(vendedor);
            } catch (RuntimeException erro) {
                avisar("vendedores.txt", c, erro);
            }
        }
    }

    private void carregarVendas() {
        for (String[] c : ler("vendas.txt")) {
            try {
                Veiculo veiculo = exigir(veiculos.buscarPorChassi(c[1]), "veículo " + c[1]);
                Cliente cliente = exigir(clientes.buscarPorCpf(c[3]), "cliente " + c[3]);
                Vendedor vendedor = exigir(vendedores.buscarPorCodigo(c[5]), "vendedor " + c[5]);

                vendas.salvar(new Venda(cliente, veiculo, vendedor, numero(c[7]),
                        ConversorData.converter(c[0], "Data")));
            } catch (RuntimeException erro) {
                avisar("vendas.txt", c, erro);
            }
        }
    }

    /**
     * Le o arquivo e devolve as linhas ja separadas em colunas, sem o
     * cabecalho. Arquivo que nao existe vira lista vazia: e o caso da
     * primeira vez que o sistema roda.
     */
    private List<String[]> ler(String nomeArquivo) {
        Path arquivo = pasta.resolve(nomeArquivo);
        List<String[]> registros = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return registros;
        }

        try {
            List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            for (int i = 1; i < linhas.size(); i++) {
                if (!linhas.get(i).isBlank()) {
                    // O -1 mantem as colunas vazias do final (ex.: observacao).
                    registros.add(linhas.get(i).split(SEPARADOR, -1));
                }
            }
        } catch (IOException erro) {
            System.err.println("Nao foi possivel ler " + arquivo + ": " + erro.getMessage());
        }
        return registros;
    }

    /** Acha o valor do enum pela descricao gravada no arquivo (ex.: "Sedã"). */
    private static <E extends Enum<E>> E porDescricao(E[] valores, String texto) {
        for (E valor : valores) {
            if (descricaoDe(valor).equalsIgnoreCase(texto.trim())
                    || valor.name().equalsIgnoreCase(texto.trim())) {
                return valor;
            }
        }
        throw new IllegalArgumentException("Valor desconhecido: " + texto);
    }

    private static String descricaoDe(Enum<?> valor) {
        if (valor instanceof CategoriaVeiculo categoria) {
            return categoria.getDescricao();
        }
        if (valor instanceof Combustivel combustivel) {
            return combustivel.getDescricao();
        }
        return ((StatusVeiculo) valor).getDescricao();
    }

    /** Numero no formato gravado pelo exportador: 120000,00. */
    private static BigDecimal numero(String texto) {
        return new BigDecimal(texto.trim().replace(',', '.'));
    }

    private static String textoOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private static <T> T exigir(T valor, String descricao) {
        if (valor == null) {
            throw new IllegalArgumentException("Não encontrado: " + descricao);
        }
        return valor;
    }

    private static void avisar(String arquivo, String[] colunas, RuntimeException erro) {
        String[] visiveis = colunas.clone();
        // O aviso repete a linha inteira; a coluna da credencial nao entra no log.
        if ("vendedores.txt".equals(arquivo) && visiveis.length > COLUNA_CREDENCIAL
                && !visiveis[COLUNA_CREDENCIAL].isBlank()) {
            visiveis[COLUNA_CREDENCIAL] = "(protegida)";
        }
        System.err.println("Linha ignorada em " + arquivo + " (" + String.join(SEPARADOR, visiveis)
                + "): " + erro.getMessage());
    }
}
