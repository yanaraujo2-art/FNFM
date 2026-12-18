package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.model.Animatronics;
import com.mycompany.jogo.model.Fox;
import com.mycompany.jogo.model.Freddy;
import com.mycompany.jogo.model.Inventario;
import com.mycompany.jogo.model.Mangle;
import com.mycompany.jogo.model.Noite;
import com.mycompany.jogo.model.Temporizador;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class GameController {

    @FXML
    private Parent painelCamera;

    @FXML
    private AnchorPane tela;

@FXML private Label janelaLabel;
@FXML private ImageView imagemFundo;
@FXML private ImageView camadaLuzEsq;
@FXML private ImageView camadaLuzDir;
@FXML private ImageView camadaPortaEsq;
@FXML private ImageView camadaPortaDir;
@FXML private ImageView camadaBonnie;
@FXML private ImageView camadaChica;
@FXML private ImageView camadaFreddy;
@FXML private ImageView camadaMangleEscuro;
@FXML private ImageView camadaMangleLuz;

private Map<String, ImageView> camadasAnimatronics;

private long ultimoOlharFreddy = 0;
private static final long CONGELA_FREDDY_MS = 6000;

    @FXML
    private Label energiaLabel;

    @FXML
    private Label statusLabel;

    @FXML
private Label relogioLabel;

  @FXML
private ImageView imagemCamera;
  @FXML
  private boolean jogoInicializado = false;

      private CameraController cameraController;

private int segundosNoite = 0;
private int horaAtual = 0;

    private double energia = 100;

    private boolean portaEsquerda = false;
    private boolean portaDireita = false;

    private boolean camerasAbertas = false;

    private Timeline consumo;

    private ImageView imagemAtual;
    @FXML private Label luzLabel;
private boolean luzEsquerda = false;
private boolean luzDireita = false;



   private boolean encerrado = false;
private boolean espacoPressionado = false;
   private Timeline ia;

  private final int noite = Noite.getNoiteAtual();

private final Freddy freddy = new Freddy(Noite.freddy(),
    List.of("CAM01", "CAM03", "CAM04", "CAM05", "CAM09", "CAM10"));

private final List<Animatronics> animatronicos = List.of(
    new Animatronics("Bonnie", Noite.bonnie(), true,
        List.of("CAM01", "CAM02", "CAM03", "CAM07", "CAM08", "CAM11", "PORTA_ESQ")),
    new Animatronics("Chica", Noite.chica(), false,
        List.of("CAM01", "CAM04", "CAM05", "CAM09", "CAM10", "PORTA_DIR")),
    freddy
);

private final Fox fox = new Fox(Noite.fox());
private final Mangle mangle = new Mangle("Mangle", Noite.mangle());

public int getEstagioFox() {
    return fox.getEstagio();
}

public boolean isFoxCorrendo() {
    return fox.isCorrendo();
}

public String getMensagemFox(String local) {
    return fox.getMensagem(local);
}

private static final double PASSO_IA = 1.0;

private static final int SEGUNDOS_POR_HORA = 60;

private boolean apagao = false;
private SequentialTransition sequenciaApagao;
private Rectangle escuridao;
private Label dinheiroLabel;

private static final int HORAS_POR_NIVEL = 2;

private final Map<Animatronics, Temporizador> relogios = new HashMap<>();
private Temporizador relogioFox;
private Temporizador relogioMangle;

private double intervaloDe(String nome) {
    switch (nome) {
        case "Bonnie": return 7;
        case "Chica":  return 8;
        case "Freddy": return 10;
        default:       return 10;
    }
}

private void configurarRelogios() {
    for (Animatronics a : animatronicos) {
        relogios.put(a, new Temporizador(intervaloDe(a.getNome()), 0.2));
    }
    relogioFox    = new Temporizador(9, 0.2);
    relogioMangle = new Temporizador(11, 0.2);
}

private int baseDe(String nome) {
    switch (nome) {
        case "Bonnie": return Noite.bonnie();
        case "Chica":  return Noite.chica();
        case "Freddy": return Noite.freddy();
        default:       return 0;
    }
}

private void subirDificuldade() {
    if (Noite.isCustom()) return;
    int bonus = horaAtual / HORAS_POR_NIVEL;

    for (Animatronics a : animatronicos) {
        int base = baseDe(a.getNome());
        if (base > 0) a.setNivelIA(base + bonus);
    }
    if (Noite.fox() > 0)    fox.setNivelIA(Noite.fox() + bonus);
    if (Noite.mangle() > 0) mangle.setNivelIA(Noite.mangle() + bonus);
}

private void atualizarJanela() {
    boolean naJanela = mangle.isNaJanela();
    camadaMangleEscuro.setVisible(naJanela);
    camadaMangleLuz.setVisible(false);
    janelaLabel.setText("");
}

private void verificarAtaqueFreddy() {
    if (encerrado || camerasAbertas || apagao) return;

    boolean congelado = System.currentTimeMillis() - ultimoOlharFreddy < CONGELA_FREDDY_MS;
    if (!congelado && freddy.getLocal().equals("CAM10")) {
        gameOver("freddy");
    }
}

    @FXML
    private void piscarLanterna() {
        if (energia <= 0 || camerasAbertas) return;

        if (!Inventario.ativo(Inventario.Item.LANTERNA) && energia > 0.1) energia -= 0.1;
        energiaLabel.setText("ENERGIA: " + (int) energia + "%");

       
        ColorAdjust clarao = new ColorAdjust(0, 0, 0.6, 0);
        ImageView[] iluminados = { imagemAtual, camadaPortaEsq, camadaPortaDir, camadaMangleEscuro };
        for (ImageView v : iluminados) v.setEffect(clarao);

        PauseTransition fim = new PauseTransition(Duration.millis(200));
        fim.setOnFinished(ev -> {
            for (ImageView v : iluminados) v.setEffect(null);
        });
        fim.play();

        boolean fugiu = mangle.iluminar();
        if (fugiu) {
        
            PauseTransition limpar = new PauseTransition(Duration.seconds(2));
            limpar.setOnFinished(ev -> statusLabel.setText(""));
            limpar.play();

          
            PauseTransition sumir = new PauseTransition(Duration.millis(220));
            sumir.setOnFinished(ev -> atualizarJanela());
            sumir.play();
        } else {
            atualizarJanela();
        }
    }
private String formatarHora(int hora) {
    return (hora == 0 ? 12 : hora) + " AM";
}

    @FXML
    public void initialize() {
        tela.setStyle("-fx-background-color: black;");
          if (jogoInicializado) {
        return;
    }

    jogoInicializado = true;

    tela.sceneProperty().addListener((obs, antiga, nova) -> {
    if (antiga != null) {
        antiga.removeEventFilter(KeyEvent.KEY_PRESSED, teclaPressionada);
        antiga.removeEventFilter(KeyEvent.KEY_RELEASED, teclaSolta);
    }
    if (nova != null) {
        nova.addEventFilter(KeyEvent.KEY_PRESSED, teclaPressionada);
        nova.addEventFilter(KeyEvent.KEY_RELEASED, teclaSolta);
    }
});

        energia = 100;
        Inventario.ativarParaNoite(Noite.isCustom());

        dinheiroLabel = new Label();
        dinheiroLabel.setLayoutX(25);
        dinheiroLabel.setLayoutY(603);
        dinheiroLabel.setStyle("-fx-text-fill: #ffe066; -fx-font-size: 16px; -fx-font-weight: bold;");
        tela.getChildren().add(dinheiroLabel);
        atualizarDinheiro(0);

     relogioLabel.setText(formatarHora(0));
    segundosNoite = 0;
   horaAtual = 0;
        energiaLabel.setText("ENERGIA: 100%");
       statusLabel.setText("");
if (!Noite.isCustom()) {
    ImageView capa = new ImageView(new Image(
            getClass().getResource("/com/mycompany/jogo/noite" + noite + ".png").toExternalForm()));
    capa.setFitWidth(1000);
    capa.setFitHeight(650);
    tela.getChildren().add(capa);
    javafx.application.Platform.runLater(capa::toFront);

    PauseTransition tirarCapa = new PauseTransition(Duration.seconds(3));
    tirarCapa.setOnFinished(ev -> tela.getChildren().remove(capa));
    tirarCapa.play();
};

    camadasAnimatronics = Map.of(
    "Bonnie", camadaBonnie,
    "Chica",  camadaChica,
    "Freddy", camadaFreddy
);
      
        camadaBonnie.opacityProperty().bind(camadaLuzEsq.opacityProperty());
        camadaChica.opacityProperty().bind(camadaLuzDir.opacityProperty());
        camadaFreddy.opacityProperty().bind(camadaLuzDir.opacityProperty());

        atualizarImagemPortas();
        configurarRelogios();

        consumo = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {

                segundosNoite++;

   if (segundosNoite % SEGUNDOS_POR_HORA == 0) {

    horaAtual++;
subirDificuldade();
pagarHora();
}

    if (horaAtual >= 6) {

        relogioLabel.setText("6 AM");

        concluirNoite();
        return;
    }

   relogioLabel.setText(formatarHora(horaAtual));

                if (energia <= 0) {

                    return;
                }

                double gasto = 0.1;
                double custoPorta = Inventario.ativo(Inventario.Item.MOLAS) ? 0.1 : 0.2;

                if (portaEsquerda) {
                    gasto += custoPorta;
                }

                if (portaDireita) {
                    gasto += custoPorta;
                }

                if (camerasAbertas) {
                    gasto += 0.1;
                }

                if  (luzEsquerda)
                    {
                     gasto += 0.1;
                        }
               if (luzDireita)  {
                   gasto += 0.1;
                        }

                if (Inventario.ativo(Inventario.Item.PILHAS)) gasto *= 0.8;
                energia -= gasto * com.mycompany.jogo.model.Progresso.fatorEnergia();

                if (energia <= 0) {
                    energia = 0;

                    energiaLabel.setText("ENERGIA: 0%");
                    statusLabel.setText("SEM ENERGIA!");

                 portaEsquerda = false;
                 portaDireita = false;
                 atualizarImagemPortas();

                 luzEsquerda = false;
                 luzDireita = false;
                 atualizarLuz();
                 iniciarApagao();
                    return;
                }

                energiaLabel.setText(
                    "ENERGIA: " + (int) energia + "%"
                );
            })
        );

        consumo.setCycleCount(Timeline.INDEFINITE);
        consumo.play();

