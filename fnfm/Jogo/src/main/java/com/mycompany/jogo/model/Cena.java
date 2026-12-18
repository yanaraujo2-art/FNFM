package com.mycompany.jogo.model;

import java.util.ArrayList;
import java.util.List;

public class Cena {

    public static class Escolha {
        public final String texto, destino;
        Escolha(String texto, String destino) { this.texto = texto; this.destino = destino; }
    }

    public static class Ponto {
        public final String rotulo, destino;
        public final double x, y, w, h;
        Ponto(String rotulo, double x, double y, double w, double h, String destino) {
            this.rotulo = rotulo; this.x = x; this.y = y; this.w = w; this.h = h; this.destino = destino;
        }
    }

    public static class Fala {
        public String id, fundo, nome, retrato, texto, proxima;
        public final List<Escolha> escolhas = new ArrayList<>();
        public final List<Ponto> pontos = new ArrayList<>();
    }

    private final List<Fala> falas = new ArrayList<>();
    private String idPendente;

    public Cena marcar(String id) { idPendente = id; return this; }

    public Cena fala(String fundo, String nome, String retrato, String texto) {
        Fala f = new Fala();
        f.id = idPendente; idPendente = null;
        f.fundo = fundo; f.nome = nome; f.retrato = retrato; f.texto = texto;
        falas.add(f);
        return this;
    }

    public Cena narrar(String fundo, String texto) { return fala(fundo, null, null, texto); }

    public Cena escolha(String texto, String destino) {
        ultima().escolhas.add(new Escolha(texto, destino)); return this;
    }

    public Cena ponto(String rotulo, double x, double y, double w, double h, String destino) {
        ultima().pontos.add(new Ponto(rotulo, x, y, w, h, destino)); return this;
    }

    public Cena irPara(String destino) { ultima().proxima = destino; return this; }

    public List<Fala> getFalas() { return falas; }

    public int indiceDe(String id) {
        for (int i = 0; i < falas.size(); i++)
            if (id.equals(falas.get(i).id)) return i;
        return -1;
    }

    private Fala ultima() { return falas.get(falas.size() - 1); }
}