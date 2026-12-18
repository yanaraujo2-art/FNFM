package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.model.Historias;
import com.mycompany.jogo.model.Inventario;
import com.mycompany.jogo.model.MapaMundo;
import com.mycompany.jogo.model.MapaMundo.Objeto;
import com.mycompany.jogo.model.MapaMundo.Sala;
import com.mycompany.jogo.model.Noite;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class MundoController {

   private static final int W0 = 160, H0 = 100;
   private int W = W0, H = H0;
    private static final String NOME_PIZZARIA = "PIZZARIA FAZZBEAR";
    private static final String NOME_LOJA = "LOJA DE FERRAMENTAS";

    @FXML private AnchorPane tela;
    @FXML private Canvas canvas;

    private static final String[] JOGADOR = {
        ".HHH.",
        "HSSSH",
        ".ESE.",
        ".SSS.",
        "BBBBB",
        ".BBB.",
    };

    private static final String[] JOGADOR_UNIFORME = {
        ".UYU.",
        "UUUUU",
        ".ESE.",
        ".SSS.",
        "MMTMM",
        ".MTM.",
    };
    private static final String[][] PERNAS = {
        {".P.P.", ".P.P."},
        {"P..P.", ".P..P"},
    };
    private static final String[] VENDEDOR = {
        ".VVV.",
        "VSSSV",
        ".ESE.",
        ".SSS.",
        "AAAAA",
        "AAAAA",
        ".P.P.",
        ".P.P.",
    };
    private static final String[] GERENTE = {
        ".hhh.",
        "hSSSh",
        ".ESE.",
        ".SSS.",
        "GGRGG",
        "GGRGG",
        ".P.P.",
        ".P.P.",
    };

    private static class Passo {
        final String nome, texto;
        final String[] opcoes;
        final Function<Integer, Passo[]> aoEscolher;

        Passo(String nome, String texto) { this(nome, texto, null, null); }

        Passo(String nome, String texto, String[] opcoes, Function<Integer, Passo[]> aoEscolher) {
            this.nome = nome;
            this.texto = texto;
            this.opcoes = opcoes;
            this.aoEscolher = aoEscolher;
        }
    }

    private static Passo narra(String t) { return new Passo(null, t); }
    private static Passo eu(String t) { return new Passo("Você", t); }
    private static Passo gerente(String t) { return new Passo("Gerente", t); }

    private final List<Passo> fila = new ArrayList<>();
    private int idx = -1;
    private double chars;
    private int sel;
    private Runnable aoFimDialogo;

    private final Set<KeyCode> teclas = new HashSet<>();
    private final Map<String, Color> cores = new HashMap<>();
    private final Random rng = new Random();

    private int noite;
    private boolean chuva;
    private MapaMundo casa, rua, beco, loja, pizzaria, mapa;
    private double px, py, camX, camY, tempo, andar;
    private boolean andando;
    private Objeto perto;
    private boolean gerenteFalou, portaPizzariaVista, telefoneOuvido, bilheteLido;

    private double fade = 1;
    private int fadeDir = -1;
    private Runnable aoEscurecer, aoClarear;

    private final double[] gx = new double[70], gy = new double[70];
    private AnimationTimer loop;

    private GraphicsContext g;
    private double p, ox, oy;

    @FXML
    public void initialize() {
        noite = Noite.getNoiteAtual();
        chuva = noite != 5;

        casa = MapaMundo.casa(noite);
        rua = MapaMundo.rua(noite);
        beco = MapaMundo.beco(noite);
        loja = MapaMundo.loja();
        pizzaria = MapaMundo.pizzaria(noite == 3);

        for (int i = 0; i < gx.length; i++) {
            gx[i] = rng.nextDouble() * (W + 20);
            gy[i] = rng.nextDouble() * H;
        }

        mapa = casa;
        if (Inventario.voltandoDaLoja && Inventario.noiteDaLoja == noite) {

            Inventario.voltandoDaLoja = false;
            boolean[] e = Inventario.estadoMundo;
            gerenteFalou = e[0];
            portaPizzariaVista = e[1];
            telefoneOuvido = e[2];
            bilheteLido = e[3];
            if (bilheteLido) rua.remover("bilhete");
            if (noite == 2 && gerenteFalou) rua.remover("gerente");
            mapa = loja;
            px = loja.spawnX;
            py = loja.spawnY;
            aoClarear = () -> falar(null, new Passo("Vendedor", "Volte sempre!"));
        } else if (noite == 1) {
            px = mapa.spawnX;
            py = mapa.spawnY;
            aoClarear = () -> falar(null,
                narra("Sete da noite. A chuva não para de bater na janela."),
                narra("Hoje começa o emprego novo. Melhor não chegar atrasado."));
        } else {

            px = 3 * MapaMundo.T;
            py = 5 * MapaMundo.T + 1;
            aoClarear = () -> falar(null, despertar());
        }
        atualizarCamera();

        canvas.widthProperty().bind(tela.widthProperty());
        canvas.heightProperty().bind(tela.heightProperty());
        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(e -> {
            if (teclas.add(e.getCode())) aoPressionar(e.getCode());
        });
        canvas.setOnKeyReleased(e -> teclas.remove(e.getCode()));
        Platform.runLater(canvas::requestFocus);

        loop = new AnimationTimer() {
            private long ultimo = -1;

            @Override
            public void handle(long agora) {
                if (ultimo < 0) ultimo = agora;
                double dt = Math.min((agora - ultimo) / 1e9, 0.05);
                ultimo = agora;
                atualizar(dt);
                desenhar();
            }
        };
        loop.start();
    }

    private boolean temChuva() {
        return "rua".equals(mapa.tema) || "beco".equals(mapa.tema);
    }

    private Passo[] despertar() {
        switch (noite) {
            case 2:
                return new Passo[]{narra("Você acorda num pulo, encharcado de suor. Lembrando da noite anterior"),
                    eu("Eles se mexeram, tenho certeza! Não foi imaginação. Um deles parou até na porta e ficou me olhando."),
                    eu("Que merda foi aquela? Será que aquele bixo realmente me atacaria?"),
                      eu("eu que não quero pagar para ver."),
                    eu("Eu definitivamente vou questionar o gerente hoje sobre isso..."),
                    narra("Você está hesitante, mas não pode deixar o emprego diante da situação atual."),
                   
                    eu("Só preciso aguentar até as seis da manhã e garantir que aquelas 'coisas' não entrem no meu escritório. Fechar as portas. Olhar as câmeras.")};
            case 3:
                return new Passo[]{narra("O despertador toca. Você dormiu o dia inteiro."),
                    eu("Mais um sonho estranho..."),
                    narra("Hora de voltar para a pizzaria.")};
            case 4:
                return new Passo[]{narra("Você acorda com a TV ligada, chiando."),
                    eu("O que esses sonhos querem dizer? Não tenho tempo para pensar nisso"),
                    narra("Noite 4. Melhor não se atrasar.")};
            default:
                return new Passo[]{narra("Você acorda estranhamente calmo. A chuva parou."),
                    eu("..."),
                    eu("Apenas mais uma noite e tudo terminará.")};
        }
    }

    private void falar(Runnable fim, Passo... passos) {
        fila.clear();
        fila.addAll(Arrays.asList(passos));
        idx = 0;
        chars = 0;
        sel = 0;
        aoFimDialogo = fim;
    }

    private boolean emDialogo() { return idx >= 0; }

    private Passo atual() { return fila.get(idx); }

    private void avancarDialogo() {
        Passo a = atual();
        if (chars < a.texto.length()) {
            chars = a.texto.length();
            return;
        }
        if (a.opcoes != null && a.aoEscolher != null) {
            Passo[] extra = a.aoEscolher.apply(sel);
            if (extra != null) fila.addAll(idx + 1, Arrays.asList(extra));
        }
        idx++;
        chars = 0;
        sel = 0;
        if (idx >= fila.size()) {
            idx = -1;
            fila.clear();
            Runnable f = aoFimDialogo;
            aoFimDialogo = null;
            if (f != null) f.run();
        }
    }

    private void aoPressionar(KeyCode c) {
        if (fadeDir != 0) return;
        boolean ok = c == KeyCode.E || c == KeyCode.ENTER || c == KeyCode.SPACE;

        if (emDialogo()) {
            Passo a = atual();
            boolean pronto = chars >= a.texto.length();
            if (pronto && a.opcoes != null) {
                if (c == KeyCode.UP || c == KeyCode.W)
                    sel = (sel + a.opcoes.length - 1) % a.opcoes.length;
                else if (c == KeyCode.DOWN || c == KeyCode.S)
                    sel = (sel + 1) % a.opcoes.length;
                else if (ok) avancarDialogo();
            } else if (ok) {
                avancarDialogo();
            }
            return;
        }
        if (ok && perto != null) interagir(perto);
    }

    private void interagir(Objeto o) {
        switch (o.id) {
            case "cama":
                falar(null, noite == 1
                    ? narra("Ainda não dá pra dormir. O primeiro turno começa hoje.")
                    : narra("Você dormiu mal de novo. Mas o aluguel não se paga sozinho."));

                break;
            case "tv":
                televisao();
                break;
            case "guarda_roupa":
                trocarDeRoupa();
                break;
            case "remedios":
                remedios();
                break;
            case "telefone":
                telefone();
                break;
            case "beco_entrada":
                irPara(beco, beco.spawnX, beco.spawnY, null);
                break;
            case "beco_saida":
                irPara(rua, rua.objeto("beco_entrada").x + 13, rua.spawnY, null);
                break;
            case "cacamba":
                falar(null, narra("A caçamba transborda. Cheiro de pizza estragada..."), narra("...e de alguma coisa pior."));
                break;
            case "lixeira":
                falar(null, noite >= 3
                    ? narra("Copos de festa, chapeuzinhos amassados... e um crachá de funcionário rasgado.")
                    : narra("Copos de festa e chapeuzinhos amassados. Nada além de lixo."));
                break;
            case "porta_fundos":
                portaDosFundos();
                break;
            case "gato":
                falar(null, narra("Um gato. Ou metade dele. A outra metade está um pouco mais adiante."),
                    narra("As marcas são de dentes. Dentes grandes demais, enfileirados demais."),
                    eu("Isso não foi um cachorro..."),
                    narra("As marcas no chão levam até a porta dos fundos da pizzaria."));
                break;
            case "bilhete":
                lerBilhete(null);
                break;
            case "vendedor":
                abrirLoja();
                break;
            case "anuncio":
                recadoDaMesa();
                break;
            case "cachorro":
                cachorro();
                break;
            case "mangle":
                mangle();
                break;
            case "casa_saida":
                irPara(rua, rua.spawnX, rua.spawnY, null);
                break;
            case "carro":
                falar(null, narra("O carro está parado há meses. Melhor ir a pé."));
                break;
            case "casa_porta":
                irPara(casa, 16 * MapaMundo.T + 5, 9 * MapaMundo.T, null);
                break;
            case "pizzaria_porta":
                entrarNaPizzaria();
                break;
            case "loja_porta":
                irPara(loja, loja.spawnX, loja.spawnY, null);
                break;
            case "loja_saida":
                irPara(rua, rua.objeto("loja_porta").x + 5.5, rua.spawnY, null);
                break;
            case "balcao_loja":
                abrirLoja();
                break;
            case "bolo":
                falar(null, narra("Um bolo de aniversário pela metade."),
                    eu("... Há quanto tempo este bolo está aqui?"));
                break;
            case "janela":
                olharJanela();
                break;
            case "pizzaria_saida":
                irPara(rua, rua.objeto("pizzaria_porta").x + 5.5, rua.spawnY, null);
                break;
            case "palco":
                falar(null, narra("Três silhuetas no palco, imóveis."), narra("Parece que elas te observam."),  narra("Você sente um cheiro ruim vindo deles."));
                break;
            case "cove":
                falar(null, narra("Uma cortina roxa. Uma placa: \"FORA DE SERVIÇO\"."),
                    narra("Algo roçou do outro lado do tecido... deve ser a imaginação."));
                break;
            case "gerente":
                falarComGerente(null);
                break;
            case "mesa_vigia":
                mesaDeSeguranca();
                break;
            case "gaveta":
                gaveta();
                break;
            case "fliper1": case "fliper2": case "fliper3":
            case "fliper4": case "fliper5": case "fliper6":
                fliperama(o.id);
                break;
            default:
                break;
        }
    }

    private void trocarDeRoupa() {
        Inventario.uniforme = !Inventario.uniforme;
        if (Inventario.uniforme) {
            falar(null, narra("Você veste o uniforme: camisa roxa, gravata preta e o chapéu de segurança."),
                eu("Pronto para o turno."));
        } else {
            falar(null, narra("Você troca o uniforme pelas roupas de casa."),
                eu("Muito mais confortável."));
        }
    }

    private void fliperama(String id) {
        switch (id) {
            case "fliper1":
                falar(null, narra("Um fliperama antigo. Na tela, um urso de cartola pula entre plataformas."),
                    narra("\"INSIRA UMA FICHA\". A ficha já está dentro."));
                break;
            case "fliper2":
                falar(null, narra("A tela mostra uma corrida. O carrinho vermelho bate na parede, de novo e de novo."),
                    narra("\"GAME OVER\" pisca no escuro."));
                break;
            case "fliper3":
                falar(null, narra("Uma máquina de pancadaria. O botão de soco está afundado, como se alguém tivesse batido com força."),
                    eu("Quem joga isso de madrugada?"));
                break;
            case "fliper4":
                falar(null, narra("A tela é um labirinto. Quatro fantasminhas perseguem uma bolinha amarela."),
                    narra("Um deles parece ter o contorno de um coelho."));
                break;
            case "fliper5":
                falar(null, narra("O fliperama está desligado, mas o reflexo na tela mostra algo parado atrás de você."),
                    eu("..."),
                    narra("Você olha para trás. Não há ninguém."));
                break;
            default:
                falar(null, narra("A máquina toca uma musiquinha de oito bits, bem baixinho."),
                    narra("Ninguém colocou uma ficha."));
                break;
        }
    }

    private boolean avisoUniformeDado;

    private void barrarSemUniforme() {
        boolean gerenteNaPorta = rua.objeto("gerente") != null;
        if (gerenteNaPorta) {
            if (!avisoUniformeDado) {
                falar(null,
                    gerente("Ei, ei, ei! Aonde você pensa que vai vestido assim?"),
                    gerente("Vigia entra uniformizado. Que tipo de profissonal é você?"),
                    gerente("O uniforme está no guarda-roupa da sua casa. Vá se trocar."));
            } else {
                falar(null,
                    gerente("Ainda de roupa de casa? Uniforme primeiro, depois a porta."));
            }
        } else {
            falar(null,
                narra("A porta não abre. Um aviso colado no vidro: \"ENTRADA SOMENTE UNIFORMIZADO\"."),
                eu("Preciso me trocar. O uniforme está no guarda-roupa lá de casa."));
        }
        avisoUniformeDado = true;
    }

    private void entrarNaPizzaria() {

        Runnable entrar = () -> {
            if (Inventario.uniforme) irPara(pizzaria, pizzaria.spawnX, pizzaria.spawnY, null);
            else barrarSemUniforme();
        };
        if (noite == 1 && !portaPizzariaVista) {
            portaPizzariaVista = true;
            falar(gerenteFalou ? entrar : () -> falarComGerente(entrar),
                narra("Chovia muito na noite em que você chegou."),
                eu("É aqui... o anúncio dizia \"vigia noturno, começo imediato\"."),
                narra("A porta está entreaberta. Lá dentro, só escuridão."));
        } else if (noite <= 2 && !gerenteFalou) {
            falarComGerente(entrar);
        } else if (noite == 3 && !bilheteLido) {
            lerBilhete(entrar);
        } else {
            entrar.run();
        }
    }

    private void falarComGerente(Runnable fim) {
        if (gerenteFalou) {
            falar(fim, gerente("O escritório fica no fim do corredor, lá embaixo."),
                gerente("Eu fico aqui na porta. Boa noite, e não tire os olhos das câmeras."));
            return;
        }
        gerenteFalou = true;
        if (noite == 2) {
            falar(() -> {
                    rua.remover("gerente");
                    perto = null;
                    if (fim != null) fim.run();
                },
                narra("O gerente está na porta de novo."),
                eu("Ei! A gente precisa conversar sobre ontem à noite."),
                eu("Os bonecos andam. Um deles parou na porta do escritório. Ficou me olhando."),
                gerente("...Eles ficam em modo livre de madrugada. Defeito no sistema. Nada demais."),
                new Passo("Você", "Defeito?!",
                    new String[]{"Eles queriam entrar! Eu vou embora.", "...Tudo bem. Eu preciso desse emprego."},
                    i -> {
                        if (i == 0) {
                            Historias.registrar("confrontou");
                            return new Passo[]{
                                gerente("Pode ir. Mas o pagamento é só no fim da semana. Se sair agora, sai sem nada."),
                                narra("Você pensa no aluguel. Nos remédios. Na geladeira vazia."),
                                eu("...Eu fico. Mas só até sexta.")};
                        }
                        Historias.registrar("conformou");
                        return new Passo[]{gerente("Isso. Feche as portas, vigie as câmeras e tudo fica bem.")};
                    }),
                gerente("Bem eu tenho que ir. Apenas... não deixem eles entrarem que tudo vai ficar bem, talvez."),
                narra("Ele abre o guarda-chuva e some na chuva, sem olhar para trás."),
                eu("Eles estão lá dentro. Esperando. E eu vou entrar mesmo assim."));
            return;
        }
        falar(fim,
            narra("Encostado na porta, um homem de terno segura um guarda-chuva."),
            gerente("Ah! Você deve ser o novo vigia. Estava te esperando."),
            new Passo("Gerente", "O trabalho é simples: fique no escritório e vigie as câmeras até as 6.",
                new String[]{"Parece fácil.", "Por que o último vigia saiu?"},
                i -> {
                    if (i == 0) {
                        Historias.registrar("aceitou");
                        return new Passo[]{gerente("Ótimo. Gosto de gente que não faz perguntas.")};
                    }
                    Historias.registrar("perguntou");
                    return new Passo[]{gerente("...Ele pediu demissão. Só isso. Não pergunte de novo.")};
                }),
            gerente("Eu não entro aí depois que escurece. Boa sorte."));
    }

    private void lerBilhete(Runnable fim) {
        boolean primeira = !bilheteLido;
        bilheteLido = true;
        if (primeira) {
            rua.remover("bilhete");
            perto = null;
        }
        falar(fim,
            narra("Não tem ninguém na porta. Só um bilhete colado no vidro, a letra tremida:"),
            narra("\"Não vou mais poder vir. A porta fica destrancada. Boa sorte. — G.\""),
            eu("...Ele nem teve coragem de aparecer."));
    }

    private void portaDosFundos() {
        switch (noite) {
            case 2:
                falar(null, narra("A porta dos fundos está entreaberta. Lá dentro, escuro total."),
                    narra("Algo grande se mexe do outro lado. Um rangido de metal."),
                    narra("A porta bate com força, sozinha. Agora está trancada."),
                    eu("...Igual no sonho. A porta dos fundos estava aberta."));
                break;
            case 4:
                falar(null, narra("Arranhões fundos na porta de metal."),
                    eu("Os arranhões são do lado de dentro... como se algo quisesse sair."));
                break;
            default:
                falar(null, narra("Trancada. Uma placa: \"SOMENTE FUNCIONÁRIOS\"."));
                break;
        }
    }

    private void remedios() {
        String[][] t = {
            {"Comprimidos para dormir e os antidepressivos que o médico receitou.", "Desde aquela noite, você não dorme sem eles."},
          
            {"Você lê a bula de novo, procurando alguma coisa sobre pesadelos.", "Nada. Só letras pequenas demais."},
            {"As letras do rótulo parecem borradas. Você esfrega os olhos.", "Faz dias que você não sabe se está cansado ou triste."},
     
        };
        String[] l = t[Math.max(0, Math.min(4, noite - 1))];
        falar(null, narra(l[0]), narra(l[1]));
    }

    private void telefone() {
        boolean novo = !telefoneOuvido;
        telefoneOuvido = true;
        Passo abre = narra(novo ? "A secretária eletrônica pisca. \"Você tem uma nova mensagem.\"" : "Você ouve a mensagem de novo.");
        switch (noite) {
            case 1:
                falar(null, abre, new Passo("Mãe", "Oi, filho. Boa sorte no emprego novo hoje."),
                    new Passo("Mãe", "Não esqueça de tomar seus remédios, tá? E me liga quando puder. Se cuida."));
                break;
            case 2:
                falar(null, abre, new Passo("Dono da casa", "Aqui é o seu Garivaldo. O aluguel já venceu..."),
                    new Passo("Dono da casa", "Você tem até o fim do mês, sem falta. Senão vou ter que te despejar."),
                     new Passo("Dono da casa", "A situação não está fácil para ninguém. Eu preciso receber também."));
           
                break;
            case 3:
                falar(null, abre, new Passo("???", "Se você está ouvindo isso, o novo vigia."),
                    new Passo("???", "Só deixe esse emprego enquanto dá tempo, ele não é o q----"),
                    narra("A ligação cai. Você só ouve um chiado."));
                break;
            case 4:
                falar(null, abre, narra("Silêncio. Uma respiração lenta do outro lado."),
                    narra("Bem ao fundo, uma musiquinha de caixinha de música."));
                break;
            default:
                falar(null, abre, new Passo("???", "Você prometeu que ia voltar pra festa."),
                    narra("É uma voz de criança. Você conhece essa voz."));
                break;
        }
    }

    private void olharJanela() {
        if ("SALA DE SEGURANÇA".equals(salaAtualNome())) {
            falar(null, narra("Do outro lado do vidro, o corredor some na escuridão."),
                eu("É sério, para quê serve essa janela? Ela não é nenhum pouco agradável."));
        } else {
            falar(null, narra("Pela janela dá para ver o escritório: a mesa, o monitor, a cadeira vazia."),
                eu("Então é daqui que dá pra ver quem está lá dentro..."));
        }
    }

    private void abrirLoja() {
        falar(() -> {
                Inventario.estadoMundo = new boolean[]{gerenteFalou, portaPizzariaVista, telefoneOuvido, bilheteLido};
                Inventario.noiteDaLoja = noite;
                fadeParaEscuro(() -> {
                    loop.stop();
                    try {
                        App.setRoot("loja");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            },
            new Passo("Vendedor", "Boa noite! Dá uma olhada no que eu tenho."),
            new Passo("Vendedor", "Coisa que ajuda a passar a noite..."));
    }

    private void mangle() {
        switch (noite) {
            case 1:
            case 2:
                falar(null, narra("Uma raposa de pelúcia branca e rosa, toda desmontada, jogada perto da janela."),
                    narra("Falta metade do rosto. Os olhos amarelos parecem acompanhar você."),
                    eu("Quem deixaria uma coisa dessas jogada aqui?"));
                break;
            case 3:
                falar(null, narra("Os fios soltos da raposa balançam, mesmo sem vento."),
                    eu("Isso não é normal..."));
                break;
            case 4:
                falar(null, narra("Ela está virada para a janela do escritório. Para a sua mesa."),
                    eu("Ela está me vigiando?"));
                break;
            default:
                falar(null, narra("Os olhos amarelos brilham no escuro."),
                    eu("Hoje ela vem. Eu sei que vem."));
                break;
        }
    }

    private void recadoDaMesa() {
        if (noite != 1) {
            falar(null, narra("Um recorte de jornal sobre a mesa:"),
                narra("\"VIGIA NOTURNO. COMEÇO IMEDIATO. PROCURE O GERENTE.\""));
            return;
        }
        falar(null, narra("Sobre a mesa, o recado da vaga:"),
            narra("\"GUARDA NOTURNO. COMEÇO IMEDIATO. PROCURE O GERENTE.\""),
            eu("só foi assinar um contrato idiota e pronto."),
            eu("não estou animado com esse trabalho, mas pelo menos não deve ser tão difícil. É só garantir que não entre nenhum mendigo ou algo do tipo."),
            eu("acho que vai ser tranquilo."));
    }

    private void cachorro() {
        falar(null, narra("Toddy está deitado no tapete. Ao ver você, ele balança o rabo."),
            eu("Pelo menos você nunca reclama da geladeira vazia."),
            eu("Fica de olho na casa. Eu volto de manhã."),
            narra("Ele apenas senta e espera sua volta.")
         
        );

    }

    private void televisao() {
        if (noite == 1) {
            falar(null, narra("Você liga a televisão. É o jornal da noite."),
                new Passo("Jornal", "Boa noite. O país enfrenta a pior crise econômica em décadas: o desemprego bate recorde e milhares de empresas fecharam as portas este ano."),
                new Passo("Jornal", "O preço dos alimentos sobe pelo décimo mês seguido, e as filas por uma vaga de emprego já dão a volta no quarteirão."),
                eu("Faz tanto tempo que eu procuro emprego que já perdi a conta."),
                narra("Você desliga a TV. O silêncio da casa parece ainda maior."));
            return;
        }
        String[] noticia = {
            "\"...previsão do tempo: chuva forte a noite toda em toda a cidade.\"",
            "\"...mais chuvas previstas...\"",
            "\"...\"",
            "\"Natal chegando!Mercados se preparam para atender a demanda..\"",
            "Estática. Só estática..."
        };
        falar(null, narra("Você liga a televisão."), narra(noticia[Math.max(0, Math.min(4, noite - 1))]));
    }

    private String salaAtualNome() {
        Sala s = mapa.salaEm(px + 2.5, py + 6);
        return s == null ? "" : s.nome;
    }

    private void mesaDeSeguranca() {
        if (noite == 1 && !gerenteFalou) {
            falar(null, eu("Melhor falar com o gerente antes de começar."),
                narra("Ele estava esperando na porta da pizzaria."));
            return;
        }
        falar(null, new Passo(null, "Começar a noite " + noite + "?",
            new String[]{"Sim", "Ainda não"},
            i -> {
                if (i != 0) return new Passo[0];
                aoFimDialogo = this::iniciarNoite;
                return new Passo[]{narra("Meia-noite. A noite " + noite + " começa.")};
            }));
    }

    private void gaveta() {
        falar(null, new Passo(null, "Há uma gaveta trancada embaixo da mesa. Forçar?",
            new String[]{"Forçar a gaveta", "Deixar para lá"},
            i -> {
                if (i != 0) return new Passo[0];
                if (Historias.escolheu("perguntou")) {
                
                    
                       
                }
                return new Passo[]{
                    narra("Dentro, só um crachá velho e um desenho de criança."),
                    eu("Estranho. Melhor não pensar nisso.")};
            }));
    }

    private void fadeParaEscuro(Runnable depois) {
        aoEscurecer = depois;
        fadeDir = 1;
    }

    private void irPara(MapaMundo destino, double sx, double sy, Runnable depoisDeClarear) {
        fadeParaEscuro(() -> {
            mapa = destino;
            px = sx;
            py = sy;
            perto = null;
            atualizarCamera();
            aoClarear = depoisDeClarear;
        });
    }

    private void iniciarNoite() {
        fadeParaEscuro(() -> {
            loop.stop();
            try {
                App.setRoot("game");
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void atualizar(double dt) {
        tempo += dt;

        if (chuva && temChuva()) {
            for (int i = 0; i < gx.length; i++) {
                gy[i] += 70 * dt;
                gx[i] -= 14 * dt;
                if (gy[i] > H || gx[i] < -2) {
                    gy[i] = -3;
                    gx[i] = rng.nextDouble() * (W + 20);
                }
            }
        }

        if (fadeDir > 0) {
            fade = Math.min(1, fade + dt * 3.5);
            if (fade >= 1) {
                Runnable r = aoEscurecer;
                aoEscurecer = null;
                fadeDir = -1;
                if (r != null) r.run();
            }
        } else if (fadeDir < 0) {
            fade = Math.max(0, fade - dt * 3.5);
            if (fade <= 0) {
                fadeDir = 0;
                Runnable r = aoClarear;
                aoClarear = null;
                if (r != null) r.run();
            }
        }

        andando = false;
        if (emDialogo()) {
            Passo a = atual();
            if (chars < a.texto.length()) chars = Math.min(a.texto.length(), chars + dt * 45);
        } else if (fadeDir == 0) {
            mover(dt);
        }

        perto = (emDialogo() || fadeDir != 0)
            ? null
            : mapa.interativoPerto(px, py + 5, 5, 3, 6);
        atualizarCamera();
    }

    private void mover(double dt) {
        double dx = 0, dy = 0;
        if (teclas.contains(KeyCode.A) || teclas.contains(KeyCode.LEFT))  dx -= 1;
        if (teclas.contains(KeyCode.D) || teclas.contains(KeyCode.RIGHT)) dx += 1;
        if (teclas.contains(KeyCode.W) || teclas.contains(KeyCode.UP))    dy -= 1;
        if (teclas.contains(KeyCode.S) || teclas.contains(KeyCode.DOWN))  dy += 1;
        if (dx == 0 && dy == 0) return;
        if (dx != 0 && dy != 0) {
            dx *= 0.7071;
            dy *= 0.7071;
        }
        double vel = 42 * dt;
        double nx = px + dx * vel;
        if (!mapa.colide(nx, py + 5, 5, 3)) px = nx;
        double ny = py + dy * vel;
        if (!mapa.colide(px, ny + 5, 5, 3)) py = ny;
        andando = true;
        andar += dt;
    }

    private double camAlvo(double alvo, double visivel, double total) {
        if (total <= visivel) return Math.round((total - visivel) / 2);
        return Math.round(Math.max(0, Math.min(total - visivel, alvo - visivel / 2)));
    }

    private void atualizarCamera() {
        camX = camAlvo(px + 2.5, W, mapa.w * MapaMundo.T);
        camY = camAlvo(py + 4, H, mapa.h * MapaMundo.T);
    }

    private Color cor(String hex) {
        Color c = cores.get(hex);
        if (c == null) {
            c = Color.web(hex);
            cores.put(hex, c);
        }
        return c;
    }

    private void bm(double x, double y, double w, double h, String hex) {
        bmc(x, y, w, h, cor(hex));
    }

    private void bmc(double x, double y, double w, double h, Color c) {
        g.setFill(c);
        g.fillRect(ox + Math.round(x - camX) * p, oy + Math.round(y - camY) * p, w * p, h * p);
    }

    private void bt(double x, double y, double w, double h, Color c) {
        g.setFill(c);
        g.fillRect(ox + Math.round(x) * p, oy + Math.round(y) * p, w * p, h * p);
    }

    private void sprite(String[] s, double x, double y) {
        int bx = (int) Math.round(x), by = (int) Math.round(y);
        for (int r = 0; r < s.length; r++)
            for (int c = 0; c < s[r].length(); c++) {
                Color cc = corDe(s[r].charAt(c));
                if (cc != null) bmc(bx + c, by + r, 1, 1, cc);
            }
    }

    private Color corDe(char ch) {
        switch (ch) {
            case 'H': return cor("#5a3214");
            case 'S': return cor("#f1c27d");
            case 'E': return Color.BLACK;
            case 'B': return cor("#3a6ff0");
            case 'P': return cor("#22223b");
            case 'h': return cor("#2b2b2b");
            case 'G': return cor("#6b6f7a");
            case 'R': return cor("#c0392b");
            case 'V': return cor("#8a8a8a");
            case 'A': return cor("#3f8a5a");
            case 'U': return cor("#1c2238");
            case 'Y': return cor("#e0b020");
            case 'M': return cor("#6a2fa8");
            case 'T': return cor("#0a0a0a");
            default:  return null;
        }
    }

    private void texto(String s, double x, double y, double tam, Color c, TextAlignment al) {
        g.setFont(Font.font("Monospaced", FontWeight.BOLD, tam));
        g.setTextAlign(al);
        g.setFill(Color.rgb(0, 0, 0, 0.8));
        g.fillText(s, x + 2, y + 2);
        g.setFill(c);
        g.fillText(s, x, y);
    }

   private void desenhar() {
    g = canvas.getGraphicsContext2D();

    double cw = canvas.getWidth(), ch = canvas.getHeight();
    p = Math.max(1, Math.ceil(Math.max(cw / W0, ch / H0)));

    W = (int) Math.ceil(cw / p);
    H = (int) Math.ceil(ch / p);
    ox = (cw - W * p) / 2;
    oy = (ch - H * p) / 2;

    g.setFill(Color.BLACK);
    g.fillRect(0, 0, cw, ch);

    desenharTiles();
        desenharFundos();
        desenharEntidades();

        if (chuva && temChuva()) {
            Color gota = Color.rgb(160, 180, 255, 0.55);
            for (int i = 0; i < gx.length; i++) bt(gx[i], gy[i], 1, 3, gota);
        }

        desenharClima(cw, ch);

        g.setFill(Color.rgb(0, 0, 0, 0.22));
        for (int y = 0; y < H; y += 2) g.fillRect(ox, oy + y * p, W * p, Math.max(1, p / 3));

        desenharHud();
        if (emDialogo()) desenharDialogo();

        if (fade > 0) {
            g.setFill(Color.rgb(0, 0, 0, fade));
            g.fillRect(0, 0, cw, ch);
        }
    }

    private void desenharTiles() {
        int x0 = Math.max(0, (int) Math.floor(camX / MapaMundo.T));
        int x1 = Math.min(mapa.w - 1, (int) Math.floor((camX + W) / MapaMundo.T));
        int y0 = Math.max(0, (int) Math.floor(camY / MapaMundo.T));
        int y1 = Math.min(mapa.h - 1, (int) Math.floor((camY + H) / MapaMundo.T));
        for (int ty = y0; ty <= y1; ty++)
            for (int tx = x0; tx <= x1; tx++) {
                char c = mapa.tile(tx, ty);
                if (c != MapaMundo.VAZIO) desenharTile(c, tx, ty);
            }
    }

    private void desenharTile(char c, int tx, int ty) {
        int T = MapaMundo.T;
        double x = tx * T, y = ty * T;
        boolean par = (tx + ty) % 2 == 0;

        if (c == MapaMundo.PAREDE) {
            String base, face;
            if ("casa".equals(mapa.tema)) { base = "#4a3426"; face = "#33241a"; }
            else if ("rua".equals(mapa.tema)) { base = "#14141c"; face = "#0d0d14"; }
            else if ("loja".equals(mapa.tema)) { base = "#3b4a3a"; face = "#2a3529"; }
            else if ("beco".equals(mapa.tema)) { base = "#2e1c1a"; face = "#4a2a24"; }
            else { base = "#3b2752"; face = "#5a3470"; }
            bm(x, y, T, T, base);
            if ("beco".equals(mapa.tema)) {
                bm(x, y + 3, T, 1, "#24140f");
                bm(x + (ty % 2 == 0 ? 2 : 6), y, 1, 3, "#24140f");
                bm(x + (ty % 2 == 0 ? 6 : 2), y + 4, 1, 4, "#24140f");
            }
            if (!mapa.solidoTile(tx, ty + 1)) {
                bm(x, y + 3, T, 5, face);
                if ("pizzaria".equals(mapa.tema)) {

                    bm(x, y + 5, 4, 1, par ? "#d8d0c0" : "#111111");
                    bm(x + 4, y + 5, 4, 1, par ? "#111111" : "#d8d0c0");
                    bm(x, y + 6, 4, 1, par ? "#111111" : "#d8d0c0");
                    bm(x + 4, y + 6, 4, 1, par ? "#d8d0c0" : "#111111");
                    if ((tx * 5 + ty * 3) % 7 == 0) {
                        bm(x + 2, y + 3, 1, 1, "#ff6b9a");
                        bm(x + 6, y + 4, 1, 1, "#ffe066");
                    }
                }
            }
            if ("rua".equals(mapa.tema) && ty >= 1 && ty <= 2 && tx % 3 == 1) {
                boolean acesa = (tx * 7 + ty * 13) % 5 == 0;
                bm(x + 2, y + 2, 4, 4, acesa ? "#d9b84a" : "#0b0b10");
            }
            return;
        }
        if (c == MapaMundo.JANELA) {
            bm(x, y, T, T, "#3b2752");
            bm(x, y + 1, T, 6, "#14101c");
            bm(x, y + 2, T, 4, "#3e6a8f");
            bm(x, y + 2, T, 1, "#6f9cc4");
            if (tx % 2 == 0) bm(x + 2, y + 3, 2, 1, "#a9d0ef");
            bm(x + T - 1, y + 1, 1, 6, "#14101c");
            bm(x, y + 7, T, 1, "#5a4a3a");
            return;
        }
        switch (c) {
            case MapaMundo.CHAO: {
                bm(x, y, T, T, "#17161f");
                String claro = "#34323f";
                bm(x, y, 4, 4, claro);
                bm(x + 4, y + 4, 4, 4, claro);
                break;
            }
            case MapaMundo.FESTA: {
                bm(x, y, T, T, par ? "#3a1f33" : "#45243c");
                bm(x, y, T, 1, "#2e1828");
                int h = (tx * 73 + ty * 37) % 11;
                if (h < 3) bm(x + 1 + h * 2, y + 2 + h, 1, 1, h == 0 ? "#ffe066" : h == 1 ? "#5bc0eb" : "#ff6b9a");
                break;
            }
            case MapaMundo.BECO: {
                bm(x, y, T, T, par ? "#1c1c22" : "#202027");
                int h = (tx * 41 + ty * 23) % 9;
                if (h == 0) bm(x + 2, y + 3, 3, 1, "#2a2a34");
                if (h == 4) bm(x + 5, y + 1, 1, 3, "#16161b");
                break;
            }
            case MapaMundo.LOJA:       bm(x, y, T, T, par ? "#6b5236" : "#735a3c"); bm(x, y + 7, T, 1, "#5a4430"); break;
            case MapaMundo.PALCO:      bm(x, y, T, T, par ? "#4a3322" : "#52392a"); break;
            case MapaMundo.ESCRITORIO: bm(x, y, T, T, par ? "#1f2a33" : "#26323c"); bm(x, y, 1, T, "#1a232b"); break;
            case MapaMundo.CASA:       bm(x, y, T, T, par ? "#3a2a1e" : "#41301f"); break;
            case MapaMundo.CALCADA:    bm(x, y, T, T, par ? "#3a3a44" : "#41414c"); break;
            case MapaMundo.RUA:
                bm(x, y, T, T, "#1c1c22");
                if (ty == 8 && tx % 4 < 2) bm(x, y + 7, T, 1, "#b8a13a");
                break;
            default:                   bm(x, y, T, T, par ? "#1b1b2e" : "#232340"); break;
        }
    }

    private void desenharFundos() {
        for (Objeto o : mapa.getObjetos()) if (o.fundo) desenharObjeto(o);
    }

    private void desenharEntidades() {
        List<Objeto> ents = new ArrayList<>();
        for (Objeto o : mapa.getObjetos()) if (!o.fundo) ents.add(o);
        ents.sort(Comparator.comparingDouble(o -> o.y + o.h));

        boolean jogadorFeito = false;
        double pe = py + 8;
        for (Objeto o : ents) {
            if (!jogadorFeito && o.y + o.h > pe) {
                desenharJogador();
                jogadorFeito = true;
            }
            desenharObjeto(o);
        }
        if (!jogadorFeito) desenharJogador();
    }

    private void desenharTv(double x, double y, double w, double h) {
        bm(x, y + h - 5, w, 5, "#4a3322");
        bm(x, y + h - 5, w, 1, "#6b4a32");
        bm(x + 2, y, w - 4, h - 4, "#111111");
        boolean chiado = noite >= 4;
        double brilho = 0.75 + 0.25 * Math.sin(tempo * 9);
        for (int r = 0; r < h - 7; r++)
            for (int c = 0; c < w - 7; c += 2) {
                int ruido = (int) ((c * 31 + r * 17 + (int) (tempo * 20)) % 7);
                Color base = chiado
                    ? Color.gray(ruido / 7.0 * 0.8)
                    : Color.rgb(70 + ruido * 6, 110 + ruido * 8, 170, brilho);
                bmc(x + 3 + c, y + 1 + r, 2, 1, base);
            }
        bm(x + w / 2 - 1, y + h - 4, 2, 1, "#222222");
    }

    private void desenharJogador() {
        bmc(px, py + 7, 5, 1, Color.rgb(0, 0, 0, 0.35));
        sprite(Inventario.uniforme ? JOGADOR_UNIFORME : JOGADOR, px, py);
        String[] pernas = PERNAS[andando ? ((int) (andar * 8)) % 2 : 0];
        for (int r = 0; r < pernas.length; r++)
            for (int c = 0; c < pernas[r].length(); c++)
                if (pernas[r].charAt(c) == 'P')
                    bmc(Math.round(px) + c, Math.round(py) + 6 + r, 1, 1, corDe('P'));
    }

    private void desenharObjeto(Objeto o) {
        double x = o.x, y = o.y, w = o.w, h = o.h;
        switch (o.tipo) {
            case "cama":
                bm(x, y, w, h, "#5a3a24");
                bm(x + 1, y + 1, w - 2, h - 2, "#c9c9d6");
                bm(x + 2, y + 3, 6, 4, "#ffffff");
                bm(x + 9, y + 1, w - 10, h - 2, "#3a4a8a");
                break;
            case "mesa":
                bm(x, y + h - 2, w, 2, "#3e2614");
                bm(x, y, w, h - 1, "#6b4226");
                bm(x, y, w, 1, "#8a5a34");
                if ("anuncio".equals(o.id)) bm(x + 9, y + 3, 7, 5, "#e6e0cc");
                break;
            case "janela":
                bm(x, y, w, h, "#2a1d18");
                bm(x + 1, y + 1, w - 2, h - 2, "#0f1530");
                bm(x + w / 2, y + 1, 1, h - 2, "#2a1d18");
                break;
            case "tapete":
                bm(x, y, w, h, "#7a2e2e");
                bm(x + 2, y + 2, w - 4, h - 4, "#8f3a3a");
                break;
            case "porta":
                bm(x, y, w, h, "#2a1d18");
                bm(x + 1, y, w - 2, h - 1, "#6b4226");
                bm(x + w - 4, y + 3, 1, 1, "#d4af37");
                break;
            case "fachada_casa":
                bm(x, y, w, h, "#3b2a22");
                bm(x, y, w, 3, "#2a1d18");
                bm(x + 22, y + 10, 12, 9, "#2a1d18");
                bm(x + 23, y + 11, 10, 7, "#d9b84a");
                bm(x + 78, y + 10, 12, 9, "#2a1d18");
                bm(x + 79, y + 11, 10, 7, "#d9b84a");
                break;
            case "fachada_pizzaria": {
                bm(x, y, w, h, "#4a1820");
                for (int r = 0; r < h; r += 3) {
                    bm(x, y + r, w, 1, "#3a1218");
                    for (int i = (r / 3) % 2 * 3; i < w; i += 6) bm(x + i, y + r, 1, 3, "#3a1218");
                }
                bm(x, y, w, 2, "#1a0a0e");
                bm(x, y + 14, w, 1, "#1a0a0e");
                for (int i = 0; i < w; i += 4)
                    bm(x + i, y + 15, 4, 4, (i / 4) % 2 == 0 ? "#e8e0d0" : "#b52a38");
                for (int i = 0; i < w; i += 4) bm(x + i + 1, y + 19, 2, 1, (i / 4) % 2 == 0 ? "#e8e0d0" : "#b52a38");
                for (int k = 0; k < 2; k++) {
                    double vx = k == 0 ? x + 6 : x + w - 26;
                    bm(vx, y + 21, 20, 10, "#140a0c");
                    boolean luz = k == 0 ? ((int) (tempo * 1.3)) % 5 != 0 : ((int) (tempo * 0.9 + 2)) % 7 != 0;
                    bm(vx + 1, y + 22, 18, 8, luz ? "#3a1a2e" : "#1a0d18");
                    bm(vx + 1, y + 22, 18, 1, "#5a2a44");
                    bm(vx + 10, y + 21, 1, 10, "#140a0c");
                    bm(vx + 3, y + 26, 4, 4, "#24101c");
                    bm(vx + 13, y + 25, 3, 5, "#24101c");
                }
                break;
            }
            case "placa": {
                boolean pisca = ((int) (tempo * 3)) % 11 != 0;
                String neon = pisca ? "#ff4fa0" : "#5a1e3a";
                bm(x - 1, y - 1, w + 2, h + 2, neon);
                bm(x, y, w, h, "#120a10");
                bm(x + 3, y + 2, 6, 6, "#e0a040");
                bm(x + 4, y + 3, 1, 1, "#b52a38");
                bm(x + 6, y + 5, 1, 1, "#b52a38");
                bm(x + 7, y + 3, 1, 1, "#b52a38");
                texto(NOME_PIZZARIA, ox + (x + w / 2 + 4 - camX) * p, oy + (y + h - 2 - camY) * p,
                    Math.max(10, 2.6 * p), pisca ? cor("#ffe066") : cor("#7a6a30"), TextAlignment.CENTER);
                break;
            }
            case "fachada_loja": {
                bm(x, y, w, h, "#2f4a3a");
                for (int i = 0; i < w; i += 2) bm(x + i, y + 2, 1, h - 2, "#2a4234");
                bm(x, y, w, 2, "#16221b");
                for (int i = 0; i < w; i += 4)
                    bm(x + i, y + 13, 4, 4, (i / 4) % 2 == 0 ? "#e8e0c8" : "#3f8a5a");
                for (int i = 0; i < w; i += 4) bm(x + i + 1, y + 17, 2, 1, (i / 4) % 2 == 0 ? "#e8e0c8" : "#3f8a5a");
                for (int k = 0; k < 2; k++) {
                    double vx = k == 0 ? x + 3 : x + w - 22;
                    bm(vx, y + 19, 19, 12, "#16221b");
                    bm(vx + 1, y + 20, 17, 10, "#d9b84a");
                    bm(vx + 1, y + 20, 17, 2, "#f0d880");
                    bm(vx + 1, y + 26, 17, 1, "#6b4a26");
                    bm(vx + 3, y + 23, 2, 3, "#b52a38");
                    bm(vx + 7, y + 24, 3, 2, "#3a6ff0");
                    bm(vx + 12, y + 22, 2, 4, "#3f8a5a");
                }
                break;
            }
            case "placa_loja": {
                bm(x - 1, y - 1, w + 2, h + 2, "#6b4a26");
                bm(x, y, w, h, "#e8e0c8");
                texto(NOME_LOJA, ox + (x + w / 2 - camX) * p, oy + (y + h - 2 - camY) * p,
                    Math.max(9, 2.3 * p), cor("#2f6a44"), TextAlignment.CENTER);
                break;
            }
            case "loja_porta":
                bm(x, y, w, h, "#16221b");
                bm(x + 1, y + 1, w - 2, h - 1, "#5a3a22");
                bm(x + 3, y + 3, w - 6, 6, "#d9b84a");
                bm(x + w - 4, y + 10, 1, 1, "#d4af37");
                bm(x + 3, y + 4, w - 6, 2, "#e8e0c8");
                break;
            case "vitrine":
                bm(x, y, w, h, "#2a1d18");
                bm(x + 1, y + 1, w - 2, h - 2, "#1a2a40");
                bm(x + 2, y + 2, 3, 1, "#4a6a90");
                break;
            case "tapete_loja":
                bm(x, y, w, h, "#3f8a5a");
                bm(x + 2, y + 2, w - 4, h - 4, "#4fa06a");
                break;
            case "prateleira":
                bm(x, y, w, h, "#5a3a22");
                for (int i = 2; i < h - 2; i += 8) {
                    bm(x + 1, y + i, w - 2, 6, "#2a1d18");
                    bm(x + 1, y + i + 6, w - 2, 1, "#7a5232");
                }
                break;
            case "tv":
                desenharTv(x, y, w, h);
                break;
            case "vazio":
                break;
            case "criado_mudo":
                bm(x, y + 3, w, h - 3, "#5a3a24");
                bm(x, y + 3, w, 1, "#7a5232");
                bm(x + 2, y + 7, w - 4, 1, "#3e2614");
                bm(x + 1, y, 2, 4, "#d8a030");
                bm(x + 1, y, 2, 1, "#f0f0f0");
                bm(x + 4, y + 1, 2, 3, "#e8e8f0");
                bm(x + 4, y + 1, 2, 1, "#3a6ff0");
                bm(x + 7, y + 3, 1, 1, "#ffffff");
                bm(x + 8, y + 2, 1, 1, "#ff9ab0");
                break;
            case "telefone": {
                bm(x, y + 3, w, h - 3, "#4a3322");
                bm(x, y + 3, w, 1, "#6b4a32");
                bm(x + 1, y, 8, 4, "#1a1a1a");
                bm(x + 2, y - 1, 6, 1, "#2a2a2a");
                boolean pisca = !telefoneOuvido && ((int) (tempo * 2)) % 2 == 0;
                bm(x + 7, y + 1, 1, 1, pisca ? "#ff3030" : "#4a1010");
                break;
            }
            case "bilhete":
                bm(x, y, w, h, "#f0ead0");
                bm(x + 1, y + 2, w - 2, 1, "#6a6a6a");
                bm(x + 1, y + 4, w - 3, 1, "#6a6a6a");
                bm(x + 2, y, 1, 1, "#c9c9c9");
                break;
            case "beco_vis":
                bm(x, y, w, h, "#2e1c1a");
                bm(x + 8, y, w - 16, h, "#08080c");
                bm(x + 8, y + h - 4, w - 16, 4, "#121218");
                bm(x + 12, y + 18, 6, 8, "#1a2a1e");
                bm(x + w - 18, y + 22, 4, 5, "#2a2a30");
                bm(x + 7, y, 1, h, "#1a100e");
                bm(x + w - 8, y, 1, h, "#1a100e");
                break;
            case "grade":
                bm(x, y, w, h, "#0a0a10");
                for (int i = 0; i < w; i += 3) bm(x + i, y, 1, h, "#3a3a44");
                bm(x, y + 3, w, 1, "#3a3a44");
                bm(x, y + h - 3, w, 1, "#3a3a44");
                break;
            case "grafite":
                bm(x + 3, y + 4, 7, 3, "#3f8a5a");
                bm(x + 5, y + 8, 6, 2, "#b52a38");
                bm(x + 4, y + 12, 1, 6, "#d8d0c0");
                bm(x + 4, y + 12, 5, 1, "#d8d0c0");
                break;
            case "poca": {
                bmc(x, y, w, h, Color.rgb(60, 80, 120, 0.35));
                double t = (tempo * 1.5 + x) % 3;
                bmc(x + w / 2 - t, y + h / 2, 2 * t, 1, Color.rgb(160, 180, 220, 0.25));
                break;
            }
            case "papel":
                bm(x, y, w, h, "#b8b0a0");
                bm(x + 1, y + 1, w - 2, 1, "#8a8478");
                break;
            case "lata":
                bm(x, y, w, h, "#a82b36");
                bm(x, y, 1, h, "#d8d8d8");
                break;
            case "caixa_pizza":
                bm(x, y, w, h, "#c8a878");
                bm(x + 2, y + 1, w - 4, 1, "#b52a38");
                bm(x + 5, y + 2, 2, 2, "#8a6a4a");
                break;
            case "lampada": {
                boolean falha = ((int) (tempo * 7)) % 13 == 0;
                bm(x, y, w, h, "#3a3a3a");
                bm(x + 1, y + 2, w - 2, 1, falha ? "#4a4a30" : "#ffe9a0");
                break;
            }
            case "cacamba":
                bm(x, y + 2, w, h - 2, "#2a4a30");
                bm(x, y + 2, w, 2, "#3a6040");
                bm(x - 1, y, w + 2, 3, "#1e3424");
                for (int i = 2; i < w - 2; i += 5) bm(x + i, y + 6, 1, h - 9, "#1e3424");
                bm(x + 3, y - 2, 6, 3, "#1a1a1a");
                bm(x + 10, y - 1, 5, 2, "#c8a878");
                bm(x + 2, y + h - 1, 2, 1, "#111111");
                bm(x + w - 4, y + h - 1, 2, 1, "#111111");
                break;
            case "lixeira":
                bm(x, y + 2, w, h - 2, "#55555f");
                bm(x - 1, y, w + 2, 3, "#6a6a75");
                for (int i = 1; i < w; i += 2) bm(x + i, y + 4, 1, h - 6, "#44444c");
                bm(x + 2, y - 1, 3, 1, "#1a1a1a");
                break;
            case "lixeira_caida":
                bm(x, y + 1, w - 3, h - 2, "#55555f");
                for (int i = 2; i < w - 3; i += 2) bm(x + i, y + 2, 1, h - 4, "#44444c");
                bm(x + w - 3, y, 3, h, "#6a6a75");
                bm(x - 3, y + 2, 3, 3, "#1a1a1a");
                bm(x - 5, y + 4, 2, 2, "#c8a878");
                bm(x + 2, y + h, 3, 1, "#8a8478");
                break;
            case "saco_lixo":
                bm(x, y + 1, w, h - 1, "#151518");
                bm(x + 1, y, w - 2, 1, "#151518");
                bm(x + w / 2 - 1, y - 1, 2, 1, "#2a2a30");
                bm(x + 1, y + 2, 1, 2, "#33333a");
                break;
            case "porta_fundos": {
                boolean aberta = noite == 2;
                bm(x, y, w, h, "#4a4a55");
                bm(x, y, w, 1, "#6a6a75");
                if (aberta) bm(x, y + 2, 2, h - 3, "#000000");
                bm(x + 1, y + h / 2, 1, 2, "#c9a227");
                if (noite == 4) { bm(x + 2, y + 3, 1, 5, "#22222a"); bm(x + 3, y + 4, 1, 5, "#22222a"); }
                bm(x - 3, y - 6, 6, 3, "#e8e0d0");
                bm(x - 2, y - 5, 4, 1, "#b52a38");
                break;
            }
            case "gato_morto":
                bmc(x - 2, y + 1, w + 4, h - 1, Color.rgb(70, 8, 8, 0.75));
                bm(x, y + 1, 6, 4, "#4a4a50");
                bm(x - 1, y, 3, 3, "#4a4a50");
                bm(x - 1, y - 1, 1, 1, "#4a4a50");
                bm(x + 1, y + 1, 1, 1, "#d8d8d8");
                bm(x + 1, y + 5, 1, 1, "#3a3a40");
                bm(x + 5, y + 2, 1, 3, "#8a1414");
                bm(x + 10, y + 2, 5, 3, "#4a4a50");
                bm(x + 10, y + 2, 1, 3, "#8a1414");
                bm(x + 15, y + 1, 3, 1, "#4a4a50");
                bm(x + 12, y + 5, 1, 1, "#3a3a40");
                break;
            case "mangle": {
                bmc(x, y + h - 1, w, 1, Color.rgb(0, 0, 0, 0.35));
                bm(x + 3, y + 6, 8, 4, "#e8e8ee");
                bm(x + 3, y + 9, 3, 3, "#c9c9d3");
                bm(x + 9, y + 10, 3, 2, "#c9c9d3");
                bm(x, y + 7, 3, 1, "#e8e8ee");
                bm(x + 11, y + 6, 2, 1, "#e8e8ee");
                bm(x + 5, y + 5, 1, 1, "#ff8aa8");
                bm(x + 8, y + 9, 1, 2, "#8a1c2c");
                bm(x + 7, y + 2, 2, 4, "#e8e8ee");
                bm(x + 4, y, 6, 3, "#e8e8ee");
                bm(x + 9, y + 1, 4, 2, "#e8e8ee");
                bm(x + 12, y + 1, 1, 1, "#111111");
                bm(x + 4, y - 2, 2, 2, "#e8e8ee");
                bm(x + 5, y - 1, 1, 1, "#ff8aa8");
                bm(x + 9, y + 2, 1, 1, "#ff8aa8");
                bm(x + 6, y + 1, 1, 1, noite >= 3 && ((int) (tempo * 3)) % 7 == 0 ? "#444444" : "#ffe066");
                break;
            }
            case "cachorro": {
                bmc(x + 1, y + h - 1, w - 2, 1, Color.rgb(0, 0, 0, 0.35));
                bm(x + 1, y + 2, 8, 3, "#b8793a");
                bm(x + 1, y + 4, 8, 1, "#9a6230");
                bm(x + 8, y, 4, 4, "#b8793a");
                bm(x + 8, y, 1, 2, "#6a3f1c");
                bm(x + 10, y + 1, 1, 1, "#111111");
                bm(x + 11, y + 2, 1, 1, "#111111");
                bm(x + 2, y + 5, 1, 2, "#9a6230");
                bm(x + 7, y + 5, 1, 2, "#9a6230");
                bm(x, ((int) (tempo * 6)) % 2 == 0 ? y + 1 : y + 2, 1, 2, "#b8793a");
                break;
            }
            case "sofa":
                bm(x, y, w, h, "#3a2a5a");
                bm(x, y, w, 4, "#4a3a72");
                bm(x, y, 2, h, "#2e2048");
                bm(x + w - 2, y, 2, h, "#2e2048");
                break;
            case "vendedor":
                bmc(x, y + 7, 5, 1, Color.rgb(0, 0, 0, 0.35));
                sprite(VENDEDOR, x, y);
                break;
            case "balcao_loja":
                bm(x, y + 3, w, h - 3, "#6b4226");
                bm(x, y + 3, w, 2, "#8a5a34");
                bm(x, y + h - 2, w, 2, "#3e2614");
                bm(x + 6, y, 8, 4, "#2a2a35");
                bm(x + 7, y + 1, 4, 1, "#5bc0eb");
                bm(x + 30, y + 1, 6, 3, "#e8e0c8");
                break;
            case "casa_porta":
                bm(x, y, w, h, "#2a1d18");
                bm(x + 1, y + 1, w - 2, h - 1, "#6b4226");
                bm(x + w - 4, y + 9, 1, 1, "#d4af37");
                break;
            case "pizzaria_porta":
                bm(x, y, w, h, "#d8d8d8");
                bm(x + 1, y + 1, 6, h - 1, "#101020");
                bm(x + 9, y + 1, 6, h - 1, "#101020");
                bm(x + 6, y + 8, 1, 3, "#d8d8d8");
                bm(x + 9, y + 8, 1, 3, "#d8d8d8");
                break;
            case "poste":
                bm(x, y, w, h, "#555566");
                bm(x - 1, y - 1, w + 2, 2, "#ffe9a0");
                break;
            case "carro":
                bm(x, y + 4, w, h - 4, "#7a2b2b");
                bm(x + 6, y, w - 12, 6, "#5e2020");
                bm(x + 8, y + 1, 5, 4, "#9fb6cc");
                bm(x + w - 13, y + 1, 5, 4, "#9fb6cc");
                bm(x + 3, y + h - 3, 5, 3, "#111111");
                bm(x + w - 8, y + h - 3, 5, 3, "#111111");
                break;
            case "palco":
                bm(x, y, w, h, "#2a1438");
                for (int i = 7; i < w - 7; i += 9) bm(x + i, y + 2 + (i % 3), 1, 1, "#ffe066");
                bm(x, y + h - 7, w, 7, "#5a3d28");
                bm(x, y + h - 7, w, 1, "#7a5638");
                bm(x, y + h - 2, w, 2, "#3e2a1b");
                for (int i = 0; i < 6; i += 2) {
                    bm(x + i, y, 2, h, i % 4 == 0 ? "#8a1c2c" : "#6a1422");
                    bm(x + w - 6 + i, y, 2, h, i % 4 == 0 ? "#6a1422" : "#8a1c2c");
                }
                bm(x, y, w, 2, "#8a1c2c");
                for (int i = 0; i < w; i += 6) bm(x + i, y + 2, 3, 1, "#d4af37");
                silhueta(x + 16, y + 6, "#2a1840", 'b');
                silhueta(x + 40, y + 6, "#3a2418", 'f');
                silhueta(x + 64, y + 6, "#3a3418", 'c');
                break;
            case "mesa_vigia":
                bm(x, y + h - 2, w, 2, "#1d2028");
                bm(x, y + 2, w, h - 3, "#3a3f4a");
                bm(x, y + 2, w, 1, "#505766");
                bm(x + 12, y - 4, 12, 8, "#1a1a1a");
                bm(x + 13, y - 3, 10, 6, "#2e7d4f");
                bm(x + 34, y + 4, 6, 4, "#d8d8d8");
                break;
            case "cadeira":
                bm(x + 1, y + 1, w - 2, h - 2, "#2a2a35");
                bm(x + 1, y + h - 3, w - 2, 2, "#1d1d26");
                break;
            case "gaveta":
                bm(x, y, w, h, "#4a3322");
                bm(x + 2, y + 3, 4, 1, "#c9a227");
                break;
            case "guarda_roupa":
                bmc(x + 1, y + h, w - 1, 1, Color.rgb(0, 0, 0, 0.35));
                bm(x, y, w, h, "#4a2e18");
                bm(x, y, w, 1, "#6b4426");
                bm(x + 1, y + 2, w - 2, h - 4, "#6b4a2a");
                bm(x + w / 2, y + 2, 1, h - 4, "#3a2412");
                bm(x + w / 2 - 2, y + h / 2 - 1, 1, 3, "#c9a227");
                bm(x + w / 2 + 1, y + h / 2 - 1, 1, 3, "#c9a227");
                bm(x + 1, y + h - 2, 2, 2, "#2a1a0c");
                bm(x + w - 3, y + h - 2, 2, 2, "#2a1a0c");
                if (Inventario.uniforme) bm(x + 3, y + 1, 4, 1, "#6a2fa8");
                break;
            case "fliperama": {
                String[] gabinetes = {"#b52a38", "#2e5fd1", "#7b3fa0", "#1e9e5a", "#d68910", "#1b8fa8"};
                String corpo = gabinetes[Math.abs(o.id.hashCode()) % gabinetes.length];
                int fase = ((int) (tempo * 4 + x + y)) % 3;
                bmc(x + 1, y + h, w - 1, 1, Color.rgb(0, 0, 0, 0.35));
                bm(x, y, w, h, corpo);
                bm(x, y, w, 1, "#ffffff");
                bm(x + 1, y + 1, w - 2, 2, fase == 0 ? "#ffe066" : "#d9a520");
                bm(x + 1, y + 3, w - 2, 5, "#0a0a14");
                bm(x + 2, y + 4, w - 4, 3, fase == 1 ? "#1a3a6a" : "#102a52");
                bm(x + 3, y + 5, 2, 1, fase == 2 ? "#5bff8a" : "#ff6b9a");
                bm(x + 6 + fase, y + 4, 1, 1, "#ffe066");
                bm(x, y + 8, w, 2, "#2a2a35");
                bm(x + 3, y + 7, 1, 2, "#e8e8e8");
                bm(x + 6, y + 9, 1, 1, "#ff4040");
                bm(x + 8, y + 9, 1, 1, "#40c0ff");
                bm(x + 1, y + 10, w - 2, h - 10, "#1a1a22");
                break;
            }
            case "tapete_arcade":
                bm(x, y, w, h, "#1a1633");
                for (int i = 1; i < w - 1; i += 4)
                    for (int j = 1; j < h - 1; j += 4) {
                        String[] neon = {"#ff4fa0", "#5bc0eb", "#ffe066", "#5bff8a"};
                        bm(x + i + (j / 4 % 2) * 2, y + j, 1, 1, neon[(i / 4 + j / 4) % 4]);
                    }
                break;
            case "placa_arcade": {
                boolean liga = ((int) (tempo * 3)) % 9 != 0;
                bm(x - 1, y - 1, w + 2, h + 2, liga ? "#5bc0eb" : "#1e4a5a");
                bm(x, y, w, h, "#0a0a14");
                texto("FLIPERAMA", ox + (x + w / 2 - camX) * p, oy + (y + h - 1.5 - camY) * p,
                    Math.max(9, 2.4 * p), liga ? cor("#ffe066") : cor("#7a6a30"), TextAlignment.CENTER);
                break;
            }
            case "gerente":
                bmc(x, y + 7, 5, 1, Color.rgb(0, 0, 0, 0.35));
                sprite(GERENTE, x, y);
                if (chuva && temChuva()) {
                    bm(x - 3, y - 4, 11, 2, "#1d1d2a");
                    bm(x - 2, y - 5, 9, 1, "#2a2a3a");
                    bm(x - 3, y - 2, 1, 1, "#1d1d2a");
                    bm(x + 7, y - 2, 1, 1, "#1d1d2a");
                    bm(x + 5, y - 2, 1, 7, "#3a3a3a");
                }
                break;
            case "mesa_festa": {
                for (int i = 2; i < w - 2; i += 8) bm(x + i, y, 4, 3, "#2a1d3a");
                for (int i = 2; i < w - 2; i += 8) bm(x + i, y + h - 2, 4, 2, "#2a1d3a");
                bm(x, y + 3, w, h - 5, "#d8d0c0");
                for (int i = 0; i < w; i += 2)
                    for (int r = 0; r < h - 5; r += 2)
                        if ((i / 2 + r / 2) % 2 == 0) bm(x + i, y + 3 + r, 2, 2, "#b52a38");
                bm(x, y + h - 3, w, 1, "#7a1c24");
                for (int i = 4; i < w - 2; i += 8) {
                    bm(x + i, y + 4, 2, 1, (i / 8) % 2 == 0 ? "#5bc0eb" : "#ffe066");
                    bm(x + i, y + 3, 1, 1, "#ff6b9a");
                }
                break;
            }
            case "mesa_bolo":
                bm(x, y + 3, w, h - 3, "#d8d0c0");
                bm(x, y + h - 1, w, 1, "#7a6a5a");
                bm(x + 6, y - 1, 8, 5, "#f0e0c8");
                bm(x + 6, y - 1, 8, 1, "#ff6b9a");
                bm(x + 8, y - 3, 1, 2, "#ffe066");
                bm(x + 11, y - 3, 1, 2, "#ffe066");
                if (((int) (tempo * 6)) % 2 == 0) { bm(x + 8, y - 4, 1, 1, "#ff9a3a"); bm(x + 11, y - 4, 1, 1, "#ff9a3a"); }
                break;
            case "balao": {
                double sob = Math.sin(tempo * 1.6 + x) * 1.2;
                String c1 = x < 20 * MapaMundo.T ? "#ff6b9a" : "#5bc0eb";
                bm(x + 2, y - 2 + sob + 5, 1, 7, "#888888");
                bm(x, y - 6 + sob, 5, 6, c1);
                bm(x + 1, y - 5 + sob, 1, 1, "#ffffff");
                bm(x + 4, y - 9 + sob, 4, 5, "#ffe066");
                bm(x + 5, y - 4 + sob, 1, 5, "#888888");
                break;
            }
            case "presente":
                bm(x, y, w, h, "#3f8a5a");
                bm(x + w / 2 - 0.5, y, 1, h, "#ffe066");
                bm(x, y + h / 2 - 0.5, w, 1, "#ffe066");
                bm(x + 1, y - 1, 2, 1, "#ffe066");
                bm(x + 3, y - 1, 2, 1, "#ffe066");
                break;
            case "bandeirinhas":
                bm(x, y, w, 1, "#555555");
                for (int i = 2; i < w - 2; i += 5) {
                    String bc = new String[]{"#b52a38", "#ffe066", "#5bc0eb", "#3f8a5a"}[(i / 5) % 4];
                    bm(x + i, y + 1, 3, 1, bc);
                    bm(x + i + 0.5, y + 2, 2, 1, bc);
                    bm(x + i + 1, y + 3, 1, 1, bc);
                }
                break;
            case "poster":
                bm(x, y + 1, w, h - 1, "#e8e0d0");
                bm(x + 1, y + 2, w - 2, h - 3, "#7a1c24");
                bm(x + 4, y + 3, 4, 3, "#3a2418");
                bm(x + 5, y + 4, 1, 1, "#ffffff");
                bm(x + 9, y + 3, 4, 3, "#2a1840");
                bm(x + 10, y + 4, 1, 1, "#ffffff");
                break;
            case "caixa":
                bm(x, y, w, h, "#6b4a26");
                bm(x, y, w, 1, "#8a6a3a");
                bm(x + 1, y + h / 2, w - 2, 1, "#4a3018");
                break;
            case "janela_obj":
                break;
            case "balcao":
                bm(x, y, w, h, "#5a5a66");
                bm(x, y, w, 2, "#8a8a96");
                break;
            case "estante":
                bm(x, y, w, h, "#4a3322");
                for (int i = 0; i < h - 2; i += 6) {
                    bm(x + 1, y + 1 + i, w - 2, 4, "#2a1d18");
                    bm(x + 2, y + 1 + i, 2, 4, "#a83232");
                    bm(x + 5, y + 1 + i, 2, 4, "#3a6ff0");
                    bm(x + 8, y + 1 + i, 2, 4, "#d9b84a");
                }
                break;
            case "cortina":
                for (int i = 0; i < w; i += 2)
                    bm(x + i, y, 2, h, (i / 2) % 2 == 0 ? "#5b2a86" : "#4a2070");
                bm(x + 3, y + 2, 10, 4, "#e8e0d0");
                break;
            case "capacho":
                bm(x, y, w, h, "#2a2a2a");
                bm(x + 1, y + 1, w - 2, h - 2, "#3a3a3a");
                break;
            case "porta_saida":
                bm(x, y, w, h, "#c9c9c9");
                bm(x + 1, y + 1, w - 2, h - 2, "#101830");
                break;
            default:
                break;
        }

        if (o == perto) realce(o);
    }

    private void silhueta(double x, double y, String hex, char tipo) {
        bm(x, y + 6, 8, 9, hex);
        bm(x + 1, y, 6, 6, hex);
        if (tipo == 'b') { bm(x + 1, y - 4, 2, 4, hex); bm(x + 5, y - 4, 2, 4, hex); }
        if (tipo == 'f') bm(x + 2, y - 2, 4, 2, "#0a0a0a");
        if (tipo == 'c') bm(x + 2, y + 9, 4, 3, "#6b6b3a");
        bm(x + 2, y + 2, 1, 1, "#ffffff");
        bm(x + 5, y + 2, 1, 1, "#ffffff");
    }

    private void realce(Objeto o) {
        String c = "#ffe066";
        bm(o.x - 1, o.y - 1, o.w + 2, 1, c);
        bm(o.x - 1, o.y + o.h, o.w + 2, 1, c);
        bm(o.x - 1, o.y - 1, 1, o.h + 2, c);
        bm(o.x + o.w, o.y - 1, 1, o.h + 2, c);
    }

    private void desenharClima(double cw, double ch) {
        if ("rua".equals(mapa.tema)) {
            g.setFill(Color.rgb(5, 8, 30, 0.30));
            g.fillRect(0, 0, cw, ch);
            for (Objeto o : mapa.getObjetos()) {
                if (!"poste".equals(o.tipo)) continue;
                double sx = ox + (o.x + 1 - camX) * p, sy = oy + (o.y + 1 - camY) * p;
                double[] raios = {22, 14, 8};
                g.setFill(Color.rgb(255, 220, 130, 0.06));
                for (double r : raios) g.fillOval(sx - r * p, sy - r * p, 2 * r * p, 2 * r * p);
            }
        } else if ("pizzaria".equals(mapa.tema)) {

            double cx = ox + (px + 2.5 - camX) * p, cy = oy + (py + 4 - camY) * p;
            g.setFill(new RadialGradient(0, 0, cx, cy, 26 * p, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(0, 0, 0, 0.0)),
                new Stop(0.55, Color.rgb(0, 0, 0, 0.18)),
                new Stop(1, Color.rgb(0, 0, 0, 0.78))));
            g.fillRect(0, 0, cw, ch);
        } else if ("beco".equals(mapa.tema)) {
            double cx = ox + (px + 2.5 - camX) * p, cy = oy + (py + 4 - camY) * p;
            g.setFill(Color.rgb(5, 8, 30, 0.30));
            g.fillRect(0, 0, cw, ch);
            g.setFill(new RadialGradient(0, 0, cx, cy, 40 * p, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(0, 0, 0, 0.0)),
                new Stop(0.6, Color.rgb(0, 0, 0, 0.15)),
                new Stop(1, Color.rgb(0, 0, 0, 0.55))));
            g.fillRect(0, 0, cw, ch);
            Objeto l = mapa.objeto("porta_fundos");
            if (l != null) {
                double lx = ox + (l.x - 1 - camX) * p, ly = oy + (l.y - 1 - camY) * p;
                g.setFill(Color.rgb(255, 220, 130, ((int) (tempo * 7)) % 13 == 0 ? 0.0 : 0.06));
                for (double r : new double[]{16, 10, 5}) g.fillOval(lx - r * p, ly - r * p, 2 * r * p, 2 * r * p);
            }
        } else if ("loja".equals(mapa.tema)) {
            g.setFill(Color.rgb(40, 25, 0, 0.10));
            g.fillRect(0, 0, cw, ch);
        } else {
            g.setFill(Color.rgb(20, 10, 0, 0.12));
            g.fillRect(0, 0, cw, ch);
        }
    }

    private void desenharHud() {
        String lugar = mapa.nome;
        if ("pizzaria".equals(mapa.tema)) {
            Sala s = mapa.salaEm(px + 2.5, py + 6);
            lugar = s != null ? s.nome : "CORREDOR";
        }
        texto(lugar, ox + 3 * p, oy + 6 * p, 3.0 * p, Color.WHITE, TextAlignment.LEFT);
        texto("NOITE " + noite, ox + (W - 3) * p, oy + 6 * p, 3.0 * p, cor("#ff6b6b"), TextAlignment.RIGHT);

        if (perto != null && !emDialogo())
            texto("[E] " + perto.rotulo, ox + W * p / 2, oy + 14 * p, 2.8 * p, cor("#ffe066"), TextAlignment.CENTER);

        if (!emDialogo() && tempo < 12)
           texto("WASD / SETAS: andar     E: interagir     I: inventário", ox + 3 * p, oy + (H - 3) * p, 2.2 * p,
    Color.rgb(200, 200, 200), TextAlignment.LEFT);
    }

    private List<String> quebrar(String s, int max) {
        List<String> linhas = new ArrayList<>();
        StringBuilder atualL = new StringBuilder();
        for (String palavra : s.split(" ")) {
            if (atualL.length() > 0 && atualL.length() + 1 + palavra.length() > max) {
                linhas.add(atualL.toString());
                atualL.setLength(0);
            }
            if (atualL.length() > 0) atualL.append(' ');
            atualL.append(palavra);
        }
        if (atualL.length() > 0) linhas.add(atualL.toString());
        return linhas;
    }
    private void desenharDialogo() {
        Passo a = atual();
        double bx = ox + 4 * p, by = oy + (H - 33) * p, bw = (W - 8) * p, bh = 29 * p;
        double tam = 2.7 * p, linhaH = 3.5 * p, margem = 2.5 * p;

        g.setFill(cor("#d8d8d8"));
        g.fillRect(bx - 3, by - 3, bw + 6, bh + 6);
        g.setFill(Color.rgb(10, 10, 20, 0.94));
        g.fillRect(bx, by, bw, bh);

        g.setFont(Font.font("Monospaced", FontWeight.BOLD, tam));
        g.setTextAlign(TextAlignment.LEFT);

        double y = by + 4.5 * p;
        if (a.nome != null) {
            g.setFill(cor("#ffe066"));
            g.fillText(a.nome, bx + margem, y);
            y += 3.8 * p;
        }

        g.setFill(a.nome == null ? cor("#c8d0ff") : Color.WHITE);
        int restante = (int) chars;
        for (String linha : quebrar(a.texto, 68)) {
            int n = Math.min(restante, linha.length());
            if (n > 0) g.fillText(linha.substring(0, n), bx + margem, y);
            restante -= linha.length() + 1;
            y += linhaH;
        }

        boolean pronto = chars >= a.texto.length();
        if (pronto && a.opcoes != null) {
            for (int i = 0; i < a.opcoes.length; i++) {
                g.setFill(i == sel ? cor("#ffe066") : cor("#888888"));
                g.fillText((i == sel ? "> " : "  ") + a.opcoes[i], bx + 2 * margem, y + i * linhaH);
            }
        } else if (pronto && ((int) (tempo * 2)) % 2 == 0) {
            g.setTextAlign(TextAlignment.RIGHT);
            g.setFill(cor("#888888"));
            g.fillText("▼", bx + bw - margem, by + bh - 2 * p);
        }
    }
}