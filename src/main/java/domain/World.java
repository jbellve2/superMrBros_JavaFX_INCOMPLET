package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Món de la pantalla 1 de Super Mario Bros: plataformes, blocs, canonades,
 * monedes i la bandera final. No inclou túnels.
 */
public class World {

    //<editor-fold desc="PROPIETATS">
    private final List<Platform> platforms;
    private final List<Coin> coins;
    private final int width;
    private final int height;
    private final double flagX;
    private final double flagTopY;
    private final double flagWidth;
    private final double flagHeight;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">
    /**
     * Crea un món buit amb les dimensions indicades.
     *
     * @param width amplada del món
     * @param height alçada del món
     * @param flagX posició X de la bandera
     * @param flagTopY posició Y de la part superior del pal de la bandera
     * @param flagWidth amplada de la zona de col·lisió de la bandera
     * @param flagHeight alçada de la zona de col·lisió de la bandera
     */
    public World(int width, int height, double flagX, double flagTopY,
                 double flagWidth, double flagHeight) {
        this.platforms = new ArrayList<Platform>();
        this.coins = new ArrayList<Coin>();
        this.width = width;
        this.height = height;
        this.flagX = flagX;
        this.flagTopY = flagTopY;
        this.flagWidth = flagWidth;
        this.flagHeight = flagHeight;
    }
    //</editor-fold>

    //<editor-fold desc="GETTERS & SETTERS">
    /** Retorna l'amplada del món. */
    public int getWidth() {
        return width;
    }

    /** Retorna l'alçada del món. */
    public int getHeight() {
        return height;
    }

    /** Retorna la llista de plataformes. */
    public List<Platform> getPlatforms() {
        return platforms;
    }

    /** Retorna la llista de monedes. */
    public List<Coin> getCoins() {
        return coins;
    }

    /** Retorna el rectangle de la bandera final. */
    public Rect getFlagRect() {
        return new Rect(flagX, flagTopY, flagWidth, flagHeight);
    }

    /** Retorna la posició X de la bandera. */
    public double getFlagX() {
        return flagX;
    }

    /** Retorna la posició Y superior de la bandera. */
    public double getFlagTopY() {
        return flagTopY;
    }
    //</editor-fold>

    //<editor-fold desc="METHODS">
    /**
     * Afegeix una plataforma al món.
     *
     * @param platform plataforma a afegir
     */
    public void addPlatform(Platform platform) {
        platforms.add(platform);
    }

    /**
     * Afegeix una moneda al món.
     *
     * @param coin moneda a afegir
     */
    public void addCoin(Coin coin) {
        coins.add(coin);
    }

