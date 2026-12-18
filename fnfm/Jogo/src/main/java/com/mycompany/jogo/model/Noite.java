package com.mycompany.jogo.model;

public class Noite {

    public static final int TOTAL_NOITES = 5;

    private static int noiteAtual = 1;

    private static boolean custom = false;
    private static final int[] niveisCustom = new int[5];

    private static final int[][] NIVEIS = {
        {  4,     3,    0,     0,   0 },
        {  6,     4,    0,     2,   0 },
        {  8,     6,    3,     3,   2 },
        {  10,    8,    5,     4,   4 },
        { 12,    10,    8,     8,   8 },
    };

    private static final int BONNIE = 0, CHICA = 1, FREDDY = 2, FOX = 3, MANGLE = 4;

    private static int nivel(int personagem) {
        if (custom) return niveisCustom[personagem];
        return NIVEIS[noiteAtual - 1][personagem];
    }

    public static int bonnie() { return nivel(BONNIE); }
    public static int chica()  { return nivel(CHICA); }
    public static int freddy() { return nivel(FREDDY); }
    public static int fox()    { return nivel(FOX); }
    public static int mangle() { return nivel(MANGLE); }

    public static String telaAntesDaNoite() {
        if (custom) return "game";
        return "mundo";
    }

    public static int getNoiteAtual() { return noiteAtual; }

    public static boolean isUltimaNoite() { return noiteAtual >= TOTAL_NOITES; }

  public static void avancar() {
    if (noiteAtual < TOTAL_NOITES) noiteAtual++;
    Inventario.uniforme = false;
}

    public static void reiniciar() {
        noiteAtual = 1;
        custom = false;
        Historias.reiniciar();
        Inventario.reiniciar();
    }

    public static void continuar(int noite) {
        noiteAtual = Math.max(1, Math.min(TOTAL_NOITES, noite));
    }

    public static boolean isCustom() { return custom; }

    public static void iniciarCustom(int bonnie, int chica, int freddy, int fox, int mangle) {
        niveisCustom[BONNIE] = limitar(bonnie);
        niveisCustom[CHICA]  = limitar(chica);
        niveisCustom[FREDDY] = limitar(freddy);
        niveisCustom[FOX]    = limitar(fox);
        niveisCustom[MANGLE] = limitar(mangle);
        custom = true;
    }

    private static int limitar(int n) {
        return Math.max(0, Math.min(20, n));
    }
}