package com.mycompany.jogo.model;

import java.util.HashSet;
import java.util.Set;

public class Historias {

    private static final Set<String> escolhas = new HashSet<>();

    public static void registrar(String destino) { escolhas.add(destino); }
    public static boolean escolheu(String destino) { return escolhas.contains(destino); }
    public static void reiniciar() { escolhas.clear(); }

    public static String exportar() { return String.join(",", escolhas); }

    public static void importar(String texto) {
        escolhas.clear();
        for (String e : texto.split(",")) if (!e.isEmpty()) escolhas.add(e);
    }

    public static Cena paraNoite(int noite) {
        switch (noite) {
            case 1: return chegada();
            case 3: return terceiraNoite();
            case 5: return ultimaNoite();
            default: return new Cena().narrar(null, "...");
        }
    }

    private static Cena chegada() {
        return new Cena()
            .narrar("rua.png", "Chovia muito na noite em que você chegou.")
            .fala(null, "Você", "vigia.png", "É aqui... o anúncio dizia \"vigia noturno, começo imediato\".")
            .narrar("porta.png", "A porta da pizzaria está entreaberta. Lá dentro, só escuridão.")
                .ponto("Empurrar a porta", 0.38, 0.25, 0.24, 0.55, "dentro")
                .ponto("Olhar pela janela", 0.70, 0.30, 0.18, 0.25, "janela")
            .marcar("janela")
            .narrar(null, "Pela janela embaçada, você jura ter visto algo se mexer.")
                .irPara("dentro")
            .marcar("dentro")
            .fala("salao.png", "Gerente", "gerente.png", "Ah! Você deve ser o novo vigia. Chegou cedo.")
            .fala(null, "Gerente", "gerente.png", "O trabalho é simples: fique no escritório e vigie as câmeras até as 6.")
                .escolha("Parece fácil.", "aceitou")
                .escolha("Por que o último vigia saiu?", "perguntou")
            .marcar("perguntou")
            .fala(null, "Gerente", "gerente.png", "...Ele pediu demissão. Só isso. Não pergunte de novo.")
                .irPara("escritorio")
            .marcar("aceitou")
            .fala(null, "Gerente", "gerente.png", "Ótimo. Gosto de gente que não faz perguntas.")
            .marcar("escritorio")
            .narrar("escritorio_dia.png", "Meia-noite. A primeira noite começa.")
            .irPara("FIM");
    }

    private static Cena terceiraNoite() {
        Cena c = new Cena()
            .narrar("escritorio_dia.png", "Antes do turno, você encontra uma gaveta trancada embaixo da mesa.")
                .ponto("Forçar a gaveta", 0.30, 0.55, 0.40, 0.25, "gaveta");

        if (Historias.escolheu("perguntou")) {
            c.marcar("gaveta")
             .narrar(null, "Dentro, um crachá antigo. O nome do vigia anterior está riscado.")
             .fala(null, "Você", "vigia.png", "Então foi por isso que o gerente ficou nervoso...");
        } else {
            c.marcar("gaveta")
             .narrar(null, "Dentro, só um crachá velho e um desenho de criança.")
             .fala(null, "Você", "vigia.png", "Estranho. Melhor não pensar nisso.");
        }
        return c;
    }

    private static Cena ultimaNoite() {
        return new Cena()
            .narrar("rua.png", "Última noite. A chuva parou.")
            .fala(null, "Você", "vigia.png", "Só mais uma. Depois disso, nunca mais volto aqui.");
    }
}