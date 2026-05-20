package com.mycompany.exemplojogocartas;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
 
import java.net.URL;
import java.util.*;
 

public class CartasController implements Initializable {
 
    // ── Injetados do FXML ──────────────────────────────────
    @FXML private Label       lblSpriteInimigo;
    @FXML private Label       lblNomeInimigo;
    @FXML private Label       lblVidaIniTxt;
    @FXML private ProgressBar barVidaIni;
    @FXML private Label       lblIntencao;
 
    @FXML private Label       lblSpriteJogador;
    @FXML private Label       lblVidaJogTxt;
    @FXML private ProgressBar barVidaJog;
    @FXML private Label       lblEnergia;
 
    @FXML private TextArea    log;
    @FXML private HBox        painelMao;
    @FXML private Button      btnFimTurno;
 
 
    static final List<Carta> DECK_BASE = List.of(
        new Carta("Ataque",      1, 6,  0, "#c0392b", "⚔"),
        new Carta("Ataque",      1, 6,  0, "#c0392b", "⚔"),
        new Carta("Ataque",      1, 6,  0, "#c0392b", "⚔"),
        new Carta("Golpe Forte", 2, 14, 0, "#922b21", "🗡"),
        new Carta("Golpe Forte", 2, 14, 0, "#922b21", "🗡"),
        new Carta("Cura",        1, 0,  8, "#1e8449", "💚"),
        new Carta("Cura",        1, 0,  8, "#1e8449", "💚"),
        new Carta("Magia",       2, 10, 4, "#6c3483", "✨"),
        new Carta("Rajada",      0, 3,  0, "#1a5276", "💨")
    );
 
    static final List<Inimigo> INIMIGOS = List.of(
        new Inimigo("Goblin", "👺", 30,  6),
        new Inimigo("Orc",    "👹", 55, 10),
        new Inimigo("Dragão", "🐉", 85, 16)
    );
 
    // ── Estado ────────────────────────────────────────────
    List<Carta> baralho  = new ArrayList<>();
    List<Carta> mao      = new ArrayList<>();
    List<Carta> descarte = new ArrayList<>();
 
    int vidaJog    = 50;
    int vidaMax    = 50;
    int energiaMax = 3;
    int energia    = 3;
 
    int     iniIdx  = 0;
    int     vidaIni = 0;
    Inimigo inimigo;
 
    // ══════════════════════════════════════════════════════
    @Override
    public void initialize(URL u, ResourceBundle r) {
        iniciarBatalha();
    }
 
    // ──────────────────────────────────────────────────────
    // LÓGICA DA BATALHA
    // ──────────────────────────────────────────────────────
 
    void iniciarBatalha() {
        inimigo = INIMIGOS.get(iniIdx);
        vidaIni = inimigo.getVida();       
 
        baralho = new ArrayList<>(DECK_BASE);
        Collections.shuffle(baralho);
        mao.clear();
        descarte.clear();
 
        energia = energiaMax;
        btnFimTurno.setDisable(false);
 
        atualizarHUD();
        comprarCartas(5);
        logar("═══ " + inimigo.getNome() + " apareceu! ═══"); 
    }
 
    void jogarCarta(Carta c) {
        if (energia < c.getCusto()) {     
            logar("Energia insuficiente para jogar " + c.getNome() + "!");
            return;
        }
 
        energia -= c.getCusto();
        mao.remove(c);
        descarte.add(c);
 
        if (c.getDano() > 0) {             
            vidaIni = Math.max(0, vidaIni - c.getDano());
            logar(c.getIcone() + " " + c.getNome() + " → "
                  + c.getDano() + " de dano em " + inimigo.getNome() + "!");
        }
        if (c.getCura() > 0) {           
            vidaJog = Math.min(vidaMax, vidaJog + c.getCura());
            logar(c.getIcone() + " " + c.getNome() + " → curou " + c.getCura() + " de vida!");
        }
 
        atualizarHUD();
        renderizarMao();
 
        if (vidaIni <= 0) venceuBatalha();
    }
 
    @FXML
    void onFimTurno() {
        vidaJog = Math.max(0, vidaJog - inimigo.getDano());
        logar("💢 " + inimigo.getNome() + " atacou por " + inimigo.getDano() + "!");
 
        atualizarHUD();
 
        if (vidaJog <= 0) { perdeu(); return; }
 
        descarte.addAll(mao);
        mao.clear();
        energia = energiaMax;
        comprarCartas(5);
        logar("─── Seu turno ───");
    }
 
    void comprarCartas(int qtd) {
        for (int i = 0; i < qtd; i++) {
            if (baralho.isEmpty()) {
                baralho.addAll(descarte);
                descarte.clear();
                Collections.shuffle(baralho);
            }
            if (!baralho.isEmpty()) mao.add(baralho.remove(0));
        }
        renderizarMao();
    }
 
