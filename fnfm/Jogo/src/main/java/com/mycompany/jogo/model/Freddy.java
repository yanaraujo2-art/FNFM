package com.mycompany.jogo.model;

import java.util.List;

public class Freddy extends Animatronics {

    public Freddy(int nivelIA, List<String> rota) {
        super("Freddy", nivelIA, false, rota);
    }

    public Resultado tick(boolean portaFechada, boolean observado, boolean monitorAberto) {

        if (isNaPorta()) {
            if (portaFechada) {
                repelir();
                return Resultado.REPELIDO;
            }

            if (monitorAberto) return Resultado.NADA;

            ticksNaPorta++;
            return ticksNaPorta >= TICKS_ATE_ATAQUE
                    ? Resultado.JUMPSCARE
                    : Resultado.NADA;
        }

        if (observado) return Resultado.NADA;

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
}