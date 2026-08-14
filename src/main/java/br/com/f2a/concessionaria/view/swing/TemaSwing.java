package br.com.f2a.concessionaria.view.swing;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

final class TemaSwing {

    static final Color AZUL_ESCURO = new Color(16, 42, 67);
    static final Color AZUL_MEDIO = new Color(36, 59, 83);
    static final Color AMBAR = new Color(217, 142, 4);
    static final Color VERDE = new Color(42, 111, 104);
    static final Color FUNDO = new Color(246, 243, 235);
    static final Color CARTAO = Color.WHITE;
    static final Color TEXTO = new Color(36, 48, 58);
    static final Color TEXTO_SUAVE = new Color(103, 117, 128);
    static final Color BORDA = new Color(222, 218, 207);

    static final Font FONTE_TITULO = new Font("Georgia", Font.BOLD, 28);
    static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font FONTE_DESTAQUE = new Font("Segoe UI Semibold", Font.BOLD, 22);
    static final Font FONTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font FONTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);

    private TemaSwing() {
    }

    static JButton criarBotaoPrimario(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        botao.setForeground(Color.WHITE);
        botao.setBackground(AMBAR);
        botao.setFocusPainted(false);
        botao.setBorder(new EmptyBorder(11, 18, 11, 18));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return botao;
    }

    static JButton criarBotaoSecundario(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_NORMAL);
        botao.setForeground(AZUL_ESCURO);
        botao.setBackground(new Color(235, 239, 241));
        botao.setFocusPainted(false);
        botao.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 210, 216)),
                new EmptyBorder(8, 14, 8, 14)));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return botao;
    }

    static void configurarCampo(JTextField campo) {
        campo.setFont(FONTE_NORMAL);
        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(new CompoundBorder(
                new LineBorder(new Color(198, 205, 209)),
                new EmptyBorder(8, 10, 8, 10)));
    }

    static void configurarTabela(JTable tabela) {
        tabela.setFont(FONTE_NORMAL);
        tabela.setForeground(TEXTO);
        tabela.setBackground(Color.WHITE);
        tabela.setRowHeight(30);
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(new Color(232, 232, 228));
        tabela.setSelectionBackground(new Color(225, 235, 234));
        tabela.setSelectionForeground(TEXTO);
        tabela.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setBackground(AZUL_MEDIO);
        tabela.getTableHeader().setReorderingAllowed(false);
    }

    static void aplicarBordaCartao(JComponent componente) {
        componente.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDA),
                new EmptyBorder(18, 18, 18, 18)));
    }
}
