package com.mycompany.jogo.controller;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import com.mycompany.jogo.model.Animatronics;
import com.mycompany.jogo.model.Fox;

public class CameraController {

    @FXML private Label nomeCamera;

    @FXML
            private Button cam01;
    @FXML
    private Button cam02;
    @FXML
    private Button cam03;
    @FXML
    private Button cam04;
    @FXML
    private Button cam05;
    @FXML
    private Button cam06;
    @FXML
    private Button cam07;
    @FXML
    private Button cam08;
    @FXML
    private Button cam09;
        @FXML
    private Button cam10;
            @FXML
    private Button cam11;
    @FXML

    private AnchorPane painelPrincipal;
     @FXML
   private Parent painelCamera;
    @FXML
   private GameController gameController;

    @FXML private Label ocupantesLabel;
private String cameraAtual = "CAM 01";

private javafx.scene.layout.Pane camadasBonecos;
private javafx.scene.layout.Pane fundoCamera;
private final java.util.Map<String, javafx.scene.image.Image> cacheCamadas = new java.util.HashMap<>();

    @FXML
    public void initialize() {
        javafx.scene.layout.Pane painel = (javafx.scene.layout.Pane) imagemCamera.getParent();
        imagemCamera.fitWidthProperty().bind(painel.widthProperty());
        imagemCamera.fitHeightProperty().bind(painel.heightProperty());
        ligarEstatica(painel);
                fundoCamera = painel;
        camadasBonecos = new javafx.scene.layout.Pane();
        camadasBonecos.setMouseTransparent(true);
        camadasBonecos.setManaged(false);
        painel.getChildren().add(painel.getChildren().indexOf(estatica), camadasBonecos);
        selecionar(cam01, "CAM 01");
    }

    @FXML
    private javafx.scene.image.ImageView imagemCamera;

    @FXML
    private javafx.scene.image.ImageView estatica;
    private double forca = 0.12;

    private static javafx.scene.image.WritableImage ruido;

    private static javafx.scene.image.Image ruido() {
        if (ruido == null) {
            java.util.Random r = new java.util.Random();
            int[] pixels = new int[640 * 400];
            for (int i = 0; i < pixels.length; i++) {
                pixels[i] = 0xff000000 | r.nextInt(256) * 0x010101;
            }
            ruido = new javafx.scene.image.WritableImage(640, 400);
            ruido.getPixelWriter().setPixels(0, 0, 640, 400,
                    javafx.scene.image.PixelFormat.getIntArgbInstance(), pixels, 0, 640);
        }
        return ruido;
    }

    private void ligarEstatica(javafx.scene.layout.Pane painel) {
        java.util.Random sorteio = new java.util.Random();
        estatica.fitWidthProperty().bind(painel.widthProperty());
        estatica.fitHeightProperty().bind(painel.heightProperty());
        estatica.setImage(ruido());

        javafx.animation.AnimationTimer chiado = new javafx.animation.AnimationTimer() {
            private long ultimo;

            @Override
            public void handle(long agora) {
                if (agora - ultimo < 30_000_000) return;
                ultimo = agora;
                estatica.setViewport(new javafx.geometry.Rectangle2D(
                        sorteio.nextInt(320), sorteio.nextInt(200), 320, 200));
                forca = Math.max(0.12, forca - 0.04);
                estatica.setOpacity(forca);
            }
        };
        estatica.sceneProperty().addListener((obs, antes, agora) -> {
            if (agora == null) chiado.stop();
            else chiado.start();
        });
    }

    private String imagemAtual = "";

    private void mostrarImagem(String local) {
        String arquivo = local;
        if (local.equals("CAM06") && gameController.getEstagioFox() > 0) {
            arquivo = "CAM06_" + gameController.getEstagioFox();
        }
        if (arquivo.equals(imagemAtual)) return;
        imagemAtual = arquivo;
        java.net.URL url = getClass().getResource("/com/mycompany/jogo/" + arquivo + ".png");
        imagemCamera.setImage(url == null ? null : new javafx.scene.image.Image(url.toExternalForm()));
    }

