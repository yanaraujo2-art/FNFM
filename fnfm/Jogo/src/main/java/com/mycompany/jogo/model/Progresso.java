package com.mycompany.jogo.model;
import com.mycompany.jogo.DAO.JogoDAO;
import java.sql.SQLException;

public class Progresso {
    public static final int NOITE_DO_BOSS = 5, NIVEL_MAXIMO = 3;
    private static final JogoDAO dao = new JogoDAO();
    public static String nome = "Jogador";
    private static int[] d = new int[5];

    public static void entrar(String n) {
        nome = n;
        d = new int[5];
        try { d = dao.carregar(n); } catch (SQLException e) { e.printStackTrace(); }
    }

    public static int pontos() { return d[0]; }
    public static int nivel(int tipo) { return d[1 + tipo]; }
    public static int custo(int tipo) { return 10 * (nivel(tipo) + 1); }
    public static boolean bossLiberado() { return d[4] >= NOITE_DO_BOSS; }
    public static double fatorEnergia() { return Noite.isCustom() ? 1 : 1 - 0.08 * nivel(0); }
    public static int bonusSalario() { return 5 * nivel(1); }
    public static int bonusInicial() { return 30 * nivel(2); }

    public static void salvarJogo() {
        if (Noite.isCustom()) return;
        try { dao.salvar(nome, Noite.getNoiteAtual(), Inventario.getDinheiro(), Historias.exportar()); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    /** Restaura o jogo salvo. Devolve false se não houver um. */
    public static boolean continuarJogo() {
        try {
            Object[] s = dao.carregarSave(nome);
            if (s == null) return false;
            Noite.reiniciar();
            Noite.continuar((Integer) s[0]);
            Inventario.restaurarDinheiro((Integer) s[1]);
            Historias.importar((String) s[2]);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void apagarJogoSalvo() {
        try { dao.apagarSave(nome); } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void fimDeRun(int noite, boolean venceu) {
        if (Noite.isCustom()) return;
        int ganho = venceu ? 10 * noite : 2;
        d[0] += ganho;
        if (venceu) d[4] = Math.max(d[4], noite);
        try { dao.partida(nome, noite, venceu, ganho); } catch (SQLException e) { e.printStackTrace(); }
    }

    public static boolean comprar(int tipo) {
        int custo = custo(tipo);
        if (nivel(tipo) >= NIVEL_MAXIMO || d[0] < custo) return false;
        d[0] -= custo;
        d[1 + tipo]++;
        try { dao.upgrade(nome, tipo, nivel(tipo), custo); } catch (SQLException e) { e.printStackTrace(); }
        return true;
    }
}
