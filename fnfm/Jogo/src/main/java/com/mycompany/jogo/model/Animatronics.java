package com.mycompany.jogo.model;

import java.util.List;
import java.util.Random;

public class Animatronics {

    public enum Resultado { NADA, MOVEU, REPELIDO, JUMPSCARE }

    protected static final Random RNG = new Random();

    private final String nome;
    private final boolean ladoEsquerdo;
    protected final List<String> rota;
    protected int nivelIA;
    protected int posicao = 0;
    protected static final int TICKS_ATE_ATAQUE = 2;
    protected int ticksNaPorta = 0;
    protected int espera = 0;
    protected int chanceSairDaPorta = 35;

    public Animatronics(String nome, int nivelIA, boolean ladoEsquerdo, List<String> rota) {
        this.nome = nome;
        this.nivelIA = nivelIA;
        this.ladoEsquerdo = ladoEsquerdo;
        this.rota = rota;
    }

    public Resultado tick(boolean portaFechada) {

    boolean naPorta = (posicao == rota.size() - 1);

    if (naPorta) {
        if (portaFechada) {
            if (RNG.nextInt(100) < chanceSairDaPorta) {
                repelir();
                return Resultado.REPELIDO;
            }
            return Resultado.NADA;
        }

        ticksNaPorta++;
        return ticksNaPorta >= TICKS_ATE_ATAQUE
                ? Resultado.JUMPSCARE
                : Resultado.NADA;
    }

    if (espera > 0) {
        espera--;
        return Resultado.NADA;
    }

    if (nivelIA <= 0 || RNG.nextInt(20) + 1 > nivelIA) {
        return Resultado.NADA;
    }

    posicao++;
    ticksNaPorta = 0;
    return Resultado.MOVEU;
}

    protected void repelir() {
        posicao = Math.max(0, posicao - (1 + RNG.nextInt(5)));
        ticksNaPorta = 0;
        espera = RNG.nextInt(3);
    }

    public boolean isNaPorta() {
        return posicao == rota.size() - 1;
    }

    public String getNome()         { return nome; }
    public String getLocal()        { return rota.get(posicao); }
    public boolean isLadoEsquerdo() { return ladoEsquerdo; }
    public int getNivelIA()         { return nivelIA; }
    public void setNivelIA(int n)   { this.nivelIA = Math.max(0, Math.min(20, n)); }
}