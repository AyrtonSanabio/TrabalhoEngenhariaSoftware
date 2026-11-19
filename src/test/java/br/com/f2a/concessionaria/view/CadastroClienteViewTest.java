package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.ResultadoGravacao;

class CadastroClienteViewTest {
    @Test
    void deveCadastrarPelaTelaEConsultarNoMesmoController() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ClienteController controller = new ClienteController(new ClienteRepository());
            CadastroClienteView cadastro = new CadastroClienteView(controller);
            ListaClientesView consulta = new ListaClientesView(controller);
            campo(cadastro, "nome").setText("Ana");
            campo(cadastro, "cpf").setText("123.456.789-00");
            campo(cadastro, "telefone").setText("31999999999");
            campo(cadastro, "email").setText("ana@example.com");
            botao(cadastro, "Cadastrar").doClick();
            assertEquals("Cliente cadastrado com sucesso!", mensagem(cadastro).getText());
            assertEquals("", campo(cadastro, "nome").getText());
            assertEquals("ana@example.com", controller.buscarClientePorCpf("12345678900").getEmail());
            consulta.prepararParaUso();
            JTable tabela = componentes(consulta).stream().filter(JTable.class::isInstance)
                    .map(JTable.class::cast).findFirst().orElseThrow();
            assertEquals(1, tabela.getRowCount());
            assertEquals("Ana", tabela.getValueAt(0, 0));
            JTextField busca = componentes(consulta).stream().filter(JTextField.class::isInstance)
                    .map(JTextField.class::cast).findFirst().orElseThrow();
            busca.setText("123.456.789-00");
            botao(consulta, "Buscar por CPF").doClick();
            assertEquals(1, tabela.getRowCount());
            busca.setText("00000000000");
            botao(consulta, "Buscar por CPF").doClick();
            assertEquals(0, tabela.getRowCount());
            assertTrue(componentes(consulta).stream().filter(JLabel.class::isInstance)
                    .map(JLabel.class::cast).anyMatch(l -> "Nenhum cliente encontrado.".equals(l.getText())));
            botao(consulta, "Listar todos").doClick();
            assertEquals(1, tabela.getRowCount());
        });
    }

    @Test
    void deveAvisarQuandoClienteFicaSoNaMemoria() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ClienteRepository repository = new ClienteRepository();
            repository.aoSalvar(() -> ResultadoGravacao.falha("Acesso negado"));
            ClienteController controller = new ClienteController(repository);
            CadastroClienteView view = new CadastroClienteView(controller);
            campo(view, "nome").setText("Ana");
            campo(view, "cpf").setText("12345678900");
            botao(view, "Cadastrar").doClick();
            String texto = mensagem(view).getText();
            assertFalse(texto.contains("sucesso"), texto);
            assertTrue(texto.contains("apenas na memória"), texto);
            assertTrue(texto.contains("perdido ao fechar"), texto);
            assertEquals(TemaVisual.VERMELHO_ERRO, mensagem(view).getForeground());
            assertNotNull(controller.buscarClientePorCpf("12345678900"));
        });
    }

    @Test
    void deveMostrarErrosPreservarCamposELimparSemSalvar() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ClienteController controller = new ClienteController(new ClienteRepository());
            controller.cadastrarCliente("Ana", "12345678900", null, null);
            CadastroClienteView view = new CadastroClienteView(controller);
            botao(view, "Cadastrar").doClick();
            assertEquals("Informe o nome.", mensagem(view).getText());
            campo(view, "nome").setText("Maria");
            botao(view, "Cadastrar").doClick();
            assertEquals("Informe o CPF.", mensagem(view).getText());
            campo(view, "cpf").setText("123.456.789-00");
            botao(view, "Cadastrar").doClick();
            assertEquals("CPF já cadastrado.", mensagem(view).getText());
            assertEquals("Maria", campo(view, "nome").getText());
            assertEquals("123.456.789-00", campo(view, "cpf").getText());
            assertEquals("Ana", controller.buscarClientePorCpf("12345678900").getNome());
            botao(view, "Limpar").doClick();
            assertEquals("", campo(view, "nome").getText());
            assertEquals("", campo(view, "cpf").getText());
            assertEquals(" ", mensagem(view).getText());
            assertEquals(1, controller.listarClientes().size());
        });
    }

    private static JTextField campo(Container raiz, String nome) {
        return componentes(raiz).stream().filter(c -> nome.equals(c.getName()))
                .map(JTextField.class::cast).findFirst().orElseThrow();
    }

    private static JLabel mensagem(Container raiz) {
        return componentes(raiz).stream().filter(c -> "mensagem".equals(c.getName()))
                .map(JLabel.class::cast).findFirst().orElseThrow();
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
