package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
  import com.mycompany.jogo.model.Noite;

public class MenuController {

@FXML private javafx.scene.layout.VBox menu;
@FXML private javafx.scene.control.Button CustomNight;

@FXML public void initialize() { CustomNight.setDisable(true);  }

@FXML private void Upgrades() throws IOException {
    if (!entrarJogador()) return;
    App.setRoot("upgrades");
}

    @FXML
    private void Jogar() throws IOException {
        if (!entrarJogador()) return;
        Noite.reiniciar();
        com.mycompany.jogo.model.Progresso.salvarJogo();
        App.setRoot(Noite.telaAntesDaNoite());
    }

    @FXML
    private void Continuar() throws IOException {
        if (!entrarJogador()) return;
        if (com.mycompany.jogo.model.Progresso.continuarJogo()) {
            App.setRoot(Noite.telaAntesDaNoite());
            return;
        }
        Alert aviso = new Alert(Alert.AlertType.INFORMATION,
                "jogador não encontrado.");
        aviso.initOwner(menu.getScene().getWindow());
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

  

   private boolean entrarJogador() {
    javafx.scene.control.TextField campo =
            new javafx.scene.control.TextField(com.mycompany.jogo.model.Progresso.nome);
    campo.setStyle("-fx-background-color: #1a1a1a; -fx-text-fill: white; -fx-font-size: 18px;"
            + "-fx-border-color: #A31320; -fx-border-radius: 5; -fx-padding: 8;");

    javafx.scene.control.Label titulo = new javafx.scene.control.Label("NOME");
    titulo.setStyle("-fx-text-fill: #DADADA; -fx-font-size: 22px; -fx-font-weight: bold;");

   javafx.scene.control.Label aviso = new javafx.scene.control.Label(
        "Lembre-se do nome que digitar para continuar o save.");
aviso.setStyle("-fx-text-fill: #ffe066; -fx-font-size: 13px; -fx-text-alignment: center;");
aviso.setWrapText(true);
aviso.setMaxWidth(320);
aviso.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

javafx.scene.layout.VBox conteudo = new javafx.scene.layout.VBox(15, titulo, campo, aviso);
conteudo.setAlignment(javafx.geometry.Pos.CENTER);
conteudo.setPrefWidth(340);

    javafx.scene.control.ButtonType entrar = new javafx.scene.control.ButtonType(
            "ENTRAR", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
    javafx.scene.control.ButtonType cancelar = new javafx.scene.control.ButtonType(
            "CANCELAR", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);

    javafx.scene.control.Dialog<javafx.scene.control.ButtonType> d =
            new javafx.scene.control.Dialog<>();
    d.initOwner(menu.getScene().getWindow());
    d.initStyle(javafx.stage.StageStyle.UNDECORATED);

    javafx.scene.control.DialogPane painel = d.getDialogPane();
    painel.setContent(conteudo);
    painel.getButtonTypes().addAll(entrar, cancelar);
    painel.setStyle("-fx-base: #292020; -fx-background-color: #090909;"
            + "-fx-border-color: #A31320; -fx-border-width: 3; -fx-padding: 15;");
    painel.lookupButton(entrar).setStyle("-fx-background-color: #74131B;"
            + "-fx-text-fill: white; -fx-font-weight: bold;");

    javafx.application.Platform.runLater(campo::requestFocus);

    if (d.showAndWait().orElse(cancelar) != entrar) return false;
    String nome = campo.getText().trim();
    if (nome.isEmpty()) return false;
    com.mycompany.jogo.model.Progresso.entrar(nome.substring(0, Math.min(30, nome.length())));
    return true;
}

   

    @FXML
    private void Encerrar() {
        Platform.exit();
    }

    @FXML
private void CustomNight() throws IOException {
    App.setRoot("customnight");
}
}