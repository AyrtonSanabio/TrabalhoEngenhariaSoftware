package br.com.f2a.concessionaria.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CredencialVendedorTest {

    private static final String SENHA = "Carro#Azul2026";

    @Test
    void guardaSoHashPbkdf2ComSaltSemASenha() {
        CredencialVendedor credencial = CredencialVendedor.criar("V001", SENHA.toCharArray());
        String gravado = credencial.emTexto();

        assertTrue(gravado.startsWith("pbkdf2-sha256$600000$"), gravado);
        assertEquals(4, gravado.split("\\$").length);
        assertFalse(gravado.contains(SENHA));
        assertFalse(gravado.contains(";"), "nao pode quebrar as colunas do .txt");
    }

    @Test
    void mesmaSenhaGeraHashDiferenteporCausaDoSaltAleatorio() {
        String primeira = CredencialVendedor.criar("V001", SENHA.toCharArray()).emTexto();
        String segunda = CredencialVendedor.criar("V002", SENHA.toCharArray()).emTexto();

        assertNotEquals(primeira, segunda);
    }

    @Test
    void confereSoASenhaCerta() {
        CredencialVendedor credencial = CredencialVendedor.criar("V001", SENHA.toCharArray());

        assertTrue(credencial.confere(SENHA.toCharArray()));
        assertFalse(credencial.confere("carro#azul2026".toCharArray()));
        assertFalse(credencial.confere("outraSenha99".toCharArray()));
        assertFalse(credencial.confere(new char[0]));
        assertFalse(credencial.confere(null));
    }

    @Test
    void textoGravadoVoltaAConferirAposReler() {
        String gravado = CredencialVendedor.criar("V001", SENHA.toCharArray()).emTexto();

        CredencialVendedor relida = CredencialVendedor.deTexto(gravado);

        assertTrue(relida.confere(SENHA.toCharArray()));
        assertEquals(gravado, relida.emTexto());
    }

    @Test
    void naoAceitaSenhaIgualAoCodigoNemSenhaPadraoNemCurta() {
        assertRecusa("VEND2026", "vend2026", "igual ao código");
        assertRecusa("V001", "12345678", "fácil de adivinhar");
        assertRecusa("V001", "Senha123", "fácil de adivinhar");
        assertRecusa("V001", "aaaaaaaa", "fácil de adivinhar");
        assertRecusa("V001", "abc12", "pelo menos 8");
        assertRecusa("V001", "        ", "Informe a senha");
        assertThrows(IllegalArgumentException.class, () -> CredencialVendedor.criar("V001", null));
    }

    @Test
    void mensagemDeErroNuncaRepeteASenha() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> CredencialVendedor.criar("V001", "curta7".toCharArray()));

        assertFalse(erro.getMessage().contains("curta7"));
    }

    @Test
    void recusaSenhaEmTextoPuroOuFormatoAdulterado() {
        String valido = CredencialVendedor.criar("V001", SENHA.toCharArray()).emTexto();
        String[] partes = valido.split("\\$");

        for (String invalido : new String[]{
                SENHA,
                "",
                "pbkdf2-sha256$600000$salt",
                "md5$600000$" + partes[2] + "$" + partes[3],
                "pbkdf2-sha256$1000$" + partes[2] + "$" + partes[3],
                "pbkdf2-sha256$abc$" + partes[2] + "$" + partes[3],
                "pbkdf2-sha256$600000$@@@$" + partes[3]}) {
            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> CredencialVendedor.deTexto(invalido), invalido);
            assertFalse(erro.getMessage().contains(SENHA));
        }
        assertThrows(IllegalArgumentException.class, () -> CredencialVendedor.deTexto(null));
    }

    @Test
    void toStringNaoExpoeOHash() {
        CredencialVendedor credencial = CredencialVendedor.criar("V001", SENHA.toCharArray());
        String hash = credencial.emTexto().split("\\$")[3];

        assertFalse(credencial.toString().contains(hash));
    }

    @Test
    void vendedorSemSenhaNaoConfereNadaNemOProprioCodigo() {
        Vendedor antigo = new Vendedor("V001", "Carlos Souza", "98765432100");

        assertFalse(antigo.possuiSenha());
        assertNull(antigo.getCredencial());
        assertFalse(antigo.confereSenha("V001".toCharArray()));
        assertFalse(antigo.confereSenha(new char[0]));
    }

    @Test
    void vendedorComSenhaDefinidaConfere() {
        Vendedor vendedor = new Vendedor("V001", "Carlos Souza", "98765432100");

        vendedor.definirSenha(SENHA.toCharArray());

        assertTrue(vendedor.possuiSenha());
        assertTrue(vendedor.confereSenha(SENHA.toCharArray()));
        assertFalse(vendedor.confereSenha("V001".toCharArray()));
    }

    private static void assertRecusa(String codigo, String senha, String trechoMensagem) {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> CredencialVendedor.criar(codigo, senha.toCharArray()), senha);
        assertTrue(erro.getMessage().contains(trechoMensagem), erro.getMessage());
        if (!senha.isBlank()) {
            assertFalse(erro.getMessage().contains(senha));
        }
    }
}
