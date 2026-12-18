package com.mycompany.jogo.DAO;
import java.sql.*;
import java.util.*;

public class JogoDAO {
    private void sql(String comando, Object... p) throws SQLException {
        try (Connection c = Conexao.abrir(); PreparedStatement s = c.prepareStatement(comando)) {
            for (int i = 0; i < p.length; i++) s.setObject(i + 1, p[i]);
            s.execute();
        }
    }

    public int[] carregar(String nome) throws SQLException {
        sql("CREATE TABLE IF NOT EXISTS jogadores(nome VARCHAR(30) PRIMARY KEY, pontos INT DEFAULT 0,"
          + " maior_noite INT DEFAULT 0)");
        sql("CREATE TABLE IF NOT EXISTS upgrades(nome VARCHAR(30) REFERENCES jogadores, tipo INT, nivel INT,"
          + " PRIMARY KEY(nome, tipo))");
        sql("CREATE TABLE IF NOT EXISTS partidas(id SERIAL PRIMARY KEY, nome VARCHAR(30) REFERENCES jogadores,"
          + " noite INT, venceu BOOLEAN, data TIMESTAMP DEFAULT now())");
        sql("CREATE TABLE IF NOT EXISTS saves(nome VARCHAR(30) PRIMARY KEY REFERENCES jogadores,"
          + " noite INT NOT NULL, dinheiro INT NOT NULL, escolhas TEXT NOT NULL DEFAULT '')");
        sql("INSERT INTO jogadores(nome) VALUES (?) ON CONFLICT DO NOTHING", nome);
        int[] d = new int[5];
        try (Connection c = Conexao.abrir()) {
            PreparedStatement s = c.prepareStatement("SELECT pontos, maior_noite FROM jogadores WHERE nome=?");
            s.setString(1, nome);
            ResultSet r = s.executeQuery();
            r.next(); d[0] = r.getInt(1); d[4] = r.getInt(2);
            s = c.prepareStatement("SELECT tipo, nivel FROM upgrades WHERE nome=?");
            s.setString(1, nome);
            r = s.executeQuery();
            while (r.next()) d[1 + r.getInt(1)] = r.getInt(2);
        }
        return d;
    }

    public void salvar(String nome, int noite, int dinheiro, String escolhas) throws SQLException {
        sql("INSERT INTO saves VALUES (?,?,?,?) ON CONFLICT (nome) DO UPDATE SET noite=EXCLUDED.noite,"
          + " dinheiro=EXCLUDED.dinheiro, escolhas=EXCLUDED.escolhas", nome, noite, dinheiro, escolhas);
    }

    /** Devolve {noite, dinheiro, escolhas} ou null se não houver jogo salvo. */
    public Object[] carregarSave(String nome) throws SQLException {
        try (Connection c = Conexao.abrir();
             PreparedStatement s = c.prepareStatement("SELECT noite, dinheiro, escolhas FROM saves WHERE nome=?")) {
            s.setString(1, nome);
            ResultSet r = s.executeQuery();
            return r.next() ? new Object[]{r.getInt(1), r.getInt(2), r.getString(3)} : null;
        }
    }

    public void apagarSave(String nome) throws SQLException {
        sql("DELETE FROM saves WHERE nome=?", nome);
    }

    public void partida(String nome, int noite, boolean venceu, int ganho) throws SQLException {
        sql("INSERT INTO partidas(nome, noite, venceu) VALUES (?,?,?)", nome, noite, venceu);
        sql("UPDATE jogadores SET pontos=pontos+?, maior_noite=GREATEST(maior_noite,?)"
          + " WHERE nome=?", ganho, venceu ? noite : 0, nome);
    }

    public void upgrade(String nome, int tipo, int nivel, int custo) throws SQLException {
        sql("UPDATE jogadores SET pontos=pontos-? WHERE nome=?", custo, nome);
        sql("INSERT INTO upgrades VALUES (?,?,?) ON CONFLICT (nome,tipo) DO UPDATE SET nivel=EXCLUDED.nivel",
            nome, tipo, nivel);
    }
}
