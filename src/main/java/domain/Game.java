package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Estat complet d'una partida de la pantalla 1 de Super Mario Bros. Conté el
 * món, el jugador i els enemics, i aplica les regles de moviment, col·lisió,
 * recollida de monedes i final de partida.
 */
public class Game {

    //<editor-fold desc="VARIABLES GLOBALS">
    /**
     * Punts per cada moneda recollida.
     */
    public static final int COIN_POINTS = 100;

    /**
     * Punts per cada enemic eliminat.
     */
    public static final int ENEMY_POINTS = 200;

    /**
     * Nombre de vides inicials.
     */
    public static final int INITIAL_LIVES = 3;

    /**
     * Nombre de passos de simulació d'invulnerabilitat després de perdre una vida.
     */
    private static final int INVINCIBLE_STEPS = 90;

    /**
     * Separació màxima entre el peu del Mario i el cap del Goomba per trepitjar-lo.
     */
    private static final double STOMP_TOLERANCE = 16.0;

    /**
     * Marge horitzontal (en píxels) que s'amplia la zona del Goomba a cada
     * costat per decidir si el Mario el trepitja: n'hi ha prou que el
     * rectangle del Mario solape amb el Goomba ampliat, encara que no estiga
     * centrat exactament sobre d'ell.
     */
    private static final double STOMP_MARGIN_X = 8.0;

    /**
     * Alçada de la zona del cim de la bandera que també dona la victòria.
     */
    private static final double FLAG_TOP_ZONE = 80.0;

    /**
     * Límit inferior del món a partir del qual el Mario ha caigut a un buit.
     */
    private static final double FALL_LIMIT = Constants.WORLD_HEIGHT + 200.0;

    /**
     * Estat de la partida.
     */
    public enum State {
        PLAYING,
        WON,
        GAME_OVER
    }
    //</editor-fold>

    //<editor-fold desc="PROPIETATS">
    private World world;
    private Player player;
    private List<Goomba> goombas;
    private int score;
    private int coinsCollected;
    private int lives;
    private State state;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">

    /**
     * Crea una partida nova al nivell 1.
     */
    public Game() {
        restart();
    }
    //</editor-fold>

    //<editor-fold desc="GETTERS & SETTERS">

    /**
     * Retorna el món.
     */
    public World getWorld() {
        return world;
    }

    /**
     * Retorna el jugador.
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Retorna la llista de Goombes.
     */
    public List<Goomba> getGoombas() {
        return goombas;
    }

    /**
     * Retorna el Goomba viu a la posició indicada de la llista.
     *
     * @param index índex del Goomba
     * @return el Goomba
     */
    public Goomba getGoomba(int index) {
        return goombas.get(index);
    }

    /**
     * Retorna la puntuació.
     */
    public int getScore() {
        return score;
    }

    /**
     * Retorna el nombre de monedes recollides.
     */
    public int getCoinsCollected() {
        return coinsCollected;
    }

    /**
     * Retorna les vides restants.
     */
    public int getLives() {
        return lives;
    }

    /**
     * Retorna l'estat de la partida.
     */
    public State getState() {
        return state;
    }

    /**
     * Indica si la partida encara es pot jugar.
     */
    public boolean isPlaying() {
        return state == State.PLAYING;
    }

    /**
     * Indica si el jugador ha guanyat.
     */
    public boolean isWon() {
        return state == State.WON;
    }

    /**
     * Indica si el jugador ha perdut totes les vides.
     */
    public boolean isGameOver() {
        return state == State.GAME_OVER;
    }
    //</editor-fold>

    //<editor-fold desc="METHODS">

    /**
     * Reinicia la partida a l'estat inicial.
     */
    public void restart() {
        this.world = World.createLevelOne();
        double startY = Constants.GROUND_ROW * Constants.TILE_SIZE - Player.HEIGHT;
        this.player = new Player(80, startY);
        this.goombas = createGoombas();
        this.score = 0;
        this.coinsCollected = 0;
        this.lives = INITIAL_LIVES;
        this.state = State.PLAYING;
    }

