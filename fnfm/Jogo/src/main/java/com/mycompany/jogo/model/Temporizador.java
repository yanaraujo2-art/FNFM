package com.mycompany.jogo.model;

import java.util.Random;

public class Temporizador {

    private static final Random RNG = new Random();

    private final double baseSegundos;
    private final double variacao;
    private double restante;

    public Temporizador(double baseSegundos, double variacao) {
        this.baseSegundos = baseSegundos;
        this.variacao = variacao;
        sortear();
    }

    public boolean tick(double dt) {
        restante -= dt;
        if (restante > 0) return false;
        sortear();
        return true;
    }

    private void sortear() {
        double fator = 1 + (RNG.nextDouble() * 2 - 1) * variacao;
        restante = baseSegundos * fator;
    }
}