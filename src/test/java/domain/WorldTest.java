package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Proves unitàries de la construcció del món de la pantalla 1.
 */
public class WorldTest {

    @Test
    public void levelOneHasGroundAndBlocksAndFlag() {
        World world = World.createLevelOne();

        assertTrue(world.getPlatforms().size() > 20);
        assertTrue(world.getCoins().size() > 10);
        assertTrue(world.getWidth() > 0);
        assertTrue(world.getHeight() > 0);
        assertTrue(world.getFlagRect().getX() > 0);
    }

    @Test
    public void worldIsLongerThanTheOriginalScreen() {
        World world = World.createLevelOne();

        assertTrue(world.getWidth() > 3400);
        assertTrue(world.getFlagRect().getX() > 3400);
    }

    @Test
    public void secondSectionHasBlocksPipesAndFloatingPlatforms() {
        World world = World.createLevelOne();
        double sectionStart = 66 * Constants.TILE_SIZE;
        double stairsStart = 104 * Constants.TILE_SIZE;
        int platformsInSection = 0;
        int blocksInSection = 0;
        int bricksInSection = 0;
        int floatingInSection = 0;
        List<Platform> platforms = world.getPlatforms();
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            Rect rect = platform.getRect();
            if (rect.getX() <= sectionStart) {
                continue;
            }
            if (platform.getType() == Platform.Type.STAIR
                    && rect.getX() >= stairsStart) {
                // Els escalons finals es comproven en un altre test.
                continue;
            }
            platformsInSection++;
            if (platform.getType() == Platform.Type.BLOCK) {
                blocksInSection++;
            }
            if (platform.getType() == Platform.Type.BRICK) {
                bricksInSection++;
            }
            if (platform.getType() == Platform.Type.FLOATING) {
                floatingInSection++;
            }
        }

