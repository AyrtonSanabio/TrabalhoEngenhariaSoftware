package br.com.f2a.concessionaria.util;

/**
 * Padroniza textos que servem de identificador, para que a comparacao nao
 * dependa de maiuscula, minuscula ou espaco sobrando.
 */
public final class NormalizadorTexto {

    private NormalizadorTexto() {
    }

    /**
     * Deixa o texto pronto para comparacao: sem espacos nas pontas, sem
     * espacos no meio e todo em maiusculas.
     */
    public static String normalizar(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.trim().replace(" ", "").toUpperCase();
    }

    /**
     * Compara dois textos ignorando maiusculas, minusculas e espacos.
     * Dois nulos sao considerados diferentes de proposito: dois veiculos sem
     * placa nao devem ser tratados como placa duplicada.
     */
    public static boolean saoIguais(String primeiro, String segundo) {
        String a = normalizar(primeiro);
        String b = normalizar(segundo);
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }

    /**
     * Diz se o texto esta nulo, vazio ou so com espacos.
     * Util para decidir se um campo opcional foi realmente preenchido.
     */
    public static boolean estaVazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
