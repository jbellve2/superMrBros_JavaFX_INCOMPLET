package controller;

import domain.Coin;
import domain.Constants;
import domain.Game;
import domain.Goomba;
import domain.Platform;
import domain.Player;
import domain.Rect;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;

/**
 * Controlador de la pantalla principal de Super Mario Bros (pantalla 1).
 * Tradueix les tecles en moviment i salt del Mario, executa el bucle
 * d'animació i dibuixa el món a l'arena.
 */
public class CPrincipal {

    //<editor-fold desc="FXML COMPONENTS">
    @FXML
    private Canvas CVArena;

    @FXML
    private Label LBScore;

    @FXML
    private Label LBCoins;

    @FXML
    private Label LBLives;

    @FXML
    private Label LBGameState;
    //</editor-fold>

    //<editor-fold desc="VARIABLES GLOBALS">
    // Colors del món
    private static final Color COLOR_SKY = Color.web("#5c94fc");
    private static final Color COLOR_GROUND = Color.web("#c84c0c");
    private static final Color COLOR_GROUND_DARK = Color.web("#8b2e00");
    private static final Color COLOR_BRICK = Color.web("#c86428");
    private static final Color COLOR_BLOCK = Color.web("#e8a33d");
    private static final Color COLOR_FLOATING = Color.web("#2e9e5b");
    private static final Color COLOR_PIPE = Color.web("#00a800");
    private static final Color COLOR_PIPE_DARK = Color.web("#006400");
    private static final Color COLOR_COIN = Color.web("#fbd000");
    private static final Color COLOR_COIN_DARK = Color.web("#c89000");
    private static final Color COLOR_MARIO = Color.web("#d62828");
    private static final Color COLOR_MARIO_OVERALL = Color.web("#1d4ed8");
    private static final Color COLOR_SKIN = Color.web("#f6c39c");
    private static final Color COLOR_BOOT = Color.web("#5b2c0c");
    private static final Color COLOR_DARK = Color.web("#1f1f1f");
    private static final Color COLOR_SHADOW = Color.web("#3f6f3f");
    private static final Color COLOR_GOOMBA = Color.web("#8b4513");
    private static final Color COLOR_GOOMBA_FOOT = Color.web("#3d1f0a");
    private static final Color COLOR_FLAG_POLE = Color.web("#e8e8e8");
    private static final Color COLOR_FLAG_CLOTH = Color.web("#00c800");

    private static final String STATE_PLAYING = "En joc";
    private static final String STATE_WON = "Has arribat a la bandera! Prem R per tornar a jugar";
    private static final String STATE_GAME_OVER = "Has perdut! Prem R per tornar a jugar";

    // Pas fix de simulació (60 Hz).
    private static final double NANOS_PER_STEP = 1_000_000_000.0 / 60.0;
    private static final int MAX_STEPS_PER_FRAME = 5;
    private static final double SECONDS_PER_STEP = 1.0 / 60.0;
    //</editor-fold>

    //<editor-fold desc="PROPIETATS">
    private Game game;
    private AnimationTimer gameLoop;
    private long lastFrameNanos;
    private double accumulatedNanos;

    private boolean movingLeft;
    private boolean movingRight;

    // Últims valors mostrats al HUD per no tocar els nodes cada fotograma.
    private int shownScore = -1;
    private int shownCoins = -1;
    private int shownLives = -1;
    private String shownState;

    // Desplaçament horitzontal de la càmera seguit del Mario.
    private double cameraX;
    //</editor-fold>

    //<editor-fold desc="METHODS">
    @FXML
    private void initialize() {
        game = new Game();
        cameraX = 0;
        gameLoop = createGameLoop();
        refreshHud();
        redrawWorld();
    }

    @FXML
    private void handleRestartAction() {
        restartGame();
    }

