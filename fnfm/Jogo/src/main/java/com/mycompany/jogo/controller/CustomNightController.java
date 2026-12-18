package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.model.Noite;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;

public class CustomNightController {

    @FXML private Slider slBonnie;
    @FXML private Slider slChica;
    @FXML private Slider slFreddy;
    @FXML private Slider slFox;
    @FXML private Slider slMangle;

    @FXML private Label lbBonnie;
    @FXML private Label lbChica;
    @FXML private Label lbFreddy;
    @FXML private Label lbFox;
    @FXML private Label lbMangle;

    @FXML
    public void initialize() {
        ligar(slBonnie, lbBonnie);
        ligar(slChica, lbChica);
        ligar(slFreddy, lbFreddy);
        ligar(slFox, lbFox);
        ligar(slMangle, lbMangle);
    }

    private void ligar(Slider slider, Label label) {
        label.setText(String.valueOf(valor(slider)));
        slider.valueProperty().addListener((obs, antigo, novo) ->
                label.setText(String.valueOf((int) Math.round(novo.doubleValue()))));
    }

    private int valor(Slider slider) {
        return (int) Math.round(slider.getValue());
    }

    @FXML
    private void comecar() throws IOException {
        Noite.iniciarCustom(
                valor(slBonnie), valor(slChica), valor(slFreddy),
                valor(slFox), valor(slMangle));
        App.setRoot("game");
    }

    @FXML
    private void maximo() {
        slBonnie.setValue(20);
        slChica.setValue(20);
        slFreddy.setValue(20);
        slFox.setValue(20);
        slMangle.setValue(20);
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}