package com.mycompany.jogo.model;

import java.util.ArrayList;
import java.util.List;

public class MapaMundo {

    public static final int T = 8;

    public static final char VAZIO = ' ';
    public static final char PAREDE = '#';
    public static final char CHAO = '.';
    public static final char PALCO = 'p';
    public static final char ESCRITORIO = 'o';
    public static final char CASA = 'c';
    public static final char CALCADA = 'k';
    public static final char RUA = 'r';
    public static final char FESTA = 'f';
    public static final char LOJA = 'l';
    public static final char JANELA = 'j';
    public static final char BECO = 'b';
    public static final char PALCO_FOX = 'm';

    public static class Objeto {
        public final String id, tipo;
        public final double x, y, w, h;
        public boolean solido, interativo, fundo;
        public String rotulo = "";

        Objeto(String id, String tipo, double x, double y, double w, double h) {
            this.id = id;
            this.tipo = tipo;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }

    public static class Sala {
        public final String nome, rotulo;
        public final int x0, y0, x1, y1;

        Sala(String nome, String rotulo, int x0, int y0, int x1, int y1) {
            this.nome = nome;
            this.rotulo = rotulo;
            this.x0 = x0;
            this.y0 = y0;
            this.x1 = x1;
            this.y1 = y1;
        }

        public boolean contem(double px, double py) {
            int tx = (int) Math.floor(px / T), ty = (int) Math.floor(py / T);
            return tx >= x0 && tx <= x1 && ty >= y0 && ty <= y1;
        }

        public double centroX() { return (x0 + x1 + 1) * T / 2.0; }
        public double centroY() { return (y0 + y1 + 1) * T / 2.0; }
    }

    public final String tema;
    public final String nome;
    public final int w, h;
    public double spawnX, spawnY;

    private final char[][] t;
    private final List<Objeto> objetos = new ArrayList<>();
    private final List<Sala> salas = new ArrayList<>();

    private MapaMundo(String tema, String nome, int w, int h) {
        this.tema = tema;
        this.nome = nome;
        this.w = w;
        this.h = h;
        this.t = new char[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) t[y][x] = VAZIO;
    }

    public List<Objeto> getObjetos() { return objetos; }
    public List<Sala> getSalas() { return salas; }

    public Objeto objeto(String id) {
        for (Objeto o : objetos) if (o.id.equals(id)) return o;
        return null;
    }

    public char tile(int tx, int ty) {
        if (tx < 0 || ty < 0 || tx >= w || ty >= h) return VAZIO;
        return t[ty][tx];
    }

    public boolean solidoTile(int tx, int ty) {
        char c = tile(tx, ty);
        return c == VAZIO || c == PAREDE || c == JANELA;
    }

    public boolean colide(double x, double y, double bw, double bh) {
        int x0 = (int) Math.floor(x / T), x1 = (int) Math.floor((x + bw - 0.001) / T);
        int y0 = (int) Math.floor(y / T), y1 = (int) Math.floor((y + bh - 0.001) / T);
        for (int ty = y0; ty <= y1; ty++)
            for (int tx = x0; tx <= x1; tx++)
                if (solidoTile(tx, ty)) return true;
        for (Objeto o : objetos)
            if (o.solido && x < o.x + o.w && x + bw > o.x && y < o.y + o.h && y + bh > o.y)
                return true;
        return false;
    }

    public Objeto interativoPerto(double bx, double by, double bw, double bh, double alcance) {
        Objeto melhor = null;
        double menor = Double.MAX_VALUE;
        for (Objeto o : objetos) {
            if (!o.interativo) continue;
            double dx = Math.max(Math.max(o.x - (bx + bw), bx - (o.x + o.w)), 0);
            double dy = Math.max(Math.max(o.y - (by + bh), by - (o.y + o.h)), 0);
            double d = Math.hypot(dx, dy);
            if (d <= alcance && d < menor) {
                melhor = o;
                menor = d;
            }
        }
        return melhor;
    }

    public void remover(String id) {
        objetos.removeIf(o -> o.id.equals(id));
    }

    public Sala salaEm(double px, double py) {
        for (Sala s : salas) if (s.contem(px, py)) return s;
        return null;
    }

    private void carvar(int x0, int y0, int x1, int y1, char piso) {
        for (int y = Math.max(0, y0); y <= Math.min(h - 1, y1); y++)
            for (int x = Math.max(0, x0); x <= Math.min(w - 1, x1); x++) t[y][x] = piso;
    }

    private void parede(int x0, int y0, int x1, int y1) {
        carvar(x0, y0, x1, y1, PAREDE);
    }

