package com.mycompany.jogo.controller;
import com.mycompany.jogo.model.Inventario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;

public class InventarioController {
    @FXML private ListView<String> lista;
    @FXML private Label dinheiro;

    @FXML public void initialize() {
        dinheiro.setText("R$ " + Inventario.getDinheiro());
        for (Inventario.Item i : Inventario.Item.values())
            if (Inventario.possui(i) || Inventario.ativo(i))
                lista.getItems().add(i.nome + "\n" + i.descricao);
        if (Inventario.uniforme) lista.getItems().add("Uniforme de segurança\nCamisa roxa, gravata e chapéu.");
        if (lista.getItems().isEmpty()) lista.setPlaceholder(new Label("Nenhum item ainda."));

        lista.setCellFactory(v -> new ListCell<String>() {
            @Override protected void updateItem(String texto, boolean vazio) {
                super.updateItem(texto, vazio);
                setText(vazio ? null : texto);
                setStyle(vazio ? "" : "-fx-text-fill: #e6d4ff; -fx-font-size: 15px; -fx-padding: 10;"
                        + "-fx-background-color: #2a1647; -fx-border-color: #120a1c; -fx-border-width: 0 0 4 0;");
            }
        });

        lista.sceneProperty().addListener((o, a, cena) -> {
            if (cena != null) cena.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.I || e.getCode() == KeyCode.ESCAPE) cena.getWindow().hide();
            });
        });
    }
}