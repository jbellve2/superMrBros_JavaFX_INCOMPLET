package domain;

/**
 * Mario controlat pel jugador. Gestiona la posició, la velocitat, el salt i
 * l'estat de mort.
 */
public class Player {

    //<editor-fold desc="VARIABLES GLOBALS">
    /** Amplada del Mario. */
    public static final double WIDTH = 32.0;

    /** Alçada del Mario. */
    public static final double HEIGHT = 48.0;

    /** Velocitat màxima de moviment horitzontal en píxels per segon. */
    public static final double MOVE_SPEED = 220.0;

    /** Acceleració horitzontal en píxels per segon al quadrat. */
    public static final double ACCELERATION = 1600.0;

    /** Acceleració de la gravetat en píxels per segon al quadrat. */
    public static final double GRAVITY = 1500.0;

    /** Velocitat vertical inicial del salt en píxels per segon. */
    public static final double JUMP_SPEED = -560.0;

    /** Velocitat vertical màxima de caiguda. */
    public static final double MAX_FALL_SPEED = 900.0;

    /**
     * Alçada màxima (en píxels) que pot assolir el Mario en un salt des del
     * terra, calculada com v²/(2g) amb la velocitat inicial i la gravetat.
     */
    public static final double MAX_JUMP_HEIGHT =
            (JUMP_SPEED * JUMP_SPEED) / (2.0 * GRAVITY);
    //</editor-fold>

    //<editor-fold desc="PROPIETATS">
    private double x;
    private double y;
    private double velocityX;
    private double velocityY;
    private boolean onGround;
    private boolean facingRight;
    private boolean dead;
    private int invincibleFrames;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">
    /**
     * Crea el Mario a la posició inicial.
     *
     * @param x coordenada X inicial
     * @param y coordenada Y inicial
     */
    public Player(double x, double y) {
        this.x = x;
        this.y = y;
        this.velocityX = 0;
        this.velocityY = 0;
        this.onGround = false;
        this.facingRight = true;
        this.dead = false;
        this.invincibleFrames = 0;
    }
    //</editor-fold>

    //<editor-fold desc="GETTERS & SETTERS">
    /** Retorna el rectangle de col·lisió. */
    public Rect getRect() {
        return new Rect(x, y, WIDTH, HEIGHT);
    }

    /** Retorna la posició X. */
    public double getX() {
        return x;
    }

    /** Retorna la posició Y. */
    public double getY() {
        return y;
    }

    /** Retorna la velocitat horitzontal actual. */
    public double getVelocityX() {
        return velocityX;
    }

    /** Retorna la velocitat vertical actual. */
    public double getVelocityY() {
        return velocityY;
    }

    /** Indica si el Mario està tocant el terra. */
    public boolean isOnGround() {
        return onGround;
    }

    /** Indica si el Mario mira cap a la dreta. */
    public boolean isFacingRight() {
        return facingRight;
    }

    /** Indica si el Mario ha mort. */
    public boolean isDead() {
        return dead;
    }

    /** Indica si el Mario és invulnerable temporalment. */
    public boolean isInvincible() {
        return invincibleFrames > 0;
    }

    /** Fixa la posició X. */
    public void setX(double x) {
        this.x = x;
    }

    /** Fixa la posició Y. */
    public void setY(double y) {
        this.y = y;
    }

    /** Fixa la velocitat vertical. */
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }

    /** Fixa si el Mario està tocant el terra. */
    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    /**
     * Activa la invulnerabilitat durant un nombre de passos.
     *
     * @param frames passos de simulació en què serà invulnerable
     */
    public void setInvincible(int frames) {
        this.invincibleFrames = frames;
    }
    //</editor-fold>

    //<editor-fold desc="METHODS">
    /** Redueix en un pas la durada de la invulnerabilitat. */
    public void tickInvincibility() {
        if (invincibleFrames > 0) {
            invincibleFrames--;
        }
    }

    /** Marca el Mario com a mort. */
    public void kill() {
        this.dead = true;
    }

    /**
     * Aplica l'acceleració horitzontal segons les tecles premudes.
     *
     * @param movingLeft cert si es prem esquerra
     * @param movingRight cert si es prem dreta
     * @param deltaTime temps transcorregut en segons
     */
    public void applyHorizontalInput(boolean movingLeft, boolean movingRight,
                                     double deltaTime) {
        if (dead) {
            return;
        }
        if (movingLeft && !movingRight) {
            velocityX = velocityX - ACCELERATION * deltaTime;
            if (velocityX < -MOVE_SPEED) {
                velocityX = -MOVE_SPEED;
            }
            facingRight = false;
        } else if (movingRight && !movingLeft) {
            velocityX = velocityX + ACCELERATION * deltaTime;
            if (velocityX > MOVE_SPEED) {
                velocityX = MOVE_SPEED;
            }
            facingRight = true;
        } else {
            // Fricció per aturar-se quan no hi ha entrada.
            if (velocityX > 0) {
                velocityX = Math.max(0, velocityX - ACCELERATION * deltaTime);
            } else if (velocityX < 0) {
                velocityX = Math.min(0, velocityX + ACCELERATION * deltaTime);
            }
        }
    }

    /**
     * Aplica la gravetat i limita la velocitat de caiguda.
     *
     * @param deltaTime temps transcorregut en segons
     */
    public void applyGravity(double deltaTime) {
        velocityY = velocityY + GRAVITY * deltaTime;
        if (velocityY > MAX_FALL_SPEED) {
            velocityY = MAX_FALL_SPEED;
        }
    }

    /**
     * Inicia un salt si el Mario està tocant el terra.
     *
     * @return cert si el salt s'ha pogut iniciar
     */
    public boolean jump() {

        return false;
    }
    //</editor-fold>
}