    private void emparedar() {
        boolean[][] vira = new boolean[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                if (t[y][x] != VAZIO) continue;
                for (int dy = -1; dy <= 1; dy++)
                    for (int dx = -1; dx <= 1; dx++) {
                        char c = tile(x + dx, y + dy);
                        if (c != VAZIO && c != PAREDE && c != JANELA) vira[y][x] = true;
                    }
            }
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) if (vira[y][x]) t[y][x] = PAREDE;
    }

    private void sala(String nome, String rotulo, int cx, int cy, int sw, int sh, char piso) {
        int x0 = cx - sw / 2, y0 = cy - sh / 2;
        int x1 = x0 + sw - 1, y1 = y0 + sh - 1;
        carvar(x0, y0, x1, y1, piso);
        salas.add(new Sala(nome, rotulo, x0, y0, x1, y1));
    }

    private Objeto add(String id, String tipo, double x, double y, double ow, double oh,
                       boolean solido, String rotulo) {
        Objeto o = new Objeto(id, tipo, x, y, ow, oh);
        o.solido = solido;
        o.interativo = rotulo != null;
        o.rotulo = rotulo == null ? "" : rotulo;
        objetos.add(o);
        return o;
    }

    private void fundo(String tipo, double x, double y, double ow, double oh) {
        add("", tipo, x, y, ow, oh, false, null).fundo = true;
    }

    public static MapaMundo casa() { return casa(0); }

    public static MapaMundo casa(int noite) {
        MapaMundo m = new MapaMundo("casa", "CASA", 20, 12);
        m.parede(0, 1, 19, 2);
        m.carvar(1, 3, 18, 10, CASA);
        m.emparedar();
        m.spawnX = 4 * T;
        m.spawnY = 6 * T;

        m.fundo("tapete", 6 * T, 6 * T, 8 * T, 4 * T);
        m.fundo("janela", 12 * T, 1 * T, 3 * T, 2 * T);
        m.fundo("janela", 4 * T, 1 * T, 3 * T, 2 * T);
        m.add("cama", "cama", 2 * T, 3 * T, 3 * T, 2 * T, true, "Cama");
        m.add("guarda_roupa", "guarda_roupa", 1 * T, 5 * T + 4, 10, 18, true, "Guarda-roupa");
        m.add("remedios", "criado_mudo", 5 * T + 2, 3 * T, 10, 10, true, "Remédios");
        m.add("telefone", "telefone", 12 * T, 3 * T, 10, 10, true, "Telefone");
        m.add("anuncio", "mesa", 8 * T, 4 * T, 3 * T, 2 * T, true, "Mesa");
        m.add("tv", "tv", 14 * T + 4, 3 * T, 3 * T, 2 * T, true, "Televisão");
        m.add("", "sofa", 14 * T + 4, 7 * T, 3 * T, T + 4, true, null);
        m.add("casa_saida", "porta", 16 * T, 11 * T, 2 * T, T, true, "Porta (sair)");
        m.add("cachorro", "cachorro", 10 * T, 7 * T, 12, 7, true, "Toddy");
        return m;
    }

    public static MapaMundo rua(int noite) {
        MapaMundo m = new MapaMundo("rua", "RUA", 72, 12);
        m.parede(0, 0, 71, 3);
        m.carvar(1, 4, 70, 6, CALCADA);
        m.carvar(1, 7, 70, 10, RUA);
        m.emparedar();
        m.spawnX = 5 * T + 5;
        m.spawnY = 5 * T;

        m.fundo("fachada_casa", 0, 0, 14 * T, 4 * T);
        m.add("casa_porta", "casa_porta", 5 * T, 2 * T, 2 * T, 2 * T, true, "Sua casa (entrar)");

        m.fundo("fachada_loja", 31 * T, 0, 11 * T, 4 * T);
        m.fundo("placa_loja", 32 * T, 3, 9 * T, 9);
        m.add("loja_porta", "loja_porta", 35 * T + 4, 2 * T, 2 * T, 2 * T, true, "Loja (entrar)");

        m.fundo("beco_vis", 42 * T, 0, 8 * T, 4 * T);
        m.add("beco_entrada", "vazio", 44 * T, 3 * T, 4 * T, T, true, "Beco (entrar)");

        m.fundo("fachada_pizzaria", 50 * T, 0, 16 * T, 4 * T);
        m.fundo("placa", 52 * T, 2, 12 * T, 10);
        m.add("pizzaria_porta", "pizzaria_porta", 57 * T, 2 * T, 2 * T, 2 * T, true, "Pizzaria (entrar)");
        if (noite <= 2)
            m.add("gerente", "gerente", 60 * T + 2, 4 * T - 3, 5, 8, true, "Gerente");
        if (noite == 3)
            m.add("bilhete", "bilhete", 57 * T + 5, 2 * T + 4, 5, 6, false, "Bilhete na porta");

        m.add("", "poste", 18 * T + 3, 3 * T, 2, 3 * T, false, null);
        m.add("", "poste", 28 * T + 3, 3 * T, 2, 3 * T, false, null);
        m.add("", "poste", 67 * T + 3, 3 * T, 2, 3 * T, false, null);
        m.add("carro", "carro", 22 * T, 8 * T, 4 * T, 2 * T - 2, true, "Carro");
        return m;
    }

