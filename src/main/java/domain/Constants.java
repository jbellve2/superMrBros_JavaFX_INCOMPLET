package domain;

/**
 * Constants de configuració del món de Super Mario Bros (pantalla 1).
 */
public final class Constants {

    //<editor-fold desc="VARIABLES GLOBALS">
    /** Amplada total del món en píxels. */
    public static final int WORLD_WIDTH = 4800;

    /** Alçada total del món en píxels. */
    public static final int WORLD_HEIGHT = 600;

    /** Mida d'una cel·la de la quadrícula del món. */
    public static final int TILE_SIZE = 40;

    /** Amplada visible de la vista. */
    public static final int VIEW_WIDTH = 1000;

    /** Alçada visible de la vista. */
    public static final int VIEW_HEIGHT = 600;

    /** Fila de la quadrícula on comença el terra. */
    public static final int GROUND_ROW = 14;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">
    private Constants() {
    }
    //</editor-fold>
}