    /**
     * Crea els Goombes del nivell, un per cada tram: un al primer tram, un
     * després de les canonades, un d'elevat damunt d'una plataforma flotant i
     * un al segon tram nou del nivell.
     *
     * @return la llista de Goombes
     */
    private List<Goomba> createGoombas() {
        List<Goomba> list = new ArrayList<Goomba>();
        double tile = Constants.TILE_SIZE;
        double groundY = Constants.GROUND_ROW * tile;
        double size = 36.0;

        // Tram 1: sobre el terra, entre els blocs inicials i les canonades.
        list.add(new Goomba(13 * tile, groundY - size, size, size,
                4 * tile, 18 * tile));

        // Tram 2: sobre el terra, en una zona lliure de canonades: per la dreta
        // de la segona canonada (que ocupa les columnes 29-30) i fins a la
        // plataforma flotant (columna 34).
        list.add(new Goomba(31 * tile, groundY - size, size, size,
                31 * tile, 34 * tile));

        // Tram 3: elevat damunt de la primera plataforma flotant (col. 34-37).
        Platform floating = findPlatform(34 * tile, 12 * tile);
        if (floating != null) {
            list.add(Goomba.onPlatform(floating, 10.0, size, size));
        }



        // Tram 4: sobre el terra, al nou tram del nivell, en una zona lliure
        // (després de la canonada de la col. 79 i abans dels blocs de la 92).
        // El límit esquerre ha de deixar marge per la mida del Goomba.
        list.add(new Goomba(82 * tile, groundY - size, size, size,
                81 * tile, 91 * tile));


        Platform floating2 = findPlatform(34 * tile, 12 * tile);
        if (floating != null) {
            list.add(Goomba.onPlatform(floating, 10.0, size, size));
        }


        return list;
    }