ia = new Timeline(new KeyFrame(Duration.seconds(PASSO_IA), e -> {
    boolean mudou = false;

    for (Animatronics a : animatronicos) {
        if (!relogios.get(a).tick(PASSO_IA)) continue;
        mudou = true;

        boolean fechada = a.isLadoEsquerdo() ? portaEsquerda : portaDireita;
        Animatronics.Resultado r;

        if (a instanceof Freddy) {
            Freddy f = (Freddy) a;
            boolean observado = camerasAbertas
                    && cameraController != null
                    && cameraController.getCameraAtual().equals(f.getLocal());

            if (observado) ultimoOlharFreddy = System.currentTimeMillis();
            if (System.currentTimeMillis() - ultimoOlharFreddy < CONGELA_FREDDY_MS) continue;

            verificarAtaqueFreddy();
            if (encerrado) return;

            r = f.tick(fechada, observado, camerasAbertas);
            verificarAtaqueFreddy();
            if (encerrado) return;

            if (r == Animatronics.Resultado.MOVEU) {
                statusLabel.setText("Você ouviu uma risada...");
                PauseTransition limparRisada = new PauseTransition(Duration.seconds(2));
                limparRisada.setOnFinished(ev -> statusLabel.setText(""));
                limparRisada.play();
            }
        } else {
            r = a.tick(fechada);
        }

        if (r == Animatronics.Resultado.JUMPSCARE) {
            gameOver(a.getNome());
            return;
        }
    }

    if (relogioFox.tick(PASSO_IA)) {
        mudou = true;

        boolean olhandoCove = camerasAbertas
                && cameraController != null
                && cameraController.getCameraAtual().equals("CAM06");

        Fox.Resultado rf = fox.tick(portaEsquerda, olhandoCove);

        if (rf == Fox.Resultado.JUMPSCARE) {
            gameOver("fox");
            return;
        }

        if (rf == Fox.Resultado.BLOQUEADO) {
            energia = Math.max(1, energia - fox.consumirBatida());
            energiaLabel.setText("ENERGIA: " + (int) energia + "%");

            statusLabel.setText("BAM! Fox bateu na porta!");
            PauseTransition limpar = new PauseTransition(Duration.seconds(2));
            limpar.setOnFinished(ev -> statusLabel.setText(""));
            limpar.play();
        }
    }

    if (relogioMangle.tick(PASSO_IA)) {
        mudou = true;

        Mangle.Resultado rm = mangle.tick();

        if (rm == Mangle.Resultado.JUMPSCARE) {
            gameOver("mangle");
            return;
        }
    }

    if (mudou) {
        atualizarJanela();
        atualizarLuz();
        if (camerasAbertas && cameraController != null) {
            cameraController.atualizar();
        }
    }
}));
ia.setCycleCount(Timeline.INDEFINITE);
ia.play();
    }

