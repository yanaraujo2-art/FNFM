package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.model.Cena;
import com.mycompany.jogo.model.Historias;
import com.mycompany.jogo.model.Noite;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class HistoriaController {

    private static final String PASTA = "/com/mycompany/jogo/historia/";
    private static final String CAIXA = "-fx-background-color: rgba(10,10,20,0.88);"
            + "-fx-border-color: #d8d8d8; -fx-border-width: 3; -fx-padding: 14 20 14 20;";
    private static final String BOTAO = "-fx-background-color: #1c1c2e; -fx-text-fill: white;"
            + "-fx-border-color: #ffe066; -fx-border-width: 2; -fx-font-family: Monospaced;"
            + "-fx-font-size: 16px; -fx-padding: 8 16 8 16; -fx-cursor: hand;";
    private static final String PONTO_NORMAL = "-fx-background-color: transparent; -fx-text-fill: transparent;"
            + "-fx-border-color: transparent; -fx-cursor: hand;";
    private static final String PONTO_HOVER = "-fx-background-color: rgba(255,224,102,0.15);"
            + "-fx-text-fill: #ffe066; -fx-border-color: #ffe066; -fx-border-style: dashed;"
            + "-fx-border-width: 2; -fx-font-family: Monospaced; -fx-font-weight: bold; -fx-cursor: hand;";

    @FXML private AnchorPane tela;

    private final ImageView fundo = new ImageView();
    private final Label faltando = new Label();
    private final ImageView retrato = new ImageView();
    private final Pane camadaPontos = new Pane();
    private final VBox caixa = new VBox(6);
    private final Label nome = new Label();
    private final Label texto = new Label();
    private final Label dica = new Label();
    private final VBox escolhas = new VBox(8);
    private final Map<String, Image> cache = new HashMap<>();

    private Cena cena;
    private int indice;
    private Timeline digitacao;
    private boolean digitando;
    private String textoCompleto;
    private Runnable aoTerminar;

    @FXML
    public void initialize() {
        cena = Historias.paraNoite(Noite.getNoiteAtual());
        montarTela();
        mostrar(0);
    }

    private void montarTela() {
        tela.setStyle("-fx-background-color: #0b0b14;");

        fundo.setSmooth(false);
        fundo.setPreserveRatio(false);
        fundo.fitWidthProperty().bind(tela.widthProperty());
        fundo.fitHeightProperty().bind(tela.heightProperty());

        faltando.setStyle("-fx-text-fill: #555; -fx-font-family: Monospaced; -fx-font-size: 18px;");
        AnchorPane.setTopAnchor(faltando, 200.0);
        AnchorPane.setLeftAnchor(faltando, 0.0);
        AnchorPane.setRightAnchor(faltando, 0.0);
        faltando.setMaxWidth(Double.MAX_VALUE);
        faltando.setAlignment(javafx.geometry.Pos.CENTER);

        camadaPontos.setPickOnBounds(false);
        camadaPontos.prefWidthProperty().bind(tela.widthProperty());
        camadaPontos.prefHeightProperty().bind(tela.heightProperty());

        retrato.setSmooth(false);
        retrato.setPreserveRatio(true);
        retrato.setFitHeight(230);
        AnchorPane.setLeftAnchor(retrato, 40.0);
        AnchorPane.setBottomAnchor(retrato, 175.0);

        nome.setStyle("-fx-text-fill: #ffe066; -fx-font-family: Monospaced; -fx-font-weight: bold; -fx-font-size: 18px;");
        texto.setStyle("-fx-text-fill: white; -fx-font-family: Monospaced; -fx-font-size: 18px;");
        texto.setWrapText(true);
        dica.setStyle("-fx-text-fill: #888; -fx-font-family: Monospaced; -fx-font-size: 13px;");
        caixa.getChildren().addAll(nome, texto, dica);
        caixa.setStyle(CAIXA);
        caixa.setPrefHeight(140);
        AnchorPane.setLeftAnchor(caixa, 20.0);
        AnchorPane.setRightAnchor(caixa, 20.0);
        AnchorPane.setBottomAnchor(caixa, 20.0);

        AnchorPane.setRightAnchor(escolhas, 40.0);
        AnchorPane.setBottomAnchor(escolhas, 180.0);

        tela.getChildren().addAll(fundo, faltando, retrato, camadaPontos, caixa, escolhas);

        fundo.setOnMouseClicked(e -> avancar());
        caixa.setOnMouseClicked(e -> avancar());
        tela.setFocusTraversable(true);
        tela.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) avancar();
        });
        Platform.runLater(tela::requestFocus);
    }

    private void mostrar(int i) {
        if (i < 0 || i >= cena.getFalas().size()) { sair(); return; }
        indice = i;
        Cena.Fala f = cena.getFalas().get(i);

        if (f.fundo != null) {
            Image img = carregar(f.fundo);
            fundo.setImage(img);
            faltando.setText(img == null ? "[ desenho: " + f.fundo + " ]" : "");
        }

        Image r = f.retrato != null ? carregar(f.retrato) : null;
        retrato.setImage(r);
        retrato.setVisible(r != null);

        nome.setText(f.nome == null ? "" : f.nome);
        nome.setVisible(f.nome != null);
        nome.setManaged(f.nome != null);

        escolhas.getChildren().clear();
        camadaPontos.getChildren().clear();
        dica.setText("");

        digitar(f.texto, () -> depoisDeDigitar(f));
    }

    private void depoisDeDigitar(Cena.Fala f) {
        for (Cena.Escolha esc : f.escolhas) {
            Button b = new Button("> " + esc.texto);
            b.setStyle(BOTAO);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> { Historias.registrar(esc.destino); irPara(esc.destino); });
            escolhas.getChildren().add(b);
        }

        double w = tela.getWidth() > 0 ? tela.getWidth() : tela.getPrefWidth();
        double h = tela.getHeight() > 0 ? tela.getHeight() : tela.getPrefHeight();
        for (Cena.Ponto p : f.pontos) {
            Button b = new Button(p.rotulo);
            b.setStyle(PONTO_NORMAL);
            b.setLayoutX(p.x * w);
            b.setLayoutY(p.y * h);
            b.setPrefSize(p.w * w, p.h * h);
            b.setOnMouseEntered(e -> b.setStyle(PONTO_HOVER));
            b.setOnMouseExited(e -> b.setStyle(PONTO_NORMAL));
            b.setOnAction(e -> { Historias.registrar(p.destino); irPara(p.destino); });
            camadaPontos.getChildren().add(b);
        }

        if (!f.escolhas.isEmpty())      dica.setText("Escolha uma opção.");
        else if (!f.pontos.isEmpty())   dica.setText("Passe o mouse pelo cenário e clique para interagir.");
        else                            dica.setText("▼ clique ou Enter");
    }

    private void avancar() {
        if (digitando) { terminarDigitacao(); return; }
        Cena.Fala f = cena.getFalas().get(indice);
        if (!f.escolhas.isEmpty() || !f.pontos.isEmpty()) return;
        irPara(f.proxima);
    }

    private void irPara(String destino) {
        if (destino == null)          mostrar(indice + 1);
        else if ("FIM".equals(destino)) sair();
        else                           mostrar(cena.indiceDe(destino));
    }

    private void digitar(String s, Runnable fim) {
        if (digitacao != null) digitacao.stop();
        textoCompleto = s == null ? "" : s;
        aoTerminar = fim;
        digitando = true;
        texto.setText("");
        if (textoCompleto.isEmpty()) { terminarDigitacao(); return; }

        int[] n = {0};
        digitacao = new Timeline(new KeyFrame(Duration.millis(28), e -> {
            n[0]++;
            texto.setText(textoCompleto.substring(0, n[0]));
            if (n[0] >= textoCompleto.length()) terminarDigitacao();
        }));
        digitacao.setCycleCount(textoCompleto.length());
        digitacao.play();
    }

    private void terminarDigitacao() {
        if (!digitando) return;
        digitando = false;
        if (digitacao != null) digitacao.stop();
        texto.setText(textoCompleto);
        aoTerminar.run();
    }

    private Image carregar(String arquivo) {
        if (cache.containsKey(arquivo)) return cache.get(arquivo);
        URL url = getClass().getResource(PASTA + arquivo);
        Image img = url == null ? null : new Image(url.toExternalForm());
        cache.put(arquivo, img);
        return img;
    }

    private void sair() {
        if (digitacao != null) digitacao.stop();
        try {
            App.setRoot("game");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}