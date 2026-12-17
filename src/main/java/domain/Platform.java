package domain;

/**
 * Plataforma estàtica del món (terra, bloc flotant o escaló). Té una posició
 * fixa i una mida en píxels.
 */
public class Platform {

    //<editor-fold desc="VARIABLES GLOBALS">
    /** Tipus de plataforma que determina aspecte i comportament. */
    public enum Type {
        /** Terra sòlid que ocupa tota l'amplada del món. */
        GROUND,
        /** Bloc sòlid de la fila de blocs. */
        BLOCK,
        /** Bloc de maó (també sòlid). */
        BRICK,
        /** Plataforma flotant (sòlida per a caminar-hi). */
        FLOATING,
        /** Escaló de l'escala final. */
        STAIR
    }
    //</editor-fold>

    //<editor-fold desc="PROPIETATS">
    private final Rect rect;
    private final Type type;
    private final boolean breakable;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">
    /**
     * Crea una plataforma.
     *
     * @param rect rectangle que ocupa al món
     * @param type tipus de plataforma
     * @param breakable indica si el bloc es pot trencar en colpejar-lo des de baix
     */
    public Platform(Rect rect, Type type, boolean breakable) {
        this.rect = rect;
        this.type = type;
        this.breakable = breakable;
    }
    //</editor-fold>

    //<editor-fold desc="GETTERS & SETTERS">
    /** Retorna el rectangle de col·lisió. */
    public Rect getRect() {
        return rect;
    }

    /** Retorna el tipus de plataforma. */
    public Type getType() {
        return type;
    }

    /** Indica si el bloc es pot trencar. */
    public boolean isBreakable() {
        return breakable;
    }
    //</editor-fold>
}
