
package com.mycompany.exemplojogocartas;

public class Carta {
    String nome, cor, icone;
    int custo, dano, cura;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getIcone() {
        return icone;
    }

    public void setIcone(String icone) {
        this.icone = icone;
    }

    public int getCusto() {
        return custo;
    }

    public void setCusto(int custo) {
        this.custo = custo;
    }

    public int getDano() {
        return dano;
    }

    public void setDano(int dano) {
        this.dano = dano;
    }

    public int getCura() {
        return cura;
    }

    public void setCura(int cura) {
        this.cura = cura;
    }

    Carta(String nome, int custo, int dano, int cura, String cor, String icone) {
        this.nome  = nome;
        this.custo = custo;
        this.dano  = dano;
        this.cura  = cura;
        this.cor   = cor;
        this.icone = icone;
    }
}