    /**
     * Cerca una plataforma del món per la seva posició.
     *
     * @param x coordenada X de la vora esquerra
     * @param y coordenada Y de la part superior
     * @return la plataforma trobada o null si no existeix
     */
    private Platform findPlatform(double x, double y) {
        List<Platform> platforms = world.getPlatforms();
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            if (platform.getRect().getX() == x && platform.getRect().getY() == y) {
                return platform;
            }
        }
        return null;
    }

    /**
     * Fa saltar el Mario si és possible.
     *
     * @return cert si ha saltat
     */
    public boolean jump() {
        if (state != State.PLAYING || player.isDead()) {
            return false;
        }
        return player.jump();
    }

    /**
     * Avança la simulació un pas de temps.
     *
     * @param deltaTime   temps transcorregut en segons
     * @param movingLeft  cert si el jugador prem esquerra
     * @param movingRight cert si el jugador prem dreta
     */
    public void update(double deltaTime, boolean movingLeft,
                       boolean movingRight) {
        if (state != State.PLAYING) {
            return;
        }
        if (player.isDead()) {
            return;
        }

        player.applyHorizontalInput(movingLeft, movingRight, deltaTime);
        player.applyGravity(deltaTime);

        // Primer el moviment vertical (recolzament) i després l'horitzontal
        // perquè una col·lisió lateral no arrossegue l'ajust vertical.
        movePlayerVertically(deltaTime);
        movePlayerHorizontally(deltaTime);
        keepPlayerInWorld();
        player.tickInvincibility();

        checkCoins();
        checkGoombas();
        updateGoombas(deltaTime);
        checkFlag();
        checkFall();
    }

    private void movePlayerHorizontally(double deltaTime) {
        double dx = player.getVelocityX() * deltaTime;
        player.setX(player.getX() + dx);
        Rect playerRect = player.getRect();
        for (int i = 0; i < world.getPlatforms().size(); i++) {
            Platform platform = world.getPlatforms().get(i);
            if (!platform.getRect().intersects(playerRect)) {
                continue;
            }
            if (dx > 0) {
                player.setX(platform.getRect().getX() - Player.WIDTH);
            } else if (dx < 0) {
                player.setX(platform.getRect().getMaxX());
            }
            playerRect = player.getRect();
        }
    }

    private void movePlayerVertically(double deltaTime) {
        double dy = player.getVelocityY() * deltaTime;
        player.setY(player.getY() + dy);
        player.setOnGround(false);
        Rect playerRect = player.getRect();
        for (int i = 0; i < world.getPlatforms().size(); i++) {
            Platform platform = world.getPlatforms().get(i);
            if (!platform.getRect().intersects(playerRect)) {
                continue;
            }
            if (dy > 0) {
                // Recolzament sobre la plataforma.
                player.setY(platform.getRect().getY() - Player.HEIGHT);
                player.setOnGround(true);
                player.setVelocityY(0);
            } else if (dy < 0) {
                // Colpejar des de baix.
                player.setY(platform.getRect().getMaxY());
                player.setVelocityY(0);
                if (platform.isBreakable()) {
                    world.getPlatforms().remove(i);
                    i--;
                }
            } else {
                // Sense moviment vertical: només és una col·lisió lateral.
                // No s'ajusta la posició per no sobreescriure l'ajust horitzontal.
                continue;
            }
            playerRect = player.getRect();
        }
    }

    private void keepPlayerInWorld() {
        if (player.getX() < 0) {
            player.setX(0);
        }
        if (player.getX() + Player.WIDTH > world.getWidth()) {
            player.setX(world.getWidth() - Player.WIDTH);
        }
    }

    private void updateGoombas(double deltaTime) {
        for (int i = 0; i < goombas.size(); i++) {
            Goomba goomba = goombas.get(i);
            if (goomba.isAlive()) {
                goomba.update(deltaTime);
            }
        }
    }

    private void checkCoins() {
        Rect playerRect = player.getRect();
        for (int i = 0; i < world.getCoins().size(); i++) {
            Coin coin = world.getCoins().get(i);
            if (!coin.isCollected() && playerRect.intersects(coin.getRect())) {
                coin.collect();
                coinsCollected++;
                score += COIN_POINTS;
            }
        }
    }

    private void checkGoombas() {
        Rect playerRect = player.getRect();
        for (int i = 0; i < goombas.size(); i++) {
            Goomba goomba = goombas.get(i);
            if (!goomba.isAlive()) {
                continue;
            }
            Rect goombaRect = goomba.getRect();
            if (!playerRect.intersects(goombaRect)) {
                continue;
            }
            // Solapament horitzontal amb el Goomba ampliat en X: el Mario no
            // cal que estiga centrat exactament sobre d'ell.
            double inflatedLeft = goombaRect.getX() - STOMP_MARGIN_X;
            double inflatedRight = goombaRect.getMaxX() + STOMP_MARGIN_X;
            boolean overlapsX = playerRect.getMaxX() > inflatedLeft
                    && playerRect.getX() < inflatedRight;
            boolean above = playerRect.getMaxY() - goombaRect.getY() <= STOMP_TOLERANCE
                    && playerRect.getMaxY() > goombaRect.getY()
                    && overlapsX
                    && player.getVelocityY() >= 0;
            if (above) {
                // El Mario cau sobre el cap del Goomba: el Goomba mor sempre
                // que estiga recolzat; si no ho està, el Mario el travessa
                // (no pot quedar-se encastat perquè el Goomba va per terra).
                if (isGoombaSupported(goomba)) {
                    goomba.kill();
                    score += ENEMY_POINTS;
                    player.setVelocityY(Player.JUMP_SPEED * 0.6);
                    player.setOnGround(false);
                    playerRect = player.getRect();
                }
            } else if (!player.isInvincible()) {
                // Tocar l'enemic pel costat: perd vida.
                loseLife();
                return;
            }
        }
    }

    /**
     * Comprova si un Goomba està recolzat sobre una plataforma o el terra.
     *
     * @param goomba enemic a comprovar
     * @return cert si el Goomba té suport immediatament per davall
     */
    private boolean isGoombaSupported(Goomba goomba) {
        Rect rect = goomba.getRect();
        for (int i = 0; i < world.getPlatforms().size(); i++) {
            Rect platform = world.getPlatforms().get(i).getRect();
            boolean overlapsX = platform.getX() < rect.getMaxX()
                    && platform.getMaxX() > rect.getX();
            boolean sameLevel = Math.abs(platform.getY() - rect.getMaxY()) < 2.0;
            if (overlapsX && sameLevel) {
                return true;
            }
        }
        return false;
    }

    private void checkFlag() {
        if (state != State.PLAYING) {
            return;
        }
        if (player.getRect().intersects(world.getFlagRect())) {
            state = State.WON;
            return;
        }
        // Arribar a dalt de tot de la bandera (el cim del pal) també guanya.
        Rect top = new Rect(world.getFlagRect().getX(),
                world.getFlagRect().getY(), world.getFlagRect().getWidth(),
                FLAG_TOP_ZONE);
        if (player.getRect().intersects(top)) {
            state = State.WON;
        }
    }

    private void checkFall() {
        if (state != State.PLAYING) {
            return;
        }
        if (player.getY() > FALL_LIMIT) {
            loseLife();
        }
    }

    private void loseLife() {
        lives--;
        if (lives <= 0) {
            lives = 0;
            state = State.GAME_OVER;
            player.kill();
        } else {
            // Tornar a la posició inicial sense reiniciar punts ni monedes.
            double startY = Constants.GROUND_ROW * Constants.TILE_SIZE
                    - Player.HEIGHT;
            this.player = new Player(80, startY);
            this.player.setInvincible(INVINCIBLE_STEPS);
        }
    }
    //</editor-fold>
}
