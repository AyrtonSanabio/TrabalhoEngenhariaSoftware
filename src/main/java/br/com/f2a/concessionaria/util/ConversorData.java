package br.com.f2a.concessionaria.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/**
 * Converte o texto digitado pelo usuario em data.
 *
 * Ficou no util pelo mesmo motivo do ConversorMonetario: a tela do historico
 * precisa disso agora e o resumo de vendas vai precisar depois.
 */
public final class ConversorData {

    /*
     * ResolverStyle.STRICT recusa datas que nao existem, como 31/02/2026.
     * Sem ele o Java "conserta" sozinho para 28/02 e o usuario nunca descobre
     * que digitou errado. O padrao uuuu (e nao yyyy) e exigido pelo modo
     * estrito para representar o ano.
     */
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /*
     * Exatamente dois digitos, barra, dois digitos, barra, quatro digitos.
     * O regex barra o formato (ex.: 1/2/2026 ou 2026-02-01) e o FORMATO
     * acima barra datas que nao existem (ex.: 31/02/2026).
     */
    private static final Pattern REGEX_DATA = Pattern.compile("^\\d{2}/\\d{2}/\\d{4}$");

    private ConversorData() {
    }

    /**
     * Converte um texto no formato dd/mm/aaaa.
     *
     * Devolve null quando o campo esta vazio, para quem chamar tratar isso
     * como "nao informado" em vez de erro.
     *
     * @param nomeDoCampo usado na mensagem de erro, por exemplo "Data inicial"
     */
    public static LocalDate converter(String texto, String nomeDoCampo) {
        if (NormalizadorTexto.estaVazio(texto)) {
            return null;
        }

        String limpo = texto.trim();
        if (!REGEX_DATA.matcher(limpo).matches()) {
            throw new IllegalArgumentException(
                    nomeDoCampo + ": use o formato dd/mm/aaaa.");
        }

        try {
            return LocalDate.parse(limpo, FORMATO);
        } catch (DateTimeParseException erro) {
            throw new IllegalArgumentException(
                    nomeDoCampo + ": data inválida. Use o formato dd/mm/aaaa.");
        }
    }

    /** Formata uma data para exibicao no formato dd/mm/aaaa. */
    public static String formatar(LocalDate data) {
        return data == null ? "" : data.format(FORMATO);
    }
}
