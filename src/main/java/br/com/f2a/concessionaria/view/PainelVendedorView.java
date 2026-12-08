package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import javax.swing.JPanel;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.ConsultaComissaoVendedor;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;

/**
 * Pagina da area de vendedores, sem rotas para a administracao.
 *
 * Usa a mesma barra lateral e o mesmo estilo de telas do menu do
 * administrador. Cada tela e criada uma vez e so trazida para a frente.
 */
public final class PainelVendedorView extends JPanel {

    private final JPanel conteudo = new JPanel(new CardLayout());
    private final BarraLateral barra = new BarraLateral("ÁREA DE VENDAS");
    private final Map<String, Runnable> preparar = new LinkedHashMap<>();
    private final AcessoComissaoVendedorView comissao;
    private final VendaView venda;

    public PainelVendedorView(VeiculoController veiculos, ClienteController clientes,
            VendaController vendas) {
        this(veiculos, clientes, vendas, ConsultaComissaoVendedor.indisponivel());
    }

    public PainelVendedorView(VeiculoController veiculos, ClienteController clientes,
            VendaController vendas, ConsultaComissaoVendedor consultaComissao) {
        ListaVeiculosView estoque = new ListaVeiculosView(veiculos, false);
        ListaClientesView listaClientes = new ListaClientesView(clientes, false);
        CadastroClienteView cadastroCliente = new CadastroClienteView(clientes);
        HistoricoVendasView historico = new HistoricoVendasView(vendas);
        this.venda = new VendaView(vendas);
        this.comissao = new AcessoComissaoVendedorView(Objects.requireNonNull(consultaComissao));

        setName("painelVendedor");
        setLayout(new BorderLayout());
        setBackground(TemaVisual.FUNDO);

        barra.secao("OPERAÇÕES");
        area("carros", "Estoque de veículos", estoque, estoque::prepararParaUso);
        area("clientes", "Clientes", listaClientes, listaClientes::prepararParaUso);
        area("cadastro-cliente", "Cadastrar cliente", cadastroCliente, cadastroCliente::prepararParaUso);
        area("vendas", "Registrar venda", venda, venda::prepararParaUso);
        area("historico", "Histórico de vendas", historico, historico::prepararParaUso);
        barra.secao("MINHA ÁREA");
        area("comissao", "Minha comissão", comissao, () -> { });

        add(barra, BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);
        // Mesmo acabamento das telas do administrador (tabelas, campos, rolagem).
        TemaVisual.estilizarArvore(conteudo);
        prepararParaUso();
    }

    private void area(String chave, String titulo, JPanel tela, Runnable aoAbrir) {
        tela.setName("areaVendedor-" + chave);
        conteudo.add(tela, chave);
        preparar.put(chave, aoAbrir);
        barra.link(titulo, chave, "vendedor-" + chave, () -> abrir(chave));
    }

    /**
     * Mostra o botao Sair no rodape da barra lateral. Chamado pela janela, que
     * sabe fechar a si mesma e voltar ao login.
     */
    void mostrarSair(Runnable acao) {
        barra.sair("sairVendedor", acao);
    }

    private void abrir(String area) {
        // Trocar de tela apaga a consulta de comissao e o atendimento em andamento.
        limpar();
        preparar.getOrDefault(area, () -> { }).run();
        ((CardLayout) conteudo.getLayout()).show(conteudo, area);
        barra.selecionar(area);
    }

    private void limpar() {
        comissao.limpar();
        venda.limpar();
    }

    public void prepararParaUso() {
        abrir("carros");
    }

    @Override
    public void removeNotify() {
        limpar();
        super.removeNotify();
    }
}
