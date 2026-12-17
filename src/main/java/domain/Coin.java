package domain;

/**
 * Moneda que el jugador pot recollir per sumar punts. Quan es recull deixa
 * d'estar activa.
 */
public class Coin {

    //<editor-fold desc="PROPIETATS">
    private final Rect rect;
    private boolean collected;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">
    /**
     * Crea una moneda a la posició indicada.
     *
     * @param x coordenada X de la cantonada superior esquerra
     * @param y coordenada Y de la cantonada superior esquerra
     * @param size mida de la moneda
     */
    public Coin(double x, double y, double size) {
        this.rect = new Rect(x, y, size, size);
        this.collected = false;
    }
    //</editor-fold>

    //<editor-fold desc="GETTERS & SETTERS">
    /** Retorna el rectangle de la moneda. */
    public Rect getRect() {
        return rect;
    }

    /** Retorna la coordenada X. */
    public double getX() {
        return rect.getX();
    }

    /** Retorna la coordenada Y. */
    public double getY() {
        return rect.getY();
    }

    /** Indica si la moneda ja s'ha recollit. */
    public boolean isCollected() {
        return collected;
    }
    //</editor-fold>

    //<editor-fold desc="METHODS">
    /** Marca la moneda com a recollida. */
    public void collect() {
        this.collected = true;
    }
    //</editor-fold>
}