    /**
     * Instal·la els gestors de teclat de l'escena. Les fletxes i l'espai
     * controlen el Mario; la tecla R reinicia la partida.
     *
     * @param scene escena on s'escolten les tecles
     */
    public void attachScene(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                KeyCode code = event.getCode();
                if (code == KeyCode.LEFT || code == KeyCode.A) {
                    movingLeft = true;
                    event.consume();
                } else if (code == KeyCode.RIGHT || code == KeyCode.D) {
                    movingRight = true;
                    event.consume();
                } else if (code == KeyCode.UP || code == KeyCode.SPACE
                        || code == KeyCode.W) {
                    game.jump();
                    event.consume();
                } else if (code == KeyCode.R) {
                    restartGame();
                    event.consume();
                }
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                KeyCode code = event.getCode();
                if (code == KeyCode.LEFT || code == KeyCode.A) {
                    movingLeft = false;
                } else if (code == KeyCode.RIGHT || code == KeyCode.D) {
                    movingRight = false;
                }
            }
        });
    }

    /** Arranca el bucle d'animació del joc. */
    public void startGame() {
        gameLoop.start();
    }

    /** Reinicia la partida i refresca la pantalla. */
    private void restartGame() {
        game.restart();
        movingLeft = false;
        movingRight = false;
        cameraX = 0;
        accumulatedNanos = 0;
        lastFrameNanos = 0;
        refreshHud();
        redrawWorld();
    }

    /**
     * Crea el bucle que es repeteix a cada fotograma del joc. La simulació
     * avança a passos fixos de 60 Hz encara que el refresc de pantalla siga
     * irregular.
     *
     * @return el bucle d'animació
     */
    private AnimationTimer createGameLoop() {
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void start() {
                lastFrameNanos = 0;
                accumulatedNanos = 0;
                super.start();
            }

            @Override
            public void handle(long now) {
                updateGame(now);
            }
        };
        return timer;
    }

    /** Executa els passos de simulació deguts segons el temps transcorregut. */
    private void updateGame(long now) {
        if (lastFrameNanos == 0) {
            lastFrameNanos = now;
            refreshHud();
            redrawWorld();
            return;
        }
        double elapsed = now - lastFrameNanos;
        lastFrameNanos = now;
        // Evita una allau de passos després d'una pausa o finestra oculta.
        accumulatedNanos += Math.min(elapsed, NANOS_PER_STEP * MAX_STEPS_PER_FRAME);

        int steps = 0;
        while (accumulatedNanos >= NANOS_PER_STEP && steps < MAX_STEPS_PER_FRAME) {
            stepGame();
            accumulatedNanos -= NANOS_PER_STEP;
            steps++;
        }
        if (steps == MAX_STEPS_PER_FRAME) {
            accumulatedNanos = 0;
        }
        refreshHud();
        redrawWorld();
    }

    /** Avança la partida un pas de simulació fix. */
    private void stepGame() {
        if (!game.isPlaying()) {
            return;
        }
        game.update(SECONDS_PER_STEP, movingLeft, movingRight);
        updateCamera();
    }

    /** Fa que la càmera seguisca el Mario mantenint-lo dins de la vista. */
    private void updateCamera() {
        double target = game.getPlayer().getX() - Constants.VIEW_WIDTH / 3.0;
        if (target < 0) {
            target = 0;
        }
        double maxCamera = Constants.WORLD_WIDTH - Constants.VIEW_WIDTH;
        if (target > maxCamera) {
            target = maxCamera;
        }
        cameraX = target;
    }

    /** Actualitza la puntuació, les monedes, les vides i el missatge d'estat. */
    private void refreshHud() {
        int score = game.getScore();
        if (score != shownScore) {
            LBScore.setText("Punts: " + score);
            shownScore = score;
        }
        int coins = game.getCoinsCollected();
        if (coins != shownCoins) {
            LBCoins.setText("Monedes: " + coins);
            shownCoins = coins;
        }
        int lives = game.getLives();
        if (lives != shownLives) {
            LBLives.setText("Vides: " + lives);
            shownLives = lives;
        }
        String state;
        if (game.isWon()) {
            state = STATE_WON;
        } else if (game.isGameOver()) {
            state = STATE_GAME_OVER;
        } else {
            state = STATE_PLAYING;
        }
        if (!state.equals(shownState)) {
            showState(state, game.isWon());
            shownState = state;
        }
    }

    /** Mostra el missatge d'estat amb l'estil adequat segons si ha guanyat. */
    private void showState(String text, boolean won) {
        LBGameState.setText(text);
        if (won) {
            if (!LBGameState.getStyleClass().contains("state-won")) {
                LBGameState.getStyleClass().add("state-won");
            }
        } else {
            LBGameState.getStyleClass().remove("state-won");
        }
    }

    /** Redibuixa tot el món visible des de la posició de la càmera. */
    private void redrawWorld() {
        GraphicsContext gc = CVArena.getGraphicsContext2D();
        double width = CVArena.getWidth();
        double height = CVArena.getHeight();
        gc.setFill(COLOR_SKY);
        gc.fillRect(0, 0, width, height);

        drawPlatforms(gc);
        drawCoins(gc);
        drawFlag(gc);
        drawGoombas(gc);
        drawPlayer(gc);
    }

    private void drawPlatforms(GraphicsContext gc) {
        List<Platform> platforms = game.getWorld().getPlatforms();
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            Rect rect = platform.getRect();
            double screenX = rect.getX() - cameraX;
            if (screenX + rect.getWidth() < 0 || screenX > CVArena.getWidth()) {
                continue;
            }
            Color fill;
            Platform.Type type = platform.getType();
            if (type == Platform.Type.GROUND) {
                fill = COLOR_GROUND;
            } else if (type == Platform.Type.BRICK) {
                fill = COLOR_BRICK;
            } else if (type == Platform.Type.FLOATING) {
                fill = COLOR_FLOATING;
            } else {
                fill = COLOR_BLOCK;
            }
            gc.setFill(fill);
            gc.fillRect(screenX, rect.getY(), rect.getWidth(), rect.getHeight());
            gc.setStroke(COLOR_GROUND_DARK);
            gc.setLineWidth(2);
            gc.strokeRect(screenX, rect.getY(), rect.getWidth(), rect.getHeight());
            if (type == Platform.Type.GROUND) {
                gc.setStroke(COLOR_GROUND_DARK);
                gc.setLineWidth(1);
                double step = Constants.TILE_SIZE;
                double lineX = screenX;
                while (lineX < screenX + rect.getWidth()) {
                    gc.strokeLine(lineX, rect.getY(), lineX, rect.getY() + rect.getHeight());
                    lineX += step;
                }
            }
        }
    }

    private void drawCoins(GraphicsContext gc) {
        List<Coin> coins = game.getWorld().getCoins();
        for (int i = 0; i < coins.size(); i++) {
            Coin coin = coins.get(i);
            if (coin.isCollected()) {
                continue;
            }
            Rect rect = coin.getRect();
            double screenX = rect.getX() - cameraX;
            gc.setFill(COLOR_COIN);
            gc.fillOval(screenX, rect.getY(), rect.getWidth(), rect.getHeight());
            gc.setStroke(COLOR_COIN_DARK);
            gc.setLineWidth(2);
            gc.strokeOval(screenX, rect.getY(), rect.getWidth(), rect.getHeight());
        }
    }

    private void drawFlag(GraphicsContext gc) {
        Rect flag = game.getWorld().getFlagRect();
        double screenX = flag.getX() - cameraX;
        gc.setFill(COLOR_FLAG_POLE);
        gc.fillRect(screenX, flag.getY(), 6, flag.getHeight());
        gc.setFill(COLOR_FLAG_CLOTH);
        gc.fillRect(screenX + 6, flag.getY() + 10, flag.getWidth() - 6, 24);
    }

    private void drawGoombas(GraphicsContext gc) {
        List<Goomba> goombas = game.getGoombas();
        for (int i = 0; i < goombas.size(); i++) {
            Goomba goomba = goombas.get(i);
            if (goomba == null || !goomba.isAlive()) {
                continue;
            }
            Rect rect = goomba.getRect();
            double screenX = rect.getX() - cameraX;
            if (screenX + rect.getWidth() < 0 || screenX > CVArena.getWidth()) {
                continue;
            }
            gc.setFill(COLOR_GOOMBA);
            gc.fillOval(screenX, rect.getY(), rect.getWidth(), rect.getHeight());
            gc.setFill(COLOR_GOOMBA_FOOT);
            gc.fillRect(screenX + 2, rect.getY() + rect.getHeight() - 8,
                    rect.getWidth() - 4, 8);
        }
    }

    /**
     * Dibuixa en Mario dins del seu rectangle de col·lisió amb parts del cos
     * recognoscibles: cap, barret, bigot, ulls, tors, braços, cames i botes.
     * El dibuix s'orienta segons la direcció i s'anima segons l'estat (cames
     * alternant quan camina, braços aixecats quan salta).
     */
    private void drawPlayer(GraphicsContext gc) {
        Player player = game.getPlayer();
        if (player == null) {
            return;
        }
        // Parpelleig durant la invulnerabilitat.
        if (player.isInvincible() && ((System.nanoTime() / 100_000_000L) % 2 == 0)) {
            return;
        }
        Rect rect = player.getRect();
        double screenX = rect.getX() - cameraX;
        double x = screenX;
        double y = rect.getY();
        double w = rect.getWidth();
        double h = rect.getHeight();
        boolean facingRight = player.isFacingRight();
        boolean onGround = player.isOnGround();
        boolean moving = Math.abs(player.getVelocityX()) > 30.0;
        boolean jumping = !onGround;

        // Alternació senzilla de les cames mentre camina a terra.
        boolean leftLegForward = moving && onGround
                && ((System.nanoTime() / 150_000_000L) % 2 == 0);

        // Ombra al terra (quan és a prop del sòl).
        double groundY = Constants.GROUND_ROW * Constants.TILE_SIZE;
        double gap = groundY - (y + h);
        if (gap >= 0 && gap < 180) {
            double shadowWidth = w - gap / 20.0;
            if (shadowWidth < 12) {
                shadowWidth = 12;
            }
            gc.setFill(COLOR_SHADOW);
            gc.fillOval(x + (w - shadowWidth) / 2.0, groundY - 6, shadowWidth, 10);
        }

        // Proporcions dins del rectangle (32 x 48 px).
        double headSize = w * 0.62;
        double headX = x + (w - headSize) / 2.0;
        double capY = y;
        double headY = y + 5;
        double torsoY = y + 17;
        double torsoH = 17;
        double legsY = torsoY + torsoH;

        // Botes.
        gc.setFill(COLOR_BOOT);
        if (jumping) {
            gc.fillRect(x + 4, legsY + 7, 10, 7);
            gc.fillRect(x + w - 14, legsY + 5, 10, 7);
        } else if (leftLegForward) {
            gc.fillRect(x + 2, legsY + 11, 12, 5);
            gc.fillRect(x + w - 14, legsY + 7, 12, 5);
        } else {
            gc.fillRect(x + 4, legsY + 7, 12, 5);
            gc.fillRect(x + w - 16, legsY + 11, 12, 5);
        }

        // Cames (pantalons).
        gc.setFill(COLOR_MARIO_OVERALL);
        if (jumping) {
            gc.fillRect(x + 6, legsY, 8, 10);
            gc.fillRect(x + w - 14, legsY, 8, 8);
        } else if (leftLegForward) {
            gc.fillRect(x + 4, legsY, 9, 14);
            gc.fillRect(x + w - 13, legsY, 9, 10);
        } else {
            gc.fillRect(x + 5, legsY, 9, 10);
            gc.fillRect(x + w - 14, legsY, 9, 14);
        }

        // Tors: samarreta vermella i granota blava.
        gc.setFill(COLOR_MARIO);
        gc.fillRect(x + 5, torsoY, w - 10, torsoH);
        gc.setFill(COLOR_MARIO_OVERALL);
        gc.fillRect(x + 8, torsoY + torsoH * 0.55, w - 16, torsoH * 0.45);
        // Tirants.
        gc.fillRect(x + 10, torsoY, 3, torsoH * 0.6);
        gc.fillRect(x + w - 13, torsoY, 3, torsoH * 0.6);

        // Braços.
        gc.setFill(COLOR_SKIN);
        if (jumping) {
            // Braços aixecats en saltar.
            gc.fillRect(x + 1, torsoY - 6, 6, 12);
            gc.fillRect(x + w - 7, torsoY - 6, 6, 12);
        } else {
            gc.fillRect(x + 1, torsoY + 2, 6, 16);
            gc.fillRect(x + w - 7, torsoY + 2, 6, 16);
        }

        // Cap.
        gc.setFill(COLOR_SKIN);
        gc.fillOval(headX, headY, headSize, headSize);

        // Barret vermell.
        gc.setFill(COLOR_MARIO);
        gc.fillOval(headX - 1, capY, headSize + 2, 10);
        if (facingRight) {
            gc.fillRect(headX + headSize - 3, capY + 4, 8, 4);
        } else {
            gc.fillRect(headX - 4, capY + 4, 8, 4);
        }

        // Ulls.
        gc.setFill(COLOR_DARK);
        if (facingRight) {
            gc.fillOval(headX + headSize * 0.58, headY + 9, 3.5, 4.5);
        } else {
            gc.fillOval(headX + headSize * 0.25, headY + 9, 3.5, 4.5);
        }

        // Bigot.
        gc.setFill(COLOR_DARK);
        if (facingRight) {
            gc.fillRect(headX + headSize * 0.5, headY + 15, headSize * 0.42, 3);
        } else {
            gc.fillRect(headX + headSize * 0.08, headY + 15, headSize * 0.42, 3);
        }
    }
    //</editor-fold>
}
