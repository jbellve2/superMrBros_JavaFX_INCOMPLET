package domain;

import java.util.List;

/**
 * Enemic Goomba que camina d'esquerra a dreta entre dos límits horitzontals.
 * Quan toca un límit gira de direcció. Pot viure a terra o damunt d'una
 * plataforma elevada: en aquest cas fa mitja volta en arribar a les vores de
 * la plataforma i no cau ni la travessa.
 */
public class Goomba {

    //<editor-fold desc="VARIABLES GLOBALS">
    /** Velocitat de desplaçament en píxels per segon. */
    public static final double SPEED = 60.0;
    //</editor-fold>

    //<editor-fold desc="PROPIETATS">
    private final double y;
    private final double width;
    private final double height;
    private final double minX;
    private final double maxX;
    private double x;
    private int direction;
    private boolean alive;
    private boolean elevated;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">
    /**
     * Crea un Goomba que camina per terra entre dos límits horitzontals.
     *
     * @param x posició inicial (vora esquerra)
     * @param y posició inicial (vora superior)
     * @param width amplada
     * @param height alçada
     * @param minX límit esquerre pel qual pot caminar
     * @param maxX límit dret pel qual pot caminar
     */
    public Goomba(double x, double y, double width, double height,
                  double minX, double maxX) {
        this(x, y, width, height, minX, maxX, false);
    }

    /**
     * Crea un Goomba indicant si està elevat o camina per terra.
     *
     * @param x posició inicial (vora esquerra)
     * @param y posició inicial (vora superior)
     * @param width amplada
     * @param height alçada
     * @param minX límit esquerre pel qual pot caminar
     * @param maxX límit dret pel qual pot caminar
     * @param elevated cert si el Goomba viu damunt d'una plataforma elevada
     */
    public Goomba(double x, double y, double width, double height,
                  double minX, double maxX, boolean elevated) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.minX = minX;
        this.maxX = maxX;
        this.direction = -1;
        this.alive = true;
        this.elevated = elevated;
    }
    //</editor-fold>

    //<editor-fold desc="GETTERS & SETTERS">
    /** Retorna el rectangle de col·lisió. */
    public Rect getRect() {
        return new Rect(x, y, width, height);
    }

    /** Retorna la posició X. */
    public double getX() {
        return x;
    }

    /** Retorna la posició Y. */
    public double getY() {
        return y;
    }

    /** Retorna l'amplada. */
    public double getWidth() {
        return width;
    }

    /** Retorna l'alçada. */
    public double getHeight() {
        return height;
    }

    /** Retorna el límit esquerre de caminada (coordenada X). */
    public double getMinX() {
        return minX;
    }

    /** Retorna el límit dret de caminada (coordenada X). */
    public double getMaxX() {
        return maxX;
    }

    /** Retorna la direcció (-1 esquerra, 1 dreta). */
    public int getDirection() {
        return direction;
    }

    /** Indica si l'enemic encara és viu. */
    public boolean isAlive() {
        return alive;
    }

    /** Indica si el Goomba està elevat. */
    public boolean isElevated() {
        return elevated;
    }
    //</editor-fold>

    //<editor-fold desc="METHODS">
    /**
     * Crea un Goomba damunt d'una plataforma elevada. Els límits de caminada
     * són les vores de la plataforma, de manera que camina de vora a vora
     * sense caure'n.
     *
     * @param platform plataforma on camina el Goomba
     * @param startOffsetX separació des de la vora esquerra de la plataforma
     * @param width amplada del Goomba
     * @param height alçada del Goomba
     * @return el Goomba elevat
     */
    public static Goomba onPlatform(Platform platform, double startOffsetX,
                                    double width, double height) {
        Rect rect = platform.getRect();
        double startX = rect.getX() + startOffsetX;
        return new Goomba(startX, rect.getY() - height, width, height,
                rect.getX(), rect.getMaxX(), true);
    }

    /** Mata l'enemic (per exemple, quan el Mario el trepitja). */
    public void kill() {
        this.alive = false;
    }

    /**
     * Avança l'enemic una quantitat de temps. Si arriba als límits horitzontals
     * gira la direcció. Els límits d'un Goomba elevat són les vores de la seva
     * plataforma, per tant no cau ni la travessa.
     *
     * @param deltaTime temps transcorregut en segons
     */
    public void update(double deltaTime) {
        if (!alive) {
            return;
        }
        x = x + direction * SPEED * deltaTime;
        if (x <= minX) {
            x = minX;
            direction = 1;
        } else if (x + width >= maxX) {
            x = maxX - width;
            direction = -1;
        }
    }

    /**
     * Comprova si l'enemic ocupa una zona del món.
     *
     * @param other rectangle a comprovar
     * @return cert si hi ha contacte
     */
    public boolean intersects(Rect other) {
        return alive && getRect().intersects(other);
    }

    /**
     * Comprova que cap plataforma del món talla el Goomba (que no està
     * encastat dins d'una plataforma).
     *
     * @param platforms plataformes del món
     * @return cert si el Goomba està encastat amb alguna plataforma
     */
    public boolean isStuck(List<Platform> platforms) {
        Rect rect = getRect();
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            if (platform.getType() == Platform.Type.GROUND) {
                // El terra és el sòl de suport: no compta com a encastament.
                continue;
            }
            Rect platformRect = platform.getRect();
            boolean overlapsHorizontally = platformRect.getX() < rect.getMaxX()
                    && platformRect.getMaxX() > rect.getX();
            boolean overlapsVertically = platformRect.getY() < rect.getMaxY()
                    && platformRect.getMaxY() > rect.getY();
            if (overlapsHorizontally && overlapsVertically) {
                return true;
            }
        }
        return false;
    }
    //</editor-fold>
}