    void venceuBatalha() {
        iniIdx++;
        if (iniIdx >= INIMIGOS.size()) {
            logar("🏆 VOCÊ VENCEU O JOGO!");
            btnFimTurno.setDisable(true);
            painelMao.getChildren().clear();
        } else {
            logar("✔ " + inimigo.getNome() + " derrotado! Próximo inimigo...");
            iniciarBatalha();
        }
    }
 
    void perdeu() {
        logar("💀 Você foi derrotado...");
        btnFimTurno.setDisable(true);
        painelMao.getChildren().clear();
    }
 
    // ──────────────────────────────────────────────────────
    // VISUAL DAS CARTAS
    // ──────────────────────────────────────────────────────
 
    void renderizarMao() {
        painelMao.getChildren().clear();
        for (Carta c : mao) {
            painelMao.getChildren().add(criarCartaVisual(c));
        }
    }
 
    VBox criarCartaVisual(Carta c) {
        Rectangle fundo = new Rectangle(90, 130);
        fundo.setFill(Color.web(c.getCor()));     
        fundo.setArcWidth(10); fundo.setArcHeight(10);
        fundo.setStroke(Color.web("#fdcb6e"));
        fundo.setStrokeWidth(1.5);
 
        Label custo = new Label(
            "⚡".repeat(c.getCusto() == 0 ? 0 : c.getCusto()) +
            (c.getCusto() == 0 ? "FREE" : "")
        );
        custo.setStyle("-fx-font-size: 11px; -fx-text-fill: #fdcb6e;");
 
        Label icone = new Label(c.getIcone());     
        icone.setStyle("-fx-font-size: 30px;");
 
        Label nome = new Label(c.getNome());       
        nome.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; " +
                      "-fx-text-fill: white; -fx-wrap-text: true;");
        nome.setMaxWidth(80);
        nome.setTextAlignment(TextAlignment.CENTER);
        nome.setAlignment(Pos.CENTER);
 
        String efeitoTxt = c.getDano() > 0 ? "⚔ " + c.getDano() + " dano" : "";
        if (c.getCura() > 0)
            efeitoTxt += (efeitoTxt.isEmpty() ? "" : "\n") + "💚 " + c.getCura() + " cura";
        Label efeito = new Label(efeitoTxt);
        efeito.setStyle("-fx-font-size: 11px; -fx-text-fill: #dfe6e9;");
        efeito.setTextAlignment(TextAlignment.CENTER);
        efeito.setAlignment(Pos.CENTER);
 
        VBox carta = new VBox(4, custo, icone, nome, efeito);
        carta.setAlignment(Pos.TOP_CENTER);
        carta.setPrefSize(90, 130);
        carta.setMaxSize(90, 130);
        carta.setStyle("-fx-padding: 8 4 4 4;");
        carta.setCursor(Cursor.HAND);
 
        StackPane sp = new StackPane(fundo, carta);
        sp.setPrefSize(90, 130);
 
        sp.setOnMouseEntered(e -> { sp.setTranslateY(-10); fundo.setStroke(Color.WHITE); });
        sp.setOnMouseExited(e  -> { sp.setTranslateY(0);   fundo.setStroke(Color.web("#fdcb6e")); });
        sp.setOnMouseClicked(e -> jogarCarta(c));
 
        // Carta fica cinza se não houver energia suficiente
        if (energia < c.getCusto()) {
            fundo.setOpacity(0.4);
            carta.setOpacity(0.4);
            sp.setCursor(Cursor.DEFAULT);
            sp.setOnMouseEntered(null);
            sp.setOnMouseExited(null);
            sp.setOnMouseClicked(null);
        }
 
        return new VBox(sp);
    }
 
    // ──────────────────────────────────────────────────────
    // HUD
    // ──────────────────────────────────────────────────────
 
    void atualizarHUD() {
        lblSpriteInimigo.setText(inimigo.getSprite());  // era inimigo.sprite()
        lblNomeInimigo.setText(inimigo.getNome());
        lblVidaIniTxt.setText("Vida: " + vidaIni + " / " + inimigo.getVida());
        barVidaIni.setProgress((double) vidaIni / inimigo.getVida());
        lblIntencao.setText("⚔ Vai atacar por " + inimigo.getDano());
 
        lblVidaJogTxt.setText("Vida: " + vidaJog + " / " + vidaMax);
        barVidaJog.setProgress((double) vidaJog / vidaMax);
 
        lblEnergia.setText("⚡".repeat(energia) + "🔘".repeat(energiaMax - energia));
    }
 
    void logar(String msg) {
        log.appendText(msg + "\n");
        log.setScrollTop(Double.MAX_VALUE);
    }
}