    public static MapaMundo beco(int noite) {
        MapaMundo m = new MapaMundo("beco", "BECO", 12, 17);
        m.parede(0, 0, 11, 16);
        m.carvar(2, 2, 9, 15, BECO);
        m.spawnX = 6 * T - 3;
        m.spawnY = 14 * T;

        m.add("beco_saida", "vazio", 3 * T, 16 * T, 6 * T, T, true, "Rua (sair)");
        m.fundo("grade", 2 * T, 0, 8 * T, 2 * T);
        m.fundo("grafite", 0, 7 * T, 2 * T, 3 * T);
        m.fundo("poca", 4 * T, 10 * T, 3 * T, 6);
        m.fundo("poca", 6 * T + 4, 13 * T, 2 * T, 5);
        m.fundo("papel", 3 * T + 2, 7 * T, 5, 3);
        m.fundo("papel", 7 * T, 11 * T + 3, 4, 3);
        m.fundo("lata", 5 * T + 5, 6 * T + 2, 3, 2);
        m.fundo("caixa_pizza", 6 * T, 4 * T + 4, 9, 4);
        m.fundo("lampada", 9 * T + 5, 6 * T + 1, 6, 3);

        m.add("cacamba", "cacamba", 2 * T, 2 * T + 2, 3 * T + 4, 2 * T, true, "Caçamba");
        m.add("lixeira", "lixeira", 8 * T + 2, 2 * T + 2, 8, 10, true, "Lixeira");
        m.add("", "lixeira", 8 * T + 2, 4 * T, 8, 10, true, null);
        m.add("", "lixeira_caida", 2 * T, 9 * T, 11, 7, true, null);
        m.add("", "saco_lixo", 5 * T + 6, 2 * T + 4, 8, 7, true, null);
        m.add("", "saco_lixo", 2 * T + 1, 5 * T, 9, 7, true, null);
        m.add("", "saco_lixo", 3 * T + 3, 5 * T + 5, 7, 6, true, null);
        m.add("", "caixa", 8 * T + 4, 12 * T, T + 4, T + 2, true, null);
        m.add("", "caixa", 8 * T + 7, 11 * T - 1, T, T, true, null);

        m.add("porta_fundos", "porta_fundos", 10 * T, 7 * T, 4, 2 * T, true, "Porta dos fundos");
        if (noite == 4) m.add("gato", "gato_morto", 5 * T, 8 * T + 2, 16, 6, false, "???");
        return m;
    }

