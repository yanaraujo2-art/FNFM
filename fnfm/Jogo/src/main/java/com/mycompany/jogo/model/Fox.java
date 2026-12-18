package com.mycompany.jogo.model;

import java.util.Random;

public class Fox {

    public enum Resultado { NADA, AVANCOU, CORRENDO, BLOQUEADO, JUMPSCARE }

    private static final Random RNG = new Random();

    private int nivelIA;
    private int estagio = 0;
    private boolean correndo = false;
    private int batidas = 0;

    public Fox(int nivelIA) {
        this.nivelIA = nivelIA;
    }

    public Resultado tick(boolean portaEsquerdaFechada, boolean olhandoCove) {

        if (nivelIA <= 0) return Resultado.NADA;

        if (correndo) {
            correndo = false;
            estagio = 0;
            return portaEsquerdaFechada ? Resultado.BLOQUEADO : Resultado.JUMPSCARE;
        }

        if (olhandoCove) return Resultado.NADA;

        if (RNG.nextInt(20) + 1 > nivelIA) return Resultado.NADA;

        if (estagio < 3) {
            estagio++;
            return Resultado.AVANCOU;
        }

        correndo = true;
        estagio = 4;
        return Resultado.CORRENDO;
    }

    public int getEstagio() { return estagio; }

    public boolean isCorrendo() { return correndo; }

    public int consumirBatida() {
        int dano = 1 + 5 * batidas;
        batidas++;
        return dano;
    }

    public String getMensagem(String local) {

        if (correndo && local.equals("CAM08")) {
            return "FOX ESTÁ CORRENDO PELO CORREDOR!";
        }
        if (!correndo && local.equals("CAM06")) {
            switch (estagio) {
                case 0: return "A cortina está fechada.";
                case 1: return "A cortina está entreaberta...";
                case 2: return "Fox está espiando!";
                case 3: return "Fox está pronto para correr!";
                case 4: return "Fox está correndo!";
            }
        }
        return null;
    }

    public void setNivelIA(int n) { this.nivelIA = Math.max(0, Math.min(20, n)); }
}