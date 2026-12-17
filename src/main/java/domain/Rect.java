package domain;

/**
 * Rectangle alineat amb els eixos en coordenades del món, expressat amb la
 * cantonada superior esquerra i les dimensions.
 */
public class Rect {

    //<editor-fold desc="PROPIETATS">
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">
    /**
     * Crea un rectangle.
     *
     * @param x coordenada X de la cantonada superior esquerra
     * @param y coordenada Y de la cantonada superior esquerra
     * @param width amplada del rectangle
     * @param height alçada del rectangle
     */
    public Rect(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    //</editor-fold>

    //<editor-fold desc="GETTERS & SETTERS">
    /** Retorna la coordenada X de la vora esquerra. */
    public double getX() {
        return x;
    }

    /** Retorna la coordenada Y de la vora superior. */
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

    /** Retorna la coordenada X de la vora dreta. */
    public double getMaxX() {
        return x + width;
    }

    /** Retorna la coordenada Y de la vora inferior. */
    public double getMaxY() {
        return y + height;
    }

    /** Retorna el centre horitzontal. */
    public double getCenterX() {
        return x + width / 2.0;
    }

    /** Retorna el centre vertical. */
    public double getCenterY() {
        return y + height / 2.0;
    }
    //</editor-fold>

    //<editor-fold desc="METHODS">
    /**
     * Comprova si aquest rectangle s'encavalca amb un altre.
     *
     * @param other rectangle a comprovar
     * @return cert si els dos rectangles es toquen o es superposen
     */
    public boolean intersects(Rect other) {
        if (other == null) {
            return false;
        }
        return this.x < other.getMaxX() && this.getMaxX() > other.x
                && this.y < other.getMaxY() && this.getMaxY() > other.y;
    }

    /** Retorna el mínim entre dos valors. */
    public static double min(double a, double b) {
        if (a < b) {
            return a;
        }
        return b;
    }

    /** Retorna el màxim entre dos valors. */
    public static double max(double a, double b) {
        if (a > b) {
            return a;
        }
        return b;
    }
    //</editor-fold>
}