    private void selecionar(Button botao, String nome) {

        nomeCamera.setText(rotuloDe(nome));
        forca = 0.7;
        cameraAtual = nome;

if (gameController != null) {
    gameController.setUltimaCamera(nome);
}
atualizar();

        Button[] cameras = {
            cam01, cam02, cam03,
            cam04, cam05, cam06,
            cam07, cam08, cam09,
            cam10,cam11,
        };

        for (Button camera : cameras) {
            camera.setStyle(
                "-fx-background-color: #292929;" +
                "-fx-text-fill: white;" +
                "-fx-text-alignment: center;" +
                "-fx-border-color: #777777;"
            );
        }

        botao.setStyle(
            "-fx-background-color: #00aa44;" +
            "-fx-text-fill: white;" +
            "-fx-text-alignment: center;" +
            "-fx-border-color: white;" +
            "-fx-border-width: 2;"
        );
    }

public void atualizar() {
     
    if (gameController == null || ocupantesLabel == null) return;

    String local = cameraAtual.replace(" ", "");
    // Fox correndo: a CAM08 fica só na estática, igual à CAM07
    if (local.equals("CAM08") && gameController.isFoxCorrendo()) local = "CAM07";
    mostrarImagem(local);
    if (!gameController.isFoxCorrendo()) foxAnimTocada = false;
    var presentes = gameController.getAnimatronicosEm(local);

    // Fox só é usado para decidir se desenha a imagem dele correndo; o texto não aparece mais.
    String foxMsg = gameController.getMensagemFox(local);

    desenharCamadas(local, presentes, foxMsg);
    ocupantesLabel.setText("");
}

private javafx.scene.image.Image camada(String nome) {
    if (cacheCamadas.containsKey(nome)) return cacheCamadas.get(nome);
    java.net.URL url = getClass().getResource("/com/mycompany/jogo/" + nome + ".png");
    javafx.scene.image.Image img = url == null ? null : new javafx.scene.image.Image(url.toExternalForm());
    cacheCamadas.put(nome, img);
    return img;
}


private static final java.util.Set<String> IMAGENS_DE_AUSENCIA = java.util.Set.of("CAM01_Bonnie", "CAM01_Chica", "CAM01_Freddy");

private void adicionarCamada(String nomeImagem) {
    javafx.scene.image.Image img = camada(nomeImagem);
    if (img == null) return;
    javafx.scene.image.ImageView v = new javafx.scene.image.ImageView(img);
    v.setPreserveRatio(false);
    v.setMouseTransparent(true);
    v.fitWidthProperty().bind(fundoCamera.widthProperty());
    v.fitHeightProperty().bind(fundoCamera.heightProperty());
    camadasBonecos.getChildren().add(v);
}

// ---- Fox correndo pelo corredor (CAM08) ----
private static final int FRAMES_FOX = 16;
private static final double DURACAO_CORRIDA_FOX = 2.4;   // segundos que ele leva até passar pela câmera
private static final double MS_POR_FRAME_FOX = 100;      // velocidade da animação das pernas

private javafx.animation.Timeline animFox;
private javafx.scene.image.ImageView viewFox;
private boolean foxAnimTocada = false;

private void pararCorridaFox() {
    if (animFox != null) { animFox.stop(); animFox = null; }
    if (viewFox != null && camadasBonecos != null) camadasBonecos.getChildren().remove(viewFox);
    viewFox = null;
}

private void iniciarCorridaFox() {
    if (animFox != null || foxAnimTocada) return;

    java.util.List<javafx.scene.image.Image> frames = new java.util.ArrayList<>();
    for (int i = 0; i < FRAMES_FOX; i++) {
        javafx.scene.image.Image img = camada(String.format("fox_run_%02d", i));
        if (img == null) {                     // frames não encontrados: avisa no console e não faz nada
            System.err.println("[Fox] imagem não encontrada: /com/mycompany/jogo/"
                    + String.format("fox_run_%02d", i) + ".png");
            return;
        }
        frames.add(img);
    }
    final double aspecto = frames.get(0).getWidth() / frames.get(0).getHeight();
    final long inicio = System.nanoTime();

    viewFox = new javafx.scene.image.ImageView(frames.get(0));
    viewFox.setPreserveRatio(true);
    viewFox.setSmooth(true);
    viewFox.setMouseTransparent(true);
    viewFox.setOpacity(0);
    javafx.scene.effect.ColorAdjust escurecer = new javafx.scene.effect.ColorAdjust();
    escurecer.setBrightness(-0.45);     // combina com o corredor escuro
    escurecer.setSaturation(-0.15);
    viewFox.setEffect(escurecer);
    camadasBonecos.getChildren().add(viewFox);

    javafx.beans.property.SimpleDoubleProperty prog = new javafx.beans.property.SimpleDoubleProperty(0);
    prog.addListener((obs, antigo, novoVal) -> {
        if (viewFox == null) return;
        double p = novoVal.doubleValue();
        double W = fundoCamera.getWidth(), H = fundoCamera.getHeight();

        long ms = (System.nanoTime() - inicio) / 1_000_000L;
        viewFox.setImage(frames.get((int) (ms / MS_POR_FRAME_FOX) % FRAMES_FOX));

        // longe (fundo do corredor, à direita) -> perto (embaixo, no centro)
        double altura = H * (0.14 + (0.80 - 0.14) * p);
        double centroX = W * (0.66 + (0.50 - 0.66) * p);
        double base    = H * (0.40 + (1.00 - 0.40) * p);
        viewFox.setFitHeight(altura);
        viewFox.setX(centroX - altura * aspecto / 2);
        viewFox.setY(base - altura);

        // aparece rápido no fundo e some no final (esconde a baixa resolução de perto)
        viewFox.setOpacity(Math.min(1, p / 0.08) * Math.min(1, (1 - p) / 0.15));
    });

    animFox = new javafx.animation.Timeline(
        new javafx.animation.KeyFrame(javafx.util.Duration.ZERO,
            new javafx.animation.KeyValue(prog, 0.0)),
        new javafx.animation.KeyFrame(javafx.util.Duration.seconds(DURACAO_CORRIDA_FOX),
            new javafx.animation.KeyValue(prog, 1.0, javafx.animation.Interpolator.EASE_IN)));
    animFox.setOnFinished(e -> { foxAnimTocada = true; pararCorridaFox(); });
    animFox.play();
}

private void desenharCamadas(String local, java.util.List<Animatronics> presentes, String foxMsg) {
    if (camadasBonecos == null) return;
    camadasBonecos.getChildren().clear();

    java.util.List<String> nomes = new java.util.ArrayList<>();
    for (Animatronics a : presentes) nomes.add(a.getNome());

    
    for (String chave : IMAGENS_DE_AUSENCIA) {
        if (!chave.startsWith(local + "_")) continue;
        String dono = chave.substring(local.length() + 1);
        if (!nomes.contains(dono)) adicionarCamada(chave);
    }

    // 2) imagens normais (animatronic aparece por cima do fundo)
    for (String nome : nomes) {
        String chave = local + "_" + nome;
        if (IMAGENS_DE_AUSENCIA.contains(chave)) continue;
        adicionarCamada(chave);
    }

    // 3) Fox correndo pelo corredor
    boolean foxCorrendoAqui = local.equals("CAM08")
            && foxMsg != null && foxMsg.toLowerCase().contains("correndo");
    if (!foxCorrendoAqui) {
        pararCorridaFox();
    } else if (animFox != null && viewFox != null) {
        camadasBonecos.getChildren().add(viewFox);   
    } else {
        iniciarCorridaFox();
    }
}

public String getCameraAtual() {
    return cameraAtual.replace(" ", "");
}

@FXML
public void fecharMonitor() {
    if (painelPrincipal != null && painelCamera != null) {
        painelPrincipal.getChildren().remove(painelCamera);
        painelCamera = null;
        gameController.setCamerasAbertas(false);
    }
}

public void setPainelPrincipal(AnchorPane principal, Parent camera, GameController aThis) {
    this.painelPrincipal = principal;
    this.painelCamera = camera;
    this.gameController = aThis;
    restaurarCamera(aThis.getUltimaCamera());
    atualizar();
}

