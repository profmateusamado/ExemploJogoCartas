package com.mycompany.exemplojogocartas;

public class Inimigo {
    String nome, sprite;
    int vida, dano;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSprite() {
        return sprite;
    }

    public void setSprite(String sprite) {
        this.sprite = sprite;
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }

    public int getDano() {
        return dano;
    }

    public void setDano(int dano) {
        this.dano = dano;
    }

    Inimigo(String nome, String sprite, int vida, int dano) {
        this.nome   = nome;
        this.sprite = sprite;
        this.vida   = vida;
        this.dano   = dano;
    }
}