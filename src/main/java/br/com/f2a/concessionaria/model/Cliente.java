package br.com.f2a.concessionaria.model;

public class Cliente {

    // Dados obrigatórios
    private String nome;
    private String cpf;

    // Dados opcionais
    private String telefone;
    private String email;


    /*
        Método construtor, bloco especial de código em POO que é executado de forma automática
        assim que é instanciado um novo objeto dessa classe.

        A principal função do método construtor é definir os valores iniciais dos atributos e preparar o objeto para uso.
    */

    public Cliente(String nome, String cpf){

        // Verifica se nenhum nome ou CPF foi informado ou se está vazio e contém apenas espaços

        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome é obrigatório.");
        }

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório.");
        }

        this.nome = nome.trim();
        this.cpf = cpf.trim();
    }


    // Funções getters 
    public String getNome(){
        return this.nome;
    }

    public String getCpf(){
        return this.cpf;
    }

    public String getTelefone(){
        return this.telefone;
    }

    public String getEmail(){
        return this.email;
    }

    // Funções Setters

    // Como telefone e email são opcionais, se não forem informados permanacem simplesmente como null
    public void setTelefone(String telefone){
        if(telefone == null || telefone.isBlank()){
            this.telefone = null;
            return;
        }

        this.telefone = telefone.trim();
    }

    public void setEmail(String email){
        if(email == null || email.isBlank()){
            this.email = null;
            return;
        }

        this.email = email.trim();
    }
}
