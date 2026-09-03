package br.com.f2a.concessionaria.util;

public class CpfNormalizado {
    
    public static String normalizar(String cpf){
        return cpf.trim()
        .replace(".", "")
        .replace("-", "")
        .replace(" ", "");
    }
}
