package br.com.f2a.concessionaria.view;

import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;

/** Janela do modo vendedor, sem instanciar o menu administrativo. */
public final class JanelaVendedorView extends JFrame {
    public JanelaVendedorView(PainelVendedorView painel) {
        super("F2A Tecnologia - Painel do vendedor");
        setContentPane(painel);
        setSize(1360, 900);
        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                painel.prepararParaUso();
            }
        });
    }
}