    /**
     * Crea el món complet de la pantalla 1: terra, plataformes, blocs,
     * canonades, monedes i bandera. No hi ha túnels. Totes les plataformes
     * són accessibles amb l'alçada màxima de salt del Mario.
     *
     * @return el món construït
     */
    public static World createLevelOne() {
        int tile = Constants.TILE_SIZE;
        int groundTop = Constants.GROUND_ROW * tile;
        // La zona de col·lisió de la bandera és tot el pal, des del cim fins al
        // terra, i prou ampla perquè el Mario la toque en arribar-hi en salt.
        World world = new World(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT,
                Constants.WORLD_WIDTH - 120.0, 80.0, 40.0, groundTop - 80.0);

        // Terra sòlid de banda a banda.
        world.addPlatform(new Platform(
                new Rect(0, groundTop, Constants.WORLD_WIDTH,
                        Constants.WORLD_HEIGHT - groundTop),
                Platform.Type.GROUND, false));

        // Blocs de la primera zona: fila de blocs flotants, a 2 cel·les del
        // terra (assolibles amb un salt des del terra).
       // primeres 2 plataformes //
        world.addBlockRow(13, 16, 7, Platform.Type.BLOCK);
        world.addBlockRow(19, 21, 7, Platform.Type.BRICK);

        // Canonades: dues canonades de terra sòlides (sense túnels).
        world.addPipe(24, 2);
        world.addPipe(29, 3);

        // Plataformes flotants per saltar, a alçada assolible amb un salt
        // (la primera a 2 cel·les del terra, la segona a 1 cel·la de la primera).
        world.addPlatform(new Platform(
                new Rect(34 * tile, 12 * tile, 4 * tile, tile * 0.5),
                Platform.Type.FLOATING, false));
        world.addPlatform(new Platform(
                new Rect(40 * tile, 11 * tile, 3 * tile, tile * 0.5),
                Platform.Type.FLOATING, false));

        // Blocs alts per encapçalar (fila 12: 2 cel·les sobre el terra,
        // assolibles amb un salt des del terra).
        world.addBlockRow(46, 48, 11, Platform.Type.BRICK);
        world.addBlockRow(50, 51, 11, Platform.Type.BLOCK);

        // Segon tram del nivell (columnes 67-103): més blocs, canonades i
        // plataformes flotants per allargar la pantalla 1. Tots els blocs i
        // plataformes estan a 2 cel·les del terra o a 1 cel·la d'un altre
        // suport, assolibles de graó en graó.
        world.addBlockRow(67, 69, 11, Platform.Type.BLOCK);
        world.addBlockRow(73, 76, 11, Platform.Type.BRICK);
        world.addPipe(79, 2);
        world.addPlatform(new Platform(
                new Rect(82 * tile, 12 * tile, 4 * tile, tile * 0.5),
                Platform.Type.FLOATING, false));
        world.addPlatform(new Platform(
                new Rect(88 * tile, 11 * tile, 3 * tile, tile * 0.5),
                Platform.Type.FLOATING, false));
        world.addBlockRow(92, 93, 10, Platform.Type.BRICK);
        world.addBlockRow(95, 96, 10, Platform.Type.BLOCK);
        world.addBlockRow(98, 99, 10, Platform.Type.BRICK);
        world.addBlockRow(100, 101, 12, Platform.Type.BRICK);
        world.addBlockRow(102, 103, 12, Platform.Type.BRICK);
        // Plataforma flotant extra a la part final, a 2 cel·les del terra
        // (assolible amb un salt des del terra a x=98).
        world.addPlatform(new Platform(
                new Rect(98 * tile, 12 * tile, 3 * tile, tile * 0.5),
                Platform.Type.FLOATING, false));

        // Escala final gran (columnes 104-113), a tocar de la bandera (que és
        // a la columna 116): 10 escalons, cada un una cel·la més alt que
        // l'anterior, fins a 10 cel·les (400 px). Des del darrer escaló, amb
        // un salt, s'assoleix el cim de la bandera.
        int stairsX = 104;
        int stairsSteps = 10;
        for (int i = 0; i < stairsSteps; i++) {
            double stairHeight = (i + 1) * tile;
            world.addPlatform(new Platform(
                    new Rect((stairsX + i) * tile, groundTop - stairHeight,
                            tile, stairHeight),
                    Platform.Type.STAIR, false));
        }

        // Monedes repartides per tot el nivell.
        world.addCoin(new Coin(13 * tile + 8, 8 * tile + 8, 24));
        world.addCoin(new Coin(15 * tile + 8, 8 * tile + 8, 24));
        world.addCoin(new Coin(17 * tile + 8, 8 * tile + 8, 24));
        world.addCoin(new Coin(20 * tile + 8, 10 * tile, 24));
        world.addCoin(new Coin(26 * tile + 8, 9 * tile, 24));
        world.addCoin(new Coin(35 * tile + 20, 11 * tile, 24));
        world.addCoin(new Coin(41 * tile + 20, 10 * tile, 24));
        world.addCoin(new Coin(47 * tile + 8, 10 * tile, 24));
        world.addCoin(new Coin(52 * tile + 8, 10 * tile, 24));
        world.addCoin(new Coin(69 * tile + 8, 8 * tile + 8, 24));
        world.addCoin(new Coin(74 * tile + 8, 10 * tile, 24));
        world.addCoin(new Coin(83 * tile + 20, 11 * tile, 24));
        world.addCoin(new Coin(89 * tile + 20, 10 * tile, 24));
        world.addCoin(new Coin(93 * tile + 8, 10 * tile, 24));
        world.addCoin(new Coin(97 * tile + 8, 10 * tile, 24));

        return world;
    }

    /**
     * Afegeix una fila de blocs a partir d'una columna inicial i una de final.
     *
     * @param startColumn columna inicial
     * @param endColumn columna final (inclosa)
     * @param row fila on es col·loquen
     * @param type tipus de bloc
     */
    public void addBlockRow(int startColumn, int endColumn, int row,
                            Platform.Type type) {
        int tile = Constants.TILE_SIZE;
        for (int column = startColumn; column <= endColumn; column++) {
            boolean breakable = type == Platform.Type.BRICK;
            addPlatform(new Platform(
                    new Rect(column * tile, row * tile, tile, tile),
                    type, breakable));
        }
    }

    /**
     * Afegeix una canonada sòlida de la mida indicada a partir d'una columna.
     * No és un túnel: només és una plataforma opaca.
     *
     * @param column columna on comença la canonada
     * @param heightTiles alçada de la canonada en cel·les
     */
    public void addPipe(int column, int heightTiles) {
        int tile = Constants.TILE_SIZE;
        double groundTop = Constants.GROUND_ROW * tile;
        double pipeHeight = heightTiles * tile;
        addPlatform(new Platform(
                new Rect(column * tile, groundTop - pipeHeight, tile * 2, pipeHeight),
                Platform.Type.BLOCK, false));
    }
    //</editor-fold>
}