        // 3 blocs (67-69) + 1 canonada + 2 blocs (95-96) = 6 BLOCK;
        // 4 maons (73-76) + 2 maons (92-93) + 2 (98-99) + 2 (100-101)
        // + 2 (102-103) = 12 BRICK.
        assertEquals(6, blocksInSection);
        assertEquals(12, bricksInSection);
        assertTrue(floatingInSection >= 3);
        assertTrue(platformsInSection >= 20);
    }

    @Test
    public void finalStairsAreLargeAndCloseToTheFlag() {
        World world = World.createLevelOne();
        int stairCount = 0;
        double highestTop = Double.MAX_VALUE;
        double lastStairRight = 0;
        List<Platform> platforms = world.getPlatforms();
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            if (platform.getType() == Platform.Type.STAIR) {
                stairCount++;
                Rect rect = platform.getRect();
                if (rect.getY() < highestTop) {
                    highestTop = rect.getY();
                }
                if (rect.getMaxX() > lastStairRight) {
                    lastStairRight = rect.getMaxX();
                }
            }
        }

        assertTrue(stairCount >= 8, "Final stairs should be large");
        double stairsHeight = Constants.GROUND_ROW * Constants.TILE_SIZE - highestTop;
        assertTrue(stairsHeight >= 8 * Constants.TILE_SIZE);
        double flagX = world.getFlagRect().getX();
        assertTrue(flagX - lastStairRight <= 5 * Constants.TILE_SIZE,
                "Stairs should be close to the flag");
        assertTrue(flagX - lastStairRight > 0);
    }

    @Test
    public void thereIsAPipeInEachSection() {
        World world = World.createLevelOne();
        int pipesFirstSection = 0;
        int pipesSecondSection = 0;
        List<Platform> platforms = world.getPlatforms();
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            Rect rect = platform.getRect();
            double tile = Constants.TILE_SIZE;
            boolean isPipeShape = platform.getType() == Platform.Type.BLOCK
                    && rect.getWidth() == tile * 2
                    && rect.getMaxY() == Constants.GROUND_ROW * tile;
            if (!isPipeShape) {
                continue;
            }
            if (rect.getX() < 60 * tile) {
                pipesFirstSection++;
            } else {
                pipesSecondSection++;
            }
        }

        assertEquals(2, pipesFirstSection);
        assertEquals(1, pipesSecondSection);
    }

    /**
     * Distància horitzontal màxima que pot recórrer el Mario en un salt
     * complet (temps de vol complet × velocitat horitzontal màxima).
     */
    private static double maxJumpDistanceX() {
        double jumpTime = 2.0 * Math.abs(Player.JUMP_SPEED) / Player.GRAVITY;
        return Player.MOVE_SPEED * jumpTime;
    }

    /**
     * Comprova de manera transitiva si una plataforma és assolible: les que
     * estan recolzades al terra ho són d'entrada; una altra és assolible si
     * alguna plataforma ja assolible queda per davall (top del suport més gran
     * que el de la plataforma) a una distància vertical ≤ MAX_JUMP_HEIGHT i
     * horitzontal entre vores ≤ distància horitzontal del salt.
     *
     * @param platforms llista de plataformes del món
     * @param reachable array de sortida amb les marques d'assolible
     */
    private static void computeReachable(List<Platform> platforms, boolean[] reachable) {
        double maxDx = maxJumpDistanceX();
        double maxDy = Player.MAX_JUMP_HEIGHT;
        double groundTop = Constants.GROUND_ROW * Constants.TILE_SIZE;
        int i = 0;
        while (i < platforms.size()) {
            Platform platform = platforms.get(i);
            if (platform.getType() == Platform.Type.GROUND
                    || platform.getRect().getMaxY() >= groundTop) {
                reachable[i] = true;
            }
            i++;
        }
        boolean changed = true;
        while (changed) {
            changed = false;
            i = 0;
            while (i < platforms.size()) {
                if (reachable[i]) {
                    i++;
                    continue;
                }
                Rect rect = platforms.get(i).getRect();
                int j = 0;
                while (j < platforms.size()) {
                    if (!reachable[j] || i == j) {
                        j++;
                        continue;
                    }
                    Rect support = platforms.get(j).getRect();
                    // El suport ha d'estar per davall (top més gran) i a l'abast
                    // dels dos eixos.
                    boolean below = support.getY() > rect.getY();
                    boolean withinY = (support.getY() - rect.getY()) <= maxDy + 0.001;
                    boolean withinX = horizontalGap(rect, support) <= maxDx + 0.001;
                    if (below && withinY && withinX) {
                        reachable[i] = true;
                        changed = true;
                        break;
                    }
                    j++;
                }
                i++;
            }
        }
    }

    /**
     * Distància horitzontal entre les vores de dos rectangles (0 si es
     * solapen horitzontalment).
     */
    private static double horizontalGap(Rect a, Rect b) {
        if (a.getMaxX() < b.getX()) {
            return b.getX() - a.getMaxX();
        }
        if (b.getMaxX() < a.getX()) {
            return a.getX() - b.getMaxX();
        }
        return 0;
    }

    @Test
    public void everyPlatformIsReachableWithinMaxJumpHeight() {
        World world = World.createLevelOne();
        List<Platform> platforms = world.getPlatforms();
        boolean[] reachable = new boolean[platforms.size()];
        computeReachable(platforms, reachable);
        int i = 0;
        while (i < platforms.size()) {
            assertTrue(reachable[i],
                    "Platform at x=" + platforms.get(i).getRect().getX()
                            + " y=" + platforms.get(i).getRect().getY()
                            + " (type " + platforms.get(i).getType()
                            + ") is not reachable");
            i++;
        }
    }

    @Test
    public void reachabilityCheckDetectsAnUnreachablePlatform() {
        World world = World.createLevelOne();
        List<Platform> platforms = world.getPlatforms();
        // Bloc a 500 px sobre el terra (molt per damunt del salt màxim).
        platforms.add(new Platform(
                new Rect(10 * Constants.TILE_SIZE,
                        Constants.GROUND_ROW * Constants.TILE_SIZE - 500,
                        Constants.TILE_SIZE, Constants.TILE_SIZE),
                Platform.Type.BLOCK, false));
        boolean[] reachable = new boolean[platforms.size()];
        computeReachable(platforms, reachable);

        assertFalse(reachable[platforms.size() - 1]);
        int reachableCount = 0;
        int i = 0;
        while (i < reachable.length) {
            if (reachable[i]) {
                reachableCount++;
            }
            i++;
        }
        assertTrue(reachableCount >= platforms.size() - 1);
    }

    @Test
    public void levelOneHasABreakableBrick() {
        World world = World.createLevelOne();
        List<Platform> platforms = world.getPlatforms();
        boolean foundBrick = false;
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            if (platform.getType() == Platform.Type.BRICK && platform.isBreakable()) {
                foundBrick = true;
            }
        }
        assertTrue(foundBrick);
    }

    @Test
    public void firstFloatingPlatformIsWhereTheElevatedGoombaWalks() {
        World world = World.createLevelOne();
        Platform floating = null;
        List<Platform> platforms = world.getPlatforms();
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            if (platform.getType() == Platform.Type.FLOATING) {
                floating = platform;
                break;
            }
        }
        assertTrue(floating != null);
        assertEquals(34 * Constants.TILE_SIZE, floating.getRect().getX(), 0.001);
        assertEquals(12 * Constants.TILE_SIZE, floating.getRect().getY(), 0.001);
        assertEquals(4 * Constants.TILE_SIZE, floating.getRect().getWidth(), 0.001);
        // Aquesta plataforma ha de ser assolible amb un salt des del terra.
        double groundTop = Constants.GROUND_ROW * Constants.TILE_SIZE;
        assertTrue(groundTop - floating.getRect().getY() <= Player.MAX_JUMP_HEIGHT);
    }

    @Test
    public void levelOneHasStairsAndFloatingPlatforms() {
        World world = World.createLevelOne();
        List<Platform> platforms = world.getPlatforms();
        boolean foundStair = false;
        boolean foundFloating = false;
        for (int i = 0; i < platforms.size(); i++) {
            Platform platform = platforms.get(i);
            if (platform.getType() == Platform.Type.STAIR && platform.getRect().getX() > 0) {
                foundStair = true;
            }
            if (platform.getType() == Platform.Type.FLOATING) {
                foundFloating = true;
            }
        }
        assertTrue(foundStair);
        assertTrue(foundFloating);
    }

    @Test
    public void defaultWorldStartsEmpty() {
        World world = new World(100, 100, 50, 50, 10, 10);
        assertEquals(0, world.getPlatforms().size());
        assertEquals(0, world.getCoins().size());
        assertEquals(100, world.getWidth());
        assertEquals(100, world.getHeight());
    }
}