public void setCamerasAbertas(boolean estado) {
    if (!estado && cameraController != null
            && cameraController.getCameraAtual().equals(freddy.getLocal())) {
        ultimoOlharFreddy = System.currentTimeMillis();
    }
    camerasAbertas = estado;
    if (!estado) cameraController = null;

    if (!estado) {
        PauseTransition atraso = new PauseTransition(
                Duration.millis(1500 + Math.random() * 2500));
        atraso.setOnFinished(ev -> verificarAtaqueFreddy());
        atraso.play();
    }
}

public List<Animatronics> getAnimatronicosEm(String local) {
    return animatronicos.stream()
            .filter(a -> a.getLocal().equals(local))
            .collect(java.util.stream.Collectors.toList());
}

    private String ultimaCamera = "CAM 01";

public String getUltimaCamera() {
    return ultimaCamera;
}

public void setUltimaCamera(String camera) {
    String anterior = this.ultimaCamera.replace(" ", "");
    String nova = camera.replace(" ", "");

    if (anterior.equals(freddy.getLocal()) || nova.equals(freddy.getLocal())) {
        ultimoOlharFreddy = System.currentTimeMillis();
    }
    this.ultimaCamera = camera;
}

    private void voltarAoMenu() {
    com.mycompany.jogo.model.Progresso.fimDeRun(noite, false);
    try {
        Parent menu = FXMLLoader.load(
            getClass().getResource("/com/mycompany/jogo/menu.fxml"));
        tela.getScene().setRoot(menu);
    } catch (IOException e) {
        e.printStackTrace();
    }
}

