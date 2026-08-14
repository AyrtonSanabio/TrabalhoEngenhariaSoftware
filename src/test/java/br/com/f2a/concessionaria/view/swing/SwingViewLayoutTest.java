package br.com.f2a.concessionaria.view.swing;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingViewLayoutTest {

    @Test
    void deveManterTodosOsComponentesDaBuscaVisiveisNaLarguraMinima() {
        JPanel barra = SwingView.criarBarraBuscaResponsiva(
                new JLabel("Código:"),
                new JTextField(),
                new JButton("Buscar código"));

        barra.setSize(392, 38);
        barra.doLayout();

        for (Component componente : barra.getComponents()) {
            assertTrue(componente.getWidth() > 0);
            assertTrue(componente.getHeight() > 0);
            assertTrue(componente.getX() >= 0);
            assertTrue(componente.getY() >= 0);
            assertTrue(componente.getX() + componente.getWidth() <= barra.getWidth());
            assertTrue(componente.getY() + componente.getHeight() <= barra.getHeight());
        }
    }
}
