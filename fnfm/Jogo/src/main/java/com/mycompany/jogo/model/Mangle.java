package com.mycompany.jogo.model;

import java.util.Random;

public class Mangle {

    public enum Resultado { NADA, APARECEU, JUMPSCARE }

    private static final Random RNG = new Random();
    private static final int TICKS_ATE_ATAQUE = 3;
    private static final int PISCADAS_PARA_FUGIR = 6;

    private final String nome;
    private int nivelIA;
    private boolean naJanela = false;
    private int ticksNaJanela = 0;
    private int piscadasRestantes = 0;

    public Mangle(String nome, int nivelIA) {
        this.nome = nome;
        this.nivelIA = nivelIA;
    }

    public Resultado tick() {
        if (nivelIA <= 0) return Resultado.NADA;

        if (naJanela) {
            ticksNaJanela++;
            return ticksNaJanela >= TICKS_ATE_ATAQUE
                    ? Resultado.JUMPSCARE
                    : Resultado.NADA;
        }

        if (RNG.nextInt(20) + 1 > nivelIA) return Resultado.NADA;

        naJanela = true;
        ticksNaJanela = 0;
        piscadasRestantes = PISCADAS_PARA_FUGIR;
        return Resultado.APARECEU;
    }

    public boolean iluminar() {
        if (!naJanela) return false;

        piscadasRestantes--;
        if (piscadasRestantes > 0) return false;

        naJanela = false;
        ticksNaJanela = 0;
        return true;
    }

    public int getPiscadasRestantes() { return piscadasRestantes; }
    public boolean isNaJanela()       { return naJanela; }
    public String getNome()           { return nome; }

    public void setNivelIA(int n) { this.nivelIA = Math.max(0, Math.min(20, n)); }
}