private void atualizarDinheiro(int ganho) {
    if (dinheiroLabel == null) return;
    if (Noite.isCustom()) {
        dinheiroLabel.setText("");
        return;
    }
    dinheiroLabel.setText("R$ " + Inventario.getDinheiro()
            + (ganho > 0 ? "   (+" + ganho + ")" : ""));
    if (ganho > 0) {
        PauseTransition volta = new PauseTransition(Duration.seconds(2));
        volta.setOnFinished(ev -> atualizarDinheiro(0));
        volta.play();
    }
}

private void pagarHora() {
    if (Noite.isCustom() || encerrado) return;
    Inventario.receberPorHora();
    atualizarDinheiro(Inventario.SALARIO_POR_HORA);
}

private PauseTransition passo(double segundos, Runnable acao) {
    PauseTransition p = new PauseTransition(Duration.seconds(segundos));
    p.setOnFinished(e -> { if (!encerrado) acao.run(); });
    return p;
}

private void iniciarApagao() {
    if (apagao || encerrado) return;
    apagao = true;

    if (camerasAbertas && cameraController != null) cameraController.fecharMonitor();

    ia.stop();
    for (ImageView v : camadasAnimatronics.values()) v.setVisible(false);
   
    camadaFreddy.opacityProperty().unbind();
    camadaFreddy.setOpacity(1);
    camadaMangleEscuro.setVisible(false);
    camadaMangleLuz.setVisible(false);
    luzLabel.setText("");
    janelaLabel.setText("");
    statusLabel.setText("SEM ENERGIA!");

    if (escuridao == null) {
        escuridao = new Rectangle(1000, 650, Color.BLACK);
        escuridao.widthProperty().bind(tela.widthProperty());
        escuridao.heightProperty().bind(tela.heightProperty());
        escuridao.setMouseTransparent(true);
        escuridao.setOpacity(0);
        tela.getChildren().add(tela.getChildren().indexOf(camadaFreddy), escuridao);
    }

    sequenciaApagao = new SequentialTransition();

    sequenciaApagao.getChildren().add(new Timeline(new KeyFrame(Duration.seconds(1.5),
            new KeyValue(escuridao.opacityProperty(), 0.88))));

    sequenciaApagao.getChildren().add(passo(2.0 + Math.random() * 2.0,
            () -> statusLabel.setText("Uma musiquinha de caixa de música começa a tocar...")));

    int piscadas = 3 + (int) (Math.random() * 3);
    for (int i = 0; i < piscadas; i++) {
        sequenciaApagao.getChildren().add(passo(0.4 + Math.random() * 0.6, () -> camadaFreddy.setVisible(true)));
        sequenciaApagao.getChildren().add(passo(0.12 + Math.random() * 0.15, () -> camadaFreddy.setVisible(false)));
    }

    sequenciaApagao.getChildren().add(passo(0.5, () -> {
        camadaFreddy.setVisible(false);
        escuridao.setOpacity(1);
        statusLabel.setText("");
    }));

    sequenciaApagao.getChildren().add(passo(4.0 + Math.random() * 4.0, this::jumpscareApagao));

    sequenciaApagao.play();
}

