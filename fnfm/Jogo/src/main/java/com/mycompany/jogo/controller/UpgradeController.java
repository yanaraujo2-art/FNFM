package com.mycompany.jogo.controller;
import com.mycompany.jogo.App;
import com.mycompany.jogo.model.*;
import java.io.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
public class UpgradeController {
    @FXML private Label pontos;
    @FXML private Button b0, b1, b2;
    private final String[] nomes = {"Bateria melhor (-8% gasto)", "Aumento (+R$5 por hora)", "Poupança (+R$30 inicial)"};

    @FXML public void initialize() {
        pontos.setText(Progresso.nome + " - pontos: " + Progresso.pontos());
        Button[] b = {b0, b1, b2};
        for (int i = 0; i < 3; i++) {
            boolean max = Progresso.nivel(i) >= Progresso.NIVEL_MAXIMO;
            b[i].setText(nomes[i] + " | nível " + Progresso.nivel(i) + (max ? " (máx)" : " | " + Progresso.custo(i) + " pts"));
            b[i].setDisable(max || Progresso.pontos() < Progresso.custo(i));
        }
    }

    @FXML private void comprar(ActionEvent e) {
        Progresso.comprar(Integer.parseInt((String) ((Button) e.getSource()).getUserData()));
        initialize();
    }

    @FXML private void voltar() throws IOException { App.setRoot("menu"); }
}
