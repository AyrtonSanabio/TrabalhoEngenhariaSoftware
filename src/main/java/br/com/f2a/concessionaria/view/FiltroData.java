package br.com.f2a.concessionaria.view;

import java.awt.Toolkit;
import java.util.regex.Pattern;

import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Faz um campo de texto aceitar apenas o formato dd/mm/aaaa enquanto o
 * usuario digita.
 *
 * Qualquer tecla que deixaria o texto fora do formato e recusada (com um
 * bipe). As barras sao colocadas sozinhas: digitar 01022026 vira 01/02/2026.
 * A validacao final (data existente, campo completo) continua no
 * ConversorData.
 */
public final class FiltroData extends DocumentFilter {

    /*
     * Aceita a data "pela metade", do jeito que ela fica durante a digitacao:
     * "0", "01", "01/", "01/0", "01/02/", "01/02/202" e assim por diante.
     */
    private static final Pattern REGEX_PARCIAL =
            Pattern.compile("^(\\d{0,2}|\\d{2}/\\d{0,2}|\\d{2}/\\d{2}/\\d{0,4})$");

    private FiltroData() {
    }

    /** Liga o filtro no campo informado. */
    public static void aplicar(JTextField campo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroData());
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attrs)
            throws BadLocationException {
        replace(fb, offset, 0, texto, attrs);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String texto, AttributeSet attrs)
            throws BadLocationException {
        String novo = texto == null ? "" : texto;
        String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
        String antes = atual.substring(0, offset);
        String depois = atual.substring(offset + length);

        if (REGEX_PARCIAL.matcher(antes + novo + depois).matches()) {
            super.replace(fb, offset, length, novo, attrs);
            return;
        }

        // Digitou o terceiro ou o quinto numero sem a barra: coloca a barra.
        if (depois.isEmpty() && REGEX_PARCIAL.matcher(antes + "/" + novo).matches()) {
            super.replace(fb, offset, length, "/" + novo, attrs);
            return;
        }

        Toolkit.getDefaultToolkit().beep();
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
        String resultado = atual.substring(0, offset) + atual.substring(offset + length);

        // Impede apagar uma barra do meio e deixar algo como "0102/2026".
        if (REGEX_PARCIAL.matcher(resultado).matches()) {
            super.remove(fb, offset, length);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }
}