private void jumpscareApagao() {
    if (encerrado) return;
    gameOver("freddy");
}

private void pararApagao() {
    if (sequenciaApagao != null) sequenciaApagao.stop();
}


private static final String PASTA_JUMPSCARE = "/com/mycompany/jogo/jumpscare/";
private static final double ESCALA_INICIAL = 0.2;  
private static final double ESCALA_FINAL = 1.8;      
private static final double TEMPO_CRESCENDO = 0.6;
private static final double TEMPO_PARADO = 1.4;      

private void mostrarJumpscare(String quem) {
    java.net.URL url = getClass().getResource(PASTA_JUMPSCARE + quem.toLowerCase(java.util.Locale.ROOT) + ".png");
    if (url == null) url = getClass().getResource(PASTA_JUMPSCARE + "padrao.png");

    ImageView susto = new ImageView(new Image(url.toExternalForm()));
    susto.setFitWidth(1000);
    susto.setFitHeight(650);
    susto.setPreserveRatio(true);
    susto.setScaleX(ESCALA_INICIAL);
    susto.setScaleY(ESCALA_INICIAL);

    javafx.scene.layout.StackPane area = new javafx.scene.layout.StackPane(susto);
    area.setStyle("-fx-background-color: black;");
    area.setMinSize(1000, 650);
    area.setPrefSize(1000, 650);
    area.setMaxSize(1000, 650);
    area.setClip(new Rectangle(1000, 650));
    tela.getChildren().add(area);

    Timeline crescer = new Timeline(new KeyFrame(Duration.seconds(TEMPO_CRESCENDO),
            new KeyValue(susto.scaleXProperty(), ESCALA_FINAL, javafx.animation.Interpolator.EASE_IN),
            new KeyValue(susto.scaleYProperty(), ESCALA_FINAL, javafx.animation.Interpolator.EASE_IN)));

    SequentialTransition sequencia = new SequentialTransition(
            crescer, new PauseTransition(Duration.seconds(TEMPO_PARADO)));
    sequencia.setOnFinished(e -> voltarAoMenu());
    sequencia.play();
}

