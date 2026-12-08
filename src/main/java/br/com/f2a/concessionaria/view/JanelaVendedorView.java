package br.com.f2a.concessionaria.view;

import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;

/** Janela do modo vendedor, sem instanciar o menu administrativo. */
public final class JanelaVendedorView extends JFrame {

    public JanelaVendedorView(PainelVendedorView painel) {
        this(painel, null);
    }

    /**
     * @param aoSair o que fazer ao clicar em Sair (voltar ao login); nulo esconde o botao
     */
    public JanelaVendedorView(PainelVendedorView painel, Runnable aoSair) {
        super("F2A Tecnologia - Área de vendedores");
        setContentPane(painel);
        if (aoSair != null) {
            painel.mostrarSair(() -> {
                painel.prepararParaUso();
                dispose();
                aoSair.run();
            });
        }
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
