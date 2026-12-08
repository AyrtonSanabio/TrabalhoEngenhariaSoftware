package br.com.f2a.concessionaria.repository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import br.com.f2a.concessionaria.model.Cliente;
import br.com.f2a.concessionaria.model.Veiculo;
import br.com.f2a.concessionaria.model.Venda;
import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.util.ConversorData;

/**
 * Grava o conteudo dos repositorios em arquivos .txt.
 *
 * E um salvamento basico: os dados continuam vivendo na memoria e os
 * arquivos sao uma copia legivel deles. A cada salvamento todos os arquivos
 * sao reescritos por inteiro, porque uma venda tambem muda o status do
 * veiculo sem passar pelo repositorio de veiculos.
 *
 * Formato: uma linha de cabecalho e um registro por linha, com os campos
 * separados por ponto e virgula. Assim o arquivo abre no Bloco de Notas e
 * tambem no Excel.
 */
public class ExportadorTxt {

    private static final String SEPARADOR = ";";

    private final Path pasta;
    private final VeiculoRepository veiculos;
    private final ClienteRepository clientes;
    private final VendedorRepository vendedores;
    private final VendaRepositorio vendas;

    public ExportadorTxt(Path pasta, VeiculoRepository veiculos, ClienteRepository clientes,
                         VendedorRepository vendedores, VendaRepositorio vendas) {
        this.pasta = pasta;
        this.veiculos = veiculos;
        this.clientes = clientes;
        this.vendedores = vendedores;
        this.vendas = vendas;
    }

    /**
     * Liga o exportador nos repositorios: todo salvar() passa a regravar os
     * arquivos.
     *
     * Nao grava nada na hora de ativar de proposito. Como os dados nao sao
     * lidos de volta, gravar ao abrir o sistema apagaria os arquivos da
     * execucao anterior antes de qualquer cadastro.
     */
    public void ativar() {
        veiculos.aoSalvar(this::exportarTudo);
        clientes.aoSalvar(this::exportarTudo);
        vendedores.aoSalvar(this::exportarTudo);
        vendas.aoSalvar(this::exportarTudo);
    }

    /**
     * Regrava todos os arquivos e devolve se deu certo.
     *
     * Falha ao gravar nao desfaz o cadastro, que ja esta na memoria; em vez
     * de lancar excecao, devolve a falha para o controller repassar a tela.
     */
    public ResultadoGravacao exportarTudo() {
        try {
            Files.createDirectories(pasta);
            gravar("veiculos.txt", linhasVeiculos());
            gravar("clientes.txt", linhasClientes());
            gravar("vendedores.txt", linhasVendedores());
            gravar("vendas.txt", linhasVendas());
            return ResultadoGravacao.SUCESSO;
        } catch (IOException erro) {
            // O console continua recebendo o detalhe tecnico para quem
            // estiver investigando; o usuario recebe o aviso pela tela.
            System.err.println("Nao foi possivel gravar os arquivos .txt: " + erro);
            return ResultadoGravacao.falha(String.valueOf(erro.getMessage()));
        }
    }

    private void gravar(String nomeArquivo, List<String> linhas) throws IOException {
        Files.write(pasta.resolve(nomeArquivo), linhas, StandardCharsets.UTF_8);
    }

    private List<String> linhasVeiculos() {
        List<String> linhas = new ArrayList<>();
        linhas.add(linha("Chassi", "Placa", "Marca", "Modelo", "Categoria", "Combustivel", "Cor",
                "Ano fabricacao", "Ano modelo", "Quilometragem", "Valor compra", "Valor venda",
                "Status", "Data entrada", "Observacao"));

        for (Veiculo v : veiculos.listarTodos()) {
            linhas.add(linha(v.getChassi(), v.getPlaca(), v.getMarca(), v.getModelo(),
                    v.getCategoria().getDescricao(), v.getCombustivel().getDescricao(), v.getCor(),
                    String.valueOf(v.getAnoFabricacao()), String.valueOf(v.getAnoModelo()),
                    String.valueOf(v.getQuilometragem()), valor(v.getValorCompra()),
                    valor(v.getValorVenda()), v.getStatus().getDescricao(),
                    ConversorData.formatar(v.getDataEntradaEstoque()), v.getObservacao()));
        }
        return linhas;
    }

    private List<String> linhasClientes() {
        List<String> linhas = new ArrayList<>();
        linhas.add(linha("Nome", "CPF", "Telefone", "E-mail"));

        for (Cliente c : clientes.listarTodos()) {
            linhas.add(linha(c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail()));
        }
        return linhas;
    }

    private List<String> linhasVendedores() {
        List<String> linhas = new ArrayList<>();
        linhas.add(linha("Codigo", "Nome", "CPF", "Telefone", "E-mail",
                "Salario fixo", "Comissao %", "Situacao", "Credencial"));

        for (Vendedor v : vendedores.listarTodos()) {
            // A credencial vai como hash PBKDF2 com salt (nunca a senha) e fica
            // na ultima coluna para arquivos antigos, sem ela, continuarem validos.
            linhas.add(linha(v.getCodigo(), v.getNome(), v.getCpf(), v.getTelefone(), v.getEmail(),
                    valor(v.getSalarioFixo()), valor(v.getComissaoPercentual()),
                    v.isAtivo() ? "Ativo" : "Inativo",
                    v.getCredencial() == null ? null : v.getCredencial().emTexto()));
        }
        return linhas;
    }

    private List<String> linhasVendas() {
        List<String> linhas = new ArrayList<>();
        linhas.add(linha("Data", "Chassi", "Veiculo", "CPF cliente", "Cliente",
                "Codigo vendedor", "Vendedor", "Valor", "Comissao"));

        for (Venda v : vendas.listarTodos()) {
            linhas.add(linha(ConversorData.formatar(v.getData()), v.getVeiculo().getChassi(),
                    v.getVeiculo().getMarca() + " " + v.getVeiculo().getModelo(),
                    v.getCliente().getCpf(), v.getCliente().getNome(),
                    v.getVendedor().getCodigo(), v.getVendedor().getNome(), valor(v.getValor()),
                    valor(v.getValorComissao())));
        }
        return linhas;
    }

    /** Junta os campos numa linha. Campo vazio vira texto vazio, nunca "null". */
    private static String linha(String... campos) {
        List<String> limpos = new ArrayList<>();
        for (String campo : campos) {
            // Um ";" ou quebra de linha dentro do texto bagunçaria as colunas.
            limpos.add(campo == null ? "" : campo.replace(SEPARADOR, ",").replaceAll("\\R", " "));
        }
        return String.join(SEPARADOR, limpos);
    }

    /** Valor no padrao brasileiro, com virgula: 120000,00. */
    private static String valor(BigDecimal numero) {
        return numero == null ? "" : numero.toPlainString().replace('.', ',');
    }
}