    @FXML
    private void selecionarCamera01() {
        selecionar(cam01, "CAM 01");

    }

    @FXML
    private void selecionarCamera02() {
        selecionar(cam02, "CAM 02");

    }

    @FXML
    private void selecionarCamera03() {
        selecionar(cam03, "CAM 03");

    }

    @FXML
    private void selecionarCamera04() {
        selecionar(cam04, "CAM 04");

    }

    @FXML
    private void selecionarCamera05() {
        selecionar(cam05, "CAM 05");

    }

    @FXML
    private void selecionarCamera06() {
        selecionar(cam06, "CAM 06");

    }

    @FXML
    private void selecionarCamera07() {
        selecionar(cam07, "CAM 07");

    }

    @FXML
    private void selecionarCamera08() {
        selecionar(cam08, "CAM 08");

    }

    @FXML
    private void selecionarCamera09() {
        selecionar(cam09, "CAM 09");

    }

      @FXML
    private void selecionarCamera10() {
        selecionar(cam10, "CAM 10");

    }

      @FXML
    private void selecionarCamera11() {
        selecionar(cam11, "CAM 11");

    }

    private String rotuloDe(String nome) {
        return "CAM 02".equals(nome) ? "CAM 02 - FLIPERAMA" : nome;
    }

    private Button botaoDe(String nome) {
    switch (nome) {
        case "CAM 02": return cam02;
        case "CAM 03": return cam03;
        case "CAM 04": return cam04;
        case "CAM 05": return cam05;
        case "CAM 06": return cam06;
        case "CAM 07": return cam07;
        case "CAM 08": return cam08;
        case "CAM 09": return cam09;
        case "CAM 10": return cam10;
       case "CAM 11": return cam11;
        default:       return cam01;
    }
}

public void restaurarCamera(String nome) {
    selecionar(botaoDe(nome), nome);
}

}