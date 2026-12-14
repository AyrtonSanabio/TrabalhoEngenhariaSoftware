package br.com.f2a.concessionaria.view;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.swing.*;
import org.junit.jupiter.api.Test;

class DialogoPesquisaTest {
    @Test
    void filtroTrataMetacaracteresComoTextoEPodeSerLimpo() throws Exception {
        String escolhido = abrir(List.of("Zeca", "Ana (VIP)", "Beatriz"), d -> {
            JTextField busca = encontrar(d,JTextField.class);
            JTable tabela = encontrar(d,JTable.class);
            assertFalse(tabela.isCellEditable(0,0));
            busca.setText("(");
            assertEquals(1,tabela.getRowCount());
            assertEquals("Ana (VIP)",tabela.getValueAt(0,0));
            busca.setText("");assertEquals(3,tabela.getRowCount());
            busca.setText(" BEATRIZ ");assertEquals(1,tabela.getRowCount());
            d.getRootPane().getDefaultButton().doClick();
        });
        assertEquals("Beatriz",escolhido);
    }

    @Test
    void enterDepoisDaOrdenacaoRetornaItemOriginalCorreto() throws Exception {
        String escolhido=abrir(List.of("Zeca","Ana","Beatriz"), d -> {
            JTable t=encontrar(d,JTable.class);
            t.getRowSorter().toggleSortOrder(0);
            t.setRowSelectionInterval(0,0);
            t.getActionMap().get("escolher").actionPerformed(new ActionEvent(t,0,"escolher"));
        });
        assertEquals("Ana",escolhido);
    }

    @Test
    void duploCliqueConfirmaELinhaUnicaNaoFecha() throws Exception {
        String escolhido=abrir(List.of("Ana","Beatriz"), d -> {
            JTable t=encontrar(d,JTable.class);t.setRowSelectionInterval(1,1);
            t.dispatchEvent(new MouseEvent(t,MouseEvent.MOUSE_CLICKED,0,0,2,30,1,false));
            assertTrue(d.isDisplayable());
            t.dispatchEvent(new MouseEvent(t,MouseEvent.MOUSE_CLICKED,0,0,2,30,2,false));
        });
        assertEquals("Beatriz",escolhido);
    }

    @Test
    void pesquisaSemResultadoNaoEscolheItemEPermiteEscape() throws Exception {
        assertNull(abrir(List.of("Ana"),d -> {
            encontrar(d,JTextField.class).setText("inexistente");
            assertEquals(0,encontrar(d,JTable.class).getRowCount());
            d.getRootPane().getDefaultButton().doClick();assertTrue(d.isDisplayable());
            d.getRootPane().getActionMap().get("fechar").actionPerformed(new ActionEvent(d,0,"fechar"));
        }));
    }

    @Test
    void listaVaziaPodeSerCanceladaSemEscolha() throws Exception {
        assertNull(abrir(List.of(),d -> {
            assertEquals(0,encontrar(d,JTable.class).getRowCount());
            botao(d,"Cancelar").doClick();
        }));
    }

    private String abrir(List<String> itens,Consumer<JDialog> acao) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),"Pesquisa precisa de sessão gráfica");
        AtomicReference<String> resultado=new AtomicReference<>();
        AtomicReference<Throwable> falha=new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            SwingUtilities.invokeLater(() -> {
                JDialog dialogo=null;
                try {
                    dialogo=(JDialog)Arrays.stream(Window.getWindows())
                            .filter(w -> w instanceof JDialog d && "Pesquisa de teste".equals(d.getTitle()) && d.isShowing())
                            .findFirst().orElseThrow();
                    acao.accept(dialogo);
                } catch(Throwable e) { falha.set(e); }
                finally { if(dialogo!=null)dialogo.dispose(); }
            });
            resultado.set(DialogoPesquisa.escolher(new JPanel(),"Pesquisa de teste",new String[]{"Nome"},
                    itens,i -> new Object[]{i}));
        });
        if(falha.get()!=null)throw new AssertionError("Falha na interação da pesquisa",falha.get());
        return resultado.get();
    }

    private static <T extends Component> T encontrar(Container raiz,Class<T> tipo) {
        for(Component c:raiz.getComponents()) {
            if(tipo.isInstance(c))return tipo.cast(c);
            if(c instanceof Container filho){T r=procurar(filho,tipo);if(r!=null)return r;}
        }
        throw new AssertionError("Componente ausente: "+tipo.getSimpleName());
    }
    private static <T extends Component> T procurar(Container c,Class<T> tipo) {
        try{return encontrar(c,tipo);}catch(AssertionError e){return null;}
    }
    private static JButton botao(Container c,String texto) {
        for(Component item:c.getComponents()) {
            if(item instanceof JButton b && texto.equals(b.getText()))return b;
            if(item instanceof Container filho){JButton b=botao(filho,texto);if(b!=null)return b;}
        }
        return null;
    }
}
