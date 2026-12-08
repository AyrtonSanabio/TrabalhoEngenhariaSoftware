package br.com.f2a.concessionaria.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Senha do vendedor guardada de forma segura.
 *
 * A senha em si nunca e guardada: so o resultado do PBKDF2 (HMAC-SHA256)
 * calculado com um salt aleatorio proprio de cada credencial. Para conferir,
 * o calculo e refeito com a senha digitada e comparado com o guardado.
 *
 * Formato gravado no banco e no .txt (texto unico, sem ";"):
 *   pbkdf2-sha256$ITERACOES$SALT_BASE64$HASH_BASE64
 * O numero de iteracoes vai junto para que ele possa subir no futuro sem
 * invalidar as senhas ja cadastradas.
 */
public final class CredencialVendedor {

    public static final int TAMANHO_MINIMO = 8;

    private static final String PREFIXO = "pbkdf2-sha256";
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    // Recomendacao atual da OWASP para PBKDF2-HMAC-SHA256.
    private static final int ITERACOES = 600_000;
    private static final int ITERACOES_MINIMAS = 100_000;
    private static final int ITERACOES_MAXIMAS = 10_000_000;
    private static final int BYTES_SALT = 16;
    private static final int BYTES_HASH = 32;

    private static final SecureRandom ALEATORIO = new SecureRandom();

    /*
     * Senhas que costumam ser usadas como "senha padrao" da loja ou que sao
     * as primeiras tentadas por quem quer adivinhar. Comparadas sem
     * diferenciar maiusculas.
     */
    private static final Set<String> SENHAS_PADRAO = Set.of(
            "12345678", "123456789", "1234567890", "87654321", "00000000",
            "senha123", "senha1234", "senha12345", "password", "password1",
            "mudar123", "trocar123", "alterar123", "primeiroacesso",
            "vendedor", "vendedor1", "vendedor123", "admin123", "administrador",
            "concessionaria", "f2a12345", "f2a2026", "qwerty123", "abc12345");

    private final int iteracoes;
    private final byte[] salt;
    private final byte[] hash;

    private CredencialVendedor(int iteracoes, byte[] salt, byte[] hash) {
        this.iteracoes = iteracoes;
        this.salt = salt;
        this.hash = hash;
    }

    /**
     * Cria a credencial a partir da senha escolhida.
     *
     * O array da senha nao e alterado aqui: quem chamou continua responsavel
     * por limpa-lo. As mensagens de erro nunca repetem a senha.
     */
    public static CredencialVendedor criar(String codigoVendedor, char[] senha) {
        validar(codigoVendedor, senha);
        byte[] salt = new byte[BYTES_SALT];
        ALEATORIO.nextBytes(salt);
        return new CredencialVendedor(ITERACOES, salt, derivar(senha, salt, ITERACOES));
    }

    /**
     * Reconstroi a credencial a partir do texto gravado. Recusa qualquer coisa
     * fora do formato, inclusive uma senha em texto puro colocada na coluna.
     */
    public static CredencialVendedor deTexto(String texto) {
        if (texto == null) {
            throw formatoInvalido();
        }
        String[] partes = texto.trim().split("\\$", -1);
        if (partes.length != 4 || !PREFIXO.equals(partes[0])) {
            throw formatoInvalido();
        }
        try {
            int iteracoes = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hash = Base64.getDecoder().decode(partes[3]);
            if (iteracoes < ITERACOES_MINIMAS || iteracoes > ITERACOES_MAXIMAS
                    || salt.length < BYTES_SALT || hash.length != BYTES_HASH) {
                throw formatoInvalido();
            }
            return new CredencialVendedor(iteracoes, salt, hash);
        } catch (IllegalArgumentException erro) {
            // NumberFormatException e erro de Base64 tambem caem aqui.
            throw formatoInvalido();
        }
    }

    /** Confere a senha digitada. Senha vazia ou nula nunca confere. */
    public boolean confere(char[] senha) {
        if (senha == null || senha.length == 0) {
            return false;
        }
        // Comparacao em tempo constante: nao revela quantos bytes acertaram.
        return MessageDigest.isEqual(hash, derivar(senha, salt, iteracoes));
    }

    /** Texto para gravar no banco ou no .txt. Contem so salt e hash. */
    public String emTexto() {
        Base64.Encoder base64 = Base64.getEncoder();
        return PREFIXO + "$" + iteracoes + "$" + base64.encodeToString(salt) + "$"
                + base64.encodeToString(hash);
    }

    /** Nunca mostra o hash: evita que ele vaze em logs ou depuracao. */
    @Override
    public String toString() {
        return "CredencialVendedor[protegida]";
    }

    private static void validar(String codigoVendedor, char[] senha) {
        if (senha == null || senha.length == 0 || apenasEspacos(senha)) {
            throw new IllegalArgumentException("Informe a senha.");
        }
        if (senha.length < TAMANHO_MINIMO) {
            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos " + TAMANHO_MINIMO + " caracteres.");
        }
        if (codigoVendedor != null && igualSemCaixa(senha, codigoVendedor.trim())) {
            throw new IllegalArgumentException("A senha não pode ser igual ao código ou ao nome de usuário.");
        }
        if (todosIguais(senha) || ehSenhaPadrao(senha)) {
            throw new IllegalArgumentException(
                    "Essa senha é fácil de adivinhar. Escolha uma senha pessoal.");
        }
    }

    private static boolean ehSenhaPadrao(char[] senha) {
        for (String padrao : SENHAS_PADRAO) {
            if (igualSemCaixa(senha, padrao)) {
                return true;
            }
        }
        return false;
    }

    private static boolean igualSemCaixa(char[] senha, String texto) {
        if (senha.length != texto.length()) {
            return false;
        }
        for (int i = 0; i < senha.length; i++) {
            if (Character.toLowerCase(senha[i]) != Character.toLowerCase(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean todosIguais(char[] senha) {
        for (char c : senha) {
            if (c != senha[0]) {
                return false;
            }
        }
        return true;
    }

    private static boolean apenasEspacos(char[] senha) {
        for (char c : senha) {
            if (!Character.isWhitespace(c)) {
                return false;
            }
        }
        return true;
    }

    private static byte[] derivar(char[] senha, byte[] salt, int iteracoes) {
        PBEKeySpec especificacao = new PBEKeySpec(senha, salt, iteracoes, BYTES_HASH * 8);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacao).getEncoded();
        } catch (GeneralSecurityException erro) {
            throw new IllegalStateException("Algoritmo de senha indisponível: " + ALGORITMO, erro);
        } finally {
            // O PBEKeySpec guarda uma copia da senha; apaga antes de descartar.
            especificacao.clearPassword();
        }
    }

    private static IllegalArgumentException formatoInvalido() {
        return new IllegalArgumentException("Credencial armazenada em formato inválido.");
    }
}
