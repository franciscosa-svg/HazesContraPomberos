package br.com.programandofodacci.hazescontrapomberos.models;

public class Zumbi {
    protected String nome; 
    protected int vida;

    public Zumbi() {
    }

    public Zumbi(String nome, int vida) {
        this.nome = nome;
        this.vida = vida;
    }
    
    
    
    //Getters
    public String getNome() {
        return nome;
    }
    public int getVida() {
        return vida;
    }
}
