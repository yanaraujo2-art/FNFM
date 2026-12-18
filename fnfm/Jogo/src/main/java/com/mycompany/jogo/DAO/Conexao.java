package com.mycompany.jogo.DAO;
import java.sql.*;

public class Conexao {

    private static final String URL = "jdbc:postgresql://localhost:5432/jogo";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "12345";  //mude a senha se precisar

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
