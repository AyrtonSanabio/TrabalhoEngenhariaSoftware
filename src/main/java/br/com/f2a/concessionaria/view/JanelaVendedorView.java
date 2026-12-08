package br.com.f2a.concessionaria.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Janela do modo vendedor, sem instanciar o menu administrativo. */
public final class JanelaVendedorView extends JFrame {

    public JanelaVendedorView(PainelVendedorView painel) {
        this(painel, null);
    }

    /**
     * @param aoSair o que fazer ao clicar em Sair (voltar ao login); nulo esconde o botao
     */
    public JanelaVendedorView(PainelVendedorView painel, Runnable aoSair) {
        super("F2A Tecnologia - Painel do vendedor");
        if (aoSair == null) {
            setContentPane(painel);
        } else {
            JPanel barra = new JPanel(new BorderLayout());
            barra.setBackground(TemaVisual.AZUL_MARCA);
            barra.setBorder(BorderFactory.createEmptyBorder(6, 24, 6, 16));
            JLabel identificacao = new JLabel("Área de vendedores");
            identificacao.setFont(TemaVisual.fonteNegrito(12));
            identificacao.setForeground(TemaVisual.BRANCO);
            barra.add(identificacao, BorderLayout.WEST);
            JButton sair = TemaVisual.botaoSecundario("Sair");
            sair.setName("sairVendedor");
            sair.addActionListener(e -> {
                painel.prepararParaUso();
                dispose();
                aoSair.run();
            });
            JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            direita.setOpaque(false);
            direita.add(sair);
            barra.add(direita, BorderLayout.EAST);

            JPanel conteudo = new JPanel(new BorderLayout());
            conteudo.add(barra, BorderLayout.NORTH);
            conteudo.add(painel, BorderLayout.CENTER);
            setContentPane(conteudo);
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
