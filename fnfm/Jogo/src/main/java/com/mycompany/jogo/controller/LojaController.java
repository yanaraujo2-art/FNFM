package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.model.Inventario;
import com.mycompany.jogo.model.Inventario.Item;
import com.mycompany.jogo.model.Noite;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LojaController {

    private static final String FONTE = "-fx-font-family: Monospaced; -fx-font-weight: bold;";
    private static final String CARTAO = "-fx-background-color: rgba(10,10,20,0.92);"
            + "-fx-border-color: #d8d8d8; -fx-border-width: 3; -fx-padding: 16;";
    private static final String BOTAO = "-fx-background-color: #1c1c2e; -fx-text-fill: white;"
            + "-fx-border-color: #ffe066; -fx-border-width: 2; " + FONTE
            + "-fx-font-size: 16px; -fx-padding: 8 16 8 16; -fx-cursor: hand;";
    private static final String BOTAO_OFF = "-fx-background-color: #14141c; -fx-text-fill: #666;"
            + "-fx-border-color: #444; -fx-border-width: 2; " + FONTE
            + "-fx-font-size: 16px; -fx-padding: 8 16 8 16;";

    @FXML private AnchorPane tela;

    private final Label titulo = new Label("LOJA");
    private final Label dinheiro = new Label();
    private final HBox prateleira = new HBox(24);
    private final VBox caixa = new VBox(6);
    private final Label vendedor = new Label("Vendedor");
    private final Label fala = new Label();
    private final Button sair = new Button("Sair da loja");

    @FXML
    public void initialize() {
        tela.setStyle("-fx-background-color: #0b0b14;");

        titulo.setStyle(FONTE + "-fx-font-size: 34px; -fx-text-fill: #ff6b6b;");
        AnchorPane.setTopAnchor(titulo, 24.0);
        AnchorPane.setLeftAnchor(titulo, 30.0);

        dinheiro.setStyle(FONTE + "-fx-font-size: 26px; -fx-text-fill: #ffe066;");
        AnchorPane.setTopAnchor(dinheiro, 30.0);
        AnchorPane.setRightAnchor(dinheiro, 30.0);

        Label sub = new Label("NOITE " + Noite.getNoiteAtual() + " - o que você comprar vale só para a próxima noite");
        sub.setStyle(FONTE + "-fx-font-size: 14px; -fx-text-fill: #888;");
        AnchorPane.setTopAnchor(sub, 72.0);
        AnchorPane.setLeftAnchor(sub, 32.0);

        prateleira.setAlignment(Pos.CENTER);
        AnchorPane.setTopAnchor(prateleira, 130.0);
        AnchorPane.setLeftAnchor(prateleira, 30.0);
        AnchorPane.setRightAnchor(prateleira, 30.0);

        vendedor.setStyle(FONTE + "-fx-font-size: 18px; -fx-text-fill: #ffe066;");
        fala.setStyle(FONTE + "-fx-font-size: 18px; -fx-text-fill: white;");
        fala.setWrapText(true);
        caixa.getChildren().addAll(vendedor, fala);
        caixa.setStyle("-fx-background-color: rgba(10,10,20,0.88); -fx-border-color: #d8d8d8;"
                + "-fx-border-width: 3; -fx-padding: 14 20 14 20;");
        caixa.setPrefHeight(110);
        AnchorPane.setLeftAnchor(caixa, 20.0);
        AnchorPane.setRightAnchor(caixa, 230.0);
        AnchorPane.setBottomAnchor(caixa, 20.0);

        sair.setStyle(BOTAO);
        sair.setOnAction(e -> voltar());
        AnchorPane.setRightAnchor(sair, 30.0);
        AnchorPane.setBottomAnchor(sair, 50.0);

        tela.getChildren().addAll(titulo, dinheiro, sub, prateleira, caixa, sair);

        fala.setText("Boa noite! Dá uma olhada. Tudo ajuda a passar a noite...");
        atualizar();
    }

    private void atualizar() {
        dinheiro.setText("R$ " + Inventario.getDinheiro());
        prateleira.getChildren().clear();
        for (Item item : Item.values()) prateleira.getChildren().add(cartao(item));
    }

    private VBox cartao(Item item) {
        Label nome = new Label(item.nome);
        nome.setStyle(FONTE + "-fx-font-size: 20px; -fx-text-fill: #ffe066;");
        nome.setWrapText(true);

        Label desc = new Label(item.descricao);
        desc.setStyle(FONTE + "-fx-font-size: 15px; -fx-text-fill: white;");
        desc.setWrapText(true);
        desc.setMinHeight(70);

        Label preco = new Label("R$ " + item.preco);
        preco.setStyle(FONTE + "-fx-font-size: 22px; -fx-text-fill: #5bc0eb;");

        Button comprar = new Button();
        if (Inventario.possui(item)) {
            comprar.setText("Comprado");
            comprar.setStyle(BOTAO_OFF);
            comprar.setDisable(true);
        } else if (Inventario.getDinheiro() < item.preco) {
            comprar.setText("Sem dinheiro");
            comprar.setStyle(BOTAO_OFF);
            comprar.setOnAction(e -> fala.setText("Falta dinheiro, amigo. Volte depois do próximo salário."));
        } else {
            comprar.setText("Comprar");
            comprar.setStyle(BOTAO);
            comprar.setOnAction(e -> {
                if (Inventario.comprar(item)) {
                    fala.setText("Boa escolha. " + item.nome + " vai te ajudar na próxima noite.");
                    atualizar();
                }
            });
        }

        VBox c = new VBox(12, nome, desc, preco, comprar);
        c.setStyle(CARTAO);
        c.setPrefWidth(290);
        c.setMinHeight(260);
        return c;
    }

    private void voltar() {
        try {
            Inventario.voltandoDaLoja = true;
            App.setRoot("mundo");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}