    public static MapaMundo loja() {
        MapaMundo m = new MapaMundo("loja", "LOJA", 20, 12);
        m.parede(0, 1, 19, 2);
        m.carvar(1, 3, 18, 10, LOJA);
        m.emparedar();
        m.spawnX = 9 * T + 2;
        m.spawnY = 9 * T;

        m.fundo("vitrine", 3 * T, 1 * T, 4 * T, 2 * T);
        m.fundo("vitrine", 13 * T, 1 * T, 4 * T, 2 * T);
        m.fundo("tapete_loja", 7 * T, 7 * T + 4, 6 * T, 3 * T);
        m.add("", "prateleira", 1 * T, 3 * T, 2 * T, 6 * T, true, null);
        m.add("", "prateleira", 17 * T, 3 * T, 2 * T, 6 * T, true, null);
        m.add("vendedor", "vendedor", 9 * T + 6, 3 * T, 5, 8, true, null);
        m.add("balcao_loja", "balcao_loja", 7 * T, 4 * T + 4, 6 * T, 2 * T, true, "Balcão (loja)");
        m.add("loja_saida", "porta", 9 * T, 11 * T, 2 * T, T, true, "Porta (sair)");
        return m;
    }

public static MapaMundo pizzaria(boolean comGaveta) {
    MapaMundo m = new MapaMundo("pizzaria", "PIZZARIA", 46, 43);

    m.carvar(7, 8, 33, 10, CHAO);
    m.carvar(7, 8, 9, 29, CHAO);
    m.carvar(31, 8, 33, 29, CHAO);
    m.carvar(19, 21, 21, 23, CHAO);
    m.carvar(34, 18, 36, 20, CHAO);
    m.carvar(13, 26, 15, 28, CHAO);
    m.carvar(25, 26, 27, 28, CHAO);

    m.sala("CAM 01", "CAM 01", 20, 4, 15, 7, PALCO);
    m.sala("CAM 02", "CAM 02", 8, 13, 9, 7, CHAO);
    m.carvar(14, 11, 26, 20, FESTA);
    m.salas.add(new Sala("SALÃO DE FESTAS", "CAM 03", 14, 11, 26, 20));
    m.sala("CAM 04", "CAM 04", 32, 13, 9, 7, CHAO);
    m.sala("CAM 05", "CAM 05", 40, 19, 7, 7, CHAO);
    m.sala("CAM 06", "CAM 06", 4, 19, 7, 7, CHAO);
    m.fundo("palco_fox", 1 * T, 17 * T, 3 * T, 5 * T);
m.add("cove", "cortina", 1 * T, 17 * T, 2 * T, 4 * T, true, "Cortina");

    m.carvar(16, 24, 24, 34, CHAO);
    m.salas.add(new Sala("CAM 07", "CAM 07", 16, 24, 24, 34));
    m.sala("CAM 08", "CAM 08", 8, 26, 9, 7, CHAO);
    m.sala("CAM 09", "CAM 09", 32, 26, 9, 7, CHAO);

    m.carvar(15, 36, 25, 41, ESCRITORIO);
    m.salas.add(new Sala("SALA DE SEGURANÇA", "VOCÊ", 15, 36, 25, 41));

    m.carvar(11, 29, 14, 41, CHAO);
    m.carvar(26, 29, 29, 41, CHAO);
    m.salas.add(new Sala("CAM 11", "CAM 11", 11, 29, 14, 41));
    m.salas.add(new Sala("CAM 10", "CAM 10", 26, 29, 29, 41));

    m.emparedar();
    m.carvar(18, 35, 22, 35, JANELA);

    m.spawnX = 41 * T;
    m.spawnY = 18 * T + 4;

    m.fundo("capacho", 41 * T, 18 * T, 2 * T, 3 * T);
    m.add("pizzaria_saida", "porta_saida", 44 * T, 18 * T, T, 3 * T, true, "Saída");
    m.fundo("poster", 38 * T, 15 * T, 2 * T, T);

    m.add("palco", "palco", 15 * T, 1 * T, 11 * T, 3 * T, true, "Palco");

    m.fundo("bandeirinhas", 14 * T, 11 * T, 13 * T, 4);
    for (int lin = 0; lin < 3; lin++) {
        double my = 13 * T + lin * 23;
        m.add("", "mesa_festa", 15 * T, my, 3 * T, 12, true, null);
        m.add("", "mesa_festa", 23 * T, my, 3 * T, 12, true, null);
    }
    m.add("bolo", "mesa_bolo", 19 * T + 2, 14 * T + 4, 2 * T + 4, 10, true, "Bolo de festa");
    m.add("", "balao", 14 * T + 1, 19 * T, 5, 8, false, null);
    m.add("", "balao", 26 * T + 2, 19 * T, 5, 8, false, null);
    m.add("", "presente", 14 * T + 1, 20 * T, 6, 6, true, null);
    m.add("", "presente", 26 * T, 20 * T, 6, 6, true, null);

    m.fundo("placa_arcade", 4 * T + 1, 9 * T, 22, 8);
    m.fundo("tapete_arcade", 6 * T - 2, 10 * T + 4, 5 * T + 4, 6 * T);
    for (int i = 0; i < 3; i++) {
        m.add("fliper" + (i + 1), "fliperama", 4 * T + 1, 10 * T + 2 + i * 17, 12, 13, true, "Fliperama");
        m.add("fliper" + (i + 4), "fliperama", 11 * T + 3, 10 * T + 2 + i * 17, 12, 13, true, "Fliperama");
    }

    m.add("", "mesa", 29 * T, 13 * T, 2 * T, T, true, null);
    m.add("", "mesa", 5 * T, 24 * T, 2 * T, T, true, null);
    m.add("", "mesa", 34 * T, 24 * T, 2 * T, T, true, null);
    m.add("cove", "palco_fox", 1 * T, 17 * T, 3 * T, 5 * T, true, "Palco do Fox");
    m.add("", "caixa", 17 * T, 26 * T, 2 * T, 2 * T, true, null);
    m.add("", "caixa", 23 * T, 31 * T, T + 4, T + 4, true, null);

    m.add("janela", "janela_obj", 18 * T, 35 * T, 5 * T, T, false, "Janela do escritório");

    m.add("mangle", "mangle", 19 * T + 2, 33 * T, 14, 12, true, "Mangle");

    m.add("mesa_vigia", "mesa_vigia", 17 * T, 37 * T, 6 * T, 2 * T, true, "Mesa de segurança");
    m.add("", "cadeira", 19 * T, 39 * T, T, T, false, null);
    if (comGaveta) m.add("gaveta", "gaveta", 16 * T, 38 * T, T, T, true, "Gaveta trancada");
    return m;
}
}