private void gameOver(String quem) {
    if (encerrado) return;
    encerrado = true;
    pararApagao();
    ia.stop();
    consumo.stop();
    if (camerasAbertas && cameraController != null) cameraController.fecharMonitor();
    mostrarJumpscare(quem);
}

   private void concluirNoite() {

    consumo.stop();
     encerrado = true;
    pararApagao();
    if (escuridao != null) escuridao.setOpacity(0);
    camadaFreddy.setVisible(false);

    statusLabel.setText("6 AM - NOITE CONCLUÍDA!");
    com.mycompany.jogo.model.Progresso.fimDeRun(noite, true);

    Image gif = new Image(
        getClass().getResource("/com/mycompany/jogo/fnaf-6am.gif").toExternalForm()
    );

    ImageView animacao = new ImageView(gif);

    animacao.setFitWidth(tela.getWidth());
    animacao.setFitHeight(tela.getHeight());
    animacao.setPreserveRatio(false);

    tela.getChildren().add(animacao);

    AnchorPane.setTopAnchor(animacao, 0.0);
    AnchorPane.setBottomAnchor(animacao, 0.0);
    AnchorPane.setLeftAnchor(animacao, 0.0);
    AnchorPane.setRightAnchor(animacao, 0.0);

  Timeline voltarMenu = new Timeline(
    new KeyFrame(Duration.seconds(4), event -> {
        try {
          if (Noite.isCustom() || Noite.isUltimaNoite()) {
    if (!Noite.isCustom()) com.mycompany.jogo.model.Progresso.apagarJogoSalvo();
    Noite.reiniciar();
    App.setRoot("menu");
} else {

    Noite.avancar();
    com.mycompany.jogo.model.Progresso.salvarJogo();
    App.setRoot("mundo");
}
        } catch (IOException e) {
    e.printStackTrace();
    try { App.setRoot("menu"); } catch (IOException ex) { ex.printStackTrace(); }
}
    })
);
     ia.stop();
    voltarMenu.play();

}

 private void atualizarImagemPortas() {
    definirCamada(camadaPortaEsq, portaEsquerda, true);
    definirCamada(camadaPortaDir, portaDireita, true);
    definirCamada(camadaLuzEsq, luzEsquerda, false);
    definirCamada(camadaLuzDir, luzDireita, false);
    imagemAtual = imagemFundo;
}

