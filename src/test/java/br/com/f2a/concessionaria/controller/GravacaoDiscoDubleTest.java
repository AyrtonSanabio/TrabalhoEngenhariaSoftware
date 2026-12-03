package br.com.f2a.concessionaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import br.com.f2a.concessionaria.model.CategoriaVeiculo;
import br.com.f2a.concessionaria.model.Combustivel;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;
import br.com.f2a.concessionaria.repository.VeiculoRepository;
import br.com.f2a.concessionaria.view.VeiculoView;

/**
 * Dublê do disco, a dependencia escolhida no estudo dirigido (E27-28).
 *
 * Na aplicacao, todo salvar() do repositorio chama ExportadorTxt.exportarTudo,
 * que cria pastas e grava os .txt. Aqui o dublê ocupa esse lugar pelo
 * aoSalvar: nao toca no disco, conta as chamadas e devolve a resposta
 * programada (sucesso ou "disco indisponivel").
 */
class GravacaoDiscoDubleTest {

    /** Dublê da gravacao: devolve a resposta programada e conta as chamadas. */
    private static final class GravacaoDuble implements Supplier<ResultadoGravacao> {
        private final ResultadoGravacao resposta;
        private int chamadas;

        GravacaoDuble(ResultadoGravacao resposta) {
            this.resposta = resposta;
        }

        @Override
        public ResultadoGravacao get() {
            chamadas++;
            return resposta;
        }
    }

    @Test
    void cadastroComGravacaoBemSucedidaChamaODiscoUmaVez() {
        GravacaoDuble disco = new GravacaoDuble(ResultadoGravacao.SUCESSO);
        VeiculoController controller = controllerCom(disco);

        ResultadoGravacao resultado = cadastrar(controller, "CHA001");

        assertTrue(resultado.isGravado());
        assertEquals(1, disco.chamadas);
        assertEquals(1, controller.total());
    }

    @Test
    void falhaDoDiscoMantemOVeiculoNaMemoriaEDevolveOMotivo() {
        GravacaoDuble disco = new GravacaoDuble(ResultadoGravacao.falha("disco indisponível"));
        VeiculoController controller = controllerCom(disco);

        ResultadoGravacao resultado = cadastrar(controller, "CHA001");

        assertFalse(resultado.isGravado());
        assertEquals("disco indisponível", resultado.getMotivo());
        assertEquals(1, disco.chamadas);
        assertEquals("CHA001", controller.buscarPorChassi("CHA001").getChassi());
    }

    @Test
    void edicaoEExclusaoTambemPassamPeloDisco() {
        GravacaoDuble disco = new GravacaoDuble(ResultadoGravacao.SUCESSO);
        VeiculoController controller = controllerCom(disco);
        cadastrar(controller, "CHA001");

        controller.atualizarFormulario("CHA001", "Toyota", "Yaris", CategoriaVeiculo.HATCH,
                Combustivel.FLEX, "Azul", "2024", "2025", "70000", "90000", "", "10", "");
        controller.excluirVeiculo("CHA001");

        assertEquals(3, disco.chamadas);
        assertEquals(0, controller.total());
    }

    @Test
    void chassiDuplicadoNaoChegaAoDisco() {
        GravacaoDuble disco = new GravacaoDuble(ResultadoGravacao.SUCESSO);
        VeiculoController controller = controllerCom(disco);
        cadastrar(controller, "CHA001");

        try {
            cadastrar(controller, "CHA001");
        } catch (IllegalArgumentException esperado) {
            assertEquals("Chassi duplicado!", esperado.getMessage());
        }

        assertEquals(1, disco.chamadas);
    }

    @Test
    void telaMostraOAvisoCertoQuandoODiscoFalha() throws Exception {
        GravacaoDuble disco = new GravacaoDuble(ResultadoGravacao.falha("disco indisponível"));
        VeiculoController controller = controllerCom(disco);

        SwingUtilities.invokeAndWait(() -> {
            VeiculoView view = new VeiculoView(controller);
            preencher(view);

            botao(view, "Cadastrar").doClick();

            String mensagem = ((JLabel) campoDaTela(view, "rotuloMensagem")).getText();
            assertTrue(mensagem.contains("Veiculo cadastrado apenas na memória"), mensagem);
            assertTrue(mensagem.contains("não foi possível gravar o arquivo .txt"), mensagem);
        });
        assertEquals(1, disco.chamadas);
    }

    @Test
    void telaMostraSucessoQuandoODiscoGrava() throws Exception {
        GravacaoDuble disco = new GravacaoDuble(ResultadoGravacao.SUCESSO);
        VeiculoController controller = controllerCom(disco);

        SwingUtilities.invokeAndWait(() -> {
            VeiculoView view = new VeiculoView(controller);
            preencher(view);

            botao(view, "Cadastrar").doClick();

            assertEquals("Veiculo cadastrado!",
                    ((JLabel) campoDaTela(view, "rotuloMensagem")).getText());
        });
        assertEquals(1, disco.chamadas);
    }

    private static VeiculoController controllerCom(GravacaoDuble disco) {
        VeiculoRepository repositorio = new VeiculoRepository();
        repositorio.aoSalvar(disco);
        return new VeiculoController(repositorio);
    }

    private static ResultadoGravacao cadastrar(VeiculoController controller, String chassi) {
        return controller.cadastrarFormulario(chassi, "Toyota", "Corolla", CategoriaVeiculo.SEDA,
                Combustivel.FLEX, "Prata", "2024", "2025", "100000", "120000", "", "");
    }

    private static void preencher(VeiculoView view) {
        ((JTextField) campoDaTela(view, "campoChassi")).setText("CHA001");
        ((JTextField) campoDaTela(view, "campoMarca")).setText("Toyota");
        ((JTextField) campoDaTela(view, "campoModelo")).setText("Corolla");
        ((JTextField) campoDaTela(view, "campoCor")).setText("Prata");
        ((JTextField) campoDaTela(view, "campoAnoFabricacao")).setText("2024");
        ((JTextField) campoDaTela(view, "campoAnoModelo")).setText("2025");
        ((JTextField) campoDaTela(view, "campoValorCompra")).setText("100000");
        ((JTextField) campoDaTela(view, "campoValorVenda")).setText("120000");
    }

    private static Object campoDaTela(VeiculoView view, String nome) {
        try {
            Field campo = VeiculoView.class.getDeclaredField(nome);
            campo.setAccessible(true);
            return campo.get(view);
        } catch (ReflectiveOperationException erro) {
            throw new AssertionError("Campo da tela nao encontrado: " + nome, erro);
        }
    }

    private static JButton botao(Container raiz, String texto) {
        return componentes(raiz).stream().filter(JButton.class::isInstance)
                .map(JButton.class::cast).filter(b -> texto.equals(b.getText()))
                .findFirst().orElseThrow();
    }

    private static List<Component> componentes(Container raiz) {
        List<Component> resultado = new ArrayList<>();
        for (Component componente : raiz.getComponents()) {
            resultado.add(componente);
            if (componente instanceof Container filho) {
                resultado.addAll(componentes(filho));
            }
        }
        return resultado;
    }
}
