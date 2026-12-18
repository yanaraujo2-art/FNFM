package com.mycompany.jogo.model;

import java.util.EnumSet;
import java.util.Set;

public class Inventario {

    public enum Item {
        PILHAS("Pilhas alcalinas", "Gasta 20% menos energia a noite toda.", 60),
        LANTERNA("Lanterna reserva", "Piscar a lanterna não gasta energia.", 40),
        MOLAS("Molas reforçadas", "As portas gastam só metade da energia.", 80);

        public final String nome, descricao;
        public final int preco;

        Item(String nome, String descricao, int preco) {
            this.nome = nome;
            this.descricao = descricao;
            this.preco = preco;
        }
    }

    public static final int DINHEIRO_INICIAL = 70;
    public static final int SALARIO_POR_HORA = 20;

    private static int dinheiro = DINHEIRO_INICIAL;
    private static final Set<Item> comprados = EnumSet.noneOf(Item.class);
    private static final Set<Item> ativos = EnumSet.noneOf(Item.class);

    public static boolean voltandoDaLoja;

    public static boolean uniforme = false;
    public static int noiteDaLoja;
    public static boolean[] estadoMundo = new boolean[4];

    public static int getDinheiro() { return dinheiro; }

    public static void restaurarDinheiro(int valor) { dinheiro = valor; }

    public static boolean possui(Item i) { return comprados.contains(i); }

    public static boolean ativo(Item i) { return ativos.contains(i); }

    public static boolean podeComprar(Item i) { return !comprados.contains(i) && dinheiro >= i.preco; }

    public static boolean comprar(Item i) {
        if (!podeComprar(i)) return false;
        dinheiro -= i.preco;
        comprados.add(i);
        return true;
    }

    public static void ativarParaNoite(boolean custom) {
        ativos.clear();
        if (custom) return;
        ativos.addAll(comprados);
        comprados.clear();
    }

    public static void receberPorHora() { dinheiro += SALARIO_POR_HORA + Progresso.bonusSalario(); }

    public static void reiniciar() {
        dinheiro = DINHEIRO_INICIAL + Progresso.bonusInicial();
        comprados.clear();
        ativos.clear();
        voltandoDaLoja = false;
        uniforme = false;
    }
}