private void definirCamada(ImageView v, boolean ligada, boolean ehPorta) {
    if (Boolean.TRUE.equals(v.getUserData()) == ligada) return;
    v.setUserData(ligada);

    Object anterior = v.getProperties().get("anim");
    if (anterior instanceof Timeline) ((Timeline) anterior).stop();

    Timeline anim;
    if (ehPorta) {
        Rectangle clip = new Rectangle(1000, ligada ? 0 : 650);
        v.setClip(clip);
        v.setOpacity(1);
        v.setVisible(true);
        anim = new Timeline(new KeyFrame(Duration.millis(80),
                new KeyValue(clip.heightProperty(), ligada ? 650 : 0)));
    } else {
        v.setVisible(true);
        if (ligada) {
            anim = new Timeline(
                new KeyFrame(Duration.millis(0),   new KeyValue(v.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(60),  new KeyValue(v.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(100), new KeyValue(v.opacityProperty(), 0.4)),
                new KeyFrame(Duration.millis(160), new KeyValue(v.opacityProperty(), 1))
            );
        } else {
            anim = new Timeline(new KeyFrame(Duration.millis(150),
                    new KeyValue(v.opacityProperty(), 0)));
        }
    }

    if (!ligada) {
        anim.setOnFinished(e -> v.setVisible(false));
    } else {
        anim.setOnFinished(e -> v.setClip(null));
    }

    v.getProperties().put("anim", anim);
    anim.play();
}

    @FXML
    private void moverVisao(MouseEvent event) {
        if (tela == null || camerasAbertas) return;

        double x = Math.max(-15, Math.min(15, (tela.getWidth() / 2 - event.getX()) * 0.025));
        double y = Math.max(-8,  Math.min(8,  (tela.getHeight() / 2 - event.getY()) * 0.015));

        ImageView[] camadas = {
            imagemFundo, camadaMangleEscuro, camadaMangleLuz,
            camadaLuzEsq, camadaLuzDir,
            camadaBonnie, camadaChica, camadaFreddy,
            camadaPortaEsq, camadaPortaDir
        };
        for (ImageView v : camadas) {
            if (v == null) continue;
            v.setTranslateX(x);
            v.setTranslateY(y);
        }
    }

    @FXML
    private void clicarPortaEsquerda() {

        if (energia <= 0) {
            return;
        }

        portaEsquerda = !portaEsquerda;

        atualizarImagemPortas();

        statusLabel.setText(portaEsquerda? " " : "");
    }

    @FXML
    private void clicarPortaDireita() {

        if (energia <= 0) {
            return;
        }

        portaDireita = !portaDireita;

        atualizarImagemPortas();

        statusLabel.setText(
            portaDireita? "": ""
        );
    }

    @FXML private void acenderLuzEsquerda() {
    if (energia <= 0 || camerasAbertas) return;
    luzEsquerda = true;
    atualizarLuz();
}
@FXML private void apagarLuzEsquerda() {
    luzEsquerda = false;
    atualizarLuz();
}
@FXML private void acenderLuzDireita() {
    if (energia <= 0 || camerasAbertas) return;
    luzDireita = true;
    atualizarLuz();
}
@FXML private void apagarLuzDireita() {
    luzDireita = false;
    atualizarLuz();
}

private void definirAnimatronic(ImageView v, boolean visivel) {
    Object pendente = v.getProperties().get("ocultar");
    if (visivel) {
        if (pendente instanceof PauseTransition) ((PauseTransition) pendente).stop();
        v.getProperties().remove("ocultar");
        v.setVisible(true);
    } else if (v.isVisible() && pendente == null) {
        PauseTransition p = new PauseTransition(Duration.millis(160));
        p.setOnFinished(e -> {
            v.setVisible(false);
            v.getProperties().remove("ocultar");
        });
        v.getProperties().put("ocultar", p);
        p.play();
    }
}

private void atualizarLuz() {
    atualizarImagemPortas();
    java.util.List<String> msgs = new java.util.ArrayList<>();
    for (Animatronics a : animatronicos) {
        boolean luz = a.isLadoEsquerdo() ? luzEsquerda : luzDireita;
        boolean naPorta = luz && a.isNaPorta();

        ImageView camada = camadasAnimatronics.get(a.getNome());
        if (camada != null) definirAnimatronic(camada, naPorta);

    }
    luzLabel.setText(String.join("\n", msgs));
}

@FXML
private void abrirCameras() {

    luzEsquerda = false;
    luzDireita = false;
    atualizarLuz();
    if (energia <= 0 || camerasAbertas) {
        return;
    }

    try {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/mycompany/jogo/camera.fxml")
        );

        painelCamera = loader.load();

        CameraController controller = loader.getController();

        cameraController = controller;

     controller.setPainelPrincipal(tela, painelCamera, this);

        camerasAbertas = true;

        tela.getChildren().add(painelCamera);

        AnchorPane.setTopAnchor(painelCamera, 0.0);
        AnchorPane.setBottomAnchor(painelCamera, 0.0);
        AnchorPane.setLeftAnchor(painelCamera, 0.0);
        AnchorPane.setRightAnchor(painelCamera, 0.0);

    } catch (IOException e) {
        e.printStackTrace();
    }
}

private void alternarCameras() {
    if (camerasAbertas && cameraController != null) {
        cameraController.fecharMonitor();
    } else {
        abrirCameras();
    }
}

private final EventHandler<KeyEvent> teclaPressionada = e -> {
    if (e.getCode() == KeyCode.SPACE) {
        e.consume();
        if (!espacoPressionado && !encerrado) {
            espacoPressionado = true;
            alternarCameras();
        }
    }
};

private final EventHandler<KeyEvent> teclaSolta = e -> {
    if (e.getCode() == KeyCode.SPACE) {
        e.consume();
        espacoPressionado = false;
    }
};

}