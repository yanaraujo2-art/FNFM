package com.mycompany.jogo;

import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    private static App instancia;

    public static void abrirLink(String url) {
        instancia.getHostServices().showDocument(url);
    }

    @Override
    public void start(Stage stage) throws IOException {
        instancia = this;

        scene = new Scene(loadFXML("menu"), 1600, 1000);

        stage.setTitle("???");
        stage.setScene(scene);

        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.setResizable(true);

        stage.setFullScreenExitHint("F11 alterna a tela cheia");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);

        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
                e.consume();
            }
            if (e.getCode() == KeyCode.I) {
                try {
                    Stage inv = new Stage();
                    inv.initOwner(stage);
                    inv.setTitle("Inventário");
                    inv.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                    inv.setScene(new Scene(FXMLLoader.load(App.class.getResource("/com/mycompany/jogo/inventario.fxml"))));
                    inv.show();
                } catch (IOException ex) { ex.printStackTrace(); }
                e.consume();
            }
        });

        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

  private static Parent loadFXML(String fxml) throws IOException {
    FXMLLoader loader = new FXMLLoader(
            App.class.getResource("/com/mycompany/jogo/" + fxml + ".fxml"));
    Parent root = loader.load();

    if (root instanceof AnchorPane && !fxml.equals("mundo")) {
        return ajustarATela((AnchorPane) root);
    }
    return root;
}

private static Parent ajustarATela(AnchorPane jogo) {
    double baseW = jogo.getPrefWidth()  > 0 ? jogo.getPrefWidth()  : 1000;
    double baseH = jogo.getPrefHeight() > 0 ? jogo.getPrefHeight() : 650;

    Group grupo = new Group(jogo);
    StackPane palco = new StackPane(grupo);
    palco.setStyle("-fx-background-color: black;");

    grupo.scaleXProperty().bind(palco.widthProperty().divide(baseW));
    grupo.scaleYProperty().bind(palco.heightProperty().divide(baseH));
    return palco;
}
    public static void main(String[] args) {
        launch(args);
    }
}
