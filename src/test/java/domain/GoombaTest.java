package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Proves unitàries del moviment del Goomba, inclòs el Goomba elevat.
 */
public class GoombaTest {

    @Test
    public void goombaWalksLeftByDefault() {
        Goomba goomba = new Goomba(200, 100, 36, 36, 0, 400);
        double startX = goomba.getX();

        goomba.update(0.5);

        assertEquals(-1, goomba.getDirection());
        assertTrue(goomba.getX() < startX);
    }

    @Test
    public void goombaTurnsAroundAtLeftLimit() {
        Goomba goomba = new Goomba(2, 100, 36, 36, 0, 400);

        goomba.update(0.1);

        assertEquals(0, goomba.getX());
        assertEquals(1, goomba.getDirection());
    }

    @Test
    public void goombaTurnsAroundAtRightLimit() {
        Goomba goomba = new Goomba(360, 100, 36, 36, 0, 400);

        goomba.update(0.1);
        goomba.update(0.5);

        assertTrue(goomba.getX() + goomba.getWidth() <= 400.001);
        assertEquals(-1, goomba.getDirection());
    }

    @Test
    public void deadGoombaDoesNotMove() {
        Goomba goomba = new Goomba(200, 100, 36, 36, 0, 400);
        goomba.kill();

        goomba.update(1.0);

        assertEquals(200, goomba.getX());
        assertFalse(goomba.isAlive());
    }

    @Test
    public void goombaReportsIntersectionWithPlayer() {
        Goomba goomba = new Goomba(100, 100, 36, 36, 0, 400);
        Rect overlapping = new Rect(110, 110, 20, 20);
        Rect far = new Rect(300, 300, 20, 20);

        assertTrue(goomba.intersects(overlapping));
        assertFalse(goomba.intersects(far));
    }

    @Test
    public void elevatedGoombaWalksOnTopOfItsPlatform() {
        Platform platform = new Platform(
                new Rect(200, 300, 160, 20), Platform.Type.FLOATING, false);
        Goomba goomba = Goomba.onPlatform(platform, 20, 36, 36);

        assertTrue(goomba.isElevated());
        assertEquals(300 - 36, goomba.getY(), 0.001);
        assertEquals(200, goomba.getMinX(), 0.001);
        assertEquals(360, goomba.getMaxX(), 0.001);

        double startX = goomba.getX();
        goomba.update(0.2);

        assertTrue(goomba.getX() < startX);
        assertEquals(300 - 36, goomba.getY(), 0.001);
    }

    @Test
    public void elevatedGoombaNeverFallsOffItsPlatform() {
        Platform platform = new Platform(
                new Rect(200, 300, 160, 20), Platform.Type.FLOATING, false);
        Goomba goomba = Goomba.onPlatform(platform, 20, 36, 36);
        int i = 0;
        while (i < 600) {
            goomba.update(0.05);
            assertTrue(goomba.getX() >= 200 - 0.001);
            assertTrue(goomba.getX() + goomba.getWidth() <= 360 + 0.001);
            assertEquals(300 - 36, goomba.getY(), 0.001);
            i++;
        }
    }

    @Test
    public void elevatedGoombaTurnsAtBothEdges() {
        Platform platform = new Platform(
                new Rect(200, 300, 160, 20), Platform.Type.FLOATING, false);
        Goomba goomba = Goomba.onPlatform(platform, 20, 36, 36);
        boolean hitLeft = false;
        boolean hitRight = false;
        int i = 0;
        while (i < 600) {
            goomba.update(0.05);
            if (goomba.getX() <= 200.001 && goomba.getDirection() == 1) {
                hitLeft = true;
            }
            if (goomba.getX() + goomba.getWidth() >= 360 - 0.001
                    && goomba.getDirection() == -1) {
                hitRight = true;
            }
            i++;
        }
        assertTrue(hitLeft);
        assertTrue(hitRight);
    }

    @Test
    public void elevatedGoombaIsNotStuckInPlatforms() {
        World world = World.createLevelOne();
        Platform floating = null;
        for (int i = 0; i < world.getPlatforms().size(); i++) {
            Platform platform = world.getPlatforms().get(i);
            if (platform.getType() == Platform.Type.FLOATING) {
                floating = platform;
                break;
            }
        }
        assertTrue(floating != null);
        Goomba goomba = Goomba.onPlatform(floating, 10, 36, 36);
        int i = 0;
        while (i < 200) {
            goomba.update(0.05);
            assertFalse(goomba.isStuck(world.getPlatforms()));
            i++;
        }
    }
}
